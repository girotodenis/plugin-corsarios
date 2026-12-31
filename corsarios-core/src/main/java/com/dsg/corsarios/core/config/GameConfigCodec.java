package com.dsg.corsarios.core.config;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Decodificacao estrita de {@code game_config.json} para {@link GameConfig}.
 * Responsabilidades: parsear JSON, conferir forma (campos obrigatorios e tipos) e calcular o
 * {@code configHash} canonico. Regras semanticas ficam em {@link ConfigValidator}.
 */
public final class GameConfigCodec {

    private static final Gson GSON = new Gson();

    private GameConfigCodec() {
    }

    /**
     * @param config objeto tipado, ou {@code null} quando ha erro de JSON/forma
     * @param raw arvore JSON crua (para hash e diagnostico), ou {@code null} se o JSON nem parseou
     * @param errors erros de sintaxe/forma encontrados
     * @param configHash SHA-256 do JSON canonico, ou string vazia se nao houve parse
     */
    public record Decoded(GameConfig config, JsonObject raw, List<String> errors, String configHash) {
        public boolean ok() {
            return errors.isEmpty() && config != null;
        }
    }

    public static Decoded decode(String json) {
        List<String> errors = new ArrayList<>();
        if (json == null || json.isBlank()) {
            errors.add("JSON ausente ou vazio");
            return new Decoded(null, null, List.copyOf(errors), "");
        }
        JsonElement root;
        try {
            root = JsonParser.parseString(json);
        } catch (JsonParseException e) {
            errors.add("JSON invalido: " + e.getMessage());
            return new Decoded(null, null, List.copyOf(errors), "");
        }
        if (root == null || !root.isJsonObject()) {
            errors.add("Raiz do JSON deve ser um objeto");
            return new Decoded(null, null, List.copyOf(errors), "");
        }
        JsonObject obj = root.getAsJsonObject();
        String hash = sha256(canonicalJson(obj));

        checkSchema(obj, errors);
        if (!errors.isEmpty()) {
            return new Decoded(null, obj, List.copyOf(errors), hash);
        }
        GameConfig config = GSON.fromJson(obj, GameConfig.class);
        return new Decoded(config, obj, List.of(), hash);
    }

