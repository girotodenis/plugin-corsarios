package com.dsg.corsarios.java2d.screens;

import com.dsg.corsarios.app.MatchController;
import com.dsg.corsarios.java2d.ScreenActions;
import com.dsg.corsarios.java2d.theme.ThemeTokens;
import com.dsg.corsarios.java2d.theme.UiStyles;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * DebugConsole (F1-S6): overlay de ferramentas com seed/estado (hash, JSON canonico, replay log)
 * e inicio de nova partida com seed escolhida. Nao usa janela top-level (modo embutido do host);
 * apenas uma carta no {@code CardLayout} do root.
 */
public final class DebugConsolePanel extends JPanel {

    private final ScreenActions actions;
    private final Runnable onClose;
    private final JTextField seedField = new JTextField(10);
    private final JTextArea infoArea = new JTextArea();
    private final JLabel messageLabel = new JLabel(" ");

    public DebugConsolePanel(ScreenActions actions, Runnable onClose) {
        super(new BorderLayout(8, 8));
        this.actions = actions;
        this.onClose = onClose;
        UiStyles.applyScreen(this);

        JLabel title = new JLabel("DebugConsole · seed e estado");
        title.setFont(ThemeTokens.sans(18, Font.BOLD));
        title.setForeground(ThemeTokens.PARCHMENT);
        add(title, BorderLayout.NORTH);

        UiStyles.textArea(infoArea);
        infoArea.setFont(ThemeTokens.mono(11, Font.PLAIN));
        JScrollPane scroll = new JScrollPane(infoArea);
        scroll.getViewport().setBackground(ThemeTokens.PANEL);
        scroll.setBorder(UiStyles.titledBorder("Estado atual"));
        add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel();
        south.setOpaque(false);
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        row.add(UiStyles.label("Seed:", ThemeTokens.MUTED, ThemeTokens.sans(12, Font.PLAIN)));
        seedField.setBackground(ThemeTokens.PANEL_ALT);
        seedField.setForeground(ThemeTokens.INK);
        seedField.setFont(ThemeTokens.mono(12, Font.PLAIN));
        seedField.setCaretColor(ThemeTokens.INK);
        row.add(seedField);
        JButton apply = UiStyles.primaryButton("Nova partida com seed");
        apply.addActionListener(e -> applySeed());
        row.add(apply);
        JButton refresh = UiStyles.button("Atualizar", ThemeTokens.PARCHMENT);
        refresh.addActionListener(e -> refresh());
        row.add(refresh);
        JButton close = UiStyles.button("Fechar", ThemeTokens.MUTED);
        close.addActionListener(e -> {
            if (onClose != null) {
                onClose.run();
            }
        });
        row.add(close);
        messageLabel.setFont(ThemeTokens.sans(12, Font.BOLD));
        messageLabel.setForeground(ThemeTokens.AMBER);
        messageLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        south.add(row);
        south.add(messageLabel);
        add(south, BorderLayout.SOUTH);
        setPreferredSize(new Dimension(1100, 700));
    }

    /** Re-le o controller e exibe hash, replay e JSON canonico do estado. */
    public void refresh() {
        MatchController controller = actions.controller();
        seedField.setText(String.valueOf(actions.seed()));
        if (controller == null) {
            infoArea.setText("Controller ausente.");
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("seed: ").append(actions.seed()).append('\n');
        sb.append("hash: ").append(controller.stateHash()).append('\n');
        if (controller.state() != null) {
            sb.append("fase: ").append(controller.state().phase())
                    .append(" · rodada: ").append(controller.state().round())
                    .append(" · jogador ativo: ").append(controller.state().activePlayer() + 1)
                    .append(" · eventSeq: ").append(controller.state().eventSeq()).append('\n');
        }
        sb.append("eventos no ReplayLog: ").append(controller.replayLog().size()).append("\n\n");
        sb.append("--- estado (JSON canônico) ---\n");
        sb.append(controller.stateJson()).append("\n\n");
        sb.append("--- últimas linhas do ReplayLog ---\n");
        java.util.List<String> lines = controller.replayLog().lines();
        int from = Math.max(0, lines.size() - 12);
        for (int i = from; i < lines.size(); i++) {
            sb.append(lines.get(i)).append('\n');
        }
        infoArea.setText(sb.toString());
        infoArea.setCaretPosition(0);
        messageLabel.setText(" ");
    }

    private void applySeed() {
        String raw = seedField.getText() == null ? "" : seedField.getText().trim();
        long value;
        try {
            value = Long.parseLong(raw);
        } catch (NumberFormatException e) {
            messageLabel.setForeground(ThemeTokens.DAMAGE);
            messageLabel.setText("Seed inválida: informe um número inteiro.");
            return;
        }
        messageLabel.setForeground(ThemeTokens.PA_AVAILABLE);
        messageLabel.setText("Nova partida com seed " + value + ".");
        actions.startNewMatch(value);
    }

    public String infoText() {
        return infoArea.getText();
    }

    public String messageText() {
        return messageLabel.getText();
    }
}
