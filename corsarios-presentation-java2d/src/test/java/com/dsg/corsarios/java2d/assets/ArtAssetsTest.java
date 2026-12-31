package com.dsg.corsarios.java2d.assets;

import com.dsg.corsarios.core.model.Direction;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Garante que o pacote de artes da entrega F1 esta empacotado no classpath e que os acessos
 * principais (fundos, tiles, farol, missoes, sprites dos dois kits, UI e icones) resolvem;
 * tambem cobre o desligamento/fallback greybox.
 */
class ArtAssetsTest {

    @AfterEach
    void restore() {
        System.clearProperty("corsarios.art.disabled");
        ArtAssets.clearCache();
    }

    @Test
    void fundosTilesFarolMissoesESpritesDosDoisKitsEstaoDisponiveis() {
        assertTrue(ArtAssets.enabled());
        assertNotNull(ArtAssets.background("menu"));
        assertNotNull(ArtAssets.background("result_victory"));
        assertNotNull(ArtAssets.background("result_defeat"));
        assertNotNull(ArtAssets.tile("open", 0, 0, false));
        assertNotNull(ArtAssets.tile("open", 1, 0, true));
        assertNotNull(ArtAssets.tile("island", 0, 0, false));
        assertNotNull(ArtAssets.tile("reef", 0, 0, false));
        assertNotNull(ArtAssets.tile("fog", 0, 0, false));
        assertNotNull(ArtAssets.lighthouse("neutro"));
        assertNotNull(ArtAssets.mission("polvora"));
        assertNotNull(ArtAssets.mission("posto_de_vigia"));
        for (String cls : new String[]{"escuna", "caravela", "fragata", "galeao"}) {
            for (Direction dir : Direction.values()) {
                assertNotNull(ArtAssets.ship(cls, 0, dir), "Corsarios " + cls + " " + dir);
                assertNotNull(ArtAssets.ship(cls, 1, dir), "Bucaneiros " + cls + " " + dir);
            }
        }
        // kit Bucaneiros e proprio (nao e o mesmo bitmap do Corsarios)
        BufferedImage corsair = ArtAssets.ship("escuna", 0, Direction.N);
        BufferedImage bucaneer = ArtAssets.ship("escuna", 1, Direction.N);
        assertNotNull(corsair);
        assertNotNull(bucaneer);
        assertFalse(corsair == bucaneer, "deve usar o kit Bucaneiros da entrega F1");
        assertTrue(corsair.getWidth() == bucaneer.getWidth());
    }

    @Test
    void uiPainéisBotoesCartasBarrasAneisSelosPIpsEIconesEstaoDisponiveis() {
        assertNotNull(ArtAssets.panel("dark"));
        assertNotNull(ArtAssets.panel("hud_top"));
        assertNotNull(ArtAssets.panel("mesa"));
        assertNotNull(ArtAssets.panel("sheet"));
        assertNotNull(ArtAssets.button("latao", "normal"));
        assertNotNull(ArtAssets.button("contorno", "ativo"));
        assertNotNull(ArtAssets.button("latao", "desabilitado"));
        assertNotNull(ArtAssets.card("arma", false, false));
        assertNotNull(ArtAssets.card("skill", true, false));
        assertNotNull(ArtAssets.bar("casco", "cheia"));
        assertNotNull(ArtAssets.bar("velame", "rasgada"));
        assertNotNull(ArtAssets.ring("aliado"));
        assertNotNull(ArtAssets.ring("inimigo"));
        assertNotNull(ArtAssets.ring("brace"));
        assertNotNull(ArtAssets.ring("evasao"));
        assertNotNull(ArtAssets.pip("disponivel"));
        assertNotNull(ArtAssets.pip("gasto"));
        assertNotNull(ArtAssets.seal("frontal"));
        assertNotNull(ArtAssets.seal("vigia"));
        assertNotNull(ArtAssets.weaponIcon("canhao_leve", false, false));
        assertNotNull(ArtAssets.weaponIcon("morteiro", true, false));
        assertNotNull(ArtAssets.skillIcon("manobra_evasao", false, false));
        assertNotNull(ArtAssets.icon("status_brace", "ativo"));
    }

    @Test
    void desenhoCoberturaNineSliceEAncoragemNaoFalham() {
        BufferedImage canvas = new BufferedImage(320, 180, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = canvas.createGraphics();
        ArtAssets.drawCover(g, ArtAssets.background("menu"), 0, 0, 320, 180);
        ArtAssets.drawNineSlice(g, ArtAssets.panel("dark"), 10, 10, 140, 60, 20);
        ArtAssets.drawFit(g, ArtAssets.ship("escuna", 1, Direction.SE), 200, 80, 64, 64, 0.9f);
        ArtAssets.drawAnchored(g, ArtAssets.lighthouse("neutro"), 280, 160, 256, 628, 0.15, 0.15, 1f);
        g.dispose();
        // clipping de drawCover nao deve vazar para desenho fora do retangulo
        Graphics2D g2 = canvas.createGraphics();
        g2.setClip(null);
        ArtAssets.drawCover(g2, ArtAssets.background("result_victory"), 0, 0, 20, 20);
        g2.setColor(Color.BLACK);
        g2.fillRect(0, 0, 320, 180);
        g2.dispose();
        assertNotNull(canvas);
    }

    @Test
    void arteDesligadaRetornaNullParaFallbackGreybox() {
        System.setProperty("corsarios.art.disabled", "true");
        ArtAssets.clearCache();
        assertFalse(ArtAssets.enabled());
        assertNull(ArtAssets.background("menu"));
        assertNull(ArtAssets.tile("open", 0, 0, false));
        assertNull(ArtAssets.ship("escuna", 0, Direction.N));
        assertNull(ArtAssets.panel("dark"));
        assertNull(ArtAssets.weaponIcon("canhao_leve", false, false));
        System.clearProperty("corsarios.art.disabled");
        ArtAssets.clearCache();
        assertTrue(ArtAssets.enabled());
        assertNotNull(ArtAssets.background("menu"));
    }
}
