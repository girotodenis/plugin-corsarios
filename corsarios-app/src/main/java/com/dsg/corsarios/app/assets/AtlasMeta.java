package com.dsg.corsarios.app.assets;

/**
 * Metadados logicos de um frame no bloco {@code corsarios.frames} (arquitetura 07 §6).
 *
 * @param frameName chave em {@code frames} (nome do frame no PNG, ex.: {@code ship_escuna_corsario_0_idle})
 * @param logicalId id logico estavel (ex.: {@code ship/escuna/corsario/0/idle})
 * @param anchorX ancora normalizada 0..1 (x: esquerda→direita)
 * @param anchorY ancora normalizada 0..1 (y: de baixo para cima, mesma origem do {@code pivot} libGDX;
 *                no Java2D o loader converte para {@code 1 - anchorY}); NaN indica ancora ausente
 * @param facing direcao 0..7 para navios (opcional nos demais; null = ausente)
 * @param padding padding em px (minimo 16 para sprites de navio; 07 §3)
 * @param sizeClass classe de tamanho (ex.: escuna/caravela/fragata/galeao/tile/icon/vfx)
 */
public record AtlasMeta(String frameName, String logicalId, double anchorX, double anchorY,
                        Integer facing, Integer padding, String sizeClass) {

    public AtlasMeta {
        if (frameName == null || frameName.isBlank()) {
            throw new IllegalArgumentException("frameName obrigatorio");
        }
        logicalId = logicalId == null ? "" : logicalId;
    }

    public boolean missingAnchor() {
        return Double.isNaN(anchorX) || Double.isNaN(anchorY);
    }
}
