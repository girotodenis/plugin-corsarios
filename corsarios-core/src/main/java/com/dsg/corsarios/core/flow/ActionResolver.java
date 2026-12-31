package com.dsg.corsarios.core.flow;

import com.dsg.corsarios.core.command.BuildFleet;
import com.dsg.corsarios.core.command.Command;
import com.dsg.corsarios.core.command.ConfirmResult;
import com.dsg.corsarios.core.command.DeclareEngagement;
import com.dsg.corsarios.core.command.EndActivation;
import com.dsg.corsarios.core.command.EndTurn;
import com.dsg.corsarios.core.command.MoveShip;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.MapLayout;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.event.EventType;
import com.dsg.corsarios.core.model.BoardState;
import com.dsg.corsarios.core.model.FleetEntry;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.MatchStats;
import com.dsg.corsarios.core.model.MissionState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rng.RngService;
import com.dsg.corsarios.core.rules.BoardMovementRules;
import com.dsg.corsarios.core.rules.EngagementRules;
import com.dsg.corsarios.core.rules.FleetValidator;
import com.dsg.corsarios.core.rules.MissionRules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Unica porta de mutacao da partida (F1-S3, tabuleiro): {@code resolve(state, cmd, config, layout)}
 * devolve {@link Resolution} com o novo estado, eventos sequenciados e {@code stateChanged}.
 * Comando invalido emite {@code CommandRejected{reasonCode, details, command}} sem mutar o estado.
 */
public final class ActionResolver {

    private ActionResolver() {
    }

    public static Resolution resolve(MatchState state, Command command, GameConfig config, MapLayout layout) {
        if (state == null || config == null || layout == null) {
            throw new IllegalArgumentException("state, config e layout obrigatorios");
        }
        if (command == null) {
            return reject(state, RejectReason.COMANDO_INVALIDO, "comando nulo", "DESCONHECIDO");
        }
        return switch (command) {
            case BuildFleet cmd -> handleBuildFleet(state, cmd, config, layout);
            case MoveShip cmd -> handleMoveShip(state, cmd, config);
            case EndActivation cmd -> handleEndActivation(state, cmd);
            case DeclareEngagement cmd -> handleDeclareEngagement(state, cmd, config);
            case EndTurn cmd -> handleEndTurn(state, cmd, config);
            case ConfirmResult cmd -> reject(state, RejectReason.RESULTADO_NAO_DISPONIVEL,
                    "nao ha tela de resultado na F1-S3", commandName(cmd));
        };
    }

    // ------------------------------------------------------------------ BUILD_FLEET

