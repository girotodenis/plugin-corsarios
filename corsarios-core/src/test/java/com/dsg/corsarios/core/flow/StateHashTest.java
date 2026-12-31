package com.dsg.corsarios.core.flow;

import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.RngCounters;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StateHashTest {

    @Test
    void jsonCanonicoEHashGoldenDoEstadoInicial() {
        MatchState initial = MatchState.initial(42L, "layout_01");
        String expectedJson = "{\"activePlayer\":-1,\"initiativePlayer\":-1,\"mapId\":\"layout_01\","
                + "\"phase\":\"FLEET_BUILD\",\"rngCounters\":{},\"round\":0,\"schemaVersion\":\"1.0\",\"seed\":42}";
        assertEquals(expectedJson, StateHash.canonicalJson(initial));
        assertEquals("b2fe32a4b93b873066e6bd5c4098e716550f1573ce82a8f1c4f23817ef9e7c6c", StateHash.of(initial));
        assertEquals(64, StateHash.of(initial).length());
    }

    @Test
    void hashGoldenDeEstadoComTurnoECounters() {
        RngCounters counters = new RngCounters(new LinkedHashMap<>(Map.of(
                "mission_spawn", 3L, "board_init", 2L)));
        MatchState state = new MatchState("1.0", 42L, "layout_01", MatchPhase.BOARD_TURN, 1, 1, 0, counters);
        String expectedJson = "{\"activePlayer\":0,\"initiativePlayer\":1,\"mapId\":\"layout_01\","
                + "\"phase\":\"BOARD_TURN\",\"rngCounters\":{\"board_init\":2,\"mission_spawn\":3},"
                + "\"round\":1,\"schemaVersion\":\"1.0\",\"seed\":42}";
        assertEquals(expectedJson, StateHash.canonicalJson(state));
        assertEquals("3cd3babecd71215af8d0c0645220f6f15843e3951e40488925acf9b72f9bf13a", StateHash.of(state));
    }

    @Test
    void mesmaEntradaProduzOMesmoHashEmRepeticoes() {
        MatchState a = MatchState.initial(7L, "layout_01");
        MatchState b = MatchState.initial(7L, "layout_01");
        assertEquals(StateHash.of(a), StateHash.of(b));
        for (int i = 0; i < 3; i++) {
            assertEquals(StateHash.of(a), StateHash.of(MatchState.initial(7L, "layout_01")));
        }
    }

    @Test
    void hashEhSensivelACadaCampoDeEstado() {
        MatchState base = MatchState.initial(42L, "layout_01");
        String h = StateHash.of(base);

        assertNotEquals(h, StateHash.of(new MatchState("1.0", 43L, "layout_01", MatchPhase.FLEET_BUILD, 0, -1, -1,
                RngCounters.empty())), "seed");
        assertNotEquals(h, StateHash.of(new MatchState("1.0", 42L, "layout_02", MatchPhase.FLEET_BUILD, 0, -1, -1,
                RngCounters.empty())), "mapId");
        assertNotEquals(h, StateHash.of(new MatchState("1.0", 42L, "layout_01", MatchPhase.BOARD_SETUP, 0, -1, -1,
                RngCounters.empty())), "phase");
        assertNotEquals(h, StateHash.of(new MatchState("1.0", 42L, "layout_01", MatchPhase.FLEET_BUILD, 1, -1, -1,
                RngCounters.empty())), "round");
        assertNotEquals(h, StateHash.of(new MatchState("1.0", 42L, "layout_01", MatchPhase.FLEET_BUILD, 0, 0, -1,
                RngCounters.empty())), "initiativePlayer");
        assertNotEquals(h, StateHash.of(new MatchState("1.0", 42L, "layout_01", MatchPhase.FLEET_BUILD, 0, -1, 1,
                RngCounters.empty())), "activePlayer");
        assertNotEquals(h, StateHash.of(new MatchState("2.0", 42L, "layout_01", MatchPhase.FLEET_BUILD, 0, -1, -1,
                RngCounters.empty())), "schemaVersion");
        assertNotEquals(h, StateHash.of(base.withRngCounters(RngCounters.empty().withCounter("board_init", 1L))),
                "rngCounters");
    }

    @Test
    void rngCountersSaoCanonicosIndependenteDaOrdemDeInsercao() {
        Map<String, Long> m1 = new LinkedHashMap<>();
        m1.put("board_init", 2L);
        m1.put("mission_spawn", 3L);
        Map<String, Long> m2 = new LinkedHashMap<>();
        m2.put("mission_spawn", 3L);
        m2.put("board_init", 2L);
        MatchState a = MatchState.initial(42L, "layout_01").withRngCounters(new RngCounters(m1));
        MatchState b = MatchState.initial(42L, "layout_01").withRngCounters(new RngCounters(m2));
        assertEquals(StateHash.canonicalJson(a), StateHash.canonicalJson(b));
        assertEquals(StateHash.of(a), StateHash.of(b));
        assertTrue(StateHash.canonicalJson(a).contains("\"rngCounters\":{\"board_init\":2,\"mission_spawn\":3}"));
    }

    @Test
    void contadorZeroNaoAlteraOHashEmRelacaoAoStreamAusente() {
        MatchState base = MatchState.initial(42L, "layout_01");
        MatchState withZero = base.withRngCounters(RngCounters.empty().withCounter("board_init", 0L));
        assertEquals(StateHash.of(base), StateHash.of(withZero));
    }

    @Test
    void withPhaseEPreservacaoDeCounters() {
        RngCounters counters = RngCounters.empty().withCounter("board_init", 5L);
        MatchState base = MatchState.initial(42L, "layout_01").withRngCounters(counters);
        MatchState next = base.withPhase(MatchPhase.BOARD_TURN, 1, 0, 0);
        assertEquals(MatchPhase.BOARD_TURN, next.phase());
        assertEquals(1, next.round());
        assertEquals(0, next.initiativePlayer());
        assertEquals(0, next.activePlayer());
        assertEquals(counters, next.rngCounters());
        assertEquals(base.seed(), next.seed());
        assertEquals(base.mapId(), next.mapId());
        assertNotEquals(StateHash.of(base), StateHash.of(next));
    }

    @Test
    void entradasInvalidasFalham() {
        assertThrows(IllegalArgumentException.class, () -> StateHash.of(null));
        assertThrows(IllegalArgumentException.class, () -> StateHash.canonicalJson(null));
        assertThrows(IllegalArgumentException.class, () -> MatchState.initial(1L, " "));
        assertThrows(IllegalArgumentException.class, () -> new MatchState("1.0", 1L, "layout_01", null, 0, -1, -1,
                RngCounters.empty()));
        assertThrows(IllegalArgumentException.class, () -> new MatchState("1.0", 1L, "layout_01",
                MatchPhase.FLEET_BUILD, -1, -1, -1, RngCounters.empty()));
    }
}
