package com.dsg.corsarios.core.flow;

import com.dsg.corsarios.core.command.BuildFleet;
import com.dsg.corsarios.core.command.Command;
import com.dsg.corsarios.core.command.ConfirmResult;
import com.dsg.corsarios.core.command.DeclareEngagement;
import com.dsg.corsarios.core.command.EndActivation;
import com.dsg.corsarios.core.command.EndTurn;
import com.dsg.corsarios.core.command.FireWeapon;
import com.dsg.corsarios.core.command.MoveShip;
import com.dsg.corsarios.core.command.PlaceShip;
import com.dsg.corsarios.core.command.RotateShip;
import com.dsg.corsarios.core.command.UseSkill;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.MapLayout;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.event.EventType;
import com.dsg.corsarios.core.model.ArenaEdge;
import com.dsg.corsarios.core.model.ArenaShipState;
import com.dsg.corsarios.core.model.ArenaState;
import com.dsg.corsarios.core.model.BoardState;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.FleetEntry;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.MatchStats;
import com.dsg.corsarios.core.model.MissionState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rng.RngService;
import com.dsg.corsarios.core.rules.ArenaMovementRules;
import com.dsg.corsarios.core.rules.BoardMovementRules;
import com.dsg.corsarios.core.rules.DamageCalculator;
import com.dsg.corsarios.core.rules.EngagementRules;
import com.dsg.corsarios.core.rules.FleetValidator;
import com.dsg.corsarios.core.rules.LineOfSight;
import com.dsg.corsarios.core.rules.MissionRules;
import com.dsg.corsarios.core.rules.RangeRules;
import com.dsg.corsarios.core.rules.WeaponRules;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Unica porta de mutacao da partida (F1-S3 tabuleiro + F1-S4 arena).
 * {@code resolve(state, cmd, config, layout)} devolve {@link Resolution} com o novo estado,
 * eventos sequenciados e {@code stateChanged}. Comando invalido emite
 * {@code CommandRejected{reasonCode, details, command}} sem mutar o estado.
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
            case MoveShip cmd -> switch (state.phase()) {
                case BOARD_TURN -> handleMoveShipBoard(state, cmd, config);
                case ARENA_TURNS -> handleMoveShipArena(state, cmd, config);
                default -> reject(state, RejectReason.FASE_INVALIDA,
                        "MOVE_SHIP apenas em BOARD_TURN ou ARENA_TURNS", "MOVE_SHIP");
            };
            case EndActivation cmd -> switch (state.phase()) {
                case BOARD_TURN -> handleEndActivationBoard(state, cmd);
                case ARENA_TURNS -> handleEndActivationArena(state, cmd, config);
                default -> reject(state, RejectReason.FASE_INVALIDA,
                        "END_ACTIVATION apenas em BOARD_TURN ou ARENA_TURNS", "END_ACTIVATION");
            };
            case EndTurn cmd -> switch (state.phase()) {
                case BOARD_TURN -> handleEndTurnBoard(state, cmd, config);
                case ARENA_TURNS -> handleEndTurnArena(state, cmd);
                default -> reject(state, RejectReason.FASE_INVALIDA,
                        "END_TURN apenas em BOARD_TURN ou ARENA_TURNS", "END_TURN");
            };
            case DeclareEngagement cmd -> handleDeclareEngagement(state, cmd, config, layout);
            case PlaceShip cmd -> handlePlaceShip(state, cmd, config);
            case RotateShip cmd -> handleRotateShipArena(state, cmd, config);
            case FireWeapon cmd -> handleFireWeaponArena(state, cmd, config);
            case UseSkill cmd -> handleUseSkillArena(state, cmd, config);
            case ConfirmResult cmd -> handleConfirmResult(state);
        };
    }

    // =================================================================== TABULEIRO (F1-S3)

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
                    Direction.N, null, List.of(), false, false, false));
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

    // ------------------------------------------------------------------ MOVE_SHIP (tabuleiro)

    private static Resolution handleMoveShipBoard(MatchState state, MoveShip cmd, GameConfig config) {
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

    // ------------------------------------------------------------------ END_ACTIVATION (tabuleiro)

    private static Resolution handleEndActivationBoard(MatchState state, EndActivation cmd) {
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

    // ------------------------------------------------------------------ DECLARE_ENGAGEMENT (tabuleiro -> arena)

    private static Resolution handleDeclareEngagement(MatchState state, DeclareEngagement cmd, GameConfig config,
                                                      MapLayout layout) {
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
        // ela e coletada ANTES da declaracao; declarar encerra a ativacao do navio no tabuleiro.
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

        // A declaracao encerra a ativacao do navio no tabuleiro e inicia a ARENA (F1-S4, D11):
        // BOARD_TURN -> ARENA_DEPLOY, ArenaState herdada do sectorBlueprint do setor de contato.
        updated = updated.withFlags(true, false);
        stats = stats.withEngagements(stats.engagements() + 1);
        next = next.withBoard(board).withShip(updated).withStats(stats);
        MatchFlow.ArenaStartOutcome arenaStart = MatchFlow.beginArena(next, updated, participants, config, layout);
        next = arenaStart.state();
        drafts.addAll(arenaStart.events());
        drafts.add(DomainEvent.draft(EventType.ActivationEnded,
                FlowPayloads.activationEnded(updated, state.round())));
        return success(state, next, drafts);
    }

    // ------------------------------------------------------------------ END_TURN (tabuleiro)

    private static Resolution handleEndTurnBoard(MatchState state, EndTurn cmd, GameConfig config) {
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

    // =================================================================== ARENA (F1-S4)

    // ------------------------------------------------------------------ PLACE_SHIP

    private static Resolution handlePlaceShip(MatchState state, PlaceShip cmd, GameConfig config) {
        if (state.phase() != MatchPhase.ARENA_DEPLOY || state.arena() == null) {
            return reject(state, RejectReason.FASE_INVALIDA, "PLACE_SHIP apenas em ARENA_DEPLOY", "PLACE_SHIP");
        }
        ArenaState arena = state.arena();
        if (arena.deploymentIndex() >= arena.deploymentOrder().size()) {
            return reject(state, RejectReason.FASE_INVALIDA, "implantacao ja concluida", "PLACE_SHIP");
        }
        String expectedId = arena.deploymentOrder().get(arena.deploymentIndex());
        if (!expectedId.equals(cmd.shipId())) {
            return reject(state, RejectReason.POSICIONAMENTO_INVALIDO,
                    "navio fora da ordem de implantacao: esperado " + expectedId, "PLACE_SHIP");
        }
        ArenaShipState as = arena.findShip(cmd.shipId()).orElse(null);
        ShipState ship = state.findShip(cmd.shipId()).orElse(null);
        if (as == null || ship == null || ship.sunk()) {
            return reject(state, RejectReason.NAVIO_FORA_DA_ARENA, "navio invalido na implantacao: " + cmd.shipId(),
                    "PLACE_SHIP");
        }
        if (cmd.edge() == null) {
            return reject(state, RejectReason.POSICIONAMENTO_INVALIDO, "borda obrigatoria", "PLACE_SHIP");
        }
        boolean isDefender = ship.owner() == arena.defenderPlayer();
        ArenaEdge newEdge = arena.defenderEdge();
        if (isDefender) {
            if (newEdge == null) {
                newEdge = cmd.edge();
            } else if (newEdge != cmd.edge()) {
                return reject(state, RejectReason.POSICIONAMENTO_INVALIDO,
                        "defensor deve manter a borda escolhida " + newEdge, "PLACE_SHIP");
            }
        } else {
            if (newEdge == null) {
                return reject(state, RejectReason.POSICIONAMENTO_INVALIDO,
                        "defensor deve escolher a borda primeiro", "PLACE_SHIP");
            }
            if (cmd.edge() != newEdge.opposite()) {
                return reject(state, RejectReason.POSICIONAMENTO_INVALIDO,
                        "atacante deve implantar na borda oposta " + newEdge.opposite(), "PLACE_SHIP");
            }
        }
        Sector cell = cmd.cell();
        if (cell == null || !arena.inBounds(cell)) {
            return reject(state, RejectReason.POSICIONAMENTO_INVALIDO, "celula fora da arena", "PLACE_SHIP");
        }
        int deployRows = config.arena().deployRows();
        if (!cmd.edge().inDeployZone(cell, arena.size(), deployRows)) {
            return reject(state, RejectReason.POSICIONAMENTO_INVALIDO,
                    "celula fora das " + deployRows + " fileiras da borda " + cmd.edge(), "PLACE_SHIP");
        }
        GameConfig.TerrainSpec spec = config.terrain().get(arena.terrainAt(cell));
        if (spec != null && Boolean.TRUE.equals(spec.impassable())) {
            return reject(state, RejectReason.POSICIONAMENTO_INVALIDO,
                    "celula intransponivel (" + arena.terrainAt(cell) + "): " + cell, "PLACE_SHIP");
        }
        if (cmd.proa() == null) {
            return reject(state, RejectReason.POSICIONAMENTO_INVALIDO, "proa obrigatoria", "PLACE_SHIP");
        }
        for (ArenaShipState other : arena.ships()) {
            if (!other.shipId().equals(as.shipId()) && other.pos() != null && other.pos().equals(cell)) {
                return reject(state, RejectReason.POSICIONAMENTO_INVALIDO, "celula ocupada: " + cell, "PLACE_SHIP");
            }
        }

        int newIndex = arena.deploymentIndex() + 1;
        ArenaState newArena = arena.withDeployment(newEdge, newIndex).withShip(as.withPos(cell, cmd.proa()));
        List<DomainEvent> drafts = new ArrayList<>();
        drafts.add(DomainEvent.draft(EventType.ShipPlaced,
                FlowPayloads.shipPlacedArena(ship.id(), ship.owner(), cmd.edge(), cell, cmd.proa())));

        MatchState next;
        if (newIndex >= newArena.deploymentOrder().size()) {
            List<ArenaShipState> resetShips = new ArrayList<>(newArena.ships().size());
            for (ArenaShipState s : newArena.ships()) {
                resetShips.add(s.owner() == newArena.attackerPlayer() ? s.withTurnStartReset() : s);
            }
            newArena = newArena.withShips(resetShips)
                    .withActivePlayer(newArena.attackerPlayer())
                    .withRoundAndTurns(1, 0);
            drafts.add(DomainEvent.draft(EventType.DeployPhaseChanged,
                    FlowPayloads.deployPhaseChanged("ARENA_DEPLOY", "ARENA_TURNS")));
            drafts.add(DomainEvent.draft(EventType.TurnStarted, FlowPayloads.turnStarted(1, newArena.attackerPlayer())));
            next = state.withArena(newArena)
                    .withPhase(MatchPhase.ARENA_TURNS, state.round(), state.initiativePlayer(), newArena.attackerPlayer());
        } else {
            String nextShipId = newArena.deploymentOrder().get(newIndex);
            int nextOwner = newArena.findShip(nextShipId).map(ArenaShipState::owner)
                    .orElseThrow(() -> new IllegalStateException("navio ausente no roster: " + nextShipId));
            newArena = newArena.withActivePlayer(nextOwner);
            next = state.withArena(newArena).withActive(nextOwner, null);
        }
        return success(state, next, drafts);
    }

    // ------------------------------------------------------------------ MOVE_SHIP (arena)

    private static Resolution handleMoveShipArena(MatchState state, MoveShip cmd, GameConfig config) {
        if (state.phase() != MatchPhase.ARENA_TURNS || state.arena() == null) {
            return reject(state, RejectReason.FASE_INVALIDA, "MOVE_SHIP de arena apenas em ARENA_TURNS", "MOVE_SHIP");
        }
        ArenaShipCheck check = checkArenaShipForActivation(state, cmd.shipId());
        if (check.rejection() != null) {
            return reject(state, check.rejection(), check.details(), "MOVE_SHIP");
        }
        List<Sector> path = cmd.path();
        if (path.isEmpty()) {
            return reject(state, RejectReason.MOVIMENTO_INVALIDO, "caminho vazio", "MOVE_SHIP");
        }
        ActivationStart start = ensureArenaActivation(state, check.arenaShip(), check.ship(), config);
        MatchState work = start.state();
        ArenaShipState as = start.arenaShip();
        ArenaState arena = work.arena();
        int steps = path.size();
        if (as.movementSpent() + steps > as.apMoveMax()) {
            return reject(state, RejectReason.MOVIMENTO_INVALIDO,
                    "movimento de " + steps + " PA excede o PA de movimento maximo restante "
                            + (as.apMoveMax() - as.movementSpent()), "MOVE_SHIP");
        }
        if (steps > as.apRemaining()) {
            return reject(state, RejectReason.PA_INSUFICIENTE,
                    "movimento de " + steps + " PA excede o PA restante " + as.apRemaining(), "MOVE_SHIP");
        }
        Predicate<Sector> passable = ArenaMovementRules.passable(arena.cells(), arena.size(), config);
        Set<Sector> occupied = occupiedArenaCells(work, as.shipId());
        Sector current = as.pos();
        for (Sector step : path) {
            if (step == null || !arena.inBounds(step)) {
                return reject(state, RejectReason.MOVIMENTO_INVALIDO, "celula fora da arena", "MOVE_SHIP");
            }
            if (!passable.test(step)) {
                return reject(state, RejectReason.MOVIMENTO_INVALIDO,
                        "celula intransponivel (" + arena.terrainAt(step) + "): " + step, "MOVE_SHIP");
            }
            if (!BoardMovementRules.areAdjacent(current, step)) {
                return reject(state, RejectReason.MOVIMENTO_INVALIDO,
                        "passo nao adjacente de " + current + " para " + step, "MOVE_SHIP");
            }
            if (occupied.contains(step)) {
                return reject(state, RejectReason.MOVIMENTO_INVALIDO, "celula ocupada por outro navio: " + step,
                        "MOVE_SHIP");
            }
            current = step;
        }
        List<DomainEvent> drafts = new ArrayList<>(start.drafts());
        ArenaShipState moved = as.withMoved(current, steps);
        drafts.add(DomainEvent.draft(EventType.ShipMoved,
                FlowPayloads.shipMoved(check.ship(), as.pos(), current, steps)));
        drafts.add(DomainEvent.draft(EventType.APSpent,
                FlowPayloads.apSpent(moved.shipId(), steps, moved.apRemaining())));
        MatchState next = work.withArena(arena.withShip(moved))
                .withStats(work.stats().withMoves(work.stats().moves() + 1));
        return success(state, next, drafts);
    }

    // ------------------------------------------------------------------ ROTATE_SHIP (arena)

    private static Resolution handleRotateShipArena(MatchState state, RotateShip cmd, GameConfig config) {
        if (state.phase() != MatchPhase.ARENA_TURNS || state.arena() == null) {
            return reject(state, RejectReason.FASE_INVALIDA, "ROTATE_SHIP apenas em ARENA_TURNS", "ROTATE_SHIP");
        }
        if (cmd.delta90() != 1 && cmd.delta90() != -1) {
            return reject(state, RejectReason.ROTACAO_INVALIDA, "delta90 deve ser +1 ou -1: " + cmd.delta90(),
                    "ROTATE_SHIP");
        }
        ArenaShipCheck check = checkArenaShipForActivation(state, cmd.shipId());
        if (check.rejection() != null) {
            return reject(state, check.rejection(), check.details(), "ROTATE_SHIP");
        }
        ActivationStart start = ensureArenaActivation(state, check.arenaShip(), check.ship(), config);
        MatchState work = start.state();
        ArenaShipState as = start.arenaShip();
        ArenaMovementRules.RotationResult rot = ArenaMovementRules.rotate(as.bow(), cmd.delta90(),
                as.freeRotationUsed());
        if (rot.paCost() > as.apRemaining()) {
            return reject(state, RejectReason.PA_INSUFICIENTE,
                    "giro custa " + rot.paCost() + " PA e restam " + as.apRemaining(), "ROTATE_SHIP");
        }
        List<DomainEvent> drafts = new ArrayList<>(start.drafts());
        ArenaShipState rotated = as.withRotated(rot.newBow(), rot.paCost(), rot.freeRotationUsed());
        drafts.add(DomainEvent.draft(EventType.ShipRotated,
                FlowPayloads.shipRotated(as.shipId(), check.ship().owner(), as.bow(), rot.newBow(), cmd.delta90(),
                        rot.paCost())));
        if (rot.paCost() > 0) {
            drafts.add(DomainEvent.draft(EventType.APSpent,
                    FlowPayloads.apSpent(rotated.shipId(), rot.paCost(), rotated.apRemaining())));
        }
        MatchState next = work.withArena(work.arena().withShip(rotated));
        return success(state, next, drafts);
    }

    // ------------------------------------------------------------------ USE_SKILL (arena)

    private static Resolution handleUseSkillArena(MatchState state, UseSkill cmd, GameConfig config) {
        if (state.phase() != MatchPhase.ARENA_TURNS || state.arena() == null) {
            return reject(state, RejectReason.FASE_INVALIDA, "USE_SKILL apenas em ARENA_TURNS", "USE_SKILL");
        }
        ArenaShipCheck check = checkArenaShipForActivation(state, cmd.shipId());
        if (check.rejection() != null) {
            return reject(state, check.rejection(), check.details(), "USE_SKILL");
        }
        ShipState ship = check.ship();
        int slot = cmd.skillSlot();
        if (slot < 0 || slot >= ship.skillIds().size()) {
            return reject(state, RejectReason.SLOT_INVALIDO, "slot de skill invalido: " + slot, "USE_SKILL");
        }
        String skillId = ship.skillIds().get(slot);
        if (!"manobra_evasao".equals(skillId)) {
            return reject(state, RejectReason.HABILIDADE_NAO_SUPORTADA,
                    "F1 suporta apenas Manobra de Evasao; skill no slot: " + skillId, "USE_SKILL");
        }
        GameConfig.SkillSpec skill = config.skills() == null ? null : config.skills().get(skillId);
        if (skill == null) {
            return reject(state, RejectReason.HABILIDADE_NAO_SUPORTADA, "skill ausente na config: " + skillId,
                    "USE_SKILL");
        }
        ActivationStart start = ensureArenaActivation(state, check.arenaShip(), ship, config);
        MatchState work = start.state();
        ArenaShipState as = start.arenaShip();
        if (as.evasionUsedThisTurn()) {
            return reject(state, RejectReason.USO_ESGOTADO, "Evasao ja usada neste turno", "USE_SKILL");
        }
        int paCost = skill.apCost();
        if (as.apRemaining() < paCost) {
            return reject(state, RejectReason.PA_INSUFICIENTE,
                    "skill custa " + paCost + " PA e restam " + as.apRemaining(), "USE_SKILL");
        }
        int defense = DamageCalculator.evasionDefense(config);
        ArenaShipState used = as.withAp(as.apRemaining() - paCost).withEvasionActivated();
        List<DomainEvent> drafts = new ArrayList<>(start.drafts());
        drafts.add(DomainEvent.draft(EventType.SkillUsed,
                FlowPayloads.skillUsed(as.shipId(), ship.owner(), slot, skillId)));
        drafts.add(DomainEvent.draft(EventType.EvasionApplied,
                FlowPayloads.evasionApplied(as.shipId(), defense, "inicio_do_proximo_turno_do_navio")));
        drafts.add(DomainEvent.draft(EventType.APSpent,
                FlowPayloads.apSpent(used.shipId(), paCost, used.apRemaining())));
        MatchState next = work.withArena(work.arena().withShip(used));
        return success(state, next, drafts);
    }

    // ------------------------------------------------------------------ FIRE_WEAPON (arena)

    private static Resolution handleFireWeaponArena(MatchState state, FireWeapon cmd, GameConfig config) {
        if (state.phase() != MatchPhase.ARENA_TURNS || state.arena() == null) {
            return reject(state, RejectReason.FASE_INVALIDA, "FIRE_WEAPON apenas em ARENA_TURNS", "FIRE_WEAPON");
        }
        ArenaShipCheck check = checkArenaShipForActivation(state, cmd.shipId());
        if (check.rejection() != null) {
            return reject(state, check.rejection(), check.details(), "FIRE_WEAPON");
        }
        ShipState ship = check.ship();
        int slot = cmd.weaponSlot();
        if (slot < 0 || slot >= ship.weaponIds().size()) {
            return reject(state, RejectReason.SLOT_INVALIDO, "slot de arma invalido: " + slot, "FIRE_WEAPON");
        }
        String weaponId = ship.weaponIds().get(slot);
        if (!WeaponRules.isSupportedF1(weaponId)) {
            return reject(state, RejectReason.ARMA_NAO_SUPORTADA,
                    "arma fora do subconjunto F1 (apenas canhao_leve e morteiro): " + weaponId, "FIRE_WEAPON");
        }
        GameConfig.WeaponSpec weapon = config.weapons() == null ? null : config.weapons().get(weaponId);
        if (weapon == null) {
            return reject(state, RejectReason.ARMA_NAO_SUPORTADA, "arma ausente na config: " + weaponId,
                    "FIRE_WEAPON");
        }
        ActivationStart start = ensureArenaActivation(state, check.arenaShip(), ship, config);
        MatchState work = start.state();
        ArenaShipState as = start.arenaShip();
        ArenaState arena = work.arena();
        if (as.weaponFiredThisTurn().get(slot)) {
            return reject(state, RejectReason.ARMA_JA_DISPARADA, "arma do slot " + slot + " ja disparou neste turno",
                    "FIRE_WEAPON");
        }
        int paCost = weapon.apCost();
        if (as.apRemaining() < paCost) {
            return reject(state, RejectReason.PA_INSUFICIENTE,
                    "arma custa " + paCost + " PA e restam " + as.apRemaining(), "FIRE_WEAPON");
        }
        Sector targetCell = cmd.targetCell();
        boolean arc = WeaponRules.isArc(weapon);
        List<ArenaShipState> targets;
        if (arc) {
            if (targetCell == null || !arena.inBounds(targetCell)) {
                return reject(state, RejectReason.ALVO_FORA_DE_ALCANCE, "celula-alvo fora da arena", "FIRE_WEAPON");
            }
            if (!RangeRules.inWeaponRange(as.pos(), targetCell, weapon, false, config)) {
                return reject(state, RejectReason.ALVO_FORA_DE_ALCANCE,
                        "celula-alvo fora do alcance " + RangeRules.effectiveRange(weapon, false, config),
                        "FIRE_WEAPON");
            }
            targets = WeaponRules.areaTargets(arena, work.ships(), targetCell, weapon.aoe());
        } else {
            if (targetCell == null) {
                return reject(state, RejectReason.ALVO_INVALIDO, "celula-alvo obrigatoria", "FIRE_WEAPON");
            }
            Optional<ArenaShipState> targetOpt = WeaponRules.directTarget(arena, work.ships(), targetCell,
                    arena.activePlayer());
            if (targetOpt.isEmpty()) {
                return reject(state, RejectReason.ALVO_INVALIDO,
                        "tiro direto exige navio inimigo vivo na celula-alvo: " + targetCell, "FIRE_WEAPON");
            }
            if (!RangeRules.inWeaponRange(as.pos(), targetCell, weapon, false, config)) {
                return reject(state, RejectReason.ALVO_FORA_DE_ALCANCE,
                        "alvo a " + RangeRules.chebyshev(as.pos(), targetCell) + " celulas; alcance "
                                + RangeRules.effectiveRange(weapon, false, config), "FIRE_WEAPON");
            }
            if (WeaponRules.requiresLineOfSight(weapon)) {
                LineOfSight.Result los = LineOfSight.between(as.pos(), targetCell, arena.size(), arena.cells(),
                        config);
                if (!los.visible()) {
                    return reject(state, RejectReason.LOS_BLOQUEADA,
                            "linha de visao bloqueada por " + los.blockedBy() + " em " + los.blockingCells(),
                            "FIRE_WEAPON");
                }
            }
            targets = List.of(targetOpt.get());
        }

        List<DomainEvent> drafts = new ArrayList<>(start.drafts());
        ArenaShipState afterShot = as.withAp(as.apRemaining() - paCost).withWeaponFired(slot);
        work = work.withArena(work.arena().withShip(afterShot));
        drafts.add(DomainEvent.draft(EventType.WeaponFired,
                FlowPayloads.weaponFired(as.shipId(), ship.owner(), slot, weaponId, targetCell, paCost)));
        drafts.add(DomainEvent.draft(EventType.APSpent,
                FlowPayloads.apSpent(afterShot.shipId(), paCost, afterShot.apRemaining())));

        for (ArenaShipState targetArena : targets) {
            ShipState targetShip = work.findShip(targetArena.shipId()).orElseThrow();
            if (targetShip.sunk()) {
                continue;
            }
            ArenaShipState currentTargetArena = work.arena().findShip(targetArena.shipId()).orElseThrow();
            ShipState currentShooter = work.findShip(ship.id()).orElseThrow();
            WeaponRules.Hit hit = WeaponRules.computeHit(currentShooter, weaponId, weapon, work.arena(),
                    currentTargetArena, targetShip, config);
            ShipState damaged = hit.sunk()
                    ? targetShip.withHull(hit.hpAfter()).withSunk(true)
                    : targetShip.withHull(hit.hpAfter());
            // shipsSunk e contabilizado na colheita da arena (removed.size()) para nao contar em dobro.
            MatchStats hitStats = work.stats()
                    .withDamageDealt(work.stats().damageDealt() + (hit.hpBefore() - hit.hpAfter()));
            work = work.withShip(damaged).withStats(hitStats);
            // Todas as cargas de Brace do alvo sao consumidas no ataque recebido, mesmo com dano 0.
            work = work.withArena(work.arena().withShip(currentTargetArena.withBrace(0)));
            drafts.add(DomainEvent.draft(EventType.DamageApplied,
                    FlowPayloads.damageApplied(hit, ship.id())));
            if (hit.sunk()) {
                drafts.add(DomainEvent.draft(EventType.ShipSunk,
                        FlowPayloads.shipSunk(hit.targetShipId(), hit.owner(), hit.cell())));
            }
        }

        // Caso extremo: Morteiro atinge o proprio atirador na area 3x3 e o afunda durante a ativacao.
        ShipState shooterAfter = work.findShip(ship.id()).orElseThrow();
        if (shooterAfter.sunk() && ship.id().equals(work.activeShipId())) {
            work = work.withActive(work.activePlayer(), null);
        }

        // Fim da arena: um lado com 0 navios vivos em arena -> ARENA_HARVEST + ArenaEnded (F1-S5
        // fara o retorno/colheita; aqui o estado ARENA_HARVEST fica modelado como gancho/stub).
        int alive0 = aliveInArena(work, 0);
        int alive1 = aliveInArena(work, 1);
        if (alive0 == 0 || alive1 == 0) {
            int arenaWinner = (alive0 == 0 && alive1 == 0) ? -1 : (alive0 == 0 ? 1 : 0);
            String arenaReason = (alive0 == 0 && alive1 == 0) ? "AMBOS_ANULADOS" : "FROTA_ANULADA";
            int arenaRound = work.arena().round();
            drafts.add(DomainEvent.draft(EventType.ArenaEnded,
                    FlowPayloads.of("winner", arenaWinner, "reason", arenaReason, "round", arenaRound)));
            // ARENA_HARVEST -> colheita/retorno deterministico (F1-S5): limpa ArenaState e vai a
            // BOARD_TURN (mesmo jogador ativo) ou RESULT.
            work = work.withPhase(MatchPhase.ARENA_HARVEST, state.round(), state.initiativePlayer(),
                    work.activePlayer()).withActive(work.activePlayer(), null);
            MatchFlow.HarvestOutcome harvest = MatchFlow.harvestArena(work, arenaWinner, arenaReason, config);
            work = harvest.state();
            drafts.addAll(harvest.events());
        }
        return success(state, work, drafts);
    }

    // ------------------------------------------------------------------ END_ACTIVATION (arena)

    private static Resolution handleEndActivationArena(MatchState state, EndActivation cmd, GameConfig config) {
        if (state.phase() != MatchPhase.ARENA_TURNS || state.arena() == null) {
            return reject(state, RejectReason.FASE_INVALIDA, "END_ACTIVATION de arena apenas em ARENA_TURNS",
                    "END_ACTIVATION");
        }
        ArenaShipCheck check = checkArenaShipForActivation(state, cmd.shipId());
        if (check.rejection() != null) {
            return reject(state, check.rejection(), check.details(), "END_ACTIVATION");
        }
        ActivationStart start = ensureArenaActivation(state, check.arenaShip(), check.ship(), config);
        MatchState work = start.state();
        ArenaShipState as = start.arenaShip();
        int unusedPa = as.apRemaining();
        ArenaShipState ended = as.withEndActivation(unusedPa);
        List<DomainEvent> drafts = new ArrayList<>(start.drafts());
        if (unusedPa > 0) {
            drafts.add(DomainEvent.draft(EventType.BraceGained,
                    FlowPayloads.braceGained(as.shipId(), check.ship().owner(), unusedPa)));
        }
        drafts.add(DomainEvent.draft(EventType.ActivationEnded,
                FlowPayloads.activationEnded(check.ship(), work.arena().round())));
        MatchState next = work.withArena(work.arena().withShip(ended))
                .withActive(work.arena().activePlayer(), null);
        return success(state, next, drafts);
    }

    // ------------------------------------------------------------------ END_TURN (arena)

    private static Resolution handleEndTurnArena(MatchState state, EndTurn cmd) {
        if (state.phase() != MatchPhase.ARENA_TURNS || state.arena() == null) {
            return reject(state, RejectReason.FASE_INVALIDA, "END_TURN de arena apenas em ARENA_TURNS", "END_TURN");
        }
        ArenaState arena = state.arena();
        if (cmd.player() != 0 && cmd.player() != 1) {
            return reject(state, RejectReason.JOGADOR_INVALIDO, "player deve ser 0 ou 1: " + cmd.player(), "END_TURN");
        }
        if (cmd.player() != arena.activePlayer()) {
            return reject(state, RejectReason.JOGADOR_INVALIDO,
                    "nao e o turno do jogador " + cmd.player() + " na arena (ativo: " + arena.activePlayer() + ")",
                    "END_TURN");
        }
        if (state.activeShipId() != null) {
            return reject(state, RejectReason.ATIVACAO_EM_ANDAMENTO,
                    "encerre a ativacao de " + state.activeShipId() + " antes de encerrar o turno", "END_TURN");
        }
        int player = arena.activePlayer();
        List<DomainEvent> drafts = new ArrayList<>();
        drafts.add(DomainEvent.draft(EventType.TurnEnded, FlowPayloads.turnEnded(arena.round(), player)));
        int nextPlayer;
        int nextRound;
        if (player == arena.attackerPlayer()) {
            nextPlayer = arena.defenderPlayer();
            nextRound = arena.round();
        } else {
            nextPlayer = arena.attackerPlayer();
            nextRound = arena.round() + 1;
        }
        List<ArenaShipState> resetShips = new ArrayList<>(arena.ships().size());
        for (ArenaShipState a : arena.ships()) {
            // Inicio do turno do proximo jogador: expira Evasao ativa e zera flags/PA por turno.
            resetShips.add(a.owner() == nextPlayer ? a.withTurnStartReset() : a);
        }
        ArenaState nextArena = arena.withShips(resetShips)
                .withRoundAndTurns(nextRound, arena.turnsTaken() + 1)
                .withActivePlayer(nextPlayer);
        drafts.add(DomainEvent.draft(EventType.TurnStarted, FlowPayloads.turnStarted(nextRound, nextPlayer)));
        MatchState next = state.withArena(nextArena).withActive(nextPlayer, null);
        return success(state, next, drafts);
    }

    // =================================================================== INFRAESTRUTURA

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

    private record ArenaShipCheck(ShipState ship, ArenaShipState arenaShip, RejectReason rejection, String details) {
        static ArenaShipCheck ok(ShipState ship, ArenaShipState arenaShip) {
            return new ArenaShipCheck(ship, arenaShip, null, null);
        }

        static ArenaShipCheck fail(RejectReason reason, String details) {
            return new ArenaShipCheck(null, null, reason, details);
        }
    }

    /** Validacoes comuns de comando de navio na arena (roster, dono, ativacao do turno). */
    private static ArenaShipCheck checkArenaShipForActivation(MatchState state, String shipId) {
        ArenaState arena = state.arena();
        if (arena == null) {
            return ArenaShipCheck.fail(RejectReason.FASE_INVALIDA, "sem arena ativa");
        }
        if (state.phase() != MatchPhase.ARENA_TURNS) {
            return ArenaShipCheck.fail(RejectReason.FASE_INVALIDA, "acao apenas em ARENA_TURNS");
        }
        ShipState ship = state.findShip(shipId).orElse(null);
        ArenaShipState as = arena.findShip(shipId).orElse(null);
        if (ship == null || as == null || ship.sunk()) {
            return ArenaShipCheck.fail(RejectReason.NAVIO_FORA_DA_ARENA,
                    "navio inexistente, afundado ou fora da arena: " + shipId);
        }
        if (as.pos() == null) {
            return ArenaShipCheck.fail(RejectReason.NAVIO_FORA_DA_ARENA, "navio ainda nao implantado: " + shipId);
        }
        if (ship.owner() != arena.activePlayer()) {
            return ArenaShipCheck.fail(RejectReason.NAVIO_NAO_PERTENCE_AO_JOGADOR,
                    "navio " + shipId + " nao pertence ao jogador ativo da arena " + arena.activePlayer());
        }
        if (as.activatedThisTurn()) {
            return ArenaShipCheck.fail(RejectReason.NAVIO_JA_ATIVADO,
                    "navio ja ativado neste turno da arena: " + shipId);
        }
        if (state.activeShipId() != null && !state.activeShipId().equals(shipId)) {
            return ArenaShipCheck.fail(RejectReason.ATIVACAO_EM_ANDAMENTO,
                    "ativacao em andamento com " + state.activeShipId());
        }
        return ArenaShipCheck.ok(ship, as);
    }

    private record ActivationStart(MatchState state, ArenaShipState arenaShip, List<DomainEvent> drafts) {
    }

    /**
     * Inicia a ativacao do navio na arena (se ainda nao iniciada): PA_turno = PA_Base + bonus,
     * PA_movimento_max = min(PA_Base, max(0, Velame - Sobrecarga)), zera giro gratis/gasto de
     * movimento e expira o Brace da ativacao anterior.
     */
    private static ActivationStart ensureArenaActivation(MatchState state, ArenaShipState as, ShipState ship,
                                                         GameConfig config) {
        if (state.activeShipId() != null) {
            return new ActivationStart(state, as, List.of());
        }
        GameConfig.ShipSpec spec = config.ships() == null ? null : config.ships().get(ship.classId());
        if (spec == null) {
            throw new IllegalStateException("casco ausente na config: " + ship.classId());
        }
        ArenaState arena = state.arena();
        int apTotal = ArenaMovementRules.paTotal(spec, as.apBonus());
        int apMoveMax = ArenaMovementRules.paMoveMax(spec, ship.sail(), as.overload());
        ArenaShipState started = as.withActivationStart(apTotal, apMoveMax);
        ArenaState newArena = arena.withShip(started);
        List<DomainEvent> drafts = new ArrayList<>();
        drafts.add(DomainEvent.draft(EventType.ActivationStarted,
                FlowPayloads.activationStarted(ship, arena.round())));
        MatchState next = state.withArena(newArena).withActive(arena.activePlayer(), ship.id());
        return new ActivationStart(next, started, drafts);
    }

    private static Set<Sector> occupiedArenaCells(MatchState state, String exceptShipId) {
        Set<Sector> occupied = new HashSet<>();
        for (ArenaShipState other : state.arena().ships()) {
            if (other.shipId().equals(exceptShipId) || other.pos() == null) {
                continue;
            }
            ShipState ship = state.findShip(other.shipId()).orElse(null);
            if (ship != null && ship.alive()) {
                occupied.add(other.pos());
            }
        }
        return occupied;
    }

    private static int aliveInArena(MatchState state, int owner) {
        int count = 0;
        for (ArenaShipState as : state.arena().ships()) {
            if (as.owner() != owner || as.pos() == null) {
                continue;
            }
            ShipState ship = state.findShip(as.shipId()).orElse(null);
            if (ship != null && ship.alive()) {
                count++;
            }
        }
        return count;
    }

    private static Resolution handleConfirmResult(MatchState state) {
        if (state.phase() != MatchPhase.RESULT) {
            return reject(state, RejectReason.RESULTADO_NAO_DISPONIVEL,
                    "CONFIRM_RESULT apenas em RESULT", "CONFIRM_RESULT");
        }
        List<DomainEvent> drafts = new ArrayList<>();
        drafts.add(DomainEvent.draft(EventType.MatchClosed, FlowPayloads.matchClosed(state.winner(), state.round())));
        return success(state, state, drafts);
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
            case PlaceShip ignored -> "PLACE_SHIP";
            case RotateShip ignored -> "ROTATE_SHIP";
            case FireWeapon ignored -> "FIRE_WEAPON";
            case UseSkill ignored -> "USE_SKILL";
        };
    }
}
