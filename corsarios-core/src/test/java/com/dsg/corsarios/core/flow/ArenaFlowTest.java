package com.dsg.corsarios.core.flow;

import com.dsg.corsarios.core.command.Command;
import com.dsg.corsarios.core.command.EndActivation;
import com.dsg.corsarios.core.command.EndTurn;
import com.dsg.corsarios.core.command.FireWeapon;
import com.dsg.corsarios.core.command.MoveShip;
import com.dsg.corsarios.core.command.PlaceShip;
import com.dsg.corsarios.core.command.RotateShip;
import com.dsg.corsarios.core.command.UseSkill;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.TestStates;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.event.EventType;
import com.dsg.corsarios.core.model.ArenaEdge;
import com.dsg.corsarios.core.model.ArenaShipState;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.FleetValidator.ShipSelection;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArenaFlowTest {

    private static final GameConfig CONFIG = TestStates.CONFIG;

    private static List<EventType> types(Resolution r) {
        return r.events().stream().map(DomainEvent::type).toList();
    }

    private static Resolution rejected(MatchState state, Command cmd, RejectReason expected) {
        long rngBefore = state.rngCounters().counters().hashCode();
        String hashBefore = StateHash.of(state);
        Resolution r = TestStates.resolve(state, cmd);
        assertTrue(r.rejected(), "comando deveria ser rejeitado: " + cmd);
        assertFalse(r.stateChanged());
        assertSame(state, r.state(), "comando invalido nao pode trocar o estado");
        assertEquals(1, r.events().size());
        DomainEvent e = r.events().get(0);
        assertEquals(EventType.CommandRejected, e.type());
        assertEquals(expected.name(), e.get("reasonCode"), () -> "detalhes: " + e.payload());
        assertEquals(state.eventSeq() + 1L, e.seq());
        assertEquals(hashBefore, StateHash.of(r.state()));
        assertEquals(rngBefore, r.state().rngCounters().counters().hashCode());
        return r;
    }

    private static ShipSelection escuna(List<String> weapons, List<String> skills) {
        return new ShipSelection("escuna", weapons, skills);
    }

    private static ShipSelection fragata(List<String> weapons, List<String> skills) {
        return new ShipSelection("fragata", weapons, skills);
    }

    // ------------------------------------------------------------------ implantacao

    @Test
    void implantacaoCompletaDefensorEscolheBordaAlternaEAtacanteAgePrimeiro() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of()), escuna(List.of("canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of()), escuna(List.of("canhao_leve"), List.of())));
        List<ArenaShipState> unplaced = List.of(
                TestStates.unplacedArenaShip(board, "p0_escuna_1"),
                TestStates.unplacedArenaShip(board, "p0_escuna_2"),
                TestStates.unplacedArenaShip(board, "p1_escuna_1"),
                TestStates.unplacedArenaShip(board, "p1_escuna_2"));
        MatchState deploy = TestStates.arenaDeploy(board, 0, 1, unplaced); // atacante P0, defensor P1
        assertEquals(MatchPhase.ARENA_DEPLOY, deploy.phase());
        assertEquals(1, deploy.arena().activePlayer(), "defensor posiciona primeiro");
        assertEquals(List.of("p1_escuna_1", "p0_escuna_1", "p1_escuna_2", "p0_escuna_2"),
                deploy.arena().deploymentOrder());

        // Atacante nao pode posicionar antes do defensor.
        rejected(deploy, new PlaceShip("p0_escuna_1", ArenaEdge.S, new Sector(4, 11), Direction.N),
                RejectReason.POSICIONAMENTO_INVALIDO);
        // Defensor nao pode escolher borda diferente da primeira escolhida.
        Resolution p1a = TestStates.apply(deploy,
                new PlaceShip("p1_escuna_1", ArenaEdge.S, new Sector(4, 11), Direction.N));
        assertEquals(List.of(EventType.ShipPlaced), types(p1a));
        assertEquals(ArenaEdge.S, p1a.state().arena().defenderEdge());
        assertEquals(1, p1a.state().arena().deploymentIndex());
        assertEquals(0, p1a.state().arena().activePlayer(), "vez do atacante");
        assertEquals(0, p1a.state().activePlayer());
        assertEquals(new Sector(4, 11), p1a.state().arena().findShip("p1_escuna_1").orElseThrow().pos());
        assertEquals(Direction.N, p1a.state().arena().findShip("p1_escuna_1").orElseThrow().bow());
        assertEquals(new Sector(4, 11), p1a.state().arena().findShip("p1_escuna_1").orElseThrow().pos());
        // Fora da ordem de implantacao (esperado p0_escuna_1).
        rejected(p1a.state(), new PlaceShip("p1_escuna_2", ArenaEdge.S, new Sector(5, 11), Direction.N),
                RejectReason.POSICIONAMENTO_INVALIDO);
        // Atacante deve usar a borda oposta (N), nao S.
        rejected(p1a.state(), new PlaceShip("p0_escuna_1", ArenaEdge.S, new Sector(4, 1), Direction.S),
                RejectReason.POSICIONAMENTO_INVALIDO);
        // Celula fora das 3 fileiras da borda N (y=3).
        rejected(p1a.state(), new PlaceShip("p0_escuna_1", ArenaEdge.N, new Sector(4, 3), Direction.S),
                RejectReason.POSICIONAMENTO_INVALIDO);
        // Celula fora da arena.
        rejected(p1a.state(), new PlaceShip("p0_escuna_1", ArenaEdge.N, new Sector(-1, 1), Direction.S),
                RejectReason.POSICIONAMENTO_INVALIDO);

        Resolution p0a = TestStates.apply(p1a.state(),
                new PlaceShip("p0_escuna_1", ArenaEdge.N, new Sector(4, 1), Direction.S));
        assertEquals(1, p0a.state().arena().activePlayer(), "vez do defensor");
        // Defensor nao pode repetir a borda escolhida (S) usou S; tenta N -> rejeitado.
        rejected(p0a.state(), new PlaceShip("p1_escuna_2", ArenaEdge.N, new Sector(5, 1), Direction.N),
                RejectReason.POSICIONAMENTO_INVALIDO);
        // Celula ja ocupada pelo primeiro navio do defensor.
        rejected(p0a.state(), new PlaceShip("p1_escuna_2", ArenaEdge.S, new Sector(4, 11), Direction.N),
                RejectReason.POSICIONAMENTO_INVALIDO);

        Resolution p1b = TestStates.apply(p0a.state(),
                new PlaceShip("p1_escuna_2", ArenaEdge.S, new Sector(5, 11), Direction.N));
        assertEquals(0, p1b.state().arena().activePlayer(), "vez do atacante");
        Resolution p0b = TestStates.apply(p1b.state(),
                new PlaceShip("p0_escuna_2", ArenaEdge.N, new Sector(5, 1), Direction.S));
        assertEquals(List.of(EventType.ShipPlaced, EventType.DeployPhaseChanged, EventType.TurnStarted),
                types(p0b));
        DomainEvent changed = p0b.events().get(1);
        assertEquals("ARENA_DEPLOY", changed.get("from"));
        assertEquals("ARENA_TURNS", changed.get("to"));
        DomainEvent started = p0b.events().get(2);
        assertEquals(1, started.get("round"));
        assertEquals(0, started.get("player"));
        MatchState turns = p0b.state();
        assertEquals(MatchPhase.ARENA_TURNS, turns.phase());
        assertEquals(0, turns.activePlayer(), "atacante age primeiro");
        assertEquals(0, turns.arena().activePlayer());
        assertEquals(1, turns.arena().round());
        assertEquals(0, turns.arena().turnsTaken());
        assertEquals(4, turns.arena().deploymentIndex());
        assertEquals(null, turns.activeShipId());
        assertEquals(Direction.S, turns.arena().findShip("p0_escuna_2").orElseThrow().bow());
        assertEquals(Direction.N, turns.arena().findShip("p1_escuna_2").orElseThrow().bow());
    }

    @Test
    void implantacaoRejeitaCelulaIlhaEProaAusente() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        List<ArenaShipState> unplaced = List.of(
                TestStates.unplacedArenaShip(board, "p1_escuna_1"),
                TestStates.unplacedArenaShip(board, "p0_escuna_1"));
        MatchState deploy = TestStates.arenaDeploy(board, 0, 1, unplaced);
        // Troca a grade por uma com ilha em (4,1) (zona N do atacante).
        var old = deploy.arena();
        var islandArena = new com.dsg.corsarios.core.model.ArenaState(old.size(), old.blueprintId(),
                old.sourceSector(), TestStates.arenaCellsWithIslands(new Sector(4, 1)), old.attackerPlayer(),
                old.defenderPlayer(), old.defenderEdge(), old.deploymentOrder(), old.deploymentIndex(),
                old.ships(), old.activePlayer(), old.round(), old.turnsTaken());
        MatchState withIsland = deploy.withArena(islandArena);
        MatchState afterP1 = TestStates.apply(withIsland,
                new PlaceShip("p1_escuna_1", ArenaEdge.S, new Sector(0, 11), Direction.N)).state();
        rejected(afterP1, new PlaceShip("p0_escuna_1", ArenaEdge.N, new Sector(4, 1), Direction.S),
                RejectReason.POSICIONAMENTO_INVALIDO);
        rejected(afterP1, new PlaceShip("p0_escuna_1", ArenaEdge.N, new Sector(3, 1), null),
                RejectReason.POSICIONAMENTO_INVALIDO);
        // Celula valida no atacante: (3,1) percorre a ordem e conclui a implantacao.
        Resolution ok = TestStates.apply(afterP1, new PlaceShip("p0_escuna_1", ArenaEdge.N, new Sector(3, 1),
                Direction.SE));
        assertEquals(MatchPhase.ARENA_TURNS, ok.state().phase());
        assertEquals(Direction.SE, ok.state().arena().findShip("p0_escuna_1").orElseThrow().bow());
    }

    // ------------------------------------------------------------------ PA, movimento e giro

    @Test
    void movimentoNaArenaConsomePaRespeitaTetoDeMovimentoEIlha() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        List<ArenaShipState> ships = List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 5, Direction.N),
                TestStates.arenaShip(board, "p1_escuna_1", 6, 4, Direction.S));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, ships,
                TestStates.arenaCellsWithIslands(new Sector(5, 6)));

        rejected(arena, new MoveShip("p0_escuna_1", List.of()), RejectReason.MOVIMENTO_INVALIDO);
        rejected(arena, new MoveShip("p0_escuna_1", List.of(new Sector(5, 6))), RejectReason.MOVIMENTO_INVALIDO);
        rejected(arena, new MoveShip("p0_escuna_1", List.of(new Sector(7, 7))), RejectReason.MOVIMENTO_INVALIDO);
        rejected(arena, new MoveShip("p0_escuna_1", List.of(new Sector(-1, 5))), RejectReason.MOVIMENTO_INVALIDO);
        rejected(arena, new MoveShip("p0_escuna_1", List.of(new Sector(6, 4))), RejectReason.MOVIMENTO_INVALIDO);

        Resolution r1 = TestStates.apply(arena, new MoveShip("p0_escuna_1",
                List.of(new Sector(4, 5), new Sector(4, 6))));
        assertEquals(List.of(EventType.ActivationStarted, EventType.ShipMoved, EventType.APSpent), types(r1));
        ArenaShipState after1 = r1.state().arena().findShip("p0_escuna_1").orElseThrow();
        assertEquals(new Sector(4, 6), after1.pos());
        assertEquals(4, after1.apRemaining());
        assertEquals(2, after1.movementSpent());
        assertEquals(6, after1.apMoveMax());
        assertEquals(2, r1.events().get(2).get("amount"));
        assertEquals(4, r1.events().get(2).get("apRemaining"));

        // Segundo MOVE_SHIP na mesma ativacao e permitido enquanto houver PA de movimento.
        Resolution r2 = TestStates.apply(r1.state(), new MoveShip("p0_escuna_1", List.of(new Sector(4, 7))));
        assertEquals(List.of(EventType.ShipMoved, EventType.APSpent), types(r2));
        ArenaShipState after2 = r2.state().arena().findShip("p0_escuna_1").orElseThrow();
        assertEquals(3, after2.apRemaining());
        assertEquals(3, after2.movementSpent());

        // 3 + 4 = 7 > PA_movimento_max 6 -> rejeitado sem mutar.
        rejected(r2.state(), new MoveShip("p0_escuna_1", List.of(new Sector(4, 8), new Sector(4, 9),
                new Sector(4, 10), new Sector(4, 11))), RejectReason.MOVIMENTO_INVALIDO);
    }

    @Test
    void tetoDeMovimentoUsaPaBaseEPaTotalIncluiBonus() {
        // Fragata: PA_Base 6, Velame 5 -> PA_turno 6, PA_mov_max 5.
        MatchState board = TestStates.startBoard(1L,
                List.of(fragata(List.of("canhao_leve", "canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_fragata_1", 1, 5, Direction.N),
                TestStates.arenaShip(board, "p1_escuna_1", 11, 11, Direction.N)));
        Resolution move = TestStates.apply(arena, new MoveShip("p0_fragata_1",
                List.of(new Sector(2, 5), new Sector(3, 5), new Sector(4, 5), new Sector(5, 5),
                        new Sector(6, 5))));
        ArenaShipState as = move.state().arena().findShip("p0_fragata_1").orElseThrow();
        assertEquals(5, as.movementSpent());
        assertEquals(1, as.apRemaining(), "PA_turno 6 - 5 de movimento");
        assertEquals(5, as.apMoveMax());
        // Apesar de restar 1 PA total, o teto de movimento (5) ja foi atingido.
        rejected(move.state(), new MoveShip("p0_fragata_1", List.of(new Sector(7, 5))),
                RejectReason.MOVIMENTO_INVALIDO);
    }

    @Test
    void paInsuficienteParaMovimentoAposGastarComTiro() {
        // Caravela: PA_Base 5, Velame 6 -> PA_mov_max 5. Tiro (2 PA) deixa apRemaining 3.
        MatchState board = TestStates.startBoard(1L,
                List.of(new ShipSelection("caravela", List.of("canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_caravela_1", 5, 8, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 4, Direction.E)));
        Resolution shot = TestStates.apply(arena, new FireWeapon("p0_caravela_1", 0, new Sector(5, 4)));
        assertEquals(3, shot.state().arena().findShip("p0_caravela_1").orElseThrow().apRemaining());
        // 4 passos cabem em PA_mov_max 5, mas nao nos 3 PA restantes.
        rejected(shot.state(), new MoveShip("p0_caravela_1",
                List.of(new Sector(4, 8), new Sector(3, 8), new Sector(2, 8), new Sector(1, 8))),
                RejectReason.PA_INSUFICIENTE);
    }

    @Test
    void velameZeroNaoMoveNaArena() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        board = board.withShip(board.findShip("p0_escuna_1").orElseThrow().withSail(0));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 5, Direction.N),
                TestStates.arenaShip(board, "p1_escuna_1", 11, 11, Direction.N)));
        rejected(arena, new MoveShip("p0_escuna_1", List.of(new Sector(5, 6))), RejectReason.MOVIMENTO_INVALIDO);
    }

    @Test
    void giroGratuitoNoInicioEExtrasCustamPa() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of()), escuna(List.of("canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 5, Direction.N),
                TestStates.arenaShip(board, "p0_escuna_2", 8, 8, Direction.N),
                TestStates.arenaShip(board, "p1_escuna_1", 11, 11, Direction.N)));

        rejected(arena, new RotateShip("p0_escuna_1", 0), RejectReason.ROTACAO_INVALIDA);
        rejected(arena, new RotateShip("p0_escuna_1", 2), RejectReason.ROTACAO_INVALIDA);

        Resolution first = TestStates.apply(arena, new RotateShip("p0_escuna_1", 1));
        assertEquals(List.of(EventType.ActivationStarted, EventType.ShipRotated), types(first));
        ArenaShipState s1 = first.state().arena().findShip("p0_escuna_1").orElseThrow();
        assertEquals(Direction.E, s1.bow());
        assertEquals(6, s1.apRemaining(), "primeiro giro de 90 e gratis");
        assertTrue(s1.freeRotationUsed());
        assertEquals(0, first.events().get(1).get("paCost"));
        assertEquals("N", first.events().get(1).get("fromBow"));
        assertEquals("E", first.events().get(1).get("toBow"));

        Resolution second = TestStates.apply(first.state(), new RotateShip("p0_escuna_1", -1));
        assertEquals(List.of(EventType.ShipRotated, EventType.APSpent), types(second));
        ArenaShipState s2 = second.state().arena().findShip("p0_escuna_1").orElseThrow();
        assertEquals(Direction.N, s2.bow());
        assertEquals(5, s2.apRemaining(), "giro extra custa 1 PA");
        assertEquals(1, second.events().get(1).get("amount"));
        assertEquals(5, second.events().get(1).get("apRemaining"));
        assertTrue(s2.freeRotationUsed());

        // Encerra a ativacao do primeiro navio; o segundo tem direito ao proprio giro gratis.
        MatchState afterEnd = TestStates.mustResolve(second.state(), new EndActivation("p0_escuna_1"));
        Resolution secondShip = TestStates.apply(afterEnd, new RotateShip("p0_escuna_2", -1));
        assertEquals(List.of(EventType.ActivationStarted, EventType.ShipRotated), types(secondShip));
        assertEquals(Direction.W, secondShip.state().arena().findShip("p0_escuna_2").orElseThrow().bow());
        assertEquals(6, secondShip.state().arena().findShip("p0_escuna_2").orElseThrow().apRemaining());
    }

    @Test
    void giroPagoSemPaESuficiente() {
        // Caravela: PA 5 / Velame 6 -> apMoveMax 5. Move 5 (apRemaining 0), gira gratis (+90),
        // segundo giro custa 1 PA e falha por PA_INSUFICIENTE.
        MatchState board = TestStates.startBoard(1L,
                List.of(new ShipSelection("caravela", List.of("canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_caravela_1", 1, 5, Direction.N),
                TestStates.arenaShip(board, "p1_escuna_1", 11, 11, Direction.N)));
        MatchState moved = TestStates.mustResolve(arena, new MoveShip("p0_caravela_1",
                List.of(new Sector(2, 5), new Sector(3, 5), new Sector(4, 5), new Sector(5, 5),
                        new Sector(6, 5))));
        Resolution free = TestStates.apply(moved, new RotateShip("p0_caravela_1", 1));
        assertEquals(0, free.state().arena().findShip("p0_caravela_1").orElseThrow().apRemaining());
        rejected(free.state(), new RotateShip("p0_caravela_1", 1), RejectReason.PA_INSUFICIENTE);
    }

    // ------------------------------------------------------------------ Canhao Leve

    @Test
    void canhaoLeveAplicaLosAnguloDanoEPaEConsomeUsoPorTurno() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 8, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 4, Direction.E)));
        // Alvo ao sul do atacante visto do alvo? Atacante (5,8) olhando S; alvo (5,4) olhando E:
        // vetor alvo->atacante = S (delta wrap8(4-2)=2) = LATERAL x1.25 -> piso(15)=15.
        Resolution r = TestStates.apply(arena, new FireWeapon("p0_escuna_1", 0, new Sector(5, 4)));
        assertEquals(List.of(EventType.ActivationStarted, EventType.WeaponFired, EventType.APSpent,
                EventType.DamageApplied), types(r));
        DomainEvent fired = r.events().get(1);
        assertEquals("canhao_leve", fired.get("weaponId"));
        assertEquals(2, fired.get("paCost"));
        assertEquals(Map.of("x", 5, "y", 4), fired.get("targetCell"));
        DomainEvent ap = r.events().get(2);
        assertEquals(2, ap.get("amount"));
        assertEquals(4, ap.get("apRemaining"));
        DomainEvent dmg = r.events().get(3);
        assertEquals("p1_escuna_1", dmg.get("targetId"));
        assertEquals(15, dmg.get("amount"));
        assertEquals(28, dmg.get("hpBefore"));
        assertEquals(13, dmg.get("hpAfter"));
        assertEquals("p0_escuna_1", dmg.get("sourceId"));
        assertEquals(false, dmg.get("isFire"));
        assertEquals(Map.of("x", 5, "y", 4), dmg.get("cell"));
        @SuppressWarnings("unchecked")
        Map<String, Object> breakdown = (Map<String, Object>) dmg.get("breakdown");
        assertEquals(12, breakdown.get("baseDamage"));
        assertEquals("LATERAL", breakdown.get("angle"));
        assertEquals(1.25, breakdown.get("angleFactor"));
        assertEquals(false, breakdown.get("powder"));
        assertEquals(15, breakdown.get("finalDamage"));

        MatchState next = r.state();
        assertEquals(13, next.findShip("p1_escuna_1").orElseThrow().hull());
        ArenaShipState shooter = next.arena().findShip("p0_escuna_1").orElseThrow();
        assertEquals(4, shooter.apRemaining());
        assertEquals(List.of(true), shooter.weaponFiredThisTurn());

        // Mesma arma 1x/turno.
        rejected(next, new FireWeapon("p0_escuna_1", 0, new Sector(5, 4)), RejectReason.ARMA_JA_DISPARADA);
        // Slot invalido; celula vazia; celula com o proprio atacante (estado novo, arma ainda nao disparada).
        rejected(next, new FireWeapon("p0_escuna_1", 1, new Sector(5, 4)), RejectReason.SLOT_INVALIDO);
        rejected(arena, new FireWeapon("p0_escuna_1", 0, new Sector(5, 5)), RejectReason.ALVO_INVALIDO);
        rejected(arena, new FireWeapon("p0_escuna_1", 0, new Sector(5, 8)), RejectReason.ALVO_INVALIDO);
    }

    @Test
    void canhaoLeveRejeitaForaDeAlcanceELosBloqueadaPorIlha() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        // Fora do alcance 5: P0 em (5,8), P1 em (11,8) -> Chebyshev 6.
        MatchState far = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 8, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 11, 8, Direction.W)));
        rejected(far, new FireWeapon("p0_escuna_1", 0, new Sector(11, 8)), RejectReason.ALVO_FORA_DE_ALCANCE);

        // Ilha entre atacante e alvo bloqueia LoS (D2): (5,6) na linha de (5,8) a (5,4).
        MatchState blocked = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 8, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 4, Direction.E)),
                TestStates.arenaCellsWithIslands(new Sector(5, 6)));
        Resolution los = rejected(blocked, new FireWeapon("p0_escuna_1", 0, new Sector(5, 4)),
                RejectReason.LOS_BLOQUEADA);
        assertTrue(String.valueOf(los.events().get(0).get("details")).contains("island"), los.events().toString());

        // Alvo direto em celula com aliado e rejeitado (tiro direto so em inimigo).
        MatchState board2 = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of()), escuna(List.of("canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        MatchState allyAtTarget = TestStates.arenaTurns(board2, 0, 1, 0, List.of(
                TestStates.arenaShip(board2, "p0_escuna_1", 5, 8, Direction.S),
                TestStates.arenaShip(board2, "p0_escuna_2", 5, 4, Direction.N),
                TestStates.arenaShip(board2, "p1_escuna_1", 11, 11, Direction.N)));
        rejected(allyAtTarget, new FireWeapon("p0_escuna_1", 0, new Sector(5, 4)), RejectReason.ALVO_INVALIDO);
    }

    @Test
    void canhaoLeveRejeitaArmaDeF2EPaInsuficiente() {
        // Arma de F2 nao e suportada na F1.
        MatchState boardF2 = TestStates.startBoard(1L,
                List.of(escuna(List.of("caronada"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        MatchState arenaF2 = TestStates.arenaTurns(boardF2, 0, 1, 0, List.of(
                TestStates.arenaShip(boardF2, "p0_escuna_1", 5, 5, Direction.S),
                TestStates.arenaShip(boardF2, "p1_escuna_1", 5, 4, Direction.E)));
        rejected(arenaF2, new FireWeapon("p0_escuna_1", 0, new Sector(5, 4)), RejectReason.ARMA_NAO_SUPORTADA);

        // Galeao: PA 4 com 3 Canhoes Leves (2 PA cada); o 3o tiro falha por PA_INSUFICIENTE.
        ShipSelection galeao = new ShipSelection("galeao",
                List.of("canhao_leve", "canhao_leve", "canhao_leve"), List.of());
        MatchState board = TestStates.startBoard(1L,
                List.of(galeao), List.of(new ShipSelection("galeao", List.of("canhao_leve"), List.of())));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_galeao_1", 5, 8, Direction.S),
                TestStates.arenaShip(board, "p1_galeao_1", 5, 4, Direction.E)));
        Resolution first = TestStates.apply(arena, new FireWeapon("p0_galeao_1", 0, new Sector(5, 4)));
        Resolution second = TestStates.apply(first.state(), new FireWeapon("p0_galeao_1", 1, new Sector(5, 4)));
        assertEquals(0, second.state().arena().findShip("p0_galeao_1").orElseThrow().apRemaining());
        rejected(second.state(), new FireWeapon("p0_galeao_1", 2, new Sector(5, 4)), RejectReason.PA_INSUFICIENTE);
    }

    // ------------------------------------------------------------------ Morteiro / 3x3

    @Test
    void morteiroAtingeArea3x3ComAliadoECortaPelaBordaSemExigirLos() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("morteiro"), List.of()), escuna(List.of("canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of()), escuna(List.of("canhao_leve"), List.of())));
        // Alvo (11,5) na borda E: area 3x3 recortada x em {10,11}, y em {4,5,6}.
        // P0: atirador (4,5) fora da area; aliado (10,5) dentro. P1: (11,5) dentro; (9,5) fora.
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 4, 5, Direction.E),
                TestStates.arenaShip(board, "p0_escuna_2", 10, 5, Direction.N),
                TestStates.arenaShip(board, "p1_escuna_1", 11, 5, Direction.E),
                TestStates.arenaShip(board, "p1_escuna_2", 9, 5, Direction.W)));
        Resolution r = TestStates.apply(arena, new FireWeapon("p0_escuna_1", 0, new Sector(11, 5)));
        assertEquals(List.of(EventType.ActivationStarted, EventType.WeaponFired, EventType.APSpent,
                EventType.DamageApplied, EventType.DamageApplied), types(r));
        assertEquals("morteiro", r.events().get(1).get("weaponId"));
        assertEquals(3, r.events().get(2).get("amount"));
        assertEquals(3, r.events().get(2).get("apRemaining"));
        // Ordem (y,x): aliado (10,5) antes do inimigo (11,5); ambos recebem 18 (Morteiro ignora angulo).
        DomainEvent allyDmg = r.events().get(3);
        assertEquals("p0_escuna_2", allyDmg.get("targetId"));
        assertEquals(18, allyDmg.get("amount"));
        assertEquals(28, allyDmg.get("hpBefore"));
        assertEquals(10, allyDmg.get("hpAfter"));
        DomainEvent enemyDmg = r.events().get(4);
        assertEquals("p1_escuna_1", enemyDmg.get("targetId"));
        assertEquals(18, enemyDmg.get("amount"));
        @SuppressWarnings("unchecked")
        Map<String, Object> enemyBreakdown = (Map<String, Object>) enemyDmg.get("breakdown");
        assertEquals("FRONTAL", enemyBreakdown.get("angle"), "Morteiro forca FRONTAL");
        assertEquals(1.0, enemyBreakdown.get("angleFactor"));
        MatchState next = r.state();
        assertEquals(10, next.findShip("p0_escuna_2").orElseThrow().hull(), "fogo amigo atinge aliado");
        assertEquals(10, next.findShip("p1_escuna_1").orElseThrow().hull());
        assertEquals(28, next.findShip("p1_escuna_2").orElseThrow().hull(), "fora da area 3x3 recortada");
        assertEquals(28, next.findShip("p0_escuna_1").orElseThrow().hull(), "atirador fora da area");
    }

    @Test
    void morteiroAceitaCelulaVaziaIgnoraLoSRejeitaForaDoAlcanceEAtingeProprioAtirador() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("morteiro"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        // Celula vazia dentro do alcance 8: sem DamageApplied.
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 0, 0, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 11, 11, Direction.N)));
        Resolution empty = TestStates.apply(arena, new FireWeapon("p0_escuna_1", 0, new Sector(8, 8)));
        assertEquals(List.of(EventType.ActivationStarted, EventType.WeaponFired, EventType.APSpent),
                types(empty));
        // Fora do alcance 8 (distancia 9).
        rejected(arena, new FireWeapon("p0_escuna_1", 0, new Sector(9, 0)), RejectReason.ALVO_FORA_DE_ALCANCE);
        // Celula fora da grade.
        rejected(arena, new FireWeapon("p0_escuna_1", 0, new Sector(12, 0)), RejectReason.ALVO_FORA_DE_ALCANCE);

        // Morteiro nao exige LoS: ilhas entre atirador (5,8) e alvo (5,4) nao impedem o disparo.
        MatchState wall = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 8, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 4, Direction.E)),
                TestStates.arenaCellsWithIslands(new Sector(5, 6), new Sector(5, 5), new Sector(5, 7)));
        Resolution overWall = TestStates.apply(wall, new FireWeapon("p0_escuna_1", 0, new Sector(5, 4)));
        assertEquals(18, overWall.events().stream().filter(e -> e.type() == EventType.DamageApplied)
                .findFirst().orElseThrow().get("amount"));

        // Atirador dentro da propria area 3x3 e atingido (todos os navios ali, inclusive o atirador).
        MatchState selfArea = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 5, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 4, Direction.E)));
        Resolution selfHit = TestStates.apply(selfArea, new FireWeapon("p0_escuna_1", 0, new Sector(5, 5)));
        MatchState after = selfHit.state();
        assertEquals(10, after.findShip("p0_escuna_1").orElseThrow().hull());
        assertEquals(10, after.findShip("p1_escuna_1").orElseThrow().hull());
    }

    // ------------------------------------------------------------------ Evasao

    @Test
    void evasaoAplicaDefesaUmaVezPorTurnoEExpiraNoInicioDoProximoTurno() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of("manobra_evasao"))),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 8, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 4, Direction.E)));
        Resolution skill = TestStates.apply(arena, new UseSkill("p0_escuna_1", 0));
        assertEquals(List.of(EventType.ActivationStarted, EventType.SkillUsed, EventType.EvasionApplied,
                EventType.APSpent), types(skill));
        DomainEvent applied = skill.events().get(2);
        assertEquals("p0_escuna_1", applied.get("shipId"));
        assertEquals(3, applied.get("defense"));
        assertEquals(1, skill.events().get(3).get("amount"));
        assertEquals(5, skill.events().get(3).get("apRemaining"));
        ArenaShipState p0 = skill.state().arena().findShip("p0_escuna_1").orElseThrow();
        assertTrue(p0.evasionActive());
        assertTrue(p0.evasionUsedThisTurn());
        assertEquals(5, p0.apRemaining());
        // 1 uso por turno.
        rejected(skill.state(), new UseSkill("p0_escuna_1", 0), RejectReason.USO_ESGOTADO);

        // Gasta os 5 PA restantes em movimento (sem sobra -> sem Brace) e encerra a ativacao.
        MatchState moved = TestStates.mustResolve(skill.state(), new MoveShip("p0_escuna_1",
                List.of(new Sector(4, 8), new Sector(3, 8), new Sector(2, 8), new Sector(1, 8),
                        new Sector(0, 8))));
        Resolution ended = TestStates.apply(moved, new EndActivation("p0_escuna_1"));
        assertEquals(List.of(EventType.ActivationEnded), types(ended));
        // Turno de P1: sem Brace em P0, o tiro de P1 sofre -3 da Evasao.
        // P1 (5,4) -> P0 (0,8): dist 5 (alcance 5); alvo P0 proa S; vetor alvo->atacante = NE;
        // delta wrap8(1-4) = -3 -> LATERAL x1.25 -> piso(15) - 3 (Evasao) = 12.
        MatchState p1Turn = TestStates.mustResolve(ended.state(), new EndTurn(0));
        assertEquals(1, p1Turn.activePlayer());
        Resolution shot = TestStates.apply(p1Turn, new FireWeapon("p1_escuna_1", 0, new Sector(0, 8)));
        DomainEvent dmg = shot.events().stream().filter(e -> e.type() == EventType.DamageApplied)
                .findFirst().orElseThrow();
        assertEquals(12, dmg.get("amount"));
        @SuppressWarnings("unchecked")
        Map<String, Object> breakdown = (Map<String, Object>) dmg.get("breakdown");
        assertEquals(true, breakdown.get("evasion"));
        assertEquals(3, breakdown.get("defense"));
        assertEquals(15, breakdown.get("flooredBase"));
        assertEquals(12, breakdown.get("finalDamage"));
        assertEquals("LATERAL", breakdown.get("angle"));
        assertEquals(16, shot.state().findShip("p0_escuna_1").orElseThrow().hull());

        // A Evasao continua ativa durante o turno do oponente, e expira no inicio do proximo turno de P0.
        assertTrue(shot.state().arena().findShip("p0_escuna_1").orElseThrow().evasionActive());
        MatchState p1Ended = TestStates.mustResolve(shot.state(),
                new EndActivation("p1_escuna_1"), new EndTurn(1));
        assertEquals(2, p1Ended.arena().round());
        assertEquals(0, p1Ended.activePlayer());
        ArenaShipState p0NextTurn = p1Ended.arena().findShip("p0_escuna_1").orElseThrow();
        assertFalse(p0NextTurn.evasionActive(), "Evasao expira no inicio do proximo turno do dono");
        assertFalse(p0NextTurn.evasionUsedThisTurn(), "uso por turno resetado");
        assertFalse(p0NextTurn.activatedThisTurn());
        // P0 pode usar Evasao novamente no novo turno.
        Resolution reuse = TestStates.apply(p1Ended, new UseSkill("p0_escuna_1", 0));
        assertTrue(reuse.state().arena().findShip("p0_escuna_1").orElseThrow().evasionActive());
    }

    @Test
    void evasaoRejeitaSkillNaoSuportadaESemPa() {
        // Skill passiva (F2) nao e suportada como skill ativa na F1.
        MatchState boardPassive = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of("blindagem_reforcada"))),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        MatchState arenaPassive = TestStates.arenaTurns(boardPassive, 0, 1, 0, List.of(
                TestStates.arenaShip(boardPassive, "p0_escuna_1", 5, 5, Direction.N),
                TestStates.arenaShip(boardPassive, "p1_escuna_1", 11, 11, Direction.N)));
        rejected(arenaPassive, new UseSkill("p0_escuna_1", 0), RejectReason.HABILIDADE_NAO_SUPORTADA);

        // Sem PA: gasta os 6 PA em movimento e tenta usar Evasao (1 PA).
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of("manobra_evasao"))),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 0, 5, Direction.E),
                TestStates.arenaShip(board, "p1_escuna_1", 11, 11, Direction.N)));
        MatchState drained = TestStates.mustResolve(arena, new MoveShip("p0_escuna_1",
                List.of(new Sector(1, 5), new Sector(2, 5), new Sector(3, 5), new Sector(4, 5),
                        new Sector(5, 5), new Sector(6, 5))));
        assertEquals(0, drained.arena().findShip("p0_escuna_1").orElseThrow().apRemaining());
        rejected(drained, new UseSkill("p0_escuna_1", 0), RejectReason.PA_INSUFICIENTE);
        rejected(arena, new UseSkill("p0_escuna_1", 3), RejectReason.SLOT_INVALIDO);
    }

    // ------------------------------------------------------------------ Brace

    @Test
    void braceAcumulaPaNaoGastoConsomeTodasAsCargasNoAtaqueMesmoComDanoZero() {
        // Atacante P0: Fragata com 2 Canhoes Leves (2 slots de arma, PA 6).
        // Defensor P1: Escuna com 1 Canhao Leve (PA 6).
        MatchState board = TestStates.startBoard(1L,
                List.of(fragata(List.of("canhao_leve", "canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_fragata_1", 5, 8, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 4, Direction.E)));
        // Turno 1: P0 passa; P1 encerra ativacao sem gastar PA -> 6 cargas de Brace.
        MatchState p1Turn = TestStates.mustResolve(arena, new EndTurn(0));
        assertEquals(1, p1Turn.activePlayer());
        Resolution p1End = TestStates.apply(p1Turn, new EndActivation("p1_escuna_1"));
        assertEquals(List.of(EventType.ActivationStarted, EventType.BraceGained, EventType.ActivationEnded),
                types(p1End));
        DomainEvent gained = p1End.events().get(1);
        assertEquals("p1_escuna_1", gained.get("shipId"));
        assertEquals(6, gained.get("charges"));
        assertEquals(6, p1End.state().arena().findShip("p1_escuna_1").orElseThrow().braceCharges());

        // Novo turno de P0 (rodada 2): P1 mantem as cargas (expiram so na proxima ativacao de P1).
        MatchState round2 = TestStates.mustResolve(p1End.state(), new EndTurn(1));
        assertEquals(2, round2.arena().round());
        assertEquals(0, round2.activePlayer());
        assertEquals(6, round2.arena().findShip("p1_escuna_1").orElseThrow().braceCharges());

        // 1o tiro: Canhao Leve lateral 15; 6 cargas de Brace reduzem 24 -> dano 0, consome TODAS as cargas.
        Resolution first = TestStates.apply(round2, new FireWeapon("p0_fragata_1", 0, new Sector(5, 4)));
        DomainEvent dmg0 = first.events().stream().filter(e -> e.type() == EventType.DamageApplied)
                .findFirst().orElseThrow();
        assertEquals("p1_escuna_1", dmg0.get("targetId"));
        assertEquals(0, dmg0.get("amount"));
        assertEquals(28, dmg0.get("hpBefore"));
        assertEquals(28, dmg0.get("hpAfter"));
        @SuppressWarnings("unchecked")
        Map<String, Object> b0 = (Map<String, Object>) dmg0.get("breakdown");
        assertEquals(6, b0.get("braceCharges"));
        assertEquals(24.0, b0.get("braceReduction"));
        assertEquals(15, b0.get("flooredBase"));
        assertEquals(0, b0.get("finalDamage"));
        assertFalse(first.events().stream().anyMatch(e -> e.type() == EventType.ShipSunk));
        MatchState afterFirst = first.state();
        assertEquals(0, afterFirst.arena().findShip("p1_escuna_1").orElseThrow().braceCharges(),
                "todas as cargas sao consumidas no ataque recebido");
        assertEquals(28, afterFirst.findShip("p1_escuna_1").orElseThrow().hull());

        // 2o tiro (outra arma da Fragata) no mesmo turno: sem Brace, sofre os 15 integrais.
        Resolution second = TestStates.apply(afterFirst, new FireWeapon("p0_fragata_1", 1, new Sector(5, 4)));
        DomainEvent dmg15 = second.events().stream().filter(e -> e.type() == EventType.DamageApplied)
                .findFirst().orElseThrow();
        assertEquals(15, dmg15.get("amount"));
        assertEquals(13, dmg15.get("hpAfter"));
        assertEquals(13, second.state().findShip("p1_escuna_1").orElseThrow().hull());
        assertEquals(2, second.state().arena().findShip("p0_fragata_1").orElseThrow().apRemaining());
    }

    @Test
    void braceExpiraNoInicioDaProximaAtivacaoDoNavio() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        // Active P1 (defensor) para acumular Brace: move 3 passos (gasta 3 de 6) e encerra -> 3 cargas.
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 1, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 11, 11, Direction.N),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 5, Direction.N)));
        MatchState p1Moved = TestStates.mustResolve(arena, new MoveShip("p1_escuna_1",
                List.of(new Sector(5, 6), new Sector(5, 7), new Sector(5, 8))));
        Resolution p1End = TestStates.apply(p1Moved, new EndActivation("p1_escuna_1"));
        assertEquals(List.of(EventType.BraceGained, EventType.ActivationEnded), types(p1End));
        assertEquals(3, p1End.events().get(0).get("charges"));
        assertEquals(3, p1End.state().arena().findShip("p1_escuna_1").orElseThrow().braceCharges());

        // P1 END_TURN -> P0 turno (rodada 2); P0 END_TURN -> P1 turno (rodada 2).
        MatchState p0Turn = TestStates.mustResolve(p1End.state(), new EndTurn(1));
        assertEquals(0, p0Turn.activePlayer());
        MatchState p1Next = TestStates.mustResolve(p0Turn, new EndTurn(0));
        assertEquals(1, p1Next.activePlayer());
        assertEquals(2, p1Next.arena().round());
        ArenaShipState beforeActivation = p1Next.arena().findShip("p1_escuna_1").orElseThrow();
        assertFalse(beforeActivation.activatedThisTurn());
        assertEquals(3, beforeActivation.braceCharges(), "Brace nao expira no inicio do turno, so da ativacao");

        // Inicio da proxima ativacao do navio: Brace expira (zerado) e PA_turno = 6.
        Resolution rotate = TestStates.apply(p1Next, new RotateShip("p1_escuna_1", 1));
        assertEquals(List.of(EventType.ActivationStarted, EventType.ShipRotated), types(rotate));
        ArenaShipState started = rotate.state().arena().findShip("p1_escuna_1").orElseThrow();
        assertEquals(0, started.braceCharges(), "Brace expira no inicio da proxima ativacao");
        assertEquals(6, started.apRemaining());
        assertEquals(Direction.E, started.bow());
    }

    // ------------------------------------------------------------------ turnos, afundamento e fim da arena

    @Test
    void turnosDaArenaAlternamIncrementamRodadaEResetamFlagsPorTurno() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of("manobra_evasao"))),
                List.of(fragata(List.of("canhao_leve"), List.of())));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 8, Direction.S),
                TestStates.arenaShip(board, "p1_fragata_1", 5, 4, Direction.E)));
        // Rodada 1, P0 ataca e encerra ativacao com 4 PA nao gastos -> 4 cargas de Brace.
        MatchState p0AfterShot = TestStates.mustResolve(arena,
                new FireWeapon("p0_escuna_1", 0, new Sector(5, 4)));
        Resolution p0EndAct = TestStates.apply(p0AfterShot, new EndActivation("p0_escuna_1"));
        assertEquals(List.of(EventType.BraceGained, EventType.ActivationEnded), types(p0EndAct));
        ArenaShipState p0 = p0EndAct.state().arena().findShip("p0_escuna_1").orElseThrow();
        assertEquals(4, p0.braceCharges());
        assertTrue(p0.activatedThisTurn());
        assertEquals(List.of(true), p0.weaponFiredThisTurn());

        // Fim do turno de P0: ATIVACAO aberta bloqueia; depois alterna para o defensor na mesma rodada.
        Resolution ended0 = TestStates.apply(p0EndAct.state(), new EndTurn(0));
        assertEquals(List.of(EventType.TurnEnded, EventType.TurnStarted), types(ended0));
        assertEquals(0, ended0.events().get(0).get("player"));
        assertEquals(1, ended0.events().get(1).get("player"));
        assertEquals(1, ended0.events().get(1).get("round"));
        MatchState p1Turn = ended0.state();
        assertEquals(1, p1Turn.activePlayer());
        assertEquals(1, p1Turn.arena().activePlayer());
        assertEquals(1, p1Turn.arena().round());
        assertEquals(1, p1Turn.arena().turnsTaken());
        // Flags de P0 persistem durante o turno do oponente (Brace ainda vale contra ataques).
        assertTrue(p1Turn.arena().findShip("p0_escuna_1").orElseThrow().activatedThisTurn());
        assertEquals(4, p1Turn.arena().findShip("p0_escuna_1").orElseThrow().braceCharges());

        // Fim do turno de P1: rodada 2, atacante age primeiro; flags de P0 resetadas (Brace mantido).
        Resolution ended1 = TestStates.apply(p1Turn, new EndTurn(1));
        MatchState round2 = ended1.state();
        assertEquals(2, round2.arena().round());
        assertEquals(2, round2.arena().turnsTaken());
        assertEquals(0, round2.activePlayer());
        assertEquals(0, round2.arena().activePlayer());
        ArenaShipState p0Round2 = round2.arena().findShip("p0_escuna_1").orElseThrow();
        assertFalse(p0Round2.activatedThisTurn());
        assertEquals(List.of(false), p0Round2.weaponFiredThisTurn());
        assertEquals(4, p0Round2.braceCharges(), "Brace expira na proxima ativacao, nao no turno");

        // P0 inicia nova ativacao: Brace zera, arma pode disparar de novo no novo turno.
        MatchState moved = TestStates.mustResolve(round2, new MoveShip("p0_escuna_1",
                List.of(new Sector(5, 7))));
        ArenaShipState started = moved.arena().findShip("p0_escuna_1").orElseThrow();
        assertEquals(0, started.braceCharges());
        assertEquals(5, started.apRemaining());
        assertEquals(List.of(false), started.weaponFiredThisTurn());
        Resolution firedAgain = TestStates.apply(moved, new FireWeapon("p0_escuna_1", 0, new Sector(5, 4)));
        assertEquals(true, firedAgain.events().stream().anyMatch(e -> e.type() == EventType.WeaponFired));
    }

    @Test
    void endTurnDaArenaRejeitaJogadorErradoAtivacaoAbertaEFaseInvalida() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 8, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 4, Direction.E)));
        rejected(arena, new EndTurn(1), RejectReason.JOGADOR_INVALIDO);
        rejected(arena, new EndTurn(2), RejectReason.JOGADOR_INVALIDO);
        MatchState open = TestStates.mustResolve(arena, new MoveShip("p0_escuna_1", List.of(new Sector(5, 7))));
        rejected(open, new EndTurn(0), RejectReason.ATIVACAO_EM_ANDAMENTO);
        rejected(MatchState.initial(1L, "layout_01"), new EndTurn(0), RejectReason.FASE_INVALIDA);
        // Comandos de arena em fase errada.
        rejected(TestStates.board1v1(1L), new RotateShip("p0_escuna_1", 1), RejectReason.FASE_INVALIDA);
        rejected(TestStates.board1v1(1L), new FireWeapon("p0_escuna_1", 0, new Sector(0, 0)),
                RejectReason.FASE_INVALIDA);
        rejected(TestStates.board1v1(1L), new UseSkill("p0_escuna_1", 0), RejectReason.FASE_INVALIDA);
        rejected(TestStates.board1v1(1L), new PlaceShip("p0_escuna_1", ArenaEdge.S, new Sector(0, 11),
                Direction.N), RejectReason.FASE_INVALIDA);
    }

    @Test
    void afundamentoEmiteShipSunkEEncerraAArenaEmARENA_HARVESTEResolveParaResult() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of())));
        // P1 fragil: Casco 10 (<= dano 15 do Canhao Leve lateral).
        board = board.withShip(board.findShip("p1_escuna_1").orElseThrow().withHull(10));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 8, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 4, Direction.E)));
        Resolution r = TestStates.apply(arena, new FireWeapon("p0_escuna_1", 0, new Sector(5, 4)));
        // F1-S5: ArenaEnded -> colheita automatica (ARENA_HARVEST) -> MatchEnded; P1 era a unica nave da frota.
        assertEquals(List.of(EventType.ActivationStarted, EventType.WeaponFired, EventType.APSpent,
                EventType.DamageApplied, EventType.ShipSunk, EventType.ArenaEnded, EventType.ArenaHarvested,
                EventType.MatchEnded), types(r));
        DomainEvent dmg = r.events().get(3);
        assertEquals(15, dmg.get("amount"));
        assertEquals(10, dmg.get("hpBefore"));
        assertEquals(0, dmg.get("hpAfter"));
        DomainEvent sunk = r.events().get(4);
        assertEquals("p1_escuna_1", sunk.get("shipId"));
        assertEquals(1, sunk.get("owner"));
        assertEquals(Map.of("x", 5, "y", 4), sunk.get("cell"));
        DomainEvent arenaEnded = r.events().get(5);
        assertEquals(0, arenaEnded.get("winner"));
        assertEquals("FROTA_ANULADA", arenaEnded.get("reason"));
        assertEquals(1, arenaEnded.get("round"));
        DomainEvent harvested = r.events().get(6);
        assertEquals(List.of("p0_escuna_1"), harvested.get("returnedShips"));
        assertEquals(List.of("p1_escuna_1"), harvested.get("removedShips"));
        DomainEvent ended = r.events().get(7);
        assertEquals(0, ended.get("winner"));
        assertEquals("VICTORY", ended.get("result"));
        assertEquals("FROTA_INIMIGA_ANULADA", ended.get("reason"));

        MatchState after = r.state();
        assertEquals(MatchPhase.RESULT, after.phase());
        assertEquals(0, after.winner());
        assertEquals("FROTA_INIMIGA_ANULADA", after.endReason());
        assertEquals(-1, after.activePlayer());
        assertEquals(null, after.activeShipId());
        assertEquals(null, after.arena(), "ArenaState e limpo na colheita");
        assertTrue(after.findShip("p1_escuna_1").isEmpty(), "afundado removido de ships");
        assertTrue(after.fleetOf(1).isEmpty(), "afundado removido da frota");
        assertEquals(1, after.fleetOf(0).size());
        assertEquals(1, after.stats().arenasPlayed());
        assertEquals(1, after.stats().shipsSunk());
        assertEquals(10, after.stats().damageDealt(), "dano efetivo ao Casco: 10 (hpBefore - hpAfter)");
        assertEquals(1, after.stats().rounds());
        // RESULT congela o estado: comandos de tabuleiro/arena sao rejeitados sem mutar.
        rejected(after, new FireWeapon("p0_escuna_1", 0, new Sector(5, 4)), RejectReason.FASE_INVALIDA);
        rejected(after, new EndTurn(0), RejectReason.FASE_INVALIDA);
        rejected(after, new EndActivation("p0_escuna_1"), RejectReason.FASE_INVALIDA);
        rejected(after, new MoveShip("p0_escuna_1", List.of(new Sector(5, 7))), RejectReason.FASE_INVALIDA);
        // CONFIRM_RESULT e o unico comando aceito em RESULT: emite MatchClosed e mantem a fase/resultado.
        Resolution closed = TestStates.apply(after, new com.dsg.corsarios.core.command.ConfirmResult());
        assertEquals(List.of(EventType.MatchClosed), types(closed));
        assertEquals(MatchPhase.RESULT, closed.state().phase());
        assertEquals(0, closed.state().winner());
        assertEquals(after.eventSeq() + 1L, closed.state().eventSeq());
    }

    @Test
    void arenaComNaviosDosDoisLadosContinuaAposAfundarUmAlvo() {
        // P0 2 naves; P1 2 naves (uma fragil). Afundar uma nave de P1 nao encerra a arena.
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"), List.of())),
                List.of(escuna(List.of("canhao_leve"), List.of()), escuna(List.of("canhao_leve"), List.of())));
        board = board.withShip(board.findShip("p1_escuna_1").orElseThrow().withHull(10));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 8, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 4, Direction.E),
                TestStates.arenaShip(board, "p1_escuna_2", 11, 11, Direction.N)));
        Resolution r = TestStates.apply(arena, new FireWeapon("p0_escuna_1", 0, new Sector(5, 4)));
        assertTrue(r.events().stream().anyMatch(e -> e.type() == EventType.ShipSunk));
        assertFalse(r.events().stream().anyMatch(e -> e.type() == EventType.ArenaEnded),
                "P1 ainda tem outro navio vivo na arena");
        assertEquals(MatchPhase.ARENA_TURNS, r.state().phase());
        // Navio afundado nao pode mais agir nem ser alvo de tiro direto.
        MatchState p1Turn = TestStates.mustResolve(r.state(),
                new EndActivation("p0_escuna_1"), new EndTurn(0));
        assertEquals(1, p1Turn.activePlayer());
        rejected(p1Turn, new EndActivation("p1_escuna_1"), RejectReason.NAVIO_FORA_DA_ARENA);
        // P1 restante encerra ativacao e turno; P0 tenta atirar no navio afundado -> ALVO_INVALIDO.
        MatchState p1Done = TestStates.mustResolve(p1Turn,
                new EndActivation("p1_escuna_2"), new EndTurn(1));
        assertEquals(0, p1Done.activePlayer());
        rejected(p1Done, new FireWeapon("p0_escuna_1", 0, new Sector(5, 4)), RejectReason.ALVO_INVALIDO);
    }

    @Test
    void determinismoDaArenaMesmaSequenciaEm3Execucoes() {
        List<String> hashes = new ArrayList<>();
        for (int run = 0; run < 3; run++) {
            MatchState board = TestStates.startBoard(1L,
                    List.of(escuna(List.of("canhao_leve"), List.of("manobra_evasao"))),
                    List.of(escuna(List.of("canhao_leve"), List.of())));
            MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                    TestStates.arenaShip(board, "p0_escuna_1", 5, 8, Direction.S),
                    TestStates.arenaShip(board, "p1_escuna_1", 5, 4, Direction.E)));
            MatchState s = TestStates.mustResolve(arena,
                    new UseSkill("p0_escuna_1", 0),
                    new MoveShip("p0_escuna_1", List.of(new Sector(5, 7))),
                    new FireWeapon("p0_escuna_1", 0, new Sector(5, 4)),
                    new EndActivation("p0_escuna_1"),
                    new EndTurn(0),
                    new FireWeapon("p1_escuna_1", 0, new Sector(5, 7)),
                    new EndActivation("p1_escuna_1"),
                    new EndTurn(1));
            hashes.add(StateHash.of(s));
        }
        assertEquals(hashes.get(0), hashes.get(1));
        assertEquals(hashes.get(1), hashes.get(2));
    }
}
