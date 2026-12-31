package com.dsg.corsarios.app.ports;

import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.model.MatchState;

import java.util.List;
import java.util.Map;

/**
 * Porta de saida com delegate trocavel: a sessao viva da partida (em {@code GameSession}) guarda
 * esta porta e o {@code GameRootPanel} atual se registra/desregistra nela. Quando o host descarta
 * o controller da tela (navegacao) e cria um novo painel na mesma sessao, o novo painel apenas
 * troca o delegate — o {@code MatchController}/{@code MatchState} continuam os mesmos e os eventos
 * passam a ser entregues ao painel ativo. Nunca guarda referencia a Swing/JPanel por si so; o
 * delegate e sempre limpo no dispose do painel.
 */
public final class SwitchableRenderPort implements RenderPort {

    private RenderPort delegate;

    /** Registra o painel/porta ativo (substitui o anterior, se houver). */
    public synchronized void attach(RenderPort port) {
        this.delegate = port;
    }

    /** Remove o delegate somente se ainda for o informado (nao derruba um painel mais novo). */
    public synchronized boolean detach(RenderPort port) {
        if (this.delegate == port) {
            this.delegate = null;
            return true;
        }
        return false;
    }

    public synchronized RenderPort delegate() {
        return delegate;
    }

    public synchronized boolean hasDelegate() {
        return delegate != null;
    }

    @Override
    public void onStateChanged(MatchState state, List<DomainEvent> events) {
        RenderPort target;
        synchronized (this) {
            target = delegate;
        }
        if (target != null) {
            target.onStateChanged(state, events);
        }
    }

    @Override
    public void onRejected(String reasonCode, Map<String, Object> details) {
        RenderPort target;
        synchronized (this) {
            target = delegate;
        }
        if (target != null) {
            target.onRejected(reasonCode, details);
        }
    }
}
