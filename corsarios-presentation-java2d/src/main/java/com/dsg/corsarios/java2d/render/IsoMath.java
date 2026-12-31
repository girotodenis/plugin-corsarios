package com.dsg.corsarios.java2d.render;

import com.dsg.corsarios.core.model.Sector;

/**
 * Matematica isometrica 2:1 pura (arquitetura 04 §3.2): projecao mundo (x,y) -> tela com
 * {@code sx = (x - y) * tileW/2}, {@code sy = (x + y) * tileH/2} e inversa. Trabalha com
 * coordenadas de grade em ponto flutuante; o centro do tile (x,y) fica na projecao de (x,y) e o
 * losango corresponde a celula da grade |dx| <= 0.5 e |dy| <= 0.5 (picking exato). Sem estado e
 * testavel headless.
 */
public final class IsoMath {

    public static final double BASE_TILE_W = 128.0;
    public static final double BASE_TILE_H = 64.0;

    private IsoMath() {
    }

    public static double projectedX(double gx, double gy, double tileW) {
        return (gx - gy) * tileW / 2.0;
    }

    public static double projectedY(double gx, double gy, double tileH) {
        return (gx + gy) * tileH / 2.0;
    }

    /** Inversa da projecao: coordenadas de grade continuas a partir do deslocamento em tela. */
    public static double gridX(double px, double py, double tileW, double tileH) {
        return px / tileW + py / tileH;
    }

    public static double gridY(double px, double py, double tileW, double tileH) {
        return py / tileH - px / tileW;
    }

    /**
     * Converte um ponto de tela (px, py) relativo a origem da projecao (celula (0,0) no centro)
     * para a celula do losango que o contem, ou {@code null} se fora da grade.
     */
    public static Sector pickCell(double px, double py, double tileW, double tileH, int size) {
        double gx = gridX(px, py, tileW, tileH);
        double gy = gridY(px, py, tileW, tileH);
        int x = (int) Math.round(gx);
        int y = (int) Math.round(gy);
        if (x < 0 || y < 0 || x >= size || y >= size) {
            return null;
        }
        double dx = Math.abs(gx - x);
        double dy = Math.abs(gy - y);
        if (Math.max(dx, dy) > 0.500001) {
            return null;
        }
        return new Sector(x, y);
    }

    /**
     * Os quatro cantos (x,y em tela) do losango do tile centrado em (cx, cy): topo, direita,
     * baixo, esquerda. Usado para desenhar tiles e para {@code Path2D} de hit-test fino.
     */
    public static double[][] diamond(double cx, double cy, double tileW, double tileH) {
        return new double[][]{
                {cx, cy - tileH / 2.0},
                {cx + tileW / 2.0, cy},
                {cx, cy + tileH / 2.0},
                {cx - tileW / 2.0, cy}
        };
    }

    /** Direcao visual da proa em tela para uma direcao de grade (8 direcoes) — vetor unitario. */
    public static double[] directionScreenVector(int dx, int dy, double tileW, double tileH) {
        double vx = projectedX(dx, dy, tileW);
        double vy = projectedY(dx, dy, tileH);
        double len = Math.hypot(vx, vy);
        if (len < 1e-9) {
            return new double[]{0, -1};
        }
        return new double[]{vx / len, vy / len};
    }
}
