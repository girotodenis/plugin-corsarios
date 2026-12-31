package com.dsg.corsarios.core.flow;

import com.dsg.corsarios.core.command.BuildFleet;
import com.dsg.corsarios.core.command.ConfirmResult;
import com.dsg.corsarios.core.command.DeclareEngagement;
import com.dsg.corsarios.core.command.EndActivation;
import com.dsg.corsarios.core.command.EndTurn;
import com.dsg.corsarios.core.command.MoveShip;
import com.dsg.corsarios.core.command.PlaceShip;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.TestStates;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.event.EventType;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.EngagementRules;
import com.dsg.corsarios.core.rules.FleetValidator.ShipSelection;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ActionResolverTest {

    private static final GameConfig CONFIG = TestStates.CONFIG;

    private static List<EventType> types(Resolution r) {
        return r.events().stream().map(DomainEvent::type).toList();
    }

    private static Resolution rejected(MatchState state, com.dsg.corsarios.core.command.Command cmd, RejectReason expected) {
        Resolution r = TestStates.resolve(state, cmd);
        assertTrue(r.rejected(), "comando deveria ser rejeitado");
        assertFalse(r.stateChanged());
        assertSame(state, r.state(), "comando invalido nao pode trocar a instancia do estado");
        assertEquals(1, r.events().size());
        DomainEvent e = r.events().get(0);
        assertEquals(EventType.CommandRejected, e.type());
        assertEquals(expected.name(), e.get("reasonCode"));
        assertEquals(state.eventSeq() + 1L, e.seq());
        assertEquals(StateHash.of(state), StateHash.of(r.state()));
        return r;
    }

    // ------------------------------------------------------------------ BUILD_FLEET / BOARD_SETUP

    @Test
    void buildFleetValidaECriaNavesSemPosicao() {
        MatchState s = MatchState.initial(1L, "layout_01");
        Resolution r = TestStates.apply(s, new BuildFleet(0, List.of(TestStates.escuna())));
        assertTrue(r.stateChanged());
        MatchState next = r.state();
        assertEquals(MatchPhase.FLEET_BUILD, next.phase());
        assertEquals(1, next.fleetOf(0).size());
        assertEquals(0, next.fleetOf(1).size());
        assertEquals(List.of(EventType.FleetValidated), types(r));
        DomainEvent fv = r.events().get(0);
        assertEquals(0, fv.get("player"));
        assertEquals(20, fv.get("totalCost"));
        assertEquals(List.of("p0_escuna_1"), fv.get("shipIds"));
        ShipState ship = next.findShip("p0_escuna_1").orElseThrow();
        assertEquals(0, ship.owner());
        assertEquals("escuna", ship.classId());
        assertEquals("Escuna", ship.name());
        assertEquals(28, ship.hull());
        assertEquals(28, ship.hullMax());
        assertEquals(6, ship.sail());
        assertEquals(6, ship.sailMax());
        assertEquals(null, ship.boardPos());
        assertEquals(List.of("canhao_leve"), ship.weaponIds());
        assertEquals(List.of("manobra_evasao"), ship.skillIds());
        assertFalse(ship.activatedThisTurn());
        assertNotEquals(StateHash.of(s), StateHash.of(next));
        assertEquals(1L, next.eventSeq());
    }

    @Test
    void segundoBuildFleetCompletaOSetupEIniciaOTurno() {
        MatchState s = MatchState.initial(1L, "layout_01");
        Resolution r1 = TestStates.apply(s, new BuildFleet(0, List.of(TestStates.escuna())));
        Resolution r2 = TestStates.apply(r1.state(), new BuildFleet(1, List.of(TestStates.escuna())));
        MatchState st = r2.state();
        assertEquals(MatchPhase.BOARD_TURN, st.phase());
        assertEquals(1, st.round());
        assertEquals(0, st.initiativePlayer(), "seed 1: iniciativa de P0");
        assertEquals(0, st.activePlayer());
        assertEquals(null, st.activeShipId());
        assertEquals(1, st.fleets().get(0).size());
        assertEquals(1, st.fleets().get(1).size());
        assertEquals(List.of("p0_escuna_1", "p1_escuna_1"), st.ships().stream().map(ShipState::id).toList());
        assertEquals(new Sector(4, 8), st.findShip("p0_escuna_1").orElseThrow().boardPos());
        assertEquals(Direction.N, st.findShip("p0_escuna_1").orElseThrow().bowHeading());
        assertEquals(new Sector(4, 0), st.findShip("p1_escuna_1").orElseThrow().boardPos());
        assertEquals(Direction.S, st.findShip("p1_escuna_1").orElseThrow().bowHeading());
        assertEquals(9, st.board().size());
        assertEquals(81, st.board().sectors().size());
        assertEquals(2, st.board().missions().size());
        assertEquals(new Sector(4, 4), st.board().lighthouseSector());
        assertEquals(1L, st.rngCounters().get("board_init"));
        assertEquals(2L, st.rngCounters().get("mission_spawn"));
        assertEquals(2, st.stats().missionsSpawned());
        assertEquals(0, st.stats().moves());
        assertEquals(0, st.stats().missionsCollected());
        assertEquals(0, st.stats().engagements());

        List<EventType> types = types(r2);
        assertEquals(List.of(EventType.FleetValidated, EventType.ShipPlaced, EventType.ShipPlaced,
                EventType.MissionSpawned, EventType.MissionSpawned, EventType.TurnStarted), types);
        // Sequencia monotona continua entre resolucoes.
        assertEquals(1L, r1.events().get(0).seq());
        long expectedSeq = 2L;
        for (DomainEvent e : r2.events()) {
            assertEquals(expectedSeq++, e.seq());
        }
        assertEquals(st.eventSeq(), 7L);
        assertEquals(new Sector(7, 4), st.board().missions().get(0).sector());
        assertEquals(new Sector(0, 8), st.board().missions().get(1).sector());
    }

    @Test
    void buildFleetRejeicoesNaoMutamEstado() {
        MatchState initial = MatchState.initial(1L, "layout_01");
        rejected(initial, new BuildFleet(-1, List.of(TestStates.escuna())), RejectReason.JOGADOR_INVALIDO);
        rejected(initial, new BuildFleet(2, List.of(TestStates.escuna())), RejectReason.JOGADOR_INVALIDO);
        rejected(initial, new BuildFleet(0, List.of(TestStates.escuna(List.of(), List.of()))),
                RejectReason.FROTA_INVALIDA);
        rejected(initial, new BuildFleet(0, List.of(
                new ShipSelection("navio_fantasma", List.of("canhao_leve"), List.of()))), RejectReason.FROTA_INVALIDA);

        MatchState afterP0 = TestStates.apply(initial, new BuildFleet(0, List.of(TestStates.escuna()))).state();
        Resolution dup = rejected(afterP0, new BuildFleet(0, List.of(TestStates.escuna())),
                RejectReason.FROTA_JA_DEFINIDA);
        assertEquals("FROTA_JA_DEFINIDA", dup.events().get(0).get("reasonCode"));
        assertEquals("BUILD_FLEET", dup.events().get(0).get("command"));

        MatchState board = TestStates.board1v1(1L);
        rejected(board, new BuildFleet(0, List.of(TestStates.escuna())), RejectReason.FASE_INVALIDA);
    }

    // ------------------------------------------------------------------ MOVE_SHIP / END_ACTIVATION

    @Test
    void moveShipValidoIniciaAtivacaoEGiraFlags() {
        MatchState s = TestStates.board1v1(1L); // P0 em (4,8)
        Resolution r = TestStates.apply(s, new MoveShip("p0_escuna_1", List.of(new Sector(4, 7))));
        assertEquals(List.of(EventType.ActivationStarted, EventType.ShipMoved), types(r));
        MatchState next = r.state();
        ShipState ship = next.findShip("p0_escuna_1").orElseThrow();
        assertEquals(new Sector(4, 7), ship.boardPos());
        assertTrue(ship.movedThisActivation());
        assertFalse(ship.activatedThisTurn());
        assertEquals("p0_escuna_1", next.activeShipId());
        assertEquals(0, next.activePlayer());
        assertEquals(1, next.stats().moves());
        DomainEvent moved = r.events().get(1);
        assertEquals("p0_escuna_1", moved.get("shipId"));
        assertEquals(1, moved.get("steps"));
        assertEquals(Map.of("x", 4, "y", 8), moved.get("from"));
        assertEquals(Map.of("x", 4, "y", 7), moved.get("to"));

        // Segundo movimento na mesma ativacao: rejeitado.
        rejected(next, new MoveShip("p0_escuna_1", List.of(new Sector(4, 6))), RejectReason.MOVIMENTO_INVALIDO);

        // END_ACTIVATION encerra a ativacao.
        Resolution end = TestStates.apply(next, new EndActivation("p0_escuna_1"));
        assertEquals(List.of(EventType.ActivationEnded), types(end));
        MatchState after = end.state();
        ShipState ended = after.findShip("p0_escuna_1").orElseThrow();
        assertTrue(ended.activatedThisTurn());
        assertFalse(ended.movedThisActivation());
        assertEquals(null, after.activeShipId());
        assertEquals(new Sector(4, 7), ended.boardPos());

        // Navio ja ativado neste turno nao pode agir de novo.
        rejected(after, new MoveShip("p0_escuna_1", List.of(new Sector(4, 6))), RejectReason.NAVIO_JA_ATIVADO);
        rejected(after, new EndActivation("p0_escuna_1"), RejectReason.NAVIO_JA_ATIVADO);
    }

    @Test
    void moveShipRejeitaCaminhosInvalidosSemMutarEstado() {
        MatchState board = TestStates.board1v1(1L);
        rejected(MatchState.initial(1L, "layout_01"), new MoveShip("p0_escuna_1", List.of(new Sector(4, 7))),
                RejectReason.FASE_INVALIDA);
        rejected(board, new MoveShip("nao_existe", List.of(new Sector(4, 7))), RejectReason.NAVIO_INEXISTENTE);
        rejected(board, new MoveShip("p1_escuna_1", List.of(new Sector(4, 1))),
                RejectReason.NAVIO_NAO_PERTENCE_AO_JOGADOR);
        rejected(board, new MoveShip("p0_escuna_1", List.of()), RejectReason.MOVIMENTO_INVALIDO);
        rejected(board, new MoveShip("p0_escuna_1", List.of(new Sector(4, 6))), RejectReason.MOVIMENTO_INVALIDO);
        rejected(board, new MoveShip("p0_escuna_1", List.of(new Sector(9, 8))), RejectReason.MOVIMENTO_INVALIDO);
        // 5 passos excedem o orcamento da Escuna (4).
        rejected(board, new MoveShip("p0_escuna_1", List.of(new Sector(4, 7), new Sector(4, 6), new Sector(4, 5),
                new Sector(4, 4), new Sector(4, 3))), RejectReason.MOVIMENTO_INVALIDO);

        // Ilha e intransponivel: reposiciona P0 para (2,4), adjacente a ilha (2,5) do layout_01.
        ShipState p0 = board.findShip("p0_escuna_1").orElseThrow();
        MatchState nearIsland = board.withShip(p0.withBoardPos(new Sector(2, 4), Direction.N));
        rejected(nearIsland, new MoveShip("p0_escuna_1", List.of(new Sector(2, 5))), RejectReason.MOVIMENTO_INVALIDO);

        // Setor ocupado por outro navio: P1 em (4,7), P0 em (4,8).
        ShipState p1 = board.findShip("p1_escuna_1").orElseThrow();
        MatchState occupied = board.withShip(p1.withBoardPos(new Sector(4, 7), Direction.S));
        rejected(occupied, new MoveShip("p0_escuna_1", List.of(new Sector(4, 7))), RejectReason.MOVIMENTO_INVALIDO);

        // Velame 0 nao move.
        MatchState noSail = board.withShip(p0.withSail(0));
        rejected(noSail, new MoveShip("p0_escuna_1", List.of(new Sector(4, 7))), RejectReason.MOVIMENTO_INVALIDO);

        // Com ativacao aberta de outro navio, o segundo navio e bloqueado.
        MatchState twoShips = TestStates.startBoard(1L, List.of(TestStates.escuna(), TestStates.escuna()),
                List.of(TestStates.escuna()));
        Resolution open = TestStates.apply(twoShips, new MoveShip("p0_escuna_1", List.of(new Sector(4, 7))));
        rejected(open.state(), new MoveShip("p0_escuna_2", List.of(new Sector(3, 7))),
                RejectReason.ATIVACAO_EM_ANDAMENTO);
    }

    @Test
    void endActivationColetaMissaoDePolvoraEArmazenaBonusNoNavio() {
        MatchState board = TestStates.board1v1(1L); // missoes: m1 (7,4), m2 (0,8); P0 em (4,8)
        MatchState afterMove = TestStates.mustResolve(board,
                new MoveShip("p0_escuna_1", List.of(new Sector(3, 8), new Sector(2, 8), new Sector(1, 8),
                        new Sector(0, 8))));
        Resolution r = TestStates.apply(afterMove, new EndActivation("p0_escuna_1"));
        assertEquals(List.of(EventType.MissionCollected, EventType.ActivationEnded), types(r));
        DomainEvent collected = r.events().get(0);
        assertEquals("p0_escuna_1", collected.get("shipId"));
        assertEquals("m2", collected.get("missionId"));
        assertEquals("polvora", collected.get("type"));
        assertEquals(Map.of("x", 0, "y", 8), collected.get("sector"));
        assertEquals(List.of("polvora"), collected.get("bonuses"));

        MatchState next = r.state();
        assertTrue(next.board().missionAt(new Sector(0, 8)).isEmpty(), "missao coletada sai do tabuleiro");
        assertEquals(1, next.board().missions().size());
        assertEquals("m1", next.board().missions().get(0).id());
        ShipState ship = next.findShip("p0_escuna_1").orElseThrow();
        assertEquals(List.of("polvora"), ship.missionBonuses());
        assertTrue(ship.activatedThisTurn());
        assertEquals(1, next.stats().missionsCollected());
        assertEquals(board.rngCounters(), next.rngCounters(), "coleta nao consome RNG");

        // ENGAJAMENTO/END_ACTIVATION sem movimento previo: inicia a ativacao implicitamente.
        MatchState p1Turn = TestStates.mustResolve(next, new EndTurn(0));
        Resolution implicit = TestStates.apply(p1Turn, new EndActivation("p1_escuna_1"));
        assertEquals(List.of(EventType.ActivationStarted, EventType.ActivationEnded), types(implicit));
        assertEquals(List.of(), implicit.state().findShip("p1_escuna_1").orElseThrow().missionBonuses());
    }

    // ------------------------------------------------------------------ END_TURN / rodadas

    @Test
    void endTurnAlternaJogadoresEIniciaNovaRodadaComSpawnDeMissao() {
        MatchState board = TestStates.board1v1(1L); // init 0, active 0, 2 missoes
        Resolution r1 = TestStates.apply(board, new EndTurn(0));
        assertEquals(List.of(EventType.TurnEnded, EventType.TurnStarted), types(r1));
        MatchState afterP0 = r1.state();
        assertEquals(1, afterP0.round());
        assertEquals(1, afterP0.activePlayer());
        assertEquals(2, afterP0.board().missions().size());
        assertEquals(2L, afterP0.rngCounters().get("mission_spawn"), "sem troca de rodada, sem novo spawn");
        assertEquals(0, r1.events().get(0).get("player"));
        assertEquals(1, r1.events().get(1).get("player"));
        assertEquals(1, r1.events().get(1).get("round"));

        Resolution r2 = TestStates.apply(afterP0, new EndTurn(1));
        assertEquals(List.of(EventType.TurnEnded, EventType.MissionSpawned, EventType.TurnStarted), types(r2));
        MatchState afterP1 = r2.state();
        assertEquals(2, afterP1.round());
        assertEquals(0, afterP1.activePlayer(), "nova rodada comeca pelo initiativePlayer");
        assertEquals(0, afterP1.initiativePlayer());
        assertEquals(3, afterP1.board().missions().size(), "menos de 3 missoes -> +1 no inicio da rodada");
        assertEquals("m3", afterP1.board().missions().get(2).id());
        assertEquals(2, afterP1.board().missions().get(2).spawnRound());
        assertEquals(3L, afterP1.rngCounters().get("mission_spawn"));
        assertEquals(3, afterP1.stats().missionsSpawned());
        assertEquals(2, r2.events().get(2).get("round"));
        assertEquals(0, r2.events().get(2).get("player"));
        // Flags de ativacao/movimento resetadas para o novo turno.
        for (ShipState ship : afterP1.ships()) {
            assertFalse(ship.activatedThisTurn());
            assertFalse(ship.movedThisActivation());
        }
    }

    @Test
    void endTurnRejeitaJogadorErradoAtivacaoAbertaEFaseInvalida() {
        MatchState board = TestStates.board1v1(1L);
        rejected(board, new EndTurn(1), RejectReason.JOGADOR_INVALIDO);
        rejected(board, new EndTurn(2), RejectReason.JOGADOR_INVALIDO);
        rejected(MatchState.initial(1L, "layout_01"), new EndTurn(0), RejectReason.FASE_INVALIDA);

        Resolution moved = TestStates.apply(board, new MoveShip("p0_escuna_1", List.of(new Sector(4, 7))));
        rejected(moved.state(), new EndTurn(0), RejectReason.ATIVACAO_EM_ANDAMENTO);
    }

    @Test
    void naviosVoltamAAgirNoTurnoDoProprioJogadorNaRodadaSeguinte() {
        MatchState board = TestStates.board1v1(1L); // init 0
        MatchState t = TestStates.mustResolve(board,
                new MoveShip("p0_escuna_1", List.of(new Sector(4, 7))),
                new EndActivation("p0_escuna_1"),
                new EndTurn(0)); // agora P1
        // P1 move e encerra; vira rodada 2 com P0.
        t = TestStates.mustResolve(t,
                new MoveShip("p1_escuna_1", List.of(new Sector(4, 1))),
                new EndActivation("p1_escuna_1"),
                new EndTurn(1));
        assertEquals(2, t.round());
        assertEquals(0, t.activePlayer());
        // P0 pode mover novamente (flags resetadas); porem de (4,7) para (4,6) exige nova ativacao.
        Resolution moveAgain = TestStates.apply(t, new MoveShip("p0_escuna_1", List.of(new Sector(4, 6))));
        assertEquals(List.of(EventType.ActivationStarted, EventType.ShipMoved), types(moveAgain));
        assertEquals(new Sector(4, 6), moveAgain.state().findShip("p0_escuna_1").orElseThrow().boardPos());
    }

    // ------------------------------------------------------------------ DECLARE_ENGAGEMENT / previa

    @Test
    void declaracaoDeEngajamentoRegistraParticipantesCriaArenaEEncerraAtivacao() {
        // seed 1 (init 0): P0 move (4,8)->(4,4); P1 move (4,0)->(4,3); P0 declara no turno 2.
        MatchState s = TestStates.board1v1(1L);
        s = TestStates.mustResolve(s,
                new MoveShip("p0_escuna_1", List.of(new Sector(4, 7), new Sector(4, 6), new Sector(4, 5),
                        new Sector(4, 4))),
                new EndActivation("p0_escuna_1"),
                new EndTurn(0),
                new MoveShip("p1_escuna_1", List.of(new Sector(4, 1), new Sector(4, 2), new Sector(4, 3))),
                new EndActivation("p1_escuna_1"),
                new EndTurn(1));
        assertEquals(2, s.round());
        assertEquals(0, s.activePlayer());

        // Previa (pura): antes de declarar, preview mostra exatamente os participantes reais.
        String hashBefore = StateHash.of(s);
        var preview = EngagementRules.preview(s, "p0_escuna_1", 0, CONFIG);
        assertEquals(1, preview.countFor(0));
        assertEquals(1, preview.countFor(1));
        assertEquals(new Sector(4, 4), preview.contactSector());
        assertEquals("bp_lighthouse", preview.blueprintId());
        assertEquals(hashBefore, StateHash.of(s));
        assertEquals(3L, s.rngCounters().get("mission_spawn"));

        Resolution r = TestStates.apply(s, new DeclareEngagement("p0_escuna_1"));
        // F1-S4: transicao real para ARENA_DEPLOY com ArenaStarted/ArenaRosterBuilt antes do ActivationEnded.
        assertEquals(List.of(EventType.ActivationStarted, EventType.EngagementDeclared, EventType.ArenaStarted,
                EventType.ArenaRosterBuilt, EventType.ActivationEnded), types(r));
        DomainEvent declared = r.events().get(1);
        assertEquals("p0_escuna_1", declared.get("shipId"));
        assertEquals(Map.of("x", 4, "y", 4), declared.get("contactSector"));
        assertEquals("bp_lighthouse", declared.get("blueprintId"));
        assertEquals(Map.of("0", List.of("p0_escuna_1"), "1", List.of("p1_escuna_1")),
                declared.get("participantsByPlayer"));
        assertEquals(Map.of("p0_escuna_1", 0, "p1_escuna_1", 1), declared.get("distances"));
        // Previa (shipIds por lado) == participantes reais do evento EngagementDeclared.
        Map<String, List<String>> previewIds = Map.of(
                "0", preview.participantsByPlayer().get(0).stream().map(c -> c.shipId()).toList(),
                "1", preview.participantsByPlayer().get(1).stream().map(c -> c.shipId()).toList());
        assertEquals(declared.get("participantsByPlayer"), previewIds);

        DomainEvent started = r.events().get(2);
        assertEquals(0, started.get("attackerPlayer"));
        assertEquals(1, started.get("defenderPlayer"));
        assertEquals("bp_lighthouse", started.get("blueprintId"));
        assertEquals(Map.of("x", 4, "y", 4), started.get("sourceSector"));
        DomainEvent roster = r.events().get(3);
        assertEquals(List.of("p0_escuna_1", "p1_escuna_1"), roster.get("roster"));
        assertEquals(List.of("p1_escuna_1", "p0_escuna_1"), roster.get("deploymentOrder"));

        MatchState next = r.state();
        assertEquals(MatchPhase.ARENA_DEPLOY, next.phase());
        assertEquals(null, next.activeShipId());
        assertTrue(next.findShip("p0_escuna_1").orElseThrow().activatedThisTurn());
        assertEquals(1, next.stats().engagements());
        assertEquals(s.rngCounters(), next.rngCounters(), "declaracao nao consome RNG");
        assertNotNull(next.arena());
        assertEquals(12, next.arena().size());
        assertEquals("bp_lighthouse", next.arena().blueprintId());
        assertEquals(144, next.arena().cells().size());
        assertEquals(0, next.arena().attackerPlayer());
        assertEquals(1, next.arena().defenderPlayer());
        assertEquals(null, next.arena().defenderEdge());
        assertEquals(List.of("p1_escuna_1", "p0_escuna_1"), next.arena().deploymentOrder());
        assertEquals(0, next.arena().deploymentIndex());
        assertEquals(1, next.arena().activePlayer(), "defensor posiciona primeiro");
        assertEquals(1, next.activePlayer());
        assertEquals(1, next.arena().round());
        assertEquals(0, next.arena().turnsTaken());
        assertEquals(2, next.arena().ships().size());
        // O tabuleiro permanece com as naves nos setores de origem (retorno e F1-S5).
        assertEquals(new Sector(4, 4), next.findShip("p0_escuna_1").orElseThrow().boardPos());
        assertEquals(new Sector(4, 3), next.findShip("p1_escuna_1").orElseThrow().boardPos());

        // Defensor escolhe a borda no primeiro PLACE_SHIP e posiciona primeiro.
        Resolution placeDef = TestStates.apply(next,
                new PlaceShip("p1_escuna_1", com.dsg.corsarios.core.model.ArenaEdge.S, new Sector(5, 11),
                        Direction.N));
        assertEquals(List.of(EventType.ShipPlaced), types(placeDef));
        assertEquals(com.dsg.corsarios.core.model.ArenaEdge.S, placeDef.state().arena().defenderEdge());
        assertEquals(1, placeDef.state().arena().deploymentIndex());
        assertEquals(0, placeDef.state().arena().activePlayer(), "vez do atacante posicionar");
        // Atacante na borda oposta (N), alternando.
        Resolution placeAtt = TestStates.apply(placeDef.state(),
                new PlaceShip("p0_escuna_1", com.dsg.corsarios.core.model.ArenaEdge.N, new Sector(4, 1),
                        Direction.S));
        assertEquals(List.of(EventType.ShipPlaced, EventType.DeployPhaseChanged, EventType.TurnStarted),
                types(placeAtt));
        MatchState turns = placeAtt.state();
        assertEquals(MatchPhase.ARENA_TURNS, turns.phase());
        assertEquals(0, turns.activePlayer(), "atacante age primeiro");
        assertEquals(0, turns.arena().activePlayer());
        assertEquals(1, turns.arena().round());
        assertEquals(null, turns.activeShipId());
        assertEquals(2, turns.arena().deploymentIndex());
    }

    @Test
    void declaracaoRejeitadaSemInimigoNoRaioDeDeclaracao() {
        MatchState board = TestStates.board1v1(1L); // P0 (4,8), P1 (4,0): longe
        rejected(board, new DeclareEngagement("p0_escuna_1"), RejectReason.ENGAJAMENTO_NAO_PERMITIDO);
        rejected(board, new DeclareEngagement("nao_existe"), RejectReason.NAVIO_INEXISTENTE);
        rejected(board, new DeclareEngagement("p1_escuna_1"), RejectReason.NAVIO_NAO_PERTENCE_AO_JOGADOR);
        rejected(MatchState.initial(1L, "layout_01"), new DeclareEngagement("p0_escuna_1"),
                RejectReason.FASE_INVALIDA);
    }

    @Test
    void confirmResultENuloSaoRejeitadosSemMutarEstado() {
        MatchState board = TestStates.board1v1(1L);
        rejected(board, new ConfirmResult(), RejectReason.RESULTADO_NAO_DISPONIVEL);
        Resolution nullCmd = ActionResolver.resolve(board, null, CONFIG, TestStates.LAYOUT_01);
        assertTrue(nullCmd.rejected());
        assertSame(board, nullCmd.state());
        assertEquals("COMANDO_INVALIDO", nullCmd.events().get(0).get("reasonCode"));
    }

    @Test
    void declaracaoColetaMissaoDoSetorDeContatoAntesDeDeclarar() {
        // seed 1: m1 em (7,4), m2 em (0,8). P0 parte de (4,8) e P1 de (4,0).
        // Turno 1: P0 vai a (7,5) (adjacente a m1); P1 vai a (7,3) (adjacente a (7,4)).
        // Turno 2: P0 move para (7,4) (setor da missao m1) e declara engajamento contra P1 em (7,3).
        MatchState s = TestStates.board1v1(1L);
        s = TestStates.mustResolve(s,
                new MoveShip("p0_escuna_1", List.of(new Sector(4, 7), new Sector(5, 6), new Sector(6, 5),
                        new Sector(7, 5))),
                new EndActivation("p0_escuna_1"),
                new EndTurn(0),
                new MoveShip("p1_escuna_1", List.of(new Sector(5, 1), new Sector(6, 2), new Sector(7, 3))),
                new EndActivation("p1_escuna_1"),
                new EndTurn(1));
        assertEquals(2, s.round());
        assertEquals(0, s.activePlayer());
        // M1 continua no tabuleiro durante o movimento; coleta so ocorre ao encerrar a ativacao.
        s = TestStates.mustResolve(s, new MoveShip("p0_escuna_1", List.of(new Sector(7, 4))));
        assertTrue(s.board().missionAt(new Sector(7, 4)).isPresent(), "mover sobre a missao nao coleta");
        assertEquals("p0_escuna_1", s.activeShipId());
        long spawnCounters = s.rngCounters().get("mission_spawn");
        assertFalse(s.findShip("p0_escuna_1").orElseThrow().missionBonuses().contains("polvora"));

        Resolution r = TestStates.apply(s, new DeclareEngagement("p0_escuna_1"));
        // Ordem deterministica: coleta ANTES da declaracao; declaracao; arena (F1-S4); fim da ativacao.
        assertEquals(List.of(EventType.MissionCollected, EventType.EngagementDeclared, EventType.ArenaStarted,
                EventType.ArenaRosterBuilt, EventType.ActivationEnded), types(r));
        DomainEvent collected = r.events().get(0);
        assertEquals("p0_escuna_1", collected.get("shipId"));
        assertEquals("m1", collected.get("missionId"));
        assertEquals("polvora", collected.get("type"));
        assertEquals(Map.of("x", 7, "y", 4), collected.get("sector"));
        assertEquals(List.of("polvora"), collected.get("bonuses"));
        DomainEvent declared = r.events().get(1);
        assertEquals(Map.of("x", 7, "y", 4), declared.get("contactSector"));
        assertEquals(s.board().blueprintAt(new Sector(7, 4)), declared.get("blueprintId"));
        assertEquals(Map.of("0", List.of("p0_escuna_1"), "1", List.of("p1_escuna_1")),
                declared.get("participantsByPlayer"));

        MatchState next = r.state();
        // Missao removida do tabuleiro e bonus vinculado ao navio; a missao nao fica disponivel a outro.
        assertTrue(next.board().missionAt(new Sector(7, 4)).isEmpty());
        assertTrue(next.board().missions().stream().noneMatch(m -> m.id().equals("m1")));
        ShipState attacker = next.findShip("p0_escuna_1").orElseThrow();
        assertEquals(List.of("polvora"), attacker.missionBonuses());
        assertTrue(attacker.activatedThisTurn());
        assertEquals(null, next.activeShipId());
        assertEquals(1, next.stats().missionsCollected());
        assertEquals(1, next.stats().engagements());
        assertEquals(MatchPhase.ARENA_DEPLOY, next.phase());
        assertNotNull(next.arena());
        assertEquals("bp_08", next.arena().blueprintId());
        assertEquals(7, next.arena().sourceSector().x());
        assertEquals(4, next.arena().sourceSector().y());
        assertEquals(spawnCounters, next.rngCounters().get("mission_spawn"), "coleta/declaracao nao consomem RNG");
        assertEquals(s.rngCounters(), next.rngCounters());

        // Implanta (P1 defensor borda S; P0 atacante borda N) e, no turno de P1, a nave de P1 encerra
        // ativacao sem coletar nada: a missao ja saiu do tabuleiro e o bonus de P1 fica vazio.
        MatchState turns = TestStates.mustResolve(next,
                new PlaceShip("p1_escuna_1", com.dsg.corsarios.core.model.ArenaEdge.S, new Sector(5, 11),
                        Direction.N),
                new PlaceShip("p0_escuna_1", com.dsg.corsarios.core.model.ArenaEdge.N, new Sector(4, 1),
                        Direction.S),
                new EndTurn(0));
        assertEquals(1, turns.activePlayer(), "turno de P1 na arena");
        Resolution p1End = TestStates.apply(turns, new EndActivation("p1_escuna_1"));
        assertEquals(List.of(EventType.ActivationStarted, EventType.BraceGained, EventType.ActivationEnded),
                types(p1End));
        assertTrue(p1End.state().findShip("p1_escuna_1").orElseThrow().missionBonuses().isEmpty());
        assertEquals(1, p1End.state().stats().missionsCollected());

        // Determinismo: mesma sequencia em 3 execucoes -> mesmo estado/hash.
        List<String> hashes = new ArrayList<>();
        for (int run = 0; run < 3; run++) {
            MatchState x = TestStates.board1v1(1L);
            x = TestStates.mustResolve(x,
                    new MoveShip("p0_escuna_1", List.of(new Sector(4, 7), new Sector(5, 6), new Sector(6, 5),
                            new Sector(7, 5))),
                    new EndActivation("p0_escuna_1"),
                    new EndTurn(0),
                    new MoveShip("p1_escuna_1", List.of(new Sector(5, 1), new Sector(6, 2), new Sector(7, 3))),
                    new EndActivation("p1_escuna_1"),
                    new EndTurn(1),
                    new MoveShip("p0_escuna_1", List.of(new Sector(7, 4))),
                    new DeclareEngagement("p0_escuna_1"),
                    new PlaceShip("p1_escuna_1", com.dsg.corsarios.core.model.ArenaEdge.S, new Sector(5, 11),
                            Direction.N),
                    new PlaceShip("p0_escuna_1", com.dsg.corsarios.core.model.ArenaEdge.N, new Sector(4, 1),
                            Direction.S),
                    new EndTurn(0),
                    new EndActivation("p1_escuna_1"));
            hashes.add(StateHash.of(x));
        }
        assertEquals(hashes.get(0), hashes.get(1));
        assertEquals(hashes.get(1), hashes.get(2));
    }

    // ------------------------------------------------------------------ determinismo

    @Test
    void mesmaSequenciaDeComandosProduzMesmoEstadoEHashEm3Execucoes() {
        List<MatchState> states = new ArrayList<>();
        List<String> hashes = new ArrayList<>();
        for (int run = 0; run < 3; run++) {
            MatchState s = TestStates.board1v1(1L);
            s = TestStates.mustResolve(s,
                    new MoveShip("p0_escuna_1", List.of(new Sector(4, 7), new Sector(3, 7))),
                    new EndActivation("p0_escuna_1"),
                    new EndTurn(0),
                    new MoveShip("p1_escuna_1", List.of(new Sector(4, 1))),
                    new EndActivation("p1_escuna_1"),
                    new EndTurn(1));
            states.add(s);
            hashes.add(StateHash.of(s));
        }
        assertEquals(states.get(0), states.get(1));
        assertEquals(states.get(1), states.get(2));
        assertEquals(hashes.get(0), hashes.get(1));
        assertEquals(hashes.get(1), hashes.get(2));
        // Sequencia de eventos monotona: eventSeq final == ultimo seq emitido.
        MatchState s = TestStates.board1v1(1L);
        long lastSeq = s.eventSeq();
        for (var cmd : List.of(
                (com.dsg.corsarios.core.command.Command) new MoveShip("p0_escuna_1", List.of(new Sector(4, 7))),
                new EndActivation("p0_escuna_1"), new EndTurn(0))) {
            Resolution r = TestStates.apply(s, cmd);
            for (DomainEvent e : r.events()) {
                assertTrue(e.seq() > lastSeq, "seq deve ser monotonicamente crescente");
                lastSeq = e.seq();
            }
            s = r.state();
            assertEquals(lastSeq, s.eventSeq());
        }
    }
}
