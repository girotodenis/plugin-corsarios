package com.dsg.corsarios.core.flow;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.MapLayout;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.event.EventType;
import com.dsg.corsarios.core.model.ArenaShipState;
import com.dsg.corsarios.core.model.ArenaState;
import com.dsg.corsarios.core.model.BoardState;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.MatchStats;
import com.dsg.corsarios.core.model.MissionState;
import com.dsg.corsarios.core.model.RngCounters;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rng.RngService;
import com.dsg.corsarios.core.rules.EngagementRules;
import com.dsg.corsarios.core.rules.MissionRules;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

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

    public record ArenaStartOutcome(MatchState state, List<DomainEvent> events) {
        public ArenaStartOutcome {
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
     * Inicia a arena (F1-S4, D11) a partir da declaracao de engajamento: herda o blueprint 12x12
     * do setor de contato ({@code sectorBlueprint}), monta o roster dos participantes (ambos os
     * lados a <= {@code engagementPullRadius} setores do atacante) e a ordem de implantacao
     * (defensor primeiro, alternando com o atacante). O atacante (quem declarou) age primeiro nos
     * turnos; o defensor escolhe a borda e posiciona primeiro. Estado vai para ARENA_DEPLOY.
     */
    public static ArenaStartOutcome beginArena(MatchState state, ShipState attackerShip,
                                               List<EngagementRules.Candidate> participants,
                                               GameConfig config, MapLayout layout) {
        if (state == null || attackerShip == null || participants == null || config == null || layout == null) {
            throw new IllegalArgumentException("state, atacante, participantes, config e layout obrigatorios");
        }
        if (state.board() == null) {
            throw new IllegalStateException("tabuleiro ausente para iniciar a arena");
        }
        if (attackerShip.boardPos() == null) {
            throw new IllegalArgumentException("navio atacante sem setor de contato");
        }
        Sector contact = attackerShip.boardPos();
        String blueprintId = state.board().blueprintAt(contact);
        MapLayout.ArenaBlueprint blueprint = layout.arenaBlueprints().get(blueprintId);
        if (blueprint == null) {
            throw new IllegalStateException("blueprint de arena inexistente no layout: " + blueprintId);
        }
        int size = config.arena().size();
        if (blueprint.cells().size() != size * size) {
            throw new IllegalStateException("blueprint " + blueprintId + " nao tem " + (size * size) + " celulas");
        }
        int attacker = attackerShip.owner();
        int defender = 1 - attacker;

        Set<String> rosterIds = new HashSet<>();
        for (EngagementRules.Candidate c : participants) {
            rosterIds.add(c.shipId());
        }
        List<ArenaShipState> roster = new ArrayList<>();
        List<String> rosterOrder = new ArrayList<>();
        List<String> defenderShips = new ArrayList<>();
        List<String> attackerShips = new ArrayList<>();
        for (ShipState ship : state.ships()) {
            if (!rosterIds.contains(ship.id()) || ship.sunk()) {
                continue;
            }
            roster.add(ArenaShipState.fresh(ship.id(), ship.owner(), ship.weaponIds().size()));
            rosterOrder.add(ship.id());
            if (ship.owner() == defender) {
                defenderShips.add(ship.id());
            } else if (ship.owner() == attacker) {
                attackerShips.add(ship.id());
            }
        }
        if (defenderShips.isEmpty() || attackerShips.isEmpty()) {
            throw new IllegalStateException("roster de arena deve conter navios dos dois lados");
        }
        List<String> deploymentOrder = new ArrayList<>();
        int max = Math.max(defenderShips.size(), attackerShips.size());
        for (int i = 0; i < max; i++) {
            if (i < defenderShips.size()) {
                deploymentOrder.add(defenderShips.get(i));
            }
            if (i < attackerShips.size()) {
                deploymentOrder.add(attackerShips.get(i));
            }
        }
        // activePlayer inicial = defensor (primeiro a escolher a borda e posicionar).
        ArenaState arena = new ArenaState(size, blueprintId, contact, blueprint.cells(), attacker, defender,
                null, deploymentOrder, 0, roster, defender, 1, 0);
        MatchState next = state
                .withPhase(MatchPhase.ARENA_DEPLOY, state.round(), state.initiativePlayer(), defender)
                .withActive(defender, null)
                .withArena(arena);
        List<DomainEvent> drafts = new ArrayList<>();
        drafts.add(DomainEvent.draft(EventType.ArenaStarted,
                FlowPayloads.arenaStarted(attacker, defender, contact, blueprintId)));
        drafts.add(DomainEvent.draft(EventType.ArenaRosterBuilt,
                FlowPayloads.arenaRosterBuilt(attacker, defender, blueprintId, rosterOrder, deploymentOrder)));
        return new ArenaStartOutcome(next, drafts);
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
