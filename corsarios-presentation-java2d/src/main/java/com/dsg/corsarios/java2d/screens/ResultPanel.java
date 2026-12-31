package com.dsg.corsarios.java2d.screens;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.MatchStats;
import com.dsg.corsarios.java2d.ScreenActions;
import com.dsg.corsarios.java2d.assets.ArtAssets;
import com.dsg.corsarios.java2d.Textos;
import com.dsg.corsarios.java2d.theme.ThemeTokens;
import com.dsg.corsarios.java2d.theme.UiStyles;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Tela 5 — Resultado (greybox F1): motivo (vitória/derrota/empate 0×0), estatísticas mínimas,
 * botões Revanche (nova partida com a mesma seed) e Menu principal. O estado final vem do core
 * (fase RESULT + navios afundados/estatísticas); a tela não decide regra.
 */
public final class ResultPanel extends JPanel {

    private final ScreenActions actions;
    private int lastWinner = -1;
    private final JLabel titleLabel = new JLabel("Resultado");
    private final JLabel reasonLabel = new JLabel(" ");
    private final JLabel statsLabel = new JLabel(" ");
    private final JLabel seedLabel = new JLabel(" ");
    private final JButton rematchButton = UiStyles.primaryButton("Revanche");
    private final JButton menuButton = UiStyles.button("Menu principal", ThemeTokens.PARCHMENT);

    public ResultPanel(ScreenActions actions) {
        super(new BorderLayout());
        this.actions = actions;
        UiStyles.applyScreen(this);
        setBackground(ThemeTokens.SEA_DEEP_DARK);

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                BufferedImage bg = ArtAssets.panel("dark");
                if (bg == null) {
                    graphics.setColor(ThemeTokens.PANEL);
                    graphics.fillRect(0, 0, getWidth(), getHeight());
                    return;
                }
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.95f));
                ArtAssets.drawNineSlice(g, bg, 0, 0, getWidth(), getHeight(), 28);
                g.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeTokens.BRASS, 2, true),
                BorderFactory.createEmptyBorder(34, 50, 34, 50)));

        titleLabel.setFont(ThemeTokens.title(34));
        titleLabel.setForeground(ThemeTokens.PARCHMENT);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        reasonLabel.setFont(ThemeTokens.sans(16, Font.BOLD));
        reasonLabel.setForeground(ThemeTokens.LIGHTHOUSE_LIGHT);
        reasonLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statsLabel.setFont(ThemeTokens.sans(13, Font.PLAIN));
        statsLabel.setForeground(ThemeTokens.INK);
        statsLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        seedLabel.setFont(ThemeTokens.mono(12, Font.PLAIN));
        seedLabel.setForeground(ThemeTokens.MUTED);
        seedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.CENTER, 14, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.CENTER_ALIGNMENT);
        rematchButton.addActionListener(e -> actions.startNewMatch(actions.seed()));
        menuButton.addActionListener(e -> actions.closeToMenu());
        buttons.add(rematchButton);
        buttons.add(menuButton);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(reasonLabel);
        card.add(Box.createVerticalStrut(16));
        card.add(statsLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(seedLabel);
        card.add(Box.createVerticalStrut(28));
        card.add(buttons);

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(card);
        add(center, BorderLayout.CENTER);
    }

    /** Atualiza o resultado a partir do estado final (RESULT) ou do ultimo evento de fim. */
    public void update(MatchState state, String logLine) {
        if (state == null) {
            return;
        }
        // Resultado oficial vem do core (VictoryChecker): winner -1 em andamento, 0 P0, 1 P1, 2 empate.
        int winner = state.winner();
        this.lastWinner = winner;
        String title;
        String reason;
        if (winner == 2) {
            title = "Empate 0×0";
        } else if (winner == 0) {
            title = "Vitória de " + Textos.jogador(0);
        } else if (winner == 1) {
            title = "Vitória de " + Textos.jogador(1);
        } else {
            title = "Fim de partida";
        }
        String code = state.endReason();
        if (code == null) {
            reason = "Partida encerrada.";
        } else {
            reason = switch (code) {
                case "FROTA_INIMIGA_ANULADA" -> "A frota inimiga foi anulada — oponente sem navios.";
                case "FROTA_PROPRIA_ANULADA" -> "A frota do jogador 1 foi anulada.";
                case "AMBAS_AS_FROTAS_ANULADAS" -> "Ambas as frotas foram anuladas no mesmo evento.";
                default -> "Partida encerrada (" + code + ").";
            };
        }
        titleLabel.setText(title);
        reasonLabel.setText(reason);
        MatchStats stats = state.stats();
        statsLabel.setText("Rodada " + state.round() + " · arenas: " + stats.arenasPlayed()
                + " · missões coletadas: " + stats.missionsCollected()
                + " · navios afundados: " + stats.shipsSunk()
                + " · movimentos: " + stats.moves() + " · engajamentos: " + stats.engagements());
        seedLabel.setText("seed " + state.seed() + " · mapa " + state.mapId()
                + " · motivo " + (code == null ? "—" : code));
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        int w = getWidth();
        int h = getHeight();
        String key = lastWinner == 0 ? "result_victory" : lastWinner == 1 ? "result_defeat" : "menu";
        BufferedImage bg = ArtAssets.background(key);
        if (bg != null) {
            ArtAssets.drawCover(g, bg, 0, 0, w, h);
            ArtAssets.scrim(g, 0, 0, w, h, ThemeTokens.SEA_DEEP_DARK, 80, 190);
        } else {
            g.setPaint(new GradientPaint(0, 0, ThemeTokens.SEA_DEEP_DARK, 0, h, ThemeTokens.SEA_SHALLOW));
            g.fillRect(0, 0, w, h);
        }
        g.setColor(ThemeTokens.withAlpha(ThemeTokens.BRASS, 130));
        g.drawRect(18, 18, Math.max(0, w - 37), Math.max(0, h - 37));
        g.dispose();
    }

    public String titleText() {
        return titleLabel.getText();
    }

    public String reasonText() {
        return reasonLabel.getText();
    }

    public void clickRematch() {
        rematchButton.doClick();
    }

    public void clickMenu() {
        menuButton.doClick();
    }
}
