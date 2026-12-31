package com.dsg.corsarios.core.config;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LayoutLoaderTest {

    private static String resource(String path) throws IOException {
        try (InputStream in = LayoutLoaderTest.class.getClassLoader().getResourceAsStream(path)) {
            assertNotNull(in, path + " deve estar no classpath");
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static GameConfig config() {
        return TestConfigs.load();
    }

    private static MapLayout layout() {
        LayoutLoader.LayoutLoadResult r =
                LayoutLoader.loadClasspath(ConfigLoader.LAYOUT_01_RESOURCE, config());
        assertTrue(r.ok(), () -> r.validation().errorSummary());
        return r.layout();
    }

    @Test
    void layout01VersionadoEValido() {
        MapLayout l = layout();
        assertEquals("layout_01", l.id());
        assertEquals(9, l.board().width());
        assertEquals(9, l.board().height());
        assertEquals(81, l.board().sectors().size());
        assertEquals(81, l.board().sectorBlueprint().size());
        assertEquals(10, l.arenaBlueprints().size());
        assertNotNull(l.board().lighthouseSector());
        assertEquals(4, l.board().lighthouseSector().x());
        assertEquals(4, l.board().lighthouseSector().y());
        assertEquals("bp_lighthouse", l.board().lighthouseSector().blueprint());
        assertEquals("bp_lighthouse", l.board().blueprintAt(4, 4));
        assertTrue(l.arenaBlueprints().containsKey("bp_lighthouse"));
        assertFalse(Boolean.TRUE.equals(config().terrain().get(l.board().sectorAt(4, 4)).impassable()));
        for (Map.Entry<String, MapLayout.ArenaBlueprint> e : l.arenaBlueprints().entrySet()) {
            assertEquals(144, e.getValue().cells().size(), "blueprint " + e.getKey());
        }
    }

    @Test
    void layout01UsaSomenteTerrenosDosEscopoF1OpenEIsland() {
        MapLayout l = layout();
        for (int i = 0; i < l.board().sectors().size(); i++) {
            String t = l.board().sectors().get(i);
            assertTrue(t.equals("open") || t.equals("island"),
                    "layout_01 nao pode adiantar terrenos de F2 (encontrado " + t + " no setor " + i + ")");
        }
        for (Map.Entry<String, MapLayout.ArenaBlueprint> e : l.arenaBlueprints().entrySet()) {
            assertFalse(e.getValue().fogDense(), "blueprint " + e.getKey() + " nao deve ter Neblina Densa na F1");
            for (String cell : e.getValue().cells()) {
                assertTrue(cell.equals("open") || cell.equals("island"),
                        "blueprint " + e.getKey() + " usa terreno fora da F1: " + cell);
            }
        }
        assertFalse(l.arenaBlueprints().containsKey("bp_enseada"));
        assertFalse(l.arenaBlueprints().containsKey("bp_recife"));
        assertFalse(l.arenaBlueprints().containsKey("bp_neblina"));
        // O blueprint do Farol nao pode ter ilha/obstaculo (setor e seus arredores sao navegaveis).
        assertTrue(l.arenaBlueprints().get("bp_lighthouse").cells().stream().allMatch("open"::equals),
                "bp_lighthouse deve ser todo navegavel (open)");
        // A config continua aceitando os terrenos de F2 para o futuro (nao removidos da config).
        GameConfig cfg = config();
        for (String terrainF2 : List.of("cove", "reef", "fog", "wind", "storm")) {
            assertTrue(cfg.terrain().containsKey(terrainF2), "config deve manter terreno " + terrainF2);
            assertFalse(l.board().sectors().contains(terrainF2) && !terrainF2.equals("storm"));
        }
    }

    @Test
    void roundTripDeSerializacaoPreservaLayout() {
        MapLayout original = layout();
        LayoutLoader.LayoutLoadResult r = LayoutLoader.loadJson(LayoutLoader.encode(original), config());
        assertTrue(r.ok(), () -> r.validation().errorSummary());
        assertEquals(original, r.layout());
    }

    @Test
    void rejeitaLighthouseSectorAusenteQuandoModuloHabilitado() {
        MapLayout l = layout();
        MapLayout.BoardLayout b = l.board();
        MapLayout broken = new MapLayout(l.id(), l.name(),
                new MapLayout.BoardLayout(b.width(), b.height(), b.wind(), b.sectors(), b.sectorBlueprint(), null),
                l.arenaBlueprints());
        LayoutLoader.LayoutLoadResult r = LayoutLoader.loadJson(LayoutLoader.encode(broken), config());
        assertFalse(r.ok());
        assertTrue(r.validation().errorSummary().contains("lighthouseSector"), r.validation().errorSummary());
    }

    @Test
    void rejeitaLighthouseSectorForaDoCentro() {
        MapLayout l = layout();
        MapLayout.BoardLayout b = l.board();
        MapLayout broken = new MapLayout(l.id(), l.name(),
                new MapLayout.BoardLayout(b.width(), b.height(), b.wind(), b.sectors(), b.sectorBlueprint(),
                        new MapLayout.LighthouseSector(3, 4, "bp_lighthouse")),
                l.arenaBlueprints());
        LayoutLoader.LayoutLoadResult r = LayoutLoader.loadJson(LayoutLoader.encode(broken), config());
        assertFalse(r.ok());
        assertTrue(r.validation().errorSummary().contains("centro fixo"), r.validation().errorSummary());
    }

    @Test
    void rejeitaFarolEmSetorIntransponivel() {
        MapLayout l = layout();
        MapLayout.BoardLayout b = l.board();
        List<String> sectors = new ArrayList<>(b.sectors());
        sectors.set(b.index(4, 4), "island");
        MapLayout broken = new MapLayout(l.id(), l.name(),
                new MapLayout.BoardLayout(b.width(), b.height(), b.wind(), sectors, b.sectorBlueprint(),
                        b.lighthouseSector()),
                l.arenaBlueprints());
        LayoutLoader.LayoutLoadResult r = LayoutLoader.loadJson(LayoutLoader.encode(broken), config());
        assertFalse(r.ok());
        assertTrue(r.validation().errorSummary().contains("navegavel"), r.validation().errorSummary());
    }

    @Test
    void rejeitaBlueprintProprioDoFarolInexistente() {
        MapLayout l = layout();
        MapLayout.BoardLayout b = l.board();
        MapLayout broken = new MapLayout(l.id(), l.name(),
                new MapLayout.BoardLayout(b.width(), b.height(), b.wind(), b.sectors(), b.sectorBlueprint(),
                        new MapLayout.LighthouseSector(4, 4, "bp_farol_inexistente")),
                l.arenaBlueprints());
        LayoutLoader.LayoutLoadResult r = LayoutLoader.loadJson(LayoutLoader.encode(broken), config());
        assertFalse(r.ok());
        assertTrue(r.validation().errorSummary().contains("bp_farol_inexistente"), r.validation().errorSummary());
    }

    @Test
    void rejeitaBlueprintExistenteSemSerOProprioDoFarol() {
        MapLayout l = layout();
        MapLayout.BoardLayout b = l.board();
        MapLayout broken = new MapLayout(l.id(), l.name(),
                new MapLayout.BoardLayout(b.width(), b.height(), b.wind(), b.sectors(), b.sectorBlueprint(),
                        new MapLayout.LighthouseSector(4, 4, "bp_01")),
                l.arenaBlueprints());
        LayoutLoader.LayoutLoadResult r = LayoutLoader.loadJson(LayoutLoader.encode(broken), config());
        assertFalse(r.ok());
        assertTrue(r.validation().errorSummary().contains("mesmo blueprint do setor"), r.validation().errorSummary());
    }

    @Test
    void rejeitaBlueprintInexistenteEmSetorNavegavel() {
        MapLayout l = layout();
        MapLayout.BoardLayout b = l.board();
        List<String> bp = new ArrayList<>(b.sectorBlueprint());
        bp.set(b.index(0, 0), "bp_inexistente");
        MapLayout broken = new MapLayout(l.id(), l.name(),
                new MapLayout.BoardLayout(b.width(), b.height(), b.wind(), b.sectors(), bp, b.lighthouseSector()),
                l.arenaBlueprints());
        LayoutLoader.LayoutLoadResult r = LayoutLoader.loadJson(LayoutLoader.encode(broken), config());
        assertFalse(r.ok());
        assertTrue(r.validation().errorSummary().contains("bp_inexistente"), r.validation().errorSummary());
    }

    @Test
    void rejeitaBlueprintComCelulasFaltando() {
        MapLayout l = layout();
        Map<String, MapLayout.ArenaBlueprint> bps = new LinkedHashMap<>(l.arenaBlueprints());
        MapLayout.ArenaBlueprint bp = bps.get("bp_01");
        bps.put("bp_01", new MapLayout.ArenaBlueprint(bp.fogDense(), bp.cells().subList(0, 100)));
        MapLayout broken = new MapLayout(l.id(), l.name(), l.board(), bps);
        LayoutLoader.LayoutLoadResult r = LayoutLoader.loadJson(LayoutLoader.encode(broken), config());
        assertFalse(r.ok());
        assertTrue(r.validation().errorSummary().contains("bp_01.cells"), r.validation().errorSummary());
    }

    @Test
    void rejeitaForaDaFaixaDe8a12Blueprints() {
        MapLayout l = layout();
        Map<String, MapLayout.ArenaBlueprint> bps = new LinkedHashMap<>(l.arenaBlueprints());
        // remove um blueprint nao referenciado? todos sao referenciados; remove e quebra referencia tambem,
        // mas a contagem (9) ainda esta na faixa. Remove ate sobrar 7.
        bps.remove("bp_01");
        for (int i = 0; i < 2; i++) {
            bps.remove(bps.keySet().iterator().next());
        }
        MapLayout broken = new MapLayout(l.id(), l.name(), l.board(), bps);
        LayoutLoader.LayoutLoadResult r = LayoutLoader.loadJson(LayoutLoader.encode(broken), config());
        assertFalse(r.ok());
        assertTrue(r.validation().errorSummary().contains("entre 8 e 12"), r.validation().errorSummary());
    }

    @Test
    void validadorRejeitaSetorDeNeblinaHerdandoBlueprintSemFogDense() {
        // Teste sintetico do LayoutLoader (o layout_01 da F1 nao usa 'fog'): troca um setor
        // aberto por 'fog' mantendo um blueprint sem fogDense -> deve ser rejeitado.
        MapLayout l = layout();
        MapLayout.BoardLayout b = l.board();
        List<String> sectors = new ArrayList<>(b.sectors());
        int openIdx = -1;
        for (int i = 0; i < sectors.size(); i++) {
            if ("open".equals(sectors.get(i)) && i != b.index(4, 4)) {
                openIdx = i;
                break;
            }
        }
        assertTrue(openIdx >= 0);
        sectors.set(openIdx, "fog");
        List<String> bp = new ArrayList<>(b.sectorBlueprint());
        bp.set(openIdx, "bp_01"); // bp_01 tem fogDense=false
        MapLayout synthetic = new MapLayout(l.id(), l.name(),
                new MapLayout.BoardLayout(b.width(), b.height(), b.wind(), sectors, bp, b.lighthouseSector()),
                l.arenaBlueprints());
        LayoutLoader.LayoutLoadResult r = LayoutLoader.loadJson(LayoutLoader.encode(synthetic), config());
        assertFalse(r.ok());
        assertTrue(r.validation().errorSummary().contains("fogDense"), r.validation().errorSummary());
    }

    @Test
    void validadorRejeitaGridComTamanhoErrado() throws IOException {
        String json = resource(ConfigLoader.LAYOUT_01_RESOURCE);
        JsonObject obj = JsonParser.parseString(json).getAsJsonObject();
        obj.getAsJsonObject("board").addProperty("width", 8);
        LayoutLoader.LayoutLoadResult r = LayoutLoader.loadJson(obj.toString(), config());
        assertFalse(r.ok());
        assertTrue(r.validation().errorSummary().contains("board deve ser 9x9"), r.validation().errorSummary());
    }

    @Test
    void recursoDeLayoutAusenteRetornaErroLegivel() {
        LayoutLoader.LayoutLoadResult r = LayoutLoader.loadClasspath("maps/nao_existe.json", config());
        assertFalse(r.ok());
        assertTrue(r.validation().errorSummary().contains("nao_existe.json"), r.validation().errorSummary());
    }
}
