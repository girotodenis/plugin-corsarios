package com.dsg.corsarios.core.flow;

import com.dsg.corsarios.core.command.BuildFleet;
import com.dsg.corsarios.core.config.ConfigLoader;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.MapLayout;
import com.dsg.corsarios.core.config.TestConfigs;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.MatchStateCodec;
import com.dsg.corsarios.core.model.MatchStats;
import com.dsg.corsarios.core.model.RngCounters;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.FleetValidator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StateHashTest {

    private static final GameConfig CONFIG = TestConfigs.load();
    private static final MapLayout LAYOUT = ConfigLoader.loadLayoutClasspath(ConfigLoader.LAYOUT_01_RESOURCE, CONFIG)
            .layout();

    private static MatchState boardStateSeed42() {
        MatchState s = MatchState.initial(42L, "layout_01");
        List<FleetValidator.ShipSelection> fleet = List.of(
                new FleetValidator.ShipSelection("escuna", List.of("canhao_leve"), List.of("manobra_evasao")));
        Resolution r1 = ActionResolver.resolve(s, new BuildFleet(0, fleet), CONFIG, LAYOUT);
        Resolution r2 = ActionResolver.resolve(r1.state(), new BuildFleet(1, fleet), CONFIG, LAYOUT);
        return r2.state();
    }

    @Test
    void jsonCanonicoEHashGoldenDoEstadoInicial() {
        MatchState initial = MatchState.initial(42L, "layout_01");
        String expectedJson = "{\"activePlayer\":-1,\"activeShipId\":null,\"arena\":null,\"board\":null,"
                + "\"endReason\":null,\"eventSeq\":0,"
                + "\"fleets\":[[],[]],\"initiativePlayer\":-1,\"mapId\":\"layout_01\",\"phase\":\"FLEET_BUILD\","
                + "\"rngCounters\":{\"counters\":{}},\"round\":0,\"schemaVersion\":\"1.0\",\"seed\":42,"
                + "\"ships\":[],\"stats\":{\"arenasPlayed\":0,\"damageDealt\":0,\"engagements\":0,"
                + "\"missionsCollected\":0,\"missionsSpawned\":0,\"moves\":0,\"rounds\":0,\"shipsSunk\":0},"
                + "\"winner\":-1}";
        assertEquals(expectedJson, StateHash.canonicalJson(initial));
        assertEquals("9810dc10982e5fd1882e1b01781aa9b5a7bc5bca983796fadbdcce373cfa862a", StateHash.of(initial));
        assertEquals(64, StateHash.of(initial).length());
    }

    @Test
    void hashGoldenDoEstadoDeTabuleiroCompleto() {
        MatchState state = boardStateSeed42();
        assertEquals(MatchPhase.BOARD_TURN, state.phase());
        assertEquals(1, state.round());
        assertEquals(1, state.initiativePlayer());
        assertEquals(1, state.activePlayer());
        assertEquals(2, state.board().missions().size());
        assertEquals(7L, state.eventSeq());
        assertEquals(2, state.stats().missionsSpawned());
        assertEquals("22020d9fe0279220cb05cb5b784062200b35fea71ef37bc880951773ed42dcd9", StateHash.of(state));
        // O JSON canonico cobre frotas, navios, tabuleiro, missoes, estatisticas e RNG.
        String json = StateHash.canonicalJson(state);
        assertTrue(json.contains("\"fleets\":"), json);
        assertTrue(json.contains("\"ships\":"), json);
        assertTrue(json.contains("\"missions\":["), json);
        assertTrue(json.contains("\"lighthouseSector\":{\"x\":4,\"y\":4}"), json);
        assertTrue(json.contains("\"nextMissionSeq\":3"), json);
        assertTrue(json.contains("\"board_init\":1"), json);
        assertTrue(json.contains("\"mission_spawn\":2"), json);
        assertTrue(json.contains("\"movedThisActivation\":false"), json);
    }

    @Test
    void roundTripToJsonFromJsonPreservaEstadoEHash() {
        MatchState state = boardStateSeed42();
        String json = MatchStateCodec.toJson(state);
        MatchState back = MatchStateCodec.fromJson(json);
        assertEquals(state, back);
        assertEquals(StateHash.of(state), StateHash.of(back));
        assertEquals(StateHash.canonicalJson(state), StateHash.canonicalJson(back));
    }

    @Test
    void mesmaEntradaProduzOMesmoHashEmRepeticoes() {
        MatchState a = MatchState.initial(7L, "layout_01");
        MatchState b = MatchState.initial(7L, "layout_01");
        assertEquals(StateHash.of(a), StateHash.of(b));
        for (int i = 0; i < 3; i++) {
            assertEquals(StateHash.of(a), StateHash.of(MatchState.initial(7L, "layout_01")));
        }
        for (int i = 0; i < 3; i++) {
            assertEquals(StateHash.of(boardStateSeed42()), StateHash.of(boardStateSeed42()));
        }
    }

    @Test
    void hashEhSensivelACadaCampoDeEstado() {
        MatchState base = MatchState.initial(42L, "layout_01");
        String h = StateHash.of(base);
        assertNotEquals(h, StateHash.of(MatchState.initial(43L, "layout_01")), "seed");
        assertNotEquals(h, StateHash.of(MatchState.initial(42L, "layout_02")), "mapId");
        assertNotEquals(h, StateHash.of(base.withPhase(MatchPhase.BOARD_SETUP, 1, 0, -1)), "phase/round");
        assertNotEquals(h, StateHash.of(base.withPhase(MatchPhase.FLEET_BUILD, 0, 0, -1)), "initiative");
        assertNotEquals(h, StateHash.of(base.withActive(0, null)), "activePlayer");
        assertNotEquals(h, StateHash.of(base.withActive(-1, "p0_escuna_1")), "activeShipId");
        assertNotEquals(h, StateHash.of(base.withEventSeq(1L)), "eventSeq");
        assertNotEquals(h, StateHash.of(base.withRngCounters(RngCounters.empty().withCounter("board_init", 1L))),
                "rngCounters");
        assertNotEquals(h, StateHash.of(base.withStats(MatchStats.empty().withMoves(1))), "stats");
        assertNotEquals(h, StateHash.of(base.withOutcome(0, "FROTA_INIMIGA_ANULADA")), "winner/endReason");
        assertNotEquals(StateHash.of(base.withOutcome(0, "FROTA_INIMIGA_ANULADA")),
                StateHash.of(base.withOutcome(1, "FROTA_PROPRIA_ANULADA")), "winner valor");
        assertNotEquals(StateHash.of(base.withOutcome(0, "A")), StateHash.of(base.withOutcome(0, "B")), "motivo");
        assertNotEquals(h, StateHash.of(base.withBoard(com.dsg.corsarios.core.model.BoardState.fromLayout(LAYOUT))),
                "board");

        MatchState board = boardStateSeed42();
        String hb = StateHash.of(board);
        // Mudanca em cada subestado do tabuleiro altera o hash.
        assertNotEquals(hb, StateHash.of(board.withStats(board.stats().withMissionsCollected(1))), "stats board");
        ShipState first = board.ships().get(0);
        assertNotEquals(hb, StateHash.of(board.withShip(new ShipState(first.id(), first.owner(), first.classId(),
                first.name(), first.hull() - 1, first.hullMax(), first.sail(), first.sailMax(), first.weaponIds(),
                first.skillIds(), first.bowHeading(), first.boardPos(), first.missionBonuses(),
                first.activatedThisTurn(), first.movedThisActivation(), first.sunk()))), "ship hull");
        assertNotEquals(hb, StateHash.of(board.withShip(first.withFlags(true, false))), "ship flags");
        assertNotEquals(hb, StateHash.of(board.withBoard(board.board().withMissions(List.of()))), "missions");
        assertNotEquals(hb, StateHash.of(board.withBoard(board.board().withMissions(
                List.of(board.board().missions().get(0))))), "mission removed");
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
        assertTrue(StateHash.canonicalJson(a).contains("\"counters\":{\"board_init\":2,\"mission_spawn\":3}"));
    }

    @Test
    void contadorZeroNaoAlteraOHashEmRelacaoAoStreamAusente() {
        MatchState base = MatchState.initial(42L, "layout_01");
        MatchState withZero = base.withRngCounters(RngCounters.empty().withCounter("board_init", 0L));
        assertEquals(StateHash.of(base), StateHash.of(withZero));
    }

    @Test
    void ordemDeMontagemDasFrotasNaoAlteraOHashFinal() {
        // P0 primeiro e P1 depois vs P1 primeiro e P0 depois: o estado final (apos BOARD_SETUP) e identico.
        List<FleetValidator.ShipSelection> fleet = List.of(
                new FleetValidator.ShipSelection("escuna", List.of("canhao_leve"), List.of("manobra_evasao")));
        MatchState base = MatchState.initial(42L, "layout_01");
        Resolution p0 = ActionResolver.resolve(base, new BuildFleet(0, fleet), CONFIG, LAYOUT);
        Resolution p1 = ActionResolver.resolve(base, new BuildFleet(1, fleet), CONFIG, LAYOUT);
        Resolution a = ActionResolver.resolve(p0.state(), new BuildFleet(1, fleet), CONFIG, LAYOUT);
        Resolution b = ActionResolver.resolve(p1.state(), new BuildFleet(0, fleet), CONFIG, LAYOUT);
        assertEquals(a.state(), b.state());
        assertEquals(StateHash.of(a.state()), StateHash.of(b.state()));
    }

    @Test
    void listaDeNaviosEmOrdemDiferenteAlteraOHash() {
        MatchState board = boardStateSeed42();
        List<ShipState> reversed = new ArrayList<>(board.ships());
        java.util.Collections.reverse(reversed);
        assertNotEquals(StateHash.of(board), StateHash.of(board.withShips(reversed)));
    }

    @Test
    void withPhaseEPreservacaoDeCampos() {
        MatchState base = MatchState.initial(42L, "layout_01").withRngCounters(
                RngCounters.empty().withCounter("board_init", 5L));
        MatchState next = base.withPhase(MatchPhase.BOARD_TURN, 1, 0, 0);
        assertEquals(MatchPhase.BOARD_TURN, next.phase());
        assertEquals(1, next.round());
        assertEquals(0, next.initiativePlayer());
        assertEquals(0, next.activePlayer());
        assertEquals(base.rngCounters(), next.rngCounters());
        assertEquals(base.seed(), next.seed());
        assertNotEquals(StateHash.of(base), StateHash.of(next));
    }

    @Test
    void entradasInvalidasFalham() {
        assertThrows(IllegalArgumentException.class, () -> StateHash.of(null));
        assertThrows(IllegalArgumentException.class, () -> StateHash.canonicalJson(null));
        assertThrows(IllegalArgumentException.class, () -> MatchState.initial(1L, " "));
        assertThrows(IllegalArgumentException.class, () -> MatchStateCodec.fromJson(""));
        assertThrows(IllegalArgumentException.class, () -> new MatchState("1.0", 1L, "layout_01",
                MatchPhase.FLEET_BUILD, -1, -1, -1, null, 0L, RngCounters.empty(),
                List.of(List.of(), List.of()), List.of(), null, MatchStats.empty(), null, -1, null));
        assertThrows(IllegalArgumentException.class, () -> new MatchState("1.0", 1L, "layout_01",
                MatchPhase.FLEET_BUILD, 0, -1, -1, null, 0L, RngCounters.empty(),
                List.of(List.of()), List.of(), null, MatchStats.empty(), null, -1, null));
        assertThrows(IllegalArgumentException.class, () -> MatchState.initial(1L, "layout_01").withOutcome(3, "x"));
    }
}