    private static Resolution handleBuildFleet(MatchState state, BuildFleet cmd, GameConfig config, MapLayout layout) {
        if (state.phase() != MatchPhase.FLEET_BUILD) {
            return reject(state, RejectReason.FASE_INVALIDA, "BUILD_FLEET apenas em FLEET_BUILD", "BUILD_FLEET");
        }
        int player = cmd.player();
        if (player != 0 && player != 1) {
            return reject(state, RejectReason.JOGADOR_INVALIDO, "player deve ser 0 ou 1: " + player, "BUILD_FLEET");
        }
        if (!state.fleetOf(player).isEmpty()) {
            return reject(state, RejectReason.FROTA_JA_DEFINIDA,
                    "jogador " + player + " ja definiu a frota", "BUILD_FLEET");
        }
        FleetValidator.FleetValidationResult validation = FleetValidator.validate(cmd.ships(), config);
        if (!validation.ok()) {
            return reject(state, RejectReason.FROTA_INVALIDA, validation.errorSummary(), "BUILD_FLEET");
        }

        List<FleetEntry> entries = new ArrayList<>();
        List<ShipState> shipsWithNew = new ArrayList<>(state.ships());
        Map<String, Integer> classCounts = new HashMap<>();
        List<String> shipIds = new ArrayList<>();
        for (FleetValidator.ShipSelection selection : cmd.ships()) {
            GameConfig.ShipSpec spec = config.ships().get(selection.shipId());
            int index = classCounts.merge(selection.shipId(), 1, Integer::sum);
            String shipId = "p" + player + "_" + selection.shipId() + "_" + index;
            entries.add(new FleetEntry(shipId, selection.shipId(), selection.weaponIds(), selection.skillIds()));
            shipsWithNew.add(new ShipState(shipId, player, selection.shipId(), spec.name(),
                    spec.hull(), spec.hull(), spec.sail(), spec.sail(),
                    selection.weaponIds(), selection.skillIds(),
                    com.dsg.corsarios.core.model.Direction.N, null, List.of(), false, false, false));
            shipIds.add(shipId);
        }

        List<List<FleetEntry>> fleets = new ArrayList<>(2);
        fleets.add(state.fleets().get(0));
        fleets.add(state.fleets().get(1));
        fleets.set(player, List.copyOf(entries));
        List<ShipState> canonicalShips = canonicalShipOrder(fleets, shipsWithNew);

        MatchState next = state.withFleetsAndShips(fleets, canonicalShips);
        List<DomainEvent> drafts = new ArrayList<>();
        drafts.add(DomainEvent.draft(EventType.FleetValidated,
                FlowPayloads.fleetValidated(player, validation.totalCost(), shipIds)));

        if (MatchFlow.bothFleetsReady(next)) {
            MatchFlow.BoardStartOutcome start = MatchFlow.beginBoard(next, config, layout,
                    new RngService(next.seed()));
            next = start.state();
            drafts.addAll(start.events());
        }
        return success(state, next, drafts);
    }

    /** Ordem canonica: todas as naves de P0 (ordem da frota) e depois todas as de P1. */
    private static List<ShipState> canonicalShipOrder(List<List<FleetEntry>> fleets, List<ShipState> ships) {
        Map<String, ShipState> byId = new HashMap<>();
        for (ShipState s : ships) {
            byId.put(s.id(), s);
        }
        List<ShipState> ordered = new ArrayList<>(ships.size());
        for (int p = 0; p <= 1; p++) {
            for (FleetEntry entry : fleets.get(p)) {
                ShipState s = byId.get(entry.shipId());
                if (s == null) {
                    throw new IllegalStateException("navio ausente para entrada de frota: " + entry.shipId());
                }
                ordered.add(s);
            }
        }
        return List.copyOf(ordered);
    }

    // ------------------------------------------------------------------ MOVE_SHIP

