package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.Sector;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Movimento no tabuleiro 9x9 — subconjunto F1: movimento em setores (8 vizinhos), ilha
 * intransponivel e orcamento limitado pelo Velame.
 *
 * <p>{@code orcamento = min(Movimento_base_do_casco, max(0, Velame_atual))}. Velame 0 = nao move.
 * Recife e vento (F2) nao sao aplicados aqui.</p>
 */
public final class BoardMovementRules {

    /** Setor alcancavel e seu custo minimo em setores de movimento. */
    public record MovementReach(Sector sector, int cost) {
    }

    private BoardMovementRules() {
    }

    /** Orcamento de movimento no tabuleiro (F1): min(boardMove do casco, max(0, Velame_atual)). */
    public static int moveBudget(GameConfig.ShipSpec ship, int sailCurrent) {
        Objects.requireNonNull(ship, "casco obrigatorio");
        return Math.min(ship.boardMove(), Math.max(0, sailCurrent));
    }

    public static int moveBudget(GameConfig config, String shipId, int sailCurrent) {
        return moveBudget(requireShip(config, shipId), sailCurrent);
    }

    /**
     * Setores alcancaveis a partir de {@code origin}: passos para 8 vizinhos custam 1; ilha
     * (terreno impassable) bloqueia passagem e destino. Exclui a origem; ordena por (custo, y, x).
     */
    public static List<MovementReach> reachableSectors(Sector origin, GameConfig.ShipSpec ship,
                                                       int sailCurrent, int boardSize,
                                                       Predicate<Sector> passable) {
        Objects.requireNonNull(ship, "casco obrigatorio");
        if (passable == null) {
            throw new IllegalArgumentException("passable obrigatorio");
        }
        int budget = moveBudget(ship, sailCurrent);
        int[] dist = GridSupport.shortestCosts(origin, budget, boardSize, passable);
        List<MovementReach> out = new ArrayList<>();
        for (int cost = 1; cost <= budget; cost++) {
            for (int y = 0; y < boardSize; y++) {
                for (int x = 0; x < boardSize; x++) {
                    if (dist[y * boardSize + x] == cost) {
                        out.add(new MovementReach(new Sector(x, y), cost));
                    }
                }
            }
        }
        return List.copyOf(out);
    }

    public static List<MovementReach> reachableSectors(Sector origin, GameConfig config, String shipId,
                                                       int sailCurrent, int boardSize,
                                                       Predicate<Sector> passable) {
        return reachableSectors(origin, requireShip(config, shipId), sailCurrent, boardSize, passable);
    }

    /** Predicado de setor navegavel do tabuleiro: terreno com impassable=true (ilha) bloqueia. */
    public static Predicate<Sector> passable(List<String> sectors, int boardSize, GameConfig config) {
        return GridSupport.passablePredicate(sectors, boardSize, config);
    }

    /** Passo valido de tabuleiro: setores adjacentes (8 vizinhos, Chebyshev = 1). */
    public static boolean areAdjacent(Sector from, Sector to) {
        if (from == null || to == null) {
            return false;
        }
        int dx = Math.abs(from.x() - to.x());
        int dy = Math.abs(from.y() - to.y());
        return Math.max(dx, dy) == 1;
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
