package com.dsg.corsarios.java2d;

import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.java2d.render.Camera2D;
import com.dsg.corsarios.java2d.render.IsoMath;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RenderMathTest {

    @Test
    void projecaoEInversa2Para1() {
        double tw = 128;
        double th = 64;
        assertEquals(0, IsoMath.projectedX(0, 0, tw));
        assertEquals(64, IsoMath.projectedX(1, 0, tw));
        assertEquals(-64, IsoMath.projectedX(0, 1, tw));
        assertEquals(32, IsoMath.projectedY(1, 0, th));
        assertEquals(32, IsoMath.projectedY(0, 1, th));

        double px = IsoMath.projectedX(3, 2, tw);
        double py = IsoMath.projectedY(3, 2, th);
        assertEquals(3.0, IsoMath.gridX(px, py, tw, th), 1e-9);
        assertEquals(2.0, IsoMath.gridY(px, py, tw, th), 1e-9);
    }

    @Test
    void pickingExatoDentroDoLosangoEForaDaGrade() {
        double tw = 128;
        double th = 64;
        // Centro da celula (2,3)
        double cx = IsoMath.projectedX(2, 3, tw);
        double cy = IsoMath.projectedY(2, 3, th);
        assertEquals(new Sector(2, 3), IsoMath.pickCell(cx, cy, tw, th, 9));
        // Dentro do losango, perto do canto superior
        assertEquals(new Sector(2, 3), IsoMath.pickCell(cx, cy - 30, tw, th, 9));
        // Ponto vizinho no plano isometrico cai na celula (2,2), nao em (2,3)
        assertEquals(new Sector(2, 2), IsoMath.pickCell(cx + 60, cy - 30, tw, th, 9));
        // Fora da grade
        assertNull(IsoMath.pickCell(cx - 10000, cy, tw, th, 9));
        assertNull(IsoMath.pickCell(10000, 10000, tw, th, 9));
    }

    @Test
    void cameraProjetaInversaEHomeCentraliza() {
        Camera2D cam = new Camera2D();
        cam.setViewport(1200, 800);
        cam.home(9);
        double sx = cam.toScreen(4, 4).x;
        double sy = cam.toScreen(4, 4).y;
        assertEquals(600, sx, 1e-9);
        assertEquals(400, sy, 1e-9);
        var grid = cam.toGrid(sx, sy);
        assertEquals(4.0, grid.x, 1e-9);
        assertEquals(4.0, grid.y, 1e-9);
        assertEquals(new Sector(4, 4), cam.pick(sx, sy));
        assertNull(cam.pick(0, 0));
    }

    @Test
    void cameraPanEZoomMantemPontoSobCursor() {
        Camera2D cam = new Camera2D();
        cam.setViewport(1000, 700);
        cam.home(12);
        var before = cam.toGrid(500, 350);
        cam.zoomAt(500, 350, 1.5);
        var after = cam.toGrid(500, 350);
        assertEquals(before.x, after.x, 1e-9);
        assertEquals(before.y, after.y, 1e-9);
        assertTrue(cam.zoom() > 1.0);

        var centerBefore = cam.toScreen(0, 0);
        cam.pan(40, -20);
        var centerAfter = cam.toScreen(0, 0);
        assertEquals(centerBefore.x + 40, centerAfter.x, 1e-9);
        assertEquals(centerBefore.y - 20, centerAfter.y, 1e-9);

        // Limite de zoom
        cam.zoomAt(0, 0, 1000);
        assertEquals(Camera2D.MAX_ZOOM, cam.zoom(), 1e-9);
        cam.zoomAt(0, 0, 0.0001);
        assertEquals(Camera2D.MIN_ZOOM, cam.zoom(), 1e-9);
    }

    @Test
    void textosTraduzemMotivosERotulos() {
        assertNotNull(Textos.motivoRejeicao("PA_INSUFICIENTE", java.util.Map.of("details", "custa 3")));
        assertTrue(Textos.motivoRejeicao("PA_INSUFICIENTE", java.util.Map.of("details", "custa 3"))
                .contains("PA insuficiente"));
        assertTrue(Textos.motivoRejeicao("PA_INSUFICIENTE", java.util.Map.of("details", "custa 3")).contains("custa 3"));
        assertEquals("Jogador 1 · Corsários", Textos.jogador(0));
        assertEquals("Jogador 2 · Bucaneiros", Textos.jogador(1));
    }
}
