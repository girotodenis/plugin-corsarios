package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.Sector;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Utilitarios internos de grade (tabuleiro/arena): indexacao row-major (y*size + x), vizinhanca
 * de 8 celulas em ordem fixa e busca em largura unitaria para alcance de movimento.
 */
final class GridSupport {

    /** Ordem fixa: N, NE, E, SE, S, SW, W, NW (horario a partir do norte). */
    static final int[][] NEIGHBORS_8 = {
            {0, -1}, {1, -1}, {1, 0}, {1, 1}, {0, 1}, {-1, 1}, {-1, 0}, {-1, -1}
    };

    private GridSupport() {
    }

    static int index(Sector s, int size) {
        return s.y() * size + s.x();
    }

    static boolean inBounds(Sector s, int size) {
        return s != null && s.x() >= 0 && s.y() >= 0 && s.x() < size && s.y() < size;
    }

    static void requireInBounds(Sector s, int size, String label) {
        Objects.requireNonNull(s, label + " obrigatorio");
        if (!inBounds(s, size)) {
            throw new IllegalArgumentException(label + " fora da grade " + size + "x" + size + ": ("
                    + s.x() + "," + s.y() + ")");
        }
    }

    static void requireGrid(List<String> cells, int size, String label) {
        if (size <= 0) {
            throw new IllegalArgumentException("tamanho de grade deve ser > 0: " + size);
        }
        if (cells == null || cells.size() != size * size) {
            throw new IllegalArgumentException(label + " deve ter " + (size * size) + " celulas");
        }
    }

    static String terrainAt(List<String> cells, int size, Sector s) {
        return cells.get(index(s, size));
    }

    /** Predicado de celula transitavel: dentro da grade e cujo terreno nao e impassable. */
    static Predicate<Sector> passablePredicate(List<String> cells, int size, GameConfig config) {
        requireGrid(cells, size, "cells/sectors");
        Objects.requireNonNull(config, "config obrigatoria");
        if (config.terrain() == null) {
            throw new IllegalArgumentException("config.terrain ausente");
        }
        return s -> {
            if (!inBounds(s, size)) {
                return false;
            }
            GameConfig.TerrainSpec spec = config.terrain().get(cells.get(index(s, size)));
            return spec == null || !Boolean.TRUE.equals(spec.impassable());
        };
    }

    /**
     * Custo minimo (numero de passos adjacentes de 8 vizinhos, custo unitario) de {@code origin}
     * ateh cada celula dentro de {@code budget}. Celulas inalcancaveis ficam com -1; a origem tem
     * custo 0. A busca e deterministicamente independente da ordem de iteracao de mapas.
     */
    static int[] shortestCosts(Sector origin, int budget, int size, Predicate<Sector> passable) {
        if (size <= 0) {
            throw new IllegalArgumentException("tamanho de grade deve ser > 0: " + size);
        }
        requireInBounds(origin, size, "origem");
        if (passable == null) {
            throw new IllegalArgumentException("passable obrigatorio");
        }
        int[] dist = new int[size * size];
        Arrays.fill(dist, -1);
        int originIdx = index(origin, size);
        dist[originIdx] = 0;
        if (budget <= 0) {
            return dist;
        }
        ArrayDeque<Sector> queue = new ArrayDeque<>();
        queue.add(origin);
        while (!queue.isEmpty()) {
            Sector cur = queue.poll();
            int d = dist[index(cur, size)];
            if (d >= budget) {
                continue;
            }
            for (int[] off : NEIGHBORS_8) {
                Sector next = new Sector(cur.x() + off[0], cur.y() + off[1]);
                if (!inBounds(next, size)) {
                    continue;
                }
                int ni = index(next, size);
                if (dist[ni] != -1 || !passable.test(next)) {
                    continue;
                }
                dist[ni] = d + 1;
                queue.add(next);
            }
        }
        return dist;
    }
}
