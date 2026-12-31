package com.dsg.corsarios.testing;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.rules.FleetValidator;
import com.dsg.corsarios.core.rules.FleetValidator.FleetValidationResult;
import com.dsg.corsarios.core.rules.FleetValidator.ShipSelection;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Fixture de regressao de frotas validas/invalidas (CA-F1-01) para a F1-P5.
 */
class FleetVectorsFixtureTest {

    @Test
    void vetoresDeFrotasValidasEInvalidasConferemComFleetValidator() throws IOException {
        GameConfig config = TestSupport.requireDefaultConfig().config();
        JsonObject root = loadFixture();
        assertEquals("1.0", root.get("schemaVersion").getAsString());
        JsonArray vectors = root.getAsJsonArray("vectors");
        assertTrue(vectors.size() >= 10, "devem existir vetores de frota suficientes para CA-F1-01");
        Set<String> ids = new HashSet<>();
        int validCount = 0;
        int invalidCount = 0;
        for (JsonElement el : vectors) {
            JsonObject v = el.getAsJsonObject();
            String id = v.get("id").getAsString();
            assertTrue(ids.add(id), "id duplicado no fixture: " + id);
            List<ShipSelection> fleet = new ArrayList<>();
            for (JsonElement shipEl : v.getAsJsonArray("ships")) {
                JsonObject s = shipEl.getAsJsonObject();
                fleet.add(new ShipSelection(
                        s.get("shipId").getAsString(),
                        toStringList(s.getAsJsonArray("weaponIds")),
                        toStringList(s.getAsJsonArray("skillIds"))));
            }
            boolean expectedOk = v.get("expectedOk").getAsBoolean();
            FleetValidationResult result = FleetValidator.validate(fleet, config);
            assertEquals(expectedOk, result.ok(), id + ": " + result.errorSummary());
            assertEquals(v.get("expectedTotalCost").getAsInt(), result.totalCost(), id + ": custo total");
            if (expectedOk) {
                validCount++;
                assertTrue(result.errors().isEmpty(), id + ": " + result.errorSummary());
            } else {
                invalidCount++;
                assertFalse(result.errors().isEmpty(), id + ": deve haver motivo legivel");
                String expectedError = v.get("expectedErrorContains").getAsString();
                assertTrue(result.errorSummary().contains(expectedError),
                        id + ": esperado '" + expectedError + "' em: " + result.errorSummary());
            }
        }
        assertTrue(validCount >= 3, "deve haver frotas validas no fixture");
        assertTrue(invalidCount >= 6, "deve haver frotas invalidas cobrindo CA-F1-01");
        // CA-F1-01: cobre explicitamente o limite exato 100 (5 Escunas) e os casos invalidos-chave.
        assertTrue(ids.containsAll(Set.of("F1-01", "F1-04", "F1-05", "F1-06", "F1-07", "F1-08", "F1-09")));
    }

    private static List<String> toStringList(JsonArray arr) {
        List<String> out = new ArrayList<>();
        for (JsonElement e : arr) {
            out.add(e.getAsString());
        }
        return List.copyOf(out);
    }

    private static JsonObject loadFixture() throws IOException {
        try (InputStream in = FleetVectorsFixtureTest.class.getClassLoader()
                .getResourceAsStream("fixtures/fleet_vectors.json")) {
            assertNotNull(in, "fixtures/fleet_vectors.json deve estar no classpath");
            return JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
}