    private static Resolution handleMoveShip(MatchState state, MoveShip cmd, GameConfig config) {
        if (state.phase() != MatchPhase.BOARD_TURN) {
            return reject(state, RejectReason.FASE_INVALIDA, "MOVE_SHIP apenas em BOARD_TURN (tabuleiro)", "MOVE_SHIP");
        }
        ShipCheck check = checkShipForActivation(state, cmd.shipId());
        if (check.rejection() != null) {
            return reject(state, check.rejection(), check.details(), "MOVE_SHIP");
        }
        ShipState ship = check.ship();
        int player = state.activePlayer();
        if (ship.movedThisActivation()) {
            return reject(state, RejectReason.MOVIMENTO_INVALIDO, "navio ja moveu nesta ativacao", "MOVE_SHIP");
        }
        if (ship.boardPos() == null) {
            return reject(state, RejectReason.MOVIMENTO_INVALIDO, "navio sem posicao no tabuleiro", "MOVE_SHIP");
        }
        List<Sector> path = cmd.path();
        if (path.isEmpty()) {
            return reject(state, RejectReason.MOVIMENTO_INVALIDO, "caminho vazio", "MOVE_SHIP");
        }
        GameConfig.ShipSpec spec = config.ships().get(ship.classId());
        int budget = BoardMovementRules.moveBudget(spec, ship.sail());
        if (budget <= 0) {
            return reject(state, RejectReason.MOVIMENTO_INVALIDO, "sem orcamento de movimento (Velame 0)", "MOVE_SHIP");
        }
        if (path.size() > budget) {
            return reject(state, RejectReason.MOVIMENTO_INVALIDO,
                    "caminho com " + path.size() + " passos excede o orcamento " + budget, "MOVE_SHIP");
        }
        BoardState board = state.board();
        Predicate<Sector> passable = BoardMovementRules.passable(board.sectors(), board.size(), config);
        Set<Sector> occupied = new HashSet<>();
        for (ShipState other : state.ships()) {
            if (!other.id().equals(ship.id()) && other.alive() && other.boardPos() != null) {
                occupied.add(other.boardPos());
            }
        }
        Sector current = ship.boardPos();
        for (Sector step : path) {
            if (step == null || !board.inBounds(step)) {
                return reject(state, RejectReason.MOVIMENTO_INVALIDO, "passo fora do tabuleiro", "MOVE_SHIP");
            }
            if (!passable.test(step)) {
                return reject(state, RejectReason.MOVIMENTO_INVALIDO,
                        "setor intransponivel (" + board.terrainAt(step) + "): " + step, "MOVE_SHIP");
            }
            if (!BoardMovementRules.areAdjacent(current, step)) {
                return reject(state, RejectReason.MOVIMENTO_INVALIDO,
                        "passo nao adjacente de " + current + " para " + step, "MOVE_SHIP");
            }
            if (occupied.contains(step)) {
                return reject(state, RejectReason.MOVIMENTO_INVALIDO, "setor ocupado: " + step, "MOVE_SHIP");
            }
            current = step;
        }
        Sector destination = current;
        List<DomainEvent> drafts = new ArrayList<>();
        MatchState next = state;
        if (state.activeShipId() == null) {
            drafts.add(DomainEvent.draft(EventType.ActivationStarted,
                    FlowPayloads.activationStarted(ship, state.round())));
            next = next.withActive(player, ship.id());
        }
        ShipState moved = ship.withBoardPos(destination, ship.bowHeading()).withMoved(true);
        next = next.withShip(moved).withStats(next.stats().withMoves(next.stats().moves() + 1));
        drafts.add(DomainEvent.draft(EventType.ShipMoved,
                FlowPayloads.shipMoved(moved, ship.boardPos(), destination, path.size())));
        return success(state, next, drafts);
    }

    // ------------------------------------------------------------------ END_ACTIVATION

    private static Resolution handleEndActivation(MatchState state, EndActivation cmd) {
        if (state.phase() != MatchPhase.BOARD_TURN) {
            return reject(state, RejectReason.FASE_INVALIDA, "END_ACTIVATION apenas em BOARD_TURN", "END_ACTIVATION");
        }
        ShipCheck check = checkShipForActivation(state, cmd.shipId());
        if (check.rejection() != null) {
            return reject(state, check.rejection(), check.details(), "END_ACTIVATION");
        }
        ShipState ship = check.ship();
        List<DomainEvent> drafts = new ArrayList<>();
        MatchState next = state;
        if (state.activeShipId() == null) {
            drafts.add(DomainEvent.draft(EventType.ActivationStarted,
                    FlowPayloads.activationStarted(ship, state.round())));
            next = next.withActive(state.activePlayer(), ship.id());
        }
        BoardState board = next.board();
        ShipState updated = ship;
        MatchStats stats = next.stats();
        if (ship.boardPos() != null) {
            Optional<MissionState> missionOpt = board.missionAt(ship.boardPos());
            if (missionOpt.isPresent()) {
                MissionState mission = missionOpt.get();
                board = MissionRules.collect(board, mission.id());
                updated = MissionRules.applyBonus(updated, mission.type());
                stats = stats.withMissionsCollected(stats.missionsCollected() + 1);
                drafts.add(DomainEvent.draft(EventType.MissionCollected,
                        FlowPayloads.missionCollected(updated, mission)));
            }
        }
        updated = updated.withFlags(true, false);
        drafts.add(DomainEvent.draft(EventType.ActivationEnded,
                FlowPayloads.activationEnded(updated, state.round())));
        next = next.withBoard(board).withShip(updated).withStats(stats).withActive(state.activePlayer(), null);
        return success(state, next, drafts);
    }

