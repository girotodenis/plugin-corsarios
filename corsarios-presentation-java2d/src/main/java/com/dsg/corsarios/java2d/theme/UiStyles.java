package com.dsg.corsarios.java2d.theme;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;

/** Estilos Swing greybox reutilizados pelas telas (fundo escuro, texto creme, borda de latao). */
public final class UiStyles {

    private UiStyles() {
    }

    public static JPanel panel() {
        JPanel p = new JPanel();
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
        JButton b = new JButton(text);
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
        JButton b = new JButton(text);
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
}
