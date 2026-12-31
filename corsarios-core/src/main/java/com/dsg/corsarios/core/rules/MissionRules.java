package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.BoardState;
import com.dsg.corsarios.core.model.MissionState;
import com.dsg.corsarios.core.model.RngCounters;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rng.RngService;
import com.dsg.corsarios.core.rng.RngStreams;

import java.util.ArrayList;
import java.util.List;

/**
 * Missoes do tabuleiro (D8) — subconjunto F1: somente a missao {@code polvora}
 * ("Caixa de Suprimentos de Polvora").
 *
 * <p>Spawn: 2 iniciais ({@code board.missionInitial}); maximo {@code board.missionMax};
 * +1 no inicio de cada rodada se ativas &lt; maximo; setor navegavel (nao ilha), livre (sem
 * missao nem navio), diferente do setor reservado do Farol e a >= 3 setores (Chebyshev) de
 * qualquer navio. A escolha do setor usa a stream {@code mission_spawn} do {@link RngService}.
 * Sem setor candidato, nenhuma missao surge e nenhum counter e consumido.</p>
 *
 * <p>Coleta: ao terminar a ativacao no setor da missao; o bonus vai para o navio
 * ({@link ShipState#addMissionBonus(String)} — max. 1 por tipo, novo substitui o anterior).
 * Consumo do bonus na arena fica para F1-S4/F1-S5.</p>
 */
public final class MissionRules {

    /** Id canonico da unica missao da F1 (na config: {@code missions.polvora}). */
    public static final String TYPE_POLVORA = "polvora";

    /**
     * Distancia minima (Chebyshev) de qualquer navio para o spawn de missao (GDD §4.3 / D8).
     * O schema de config v2 nao possui campo para este parametro (config congelada na F1);
     * constante de regra documentada para confirmacao do Arquiteto/GD.
     */
    public static final int MIN_SPAWN_DISTANCE_FROM_SHIPS = 3;

    public record SpawnOutcome(BoardState board, List<MissionState> spawned, RngCounters rngCounters) {
        public SpawnOutcome {
            if (board == null) {
                throw new IllegalArgumentException("board obrigatorio");
            }
            spawned = spawned == null ? List.of() : List.copyOf(spawned);
            if (rngCounters == null) {
                throw new IllegalArgumentException("rngCounters obrigatorio");
            }
        }
    }

    private MissionRules() {
    }

    /**
     * Spawn inicial (BOARD_SETUP, rodada 1): sorteia missoes ate {@code missionInitial} (limitado
     * a {@code missionMax}) ou ate nao haver setor candidato.
     */
    public static SpawnOutcome spawnInitial(BoardState board, List<ShipState> ships, int round,
                                            RngService rng, RngCounters counters, GameConfig config) {
        requireArgs(board, rng, counters, config);
        int target = Math.min(config.board().missionInitial(), config.board().missionMax());
        SpawnOutcome outcome = new SpawnOutcome(board, List.of(), counters);
        while (outcome.board().missions().size() < target) {
            SpawnOutcome one = spawnOne(outcome.board(), ships, round, rng, outcome.rngCounters(), config);
            if (one.spawned().isEmpty()) {
                break;
            }
            List<MissionState> all = new ArrayList<>(outcome.spawned());
            all.addAll(one.spawned());
            outcome = new SpawnOutcome(one.board(), all, one.rngCounters());
        }
        return outcome;
    }

    /**
     * Inicio de rodada (F1: apos o fim do turno do segundo jogador): se ativas &lt;
     * {@code missionMax}, tenta sortear 1 nova missao. Sem candidato, nao surge e nao consome RNG.
     */
    public static SpawnOutcome spawnForRoundStart(BoardState board, List<ShipState> ships, int round,
                                                  RngService rng, RngCounters counters, GameConfig config) {
        requireArgs(board, rng, counters, config);
        if (board.missions().size() >= config.board().missionMax()) {
            return new SpawnOutcome(board, List.of(), counters);
        }
        return spawnOne(board, ships, round, rng, counters, config);
    }

