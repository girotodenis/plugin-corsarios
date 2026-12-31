package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.TestConfigs;
import com.dsg.corsarios.core.rules.AngleRules.AngleClass;
import com.dsg.corsarios.core.rules.DamageCalculator.Breakdown;
import com.dsg.corsarios.core.rules.DamageCalculator.DamageResult;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DamageCalculatorTest {

    private static final GameConfig CONFIG = TestConfigs.load();

    /** Vetores A.1 do Anexo A (itens 1–12) — F1 sem Armadura e sem Enseada. */
    @ParameterizedTest(name = "A1-{0}")
    @CsvSource({
            "01, 12, FRONTAL, false, false, 0, 12, 0",
            "02, 12, LATERAL, false, false, 0, 15, 0",
            "03, 12, POPA,    false, false, 0, 18, 0",
            "04, 12, LATERAL, true,  false, 0, 18, 0",
            "05, 12, POPA,    true,  false, 0, 22, 0",
            "06, 12, LATERAL, false, true,  2, 4,  2",
            "07, 12, LATERAL, false, true,  1, 8,  1",
            "08, 12, FRONTAL, false, true,  3, 0,  3",
            "09, 18, FRONTAL, false, false, 0, 18, 0",
            "10, 18, FRONTAL, true,  false, 0, 22, 0",
            "11, 18, FRONTAL, true,  true,  2, 11, 2",
            "12, 12, FRONTAL, false, false, 1, 8,  1"
    })
    void vetoresF1DoAnexoA(String id, int base, AngleClass angle, boolean powder, boolean evasion,
                           int brace, int expectedFinal, int expectedBraceConsumed) {
        DamageResult result = DamageCalculator.compute(base, angle, powder, evasion, brace, CONFIG);
        assertEquals(expectedFinal, result.finalDamage(), "vetor A1-" + id);
        assertEquals(expectedBraceConsumed, result.braceConsumed(), "brace consumido no vetor A1-" + id);
    }

    @Test
    void todasAsCargasDeBraceSaoConsumidasMesmoComDanoZero() {
        // 12 lateral = 15; Evasao 3 + 3 Brace (12) = 15 -> 0; ainda assim consome as 3 cargas.
        DamageResult result = DamageCalculator.compute(12, AngleClass.LATERAL, false, true, 3, CONFIG);
        assertEquals(0, result.finalDamage());
        assertEquals(3, result.braceConsumed());
        assertEquals(12.0, result.breakdown().braceReduction());

        // 12 frontal = 12; Evasao 3 + 4 Brace (16) = 19 -> 0; consome as 4 cargas.
        DamageResult over = DamageCalculator.compute(12, AngleClass.FRONTAL, false, true, 4, CONFIG);
        assertEquals(0, over.finalDamage());
        assertEquals(4, over.braceConsumed());
    }

    @Test
    void semBraceNaoConsomeCargas() {
        DamageResult result = DamageCalculator.compute(12, AngleClass.FRONTAL, false, false, 0, CONFIG);
        assertEquals(0, result.braceConsumed());
        assertEquals(12, result.finalDamage());
    }

    @Test
    void breakdownConsistenteComFormulaEArredondamentoParaBaixo() {
        // 12 x 1.25 lateral x 1.25 polvora = 18.75 -> piso 18; Evasao 3; 2 Brace (8) -> 7.
        DamageResult result = DamageCalculator.compute(12, AngleClass.LATERAL, true, true, 2, CONFIG);
        Breakdown b = result.breakdown();
        assertEquals(12, b.baseDamage());
        assertEquals(AngleClass.LATERAL, b.angle());
        assertEquals(1.25, b.angleFactor());
        assertEquals(true, b.powder());
        assertEquals(1.25, b.powderFactor());
        assertEquals(true, b.evasion());
        assertEquals(3, b.defense());
        assertEquals(2, b.braceCharges());
        assertEquals(4.0, b.bracePerCharge());
        assertEquals(8.0, b.braceReduction());
        assertEquals(18, b.flooredBase());
        assertEquals(18 - 3 - 8, b.finalDamage());
        assertEquals(b.finalDamage(), result.finalDamage());
    }

    @Test
    void danoNuncaFicaNegativo() {
        DamageResult result = DamageCalculator.compute(6, AngleClass.FRONTAL, false, true, 5, CONFIG);
        assertEquals(0, result.finalDamage());
    }

    @Test
    void fatoresVemDaConfigNaoDeConstantes() {
        // Altera fatores apenas em memoria e confirma que o calculo reflete a config.
        GameConfig alt = TestConfigs.withCombat(CONFIG, 6.0, 1.5, 1.0, 2.0, 3.0);
        // Fatores alternativos: frontal 1.0, lateral 2.0, popa 3.0, polvora 1.5, brace 6.
        // Polvora 1.5 com frontal 1.0: 12 x 1.0 x 1.5 = 18 (default daria 12).
        assertEquals(18, DamageCalculator.compute(12, AngleClass.FRONTAL, true, false, 0, alt).finalDamage());
        // Fator lateral 2.0: 12 x 2.0 = 24 (default daria 15).
        assertEquals(24, DamageCalculator.compute(12, AngleClass.LATERAL, false, false, 0, alt).finalDamage());
        // Fator popa 3.0: 12 x 3.0 = 36 (default daria 18).
        assertEquals(36, DamageCalculator.compute(12, AngleClass.POPA, false, false, 0, alt).finalDamage());
        // Brace por carga 6: 12 frontal - 6 = 6 (default daria 8).
        assertEquals(6, DamageCalculator.compute(12, AngleClass.FRONTAL, false, false, 1, alt).finalDamage());

        GameConfig evasion5 = TestConfigs.withEvasionDefense(CONFIG, 5);
        assertEquals(7, DamageCalculator.compute(12, AngleClass.FRONTAL, false, true, 0, evasion5).finalDamage());
        assertEquals(5, DamageCalculator.evasionDefense(evasion5));
    }

    @Test
    void defesaDeEvasaoEPolvoraVemDaConfig() {
        assertEquals(CONFIG.skills().get("manobra_evasao").defense(), DamageCalculator.evasionDefense(CONFIG));
        assertEquals(CONFIG.combat().powderFactor(), 1.25);
        // Sem Evasao a defesa nao e aplicada, mesmo com a skill presente na config.
        assertEquals(12, DamageCalculator.compute(12, AngleClass.FRONTAL, false, false, 0, CONFIG).finalDamage());
    }

    @Test
    void entradasInvalidasFalham() {
        assertThrows(IllegalArgumentException.class,
                () -> DamageCalculator.compute(-1, AngleClass.FRONTAL, false, false, 0, CONFIG));
        assertThrows(IllegalArgumentException.class,
                () -> DamageCalculator.compute(12, AngleClass.FRONTAL, false, false, -1, CONFIG));
        assertThrows(IllegalArgumentException.class,
                () -> DamageCalculator.compute(12, null, false, false, 0, CONFIG));
        assertThrows(IllegalArgumentException.class,
                () -> DamageCalculator.compute(12, AngleClass.FRONTAL, false, false, 0, null));
    }
}
