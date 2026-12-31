package com.dsg.corsarios.testing;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.rules.ArenaMovementRules;
import com.dsg.corsarios.core.rules.ArenaMovementRules.RotationResult;
import com.dsg.corsarios.core.rules.BoardMovementRules;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Fixture de regressao dos vetores de movimento/PA/giro (Anexo A.3 #21-24 e D4) para a F1-P5.
 */
class MovementVectorsFixtureTest {

    @Test
    void vetoresDeMovimentoTabuleiroArenaEGiroConferemComRegrasEConfig() throws IOException {
        GameConfig config = TestSupport.requireDefaultConfig().config();
        JsonObject root = loadFixture();
        assertEquals("1.0", root.get("schemaVersion").getAsString());
        Set<String> ids = new HashSet<>();

        JsonArray board = root.getAsJsonArray("board");
        assertTrue(board.size() >= 7, "devem existir vetores de tabuleiro (A.3-21/22)");
        for (JsonElement el : board) {
            JsonObject v = el.getAsJsonObject();
            String id = v.get("id").getAsString();
            assertTrue(ids.add(id), "id duplicado no fixture: " + id);
            String shipId = v.get("ship").getAsString();
            GameConfig.ShipSpec ship = config.ships().get(shipId);
            assertNotNull(ship, "casco inexistente na config: " + shipId);
            int budget = BoardMovementRules.moveBudget(ship, v.get("sail").getAsInt());
            assertEquals(v.get("expectedBudget").getAsInt(), budget, "orcamento de tabuleiro " + id);
            assertEquals(Math.min(ship.boardMove(), Math.max(0, v.get("sail").getAsInt())), budget,
                    "formula D6 (F1 sem recife/vento/Velas) " + id);
        }

        JsonArray arena = root.getAsJsonArray("arena");
        assertTrue(arena.size() >= 6, "devem existir vetores de arena (A.3-23/24)");
        for (JsonElement el : arena) {
            JsonObject v = el.getAsJsonObject();
            String id = v.get("id").getAsString();
            assertTrue(ids.add(id), "id duplicado no fixture: " + id);
            String shipId = v.get("ship").getAsString();
            GameConfig.ShipSpec ship = config.ships().get(shipId);
            assertNotNull(ship, "casco inexistente na config: " + shipId);
            int total = ArenaMovementRules.paTotal(ship, v.get("apBonus").getAsInt());
            int moveMax = ArenaMovementRules.paMoveMax(ship, v.get("sail").getAsInt(),
                    v.get("overload").getAsInt());
            assertEquals(v.get("expectedTotal").getAsInt(), total, "PA total " + id);
            assertEquals(v.get("expectedMoveMax").getAsInt(), moveMax, "PA movimento max " + id);
        }

        JsonArray rotation = root.getAsJsonArray("rotation");
        assertTrue(rotation.size() >= 6, "devem existir vetores de giro (D4)");
        for (JsonElement el : rotation) {
            JsonObject v = el.getAsJsonObject();
            String id = v.get("id").getAsString();
            assertTrue(ids.add(id), "id duplicado no fixture: " + id);
            RotationResult r = ArenaMovementRules.rotate(
                    Direction.valueOf(v.get("start").getAsString()),
                    v.get("delta90").getAsInt(),
                    v.get("alreadyUsedFree").getAsBoolean());
            assertEquals(v.get("expectedBow").getAsString(), r.newBow().name(), "proa final " + id);
            assertEquals(v.get("expectedPaCost").getAsInt(), r.paCost(), "custo em PA " + id);
            assertEquals(v.get("expectedFreeUsed").getAsBoolean(), r.freeRotationUsed(),
                    "giro gratis consumido " + id);
        }

        JsonArray f2Pending = root.getAsJsonArray("f2Pending");
        assertFalse(f2Pending.isEmpty(), "vetores adiados para F2 devem estar documentados no fixture");
    }

    private static JsonObject loadFixture() throws IOException {
        try (InputStream in = MovementVectorsFixtureTest.class.getClassLoader()
                .getResourceAsStream("fixtures/movement_vectors.json")) {
            assertNotNull(in, "fixtures/movement_vectors.json deve estar no classpath");
            return JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }
}
