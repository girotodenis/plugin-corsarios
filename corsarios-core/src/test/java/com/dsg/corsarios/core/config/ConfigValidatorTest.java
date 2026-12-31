package com.dsg.corsarios.core.config;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigValidatorTest {

    private static String defaultConfigJson() throws IOException {
        try (InputStream in = ConfigValidatorTest.class.getClassLoader().getResourceAsStream("game_config.json")) {
            assertNotNull(in, "game_config.json deve estar no classpath");
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static JsonObject defaultJson() throws IOException {
        return JsonParser.parseString(defaultConfigJson()).getAsJsonObject();
    }

    private static ValidationResult validate(JsonObject obj) {
        return ConfigValidator.validate(obj.toString());
    }

    @Test
    void aceitaConfigRealVersionada() throws IOException {
        String json = defaultConfigJson();
        ValidationResult result = ConfigValidator.validate(json);
        assertTrue(result.ok(), () -> "config real deveria ser valida: " + result.errorSummary());
        assertEquals(64, result.configHash().length(), "configHash deve ser SHA-256 em hex");
        assertTrue(result.errors().isEmpty());
    }

    @Test
    void hashCanonicoIgnoraOrdemDeChavesEEspacos() throws IOException {
        String json = defaultConfigJson();
        JsonObject obj = defaultJson();
        JsonObject reversed = new JsonObject();
        String[] keys = obj.keySet().toArray(String[]::new);
        for (int i = keys.length - 1; i >= 0; i--) {
            reversed.add(keys[i], obj.get(keys[i]));
        }
        ValidationResult a = ConfigValidator.validate(json);
        ValidationResult b = ConfigValidator.validate(reversed.toString());
        assertTrue(b.ok(), b::errorSummary);
        assertEquals(a.configHash(), b.configHash());
    }

    @Test
    void decodificaTodasAsSecoesDoContratoV2() throws IOException {
        ConfigLoader.LoadResult r = ConfigLoader.loadDefault();
        assertTrue(r.ok(), () -> r.validation().errorSummary());
        GameConfig c = r.config();
        assertEquals("1.0", c.schemaVersion());
        assertEquals("1.2", c.gddVersion());
        assertEquals(4, c.ships().size());
        assertEquals(5, c.weapons().size());
        assertEquals(6, c.skills().size());
        assertEquals(4, c.missions().size());
        assertEquals(7, c.terrain().size());
        assertTrue(c.lighthouse().enabled());
        assertEquals(4, c.lighthouse().center().x());
        assertEquals(4, c.lighthouse().center().y());
        assertEquals("vigia_farol", c.lighthouse().effect());
        assertEquals("start_of_round_after_mission_spawn", c.lighthouse().evaluateAt());
        assertFalse(c.lighthouse().isMissionCard());
        assertTrue(c.lighthouse().excludesMissionSpawn());
        assertTrue(c.missions().containsKey("posto_de_vigia"));
        assertEquals(1, c.skills().get("reparo_emergencia").usesPerArena());
        assertTrue(c.skills().get("reparo_emergencia").resetOnNewArena());
        assertNotNull(c.readingAids());
        assertFalse(c.readingAids().threatMapDefaultOn());
        assertFalse(c.readingAids().threatMapPredictsMovement());
        assertTrue(c.readingAids().threatMapOnlyNotActivatedEnemies());
        assertTrue(c.readingAids().mesaAberta());
        assertTrue(c.readingAids().engagementPreview());
        assertEquals("morteiro", c.fire().triggers().get(0));
        assertEquals("canhao_longo", c.smoke().blocksOnly());
        assertEquals(1.25, c.combat().powderFactor());
    }

    @Test
    void rejeitaMissaoComIdAntigoPostoDeVigiaFarol() throws IOException {
        JsonObject obj = defaultJson();
        JsonObject missions = obj.getAsJsonObject("missions");
        missions.add("posto_de_vigia_farol", missions.remove("posto_de_vigia"));
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("posto_de_vigia_farol"), r.errorSummary());
        assertTrue(r.errorSummary().contains("posto_de_vigia"), r.errorSummary());
    }

    @Test
    void rejeitaMissaoForaDaListaCanonica() throws IOException {
        JsonObject obj = defaultJson();
        obj.getAsJsonObject("missions").add("missao_inventada",
                JsonParser.parseString("{\"name\":\"X\",\"type\":\"COMBAT\"}"));
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("missao_inventada"), r.errorSummary());
    }

    @Test
    void rejeitaLighthouseCenterDiferenteDe4x4() throws IOException {
        JsonObject obj = defaultJson();
        JsonObject center = new JsonObject();
        center.addProperty("x", 3);
        center.addProperty("y", 4);
        obj.getAsJsonObject("lighthouse").add("center", center);
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("lighthouse.center"), r.errorSummary());
        assertTrue(r.errorSummary().contains("(4,4)"), r.errorSummary());
    }

    @Test
    void rejeitaLighthouseComFormatoAntigoDeSector() throws IOException {
        JsonObject obj = defaultJson();
        JsonObject lh = obj.getAsJsonObject("lighthouse");
        JsonObject sector = new JsonObject();
        sector.addProperty("x", 4);
        sector.addProperty("y", 4);
        lh.add("sector", sector);
        lh.remove("center");
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("lighthouse.center"), r.errorSummary());
    }

    @Test
    void rejeitaFarolComoMissaoOuSemExclusaoDeSpawn() throws IOException {
        JsonObject obj = defaultJson();
        obj.getAsJsonObject("lighthouse").addProperty("isMissionCard", true);
        obj.getAsJsonObject("lighthouse").addProperty("excludesMissionSpawn", false);
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("isMissionCard"), r.errorSummary());
        assertTrue(r.errorSummary().contains("excludesMissionSpawn"), r.errorSummary());
    }

    @Test
    void rejeitaReadingAidsAusenteOuInvalido() throws IOException {
        JsonObject obj = defaultJson();
        obj.remove("readingAids");
        ValidationResult ausente = validate(obj);
        assertFalse(ausente.ok());
        assertTrue(ausente.errorSummary().contains("readingAids"), ausente.errorSummary());

        JsonObject obj2 = defaultJson();
        obj2.getAsJsonObject("readingAids").addProperty("threatMapDefaultOn", true);
        obj2.getAsJsonObject("readingAids").addProperty("threatMapPredictsMovement", true);
        obj2.getAsJsonObject("readingAids").addProperty("threatMapOnlyNotActivatedEnemies", false);
        ValidationResult invalido = validate(obj2);
        assertFalse(invalido.ok());
        assertTrue(invalido.errorSummary().contains("threatMapDefaultOn"), invalido.errorSummary());
        assertTrue(invalido.errorSummary().contains("threatMapPredictsMovement"), invalido.errorSummary());
        assertTrue(invalido.errorSummary().contains("threatMapOnlyNotActivatedEnemies"), invalido.errorSummary());
    }

    @Test
    void rejeitaFarolSemRevealsPositionsOuExecutedMoves() throws IOException {
        JsonObject obj = defaultJson();
        obj.getAsJsonObject("lighthouse").addProperty("revealsPositions", false);
        obj.getAsJsonObject("lighthouse").addProperty("revealsExecutedMoves", false);
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("lighthouse.revealsPositions"), r.errorSummary());
        assertTrue(r.errorSummary().contains("lighthouse.revealsExecutedMoves"), r.errorSummary());
    }

    @Test
    void rejeitaReparoComUsoResetOuCuraDivergentes() throws IOException {
        JsonObject obj = defaultJson();
        JsonObject reparo = obj.getAsJsonObject("skills").getAsJsonObject("reparo_emergencia");
        reparo.addProperty("usesPerArena", 2);
        reparo.addProperty("resetOnNewArena", false);
        reparo.addProperty("heal", 10);
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("skills.reparo_emergencia.usesPerArena"), r.errorSummary());
        assertTrue(r.errorSummary().contains("skills.reparo_emergencia.resetOnNewArena"), r.errorSummary());
        assertTrue(r.errorSummary().contains("skills.reparo_emergencia.heal"), r.errorSummary());
    }

    @Test
    void aceitaMesaAbertaEPréviaDeEngajamentoDesligadasComoPreferencia() throws IOException {
        JsonObject obj = defaultJson();
        obj.getAsJsonObject("readingAids").addProperty("mesaAberta", false);
        obj.getAsJsonObject("readingAids").addProperty("engagementPreview", false);
        ValidationResult r = validate(obj);
        assertTrue(r.ok(), () -> "mesaAberta/engagementPreview sao preferencias, nao invariantes: "
                + r.errorSummary());
    }

    @Test
    void rejeitaCustoVinculanteDivergente() throws IOException {
        JsonObject obj = defaultJson();
        obj.getAsJsonObject("ships").getAsJsonObject("escuna").addProperty("cost", 13);
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("ships.escuna.cost"), r.errorSummary());
    }

    @Test
    void rejeitaPaVinculanteDivergente() throws IOException {
        JsonObject obj = defaultJson();
        obj.getAsJsonObject("weapons").getAsJsonObject("morteiro").addProperty("apCost", 2);
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("weapons.morteiro.apCost"), r.errorSummary());
    }

    @Test
    void rejeitaReferenciaQuebradaEmBlocksOnly() throws IOException {
        JsonObject obj = defaultJson();
        obj.getAsJsonObject("skills").getAsJsonObject("cortina_fumaca").addProperty("blocksOnly", "arma_inexistente");
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("blocksOnly"), r.errorSummary());
    }

    @Test
    void rejeitaTriggerDeFogoComArmaInexistente() throws IOException {
        JsonObject obj = defaultJson();
        obj.getAsJsonObject("fire").add("triggers", JsonParser.parseString("[\"catapulta\"]"));
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("fire.triggers"), r.errorSummary());
    }

    @Test
    void rejeitaCampoAusenteComMensagemCaminho() throws IOException {
        JsonObject obj = defaultJson();
        obj.getAsJsonObject("board").remove("visionRadius");
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("board.visionRadius"), r.errorSummary());
    }

    @Test
    void rejeitaTipoErrado() throws IOException {
        JsonObject obj = defaultJson();
        obj.getAsJsonObject("board").addProperty("size", "nove");
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("board.size"), r.errorSummary());
    }

    @Test
    void rejeitaSchemaVersionNaoSuportada() throws IOException {
        JsonObject obj = defaultJson();
        obj.addProperty("schemaVersion", "2.0");
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("schemaVersion"), r.errorSummary());
    }

    @Test
    void rejeitaMissaoComTipoInvalido() throws IOException {
        JsonObject obj = defaultJson();
        obj.getAsJsonObject("missions").getAsJsonObject("polvora").addProperty("type", "UTIL");
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("missions.polvora.type"), r.errorSummary());
    }

    @Test
    void rejeitaGeometriaDeGradeInvalida() throws IOException {
        JsonObject obj = defaultJson();
        obj.getAsJsonObject("board").addProperty("size", 10);
        obj.getAsJsonObject("arena").addProperty("size", 11);
        obj.getAsJsonObject("fire").addProperty("aoe", 2);
        ValidationResult r = validate(obj);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("board.size"), r.errorSummary());
        assertTrue(r.errorSummary().contains("arena.size"), r.errorSummary());
        assertTrue(r.errorSummary().contains("fire.aoe"), r.errorSummary());
    }

    @Test
    void rejeitaJsonMalformadoEVazio() {
        assertFalse(ConfigValidator.validate("{ nao e json").ok());
        assertFalse(ConfigValidator.validate("").ok());
        assertFalse(ConfigValidator.validate("{}").ok());
        assertFalse(ConfigValidator.validate((String) null).ok());
    }
}
