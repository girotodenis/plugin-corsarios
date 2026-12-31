package com.dsg.corsarios.app.ports;

import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.model.MatchState;

import java.util.List;
import java.util.Map;

/**
 * Porta de saida para a apresentacao (arquitetura 04 §2). Eventos chegam ja aplicados ao estado;
 * a UI guarda apenas estado efemero (selecao, camera, hover) e nunca muta {@link MatchState}.
 */
public interface RenderPort {

    /** Novo estado apos comando aceito (ou inicio de partida, com lista de eventos vazia). */
    void onStateChanged(MatchState state, List<DomainEvent> events);

    /** Comando rejeitado: {@code reasonCode} estavel + detalhes para traducao na UI. */
    void onRejected(String reasonCode, Map<String, Object> details);

    /** Porta nula para testes/headless. */
    RenderPort NOOP = new RenderPort() {
        @Override
        public void onStateChanged(MatchState state, List<DomainEvent> events) {
        }

        @Override
        public void onRejected(String reasonCode, Map<String, Object> details) {
        }
    };
}
