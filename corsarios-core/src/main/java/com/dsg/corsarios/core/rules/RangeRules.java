package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.Sector;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * D3 — alcance em Chebyshev na arena (12x12), lido da config da arma.
 * O parametro {@code fogDense} existe como ponto de extensao para a F2 (Neblina Densa limita
 * qualquer arma a {@code arena.fogMaxWeaponRange}); na F1 ele e sempre {@code false}.
 * O Morteiro tem alcance 8 e atinge a area 3x3 (aoe) recortada pelas bordas da grade.
 */
public final class RangeRules {

    private RangeRules() {
    }

    public static int chebyshev(Sector a, Sector b) {
        Objects.requireNonNull(a, "a obrigatorio");
        Objects.requireNonNull(b, "b obrigatorio");
        return Math.max(Math.abs(a.x() - b.x()), Math.abs(a.y() - b.y()));
    }

    public static boolean inRange(Sector origin, Sector target, int range) {
        if (range < 0) {
            throw new IllegalArgumentException("alcance nao pode ser negativo: " + range);
        }
        return chebyshev(origin, target) <= range;
    }

    /**
     * Alcance efetivo: para armas diretas/arco e o alcance da config; o gancho {@code fogDense}
     * limita a {@code config.arena().fogMaxWeaponRange} quando verdadeiro (F2).
     */
    public static int effectiveRange(int baseRange, boolean fogDense, GameConfig config) {
        if (baseRange < 0) {
            throw new IllegalArgumentException("alcance base nao pode ser negativo: " + baseRange);
        }
        if (!fogDense) {
            return baseRange;
        }
        if (config == null || config.arena() == null) {
            throw new IllegalArgumentException("config.arena ausente");
        }
        return Math.min(baseRange, config.arena().fogMaxWeaponRange());
    }

    /** Alcance efetivo da arma na config (nome da arma ou objeto tipado). */
    public static int effectiveRange(GameConfig config, String weaponId, boolean fogDense) {
        return effectiveRange(requireWeapon(config, weaponId).range(), fogDense, config);
    }

    public static int effectiveRange(GameConfig.WeaponSpec weapon, boolean fogDense, GameConfig config) {
        if (weapon == null) {
            throw new IllegalArgumentException("arma obrigatoria");
        }
        return effectiveRange(weapon.range(), fogDense, config);
    }

    /** O alvo esta dentro do alcance efetivo da arma (Chebyshev)? Distancia 0 inclusive. */
    public static boolean inWeaponRange(Sector origin, Sector target, GameConfig.WeaponSpec weapon,
                                        boolean fogDense, GameConfig config) {
        int range = effectiveRange(weapon, fogDense, config);
        return inRange(origin, target, range);
    }

    /**
     * Celulas-alvo validas para a arma: dentro da grade, distancia Chebyshev de 1 ateh o alcance
     * efetivo (a celula da origem nao e alvo). Ordem deterministica: y crescente, depois x.
     */
    public static List<Sector> targetCells(Sector origin, GameConfig.WeaponSpec weapon, int arenaSize,
                                           boolean fogDense, GameConfig config) {
        if (weapon == null) {
            throw new IllegalArgumentException("arma obrigatoria");
        }
        return targetCells(origin, effectiveRange(weapon, fogDense, config), arenaSize);
    }

    /** Celulas-alvo para um alcance inteiro (F1: sem neblina), na grade {@code arenaSize}. */
    public static List<Sector> targetCells(Sector origin, int range, int arenaSize) {
        Objects.requireNonNull(origin, "origem obrigatoria");
        if (range < 0) {
            throw new IllegalArgumentException("alcance nao pode ser negativo: " + range);
        }
        if (arenaSize <= 0) {
            throw new IllegalArgumentException("arenaSize deve ser > 0: " + arenaSize);
        }
        List<Sector> cells = new ArrayList<>();
        if (range == 0) {
            return cells;
        }
        for (int y = 0; y < arenaSize; y++) {
            for (int x = 0; x < arenaSize; x++) {
                Sector cell = new Sector(x, y);
                int d = chebyshev(origin, cell);
                if (d >= 1 && d <= range) {
                    cells.add(cell);
                }
            }
        }
        return List.copyOf(cells);
    }

    /**
     * Area quadrada centrada em {@code center} (lado {@code aoe}, impar) recortada pelas bordas
     * da grade {@code arenaSize}. Ordem deterministica: y, depois x.
     */
    public static List<Sector> areaCells(Sector center, int aoe, int arenaSize) {
        Objects.requireNonNull(center, "centro obrigatorio");
        if (aoe < 1 || aoe % 2 == 0) {
            throw new IllegalArgumentException("area deve ter lado impar >= 1: " + aoe);
        }
        if (arenaSize <= 0) {
            throw new IllegalArgumentException("arenaSize deve ser > 0: " + arenaSize);
        }
        int radius = aoe / 2;
        List<Sector> cells = new ArrayList<>();
        for (int y = center.y() - radius; y <= center.y() + radius; y++) {
            for (int x = center.x() - radius; x <= center.x() + radius; x++) {
                if (x >= 0 && y >= 0 && x < arenaSize && y < arenaSize) {
                    cells.add(new Sector(x, y));
                }
            }
        }
        return List.copyOf(cells);
    }

    private static GameConfig.WeaponSpec requireWeapon(GameConfig config, String weaponId) {
        if (config == null || config.weapons() == null) {
            throw new IllegalArgumentException("config.weapons ausente");
        }
        GameConfig.WeaponSpec weapon = weaponId == null ? null : config.weapons().get(weaponId);
        if (weapon == null) {
            throw new IllegalArgumentException("arma inexistente na config: " + weaponId);
        }
        return weapon;
    }
}