    // ------------------------------------------------------------------ DECLARE_ENGAGEMENT

    private static Resolution handleDeclareEngagement(MatchState state, DeclareEngagement cmd, GameConfig config) {
        if (state.phase() != MatchPhase.BOARD_TURN) {
            return reject(state, RejectReason.FASE_INVALIDA, "DECLARE_ENGAGEMENT apenas em BOARD_TURN",
                    "DECLARE_ENGAGEMENT");
        }
        ShipCheck check = checkShipForActivation(state, cmd.shipId());
        if (check.rejection() != null) {
            return reject(state, check.rejection(), check.details(), "DECLARE_ENGAGEMENT");
        }
        ShipState ship = check.ship();
        if (!EngagementRules.canDeclare(state, ship.id(), config)) {
            return reject(state, RejectReason.ENGAJAMENTO_NAO_PERMITIDO,
                    "nenhum navio inimigo a <= " + config.board().engagementDeclareRadius() + " setor",
                    "DECLARE_ENGAGEMENT");
        }
        List<DomainEvent> drafts = new ArrayList<>();
        MatchState next = state;
        if (state.activeShipId() == null) {
            drafts.add(DomainEvent.draft(EventType.ActivationStarted,
                    FlowPayloads.activationStarted(ship, state.round())));
            next = next.withActive(state.activePlayer(), ship.id());
        }
        // Coleta ao final do movimento/ativacao (GDD §4.1/§4.3): se o setor de contato tem missao,
        // ela e coletada ANTES da declaracao; declarar encerra a ativacao do navio. Assim um navio
        // que termina o movimento sobre uma missao e declara engajamento nao perde o bonus, e a
        // missao sai do tabuleiro (nao fica disponivel para outro navio).
        BoardState board = next.board();
        ShipState updated = ship;
        MatchStats stats = next.stats();
        Sector contact = ship.boardPos();
        Optional<MissionState> missionOpt = board.missionAt(contact);
        if (missionOpt.isPresent()) {
            MissionState mission = missionOpt.get();
            board = MissionRules.collect(board, mission.id());
            updated = MissionRules.applyBonus(updated, mission.type());
            stats = stats.withMissionsCollected(stats.missionsCollected() + 1);
            drafts.add(DomainEvent.draft(EventType.MissionCollected,
                    FlowPayloads.missionCollected(updated, mission)));
        }
        List<EngagementRules.Candidate> participants = EngagementRules.participants(state, ship.id(), config);
        List<FlowPayloads.EngagementParticipant> payloadParticipants = new ArrayList<>(participants.size());
        for (EngagementRules.Candidate c : participants) {
            payloadParticipants.add(new FlowPayloads.EngagementParticipant(c.shipId(), c.owner(), c.distance()));
        }
        String blueprintId = state.board().blueprintAt(contact);
        drafts.add(DomainEvent.draft(EventType.EngagementDeclared,
                FlowPayloads.engagementDeclared(ship.id(), contact, blueprintId, payloadParticipants)));

        // F1-S3 (sem arena): a declaracao encerra a ativacao do navio e o estado permanece em
        // BOARD_TURN. A transicao para ARENA_DEPLOY e a arena entram na F1-S4.
        updated = updated.withFlags(true, false);
        drafts.add(DomainEvent.draft(EventType.ActivationEnded,
                FlowPayloads.activationEnded(updated, state.round())));
        stats = stats.withEngagements(stats.engagements() + 1);
        next = next.withBoard(board).withShip(updated).withStats(stats).withActive(state.activePlayer(), null);
        return success(state, next, drafts);
    }

    // ------------------------------------------------------------------ END_TURN

