package com.dsg.corsarios.java2d;

import com.dsg.corsarios.app.GameSession;
import com.dsg.corsarios.java2d.screens.MainPanel;
import com.dsg.nexusmod.controller.ControllerContent;
import com.dsg.nexusmod.controller.UiHost;
import com.dsg.nexusmod.ui.lifecycle.OnChange;
import com.dsg.nexusmod.ui.lifecycle.OnDispose;
import com.dsg.nexusmod.ui.lifecycle.OnHide;
import com.dsg.nexusmod.ui.lifecycle.OnInit;

import javax.swing.JPanel;

/**
 * Controller da tela central unica {@code corsarios.tela} (ControllerContent&lt;JPanel&gt;).
 * F1-S1: painel placeholder com titulo e status da config/layout. O host descarta o controller
 * ao navegar para fora; a sessao viva fica no PluginRuntime/PluginScope.
 */
public final class CorsariosScreenController implements ControllerContent<JPanel> {

    private final MainPanel panel;

    public CorsariosScreenController(GameSession session) {
        this.panel = new MainPanel(session);
    }

    @Override
    public JPanel getPanel() {
        return panel;
    }

    @OnInit
    public void onInit(UiHost host) {
        panel.refresh();
    }

    @OnChange
    public void onChange(UiHost host) {
        panel.refresh();
    }

    @OnHide
    public void onHide() {
        // Sem timers/animacoes na F1-S1: nada a pausar.
    }

    @OnDispose
    public void onDispose() {
        panel.dispose();
    }
}
