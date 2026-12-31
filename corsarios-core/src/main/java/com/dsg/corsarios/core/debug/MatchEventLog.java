package com.dsg.corsarios.core.debug;

import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.flow.StateHash;
import com.dsg.corsarios.core.model.MatchState;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Logger deterministico em memoria de eventos de dominio para debug/replay (F1-P6).
 *
 * <p>Core puro: sem I/O, sem relogio e sem estado global. Cada lote registrado usa a fase, rodada,
 * jogador ativo e {@code StateHash} do estado informado (calculado uma vez por lote) e o
 * {@code seq}/payload de cada {@link DomainEvent}. A saida e identica para a mesma entrada e pode
 * ser consumida pelo overlay de debug, pelo log de replay ou por cenarios de teste.</p>
 */
public final class MatchEventLog {

    /** Formato de linha produzido pelo log. */
    public enum Format {
        /** Linha textual legivel (ver {@link EventLogFormatter#formatLine}). */
        TEXT,
        /** Linha JSON canonica de uma linha (ver {@link EventLogFormatter#formatJsonLine}). */
        JSON
    }

    private final Format format;
    private final List<String> lines = new ArrayList<>();

    /** Log textual (formato padrao). */
    public MatchEventLog() {
        this(Format.TEXT);
    }

    public MatchEventLog(Format format) {
        this.format = Objects.requireNonNull(format, "format obrigatorio");
    }

    /** Registra os eventos de uma resolucao aceita; devolve as linhas adicionadas. */
    public List<String> record(MatchState state, List<DomainEvent> events) {
        if (events == null || events.isEmpty()) {
            return List.of();
        }
        Objects.requireNonNull(state, "state obrigatorio");
        for (DomainEvent event : events) {
            if (event == null) {
                throw new IllegalArgumentException("evento nulo na lista");
            }
        }
        String hash = StateHash.of(state);
        List<String> added = new ArrayList<>(events.size());
        for (DomainEvent event : events) {
            String line = switch (format) {
                case TEXT -> EventLogFormatter.formatLine(state, hash, event);
                case JSON -> EventLogFormatter.formatJsonLine(state, hash, event);
            };
            lines.add(line);
            added.add(line);
        }
        return List.copyOf(added);
    }

    /** Conveniencia para um unico evento. */
    public List<String> record(MatchState state, DomainEvent event) {
        Objects.requireNonNull(event, "event obrigatorio");
        return record(state, List.of(event));
    }

    public Format format() {
        return format;
    }

    public List<String> lines() {
        return List.copyOf(lines);
    }

    public int size() {
        return lines.size();
    }

    public boolean isEmpty() {
        return lines.isEmpty();
    }

    /** Todas as linhas unidas por "\n" (sem quebra final). */
    public String text() {
        return String.join("\n", lines);
    }

    public void clear() {
        lines.clear();
    }
}
