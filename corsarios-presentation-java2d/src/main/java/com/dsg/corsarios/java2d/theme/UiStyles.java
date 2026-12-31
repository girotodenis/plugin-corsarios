package com.dsg.corsarios.java2d.theme;

import com.dsg.corsarios.java2d.assets.ArtAssets;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/** Estilos Swing greybox reutilizados pelas telas (fundo escuro, texto creme, borda de latao). */
public final class UiStyles {

    private UiStyles() {
    }

    public static JPanel panel() {
        JPanel p = new ArtPanel();
        p.setBackground(ThemeTokens.PANEL);
        return p;
    }

    public static void applyScreen(JPanel panel) {
        panel.setBackground(ThemeTokens.SEA_DEEP);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
    }

    public static JLabel label(String text, Color color, Font font) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(font);
        return label;
    }

    public static JButton button(String text, Color accent) {
        JButton b = new ArtButton(text, "contorno");
        b.setBackground(ThemeTokens.PANEL_ALT);
        b.setForeground(accent);
        b.setFont(ThemeTokens.sans(13, Font.BOLD));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 1, true),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        return b;
    }

    public static JButton primaryButton(String text) {
        JButton b = new ArtButton(text, "latao");
        b.setBackground(ThemeTokens.BRASS);
        b.setForeground(ThemeTokens.CHARCOAL);
        b.setFont(ThemeTokens.sans(14, Font.BOLD));
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeTokens.CHARCOAL, 1, true),
                BorderFactory.createEmptyBorder(8, 18, 8, 18)));
        return b;
    }

    public static TitledBorder titledBorder(String title) {
        return BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ThemeTokens.BRASS, 1, true),
                title, TitledBorder.LEFT, TitledBorder.TOP, ThemeTokens.sans(13, Font.BOLD), ThemeTokens.BRASS);
    }

    public static void textArea(javax.swing.JTextArea area) {
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(ThemeTokens.PANEL);
        area.setForeground(ThemeTokens.INK);
        area.setFont(ThemeTokens.sans(12, Font.PLAIN));
    }

    /** Painel com fundo 9-slice do kit de UI; cai para o preenchimento liso se a arte faltar. */
    private static final class ArtPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics graphics) {
            BufferedImage bg = ArtAssets.panel("dark");
            if (bg == null) {
                super.paintComponent(graphics);
                return;
            }
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            ArtAssets.drawNineSlice(g, bg, 0, 0, getWidth(), getHeight(), 28);
            g.dispose();
        }
    }

    /** Botao com arte do kit (latao/contorno/icone) por estado; texto/insets continuam Swing. */
    private static final class ArtButton extends JButton {
        private final String kind;

        ArtButton(String text, String kind) {
            super(text);
            this.kind = kind;
            setContentAreaFilled(false);
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            String state = !isEnabled() ? "desabilitado"
                    : getModel().isPressed() ? "pressionado"
                    : getModel().isRollover() ? "ativo" : "normal";
            BufferedImage bg = ArtAssets.button(kind, state);
            if (bg != null) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
                int corner = Math.max(10, Math.min(26, getHeight() / 2 - 4));
                ArtAssets.drawNineSlice(g, bg, 0, 0, getWidth(), getHeight(), corner);
                g.dispose();
            } else {
                java.awt.Graphics2D g = (java.awt.Graphics2D) graphics.create();
                g.setColor(getBackground());
                g.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g.dispose();
            }
            // pinta apenas texto/icone/foco (sem o fundo do BasicButtonUI)
            super.paintComponent(graphics);
        }
    }
}
