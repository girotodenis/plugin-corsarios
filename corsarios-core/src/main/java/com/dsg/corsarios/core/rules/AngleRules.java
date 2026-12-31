package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.Sector;

/**
 * D1 — classificacao discreta do arco de angulo em 8 direcoes.
 *
 * <p>{@code delta = wrap8(rumo(alvo->atacante) - proa_alvo)}; |delta| &le; 1 &rarr; FRONTAL;
 * 2 &le; |delta| &le; 3 &rarr; LATERAL; |delta| = 4 &rarr; POPA. Armas de arco (Morteiro)
 * forcam FRONTAL (&times;1.0) — sinalizado na config por {@code ignoresAngle} ou {@code kind=ARC}.</p>
 */
public final class AngleRules {

    public enum AngleClass {
        FRONTAL,
        LATERAL,
        POPA
    }

    private AngleRules() {
    }

    /** Delta em [-4, 3] entre a proa do alvo e a direcao do atacante vista do alvo. */
    public static int delta(Sector attacker, Sector target, Direction targetFacing) {
        requireNotNull(attacker, target, targetFacing);
        int dx = attacker.x() - target.x();
        int dy = attacker.y() - target.y();
        if (dx == 0 && dy == 0) {
            throw new IllegalArgumentException("atacante e alvo na mesma celula");
        }
        Direction fromTargetToAttacker = Direction.fromVector(dx, dy);
        return wrap8(fromTargetToAttacker.ordinal() - targetFacing.ordinal());
    }

    /** wrap8 canonico: leva a diferenca para o intervalo [-4, 3]. */
    public static int wrap8(int delta) {
        return Math.floorMod(delta + 4, 8) - 4;
    }

    /** Classifica o angulo de um tiro direto. */
    public static AngleClass classify(Sector attacker, Sector target, Direction targetFacing) {
        int abs = Math.abs(delta(attacker, target, targetFacing));
        if (abs <= 1) {
            return AngleClass.FRONTAL;
        }
        if (abs <= 3) {
            return AngleClass.LATERAL;
        }
        return AngleClass.POPA;
    }

    /** Classifica considerando se a arma e de arco: arma de arco e sempre FRONTAL. */
    public static AngleClass classify(Sector attacker, Sector target, Direction targetFacing, boolean arcWeapon) {
        if (arcWeapon) {
            return AngleClass.FRONTAL;
        }
        return classify(attacker, target, targetFacing);
    }

    /** Classifica usando a config da arma: {@code ignoresAngle} ou {@code kind=ARC} forcam FRONTAL. */
    public static AngleClass classify(Sector attacker, Sector target, Direction targetFacing, GameConfig config,
                                      String weaponId) {
        requireNotNull(attacker, target, targetFacing);
        if (config == null || config.weapons() == null) {
            throw new IllegalArgumentException("config/weapons ausente");
        }
        GameConfig.WeaponSpec weapon = config.weapons().get(weaponId);
        if (weapon == null) {
            throw new IllegalArgumentException("arma inexistente na config: " + weaponId);
        }
        boolean arc = weapon.ignoresAngle() || "ARC".equals(weapon.kind());
        return classify(attacker, target, targetFacing, arc);
    }

    private static void requireNotNull(Sector attacker, Sector target, Direction targetFacing) {
        if (attacker == null || target == null || targetFacing == null) {
            throw new IllegalArgumentException("atacante, alvo e proa sao obrigatorios");
        }
    }
}
