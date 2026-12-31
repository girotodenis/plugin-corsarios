package com.dsg.corsarios.testing;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.rules.AngleRules;
import com.dsg.corsarios.core.rules.AngleRules.AngleClass;
import com.dsg.corsarios.core.rules.DamageCalculator;
import com.dsg.corsarios.core.rules.DamageCalculator.DamageResult;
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
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Fixture reutilizavel dos vetores de dano F1 (Anexo A.1) usada tambem pela F1-P5/regressao.
 */
class DamageVectorsFixtureTest {

    private static final Sector TARGET = new Sector(5, 5);
    private static final Direction TARGET_FACING = Direction.N;

    @Test
    void fixtureDeVetoresDeDanoF1ConfereComRegrasEConfig() throws IOException {
        GameConfig config = TestSupport.requireDefaultConfig().config();
        JsonObject root = loadFixture();
        assertEquals("1.0", root.get("schemaVersion").getAsString());
        JsonArray vectors = root.getAsJsonArray("vectors");
        assertEquals(12, vectors.size(), "devem existir 12 vetores F1 no fixture");

        Set<String> ids = new HashSet<>();
        for (JsonElement el : vectors) {
            JsonObject v = el.getAsJsonObject();
            String id = v.get("id").getAsString();
            assertTrue(ids.add(id), "id duplicado no fixture: " + id);
            String weaponId = v.get("weapon").getAsString();
            GameConfig.WeaponSpec weapon = config.weapons().get(weaponId);
            assertNotNull(weapon, "arma do vetor " + id + " inexistente na config: " + weaponId);
            assertEquals(weapon.damage(), v.get("baseDamage").getAsInt(),
                    "dano-base do vetor " + id + " deve refletir a config");

            AngleClass requested = AngleClass.valueOf(v.get("angle").getAsString());
            Sector attacker = attackerFor(requested);
            // Classificacao real: armas de arco (Morteiro) forcam FRONTAL mesmo pedindo outro angulo.
            AngleClass effectiveAngle = AngleRules.classify(attacker, TARGET, TARGET_FACING, config, weaponId);
            boolean arcWeapon = weapon.ignoresAngle() || "ARC".equals(weapon.kind());
            assertEquals(arcWeapon ? AngleClass.FRONTAL : requested, effectiveAngle, "angulo efetivo " + id);

            DamageResult result = DamageCalculator.compute(
                    weapon.damage(), effectiveAngle, v.get("powder").getAsBoolean(),
                    v.get("evasion").getAsBoolean(), v.get("braceCharges").getAsInt(), config);
            assertEquals(v.get("expectedFinal").getAsInt(), result.finalDamage(), "dano final do vetor " + id);
            assertEquals(v.get("expectedBraceConsumed").getAsInt(), result.braceConsumed(),
                    "brace consumido do vetor " + id);
        }
    }

    private static JsonObject loadFixture() throws IOException {
        try (InputStream in = DamageVectorsFixtureTest.class.getClassLoader()
                .getResourceAsStream("fixtures/damage_vectors.json")) {
            assertNotNull(in, "fixtures/damage_vectors.json deve estar no classpath");
            return JsonParser.parseString(new String(in.readAllBytes(), StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    /** Posicao do atacante que produz o arco pedido contra alvo em (5,5) com proa N. */
    private static Sector attackerFor(AngleClass angle) {
        return switch (angle) {
            case FRONTAL -> new Sector(5, 3); // mesmo meridiano, a frente (delta 0)
            case LATERAL -> new Sector(7, 5); // a leste (delta +2)
            case POPA -> new Sector(5, 8);    // atras (delta -4)
        };
    }
}
