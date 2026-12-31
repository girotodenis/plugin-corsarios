package com.dsg.corsarios.testing;

import com.google.gson.JsonObject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScenarioRunnerTest {

    @Test
    void cenariosF1S3EmbutidosVerdesDeterministicosEComHashGolden() {
        for (String resource : ScenarioRunner.BUILT_IN_SCENARIOS) {
            ScenarioRunner.ScenarioOutcome outcome = ScenarioRunner.runResource(resource);
            assertTrue(outcome.ok(), () -> outcome.id() + " falhou: " + outcome.failures());
            assertEquals(ScenarioRunner.RUNS, outcome.runs());
            assertEquals(64, outcome.finalHash().length());
            assertFalse(outcome.finalHash().equals("TBD"));
            assertTrue(outcome.failures().isEmpty());
        }
    }

    @Test
    void cenarioComHashDivergenteFalhaNoExpect() {
        JsonObject scenario = ScenarioRunner.loadResource(ScenarioRunner.BUILT_IN_SCENARIOS.get(0));
        scenario.getAsJsonObject("expect").addProperty("finalHash", "0".repeat(64));
        ScenarioRunner.ScenarioOutcome outcome = ScenarioRunner.run(scenario);
        assertFalse(outcome.ok());
        assertTrue(outcome.failures().stream().anyMatch(f -> f.contains("finalHash")), outcome.failures().toString());
    }

    @Test
    void cenarioComComandoInvalidoFalhaSemAllowRejections() {
        JsonObject scenario = ScenarioRunner.loadResource(ScenarioRunner.BUILT_IN_SCENARIOS.get(0));
        scenario.add("commands", com.google.gson.JsonParser.parseString(
                "[{\"type\":\"END_ACTIVATION\",\"payload\":{\"shipId\":\"nao_existe\"}}]"));
        scenario.add("frotas", com.google.gson.JsonParser.parseString("[[],[{\"shipId\":\"escuna\",\"weaponIds\":[\"canhao_leve\"],\"skillIds\":[]}]]"));
        scenario.getAsJsonObject("expect").addProperty("finalHash", "x");
        ScenarioRunner.ScenarioOutcome outcome = ScenarioRunner.run(scenario);
        assertFalse(outcome.ok());
        assertTrue(outcome.failures().stream().anyMatch(f -> f.contains("rejeitados")), outcome.failures().toString());
    }

    @Test
    void previewMatchesDeclarationExigeDeclaracaoNoCenario() {
        JsonObject scenario = ScenarioRunner.loadResource(ScenarioRunner.BUILT_IN_SCENARIOS.get(0));
        scenario.getAsJsonObject("expect").addProperty("previewMatchesDeclaration", true);
        ScenarioRunner.ScenarioOutcome outcome = ScenarioRunner.run(scenario);
        assertFalse(outcome.ok());
        assertTrue(outcome.failures().stream().anyMatch(f -> f.contains("DECLARE_ENGAGEMENT")),
                outcome.failures().toString());
    }

    @Test
    void execucaoUnicaDoCenarioDePreviewRegistraChecagemSemDivergencia() {
        ScenarioRunner.Execution execution = ScenarioRunner.execute(ScenarioRunner.loadResource(
                ScenarioRunner.SCENARIO_DIR + "engagement_preview_matches.json"));
        assertEquals(1, execution.previewChecks());
        assertTrue(execution.previewMismatches().isEmpty(), execution.previewMismatches().toString());
        assertTrue(execution.rejections().isEmpty(), execution.rejections().toString());
        assertEquals(0, execution.finalState().stats().engagements() - 1);
        assertEquals(1, execution.finalState().stats().engagements());
    }
}
