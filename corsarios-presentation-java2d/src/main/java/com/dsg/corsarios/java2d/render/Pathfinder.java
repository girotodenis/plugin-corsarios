package com.dsg.corsarios.java2d.render;

import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.Sector;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Caminho mais curto em grade 8-neighbors para traduzir o clique num destino alcancavel em uma
 * lista de passos para o comando {@code MOVE_SHIP}. A validacao de orcamento/PA e feita pelas
 * regras do core ({@code BoardMovementRules}/{@code ArenaMovementRules}); aqui apenas se escolhe
 * um caminho minimo compativel (adjacente, navegavel, sem cruzar celulas ocupadas).
 */
public final class Pathfinder {

    private Pathfinder() {
    }

    /**
     * Lista ordenada de celulas (excluindo {@code start}, incluindo {@code goal}) ou {@code null}
     * se nao houver caminho dentro de {@code maxSteps}.
     */
    public static List<Sector> shortestPath(Sector start, Sector goal, int size, Predicate<Sector> passable,
                                            Set<Sector> occupied, int maxSteps) {
        if (start == null || goal == null || passable == null || maxSteps < 1) {
            return null;
        }
        if (start.equals(goal)) {
            return List.of();
        }
        Map<Sector, Sector> parent = new HashMap<>();
        Map<Sector, Integer> dist = new HashMap<>();
        ArrayDeque<Sector> queue = new ArrayDeque<>();
        queue.add(start);
        dist.put(start, 0);
        while (!queue.isEmpty()) {
            Sector cur = queue.pollFirst();
            int d = dist.get(cur);
            if (d >= maxSteps) {
                continue;
            }
            for (Direction dir : Direction.values()) {
                Sector next = new Sector(cur.x() + dir.dx(), cur.y() + dir.dy());
                if (next.x() < 0 || next.y() < 0 || next.x() >= size || next.y() >= size) {
                    continue;
                }
                if (dist.containsKey(next)) {
                    continue;
                }
                if (!passable.test(next)) {
                    continue;
                }
                if (occupied != null && occupied.contains(next)) {
                    continue;
                }
                dist.put(next, d + 1);
                parent.put(next, cur);
                if (next.equals(goal)) {
                    return buildPath(parent, goal);
                }
                queue.addLast(next);
            }
        }
        return null;
    }

    private static List<Sector> buildPath(Map<Sector, Sector> parent, Sector goal) {
        List<Sector> path = new ArrayList<>();
        Sector cur = goal;
        while (cur != null) {
            path.add(cur);
            cur = parent.get(cur);
        }
        Collections.reverse(path);
        return List.copyOf(path.subList(1, path.size()));
    }
}
