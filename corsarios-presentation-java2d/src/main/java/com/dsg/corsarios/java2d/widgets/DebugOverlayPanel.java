package com.dsg.corsarios.java2d.widgets;

import com.dsg.corsarios.app.MatchController;
import com.dsg.corsarios.core.debug.DebugOverlayModel;
import com.dsg.corsarios.java2d.theme.ThemeTokens;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;

/**
 * Overlay de debug (F1-P6/F1-S6): consome o {@link DebugOverlayModel} do core (somente leitura) e
 * exibe fase, rodada, jogador/navio ativo, seed, hash, contagens, estatisticas e status/PA do
 * navio selecionado. Alternado por F3/botao Debug; nao altera estado de dominio.
 */
public final class DebugOverlayPanel extends JPanel {

    private final JTextArea area = new JTextArea();

    public DebugOverlayPanel() {
        super(new BorderLayout());
        setBackground(ThemeTokens.withAlpha(ThemeTokens.SEA_DEEP_DARK, 235));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeTokens.BRASS_DARK, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        setPreferredSize(new Dimension(340, 180));
        area.setEditable(false);
        area.setOpaque(false);
        area.setForeground(ThemeTokens.LIGHTHOUSE_LIGHT);
        area.setFont(ThemeTokens.mono(10, Font.PLAIN));
        add(area, BorderLayout.CENTER);
        setVisible(false);
    }

    /** Atualiza o texto a partir de {@code DebugOverlayModel.of(state, selectedShipId)} (F1-P6). */
    public void update(MatchController controller, String selectedShipId) {
        if (controller == null || controller.state() == null) {
            area.setText("sem partida");
            return;
        }
        area.setText(DebugOverlayModel.of(controller.state(), selectedShipId).text());
    }

    public String text() {
        return area.getText();
    }

    public void toggle() {
        setVisible(!isVisible());
    }

    public void setShown(boolean shown) {
        setVisible(shown);
    }
}
