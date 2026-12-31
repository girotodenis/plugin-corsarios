package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.TestConfigs;
import com.dsg.corsarios.core.model.Sector;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RangeRulesTest {

    private static final GameConfig CONFIG = TestConfigs.load();
    private static final GameConfig.WeaponSpec LEVE = CONFIG.weapons().get("canhao_leve");
    private static final GameConfig.WeaponSpec MORTEIRO = CONFIG.weapons().get("morteiro");

    @Test
    void alcanceEmChebyshev() {
        Sector a = new Sector(2, 2);
        assertEquals(0, RangeRules.chebyshev(a, new Sector(2, 2)));
        assertEquals(1, RangeRules.chebyshev(a, new Sector(3, 3)));
        assertEquals(5, RangeRules.chebyshev(a, new Sector(7, 5)));
        assertTrue(RangeRules.inRange(a, new Sector(7, 2), 5));
        assertFalse(RangeRules.inRange(a, new Sector(8, 3), 5));
        assertThrows(IllegalArgumentException.class, () -> RangeRules.inRange(a, new Sector(7, 2), -1));
    }

    @Test
    void alcanceDaArmaVemDaConfig() {
        assertEquals(LEVE.range(), RangeRules.effectiveRange(LEVE, false, CONFIG));
        assertEquals(MORTEIRO.range(), RangeRules.effectiveRange(MORTEIRO, false, CONFIG));
        assertEquals(5, RangeRules.effectiveRange(CONFIG, "canhao_leve", false));
        assertEquals(8, RangeRules.effectiveRange(CONFIG, "morteiro", false));

        Sector origin = new Sector(2, 2);
        assertTrue(RangeRules.inWeaponRange(origin, new Sector(7, 2), LEVE, false, CONFIG));
        assertFalse(RangeRules.inWeaponRange(origin, new Sector(8, 3), LEVE, false, CONFIG));
        assertTrue(RangeRules.inWeaponRange(origin, new Sector(2, 10), MORTEIRO, false, CONFIG));
        assertFalse(RangeRules.inWeaponRange(origin, new Sector(2, 11), MORTEIRO, false, CONFIG));
    }

    @Test
    void ganchoDeNeblinaDensaParaF2LimitaAlcanceAoMaximoDaConfig() {
        int fogMax = CONFIG.arena().fogMaxWeaponRange();
        assertEquals(Math.min(MORTEIRO.range(), fogMax), RangeRules.effectiveRange(MORTEIRO, true, CONFIG));
        assertEquals(Math.min(LEVE.range(), fogMax), RangeRules.effectiveRange(LEVE, true, CONFIG));
        assertEquals(2, RangeRules.effectiveRange(2, true, CONFIG));
        assertEquals(4, RangeRules.effectiveRange(MORTEIRO, true, CONFIG));
        assertEquals(fogMax, RangeRules.effectiveRange(99, true, CONFIG));
    }

    @Test
    void celulasAlvoDentroDaGradeEOrdenDeterministica() {
        // Perto do canto (0,0), alcance 2: (0..2)^2 menos a origem = 8 celulas.
        List<Sector> cells = RangeRules.targetCells(new Sector(0, 0), 2, 12);
        assertEquals(8, cells.size());
        assertFalse(cells.contains(new Sector(0, 0)));
        assertTrue(cells.contains(new Sector(2, 2)));
        assertEquals(new Sector(1, 0), cells.get(0));
        for (int i = 1; i < cells.size(); i++) {
            Sector prev = cells.get(i - 1);
            Sector cur = cells.get(i);
            assertTrue(prev.y() < cur.y() || (prev.y() == cur.y() && prev.x() < cur.x()), "ordem y,x");
        }
        // Arma na config: canhao_leve alcance 5 a partir de (0,0) -> (0..5)^2 - 1 = 35 celulas.
        List<Sector> byWeapon = RangeRules.targetCells(new Sector(0, 0), LEVE, 12, false, CONFIG);
        assertEquals((LEVE.range() + 1) * (LEVE.range() + 1) - 1, byWeapon.size());
        assertEquals(35, byWeapon.size());
    }

    @Test
    void morteiroAlcancaAte8ERecorteDaGrade() {
        List<Sector> cells = RangeRules.targetCells(new Sector(0, 0), MORTEIRO, 12, false, CONFIG);
        // Chebyshev <=8 em grade 12: (0..8)x(0..8) menos origem = 81 - 1 = 80.
        assertEquals(80, cells.size());
        assertTrue(cells.contains(new Sector(8, 8)));
        assertFalse(cells.contains(new Sector(8, 9)));
        assertFalse(cells.contains(new Sector(0, 0)));
    }

    @Test
    void area3x3RecortadaPelasBordas() {
        List<Sector> centro = RangeRules.areaCells(new Sector(5, 5), 3, 12);
        assertEquals(9, centro.size());
        assertTrue(centro.contains(new Sector(4, 4)));
        assertTrue(centro.contains(new Sector(6, 6)));

        List<Sector> canto = RangeRules.areaCells(new Sector(0, 0), 3, 12);
        assertEquals(4, canto.size());
        assertTrue(canto.containsAll(List.of(
                new Sector(0, 0), new Sector(1, 0), new Sector(0, 1), new Sector(1, 1))));

        List<Sector> quaseCanto = RangeRules.areaCells(new Sector(11, 11), 3, 12);
        assertEquals(4, quaseCanto.size());
        // Recorte de borda direita
        assertEquals(6, RangeRules.areaCells(new Sector(11, 5), 3, 12).size());
    }

    @Test
    void areasInvalidasFalham() {
        assertThrows(IllegalArgumentException.class, () -> RangeRules.areaCells(new Sector(1, 1), 2, 12));
        assertThrows(IllegalArgumentException.class, () -> RangeRules.areaCells(new Sector(1, 1), 0, 12));
        assertThrows(IllegalArgumentException.class, () -> RangeRules.targetCells(new Sector(1, 1), -1, 12));
    }
}