    private static void checkSchema(JsonObject root, List<String> errors) {
        JsonSchema.string(root, "schemaVersion", "config", errors);
        JsonSchema.string(root, "gddVersion", "config", errors);

        JsonObject board = JsonSchema.object(root, "board", "config", errors);
        for (String k : List.of("size", "visionRadius", "fogVisionRadius", "missionInitial", "missionMax",
                "engagementDeclareRadius", "engagementPullRadius")) {
            JsonSchema.integer(board, k, "board", errors);
        }

        JsonObject arena = JsonSchema.object(root, "arena", "config", errors);
        for (String k : List.of("size", "deployRows", "fogMaxWeaponRange")) {
            JsonSchema.integer(arena, k, "arena", errors);
        }

        JsonObject storm = JsonSchema.object(root, "storm", "config", errors);
        for (String k : List.of("startRound", "ringsPerRound", "damage")) {
            JsonSchema.integer(storm, k, "storm", errors);
        }
        JsonSchema.bool(storm, "ignoresArmorDefenseBrace", "storm", errors);

        JsonObject combat = JsonSchema.object(root, "combat", "config", errors);
        for (String k : List.of("bracePerCharge", "powderFactor", "coveFactor", "angleFrontal",
                "angleLateral", "angleRear")) {
            JsonSchema.number(combat, k, "combat", errors);
        }

        JsonObject ships = JsonSchema.object(root, "ships", "config", errors);
        if (ships != null) {
            for (Map.Entry<String, JsonElement> e : ships.entrySet()) {
                String path = "ships." + e.getKey();
                if (!e.getValue().isJsonObject()) {
                    errors.add(path + ": esperado objeto JSON");
                    continue;
                }
                JsonObject s = e.getValue().getAsJsonObject();
                JsonSchema.string(s, "name", path, errors);
                for (String k : List.of("cost", "apBase", "hull", "sail", "boardMove", "slotsWeapons",
                        "slotsSkills")) {
                    JsonSchema.integer(s, k, path, errors);
                }
            }
        }

        JsonObject weapons = JsonSchema.object(root, "weapons", "config", errors);
        if (weapons != null) {
            for (Map.Entry<String, JsonElement> e : weapons.entrySet()) {
                String path = "weapons." + e.getKey();
                if (!e.getValue().isJsonObject()) {
                    errors.add(path + ": esperado objeto JSON");
                    continue;
                }
                JsonObject w = e.getValue().getAsJsonObject();
                JsonSchema.string(w, "name", path, errors);
                JsonSchema.string(w, "kind", path, errors);
                for (String k : List.of("cost", "apCost", "range", "damage", "push", "overload", "aoe")) {
                    JsonSchema.integer(w, k, path, errors);
                }
                for (String k : List.of("requiresLoS", "blockedBySmoke", "ignoresArmor", "ignoresAngle")) {
                    JsonSchema.bool(w, k, path, errors);
                }
            }
        }

        JsonObject skills = JsonSchema.object(root, "skills", "config", errors);
        if (skills != null) {
            for (Map.Entry<String, JsonElement> e : skills.entrySet()) {
                String path = "skills." + e.getKey();
                if (!e.getValue().isJsonObject()) {
                    errors.add(path + ": esperado objeto JSON");
                    continue;
                }
                JsonObject s = e.getValue().getAsJsonObject();
                JsonSchema.string(s, "name", path, errors);
                JsonSchema.string(s, "type", path, errors);
                JsonSchema.integer(s, "cost", path, errors);
                JsonSchema.integer(s, "apCost", path, errors);
                for (String k : List.of("armor", "boardMoveBonus", "heal", "usesPerArena", "defense",
                        "usesPerTurn", "range", "aoe", "durationTurns", "maxActivePerShip")) {
                    JsonSchema.optionalInteger(s, k, path, errors);
                }
                JsonSchema.optionalBool(s, "resetOnNewArena", path, errors);
                JsonSchema.optionalString(s, "blocksOnly", path, errors);
                JsonSchema.optionalBool(s, "untilStartOfNextTurn", path, errors);
            }
        }

        JsonObject missions = JsonSchema.object(root, "missions", "config", errors);
        if (missions != null) {
            for (Map.Entry<String, JsonElement> e : missions.entrySet()) {
                String path = "missions." + e.getKey();
                if (!e.getValue().isJsonObject()) {
                    errors.add(path + ": esperado objeto JSON");
                    continue;
                }
                JsonObject m = e.getValue().getAsJsonObject();
                JsonSchema.string(m, "name", path, errors);
                JsonSchema.string(m, "type", path, errors);
                for (String k : List.of("apBonusFirstArenaTurn", "defense", "revealRounds")) {
                    JsonSchema.optionalInteger(m, k, path, errors);
                }
                for (String k : List.of("doesNotRaiseMoveCap", "startsNextRound", "consumedInArena")) {
                    JsonSchema.optionalBool(m, k, path, errors);
                }
                JsonSchema.optionalNumber(m, "weaponDamageFactor", path, errors);
            }
        }

        JsonObject lighthouse = JsonSchema.object(root, "lighthouse", "config", errors);
        if (lighthouse != null) {
            JsonSchema.bool(lighthouse, "enabled", "lighthouse", errors);
            JsonObject center = JsonSchema.object(lighthouse, "center", "lighthouse", errors);
            if (center != null) {
                JsonSchema.integer(center, "x", "lighthouse.center", errors);
                JsonSchema.integer(center, "y", "lighthouse.center", errors);
            }
            for (String k : List.of("effect", "evaluateAt", "duration")) {
                JsonSchema.string(lighthouse, k, "lighthouse", errors);
            }
            for (String k : List.of("requiresSoleOccupant", "blockedByStorm", "revealsPositions",
                    "revealsExecutedMoves", "isMissionCard", "excludesMissionSpawn")) {
                JsonSchema.bool(lighthouse, k, "lighthouse", errors);
            }
        }

        JsonObject terrain = JsonSchema.object(root, "terrain", "config", errors);
        if (terrain != null) {
            for (Map.Entry<String, JsonElement> e : terrain.entrySet()) {
                String path = "terrain." + e.getKey();
                if (!e.getValue().isJsonObject()) {
                    errors.add(path + ": esperado objeto JSON");
                    continue;
                }
                JsonObject t = e.getValue().getAsJsonObject();
                JsonSchema.optionalBool(t, "blocksLoS", path, errors);
                JsonSchema.optionalBool(t, "impassable", path, errors);
                JsonSchema.optionalNumber(t, "longWeaponDamageFactor", path, errors);
                for (String k : List.of("boardExtraMoveCost", "arenaMoveCost", "sailDamageOnEnter",
                        "boardVisionRadius", "arenaMaxWeaponRange", "boardBonusMove")) {
                    JsonSchema.optionalInteger(t, k, path, errors);
                }
            }
        }

        JsonObject fire = JsonSchema.object(root, "fire", "config", errors);
        if (fire != null) {
            for (String k : List.of("damage", "durationRounds", "aoe")) {
                JsonSchema.integer(fire, k, "fire", errors);
            }
            JsonSchema.stringArray(fire, "triggers", "fire", errors);
            JsonSchema.bool(fire, "maxOncePerRoundPerShip", "fire", errors);
        }

        JsonObject smoke = JsonSchema.object(root, "smoke", "config", errors);
        if (smoke != null) {
            for (String k : List.of("aoe", "durationTurns")) {
                JsonSchema.integer(smoke, k, "smoke", errors);
            }
            JsonSchema.string(smoke, "blocksOnly", "smoke", errors);
        }

        JsonObject readingAids = JsonSchema.object(root, "readingAids", "config", errors);
        if (readingAids != null) {
            for (String k : List.of("threatMapDefaultOn", "threatMapOnlyNotActivatedEnemies",
                    "threatMapPredictsMovement", "mesaAberta", "engagementPreview")) {
                JsonSchema.bool(readingAids, k, "readingAids", errors);
            }
        }
    }

