package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.TestStates;
import com.dsg.corsarios.core.model.FleetEntry;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.VictoryChecker.ResultType;
import com.dsg.corsarios.core.rules.VictoryChecker.VictoryEvaluation;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VictoryCheckerTest {

    private static MatchState withoutShips(MatchState state, Set<String> removedIds) {
        List<List<FleetEntry>> fleets = new ArrayList<>();
        for (int p = 0; p <= 1; p++) {
            List<FleetEntry> entries = new ArrayList<>();
            for (FleetEntry e : state.fleetOf(p)) {
                if (!removedIds.contains(e.shipId())) {
                    entries.add(e);
                }
            }
            fleets.add(entries);
        }
        List<ShipState> ships = new ArrayList<>();
        for (ShipState s : state.ships()) {
            if (!removedIds.contains(s.id())) {
                ships.add(s);
            }
        }
        return state.withFleetsAndShips(fleets, ships);
    }

    @Test
    void emAndamentoOuFleetBuildRetornaNone() {
        VictoryEvaluation initial = VictoryChecker.evaluate(MatchState.initial(1L, "layout_01"));
        assertEquals(ResultType.NONE, initial.result());
        assertEquals(-1, initial.winner());
        assertNull(initial.reason());
        assertFalse(initial.matchEnded());

        MatchState board = TestStates.board1v1(1L);
        VictoryEvaluation ongoing = VictoryChecker.evaluate(board);
        assertEquals(ResultType.NONE, ongoing.result());
        assertEquals(-1, ongoing.winner());
        assertNull(ongoing.reason());
        assertFalse(ongoing.matchEnded());
        assertEquals(1, VictoryChecker.aliveShips(board, 0));
        assertEquals(1, VictoryChecker.aliveShips(board, 1));
    }

    @Test
    void frotaInimigaZeradaEhVitoriaDeP0() {
        MatchState board = TestStates.board1v1(1L);
        MatchState p1Gone = withoutShips(board, Set.of("p1_escuna_1"));
        VictoryEvaluation eval = VictoryChecker.evaluate(p1Gone);
        assertEquals(ResultType.VICTORY, eval.result());
        assertEquals(0, eval.winner());
        assertEquals(VictoryChecker.REASON_ENEMY_FLEET_DESTROYED, eval.reason());
        assertTrue(eval.matchEnded());
        assertEquals(1, VictoryChecker.aliveShips(p1Gone, 0));
        assertEquals(0, VictoryChecker.aliveShips(p1Gone, 1));
    }

    @Test
    void frotaPropriaZeradaEhDerrotaDeP0() {
        MatchState board = TestStates.board1v1(1L);
        MatchState p0Gone = withoutShips(board, Set.of("p0_escuna_1"));
        VictoryEvaluation eval = VictoryChecker.evaluate(p0Gone);
        assertEquals(ResultType.DEFEAT, eval.result());
        assertEquals(1, eval.winner());
        assertEquals(VictoryChecker.REASON_OWN_FLEET_DESTROYED, eval.reason());
        assertTrue(eval.matchEnded());
    }

    @Test
    void ambasAsFrotasZeradasNoMesmoEventoEhEmpate() {
        MatchState board = TestStates.board1v1(1L);
        MatchState bothGone = withoutShips(board, Set.of("p0_escuna_1", "p1_escuna_1"));
        VictoryEvaluation eval = VictoryChecker.evaluate(bothGone);
        assertEquals(ResultType.DRAW, eval.result());
        assertEquals(2, eval.winner());
        assertEquals(VictoryChecker.REASON_BOTH_FLEETS_DESTROYED, eval.reason());
        assertTrue(eval.matchEnded());
    }

    @Test
    void navioAfundadoContaComoZeradoMesmoAntesDaRemocao() {
        MatchState board = TestStates.board1v1(1L);
        MatchState p1Sunk = board.withShip(board.findShip("p1_escuna_1").orElseThrow().withSunk(true));
        assertEquals(ResultType.VICTORY, VictoryChecker.evaluate(p1Sunk).result());
        assertEquals(0, VictoryChecker.aliveShips(p1Sunk, 1));
        // P0 tambem afundado (mas ainda na lista): 0x0 -> empate.
        MatchState bothSunk = p1Sunk.withShip(p1Sunk.findShip("p0_escuna_1").orElseThrow().withSunk(true));
        VictoryEvaluation eval = VictoryChecker.evaluate(bothSunk);
        assertEquals(ResultType.DRAW, eval.result());
        assertEquals(2, eval.winner());
    }

    @Test
    void frotaComMultiplosNaviosSoZeraQuandoTodosSaem() {
        MatchState board = TestStates.startBoard(1L,
                List.of(TestStates.escuna(), TestStates.escuna()),
                List.of(TestStates.escuna(), TestStates.escuna()));
        // P1 perde um navio: partida continua.
        MatchState oneLeft = withoutShips(board, Set.of("p1_escuna_1"));
        assertEquals(ResultType.NONE, VictoryChecker.evaluate(oneLeft).result());
        assertEquals(1, VictoryChecker.aliveShips(oneLeft, 1));
        // P1 perde o segundo: vitoria de P0.
        MatchState noneLeft = withoutShips(oneLeft, Set.of("p1_escuna_2"));
        VictoryEvaluation eval = VictoryChecker.evaluate(noneLeft);
        assertEquals(ResultType.VICTORY, eval.result());
        assertEquals(0, eval.winner());
    }

    @Test
    void entradasInvalidasFalham() {
        assertThrows(IllegalArgumentException.class, () -> VictoryChecker.evaluate(null));
        assertThrows(IllegalArgumentException.class, () -> VictoryChecker.aliveShips(TestStates.board1v1(1L), 2));
        assertThrows(IllegalArgumentException.class, () -> VictoryChecker.aliveShips(null, 0));
    }
}
