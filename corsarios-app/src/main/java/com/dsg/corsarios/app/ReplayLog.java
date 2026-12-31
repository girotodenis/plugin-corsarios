package com.dsg.corsarios.app;

import com.dsg.corsarios.core.debug.MatchEventLog;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.model.MatchState;

import java.util.List;

/**
 * Log estruturado da partida em memoria (F1-S6 / F1-P6): delega ao {@link MatchEventLog} do core
 * no formato JSON canonico de uma linha por evento (inclui seq, type, phase, round, activePlayer,
 * stateHash e payload ordenado). Deterministico; a apresentacao pode persistir via
 * {@code StoragePort}. Nao contem regra de jogo.
 */
public final class ReplayLog {

    private final MatchEventLog delegate = new MatchEventLog(MatchEventLog.Format.JSON);

    /** Registra os eventos de uma resolucao aceita; devolve as linhas adicionadas. */
    public List<String> record(MatchState state, List<DomainEvent> events) {
        return delegate.record(state, events);
    }

    public List<String> lines() {
        return delegate.lines();
    }

    public int size() {
        return delegate.size();
    }

    public void clear() {
        delegate.clear();
    }
}
