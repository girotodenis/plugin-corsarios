package com.dsg.corsarios.core.event;

import java.util.Collections;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Evento de dominio imutavel: {@code type}, {@code seq} monotonico e {@code payload} com chaves
 * ordenadas (mapa ordenado para serializacao/log deterministicos). Eventos sao a unica fonte
 * para apresentacao reativa; nao participam do {@code StateHash} do estado (apenas o contador
 * {@code eventSeq} do estado participa).
 */
public record DomainEvent(EventType type, long seq, Map<String, Object> payload) {

    public DomainEvent {
        Objects.requireNonNull(type, "type obrigatorio");
        if (seq < 0) {
            throw new IllegalArgumentException("seq nao pode ser negativo: " + seq);
        }
        TreeMap<String, Object> sorted = new TreeMap<>();
        if (payload != null) {
            for (Map.Entry<String, Object> e : payload.entrySet()) {
                if (e.getKey() == null) {
                    throw new IllegalArgumentException("chave nula em payload de evento");
                }
                sorted.put(e.getKey(), e.getValue());
            }
        }
        payload = Collections.unmodifiableMap(sorted);
    }

    /** Rascunho de evento (seq 0); o ActionResolver atribui o seq definitivo ao resolver o comando. */
    public static DomainEvent draft(EventType type, Map<String, Object> payload) {
        return new DomainEvent(type, 0L, payload);
    }

    public DomainEvent withSeq(long newSeq) {
        return new DomainEvent(type, newSeq, payload);
    }

    public Object get(String key) {
        return payload.get(key);
    }
}
