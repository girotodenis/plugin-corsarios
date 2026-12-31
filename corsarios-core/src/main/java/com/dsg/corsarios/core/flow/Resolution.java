package com.dsg.corsarios.core.flow;

import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.model.MatchState;

import java.util.List;

/**
 * Resultado unico de {@code ActionResolver.resolve}: novo estado (ou o mesmo em rejeicao),
 * eventos emitidos na ordem e se houve mudanca de estado. Comando invalido nunca muta o estado
 * ({@code stateChanged == false} e {@code state} e a mesma instancia de entrada).
 */
public record Resolution(MatchState state, List<DomainEvent> events, boolean stateChanged) {

    public Resolution {
        if (state == null) {
            throw new IllegalArgumentException("state obrigatorio");
        }
        events = events == null ? List.of() : List.copyOf(events);
    }

    /** Primeiro evento de rejeicao, se houver. */
    public boolean rejected() {
        return !stateChanged;
    }
}
