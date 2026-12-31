package com.dsg.corsarios.core.flow;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.event.EventType;
import com.dsg.corsarios.core.model.BoardState;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.FleetEntry;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.MissionState;
import com.dsg.corsarios.core.model.RngCounters;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rng.RngService;
import com.dsg.corsarios.core.rng.RngStreams;
import com.dsg.corsarios.core.rules.MissionRules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Orquestracao de tempo do tabuleiro: iniciativa (stream {@code board_init}), posicionamento
 * inicial deterministico, pipeline de inicio de rodada (F1: spawn de missoes -> primeiro turno;
 * sem Tempestade/Farol/revelacoes) e alternancia de turnos completos.
 */
public final class TurnScheduler {

    /** Fileiras da zona de posicionamento inicial de cada lado (P0 no sul, P1 no norte). */
    public static final int INITIAL_PLACEMENT_ROWS = 3;

    public record InitiativeDraw(int player, RngCounters counters) {
    }

    public record RoundStartOutcome(BoardState board, RngCounters rngCounters, List<MissionState> spawned,
                                    List<DomainEvent> events) {
        public RoundStartOutcome {
            spawned = spawned == null ? List.of() : List.copyOf(spawned);
            events = events == null ? List.of() : List.copyOf(events);
        }
    }

    private TurnScheduler() {
    }

    /** Sorteia quem inicia o tabuleiro (0/1) usando a stream {@code board_init}. */
    public static InitiativeDraw drawInitiative(RngService rng, RngCounters counters) {
        if (rng == null || counters == null) {
            throw new IllegalArgumentException("rng e counters obrigatorios");
        }
        RngService.IntDraw draw = rng.nextInt(RngStreams.BOARD_INIT, 2, counters);
        return new InitiativeDraw(draw.value(), draw.counters());
    }

    /** O jogador que encerrou o turno era o segundo da rodada? (entao a rodada avanca) */
    public static boolean endsRound(int endingActivePlayer, int initiativePlayer) {
        return endingActivePlayer != initiativePlayer;
    }

    /** Proximo jogador a agir depois de {@code endingActivePlayer} encerrar o turno. */
    public static int nextActivePlayer(int endingActivePlayer, int initiativePlayer) {
        return endingActivePlayer == initiativePlayer ? 1 - initiativePlayer : initiativePlayer;
    }

    /**
     * Posicionamento inicial deterministico dos navios no BOARD_SETUP (regra nao detalhada no
     * GDD/Plano; adotada como interpretacao documentada): P0 na zona sul (fileiras size-1 para
     * cima), P1 na zona norte (fileiras 0 para baixo), ambas com 3 fileiras; colunas em ordem
     * "centro para fora" [centro, centro-1, centro+1, ...]; primeiro setor livre e navegavel.
     * Proa: P0 olha N, P1 olha S. Independente da ordem em que as frotas foram montadas.
     */
    public static List<ShipState> placeShips(MatchState state, BoardState board, GameConfig config) {
        if (state == null || board == null || config == null || config.terrain() == null) {
            throw new IllegalArgumentException("state, board e config obrigatorios");
        }
        int size = board.size();
        int rows = Math.min(INITIAL_PLACEMENT_ROWS, size);
        int[] columns = centerOutColumns(size);
        Set<Sector> occupied = new HashSet<>();
        Map<String, ShipState> byId = new HashMap<>();
        for (ShipState s : state.ships()) {
            byId.put(s.id(), s);
        }
        for (int player = 0; player <= 1; player++) {
            Direction bow = player == 0 ? Direction.N : Direction.S;
            for (FleetEntry entry : state.fleetOf(player)) {
                ShipState ship = byId.get(entry.shipId());
                if (ship == null) {
                    throw new IllegalStateException("navio da frota ausente em ships: " + entry.shipId());
                }
                Sector chosen = null;
                for (int r = 0; r < rows && chosen == null; r++) {
                    int y = player == 0 ? size - 1 - r : r;
                    for (int x : columns) {
                        Sector candidate = new Sector(x, y);
                        if (occupied.contains(candidate)) {
                            continue;
                        }
                        GameConfig.TerrainSpec spec = config.terrain().get(board.terrainAt(candidate));
                        if (spec != null && Boolean.TRUE.equals(spec.impassable())) {
                            continue;
                        }
                        chosen = candidate;
                        break;
                    }
                }
                if (chosen == null) {
                    throw new IllegalStateException("sem setor livre/navegavel para posicionar " + ship.id());
                }
                occupied.add(chosen);
                byId.put(ship.id(), ship.withBoardPos(chosen, bow));
            }
        }
        List<ShipState> out = new ArrayList<>(state.ships().size());
        for (ShipState s : state.ships()) {
            out.add(byId.get(s.id()));
        }
        return List.copyOf(out);
    }

    private static int[] centerOutColumns(int size) {
        int[] result = new int[size];
        int count = 0;
        int center = size / 2;
        result[count++] = center;
        for (int offset = 1; count < size; offset++) {
            int left = center - offset;
            int right = center + offset;
            if (left >= 0) {
                result[count++] = left;
            }
            if (right < size && count < size) {
                result[count++] = right;
            }
        }
        return result;
    }

    /**
     * Pipeline de inicio de rodada do tabuleiro — F1: somente spawn de missoes (se ativas &lt;
     * maximo, tenta 1 nova) e retorno dos eventos; sem Tempestade, Farol ou revelacoes (F2).
     */
    public static RoundStartOutcome startOfRound(BoardState board, List<ShipState> ships, int newRound,
                                                 RngService rng, RngCounters counters, GameConfig config) {
        MissionRules.SpawnOutcome spawn = MissionRules.spawnForRoundStart(board, ships, newRound, rng,
                counters, config);
        List<DomainEvent> events = new ArrayList<>();
        for (MissionState mission : spawn.spawned()) {
            events.add(DomainEvent.draft(EventType.MissionSpawned, FlowPayloads.missionSpawned(mission)));
        }
        return new RoundStartOutcome(spawn.board(), spawn.rngCounters(), spawn.spawned(), events);
    }
}
