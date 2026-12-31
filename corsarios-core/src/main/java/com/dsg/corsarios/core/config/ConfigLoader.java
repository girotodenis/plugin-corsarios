package com.dsg.corsarios.core.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Ponto unico de carga de config e layouts (classpath ou stream), com validacao bloqueante.
 * Contrato: config invalida retorna {@code ok()==false} com erros legiveis; a partida nao inicia.
 * Tambem expoe o hash canonico SHA-256 do JSON de config (diagnostico de divergencia de tuning).
 */
public final class ConfigLoader {

    public static final String DEFAULT_CONFIG_RESOURCE = "game_config.json";
    public static final String LAYOUT_01_RESOURCE = "maps/layout_01.json";

    private ConfigLoader() {
    }

    public record LoadResult(GameConfig config, ValidationResult validation) {
        public boolean ok() {
            return validation.ok() && config != null;
        }

        public String configHash() {
            return validation.configHash();
        }
    }

    public static LoadResult loadDefault() {
        return loadClasspath(DEFAULT_CONFIG_RESOURCE);
    }

    public static LoadResult loadClasspath(String resourcePath) {
        try (InputStream in = openClasspath(resourcePath)) {
            if (in == null) {
                return invalid("recurso nao encontrado no classpath: " + resourcePath);
            }
            return load(in, resourcePath);
        } catch (IOException e) {
            return invalid("falha ao ler " + resourcePath + ": " + e.getMessage());
        }
    }

    public static LoadResult load(InputStream in) {
        return load(in, DEFAULT_CONFIG_RESOURCE);
    }

    public static LoadResult load(InputStream in, String sourceName) {
        if (in == null) {
            return invalid("stream de config nulo (" + sourceName + ")");
        }
        try {
            return loadJson(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            return invalid("falha ao ler config " + sourceName + ": " + e.getMessage());
        }
    }

    public static LoadResult loadJson(String json) {
        GameConfigCodec.Decoded decoded = GameConfigCodec.decode(json);
        List<String> errors = new ArrayList<>(decoded.errors());
        if (decoded.config() != null) {
            errors.addAll(ConfigValidator.semanticErrors(decoded.config()));
        }
        ValidationResult validation = new ValidationResult(
                errors.isEmpty(), errors, List.of(), decoded.configHash());
        return new LoadResult(decoded.config(), validation);
    }

    public static LayoutLoader.LayoutLoadResult loadLayoutClasspath(String resourcePath, GameConfig config) {
        return LayoutLoader.loadClasspath(resourcePath, config);
    }

    public static LayoutLoader.LayoutLoadResult loadLayoutJson(String json, GameConfig config) {
        return LayoutLoader.loadJson(json, config);
    }

    private static InputStream openClasspath(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            return null;
        }
        String normalized = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
        ClassLoader cl = ConfigLoader.class.getClassLoader();
        if (cl == null) {
            cl = ClassLoader.getSystemClassLoader();
        }
        return cl.getResourceAsStream(normalized);
    }

    private static LoadResult invalid(String error) {
        return new LoadResult(null, ValidationResult.failure(List.of(error)));
    }
}
