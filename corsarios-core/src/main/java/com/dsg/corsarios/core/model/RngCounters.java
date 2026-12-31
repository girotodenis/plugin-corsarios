package com.dsg.corsarios.core.model;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Contadores de consumo por stream do RNG contrafactual (ADR-0012), persistidos no
 * {@code MatchState} e cobertos pelo {@code StateHash}.
 *
 * <p>Imutavel; as chaves sao mantidas em ordem lexicografica ({@link TreeMap}) para
 * canonicalizacao deterministica. Stream ausente equivale a contador 0.</p>
 */
public record RngCounters(Map<String, Long> counters) {

    public RngCounters {
        TreeMap<String, Long> sorted = new TreeMap<>();
        if (counters != null) {
            for (Map.Entry<String, Long> e : counters.entrySet()) {
                String stream = Objects.requireNonNull(e.getKey(), "stream nulo em RngCounters");
                if (stream.isBlank()) {
                    throw new IllegalArgumentException("stream em branco em RngCounters");
                }
                Long value = Objects.requireNonNull(e.getValue(), "contador nulo para stream " + stream);
                if (value < 0) {
                    throw new IllegalArgumentException("contador negativo para stream " + stream + ": " + value);
                }
                // Contador zero equivale a stream ausente (representacao canonica para o hash).
                if (value > 0L) {
                    sorted.put(stream, value);
                }
            }
        }
        counters = Collections.unmodifiableMap(sorted);
    }

    public static RngCounters empty() {
        return new RngCounters(Map.of());
    }

    /** Contador atual do stream (0 se nunca consumido). */
    public long get(String stream) {
        requireStream(stream);
        return counters.getOrDefault(stream, 0L);
    }

    /** Devolve novos contadores com o stream avancado em 1. */
    public RngCounters increment(String stream) {
        return withCounter(stream, get(stream) + 1L);
    }

    /** Devolve novos contadores com o contador do stream fixado em {@code value}. */
    public RngCounters withCounter(String stream, long value) {
        requireStream(stream);
        if (value < 0) {
            throw new IllegalArgumentException("contador negativo para stream " + stream + ": " + value);
        }
        TreeMap<String, Long> copy = new TreeMap<>(counters);
        if (value == 0L) {
            copy.remove(stream);
        } else {
            copy.put(stream, value);
        }
        return new RngCounters(copy);
    }

    private static void requireStream(String stream) {
        if (stream == null || stream.isBlank()) {
            throw new IllegalArgumentException("nome de stream obrigatorio");
        }
    }
}
