package com.dsg.corsarios.java2d.widgets;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.rules.EngagementRules;
import com.dsg.corsarios.java2d.Textos;
import com.dsg.corsarios.java2d.theme.ThemeTokens;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Previa de Engajamento — F3/F1 (D20 / CA-F1-11): placa de confirmacao somente leitura. Mostra
 * contadores por lado ("Você leva N · Inimigo leva M"), setor de contato, blueprint e distância
 * individual (0/1/2) de cada candidato visivel. Confirmar dispara a acao explicita; Cancelar
 * apenas fecha a previa, sem alterar estado. A chamada a {@code EngagementRules.preview} e feita
 * pelo painel do Tabuleiro (mesma regra de {@code participants}).
 */
public final class EngagementPreviewOverlay extends JPanel {

    private final JLabel titleLabel = new JLabel("Prévia de Engajamento");
    private final JLabel countersLabel = new JLabel(" ");
    private final JLabel detailsLabel = new JLabel(" ");
    private final JLabel warningLabel = new JLabel(" ");
    private final JButton confirmButton = new JButton("Confirmar engajamento");
    private final JButton cancelButton = new JButton("Cancelar");

    private EngagementRules.EngagementPreview preview;

    public EngagementPreviewOverlay(Runnable onConfirm, Runnable onCancel) {
        super(new BorderLayout());
        setBackground(ThemeTokens.PANEL);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeTokens.AMBER, 2, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12)));
        setPreferredSize(new Dimension(360, 210));

        titleLabel.setForeground(ThemeTokens.AMBER);
        titleLabel.setFont(ThemeTokens.sans(14, Font.BOLD));
        countersLabel.setForeground(ThemeTokens.INK);
        countersLabel.setFont(ThemeTokens.sans(15, Font.BOLD));
        detailsLabel.setForeground(ThemeTokens.MUTED);
        detailsLabel.setFont(ThemeTokens.sans(12, Font.PLAIN));
        warningLabel.setForeground(ThemeTokens.AMBER);
        warningLabel.setFont(ThemeTokens.sans(12, Font.BOLD));

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        for (JLabel label : new JLabel[]{titleLabel, countersLabel, detailsLabel, warningLabel}) {
            label.setAlignmentX(Component.LEFT_ALIGNMENT);
            text.add(label);
            text.add(Box.createVerticalStrut(4));
        }

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        buttons.setOpaque(false);
        styleButton(confirmButton, ThemeTokens.PA_AVAILABLE);
        styleButton(cancelButton, ThemeTokens.MUTED);
        confirmButton.addActionListener(e -> {
            if (onConfirm != null) {
                onConfirm.run();
            }
        });
        cancelButton.addActionListener(e -> {
            if (onCancel != null) {
                onCancel.run();
            }
        });
        buttons.add(cancelButton);
        buttons.add(confirmButton);

        add(text, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
    }

    private static void styleButton(JButton button, Color accent) {
        button.setBackground(ThemeTokens.PANEL_ALT);
        button.setForeground(accent);
        button.setFont(ThemeTokens.sans(12, Font.BOLD));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 1, true),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)));
    }

    /** Atualiza a placa com a previa calculada por {@code EngagementRules.preview}. */
    public void showPreview(EngagementRules.EngagementPreview newPreview, MatchState state, GameConfig config) {
        this.preview = newPreview;
        if (newPreview == null) {
            clear();
            return;
        }
        int viewer = state == null ? 0 : state.activePlayer();
        int you = newPreview.countFor(viewer);
        int enemy = newPreview.countFor(1 - viewer);
        countersLabel.setForeground(ThemeTokens.INK);
        countersLabel.setText("Você leva " + you + " · Inimigo leva " + enemy);
        StringBuilder details = new StringBuilder("<html>");
        details.append("Contato: setor ").append(Textos.coordenada(newPreview.contactSector()))
                .append(" · arena ").append(newPreview.blueprintId()).append("<br>");
        for (int owner = 0; owner <= 1; owner++) {
            details.append(Textos.jogadorCurto(owner)).append(": ");
            if (newPreview.participantsByPlayer().get(owner).isEmpty()) {
                details.append("nenhum");
            } else {
                java.util.List<String> parts = new java.util.ArrayList<>();
                for (EngagementRules.Candidate c : newPreview.participantsByPlayer().get(owner)) {
                    String name = state == null ? c.shipId()
                            : state.findShip(c.shipId()).map(s -> s.name()).orElse(c.shipId());
                    parts.add(name + " (dist. " + c.distance() + ")");
                }
                details.append(String.join(", ", parts));
            }
            if (owner == 0) {
                details.append("<br>");
            }
        }
        details.append("</html>");
        detailsLabel.setText(details.toString());
        if (newPreview.hiddenWarning()) {
            warningLabel.setForeground(ThemeTokens.AMBER);
            warningLabel.setText("⚠ Pode haver navios inimigos ocultos no raio (Neblina Densa)");
        } else {
            warningLabel.setText(" ");
        }
        confirmButton.setEnabled(true);
        cancelButton.setEnabled(true);
        setVisible(true);
        revalidate();
        repaint();
    }

    public void clear() {
        preview = null;
        countersLabel.setText(" ");
        detailsLabel.setText(" ");
        warningLabel.setText(" ");
        setVisible(false);
    }

    public boolean hasPreview() {
        return preview != null;
    }

    public EngagementRules.EngagementPreview preview() {
        return preview;
    }

    public String countersText() {
        return countersLabel.getText();
    }

    public String detailsText() {
        return detailsLabel.getText();
    }

    public String warningText() {
        return warningLabel.getText();
    }

    public void clickConfirm() {
        confirmButton.doClick();
    }

    public void clickCancel() {
        cancelButton.doClick();
    }

    /** Simula o clique no botao Confirmar apenas se o componente estiver habilitado (testes). */
    public boolean confirmEnabled() {
        return confirmButton.isEnabled();
    }
}
