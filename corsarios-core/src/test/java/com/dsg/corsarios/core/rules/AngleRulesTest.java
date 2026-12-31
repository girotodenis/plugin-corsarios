package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.TestConfigs;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.rules.AngleRules.AngleClass;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class AngleRulesTest {

    private static final Sector TARGET = new Sector(5, 5);
    private static final GameConfig CONFIG = TestConfigs.load();

    @Test
    void oitoDirecoesComProaNorte() {
        // Alvo em (5,5) olhando para N (0,-1). Atacante ao redor:
        assertEquals(AngleClass.FRONTAL, AngleRules.classify(new Sector(5, 3), TARGET, Direction.N));
        assertEquals(0, AngleRules.delta(new Sector(5, 3), TARGET, Direction.N));

        assertEquals(AngleClass.FRONTAL, AngleRules.classify(new Sector(6, 4), TARGET, Direction.N));
        assertEquals(1, AngleRules.delta(new Sector(6, 4), TARGET, Direction.N));

        assertEquals(AngleClass.LATERAL, AngleRules.classify(new Sector(7, 5), TARGET, Direction.N));
        assertEquals(2, AngleRules.delta(new Sector(7, 5), TARGET, Direction.N));

        assertEquals(AngleClass.LATERAL, AngleRules.classify(new Sector(6, 7), TARGET, Direction.N));
        assertEquals(3, AngleRules.delta(new Sector(6, 7), TARGET, Direction.N));

        assertEquals(AngleClass.POPA, AngleRules.classify(new Sector(5, 8), TARGET, Direction.N));
        assertEquals(-4, AngleRules.delta(new Sector(5, 8), TARGET, Direction.N));

        assertEquals(AngleClass.LATERAL, AngleRules.classify(new Sector(4, 7), TARGET, Direction.N));
        assertEquals(-3, AngleRules.delta(new Sector(4, 7), TARGET, Direction.N));

        assertEquals(AngleClass.LATERAL, AngleRules.classify(new Sector(3, 5), TARGET, Direction.N));
        assertEquals(-2, AngleRules.delta(new Sector(3, 5), TARGET, Direction.N));

        assertEquals(AngleClass.FRONTAL, AngleRules.classify(new Sector(4, 4), TARGET, Direction.N));
        assertEquals(-1, AngleRules.delta(new Sector(4, 4), TARGET, Direction.N));
    }

    @Test
    void fronteirasDosArcosEmTodasAsProas() {
        for (Direction facing : Direction.values()) {
            for (Direction rel : Direction.values()) {
                Sector attacker = new Sector(TARGET.x() + rel.dx() * 3, TARGET.y() + rel.dy() * 3);
                int delta = AngleRules.delta(attacker, TARGET, facing);
                assertEquals(AngleRules.wrap8(rel.ordinal() - facing.ordinal()), delta);
                int abs = Math.abs(delta);
                AngleClass expected = abs <= 1 ? AngleClass.FRONTAL
                        : abs <= 3 ? AngleClass.LATERAL : AngleClass.POPA;
                assertEquals(expected, AngleRules.classify(attacker, TARGET, facing));
            }
        }
    }

    @Test
    void simetriaEntreProasOpostas() {
        // Atacante ao norte do alvo: proa para quem olha N, popa para quem olha S.
        Sector attacker = new Sector(5, 2);
        assertEquals(AngleClass.FRONTAL, AngleRules.classify(attacker, TARGET, Direction.N));
        assertEquals(AngleClass.POPA, AngleRules.classify(attacker, TARGET, Direction.S));
        assertEquals(AngleClass.LATERAL, AngleRules.classify(new Sector(8, 5), TARGET, Direction.N));
        assertEquals(AngleClass.LATERAL, AngleRules.classify(new Sector(8, 5), TARGET, Direction.S));
    }

    @Test
    void armaDeArcoForcaFrontalEmQualquerAnguloPelaConfig() {
        Sector attacker = new Sector(5, 9); // popa de alvo olhando para N (distancia 4)
        assertEquals(AngleClass.POPA, AngleRules.classify(attacker, TARGET, Direction.N));
        assertEquals(AngleClass.FRONTAL, AngleRules.classify(attacker, TARGET, Direction.N, true));
        // Pela config: morteiro tem ignoresAngle/kind ARC -> FRONTAL; canhao_leve sofre o angulo.
        assertEquals(AngleClass.FRONTAL,
                AngleRules.classify(attacker, TARGET, Direction.N, CONFIG, "morteiro"));
        assertEquals(AngleClass.POPA,
                AngleRules.classify(attacker, TARGET, Direction.N, CONFIG, "canhao_leve"));
        assertThrows(IllegalArgumentException.class,
                () -> AngleRules.classify(attacker, TARGET, Direction.N, CONFIG, "arma_inexistente"));
    }

    @Test
    void wrap8CobreIntervaloCanonico() {
        assertEquals(-4, AngleRules.wrap8(4));
        assertEquals(-3, AngleRules.wrap8(5));
        assertEquals(3, AngleRules.wrap8(3));
        assertEquals(0, AngleRules.wrap8(0));
        assertEquals(0, AngleRules.wrap8(8));
        assertEquals(1, AngleRules.wrap8(9));
        assertEquals(-1, AngleRules.wrap8(-1));
        assertEquals(-4, AngleRules.wrap8(-4));
    }

    @Test
    void vetoresNaoAlinhadosUsamEixoMaisProximo() {
        // (2,1) = 26,6 deg -> mais proximo de SE (45) que de E (0): (3/√...) regra 22,5.
        assertEquals(Direction.SE, Direction.fromVector(2, 1));
        // (5,2) = 21,8 deg -> mais proximo de E.
        assertEquals(Direction.E, Direction.fromVector(5, 2));
        assertEquals(Direction.N, Direction.fromVector(0, -7));
        assertEquals(Direction.NW, Direction.fromVector(-4, -4));
        // Atacante em (7,6) visto de (5,5): vetor (2,1) -> SE; proa N -> delta 3 -> LATERAL.
        assertEquals(3, AngleRules.delta(new Sector(7, 6), TARGET, Direction.N));
        assertEquals(AngleClass.LATERAL, AngleRules.classify(new Sector(7, 6), TARGET, Direction.N));
    }

    @Test
    void entradasInvalidasFalham() {
        assertThrows(IllegalArgumentException.class,
                () -> AngleRules.delta(TARGET, TARGET, Direction.N));
        assertThrows(IllegalArgumentException.class, () -> Direction.fromVector(0, 0));
        assertThrows(IllegalArgumentException.class,
                () -> AngleRules.classify(null, TARGET, Direction.N));
    }
}
