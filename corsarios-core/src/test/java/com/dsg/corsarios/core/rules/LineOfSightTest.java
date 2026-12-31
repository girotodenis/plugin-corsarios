package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.TestConfigs;
import com.dsg.corsarios.core.model.Sector;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LineOfSightTest {

    private static final GameConfig CONFIG = TestConfigs.load();
    private static final int SIZE = 12;

    private static List<String> grid(String... islands) {
        List<String> cells = new ArrayList<>(Arrays.asList(new String[SIZE * SIZE]));
        java.util.Collections.fill(cells, "open");
        for (String p : islands) {
            String[] xy = p.split(",");
            int x = Integer.parseInt(xy[0]);
            int y = Integer.parseInt(xy[1]);
            cells.set(y * SIZE + x, "island");
        }
        return cells;
    }

    private static LineOfSight.Result between(Sector o, Sector t, List<String> cells) {
        return LineOfSight.between(o, t, SIZE, cells, CONFIG);
    }

    @Test
    void linhaRetaLivreAteAlcanceMaximo() {
        LineOfSight.Result r = between(new Sector(0, 2), new Sector(4, 2), grid());
        assertTrue(r.visible());
        assertNull(r.blockedBy());
        assertTrue(r.blockingCells().isEmpty());
        assertEquals(List.of(new Sector(0, 2), new Sector(1, 2), new Sector(2, 2), new Sector(3, 2),
                new Sector(4, 2)), LineOfSight.supercoverCells(new Sector(0, 2), new Sector(4, 2)));
    }

    @Test
    void ilhaEmQualquerCelulaAtravessadaBloqueia() {
        LineOfSight.Result r = between(new Sector(0, 2), new Sector(4, 2), grid("2,2"));
        assertFalse(r.visible());
        assertEquals("island", r.blockedBy());
        assertEquals(List.of(new Sector(2, 2)), r.blockingCells());
        assertFalse(LineOfSight.hasLineOfSight(new Sector(0, 2), new Sector(4, 2), SIZE,
                c -> grid("2,2").get(c.y() * SIZE + c.x()), CONFIG));
    }

    @Test
    void multiplasIlhasSaoListadasEmOrdemDeTravessia() {
        LineOfSight.Result r = between(new Sector(0, 0), new Sector(5, 0), grid("1,0", "3,0"));
        assertFalse(r.visible());
        assertEquals("island", r.blockedBy());
        assertEquals(List.of(new Sector(1, 0), new Sector(3, 0)), r.blockingCells());
    }

    @Test
    void origemEDestinoNuncaBloqueiam() {
        // Mesmo que os terrenos da origem e do destino sejam ilha, apenas intermediarios contam.
        LineOfSight.Result r = between(new Sector(0, 0), new Sector(2, 0), grid("0,0", "2,0"));
        assertTrue(r.visible());
        assertTrue(r.blockingCells().isEmpty());
    }

    @Test
    void empateDeQuinaBloqueiaComQualquerCelulaLateral() {
        // Diagonal (0,0) -> (2,2): no primeiro passo o segmento cruza o canto entre (1,0) e (0,1).
        LineOfSight.Result blockedByX = between(new Sector(0, 0), new Sector(2, 2), grid("1,0"));
        assertFalse(blockedByX.visible(), "celula lateral (1,0) no canto deve bloquear");
        assertEquals(List.of(new Sector(1, 0)), blockedByX.blockingCells());

        LineOfSight.Result blockedByY = between(new Sector(0, 0), new Sector(2, 2), grid("0,1"));
        assertFalse(blockedByY.visible(), "celula lateral (0,1) no canto deve bloquear");
        assertEquals(List.of(new Sector(0, 1)), blockedByY.blockingCells());

        // Diagonal intermediaria (1,1) tambem bloqueia.
        LineOfSight.Result blockedCenter = between(new Sector(0, 0), new Sector(2, 2), grid("1,1"));
        assertFalse(blockedCenter.visible());
        assertEquals(List.of(new Sector(1, 1)), blockedCenter.blockingCells());

        // Sem ilhas nas laterais/centro, a diagonal e visivel.
        assertTrue(between(new Sector(0, 0), new Sector(2, 2), grid("11,11")).visible());
    }

    @Test
    void supercoverDiagonalIncluiCelulasLateraisDoCanto() {
        List<Sector> cells = LineOfSight.supercoverCells(new Sector(0, 0), new Sector(1, 1));
        assertEquals(List.of(new Sector(0, 0), new Sector(1, 0), new Sector(0, 1), new Sector(1, 1)), cells);

        List<Sector> twoDiag = LineOfSight.supercoverCells(new Sector(0, 0), new Sector(2, 2));
        assertEquals(List.of(
                new Sector(0, 0),
                new Sector(1, 0), new Sector(0, 1), new Sector(1, 1),
                new Sector(2, 1), new Sector(1, 2), new Sector(2, 2)), twoDiag);
    }

    @Test
    void deslocamentoCavaloEmX3Y1PassaPorQuinaETemSupercoverExato() {
        // (0,0)->(3,1): o segmento cruza exatamente o canto entre (1,0),(2,0),(1,1),(2,1).
        List<Sector> cells = LineOfSight.supercoverCells(new Sector(0, 0), new Sector(3, 1));
        assertEquals(List.of(
                new Sector(0, 0), new Sector(1, 0),
                new Sector(2, 0), new Sector(1, 1), new Sector(2, 1),
                new Sector(3, 1)), cells);

        assertFalse(between(new Sector(0, 0), new Sector(3, 1), grid("1,1")).visible());
        assertFalse(between(new Sector(0, 0), new Sector(3, 1), grid("2,0")).visible());
        assertFalse(between(new Sector(0, 0), new Sector(3, 1), grid("2,1")).visible());
        assertTrue(between(new Sector(0, 0), new Sector(3, 1), grid("5,5")).visible());
    }

    @Test
    void terrenoNaoBloqueanteDaConfigNaoBloqueia() {
        // 'cove' (F2) nao tem blocksLoS=true na config; apenas ilha/rochedo bloqueia na F1.
        List<String> cells = grid();
        cells.set(2 * SIZE + 2, "cove");
        assertTrue(between(new Sector(0, 2), new Sector(4, 2), cells).visible());
        assertFalse(LineOfSight.isBlockingTerrain("cove", CONFIG));
        assertTrue(LineOfSight.isBlockingTerrain("island", CONFIG));
        assertFalse(LineOfSight.isBlockingTerrain("open", CONFIG));
    }

    @Test
    void origemIgualAoDestinoEVisivel() {
        LineOfSight.Result r = between(new Sector(3, 3), new Sector(3, 3), grid("3,3"));
        assertTrue(r.visible());
        assertEquals(List.of(new Sector(3, 3)), LineOfSight.supercoverCells(new Sector(3, 3), new Sector(3, 3)));
    }

    @Test
    void coordenadasForaDaGradeOuGradeInvalidaFalham() {
        assertThrows(IllegalArgumentException.class,
                () -> between(new Sector(-1, 0), new Sector(2, 0), grid()));
        assertThrows(IllegalArgumentException.class,
                () -> between(new Sector(0, 0), new Sector(SIZE, 0), grid()));
        assertThrows(IllegalArgumentException.class,
                () -> LineOfSight.between(new Sector(0, 0), new Sector(1, 0), SIZE,
                        List.of("open"), CONFIG));
    }
}
