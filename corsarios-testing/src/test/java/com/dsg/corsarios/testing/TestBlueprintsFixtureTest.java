package com.dsg.corsarios.testing;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.rules.ArenaMovementRules;
import com.dsg.corsarios.core.rules.LineOfSight;
import com.dsg.corsarios.core.rules.RangeRules;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Fixture dos 3 blueprints de arena 12x12 de teste (F1-P5) usados para validar terreno,
 * LoS por ilha e recorte 3x3 do Morteiro sem depender do layout_01.
 */
class TestBlueprintsFixtureTest {

    private static final int SIZE = 12;
    private static final List<String> IDS = List.of("bp_teste_aberto", "bp_teste_corredor", "bp_teste_arquipelago");

    private static List<String> loadBlueprint(String id, GameConfig config) throws IOException {
        try (InputStream in = TestBlueprintsFixtureTest.class.getClassLoader()
                .getResourceAsStream("fixtures/blueprints/" + id + ".json")) {
            assertNotNull(in, "fixtures/blueprints/" + id + ".json deve estar no classpath");
            JsonObject root = JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8))
                    .getAsJsonObject();
            assertEquals(id, root.get("id").getAsString());
            assertFalse(root.get("fogDense").getAsBoolean(), "blueprints de teste sao F1 (sem neblina densa)");
            JsonArray arr = root.getAsJsonArray("cells");
            assertEquals(SIZE * SIZE, arr.size(), id + " deve ter 144 celulas");
            List<String> cells = new ArrayList<>(arr.size());
            for (JsonElement el : arr) {
                String terrain = el.getAsString();
                assertTrue(config.terrain().containsKey(terrain), id + ": terreno desconhecido " + terrain);
                assertTrue("open".equals(terrain) || "island".equals(terrain),
                        id + ": F1 usa somente open/island, encontrado " + terrain);
                cells.add(terrain);
            }
            return List.copyOf(cells);
        }
    }

    @Test
    void tresBlueprintsDeTesteTemGridValidoETerrenosDaConfig() throws IOException {
        GameConfig config = TestSupport.requireDefaultConfig().config();
        assertEquals(3, IDS.size());
        for (String id : IDS) {
            List<String> cells = loadBlueprint(id, config);
            assertEquals(SIZE * SIZE, cells.size());
        }
    }

    @Test
    void blueprintAbertoPermitePassagemELosLivre() throws IOException {
        GameConfig config = TestSupport.requireDefaultConfig().config();
        List<String> cells = loadBlueprint("bp_teste_aberto", config);
        assertTrue(cells.stream().allMatch("open"::equals));
        Predicate<Sector> passable = ArenaMovementRules.passable(cells, SIZE, config);
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                assertTrue(passable.test(new Sector(x, y)));
            }
        }
        LineOfSight.Result los = LineOfSight.between(new Sector(2, 2), new Sector(2, 7), SIZE, cells, config);
        assertTrue(los.visible(), "sem ilhas, Canhao Leve tem LoS livre");
        assertTrue(los.blockingCells().isEmpty());
    }

    @Test
    void blueprintCorredorBloqueiaLoSECaminhoNasIlhasMasTemPassagemNoGap() throws IOException {
        GameConfig config = TestSupport.requireDefaultConfig().config();
        List<String> cells = loadBlueprint("bp_teste_corredor", config);
        Predicate<Sector> passable = ArenaMovementRules.passable(cells, SIZE, config);
        // parede vertical em x=6 com passagem unica em (6,6)
        assertFalse(passable.test(new Sector(6, 0)));
        assertFalse(passable.test(new Sector(6, 5)));
        assertFalse(passable.test(new Sector(6, 11)));
        assertTrue(passable.test(new Sector(6, 6)), "gap do corredor e navegavel");

        LineOfSight.Result blocked = LineOfSight.between(new Sector(3, 5), new Sector(9, 5), SIZE, cells, config);
        assertFalse(blocked.visible(), "parede de ilha bloqueia tiro direto");
        assertEquals("island", blocked.blockedBy());
        assertEquals(List.of(new Sector(6, 5)), blocked.blockingCells());

        LineOfSight.Result throughGap = LineOfSight.between(new Sector(5, 6), new Sector(7, 6), SIZE, cells, config);
        assertTrue(throughGap.visible(), "linha pelo gap nao e bloqueada");
    }

    @Test
    void blueprintArquipelagoBloqueiaPorIlhasERecortaArea3x3NasBordas() throws IOException {
        GameConfig config = TestSupport.requireDefaultConfig().config();
        List<String> cells = loadBlueprint("bp_teste_arquipelago", config);
        Predicate<Sector> passable = ArenaMovementRules.passable(cells, SIZE, config);
        assertFalse(passable.test(new Sector(0, 0)));
        assertFalse(passable.test(new Sector(3, 3)));
        assertFalse(passable.test(new Sector(11, 11)));
        assertTrue(passable.test(new Sector(2, 2)));

        LineOfSight.Result blocked = LineOfSight.between(new Sector(2, 3), new Sector(5, 3), SIZE, cells, config);
        assertFalse(blocked.visible(), "aglomerado de ilhas bloqueia LoS");
        assertEquals("island", blocked.blockedBy());
        assertEquals(List.of(new Sector(3, 3), new Sector(4, 3)), blocked.blockingCells());

        LineOfSight.Result free = LineOfSight.between(new Sector(2, 2), new Sector(2, 5), SIZE, cells, config);
        assertTrue(free.visible(), "coluna livre entre ilhas mantem LoS");

        // Morteiro: 3x3 recortado pelas bordas da grade 12x12.
        List<Sector> corner = RangeRules.areaCells(new Sector(0, 0), 3, SIZE);
        assertEquals(4, corner.size());
        assertTrue(corner.containsAll(List.of(new Sector(0, 0), new Sector(0, 1),
                new Sector(1, 0), new Sector(1, 1))));
        List<Sector> farCorner = RangeRules.areaCells(new Sector(11, 11), 3, SIZE);
        assertEquals(4, farCorner.size());
        assertTrue(farCorner.containsAll(List.of(new Sector(10, 10), new Sector(10, 11),
                new Sector(11, 10), new Sector(11, 11))));
        assertEquals(9, RangeRules.areaCells(new Sector(6, 6), 3, SIZE).size());
    }
}
