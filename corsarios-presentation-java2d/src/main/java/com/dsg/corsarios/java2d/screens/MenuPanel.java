package com.dsg.corsarios.java2d.screens;

import com.dsg.corsarios.java2d.assets.ArtAssets;
import com.dsg.corsarios.java2d.theme.ThemeTokens;
import com.dsg.corsarios.java2d.theme.UiStyles;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Tela 1 — Menu Principal (greybox F1): Jogar / Sair. "Jogar" inicia nova partida (seed atual,
 * visivel no rodape) e leva a Montagem (J1 depois J2). O jogo roda embutido no host NexusMod:
 * nao ha janela propria para fechar, entao o botao secundario apenas orienta a usar a navegacao
 * do host para sair da tela do jogo (nao promete fechar o aplicativo).
 */
public final class MenuPanel extends JPanel {

    private final JLabel statusLabel = new JLabel(" ");
    private final JLabel seedLabel = new JLabel(" ");
    private final JButton quitButton = UiStyles.button("Sair do jogo (pelo NexusMod)", ThemeTokens.PARCHMENT);
    private final Runnable onPlay;
    private final Runnable onQuit;

    public MenuPanel(Runnable onPlay, Runnable onQuit) {
        super(new BorderLayout());
        this.onPlay = onPlay;
        this.onQuit = onQuit;
        UiStyles.applyScreen(this);

        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics graphics) {
                BufferedImage bg = ArtAssets.panel("dark");
                if (bg == null) {
                    graphics.setColor(new Color(0x12, 0x2C, 0x3C, 205));
                    graphics.fillRect(0, 0, getWidth(), getHeight());
                    return;
                }
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.94f));
                ArtAssets.drawNineSlice(g, bg, 0, 0, getWidth(), getHeight(), 28);
                g.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeTokens.BRASS, 2, true),
                BorderFactory.createEmptyBorder(36, 52, 36, 52)));

        JLabel title = new JLabel("Corsários vs Bucaneiros");
        title.setFont(ThemeTokens.title(46));
        title.setForeground(ThemeTokens.PARCHMENT);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Estratégia tática naval em turnos · hotseat local · v0.1.1");
        subtitle.setFont(ThemeTokens.sans(15, Font.PLAIN));
        subtitle.setForeground(ThemeTokens.MUTED);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel fantasy = new JLabel("Monte sua frota, navegue pelo arquipélago, colete Pólvora e engaje na arena.");
        fantasy.setFont(ThemeTokens.sans(13, Font.PLAIN));
        fantasy.setForeground(ThemeTokens.LIGHTHOUSE_LIGHT);
        fantasy.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton play = UiStyles.primaryButton("Jogar");
        play.setAlignmentX(Component.CENTER_ALIGNMENT);
        play.setMaximumSize(new Dimension(260, 46));
        play.addActionListener(e -> {
            if (onPlay != null) {
                onPlay.run();
            }
        });

        JButton quit = quitButton;
        quit.setAlignmentX(Component.CENTER_ALIGNMENT);
        quit.setMaximumSize(new Dimension(320, 42));
        quit.addActionListener(e -> {
            statusLabel.setText("Use a navegação do NexusMod para voltar à tela anterior; a partida fica guardada.");
            if (onQuit != null) {
                onQuit.run();
            }
        });

        seedLabel.setFont(ThemeTokens.mono(12, Font.PLAIN));
        seedLabel.setForeground(ThemeTokens.MUTED);
        seedLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        statusLabel.setFont(ThemeTokens.sans(12, Font.PLAIN));
        statusLabel.setForeground(ThemeTokens.AMBER);
        statusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        card.add(Box.createVerticalStrut(30));
        card.add(title);
        card.add(Box.createVerticalStrut(10));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(14));
        card.add(fantasy);
        card.add(Box.createVerticalStrut(34));
        card.add(play);
        card.add(Box.createVerticalStrut(12));
        card.add(quit);
        card.add(Box.createVerticalStrut(22));
        card.add(seedLabel);
        card.add(Box.createVerticalStrut(6));
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(20));

        JPanel center = new JPanel(new GridBagLayout());
        center.setOpaque(false);
        center.add(card);
        add(center, BorderLayout.CENTER);
    }

    public void setSeed(long seed) {
        seedLabel.setText("seed padrão: " + seed + " · hotseat 2 jogadores no mesmo PC");
    }

    public void setStatus(String text) {
        statusLabel.setText(text == null || text.isBlank() ? " " : text);
    }

    public String statusText() {
        return statusLabel.getText();
    }

    /** Rotulo do botao secundario (modo embutido: nao promete fechar o aplicativo host). */
    public String quitLabel() {
        return quitButton.getText();
    }

    /** API de teste: aciona o botao secundario de saida. */
    public void clickQuit() {
        quitButton.doClick();
    }

    public void clickPlay() {
        for (Component c : allComponents(this)) {
            if (c instanceof JButton b && "Jogar".equals(b.getText())) {
                b.doClick();
                return;
            }
        }
    }

    private static java.util.List<Component> allComponents(java.awt.Container root) {
        java.util.List<Component> out = new java.util.ArrayList<>();
        for (Component c : root.getComponents()) {
            out.add(c);
            if (c instanceof java.awt.Container container) {
                out.addAll(allComponents(container));
            }
        }
        return out;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        BufferedImage bg = ArtAssets.background("menu");
        if (bg != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            ArtAssets.drawCover(g, bg, 0, 0, w, h);
            ArtAssets.scrim(g, 0, 0, w, h, ThemeTokens.SEA_DEEP_DARK, 55, 175);
        } else {
            g.setPaint(new GradientPaint(0, 0, ThemeTokens.SEA_DEEP_DARK, 0, h, ThemeTokens.SEA_SHALLOW));
            g.fillRect(0, 0, w, h);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.10f));
            g.setColor(ThemeTokens.FOAM);
            for (int i = -h; i < w; i += 64) {
                g.drawLine(i, 0, i + h, h);
                g.drawLine(i + h, 0, i, h);
            }
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.16f));
            g.setColor(ThemeTokens.LIGHTHOUSE_LIGHT);
            g.fillOval(w - 260, 40, 220, 220);
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
        }
        g.setColor(ThemeTokens.withAlpha(ThemeTokens.BRASS, 130));
        g.drawRect(18, 18, Math.max(0, w - 37), Math.max(0, h - 37));
        g.dispose();
    }
}
