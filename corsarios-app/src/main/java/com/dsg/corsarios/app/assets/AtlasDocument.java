package com.dsg.corsarios.app.assets;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Modelo puro de um atlas JSON+PNG (compativel com libGDX TextureAtlas estendido com o bloco
 * {@code corsarios}). Sem IO, sem Swing/GL: pode ser parseado de string/Reader e validado em CI.
 *
 * @param schemaVersion versao de {@code corsarios.schemaVersion} (null se ausente)
 * @param hasCorsariosBlock se o bloco {@code corsarios} existe no JSON
 * @param frames frames fisicos do PNG, por nome de frame (ordem do JSON)
 * @param metaFrames metadados logicos de {@code corsarios.frames}, por nome de frame (ordem do JSON)
 * @param parseIssues problemas detectados no parse (ex.: chaves duplicadas, campos com tipo invalido)
 */
public record AtlasDocument(String schemaVersion, boolean hasCorsariosBlock,
                            Map<String, AtlasFrame> frames, Map<String, AtlasMeta> metaFrames,
                            List<AssetIssue> parseIssues) {

    public AtlasDocument {
        frames = frames == null ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(frames));
        metaFrames = metaFrames == null ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(metaFrames));
        parseIssues = parseIssues == null ? List.of() : List.copyOf(parseIssues);
    }

    public Optional<AtlasFrame> frame(String frameName) {
        return Optional.ofNullable(frames.get(frameName));
    }

    public Optional<AtlasMeta> meta(String frameName) {
        return Optional.ofNullable(metaFrames.get(frameName));
    }

    /** Procura o primeiro frame cujo {@code logicalId} coincide (para o loader Java2D). */
    public Optional<Map.Entry<String, AtlasMeta>> entryByLogicalId(String logicalId) {
        if (logicalId == null) {
            return Optional.empty();
        }
        for (Map.Entry<String, AtlasMeta> entry : metaFrames.entrySet()) {
            if (logicalId.equals(entry.getValue().logicalId())) {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }
}
