package com.dsg.corsarios.core.config;

import com.dsg.corsarios.core.model.Sector;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Carrega e valida {@code maps/layout_XX.json} (contrato 05 / PLANO v2 §1.7).
 * Regras: 9x9 setores, 8–12 arenaBlueprints 12x12 com terrenos da config, heranca
 * {@code sectorBlueprint}, e exatamente 1 {@code lighthouseSector} no centro fixo (4,4)
 * navegavel com blueprint proprio quando o modulo do Farol esta habilitado.
 */
public final class LayoutLoader {

    public static final int MIN_BLUEPRINTS = 8;
    public static final int MAX_BLUEPRINTS = 12;

    private static final Gson GSON = new Gson();
    private static final Set<String> ROOT_KEYS = Set.of("id", "name", "board", "arenaBlueprints");

    private LayoutLoader() {
    }

    public record LayoutLoadResult(MapLayout layout, ValidationResult validation) {
        public boolean ok() {
            return validation.ok() && layout != null;
        }
    }

    private record Decoded(MapLayout layout, List<String> errors) {
        boolean ok() {
            return errors.isEmpty() && layout != null;
        }
    }

    public static LayoutLoadResult loadClasspath(String resourcePath, GameConfig config) {
        try (InputStream in = openClasspath(resourcePath)) {
            if (in == null) {
                return invalid("recurso de layout nao encontrado no classpath: " + resourcePath);
            }
            return loadJson(new String(in.readAllBytes(), StandardCharsets.UTF_8), config);
        } catch (IOException e) {
            return invalid("falha ao ler layout " + resourcePath + ": " + e.getMessage());
        }
    }

    public static LayoutLoadResult loadJson(String json, GameConfig config) {
        Decoded decoded = decode(json);
        List<String> errors = new ArrayList<>(decoded.errors());
        if (decoded.layout() != null && config != null) {
            errors.addAll(validate(decoded.layout(), config));
        }
        ValidationResult validation = new ValidationResult(errors.isEmpty(), errors, List.of(), "");
        return new LayoutLoadResult(decoded.layout(), validation);
    }

    /** Serializa um layout de volta para JSON (usado em testes/fixtures). */
    public static String encode(MapLayout layout) {
        Map<String, Object> root = new java.util.LinkedHashMap<>();
        root.put("id", layout.id());
        root.put("name", layout.name());
        Map<String, Object> board = new java.util.LinkedHashMap<>();
        board.put("width", layout.board().width());
        board.put("height", layout.board().height());
        board.put("wind", Map.of("dx", layout.board().wind().dx(), "dy", layout.board().wind().dy()));
        board.put("sectors", layout.board().sectors());
        board.put("sectorBlueprint", layout.board().sectorBlueprint());
        if (layout.board().lighthouseSector() != null) {
            MapLayout.LighthouseSector ls = layout.board().lighthouseSector();
            Map<String, Object> lh = new java.util.LinkedHashMap<>();
            lh.put("x", ls.x());
            lh.put("y", ls.y());
            lh.put("blueprint", ls.blueprint());
            board.put("lighthouseSector", lh);
        }
        root.put("board", board);
        Map<String, Object> bps = new java.util.LinkedHashMap<>();
        for (Map.Entry<String, MapLayout.ArenaBlueprint> e : layout.arenaBlueprints().entrySet()) {
            Map<String, Object> bp = new java.util.LinkedHashMap<>();
            bp.put("fogDense", e.getValue().fogDense());
            bp.put("cells", e.getValue().cells());
            bps.put(e.getKey(), bp);
        }
        root.put("arenaBlueprints", bps);
        return GSON.toJson(root);
    }

