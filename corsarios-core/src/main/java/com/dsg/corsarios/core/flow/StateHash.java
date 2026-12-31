package com.dsg.corsarios.core.flow;

import com.dsg.corsarios.core.config.GameConfigCodec;
import com.dsg.corsarios.core.model.MatchState;
import com.google.gson.JsonPrimitive;

import java.util.Map;

/**
 * Hash canonico do estado da partida (arquitetura 03 §6 / 06 §4):
 * {@code SHA-256(canonicalJson(state))} em hexadecimal (64 chars).
 *
 * <p>A canonicalizacao e feita campo a campo, em ordem fixa (sem reflexao), com os streams de
 * RNG ordenados por chave. Dados de apresentacao/UI nao fazem parte de {@link MatchState} e,
 * portanto, nao afetam o hash.</p>
 */
public final class StateHash {

    private StateHash() {
    }

    /** JSON canonico (chaves em ordem alfabetica fixa, sem espacos) do estado. */
    public static String canonicalJson(MatchState state) {
        if (state == null) {
            throw new IllegalArgumentException("state nulo");
        }
        StringBuilder sb = new StringBuilder(256);
        sb.append('{');
        sb.append("\"activePlayer\":").append(state.activePlayer());
        sb.append(",\"initiativePlayer\":").append(state.initiativePlayer());
        sb.append(",\"mapId\":").append(quote(state.mapId()));
        sb.append(",\"phase\":").append(quote(state.phase().name()));
        sb.append(",\"rngCounters\":{");
        boolean first = true;
        for (Map.Entry<String, Long> e : state.rngCounters().counters().entrySet()) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append(quote(e.getKey())).append(':').append(e.getValue());
        }
        sb.append('}');
        sb.append(",\"round\":").append(state.round());
        sb.append(",\"schemaVersion\":").append(quote(state.schemaVersion()));
        sb.append(",\"seed\":").append(state.seed());
        sb.append('}');
        return sb.toString();
    }

    /** SHA-256 hexadecimal (minusculo, 64 chars) do JSON canonico do estado. */
    public static String of(MatchState state) {
        return GameConfigCodec.sha256(canonicalJson(state));
    }

    private static String quote(String value) {
        // JsonPrimitive produz escapamento JSON deterministico (aspas, barras, controles).
        return new JsonPrimitive(value).toString();
    }
}