    /**
     * JSON canonico: chaves ordenadas recursivamente, sem espacos. Usado para o configHash.
     */
    public static String canonicalJson(JsonElement el) {
        StringBuilder sb = new StringBuilder();
        writeCanonical(el, sb);
        return sb.toString();
    }

    private static void writeCanonical(JsonElement el, StringBuilder sb) {
        if (el == null || el.isJsonNull()) {
            sb.append("null");
        } else if (el.isJsonObject()) {
            TreeMap<String, JsonElement> sorted = new TreeMap<>();
            for (Map.Entry<String, JsonElement> e : el.getAsJsonObject().entrySet()) {
                sorted.put(e.getKey(), e.getValue());
            }
            sb.append('{');
            boolean first = true;
            for (Map.Entry<String, JsonElement> e : sorted.entrySet()) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append(new com.google.gson.JsonPrimitive(e.getKey()).toString());
                sb.append(':');
                writeCanonical(e.getValue(), sb);
            }
            sb.append('}');
        } else if (el.isJsonArray()) {
            JsonArray arr = el.getAsJsonArray();
            sb.append('[');
            for (int i = 0; i < arr.size(); i++) {
                if (i > 0) {
                    sb.append(',');
                }
                writeCanonical(arr.get(i), sb);
            }
            sb.append(']');
        } else {
            sb.append(el.toString());
        }
    }

    public static String sha256(String text) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(md.digest(text.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponivel na JVM", e);
        }
    }
}