    private static Resolution handleEndTurn(MatchState state, EndTurn cmd, GameConfig config) {
        if (state.phase() != MatchPhase.BOARD_TURN) {
            return reject(state, RejectReason.FASE_INVALIDA, "END_TURN apenas em BOARD_TURN", "END_TURN");
        }
        if (cmd.player() != 0 && cmd.player() != 1) {
            return reject(state, RejectReason.JOGADOR_INVALIDO, "player deve ser 0 ou 1: " + cmd.player(), "END_TURN");
        }
        if (cmd.player() != state.activePlayer()) {
            return reject(state, RejectReason.JOGADOR_INVALIDO,
                    "nao e o turno do jogador " + cmd.player() + " (ativo: " + state.activePlayer() + ")", "END_TURN");
        }
        if (state.activeShipId() != null) {
            return reject(state, RejectReason.ATIVACAO_EM_ANDAMENTO,
                    "encerre a ativacao de " + state.activeShipId() + " antes de encerrar o turno", "END_TURN");
        }
        MatchFlow.EndTurnOutcome outcome = MatchFlow.endTurn(state, config, new RngService(state.seed()));
        return success(state, outcome.state(), outcome.events());
    }

    // ------------------------------------------------------------------ infraestrutura

    private record ShipCheck(ShipState ship, RejectReason rejection, String details) {
        static ShipCheck ok(ShipState ship) {
            return new ShipCheck(ship, null, null);
        }

        static ShipCheck fail(RejectReason reason, String details) {
            return new ShipCheck(null, reason, details);
        }
    }

    /** Validacoes comuns de comando de navio no tabuleiro (existencia, dono, ativacao). */
    private static ShipCheck checkShipForActivation(MatchState state, String shipId) {
        ShipState ship = state.findShip(shipId).orElse(null);
        if (ship == null || ship.sunk()) {
            return ShipCheck.fail(RejectReason.NAVIO_INEXISTENTE, "navio inexistente ou afundado: " + shipId);
        }
        if (ship.owner() != state.activePlayer()) {
            return ShipCheck.fail(RejectReason.NAVIO_NAO_PERTENCE_AO_JOGADOR,
                    "navio " + shipId + " nao pertence ao jogador ativo " + state.activePlayer());
        }
        if (ship.activatedThisTurn()) {
            return ShipCheck.fail(RejectReason.NAVIO_JA_ATIVADO, "navio ja ativado neste turno: " + shipId);
        }
        if (state.activeShipId() != null && !state.activeShipId().equals(shipId)) {
            return ShipCheck.fail(RejectReason.ATIVACAO_EM_ANDAMENTO,
                    "ativacao em andamento com " + state.activeShipId());
        }
        return ShipCheck.ok(ship);
    }

    private static Resolution success(MatchState original, MatchState next, List<DomainEvent> drafts) {
        long seq = original.eventSeq();
        List<DomainEvent> sequenced = new ArrayList<>(drafts.size());
        for (DomainEvent draft : drafts) {
            seq++;
            sequenced.add(draft.withSeq(seq));
        }
        MatchState finalState = next.withEventSeq(seq);
        return new Resolution(finalState, sequenced, true);
    }

    private static Resolution reject(MatchState state, RejectReason reason, String details, String command) {
        DomainEvent event = new DomainEvent(EventType.CommandRejected, state.eventSeq() + 1L,
                FlowPayloads.commandRejected(reason.name(), details, command));
        return new Resolution(state, List.of(event), false);
    }

    private static String commandName(Command command) {
        return switch (command) {
            case BuildFleet ignored -> "BUILD_FLEET";
            case MoveShip ignored -> "MOVE_SHIP";
            case EndActivation ignored -> "END_ACTIVATION";
            case DeclareEngagement ignored -> "DECLARE_ENGAGEMENT";
            case EndTurn ignored -> "END_TURN";
            case ConfirmResult ignored -> "CONFIRM_RESULT";
        };
    }
}
