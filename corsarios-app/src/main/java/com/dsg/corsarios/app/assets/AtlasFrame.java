package com.dsg.corsarios.app.assets;

/**
 * Retangulo de um frame no atlas, compativel com libGDX TextureAtlas:
 * {@code x,y} em pixels a partir do canto inferior esquerdo do PNG (eixo y para cima, convencao
 * libGDX); {@code w,h} sao as dimensoes do frame SEM rotacao; {@code rotationDegrees}:
 * 0, 90 ou 270 (no JSON {@code rotate:true} = 90° horario; {@code false} = 0).
 * {@code pivotX/pivotY} sao opcionais, em pixels, tambem com y para cima (centro da linha d'agua).
 * A conversao para o eixo y-down do Java2D e feita no loader da apresentacao.
 */
public record AtlasFrame(String name, int x, int y, int w, int h, int rotationDegrees,
                         Integer pivotX, Integer pivotY) {

    public AtlasFrame {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("nome do frame obrigatorio");
        }
        if (rotationDegrees != 0 && rotationDegrees != 90 && rotationDegrees != 270) {
            throw new IllegalArgumentException("rotacao suportada: 0, 90 ou 270: " + rotationDegrees);
        }
    }

    public boolean hasPivot() {
        return pivotX != null && pivotY != null;
    }

    public boolean rotated() {
        return rotationDegrees == 90 || rotationDegrees == 270;
    }

    /** Largura ocupada no PNG (trocada quando rotacionado 90/270). */
    public int packedWidth() {
        return rotated() ? h : w;
    }

    /** Altura ocupada no PNG (trocada quando rotacionado 90/270). */
    public int packedHeight() {
        return rotated() ? w : h;
    }
}
