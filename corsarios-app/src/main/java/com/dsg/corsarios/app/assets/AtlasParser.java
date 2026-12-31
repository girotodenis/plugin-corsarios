package com.dsg.corsarios.app.assets;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Parser puro (sem IO de arquivo) do atlas JSON: {@code frames} no formato libGDX TextureAtlas
 * + bloco {@code corsarios} ({@code schemaVersion} + {@code frames} com {@code logicalId},
 * {@code anchor}, {@code facing}, {@code padding}, {@code sizeClass}).
 *
 * <p>JSON malformado ou estrutura obrigatoria invalida lanca {@link AtlasFormatException} com
 * mensagem clara. Problemas semanticos/estruturais recuperaveis (chaves duplicadas, tipo errado
 * em campo opcional) viram {@link AssetIssue} em {@link AtlasDocument#parseIssues()} e sao
 * somados aos erros do {@link AssetValidator}.</p>
 */
public final class AtlasParser {

    /** Unica versao de schema suportada hoje pelo pipeline. */
    public static final String SUPPORTED_SCHEMA_VERSION = "1.0";

    private AtlasParser() {
    }

    /** Interpreta o JSON a partir de uma string. */
    public static AtlasDocument parse(String json) {
        if (json == null || json.isBlank()) {
            throw new AtlasFormatException("JSON de atlas ausente ou vazio");
        }
        return parse(new StringReader(json));
    }

    /**
     * Interpreta o JSON a partir de um Reader. O Reader do chamador e apenas consumido, NAO e
     * fechado por este metodo (quem abre o stream e responsavel por fecha-lo).
     */
    public static AtlasDocument parse(Reader source) {
        if (source == null) {
            throw new AtlasFormatException("Leitor de JSON de atlas nulo");
        }
        String json;
        try {
            StringBuilder sb = new StringBuilder();
            char[] buf = new char[4096];
            int n;
            while ((n = source.read(buf)) >= 0) {
                sb.append(buf, 0, n);
            }
            json = sb.toString();
        } catch (IOException e) {
            throw new AtlasFormatException("Falha ao ler JSON de atlas: " + e.getMessage(), e);
        }
        if (json.isBlank()) {
            throw new AtlasFormatException("JSON de atlas ausente ou vazio");
        }

        List<AssetIssue> issues = new ArrayList<>();
        scanDuplicateKeys(json, issues);
        JsonElement rootElement = parseStrict(json);
        if (!rootElement.isJsonObject()) {
            throw new AtlasFormatException("Raiz do atlas deve ser um objeto JSON");
        }
        JsonObject root = rootElement.getAsJsonObject();
        JsonElement framesElement = root.get("frames");
        if (framesElement == null || !framesElement.isJsonObject()) {
            throw new AtlasFormatException("Campo obrigatório 'frames' ausente ou não é um objeto");
        }
        Map<String, AtlasFrame> frames = parseFrames(framesElement.getAsJsonObject());

        String schemaVersion = null;
        boolean hasCorsarios = false;
        Map<String, AtlasMeta> metaFrames = new LinkedHashMap<>();
        JsonElement corsariosElement = root.get("corsarios");
        if (corsariosElement != null) {
            if (!corsariosElement.isJsonObject()) {
                throw new AtlasFormatException("Campo 'corsarios' deve ser um objeto JSON");
            }
            hasCorsarios = true;
            JsonObject corsarios = corsariosElement.getAsJsonObject();
            JsonElement sv = corsarios.get("schemaVersion");
            if (sv != null) {
                if (isString(sv)) {
                    schemaVersion = sv.getAsString();
                } else {
                    issues.add(AssetIssue.error("INVALID_SCHEMA_VERSION", "corsarios.schemaVersion",
                            "'corsarios.schemaVersion' deve ser string (ex.: \"1.0\")"));
                }
            }
            JsonElement metaElement = corsarios.get("frames");
            if (metaElement != null) {
                if (!metaElement.isJsonObject()) {
                    throw new AtlasFormatException("Campo 'corsarios.frames' deve ser um objeto JSON");
                }
                metaFrames = parseMetaFrames(metaElement.getAsJsonObject(), issues);
            }
        }
        return new AtlasDocument(schemaVersion, hasCorsarios, frames, metaFrames, issues);
    }

    // ------------------------------------------------------------------ parse estrito + duplicatas

    private static JsonElement parseStrict(String json) {
        try (JsonReader reader = new JsonReader(new StringReader(json))) {
            reader.setLenient(false);
            JsonElement element = readValue(reader);
            if (reader.peek() != JsonToken.END_DOCUMENT) {
                throw new AtlasFormatException("JSON de atlas malformado: conteúdo extra após o objeto raiz");
            }
            return element;
        } catch (AtlasFormatException e) {
            throw e;
        } catch (IOException | IllegalStateException | NumberFormatException e) {
            throw new AtlasFormatException("JSON de atlas malformado: " + cleanMessage(e.getMessage()), e);
        }
    }

    /** Le um valor JSON usando o JsonReader estrito (sem a leniencia do JsonParser). */
    private static JsonElement readValue(JsonReader reader) throws IOException {
        JsonToken token = reader.peek();
        return switch (token) {
            case BEGIN_OBJECT -> {
                reader.beginObject();
                JsonObject obj = new JsonObject();
                while (reader.hasNext()) {
                    String name = reader.nextName();
                    obj.add(name, readValue(reader));
                }
                reader.endObject();
                yield obj;
            }
            case BEGIN_ARRAY -> {
                reader.beginArray();
                JsonArray arr = new JsonArray();
                while (reader.hasNext()) {
                    arr.add(readValue(reader));
                }
                reader.endArray();
                yield arr;
            }
            case STRING -> new JsonPrimitive(reader.nextString());
            case NUMBER -> new JsonPrimitive(new BigDecimal(reader.nextString()));
            case BOOLEAN -> new JsonPrimitive(reader.nextBoolean());
            case NULL -> {
                reader.nextNull();
                yield JsonNull.INSTANCE;
            }
            default -> throw new IOException("token inesperado: " + token + " em " + reader.getPath());
        };
    }

    /**
     * Varredura leve com JsonReader para detectar chaves duplicadas (o parse em arvore do Gson
     * sobrescreve silenciosamente). Duplicatas em {@code frames} ou {@code corsarios.frames}
     * viram {@code DUPLICATE_FRAME_NAME}; em outros objetos, {@code DUPLICATE_FIELD}.
     */
    private static void scanDuplicateKeys(String json, List<AssetIssue> issues) {
        try (JsonReader reader = new JsonReader(new StringReader(json))) {
            reader.setLenient(false);
            scan(reader, "$", issues);
        } catch (IOException | IllegalStateException e) {
            // O parse estrito seguinte reportara o erro de sintaxe com mensagem padronizada.
        }
    }

    private static void scan(JsonReader reader, String path, List<AssetIssue> issues) throws IOException {
        JsonToken token = reader.peek();
        if (token == JsonToken.BEGIN_OBJECT) {
            reader.beginObject();
            Set<String> seen = new HashSet<>();
            while (reader.hasNext()) {
                String name = reader.nextName();
                String childPath = path + "." + name;
                if (!seen.add(name)) {
                    boolean framesBlock = "$.frames".equals(path) || "$.corsarios.frames".equals(path);
                    if (framesBlock) {
                        issues.add(AssetIssue.error("DUPLICATE_FRAME_NAME", name,
                                "Chave de frame duplicada em '" + path + "': " + name));
                    } else {
                        issues.add(AssetIssue.error("DUPLICATE_FIELD", name,
                                "Campo duplicado em '" + path + "': " + name));
                    }
                }
                scan(reader, childPath, issues);
            }
            reader.endObject();
        } else if (token == JsonToken.BEGIN_ARRAY) {
            reader.beginArray();
            int i = 0;
            while (reader.hasNext()) {
                scan(reader, path + "[" + i + "]", issues);
                i++;
            }
            reader.endArray();
        } else {
            reader.skipValue();
        }
    }

    // ------------------------------------------------------------------ frames fisicos

    private static Map<String, AtlasFrame> parseFrames(JsonObject framesObject) {
        Map<String, AtlasFrame> frames = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> e : framesObject.entrySet()) {
            String name = e.getKey();
            if (!e.getValue().isJsonObject()) {
                throw new AtlasFormatException("Frame '" + name + "' inválido: esperado objeto com x,y,w,h");
            }
            JsonObject obj = e.getValue().getAsJsonObject();
            String path = "frames." + name;
            int x = requireInt(obj, "x", path);
            int y = requireInt(obj, "y", path);
            int w = requireInt(obj, "w", path);
            int h = requireInt(obj, "h", path);
            int rotation = 0;
            JsonElement rotateElement = obj.get("rotate");
            if (rotateElement != null) {
                if (isBoolean(rotateElement)) {
                    rotation = rotateElement.getAsBoolean() ? 90 : 0;
                } else if (isIntegerNumber(rotateElement)) {
                    int degrees = rotateElement.getAsInt();
                    if (degrees == 0 || degrees == 90 || degrees == 270) {
                        rotation = degrees;
                    } else {
                        throw new AtlasFormatException("Frame '" + name + "': rotate deve ser 0, 90 ou 270 (recebido "
                                + degrees + ")");
                    }
                } else {
                    throw new AtlasFormatException("Frame '" + name + "': rotate deve ser booleano ou 90/270");
                }
            }
            Integer pivotX = null;
            Integer pivotY = null;
            JsonElement pivotElement = obj.get("pivot");
            if (pivotElement != null) {
                if (!pivotElement.isJsonObject()) {
                    throw new AtlasFormatException("Frame '" + name + "': pivot deve ser objeto {x,y}");
                }
                JsonObject pivot = pivotElement.getAsJsonObject();
                pivotX = requireInt(pivot, "x", path + ".pivot");
                pivotY = requireInt(pivot, "y", path + ".pivot");
            }
            frames.put(name, new AtlasFrame(name, x, y, w, h, rotation, pivotX, pivotY));
        }
        return frames;
    }

    // ------------------------------------------------------------------ metadados logicos

    private static Map<String, AtlasMeta> parseMetaFrames(JsonObject metaObject, List<AssetIssue> issues) {
        Map<String, AtlasMeta> out = new LinkedHashMap<>();
        for (Map.Entry<String, JsonElement> e : metaObject.entrySet()) {
            String frameName = e.getKey();
            if (!e.getValue().isJsonObject()) {
                throw new AtlasFormatException("Metadados de '" + frameName + "' inválidos: esperado objeto");
            }
            JsonObject obj = e.getValue().getAsJsonObject();
            String path = "corsarios.frames." + frameName;

            String logicalId = "";
            JsonElement logicalElement = obj.get("logicalId");
            if (logicalElement == null) {
                issues.add(AssetIssue.error("MISSING_LOGICAL_ID", frameName,
                        "Metadados sem 'logicalId'"));
            } else if (!isString(logicalElement)) {
                issues.add(AssetIssue.error("INVALID_LOGICAL_ID", frameName,
                        "'logicalId' deve ser string"));
            } else {
                logicalId = logicalElement.getAsString();
            }

            double anchorX = Double.NaN;
            double anchorY = Double.NaN;
            JsonElement anchorElement = obj.get("anchor");
            if (anchorElement != null) {
                if (!anchorElement.isJsonObject()) {
                    issues.add(AssetIssue.error("INVALID_ANCHOR", frameName,
                            "'anchor' deve ser objeto {x,y} com valores normalizados 0..1"));
                } else {
                    JsonObject anchor = anchorElement.getAsJsonObject();
                    Double ax = optionalNumber(anchor, "x", frameName, "INVALID_ANCHOR", issues);
                    Double ay = optionalNumber(anchor, "y", frameName, "INVALID_ANCHOR", issues);
                    if (ax == null || ay == null) {
                        // Se um dos componentes estava presente e era invalido, o issue ja foi emitido;
                        // se faltou, o validador reporta MISSING_ANCHOR (NaN).
                        if (ax != null) {
                            anchorX = ax;
                        }
                        if (ay != null) {
                            anchorY = ay;
                        }
                    } else {
                        anchorX = ax;
                        anchorY = ay;
                    }
                }
            }

            Integer facing = optionalInt(obj, "facing", frameName, "INVALID_FACING", issues);
            Integer padding = optionalInt(obj, "padding", frameName, "INVALID_PADDING", issues);

            String sizeClass = null;
            JsonElement sizeElement = obj.get("sizeClass");
            if (sizeElement != null) {
                if (isString(sizeElement)) {
                    sizeClass = sizeElement.getAsString();
                } else {
                    issues.add(AssetIssue.error("INVALID_SIZE_CLASS", frameName,
                            "'sizeClass' deve ser string snake_case"));
                }
            }
            out.put(frameName, new AtlasMeta(frameName, logicalId, anchorX, anchorY, facing, padding, sizeClass));
        }
        return out;
    }

    // ------------------------------------------------------------------ helpers

    private static int requireInt(JsonObject obj, String field, String path) {
        JsonElement e = obj.get(field);
        if (e == null || !e.isJsonPrimitive() || !((JsonPrimitive) e).isNumber()) {
            throw new AtlasFormatException("Campo numérico inteiro obrigatório ausente/inválido: " + path + "." + field);
        }
        try {
            return e.getAsBigDecimal().intValueExact();
        } catch (ArithmeticException | NumberFormatException ex) {
            throw new AtlasFormatException("Campo '" + path + "." + field + "' deve ser inteiro: " + e);
        }
    }

    private static Integer optionalInt(JsonObject obj, String field, String frameName, String code,
                                       List<AssetIssue> issues) {
        JsonElement e = obj.get(field);
        if (e == null || e.isJsonNull()) {
            return null;
        }
        if (isIntegerNumber(e)) {
            return e.getAsInt();
        }
        issues.add(AssetIssue.error(code, frameName, "'" + field + "' deve ser inteiro: " + e));
        return null;
    }

    private static Double optionalNumber(JsonObject obj, String field, String frameName, String code,
                                         List<AssetIssue> issues) {
        JsonElement e = obj.get(field);
        if (e == null || e.isJsonNull()) {
            return null;
        }
        if (e.isJsonPrimitive() && ((JsonPrimitive) e).isNumber()) {
            return e.getAsDouble();
        }
        issues.add(AssetIssue.error(code, frameName, "'anchor." + field + "' deve ser numérico: " + e));
        return null;
    }

    private static boolean isString(JsonElement e) {
        return e != null && e.isJsonPrimitive() && ((JsonPrimitive) e).isString();
    }

    private static boolean isBoolean(JsonElement e) {
        return e != null && e.isJsonPrimitive() && ((JsonPrimitive) e).isBoolean();
    }

    private static boolean isIntegerNumber(JsonElement e) {
        if (e == null || !e.isJsonPrimitive() || !((JsonPrimitive) e).isNumber()) {
            return false;
        }
        try {
            new BigDecimal(e.getAsString()).intValueExact();
            return true;
        } catch (ArithmeticException | NumberFormatException ex) {
            return false;
        }
    }

    private static String cleanMessage(String message) {
        if (message == null || message.isBlank()) {
            return "erro de sintaxe";
        }
        return message.replace('\n', ' ').trim();
    }
}
