package com.dsg.corsarios.app.assets;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AtlasParserValidatorTest {

    /** JSON valido minimo: 1 frame de navio (Escuna corsaria, dir 0, idle) + 1 tile. */
    private static String validJson() {
        return """
                {
                  "frames": {
                    "ship_escuna_corsario_0_idle": {
                      "x": 0, "y": 0, "w": 64, "h": 64,
                      "pivot": { "x": 32, "y": 40 }
                    },
                    "tile_arquipelago_mar_profundo": {
                      "x": 0, "y": 64, "w": 64, "h": 32
                    }
                  },
                  "corsarios": {
                    "schemaVersion": "1.0",
                    "frames": {
                      "ship_escuna_corsario_0_idle": {
                        "logicalId": "ship/escuna/corsario/0/idle",
                        "anchor": { "x": 0.5, "y": 0.625 },
                        "facing": 0,
                        "padding": 16,
                        "sizeClass": "escuna"
                      },
                      "tile_arquipelago_mar_profundo": {
                        "logicalId": "tile/arquipelago/mar_profundo",
                        "anchor": { "x": 0.5, "y": 0.5 },
                        "padding": 0,
                        "sizeClass": "tile"
                      }
                    }
                  }
                }
                """;
    }

    private static JsonObject tree() {
        return JsonParser.parseString(validJson()).getAsJsonObject();
    }

    private static AssetValidationResult validateTree(JsonObject tree) {
        AtlasDocument doc = AtlasParser.parse(tree.toString());
        return AssetValidator.validate(doc);
    }

    private static AssetValidationResult validateTree(JsonObject tree, AssetValidator.Options options) {
        AtlasDocument doc = AtlasParser.parse(tree.toString());
        return AssetValidator.validate(doc, options);
    }

    private static JsonObject frames(JsonObject tree) {
        return tree.getAsJsonObject("frames");
    }

    private static JsonObject meta(JsonObject tree) {
        return tree.getAsJsonObject("corsarios").getAsJsonObject("frames");
    }

    private static JsonObject metaOf(JsonObject tree, String frameName) {
        return meta(tree).getAsJsonObject(frameName);
    }

    @Test
    void atlasValidoCarregaModeloEValidaSemErros() {
        AtlasDocument doc = AtlasParser.parse(validJson());
        assertTrue(doc.hasCorsariosBlock());
        assertEquals("1.0", doc.schemaVersion());
        assertEquals(2, doc.frames().size());
        assertEquals(2, doc.metaFrames().size());
        assertTrue(doc.parseIssues().isEmpty());

        AtlasFrame ship = doc.frame("ship_escuna_corsario_0_idle").orElseThrow();
        assertEquals(0, ship.x());
        assertEquals(0, ship.y());
        assertEquals(64, ship.w());
        assertEquals(64, ship.h());
        assertEquals(0, ship.rotationDegrees());
        assertEquals(32, ship.pivotX());
        assertEquals(40, ship.pivotY());
        assertTrue(ship.hasPivot());

        AtlasFrame tile = doc.frame("tile_arquipelago_mar_profundo").orElseThrow();
        assertFalse(tile.hasPivot());
        assertEquals(32, tile.packedHeight());

        AtlasMeta shipMeta = doc.meta("ship_escuna_corsario_0_idle").orElseThrow();
        assertEquals("ship/escuna/corsario/0/idle", shipMeta.logicalId());
        assertEquals(0.5, shipMeta.anchorX());
        assertEquals(0.625, shipMeta.anchorY());
        assertEquals(0, shipMeta.facing());
        assertEquals(16, shipMeta.padding());
        assertEquals("escuna", shipMeta.sizeClass());
        assertTrue(doc.entryByLogicalId("tile/arquipelago/mar_profundo").isPresent());

        AssetValidationResult result = AssetValidator.validate(doc);
        assertTrue(result.ok(), result::summary);
        assertTrue(result.errors().isEmpty());
        assertTrue(result.warnings().isEmpty(), result::summary);
    }

    @Test
    void detectaChaveDeFrameDuplicadaNoJson() {
        String json = """
                {
                  "frames": {
                    "ship_escuna_corsario_0_idle": { "x": 0, "y": 0, "w": 64, "h": 64, "pivot": { "x": 32, "y": 40 } },
                    "ship_escuna_corsario_0_idle": { "x": 0, "y": 0, "w": 64, "h": 64, "pivot": { "x": 32, "y": 40 } }
                  },
                  "corsarios": {
                    "schemaVersion": "1.0",
                    "frames": {
                      "ship_escuna_corsario_0_idle": {
                        "logicalId": "ship/escuna/corsario/0/idle",
                        "anchor": { "x": 0.5, "y": 0.625 }, "facing": 0, "padding": 16, "sizeClass": "escuna"
                      }
                    }
                  }
                }
                """;
        AtlasDocument doc = AtlasParser.parse(json);
        assertTrue(doc.parseIssues().stream().anyMatch(i -> i.code().equals("DUPLICATE_FRAME_NAME")));
        AssetValidationResult result = AssetValidator.validate(doc);
        assertFalse(result.ok());
        assertTrue(result.hasCode("DUPLICATE_FRAME_NAME"));
        assertTrue(result.errorsWithCode("DUPLICATE_FRAME_NAME").get(0).message().contains("ship_escuna_corsario_0_idle"));
    }

    @Test
    void detectaLogicalIdDuplicadoEntreFramesDiferentes() {
        JsonObject tree = tree();
        JsonObject f1 = frames(tree).getAsJsonObject("ship_escuna_corsario_0_idle");
        JsonObject m1 = metaOf(tree, "ship_escuna_corsario_0_idle");
        JsonObject newFrame = new JsonObject();
        newFrame.addProperty("x", 64);
        newFrame.addProperty("y", 0);
        newFrame.addProperty("w", 64);
        newFrame.addProperty("h", 64);
        frames(tree).add("ship_escuna_corsario_1_idle", newFrame);
        JsonObject newMeta = new JsonObject();
        newMeta.addProperty("logicalId", "ship/escuna/corsario/0/idle");
        newMeta.add("anchor", m1.get("anchor").deepCopy());
        newMeta.addProperty("facing", 1);
        newMeta.addProperty("padding", 16);
        newMeta.addProperty("sizeClass", "escuna");
        meta(tree).add("ship_escuna_corsario_1_idle", newMeta);
        // logicalId do frame 1 tambem errado em relacao ao canonical -> os dois erros aparecem
        AssetValidationResult result = validateTree(tree);
        assertFalse(result.ok());
        assertTrue(result.hasCode("DUPLICATE_LOGICAL_ID"), result::summary);
        assertTrue(result.errorsWithCode("DUPLICATE_LOGICAL_ID").get(0).frameName().equals("ship_escuna_corsario_1_idle"));
        assertTrue(result.hasCode("INVALID_LOGICAL_ID"), result::summary);
        assertNotNull(f1);
    }

    @Test
    void detectaFrameReferenciadoInexistenteEOrfao() {
        JsonObject tree = tree();
        frames(tree).remove("tile_arquipelago_mar_profundo");
        JsonObject orphan = new JsonObject();
        orphan.addProperty("x", 96);
        orphan.addProperty("y", 64);
        orphan.addProperty("w", 32);
        orphan.addProperty("h", 32);
        frames(tree).add("vfx_disparo_direto_0", orphan);
        AssetValidationResult result = validateTree(tree);
        assertFalse(result.ok());
        assertTrue(result.hasCode("MISSING_ATLAS_FRAME"), result::summary);
        assertEquals("tile_arquipelago_mar_profundo",
                result.errorsWithCode("MISSING_ATLAS_FRAME").get(0).frameName());
        assertTrue(result.hasCode("ORPHAN_FRAME"), result::summary);
        assertEquals("vfx_disparo_direto_0", result.errorsWithCode("ORPHAN_FRAME").get(0).frameName());
    }

    @Test
    void detectaPivotForaDoFrameEAnchorForaDeZeroUm() {
        JsonObject tree = tree();
        JsonObject shipFrame = frames(tree).getAsJsonObject("ship_escuna_corsario_0_idle");
        shipFrame.getAsJsonObject("pivot").addProperty("x", 65); // w=64
        metaOf(tree, "ship_escuna_corsario_0_idle").getAsJsonObject("anchor").addProperty("y", 1.2);
        AssetValidationResult result = validateTree(tree);
        assertFalse(result.ok());
        assertTrue(result.hasCode("PIVOT_OUT_OF_BOUNDS"), result::summary);
        assertTrue(result.hasCode("ANCHOR_OUT_OF_RANGE"), result::summary);
        // -1 tambem esta fora
        metaOf(tree, "tile_arquipelago_mar_profundo").getAsJsonObject("anchor").addProperty("x", -0.01);
        assertTrue(validateTree(tree).hasCode("ANCHOR_OUT_OF_RANGE"));
    }

    @Test
    void detectaPaddingInsuficienteAusenteEQueNaoCabeNoFrame() {
        JsonObject tree = tree();
        metaOf(tree, "ship_escuna_corsario_0_idle").addProperty("padding", 15);
        AssetValidationResult insuficiente = validateTree(tree);
        assertFalse(insuficiente.ok());
        assertTrue(insuficiente.hasCode("PADDING_INSUFFICIENT"), insuficiente::summary);
        assertTrue(insuficiente.errorsWithCode("PADDING_INSUFFICIENT").get(0).message().contains("16"));

        // padding configuravel para greybox: 8 passa a ser aceito com minimo 8
        AssetValidationResult custom = validateTree(tree,
                AssetValidator.Options.defaults().withShipMinPadding(8));
        assertTrue(custom.ok(), custom::summary);

        // ausente -> MISSING_PADDING
        JsonObject tree2 = tree();
        metaOf(tree2, "ship_escuna_corsario_0_idle").remove("padding");
        assertTrue(validateTree(tree2).hasCode("MISSING_PADDING"));

        // padding maior que metade do frame -> PADDING_EXCEEDS_FRAME
        JsonObject tree3 = tree();
        metaOf(tree3, "ship_escuna_corsario_0_idle").addProperty("padding", 32);
        AssetValidationResult excede = validateTree(tree3);
        assertFalse(excede.ok());
        assertTrue(excede.hasCode("PADDING_EXCEEDS_FRAME"), excede::summary);
    }

    @Test
    void loteDeNaviosExigeAsOitoDirecoesQuandoConfigurado() {
        AssetValidator.Options options = AssetValidator.Options.defaults()
                .requireShipBatch("escuna", "corsario", "idle");
        // JSON base so tem a direcao 0: faltam 1..7
        AssetValidationResult result = validateTree(tree(), options);
        assertFalse(result.ok());
        List<AssetIssue> missing = result.errorsWithCode("MISSING_DIRECTION");
        assertEquals(7, missing.size(), result::summary);
        assertTrue(missing.stream().anyMatch(i -> i.frameName().equals("ship_escuna_corsario_7_idle")));
        assertTrue(missing.stream().allMatch(i -> i.message().contains("escuna/corsario/idle")));

        // por padrao (sem lote configurado) o mesmo atlas nao e bloqueado
        assertTrue(validateTree(tree()).ok());

        // lote completo (8 direcoes) construido com os helpers -> ok
        JsonObject tree = tree();
        JsonObject baseFrame = frames(tree).getAsJsonObject("ship_escuna_corsario_0_idle");
        JsonObject baseMeta = metaOf(tree, "ship_escuna_corsario_0_idle");
        for (int dir = 1; dir < AssetIds.DIRECTION_COUNT; dir++) {
            String frame = AssetIds.shipFrameName("escuna", "corsario", dir, "idle");
            JsonObject f = baseFrame.deepCopy();
            f.addProperty("x", 64 * dir);
            frames(tree).add(frame, f);
            JsonObject m = baseMeta.deepCopy();
            m.addProperty("logicalId", AssetIds.shipLogicalId("escuna", "corsario", dir, "idle"));
            m.addProperty("facing", dir);
            meta(tree).add(frame, m);
        }
        AssetValidationResult full = validateTree(tree, options);
        assertTrue(full.ok(), full::summary);
        assertFalse(full.hasCode("MISSING_DIRECTION"));
    }

    @Test
    void nomesELogicalIdsInvalidosSaoReportados() {
        JsonObject tree = tree();
        // nome de frame fora da convencao (com hifen) + logicalId invalido
        frames(tree).add("ship_escuna-corsario_0_idle", frames(tree).get("ship_escuna_corsario_0_idle").deepCopy());
        meta(tree).add("ship_escuna-corsario_0_idle", metaOf(tree, "ship_escuna_corsario_0_idle").deepCopy());
        // logicalId errado em frame de nome valido
        metaOf(tree, "tile_arquipelago_mar_profundo").addProperty("logicalId", "tile/arquipelago/mar_profundo ");
        AssetValidationResult result = validateTree(tree);
        assertFalse(result.ok());
        assertTrue(result.hasCode("INVALID_FRAME_NAME"), result::summary);
        assertTrue(result.hasCode("INVALID_LOGICAL_ID"), result::summary);
        List<AssetIssue> bad = result.errorsWithCode("INVALID_LOGICAL_ID");
        assertTrue(bad.stream().anyMatch(i -> i.frameName().equals("tile_arquipelago_mar_profundo")
                && i.message().contains("tile/arquipelago/mar_profundo")));
        // frame de navio com direcao invalida no nome
        JsonObject tree2 = tree();
        frames(tree2).add("ship_escuna_corsario_8_idle",
                frames(tree2).get("ship_escuna_corsario_0_idle").deepCopy());
        meta(tree2).add("ship_escuna_corsario_8_idle",
                metaOf(tree2, "ship_escuna_corsario_0_idle").deepCopy());
        assertTrue(validateTree(tree2).hasCode("INVALID_FRAME_NAME"));
    }

    @Test
    void facingEPaddingInvalidosEmNavioSaoReportados() {
        JsonObject tree = tree();
        metaOf(tree, "ship_escuna_corsario_0_idle").addProperty("facing", 3);
        metaOf(tree, "ship_escuna_corsario_0_idle").addProperty("sizeClass", "Escuna");
        AssetValidationResult result = validateTree(tree);
        assertFalse(result.ok());
        assertTrue(result.hasCode("FACING_MISMATCH"), result::summary);
        assertTrue(result.hasCode("INVALID_SIZE_CLASS"), result::summary);

        JsonObject tree2 = tree();
        metaOf(tree2, "ship_escuna_corsario_0_idle").remove("facing");
        metaOf(tree2, "tile_arquipelago_mar_profundo").addProperty("facing", 9);
        AssetValidationResult r2 = validateTree(tree2);
        assertTrue(r2.hasCode("MISSING_FACING"), r2::summary);
        assertTrue(r2.hasCode("FACING_OUT_OF_RANGE"), r2::summary);

        // anchor e pivot divergentes -> aviso (nao bloqueia)
        JsonObject tree3 = tree();
        frames(tree3).getAsJsonObject("ship_escuna_corsario_0_idle").getAsJsonObject("pivot").addProperty("x", 20);
        AssetValidationResult r3 = validateTree(tree3);
        assertTrue(r3.ok(), r3::summary);
        assertTrue(r3.hasCode("ANCHOR_PIVOT_MISMATCH"));
        assertEquals(AssetIssue.Severity.WARNING, r3.issuesWithCode("ANCHOR_PIVOT_MISMATCH").get(0).severity());
    }

    @Test
    void blocoCorsariosSchemaVersaoEJsonMalformado() {
        JsonObject semBloco = tree();
        semBloco.remove("corsarios");
        AtlasDocument docSem = AtlasParser.parse(semBloco.toString());
        AssetValidationResult r = AssetValidator.validate(docSem);
        assertFalse(r.ok());
        assertTrue(r.hasCode("MISSING_CORSARIOS_BLOCK"), r::summary);
        // frames orfaos tambem sao reportados
        assertTrue(r.hasCode("ORPHAN_FRAME"));

        JsonObject semSchema = tree();
        semSchema.getAsJsonObject("corsarios").remove("schemaVersion");
        assertTrue(validateTree(semSchema).hasCode("MISSING_SCHEMA_VERSION"));

        JsonObject schemaErrado = tree();
        schemaErrado.getAsJsonObject("corsarios").addProperty("schemaVersion", "2.0");
        AssetValidationResult rSchema = validateTree(schemaErrado);
        assertTrue(rSchema.hasCode("UNSUPPORTED_SCHEMA_VERSION"), rSchema::summary);

        JsonObject semAnchor = tree();
        metaOf(semAnchor, "tile_arquipelago_mar_profundo").remove("anchor");
        assertTrue(validateTree(semAnchor).hasCode("MISSING_ANCHOR"));

        JsonObject semFramesMeta = tree();
        meta(semFramesMeta).remove("tile_arquipelago_mar_profundo");
        assertTrue(validateTree(semFramesMeta).hasCode("ORPHAN_FRAME"));

        // rect invalido em frames
        JsonObject rectInvalido = tree();
        frames(rectInvalido).getAsJsonObject("tile_arquipelago_mar_profundo").addProperty("w", 0);
        assertTrue(validateTree(rectInvalido).hasCode("INVALID_FRAME_RECT"));

        // JSON malformado -> AtlasFormatException com mensagem clara
        AtlasFormatException e1 = assertThrows(AtlasFormatException.class,
                () -> AtlasParser.parse("{\"frames\": {"));
        assertTrue(e1.getMessage().contains("malformado"), e1.getMessage());
        AtlasFormatException e2 = assertThrows(AtlasFormatException.class,
                () -> AtlasParser.parse("[]"));
        assertTrue(e2.getMessage().contains("objeto"), e2.getMessage());
        AtlasFormatException e3 = assertThrows(AtlasFormatException.class,
                () -> AtlasParser.parse("{\"frames\": [], \"corsarios\": {\"schemaVersion\":\"1.0\"}}"));
        assertTrue(e3.getMessage().contains("frames"), e3.getMessage());
        assertThrows(AtlasFormatException.class, () -> AtlasParser.parse(""));
        assertThrows(AtlasFormatException.class, () -> AtlasParser.parse("{'frames': {}}"));
        // frame sem campo obrigatorio x/y/w/h
        AtlasFormatException e4 = assertThrows(AtlasFormatException.class,
                () -> AtlasParser.parse("{\"frames\": {\"tile_a_b\": {\"x\":0,\"y\":0,\"w\":10}},\"corsarios\":{\"schemaVersion\":\"1.0\",\"frames\":{}}}"));
        assertTrue(e4.getMessage().contains("h"), e4.getMessage());
    }

    @Test
    void parserNaoFechaOReaderDoChamador() {
        final boolean[] closed = {false};
        java.io.StringReader tracking = new java.io.StringReader(validJson()) {
            @Override
            public void close() {
                closed[0] = true;
                super.close();
            }
        };
        AtlasDocument doc = AtlasParser.parse(tracking);
        assertNotNull(doc);
        assertFalse(closed[0], "AtlasParser.parse(Reader) nao deve fechar o Reader do chamador");
    }

    @Test
    void rotacaoAceitaBooleanENumericaEInvalidaFalha() {
        JsonObject tree = tree();
        frames(tree).getAsJsonObject("ship_escuna_corsario_0_idle").addProperty("rotate", true);
        AtlasFrame rotated = AtlasParser.parse(tree.toString()).frame("ship_escuna_corsario_0_idle").orElseThrow();
        assertEquals(90, rotated.rotationDegrees());
        assertTrue(rotated.rotated());
        assertEquals(64, rotated.packedWidth());
        assertEquals(64, rotated.packedHeight());

        JsonObject tree270 = tree();
        frames(tree270).getAsJsonObject("ship_escuna_corsario_0_idle").addProperty("rotate", 270);
        assertEquals(270, AtlasParser.parse(tree270.toString())
                .frame("ship_escuna_corsario_0_idle").orElseThrow().rotationDegrees());

        JsonObject treeBad = tree();
        frames(treeBad).getAsJsonObject("ship_escuna_corsario_0_idle").addProperty("rotate", 180);
        assertThrows(AtlasFormatException.class, () -> AtlasParser.parse(treeBad.toString()));
    }
}