    private static SpawnOutcome spawnOne(BoardState board, List<ShipState> ships, int round, RngService rng,
                                         RngCounters counters, GameConfig config) {
        List<Sector> candidates = candidateSectors(board, ships, config);
        if (candidates.isEmpty()) {
            return new SpawnOutcome(board, List.of(), counters);
        }
        RngService.IntDraw draw = rng.nextInt(RngStreams.MISSION_SPAWN, candidates.size(), counters);
        Sector sector = candidates.get(draw.value());
        String missionId = "m" + board.nextMissionSeq();
        MissionState mission = new MissionState(missionId, TYPE_POLVORA, sector, round);
        BoardState nextBoard = board.withMissionAdded(mission, board.nextMissionSeq() + 1);
        return new SpawnOutcome(nextBoard, List.of(mission), draw.counters());
    }

    /**
     * Setores candidatos a spawn, em ordem deterministica (y, depois x):
     * dentro do tabuleiro, navegaveis (terreno nao impassable), livres (sem missao e sem navio),
     * diferentes do setor do Farol e a >= {@link #MIN_SPAWN_DISTANCE_FROM_SHIPS} setores
     * (Chebyshev) de todo navio vivo posicionado.
     */
    public static List<Sector> candidateSectors(BoardState board, List<ShipState> ships, GameConfig config) {
        if (board == null || config == null || config.terrain() == null || config.board() == null) {
            throw new IllegalArgumentException("board, config e terrenos obrigatorios");
        }
        if (!config.missions().containsKey(TYPE_POLVORA)) {
            throw new IllegalArgumentException("config.missions sem a missao " + TYPE_POLVORA);
        }
        List<ShipState> fleet = ships == null ? List.of() : ships;
        List<Sector> out = new ArrayList<>();
        for (int y = 0; y < board.size(); y++) {
            for (int x = 0; x < board.size(); x++) {
                Sector s = new Sector(x, y);
                if (board.lighthouseSector() != null && board.lighthouseSector().equals(s)) {
                    continue;
                }
                GameConfig.TerrainSpec spec = config.terrain().get(board.terrainAt(s));
                if (spec != null && Boolean.TRUE.equals(spec.impassable())) {
                    continue;
                }
                if (board.missionAt(s).isPresent()) {
                    continue;
                }
                boolean blocked = false;
                for (ShipState ship : fleet) {
                    if (!ship.alive() || ship.boardPos() == null) {
                        continue;
                    }
                    if (ship.boardPos().equals(s)) {
                        blocked = true;
                        break;
                    }
                    if (RangeRules.chebyshev(ship.boardPos(), s) < MIN_SPAWN_DISTANCE_FROM_SHIPS) {
                        blocked = true;
                        break;
                    }
                }
                if (!blocked) {
                    out.add(s);
                }
            }
        }
        return List.copyOf(out);
    }

    /** Coleta: remove a missao do tabuleiro (o bonus e aplicado ao navio via {@link #applyBonus}). */
    public static BoardState collect(BoardState board, String missionId) {
        if (board == null || missionId == null) {
            throw new IllegalArgumentException("board e missionId obrigatorios");
        }
        return board.withoutMission(missionId);
    }

    /** Aplica o bonus da missao ao navio: max. 1 por tipo; novo do mesmo tipo substitui o anterior. */
    public static ShipState applyBonus(ShipState ship, String missionType) {
        if (ship == null) {
            throw new IllegalArgumentException("navio obrigatorio");
        }
        return ship.addMissionBonus(missionType);
    }

    private static void requireArgs(BoardState board, RngService rng, RngCounters counters, GameConfig config) {
        if (board == null || rng == null || counters == null || config == null || config.board() == null) {
            throw new IllegalArgumentException("board, rng, counters e config obrigatorios");
        }
    }
}
