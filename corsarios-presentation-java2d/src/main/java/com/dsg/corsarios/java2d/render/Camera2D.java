package com.dsg.corsarios.java2d.render;

import java.awt.geom.Point2D;

/**
 * Camera isometrica da apresentacao (arquitetura 04 §3.2): pan (WASD/setas/arrastar), zoom na
 * roda (0.5x–2.5x) e {@code Home} recentraliza a grade na viewport. Nao altera estado de dominio.
 */
public final class Camera2D {

    public static final double MIN_ZOOM = 0.5;
    public static final double MAX_ZOOM = 2.5;

    private final double tileW;
    private final double tileH;
    private double originX;
    private double originY;
    private double zoom = 1.0;
    private int viewWidth = 1000;
    private int viewHeight = 700;
    private int gridSize = 9;

    public Camera2D() {
        this(IsoMath.BASE_TILE_W, IsoMath.BASE_TILE_H);
    }

    public Camera2D(double tileW, double tileH) {
        if (tileW <= 0 || tileH <= 0) {
            throw new IllegalArgumentException("dimensoes do tile devem ser positivas");
        }
        this.tileW = tileW;
        this.tileH = tileH;
    }

    public double tileW() {
        return tileW;
    }

    public double tileH() {
        return tileH;
    }

    public double scaledTileW() {
        return tileW * zoom;
    }

    public double scaledTileH() {
        return tileH * zoom;
    }

    public double zoom() {
        return zoom;
    }

    public int viewWidth() {
        return viewWidth;
    }

    public int viewHeight() {
        return viewHeight;
    }

    public int gridSize() {
        return gridSize;
    }

    public double originX() {
        return originX;
    }

    public double originY() {
        return originY;
    }

    public void setViewport(int width, int height) {
        this.viewWidth = Math.max(1, width);
        this.viewHeight = Math.max(1, height);
    }

    /** Recentraliza a grade {@code size x size} na viewport atual, mantendo o zoom. */
    public void home(int size) {
        this.gridSize = Math.max(1, size);
        double centerGrid = (gridSize - 1) / 2.0;
        double projectedCenterX = IsoMath.projectedX(centerGrid, centerGrid, tileW) * zoom;
        double projectedCenterY = IsoMath.projectedY(centerGrid, centerGrid, tileH) * zoom;
        originX = viewWidth / 2.0 - projectedCenterX;
        originY = viewHeight / 2.0 - projectedCenterY;
    }

    /**
     * Ajusta o zoom para a grade inteira caber na viewport com margem (usado ao abrir a tela e ao
     * redimensionar), centralizando em seguida. Grades 9x9 e 12x12 ficam legiveis em 1280x800 e
     * 1920x1080 sem cortar bordas.
     */
    public void fit(int size) {
        this.gridSize = Math.max(1, size);
        double gridW = gridSize * tileW;
        double gridH = gridSize * tileH;
        double fitZoom = Math.min((viewWidth - 48.0) / gridW, (viewHeight - 64.0) / gridH);
        zoom = clamp(fitZoom, 0.4, 1.25);
        home(size);
    }

    /** Projeta coordenadas de grade continuas para tela (pixels da viewport). */
    public Point2D.Double toScreen(double gx, double gy) {
        return new Point2D.Double(
                originX + IsoMath.projectedX(gx, gy, tileW) * zoom,
                originY + IsoMath.projectedY(gx, gy, tileH) * zoom);
    }

    public Point2D.Double cellCenter(int x, int y) {
        return toScreen(x, y);
    }

    /** Converte ponto de tela para coordenadas de grade continuas. */
    public Point2D.Double toGrid(double sx, double sy) {
        double px = (sx - originX) / zoom;
        double py = (sy - originY) / zoom;
        return new Point2D.Double(IsoMath.gridX(px, py, tileW, tileH), IsoMath.gridY(px, py, tileW, tileH));
    }

    /** Celula sob o ponto de tela, ou {@code null} se fora da grade. */
    public com.dsg.corsarios.core.model.Sector pick(double sx, double sy) {
        double px = sx - originX;
        double py = sy - originY;
        return IsoMath.pickCell(px, py, tileW * zoom, tileH * zoom, gridSize);
    }

    public void pan(double dxScreen, double dyScreen) {
        originX += dxScreen;
        originY += dyScreen;
    }

    /** Zoom multiplicativo mantendo o ponto de grade sob (sx, sy) fixo na tela. */
    public void zoomAt(double sx, double sy, double factor) {
        if (factor <= 0 || Double.isNaN(factor) || Double.isInfinite(factor)) {
            return;
        }
        double oldZoom = zoom;
        double newZoom = clamp(oldZoom * factor, MIN_ZOOM, MAX_ZOOM);
        if (newZoom == oldZoom) {
            return;
        }
        double px = (sx - originX) / oldZoom;
        double py = (sy - originY) / oldZoom;
        zoom = newZoom;
        originX = sx - px * zoom;
        originY = sy - py * zoom;
    }

    public void resetZoom() {
        zoom = 1.0;
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
