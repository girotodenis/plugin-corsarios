package com.dsg.corsarios.core.model;

import com.dsg.corsarios.core.config.GameConfigCodec;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

/**
 * Serializacao/desserializacao de {@link MatchState} (to_dict/from_dict) e JSON canonico
 * usado pelo {@code StateHash}.
 *
 * <p>O Gson e configurado com {@code serializeNulls()} para que campos nulos (ex.: {@code board}
 * em FLEET_BUILD, {@code boardPos} antes do posicionamento) aparecam no JSON; o JSON canonico
 * ordena todas as chaves de objeto recursivamente via {@link GameConfigCodec#canonicalJson}.</p>
 */
public final class MatchStateCodec {

    private static final Gson GSON = new GsonBuilder().serializeNulls().create();

    private MatchStateCodec() {
    }

    /** JSON canonico (chaves ordenadas, sem espacos) do estado completo. */
    public static String toCanonicalJson(MatchState state) {
        if (state == null) {
            throw new IllegalArgumentException("state nulo");
        }
        return GameConfigCodec.canonicalJson(GSON.toJsonTree(state));
    }

    /** JSON legivel (com indentacao) para snapshots/debug. */
    public static String toJson(MatchState state) {
        if (state == null) {
            throw new IllegalArgumentException("state nulo");
        }
        return new GsonBuilder().serializeNulls().setPrettyPrinting().create().toJson(state);
    }

    /** Reconstroi o estado a partir do JSON (valida os invariantes dos records). */
    public static MatchState fromJson(String json) {
        if (json == null || json.isBlank()) {
            throw new IllegalArgumentException("JSON de estado ausente");
        }
        MatchState state = GSON.fromJson(json, MatchState.class);
        if (state == null) {
            throw new IllegalArgumentException("JSON de estado invalido");
        }
        return state;
    }
}
