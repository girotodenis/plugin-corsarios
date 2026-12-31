package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.TestStates;
import com.dsg.corsarios.core.model.ArenaShipState;
import com.dsg.corsarios.core.model.ArenaState;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.FleetValidator.ShipSelection;
import com.dsg.corsarios.core.rules.WeaponRules.Hit;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WeaponRulesTest {

    private static final GameConfig CONFIG = TestStates.CONFIG;
    private static final GameConfig.WeaponSpec LEVE = CONFIG.weapons().get("canhao_leve");
    private static final GameConfig.WeaponSpec MORTEIRO = CONFIG.weapons().get("morteiro");

    private static ShipSelection escuna(List<String> weapons) {
        return new ShipSelection("escuna", weapons, List.of());
    }

    @Test
    void subconjuntoF1DeArmasEPropriedadesVemDaConfig() {
        assertTrue(WeaponRules.isSupportedF1("canhao_leve"));
        assertTrue(WeaponRules.isSupportedF1("morteiro"));
        // Armas de F2 existem na config mas nao sao suportadas na F1.
        for (String f2 : List.of("caronada", "canhao_longo", "tiro_corrente")) {
            assertFalse(WeaponRules.isSupportedF1(f2), f2);
            assertTrue(CONFIG.weapons().containsKey(f2));
        }
        assertFalse(WeaponRules.isSupportedF1(null));
        assertFalse(WeaponRules.isSupportedF1("arma_inexistente"));
        assertFalse(WeaponRules.isArc(LEVE));
        assertTrue(WeaponRules.isArc(MORTEIRO));
        assertTrue(WeaponRules.requiresLineOfSight(LEVE));
        assertFalse(WeaponRules.requiresLineOfSight(MORTEIRO));
    }

    @Test
    void alvoDiretoSomenteNavioInimigoVivoNaCelula() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve")), escuna(List.of("canhao_leve"))),
                List.of(escuna(List.of("canhao_leve"))));
        List<ArenaShipState> ships = List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 5, Direction.N),
                TestStates.arenaShip(board, "p0_escuna_2", 4, 5, Direction.N),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 4, Direction.E));
        MatchState state = TestStates.arenaTurns(board, 0, 1, 0, ships);
        ArenaState arena = state.arena();

        assertEquals("p1_escuna_1", WeaponRules.directTarget(arena, state.ships(), new Sector(5, 4), 0)
                .orElseThrow().shipId());
        // Celula vazia, com navio proprio, com aliado ou com inimigo afundado: sem alvo direto.
        assertTrue(WeaponRules.directTarget(arena, state.ships(), new Sector(6, 6), 0).isEmpty());
        assertTrue(WeaponRules.directTarget(arena, state.ships(), new Sector(5, 5), 0).isEmpty());
        assertTrue(WeaponRules.directTarget(arena, state.ships(), new Sector(4, 5), 0).isEmpty());
        MatchState sunk = state.withShip(state.findShip("p1_escuna_1").orElseThrow().withSunk(true));
        assertTrue(WeaponRules.directTarget(sunk.arena(), sunk.ships(), new Sector(5, 4), 0).isEmpty());
    }

    @Test
    void alvosDeArea3x3IncluemAliadosEAtiradorERecortamPelaBorda() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("morteiro")), escuna(List.of("canhao_leve")),
                        escuna(List.of("canhao_leve"))),
                List.of(escuna(List.of("canhao_leve")), escuna(List.of("canhao_leve"))));
        // Alvo na borda: celula (11,5) -> area recortada x em {10,11}, y em {4,5,6}.
        List<ArenaShipState> ships = List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 4, 5, Direction.E),   // atirador (fora da area)
                TestStates.arenaShip(board, "p0_escuna_2", 10, 5, Direction.N),  // aliado dentro da area
                TestStates.arenaShip(board, "p0_escuna_3", 9, 5, Direction.N),   // fora da area (x=9)
                TestStates.arenaShip(board, "p1_escuna_1", 11, 5, Direction.E),  // inimigo na borda
                TestStates.arenaShip(board, "p1_escuna_2", 10, 4, Direction.W)); // inimigo no canto da area
        MatchState state = TestStates.arenaTurns(board, 0, 1, 0, ships);
        List<ArenaShipState> targets = WeaponRules.areaTargets(state.arena(), state.ships(), new Sector(11, 5), 3);
        // Ordem deterministica (y, x): (10,4), (10,5), (11,5).
        assertEquals(List.of("p1_escuna_2", "p0_escuna_2", "p1_escuna_1"),
                targets.stream().map(ArenaShipState::shipId).toList());
        // (9,5) esta a 2 colunas do alvo, fora da area 3x3 recortada.
        assertFalse(targets.stream().anyMatch(t -> t.shipId().equals("p0_escuna_3")));

        // Canto (0,0): area 3x3 recortada = {(0,0),(1,0),(0,1),(1,1)} (4 celulas).
        assertEquals(4, RangeRules.areaCells(new Sector(0, 0), 3, 12).size());
        // Atirador dentro da propria area tambem e atingido (Morteiro atinge todos os navios ali).
        MatchState selfInArea = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 5, Direction.E),
                TestStates.arenaShip(board, "p0_escuna_2", 4, 5, Direction.N),
                TestStates.arenaShip(board, "p0_escuna_3", 1, 1, Direction.N),
                TestStates.arenaShip(board, "p1_escuna_1", 6, 5, Direction.E),
                TestStates.arenaShip(board, "p1_escuna_2", 1, 1 + 5, Direction.W)));
        List<ArenaShipState> selfTargets = WeaponRules.areaTargets(selfInArea.arena(), selfInArea.ships(),
                new Sector(5, 5), 3);
        assertTrue(selfTargets.stream().anyMatch(t -> t.shipId().equals("p0_escuna_1")));
        assertTrue(selfTargets.stream().anyMatch(t -> t.shipId().equals("p0_escuna_2")));
        assertTrue(selfTargets.stream().anyMatch(t -> t.shipId().equals("p1_escuna_1")));
    }

    @Test
    void computeHitAplicaAnguloPolvoraEvasaoEBraceEPodeAfundar() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(List.of("canhao_leve"))), List.of(escuna(List.of("canhao_leve"))));
        // P0 em (5,8) olhando S; P1 em (5,4) olhando E -> atacante ao sul do alvo: delta 2 = LATERAL.
        List<ArenaShipState> ships = List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 8, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 4, Direction.E));
        MatchState state = TestStates.arenaTurns(board, 0, 1, 0, ships);
        ShipState p0 = state.findShip("p0_escuna_1").orElseThrow();
        ShipState p1 = state.findShip("p1_escuna_1").orElseThrow();
        ArenaShipState targetArena = state.arena().findShip("p1_escuna_1").orElseThrow();

        Hit base = WeaponRules.computeHit(p0, "canhao_leve", LEVE, state.arena(), targetArena, p1, CONFIG);
        assertEquals(15, base.finalDamage());
        assertEquals(28, base.hpBefore());
        assertEquals(13, base.hpAfter());
        assertFalse(base.sunk());
        assertEquals(AngleRules.AngleClass.LATERAL, base.breakdown().angle());
        assertEquals(0, base.braceConsumed());

        // Polvora carregada pelo atirador: piso(12 x 1.25 x 1.25) = 18.
        ShipState p0Powder = p0.addMissionBonus("polvora");
        Hit powder = WeaponRules.computeHit(p0Powder, "canhao_leve", LEVE, state.arena(), targetArena, p1, CONFIG);
        assertEquals(18, powder.finalDamage());
        assertTrue(powder.breakdown().powder());

        // Evasao do alvo (-3) e Brace (2 cargas -> -8); todas as cargas consumidas.
        ArenaShipState evasive = targetArena.withEvasionActivated();
        Hit evasionHit = WeaponRules.computeHit(p0, "canhao_leve", LEVE, state.arena(), evasive, p1, CONFIG);
        assertEquals(12, evasionHit.finalDamage());
        assertTrue(evasionHit.evasionActive());
        ArenaShipState braced = targetArena.withBrace(2);
        Hit braceHit = WeaponRules.computeHit(p0, "canhao_leve", LEVE, state.arena(), braced, p1, CONFIG);
        assertEquals(7, braceHit.finalDamage());
        assertEquals(2, braceHit.braceConsumed());
        // Evasao + Brace: 15 - 3 - 8 = 4.
        Hit both = WeaponRules.computeHit(p0, "canhao_leve", LEVE, state.arena(),
                targetArena.withEvasionActivated().withBrace(2), p1, CONFIG);
        assertEquals(4, both.finalDamage());

        // Morteiro ignora angulo (forca FRONTAL x1.0): 18, mesmo com alvo de popa para tiro direto.
        MatchState boardMortar = TestStates.startBoard(1L,
                List.of(escuna(List.of("morteiro"))), List.of(escuna(List.of("canhao_leve"))));
        MatchState mortarState = TestStates.arenaTurns(boardMortar, 0, 1, 0, List.of(
                TestStates.arenaShip(boardMortar, "p0_escuna_1", 5, 8, Direction.S),
                TestStates.arenaShip(boardMortar, "p1_escuna_1", 5, 4, Direction.E)));
        ShipState mShooter = mortarState.findShip("p0_escuna_1").orElseThrow();
        ShipState mTarget = mortarState.findShip("p1_escuna_1").orElseThrow();
        ArenaShipState mTargetArena = mortarState.arena().findShip("p1_escuna_1").orElseThrow();
        Hit mortarHit = WeaponRules.computeHit(mShooter, "morteiro", MORTEIRO, mortarState.arena(), mTargetArena,
                mTarget, CONFIG);
        assertEquals(18, mortarHit.finalDamage());
        assertEquals(AngleRules.AngleClass.FRONTAL, mortarHit.breakdown().angle());
        assertEquals(1.0, mortarHit.breakdown().angleFactor());
        Hit mortarPowder = WeaponRules.computeHit(mShooter.addMissionBonus("polvora"), "morteiro", MORTEIRO,
                mortarState.arena(), mTargetArena, mTarget, CONFIG);
        assertEquals(22, mortarPowder.finalDamage());

        // Alvo fragil: Casco 10 - 15 -> 0, afundado.
        MatchState fragileBoard = board.withShip(board.findShip("p1_escuna_1").orElseThrow().withHull(10));
        MatchState fragile = TestStates.arenaTurns(fragileBoard, 0, 1, 0, ships);
        Hit sink = WeaponRules.computeHit(fragile.findShip("p0_escuna_1").orElseThrow(), "canhao_leve", LEVE,
                fragile.arena(), fragile.arena().findShip("p1_escuna_1").orElseThrow(),
                fragile.findShip("p1_escuna_1").orElseThrow(), CONFIG);
        assertTrue(sink.sunk());
        assertEquals(0, sink.hpAfter());
        assertEquals(10, sink.hpBefore());
    }
}