    private static Decoded decode(String json) {
        List<String> errors = new ArrayList<>();
        if (json == null || json.isBlank()) {
            return new Decoded(null, List.of("JSON de layout ausente ou vazio"));
        }
        JsonElement rootEl;
        try {
            rootEl = JsonParser.parseString(json);
        } catch (JsonParseException e) {
            return new Decoded(null, List.of("JSON de layout invalido: " + e.getMessage()));
        }
        if (rootEl == null || !rootEl.isJsonObject()) {
            return new Decoded(null, List.of("Raiz do layout deve ser um objeto"));
        }
        JsonObject root = rootEl.getAsJsonObject();
        for (String k : ROOT_KEYS) {
            if (!root.has(k) || root.get(k).isJsonNull()) {
                errors.add("layout." + k + ": campo obrigatorio ausente");
            }
        }
        JsonSchema.string(root, "id", "layout", errors);
        JsonSchema.string(root, "name", "layout", errors);

        JsonObject board = JsonSchema.object(root, "board", "layout", errors);
        if (board != null) {
            JsonSchema.integer(board, "width", "board", errors);
            JsonSchema.integer(board, "height", "board", errors);
            JsonObject wind = JsonSchema.object(board, "wind", "board", errors);
            if (wind != null) {
                JsonSchema.integer(wind, "dx", "board.wind", errors);
                JsonSchema.integer(wind, "dy", "board.wind", errors);
            }
            JsonSchema.stringArray(board, "sectors", "board", errors);
            JsonSchema.stringArray(board, "sectorBlueprint", "board", errors);
            if (board.has("lighthouseSector") && !board.get("lighthouseSector").isJsonNull()) {
                JsonObject lh = JsonSchema.object(board, "lighthouseSector", "board", errors);
                if (lh != null) {
                    JsonSchema.integer(lh, "x", "board.lighthouseSector", errors);
                    JsonSchema.integer(lh, "y", "board.lighthouseSector", errors);
                    JsonSchema.string(lh, "blueprint", "board.lighthouseSector", errors);
                }
            }
        }

        JsonObject bps = JsonSchema.object(root, "arenaBlueprints", "layout", errors);
        if (bps != null) {
            for (Map.Entry<String, JsonElement> e : bps.entrySet()) {
                String path = "arenaBlueprints." + e.getKey();
                if (!e.getValue().isJsonObject()) {
                    errors.add(path + ": esperado objeto JSON");
                    continue;
                }
                JsonObject bp = e.getValue().getAsJsonObject();
                JsonSchema.bool(bp, "fogDense", path, errors);
                JsonSchema.stringArray(bp, "cells", path, errors);
            }
        }
        if (!errors.isEmpty()) {
            return new Decoded(null, List.copyOf(errors));
        }
        return new Decoded(GSON.fromJson(root, MapLayout.class), List.of());
    }

