package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.Sector;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * D4–D5 — PA, giro e movimento na arena (12x12), subconjunto F1 (sem recife/terreno especial).
 *
 * <ul>
 *   <li>{@code PA_turno = PA_Base + bonus} (ex.: bonus de PA do Naufrago no 1o turno da arena);</li>
 *   <li>{@code PA_movimento_max = min(PA_Base, max(0, Velame - Sobrecarga))} — o bonus de PA nao
 *       aumenta o teto de movimento (D5);</li>
 *   <li>giro: 90 graus gratis por ativacao antes do primeiro giro pago; cada 90 graus adicional
 *       custa 1 PA do total; proa em 8 direcoes (D4);</li>
 *   <li>movimento: 1 celula adjacente (8 vizinhos) por 1 PA, limitado por
 *       {@code min(PA_movimento_max, PA_restante)} e por celulas transitaveis (ilha bloqueia).</li>
 * </ul>
 */
public final class ArenaMovementRules {

    /** Celula alcancavel e seu custo minimo em PA de movimento. */
    public record MovementReach(Sector cell, int paCost) {
    }

    /** Resultado de um giro: nova proa, custo em PA e se o giro gratis da ativacao foi usado. */
    public record RotationResult(Direction newBow, int paCost, boolean freeRotationUsed) {
    }

    private ArenaMovementRules() {
    }

    // ------------------------------------------------------------------ PA (D5)

    /** PA_turno = PA_Base + bonus (bonus >= 0). */
    public static int paTotal(GameConfig.ShipSpec ship, int apBonus) {
        Objects.requireNonNull(ship, "casco obrigatorio");
        if (apBonus < 0) {
            throw new IllegalArgumentException("bonus de PA nao pode ser negativo: " + apBonus);
        }
        return ship.apBase() + apBonus;
    }

    public static int paTotal(GameConfig config, String shipId, int apBonus) {
        return paTotal(requireShip(config, shipId), apBonus);
    }

    /**
     * PA_movimento_max = min(PA_Base, max(0, Velame_atual - Sobrecarga)).
     * O bonus de PA (Naufrago) nao entra aqui: nao aumenta o teto de movimento.
     */
    public static int paMoveMax(GameConfig.ShipSpec ship, int sailCurrent, int overload) {
        Objects.requireNonNull(ship, "casco obrigatorio");
        if (overload < 0) {
            throw new IllegalArgumentException("Sobrecarga nao pode ser negativa: " + overload);
        }
        int sailAvailable = Math.max(0, sailCurrent - overload);
        return Math.min(ship.apBase(), sailAvailable);
    }

    public static int paMoveMax(GameConfig config, String shipId, int sailCurrent, int overload) {
        return paMoveMax(requireShip(config, shipId), sailCurrent, overload);
    }

    // ------------------------------------------------------------------ giro (D4)

    /**
     * Giro de {@code delta90} quartos de volta (positivo = horario). O primeiro quarto de volta
     * da ativacao e gratis se {@code freeRotationAlreadyUsed == false}; os demais custam 1 PA
     * cada. {@code delta90 == 0} nao custa e nao consome o giro gratis.
     */
    public static RotationResult rotate(Direction currentBow, int delta90, boolean freeRotationAlreadyUsed) {
        Objects.requireNonNull(currentBow, "proa obrigatoria");
        if (delta90 == 0) {
            return new RotationResult(currentBow, 0, freeRotationAlreadyUsed);
        }
        int quarterTurns = Math.abs(delta90);
        int freeTurns = freeRotationAlreadyUsed ? 0 : 1;
        int paCost = Math.max(0, quarterTurns - freeTurns);
        Direction newBow = currentBow.rotated90(delta90);
        return new RotationResult(newBow, paCost, true);
    }

    // ------------------------------------------------------------------ movimento em grade

    /**
     * Celulas alcancaveis a partir da origem com orcamento {@code min(paMoveMax, PA restante)}.
     * Passos para 8 vizinhos custam 1 PA cada; celulas que nao satisfazem {@code passable} nao
     * podem ser atravessadas nem ocupadas. Exclui a origem; ordena por (custo, y, x).
     */
    public static List<MovementReach> reachableCells(Sector origin, GameConfig.ShipSpec ship,
                                                     int sailCurrent, int overload, int apRemaining,
                                                     int arenaSize, Predicate<Sector> passable) {
        Objects.requireNonNull(ship, "casco obrigatorio");
        if (apRemaining < 0) {
            throw new IllegalArgumentException("PA restante nao pode ser negativo: " + apRemaining);
        }
        if (passable == null) {
            throw new IllegalArgumentException("passable obrigatorio");
        }
        int budget = Math.min(paMoveMax(ship, sailCurrent, overload), apRemaining);
        return reach(origin, budget, arenaSize, passable);
    }

    public static List<MovementReach> reachableCells(Sector origin, GameConfig config, String shipId,
                                                     int sailCurrent, int overload, int apRemaining,
                                                     int arenaSize, Predicate<Sector> passable) {
        return reachableCells(origin, requireShip(config, shipId), sailCurrent, overload, apRemaining,
                arenaSize, passable);
    }

    /** Predicado de transitabilidade para a arena: terreno com impostavel = false/impassable bloqueia. */
    public static Predicate<Sector> passable(List<String> cells, int arenaSize, GameConfig config) {
        return GridSupport.passablePredicate(cells, arenaSize, config);
    }

    private static List<MovementReach> reach(Sector origin, int budget, int arenaSize, Predicate<Sector> passable) {
        if (passable == null) {
            throw new IllegalArgumentException("passable obrigatorio");
        }
        int[] dist = GridSupport.shortestCosts(origin, budget, arenaSize, passable);
        List<MovementReach> out = new ArrayList<>();
        for (int cost = 1; cost <= budget; cost++) {
            for (int y = 0; y < arenaSize; y++) {
                for (int x = 0; x < arenaSize; x++) {
                    if (dist[y * arenaSize + x] == cost) {
                        out.add(new MovementReach(new Sector(x, y), cost));
                    }
                }
            }
        }
        return List.copyOf(out);
    }

    private static GameConfig.ShipSpec requireShip(GameConfig config, String shipId) {
        if (config == null || config.ships() == null) {
            throw new IllegalArgumentException("config.ships ausente");
        }
        GameConfig.ShipSpec ship = shipId == null ? null : config.ships().get(shipId);
        if (ship == null) {
            throw new IllegalArgumentException("casco inexistente na config: " + shipId);
        }
        return ship;
    }
}
