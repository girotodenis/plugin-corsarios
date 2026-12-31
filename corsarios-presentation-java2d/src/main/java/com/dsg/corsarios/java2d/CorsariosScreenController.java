package com.dsg.corsarios.java2d;

import com.dsg.corsarios.app.GameSession;
import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.UiHost;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnDispose;
import com.dsg.nexusmod.ui.lifecycle.OnHide;
import com.dsg.nexusmod.ui.lifecycle.OnInit;

import javax.swing.JPanel;

/**
 * Controller da tela central unica {@code corsarios.tela} (ControllerContent&lt;JPanel&gt;).
 * F1-S6: o painel raiz ({@link GameRootPanel}) contem as 5 telas greybox (Menu, Montagem,
 * Tabuleiro, Arena, Resultado) e o DebugConsole, alternadas por {@code CardLayout} conforme a
 * fase do {@code MatchState}. A sessao viva fica no PluginRuntime/PluginScope; este controller
 * so faz a ponte de ciclo de vida e nao guarda regra de jogo. Seguro para instanciar em headless.
 */
public final class CorsariosScreenController implements ControllerContent<JPanel> {

    private final GameRootPanel root;

    public CorsariosScreenController(GameSession session) {
        this.root = new GameRootPanel(session);
    }

    @Override
    public JPanel getPanel() {
        return root;
    }

    @OnInit
    public void onInit(UiHost host) {
        root.refresh();
    }

    @OnChange
    public void onChange(UiHost host) {
        root.refresh();
    }

    @OnHide
    public void onHide() {
        // Sem timers/animacoes na F1: nada a pausar.
    }

    @OnDispose
    public void onDispose() {
        root.dispose();
    }
}
