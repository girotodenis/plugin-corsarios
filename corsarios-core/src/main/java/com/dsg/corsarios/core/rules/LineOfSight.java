package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.Sector;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

/**
 * D2 — linha de visao por supercover em grade.
 *
 * <p>O segmento entre os centros das celulas atravessa todas as celulas tocadas; qualquer
 * celula atravessada (exceto origem e destino) cujo terreno bloqueie LoS na config bloqueia o
 * tiro. Em empate de quina (cruzamento exato de canto), as duas celulas laterais tocadas no
 * canto tambem sao consideradas — se qualquer uma bloquear, a LoS e bloqueada.</p>
 *
 * <p>F1: apenas terrenos com {@code blocksLoS=true} (ilha/rochedo) bloqueiam. Fumaça (F2) e o
 * Morteiro (ignora LoS) nao sao tratados aqui — o chamador decide se a arma exige LoS.</p>
 */
public final class LineOfSight {

    public record Result(boolean visible, String blockedBy, List<Sector> blockingCells) {
        public Result {
            blockingCells = blockingCells == null ? List.of() : List.copyOf(blockingCells);
        }
    }

    private LineOfSight() {
    }

    /** Terreno bloqueia LoS nesta config? (spec.blocksLoS == true) */
    public static boolean isBlockingTerrain(String terrainId, GameConfig config) {
        if (config == null || config.terrain() == null) {
            throw new IllegalArgumentException("config.terrain ausente");
        }
        GameConfig.TerrainSpec spec = terrainId == null ? null : config.terrain().get(terrainId);
        return spec != null && Boolean.TRUE.equals(spec.blocksLoS());
    }

    /**
     * Celulas atravessadas pelo segmento (supercover), da origem ao destino inclusive.
     * Em passo diagonal (empate de quina), as duas celulas laterais tocadas no canto sao
     * inseridas antes da celula diagonal. Ordem deterministica; sem duplicatas.
     */
    public static List<Sector> supercoverCells(Sector origin, Sector target) {
        Objects.requireNonNull(origin, "origem obrigatoria");
        Objects.requireNonNull(target, "destino obrigatorio");
        LinkedHashSet<Sector> cells = new LinkedHashSet<>();
        int x = origin.x();
        int y = origin.y();
        cells.add(new Sector(x, y));
        int dx = target.x() - origin.x();
        int dy = target.y() - origin.y();
        int nx = Math.abs(dx);
        int ny = Math.abs(dy);
        int sx = Integer.signum(dx);
        int sy = Integer.signum(dy);
        int ix = 0;
        int iy = 0;
        while (ix < nx || iy < ny) {
            long decision = (1L + 2L * ix) * ny - (1L + 2L * iy) * nx;
            if (decision == 0L) {
                // Cruzamento exato de canto: supercover inclui as duas celulas laterais.
                cells.add(new Sector(x + sx, y));
                cells.add(new Sector(x, y + sy));
                x += sx;
                y += sy;
                ix++;
                iy++;
                cells.add(new Sector(x, y));
            } else if (decision < 0L) {
                x += sx;
                ix++;
                cells.add(new Sector(x, y));
            } else {
                y += sy;
                iy++;
                cells.add(new Sector(x, y));
            }
        }
        return List.copyOf(cells);
    }

    /**
     * Avalia a LoS entre duas celulas numa grade quadrada de {@code gridSize} celulas.
     * {@code terrainAt} devolve o id do terreno da celula. A origem e o destino nunca bloqueiam
     * (mesmo que o terreno deles seja bloqueante). {@code blockedBy} e o id do primeiro terreno
     * bloqueante encontrado, ou null se a LoS estiver livre.
     */
    public static Result between(Sector origin, Sector target, int gridSize,
                                 Function<Sector, String> terrainAt, GameConfig config) {
        Objects.requireNonNull(origin, "origem obrigatoria");
        Objects.requireNonNull(target, "destino obrigatorio");
        Objects.requireNonNull(terrainAt, "terrainAt obrigatorio");
        GridSupport.requireInBounds(origin, gridSize, "origem");
        GridSupport.requireInBounds(target, gridSize, "destino");
        if (config == null || config.terrain() == null) {
            throw new IllegalArgumentException("config.terrain ausente");
        }
        List<Sector> blocking = new ArrayList<>();
        String blockedBy = null;
        for (Sector cell : supercoverCells(origin, target)) {
            if (cell.equals(origin) || cell.equals(target)) {
                continue;
            }
            String terrain = terrainAt.apply(cell);
            if (isBlockingTerrain(terrain, config)) {
                blocking.add(cell);
                if (blockedBy == null) {
                    blockedBy = terrain;
                }
            }
        }
        return new Result(blocking.isEmpty(), blockedBy, blocking);
    }

    /** Conveniencia: {@code cells} em ordem row-major (y*gridSize + x). */
    public static Result between(Sector origin, Sector target, int gridSize, List<String> cells,
                                 GameConfig config) {
        GridSupport.requireGrid(cells, gridSize, "cells");
        return between(origin, target, gridSize, cell -> cells.get(GridSupport.index(cell, gridSize)), config);
    }

    /** Conveniencia booleana da avaliacao de LoS. */
    public static boolean hasLineOfSight(Sector origin, Sector target, int gridSize,
                                         Function<Sector, String> terrainAt, GameConfig config) {
        return between(origin, target, gridSize, terrainAt, config).visible();
    }
}
