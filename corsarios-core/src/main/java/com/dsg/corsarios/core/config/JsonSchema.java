package com.dsg.corsarios.core.config;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Checagem estrita de presenca/tipo sobre a arvore JSON crua.
 * O Gson silenciosamente preenche primitivos ausentes com 0/false; por isso o schema e conferido
 * antes de qualquer mapeamento para records.
 */
final class JsonSchema {

    private JsonSchema() {
    }

    static JsonObject object(JsonObject parent, String key, String path, List<String> errors) {
        JsonElement el = parent == null ? null : parent.get(key);
        if (el == null || el.isJsonNull()) {
            errors.add(path + "." + key + ": campo obrigatorio ausente");
            return null;
        }
        if (!el.isJsonObject()) {
            errors.add(path + "." + key + ": esperado objeto JSON");
            return null;
        }
        return el.getAsJsonObject();
    }

    static String string(JsonObject parent, String key, String path, List<String> errors) {
        JsonElement el = parent == null ? null : parent.get(key);
        if (el == null || el.isJsonNull()) {
            errors.add(path + "." + key + ": campo obrigatorio ausente");
            return null;
        }
        if (!el.isJsonPrimitive() || !el.getAsJsonPrimitive().isString()) {
            errors.add(path + "." + key + ": esperado texto");
            return null;
        }
        return el.getAsString();
    }

    static Integer integer(JsonObject parent, String key, String path, List<String> errors) {
        JsonElement el = parent == null ? null : parent.get(key);
        if (el == null || el.isJsonNull()) {
            errors.add(path + "." + key + ": campo obrigatorio ausente");
            return null;
        }
        Integer v = asInteger(el);
        if (v == null) {
            errors.add(path + "." + key + ": esperado numero inteiro");
        }
        return v;
    }

    static Integer optionalInteger(JsonObject parent, String key, String path, List<String> errors) {
        JsonElement el = parent == null ? null : parent.get(key);
        if (el == null || el.isJsonNull()) {
            return null;
        }
        Integer v = asInteger(el);
        if (v == null) {
            errors.add(path + "." + key + ": esperado numero inteiro");
        }
        return v;
    }

    static Double number(JsonObject parent, String key, String path, List<String> errors) {
        JsonElement el = parent == null ? null : parent.get(key);
        if (el == null || el.isJsonNull()) {
            errors.add(path + "." + key + ": campo obrigatorio ausente");
            return null;
        }
        Double v = asDouble(el);
        if (v == null) {
            errors.add(path + "." + key + ": esperado numero");
        }
        return v;
    }

    static Double optionalNumber(JsonObject parent, String key, String path, List<String> errors) {
        JsonElement el = parent == null ? null : parent.get(key);
        if (el == null || el.isJsonNull()) {
            return null;
        }
        Double v = asDouble(el);
        if (v == null) {
            errors.add(path + "." + key + ": esperado numero");
        }
        return v;
    }

    static Boolean bool(JsonObject parent, String key, String path, List<String> errors) {
        JsonElement el = parent == null ? null : parent.get(key);
        if (el == null || el.isJsonNull()) {
            errors.add(path + "." + key + ": campo obrigatorio ausente");
            return null;
        }
        if (!el.isJsonPrimitive() || !el.getAsJsonPrimitive().isBoolean()) {
            errors.add(path + "." + key + ": esperado booleano");
            return null;
        }
        return el.getAsBoolean();
    }

    static Boolean optionalBool(JsonObject parent, String key, String path, List<String> errors) {
        JsonElement el = parent == null ? null : parent.get(key);
        if (el == null || el.isJsonNull()) {
            return null;
        }
        if (!el.isJsonPrimitive() || !el.getAsJsonPrimitive().isBoolean()) {
            errors.add(path + "." + key + ": esperado booleano");
            return null;
        }
        return el.getAsBoolean();
    }

    static String optionalString(JsonObject parent, String key, String path, List<String> errors) {
        JsonElement el = parent == null ? null : parent.get(key);
        if (el == null || el.isJsonNull()) {
            return null;
        }
        if (!el.isJsonPrimitive() || !el.getAsJsonPrimitive().isString()) {
            errors.add(path + "." + key + ": esperado texto");
            return null;
        }
        return el.getAsString();
    }

    static List<String> stringArray(JsonObject parent, String key, String path, List<String> errors) {
        JsonElement el = parent == null ? null : parent.get(key);
        if (el == null || el.isJsonNull()) {
            errors.add(path + "." + key + ": campo obrigatorio ausente");
            return null;
        }
        if (!el.isJsonArray()) {
            errors.add(path + "." + key + ": esperado lista de textos");
            return null;
        }
        JsonArray arr = el.getAsJsonArray();
        List<String> out = new ArrayList<>(arr.size());
        for (int i = 0; i < arr.size(); i++) {
            JsonElement item = arr.get(i);
            if (item == null || !item.isJsonPrimitive() || !item.getAsJsonPrimitive().isString()) {
                errors.add(path + "." + key + "[" + i + "]: esperado texto");
                return null;
            }
            out.add(item.getAsString());
        }
        return out;
    }

    private static Integer asInteger(JsonElement el) {
        if (!el.isJsonPrimitive()) {
            return null;
        }
        JsonPrimitive p = el.getAsJsonPrimitive();
        if (!p.isNumber()) {
            return null;
        }
        try {
            BigDecimal bd = p.getAsBigDecimal();
            int v = bd.intValueExact();
            return v;
        } catch (ArithmeticException | NumberFormatException e) {
            return null;
        }
    }

    private static Double asDouble(JsonElement el) {
        if (!el.isJsonPrimitive()) {
            return null;
        }
        JsonPrimitive p = el.getAsJsonPrimitive();
        if (!p.isNumber()) {
            return null;
        }
        try {
            double v = p.getAsDouble();
            return Double.isFinite(v) ? v : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
