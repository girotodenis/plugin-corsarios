package com.dsg.corsarios.java2d.assets;

import com.dsg.corsarios.app.assets.AtlasMeta;

import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

/**
 * Regiao de atlas pronta para desenho em Java2D (F1-P7): imagem recortada do PNG + metadados
 * logicos. {@code pivotX/pivotY} estao em pixels no espaco do Java2D (x a partir da esquerda,
 * y a partir do TOPO do frame), ja convertidos do {@code pivot} libGDX (y para cima).
 *
 * <p>Contrato de desenho: {@code draw(g, cx, cy)} desenha a imagem em
 * {@code (cx - pivotX, cy - pivotY)}; a ancora normalizada ({@code anchorX} da esquerda para a
 * direita, {@code anchorY} de baixo para cima — mesma origem do pivot libGDX) fica no ponto
 * {@code anchorPoint(cx, cy)} = {@code (left + anchorX*w, top + (1-anchorY)*h)}. Quando pivot e
 * anchor sao coerentes, esse ponto e o proprio {@code (cx, cy)} (ponto do anel de selecao).</p>
 */
public final class AtlasRegion {

    private final BufferedImage image;
    private final String frameName;
    private final String logicalId;
    private final int pivotX;
    private final int pivotY;
    private final double anchorX;
    private final double anchorY;
    private final int facing;
    private final String sizeClass;
    private final Integer padding;
    private final int rotationDegrees;

    public AtlasRegion(BufferedImage image, String frameName, String logicalId, int pivotX, int pivotY,
                       double anchorX, double anchorY, int facing, String sizeClass, Integer padding,
                       int rotationDegrees) {
        if (image == null) {
            throw new IllegalArgumentException("imagem obrigatoria");
        }
        this.image = image;
        this.frameName = frameName;
        this.logicalId = logicalId;
        this.pivotX = pivotX;
        this.pivotY = pivotY;
        this.anchorX = anchorX;
        this.anchorY = anchorY;
        this.facing = facing;
        this.sizeClass = sizeClass;
        this.padding = padding;
        this.rotationDegrees = rotationDegrees;
    }

    /** Imagem recortada do frame (copia ARGB, segura para cache). */
    public BufferedImage image() {
        return image;
    }

    public String frameName() {
        return frameName;
    }

    public String logicalId() {
        return logicalId;
    }

    /** Pivot em px a partir da esquerda (Java2D, y para baixo). */
    public int pivotX() {
        return pivotX;
    }

    /** Pivot em px a partir do topo (Java2D, y para baixo). */
    public int pivotY() {
        return pivotY;
    }

    /** Ancora normalizada 0..1: x da esquerda para a direita. */
    public double anchorX() {
        return anchorX;
    }

    /** Ancora normalizada 0..1: y de baixo para cima (convencao libGDX/pivot). */
    public double anchorY() {
        return anchorY;
    }

    /** Direcao 0..7 (0 para frames sem facing, ex.: tiles/icones). */
    public int facing() {
        return facing;
    }

    public String sizeClass() {
        return sizeClass;
    }

    public Integer padding() {
        return padding;
    }

    public int rotationDegrees() {
        return rotationDegrees;
    }

    public int width() {
        return image.getWidth();
    }

    public int height() {
        return image.getHeight();
    }

    /** Coordenada X do canto superior esquerdo do desenho para o centro/pivo em {@code cx}. */
    public double drawX(double cx) {
        return cx - pivotX;
    }

    /** Coordenada Y do canto superior esquerdo do desenho para o centro/pivo em {@code cy}. */
    public double drawY(double cy) {
        return cy - pivotY;
    }

    /** Ponto de tela da ancora normalizada quando o frame e desenhado com pivo em (cx, cy). */
    public Point2D.Double anchorPoint(double cx, double cy) {
        double left = drawX(cx);
        double top = drawY(cy);
        return new Point2D.Double(left + anchorX * width(), top + (1.0 - anchorY) * height());
    }

    /** Desenha o frame com o pivo em (cx, cy): canto superior esquerdo em (cx - pivotX, cy - pivotY). */
    public void draw(Graphics2D g, double cx, double cy) {
        int x = (int) Math.round(drawX(cx));
        int y = (int) Math.round(drawY(cy));
        g.drawImage(image, x, y, null);
    }
}
