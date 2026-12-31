package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.TestStates;
import com.dsg.corsarios.core.model.BoardState;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.MissionState;
import com.dsg.corsarios.core.model.RngCounters;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rng.RngService;
import com.dsg.corsarios.core.rng.RngStreams;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MissionRulesTest {

    private static final GameConfig CONFIG = TestStates.CONFIG;

    @Test
    void spawnInicialCriaDuasMissoesDePolvoraValidasEDeterministicas() {
        MatchState state = TestStates.board1v1(1L); // seed 1: init 0; missoes m1 (7,4) e m2 (0,8)
        BoardState board = state.board();
        assertEquals(CONFIG.board().missionInitial(), board.missions().size());
        assertEquals(2, board.missions().size());
        assertEquals("m1", board.missions().get(0).id());
        assertEquals("m2", board.missions().get(1).id());
        assertEquals(3, board.nextMissionSeq());
        assertEquals(2L, state.rngCounters().get(RngStreams.MISSION_SPAWN));

        List<String> seen = new ArrayList<>();
        for (MissionState m : board.missions()) {
            assertEquals(MissionRules.TYPE_POLVORA, m.type());
            assertEquals(1, m.spawnRound());
            assertTrue(board.inBounds(m.sector()));
            assertNotEquals("island", board.terrainAt(m.sector()));
            assertFalse(m.sector().equals(board.lighthouseSector()));
            for (ShipState ship : state.ships()) {
                assertTrue(RangeRules.chebyshev(ship.boardPos(), m.sector())
                                >= MissionRules.MIN_SPAWN_DISTANCE_FROM_SHIPS,
                        "missao " + m.id() + " perto demais de " + ship.id());
            }
            assertTrue(seen.add(m.id()));
        }
        assertEquals(new Sector(7, 4), board.missions().get(0).sector());
        assertEquals(new Sector(0, 8), board.missions().get(1).sector());

        // Mesma seed + mesmos comandos = mesmos setores.
        MatchState again = TestStates.board1v1(1L);
        assertEquals(board.missions(), again.board().missions());
        assertEquals(state.rngCounters(), again.rngCounters());
    }

    @Test
    void candidatosExcluemIlhaMissaoNavioFalhaoEProximosDeNavio() {
        MatchState state = TestStates.board1v1(1L); // P0 (4,8), P1 (4,0), missoes (7,4) e (0,8)
        BoardState board = state.board();
        List<Sector> candidates = MissionRules.candidateSectors(board, state.ships(), CONFIG);
        Sector lighthouse = new Sector(4, 4);
        assertFalse(candidates.contains(lighthouse), "setor do Farol nao recebe spawn");
        assertFalse(candidates.contains(new Sector(7, 4)), "setor com missao nao e livre");
        assertFalse(candidates.contains(new Sector(0, 8)), "setor com missao nao e livre");
        assertFalse(candidates.contains(new Sector(4, 8)), "setor com navio nao e livre");
        assertFalse(candidates.contains(new Sector(4, 0)), "setor com navio nao e livre");
        assertFalse(candidates.contains(new Sector(2, 2)), "ilha nao e navegavel");
        // A < 3 setores de (4,8): excluido; a >= 3 de todos: incluido.
        assertFalse(candidates.contains(new Sector(4, 6)));
        assertFalse(candidates.contains(new Sector(5, 7)));
        assertFalse(candidates.contains(new Sector(4, 2)));
        assertFalse(candidates.contains(new Sector(5, 1)));
        assertTrue(candidates.contains(new Sector(4, 5)));
        assertTrue(candidates.contains(new Sector(1, 4)));
        // Ordem deterministica (y, depois x).
        for (int i = 1; i < candidates.size(); i++) {
            Sector prev = candidates.get(i - 1);
            Sector cur = candidates.get(i);
            assertTrue(prev.y() < cur.y() || (prev.y() == cur.y() && prev.x() < cur.x()));
        }
        for (Sector c : candidates) {
            assertTrue(board.inBounds(c));
            assertFalse("island".equals(board.terrainAt(c)));
            assertFalse(c.equals(lighthouse));
            for (ShipState ship : state.ships()) {
                assertTrue(RangeRules.chebyshev(ship.boardPos(), c) >= MissionRules.MIN_SPAWN_DISTANCE_FROM_SHIPS);
            }
        }
    }

    @Test
    void semCandidatoNaoSurgeMissaoENaoConsomeRng() {
        // Tabuleiro todo de ilhas: nenhum setor navegavel.
        int size = 9;
        List<String> allIsland = new ArrayList<>(Collections.nCopies(size * size, "island"));
        List<String> blueprints = new ArrayList<>(Collections.nCopies(size * size, "bp_01"));
        BoardState blockedBoard = new BoardState(size, allIsland, blueprints, List.of(),
                new Sector(4, 4), 1);
        RngCounters counters = RngCounters.empty();
        MatchState fleetState = TestStates.board1v1(1L);
        MissionRules.SpawnOutcome initial = MissionRules.spawnInitial(blockedBoard, fleetState.ships(), 1,
                new RngService(1L), counters, CONFIG);
        assertTrue(initial.spawned().isEmpty());
        assertEquals(blockedBoard, initial.board());
        assertEquals(counters, initial.rngCounters());

        MissionRules.SpawnOutcome roundStart = MissionRules.spawnForRoundStart(blockedBoard, fleetState.ships(), 2,
                new RngService(1L), counters, CONFIG);
        assertTrue(roundStart.spawned().isEmpty());
        assertEquals(counters, roundStart.rngCounters());
    }

    @Test
    void spawnDeInicioDeRodadaRespeitaMaximoEDeterminismo() {
        MatchState state = TestStates.board1v1(1L);
        RngService rng = new RngService(state.seed());
        // Com 2 missoes (< max=3): tenta 1 nova no stream mission_spawn.
        MissionRules.SpawnOutcome one = MissionRules.spawnForRoundStart(state.board(), state.ships(), 2, rng,
                state.rngCounters(), CONFIG);
        assertEquals(1, one.spawned().size());
        MissionState spawned = one.spawned().get(0);
        assertEquals("m3", spawned.id());
        assertEquals(MissionRules.TYPE_POLVORA, spawned.type());
        assertEquals(2, spawned.spawnRound());
        assertEquals(3, one.board().missions().size());
        assertEquals(4, one.board().nextMissionSeq());
        assertEquals(3L, one.rngCounters().get(RngStreams.MISSION_SPAWN));
        // O setor sorteado e valido (nao conflita com as missoes existentes).
        assertFalse(state.board().missionAt(spawned.sector()).isPresent());
        assertNotEquals(state.board().lighthouseSector(), spawned.sector());

        // Repetir da mesma origem = mesmo resultado.
        MissionRules.SpawnOutcome again = MissionRules.spawnForRoundStart(state.board(), state.ships(), 2,
                new RngService(state.seed()), state.rngCounters(), CONFIG);
        assertEquals(one.spawned(), again.spawned());
        assertEquals(one.rngCounters(), again.rngCounters());

        // Com 3 missoes (max): nao surge nada e counter nao muda.
        BoardState full = one.board();
        assertEquals(3, full.missions().size());
        MissionRules.SpawnOutcome none = MissionRules.spawnForRoundStart(full, state.ships(), 3, rng,
                one.rngCounters(), CONFIG);
        assertTrue(none.spawned().isEmpty());
        assertEquals(full, none.board());
        assertEquals(one.rngCounters(), none.rngCounters());
    }

    @Test
    void coletaRemoveMissaoEBonusNaoAcumulaMesmoTipo() {
        MatchState state = TestStates.board1v1(1L);
        MissionState mission = state.board().missions().get(1); // m2 em (0,8)
        BoardState after = MissionRules.collect(state.board(), mission.id());
        assertEquals(1, after.missions().size());
        assertTrue(after.missionAt(mission.sector()).isEmpty());
        assertEquals(after, MissionRules.collect(after, "m_inexistente"));

        ShipState ship = state.findShip("p0_escuna_1").orElseThrow();
        ShipState withBonus = MissionRules.applyBonus(ship, "polvora");
        assertEquals(List.of("polvora"), withBonus.missionBonuses());
        // Novo bonus do mesmo tipo substitui o anterior (permanece 1).
        ShipState again = MissionRules.applyBonus(withBonus, "polvora");
        assertEquals(List.of("polvora"), again.missionBonuses());
        // Tipos distintos coexistem (max. 1 por tipo), em ordem canonica.
        ShipState two = MissionRules.applyBonus(again, "outro_tipo");
        assertEquals(List.of("outro_tipo", "polvora"), two.missionBonuses());
    }

    @Test
    void argumentosInvalidosFalham() {
        assertThrows(IllegalArgumentException.class,
                () -> MissionRules.candidateSectors(null, List.of(), CONFIG));
        assertThrows(IllegalArgumentException.class,
                () -> MissionRules.spawnInitial(null, List.of(), 1, new RngService(1L), RngCounters.empty(), CONFIG));
        assertThrows(IllegalArgumentException.class,
                () -> MissionRules.collect(null, "m1"));
        assertThrows(IllegalArgumentException.class,
                () -> MissionRules.applyBonus(null, "polvora"));
    }
}
