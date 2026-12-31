package com.dsg.corsarios.core.flow;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.MapLayout;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.event.EventType;
import com.dsg.corsarios.core.model.BoardState;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.MatchStats;
import com.dsg.corsarios.core.model.MissionState;
import com.dsg.corsarios.core.model.RngCounters;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rng.RngService;
import com.dsg.corsarios.core.rules.MissionRules;

import java.util.ArrayList;
import java.util.List;

/**
 * Transicoes de fluxo da partida no tabuleiro (F1-S3):
 * FLEET_BUILD -> BOARD_SETUP -> BOARD_TURN (inicio do tabuleiro) e END_TURN
 * (alternancia de turnos completos; ao fim da rodada roda o pipeline de inicio de rodada F1:
 * spawn de missoes -> proximo turno). Sem arena, Tempestade, Farol ou revelacoes (F2+).
 */
public final class MatchFlow {

    public record BoardStartOutcome(MatchState state, List<DomainEvent> events) {
        public BoardStartOutcome {
            events = events == null ? List.of() : List.copyOf(events);
        }
    }

    public record EndTurnOutcome(MatchState state, List<DomainEvent> events) {
        public EndTurnOutcome {
            events = events == null ? List.of() : List.copyOf(events);
        }
    }

    private MatchFlow() {
    }

    public static boolean bothFleetsReady(MatchState state) {
        return !state.fleetOf(0).isEmpty() && !state.fleetOf(1).isEmpty();
    }

    /**
     * Executa o BOARD_SETUP e entra em BOARD_TURN (rodada 1):
     * monta o tabuleiro do layout, posiciona os navios, sorteia iniciativa (stream board_init),
     * sorteia as 2 missoes iniciais (stream mission_spawn) e inicia o turno do primeiro jogador.
     * Eventos: ShipPlaced*, MissionSpawned*, TurnStarted.
     */
    public static BoardStartOutcome beginBoard(MatchState state, GameConfig config, MapLayout layout, RngService rng) {
        if (state == null || config == null || layout == null || rng == null) {
            throw new IllegalArgumentException("state, config, layout e rng obrigatorios");
        }
        if (!layout.id().equals(state.mapId())) {
            throw new IllegalArgumentException("layout " + layout.id() + " nao corresponde a mapId " + state.mapId());
        }
        BoardState board = BoardState.fromLayout(layout);
        List<ShipState> placed = TurnScheduler.placeShips(state, board, config);
        List<DomainEvent> drafts = new ArrayList<>();
        for (ShipState ship : placed) {
            if (ship.boardPos() != null) {
                drafts.add(DomainEvent.draft(EventType.ShipPlaced, FlowPayloads.shipPlaced(ship)));
            }
        }

        TurnScheduler.InitiativeDraw initiative = TurnScheduler.drawInitiative(rng, state.rngCounters());
        MissionRules.SpawnOutcome spawn = MissionRules.spawnInitial(board, placed, 1, rng,
                initiative.counters(), config);
        board = spawn.board();
        RngCounters counters = spawn.rngCounters();
        for (MissionState mission : spawn.spawned()) {
            drafts.add(DomainEvent.draft(EventType.MissionSpawned, FlowPayloads.missionSpawned(mission)));
        }

        int first = initiative.player();
        MatchStats stats = state.stats().withMissionsSpawned(spawn.spawned().size());
        MatchState next = state.withShips(placed)
                .withBoard(board)
                .withRngCounters(counters)
                .withStats(stats)
                .withPhase(MatchPhase.BOARD_TURN, 1, first, first)
                .withActive(first, null);
        drafts.add(DomainEvent.draft(EventType.TurnStarted, FlowPayloads.turnStarted(1, first)));
        return new BoardStartOutcome(next, drafts);
    }

    /**
     * Encerra o turno do jogador ativo (validacoes feitas pelo ActionResolver).
     * Alterna o turno completo; se o segundo jogador da rodada encerrou, incrementa a rodada e
     * roda o inicio de rodada da F1 (tenta +1 missao pelo stream mission_spawn) e devolve a vez
     * ao {@code initiativePlayer}. Reseta as flags de ativacao/movimento de todos os navios.
     */
    public static EndTurnOutcome endTurn(MatchState state, GameConfig config, RngService rng) {
        if (state == null || config == null || rng == null) {
            throw new IllegalArgumentException("state, config e rng obrigatorios");
        }
        int player = state.activePlayer();
        int initiative = state.initiativePlayer();
        int round = state.round();
        List<DomainEvent> drafts = new ArrayList<>();
        drafts.add(DomainEvent.draft(EventType.TurnEnded, FlowPayloads.turnEnded(round, player)));

        List<ShipState> resetShips = new ArrayList<>(state.ships().size());
        for (ShipState ship : state.ships()) {
            resetShips.add(ship.withFlags(false, false));
        }
        BoardState board = state.board();
        RngCounters counters = state.rngCounters();
        MatchStats stats = state.stats();
        int nextRound = round;
        int nextPlayer;
        if (TurnScheduler.endsRound(player, initiative)) {
            nextRound = round + 1;
            nextPlayer = initiative;
            TurnScheduler.RoundStartOutcome roundStart = TurnScheduler.startOfRound(board, resetShips,
                    nextRound, rng, counters, config);
            board = roundStart.board();
            counters = roundStart.rngCounters();
            drafts.addAll(roundStart.events());
            stats = stats.withMissionsSpawned(stats.missionsSpawned() + roundStart.spawned().size());
        } else {
            nextPlayer = TurnScheduler.nextActivePlayer(player, initiative);
        }
        drafts.add(DomainEvent.draft(EventType.TurnStarted, FlowPayloads.turnStarted(nextRound, nextPlayer)));

        MatchState next = state.withShips(resetShips)
                .withBoard(board)
                .withRngCounters(counters)
                .withStats(stats)
                .withRoundPhase(nextRound, MatchPhase.BOARD_TURN, nextPlayer);
        return new EndTurnOutcome(next, drafts);
    }
}
