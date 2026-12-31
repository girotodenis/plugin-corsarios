package com.dsg.corsarios.core.debug;

import com.dsg.corsarios.core.command.MoveShip;
import com.dsg.corsarios.core.command.UseSkill;
import com.dsg.corsarios.core.config.TestStates;
import com.dsg.corsarios.core.flow.StateHash;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.rules.VictoryChecker;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DebugSnapshotTest {

    private static MatchState board() {
        return TestStates.board1v1(1);
    }

    private static MatchState arenaAfterSkillAndMove() {
        MatchState board = board();
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 2, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 9, Direction.E)));
        arena = TestStates.apply(arena, new UseSkill("p0_escuna_1", 0)).state();
        return TestStates.apply(arena, new MoveShip("p0_escuna_1", List.of(new Sector(5, 3)))).state();
    }

    @Test
    void snapshotDoTabuleiroTrazFaseRodadaAtivoSeedHashFrotasENavios() {
        MatchState state = board();

        DebugSnapshot snap = DebugSnapshot.of(state);

        assertEquals(1L, snap.seed());
        assertEquals("layout_01", snap.mapId());
        assertEquals(MatchPhase.BOARD_TURN, snap.phase());
        assertEquals(1, snap.round());
        assertEquals(0, snap.activePlayer());
        assertNull(snap.activeShipId());
        assertEquals(state.eventSeq(), snap.eventSeq());
        assertEquals(StateHash.of(state), snap.stateHash());
        assertEquals(-1, snap.winner());
        assertNull(snap.endReason());
        assertEquals(1, snap.fleetCountP0());
        assertEquals(1, snap.fleetCountP1());
        assertEquals(state.stats(), snap.stats());
        assertNull(snap.arena());
        assertEquals(2, snap.ships().size());

        DebugSnapshot.ShipDebug p0 = snap.findShip("p0_escuna_1").orElseThrow();
        assertEquals(0, p0.owner());
        assertEquals("escuna", p0.classId());
        assertEquals(28, p0.hull());
        assertEquals(28, p0.hullMax());
        assertEquals(6, p0.sail());
        assertEquals(6, p0.sailMax());
        assertEquals(new Sector(4, 8), p0.boardPos());
        assertEquals(Direction.N, p0.bowHeading());
        assertFalse(p0.activatedThisTurn());
        assertFalse(p0.sunk());
        assertEquals(List.of("canhao_leve"), p0.weaponIds());
        assertEquals(List.of("manobra_evasao"), p0.skillIds());
        assertNull(p0.arena());
        assertTrue(snap.findShip("inexistente").isEmpty());
        assertTrue(snap.findShip(null).isEmpty());
        // listas imutaveis
        assertThrows(UnsupportedOperationException.class, () -> snap.ships().add(p0));
        assertThrows(UnsupportedOperationException.class, () -> p0.missionBonuses().add("polvora"));
    }

    @Test
    void snapshotDaArenaTrazStatusCompletoDoNavioSelecionado() {
        MatchState state = arenaAfterSkillAndMove();

        DebugSnapshot snap = DebugSnapshot.of(state);

        assertEquals(MatchPhase.ARENA_TURNS, snap.phase());
        assertNotNull(snap.arena());
        DebugSnapshot.ArenaDebug arena = snap.arena();
        assertEquals("bp_lighthouse", arena.blueprintId());
        assertEquals(new Sector(4, 4), arena.sourceSector());
        assertEquals(12, arena.size());
        assertEquals(0, arena.attackerPlayer());
        assertEquals(1, arena.defenderPlayer());
        assertEquals(2, arena.deploymentOrderSize());
        assertEquals(0, arena.activePlayer());
        assertEquals(1, arena.round());
        assertEquals(0, arena.turnsTaken());

        DebugSnapshot.ShipDebug p0 = snap.findShip("p0_escuna_1").orElseThrow();
        // estado do tabuleiro permanece intacto enquanto o runtime vive na arena
        assertEquals(new Sector(4, 8), p0.boardPos());
        assertEquals(Direction.N, p0.bowHeading());
        assertNotNull(p0.arena());
        DebugSnapshot.ArenaShipDebug a = p0.arena();
        assertEquals(new Sector(5, 3), a.pos());
        assertEquals(Direction.S, a.bow());
        assertEquals(4, a.apRemaining());
        assertEquals(6, a.apMoveMax());
        assertEquals(1, a.movementSpent());
        assertEquals(0, a.braceCharges());
        assertTrue(a.evasionActive());
        assertTrue(a.evasionUsedThisTurn());
        assertFalse(a.freeRotationUsed());
        assertEquals(1, a.weaponFiredThisTurn().size());
        assertFalse(a.weaponFiredThisTurn().get(0));
        // activatedThisTurn e marcado no END_ACTIVATION; durante a ativacao em curso permanece false
        assertFalse(a.activatedThisTurn());

        DebugSnapshot.ShipDebug p1 = snap.findShip("p1_escuna_1").orElseThrow();
        assertNotNull(p1.arena());
        assertEquals(new Sector(5, 9), p1.arena().pos());
        assertEquals(0, p1.arena().apRemaining());
        assertFalse(p1.arena().evasionActive());
        assertThrows(UnsupportedOperationException.class, () -> a.weaponFiredThisTurn().set(0, true));
    }

    @Test
    void snapshotDoResultadoTrazWinnerEndReasonEFaseCongelada() {
        MatchState result = board().withResult(0, VictoryChecker.REASON_ENEMY_FLEET_DESTROYED);

        DebugSnapshot snap = DebugSnapshot.of(result);

        assertEquals(MatchPhase.RESULT, snap.phase());
        assertEquals(0, snap.winner());
        assertEquals(VictoryChecker.REASON_ENEMY_FLEET_DESTROYED, snap.endReason());
        assertEquals(-1, snap.activePlayer());
        assertNull(snap.activeShipId());
        assertNull(snap.arena());
        assertTrue(snap.toText().contains("winner 0 | motivo FROTA_INIMIGA_ANULADA"));
        assertEquals(snap.toText(), snap.toText());
    }

    @Test
    void textoDoSnapshotEDeterministicoEContemSecoesEsperadas() {
        DebugSnapshot snap = DebugSnapshot.of(arenaAfterSkillAndMove());

        String text = snap.toText();

        assertEquals(text, DebugSnapshot.of(arenaAfterSkillAndMove()).toText());
        assertTrue(text.contains("seed 1 | mapa layout_01 | fase ARENA_TURNS | rodada 1"));
        assertTrue(text.contains("ativo J1 | navio ativo p0_escuna_1 | eventSeq "));
        assertTrue(text.contains("hash " + StateHash.of(arenaAfterSkillAndMove())));
        assertTrue(text.contains("frotas J1=1 J2=1"));
        assertTrue(text.contains("arena bp_lighthouse 12x12 | atacante J1 | defensor J2"));
        assertTrue(text.contains("navio p0_escuna_1 J1 escuna casco 28/28 velame 6/6 @Sector[x=4, y=8] proa N"));
        assertTrue(text.contains("  arena pos Sector[x=5, y=3] proa S PA 4/6 mov 1 brace 0 evasao=true"));
    }

    @Test
    void overlayModelIncluiSelecaoEPaDoNavioSelecionado() {
        MatchState state = arenaAfterSkillAndMove();

        DebugOverlayModel model = DebugOverlayModel.of(state, "p0_escuna_1");
        DebugOverlayModel again = DebugOverlayModel.of(state, "p0_escuna_1");

        assertEquals("p0_escuna_1", model.selectedShipId());
        assertEquals(model.text(), again.text());
        Optional<DebugSnapshot.ShipDebug> selected = model.selectedShip();
        assertTrue(selected.isPresent());
        assertEquals(model.snapshot().stateHash(), StateHash.of(state));
        String text = model.text();
        assertTrue(text.contains("selecionado: p0_escuna_1 | casco 28/28 | velame 6/6"));
        assertTrue(text.contains("  PA 4/6 | mov 1 | brace 0 | evasao=true | armas=[false]"));
        assertTrue(text.contains("fase ARENA_TURNS"));
    }

    @Test
    void overlayModelSemSelecaoOuComIdDesconhecidoECasse() {
        MatchState state = board();

        DebugOverlayModel none = DebugOverlayModel.of(state);
        assertNull(none.selectedShipId());
        assertTrue(none.selectedShip().isEmpty());
        assertTrue(none.text().endsWith("selecionado: -"));
        assertEquals(none.text(), DebugOverlayModel.of(state, "  ").text());

        DebugOverlayModel unknown = DebugOverlayModel.of(state, "navio_x");
        assertEquals("navio_x", unknown.selectedShipId());
        assertTrue(unknown.selectedShip().isEmpty());
        assertTrue(unknown.text().endsWith("selecionado: navio_x (nao encontrado)"));

        DebugOverlayModel onBoard = DebugOverlayModel.of(state, "p0_escuna_1");
        assertTrue(onBoard.text().contains("selecionado: p0_escuna_1 | casco 28/28"));
        assertFalse(onBoard.text().contains("  PA "), "fora da arena nao ha linha de PA");

        assertThrows(NullPointerException.class, () -> DebugOverlayModel.of(null, "p0_escuna_1"));
        assertThrows(NullPointerException.class, () -> DebugSnapshot.of(null));
    }
}