    private static List<String> validate(MapLayout layout, GameConfig config) {
        List<String> errors = new ArrayList<>();
        if (config.board() == null || config.terrain() == null || config.arena() == null) {
            errors.add("config invalida para validar layout");
            return errors;
        }
        if (isBlank(layout.id())) {
            errors.add("layout.id obrigatorio");
        }
        if (isBlank(layout.name())) {
            errors.add("layout.name obrigatorio");
        }
        MapLayout.BoardLayout b = layout.board();
        if (b == null) {
            errors.add("layout.board ausente");
            return errors;
        }
        int expectedSide = config.board().size();
        if (b.width() != expectedSide || b.height() != expectedSide) {
            errors.add("board deve ser " + expectedSide + "x" + expectedSide
                    + " (encontrado " + b.width() + "x" + b.height() + ")");
            return errors;
        }
        int expectedSectors = b.width() * b.height();
        if (b.sectors().size() != expectedSectors) {
            errors.add("board.sectors deve ter " + expectedSectors + " entradas (encontrado "
                    + b.sectors().size() + ")");
        }
        if (b.sectorBlueprint().size() != expectedSectors) {
            errors.add("board.sectorBlueprint deve ter " + expectedSectors + " entradas (encontrado "
                    + b.sectorBlueprint().size() + ")");
        }
        if (b.wind() == null || Math.abs(b.wind().dx()) > 1 || Math.abs(b.wind().dy()) > 1) {
            errors.add("board.wind deve ter dx/dy em {-1,0,1}");
        }

        Map<String, GameConfig.TerrainSpec> terrains = config.terrain();
        Map<String, MapLayout.ArenaBlueprint> bps = layout.arenaBlueprints();
        if (bps.size() < MIN_BLUEPRINTS || bps.size() > MAX_BLUEPRINTS) {
            errors.add("arenaBlueprints deve ter entre " + MIN_BLUEPRINTS + " e " + MAX_BLUEPRINTS
                    + " blueprints (encontrado " + bps.size() + ")");
        }

        if (b.sectors().size() == expectedSectors && b.sectorBlueprint().size() == expectedSectors) {
            for (int i = 0; i < expectedSectors; i++) {
                String terrain = b.sectors().get(i);
                String bp = b.sectorBlueprint().get(i);
                if (!terrains.containsKey(terrain)) {
                    errors.add("board.sectors[" + i + "]: terreno inexistente na config: " + terrain);
                }
                if (!bps.containsKey(bp)) {
                    boolean isl = "island".equals(terrain);
                    if (!isl) {
                        errors.add("board.sectorBlueprint[" + i + "]: blueprint inexistente: " + bp);
                    }
                }
            }
        }

        boolean lighthouseEnabled = config.lighthouse() != null && config.lighthouse().enabled();
        MapLayout.LighthouseSector lh = b.lighthouseSector();
        if (lighthouseEnabled && lh == null) {
            errors.add("board.lighthouseSector obrigatorio quando lighthouse.enabled=true");
        }
        if (lh != null) {
            if (lh.x() < 0 || lh.y() < 0 || lh.x() >= b.width() || lh.y() >= b.height()) {
                errors.add("board.lighthouseSector fora do tabuleiro");
            } else if (b.sectors().size() == expectedSectors) {
                Sector expectedCenter = config.lighthouse() == null ? new Sector(4, 4) : config.lighthouse().center();
                if (lighthouseEnabled && expectedCenter != null
                        && (lh.x() != expectedCenter.x() || lh.y() != expectedCenter.y())) {
                    errors.add("board.lighthouseSector deve ser o centro fixo (" + expectedCenter.x()
                            + "," + expectedCenter.y() + ") (encontrado " + lh.x() + "," + lh.y() + ")");
                }
                String terrain = b.sectorAt(lh.x(), lh.y());
                GameConfig.TerrainSpec spec = terrains.get(terrain);
                if (spec != null && Boolean.TRUE.equals(spec.impassable())) {
                    errors.add("setor do Farol deve ser navegavel (terreno " + terrain + " e intransponivel)");
                }
                if (lh.blueprint() == null || !bps.containsKey(lh.blueprint())) {
                    errors.add("board.lighthouseSector.blueprint deve existir em arenaBlueprints: "
                            + lh.blueprint());
                } else if (b.sectorBlueprint().size() == expectedSectors
                        && !lh.blueprint().equals(b.blueprintAt(lh.x(), lh.y()))) {
                    errors.add("board.lighthouseSector.blueprint deve ser o mesmo blueprint do setor ("
                            + lh.blueprint() + " != " + b.blueprintAt(lh.x(), lh.y()) + ")");
                }
                if (lighthouseEnabled && lh.blueprint() != null
                        && b.sectorBlueprint().stream().filter(lh.blueprint()::equals).count() != 1) {
                    errors.add("board.lighthouseSector.blueprint deve ser exclusivo do Farol"
                            + " (nao reutilizado por outros setores)");
                }
            }
        }

        int arenaCells = config.arena().size() * config.arena().size();
        for (Map.Entry<String, MapLayout.ArenaBlueprint> e : bps.entrySet()) {
            MapLayout.ArenaBlueprint bp = e.getValue();
            String path = "arenaBlueprints." + e.getKey();
            if (bp == null) {
                errors.add(path + ": nulo");
                continue;
            }
            if (bp.cells().size() != arenaCells) {
                errors.add(path + ".cells deve ter " + arenaCells + " entradas (encontrado "
                        + bp.cells().size() + ")");
            }
            boolean hasFog = false;
            for (int i = 0; i < bp.cells().size(); i++) {
                String terrain = bp.cells().get(i);
                if (!terrains.containsKey(terrain)) {
                    errors.add(path + ".cells[" + i + "]: terreno inexistente na config: " + terrain);
                }
                if ("fog".equals(terrain)) {
                    hasFog = true;
                }
            }
            if (bp.fogDense() && !hasFog) {
                errors.add(path + ": fogDense=true exige celulas 'fog' no blueprint");
            }
        }

        if (b.sectors().size() == expectedSectors && b.sectorBlueprint().size() == expectedSectors) {
            for (int i = 0; i < expectedSectors; i++) {
                if ("fog".equals(b.sectors().get(i))) {
                    MapLayout.ArenaBlueprint bp = bps.get(b.sectorBlueprint().get(i));
                    if (bp != null && !bp.fogDense()) {
                        errors.add("sectorBlueprint[" + i + "]: setor de neblina deve usar blueprint com fogDense=true");
                    }
                }
            }
        }
        return errors;
    }

    private static InputStream openClasspath(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            return null;
        }
        String normalized = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
        ClassLoader cl = LayoutLoader.class.getClassLoader();
        if (cl == null) {
            cl = ClassLoader.getSystemClassLoader();
        }
        return cl.getResourceAsStream(normalized);
    }

    private static LayoutLoadResult invalid(String error) {
        return new LayoutLoadResult(null, ValidationResult.failure(List.of(error)));
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
