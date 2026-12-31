package com.dsg.corsarios.java2d.theme;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.font.TextAttribute;
import java.util.Map;

/**
 * Tokens de tema da apresentacao greybox (Guia de Arte §2/§7/§10). Cores em HEX da paleta
 * oficial; tipografia com fallbacks logicos do sistema (DejaVu/Liberation/Sans) para nao exigir
 * fontes empacotadas na F1. Nenhum numero de regra vive aqui: apenas estilo.
 */
public final class ThemeTokens {

    // Base do mundo
    public static final Color SEA_DEEP = new Color(0x0E2A3A);
    public static final Color SEA_DEEP_DARK = new Color(0x081A25);
    public static final Color SEA_SHALLOW = new Color(0x16465A);
    public static final Color FOAM = new Color(0x2A7C8C);
    public static final Color WOOD_DARK = new Color(0x6B4226);
    public static final Color WOOD_LIGHT = new Color(0x8C5A34);
    public static final Color CHARCOAL = new Color(0x26201E);
    public static final Color PARCHMENT = new Color(0xF4EBD9);

    // Identidade/faction
    public static final Color CORSAIR = new Color(0x1E3A6D);
    public static final Color CORSAIR_SAIL = new Color(0xEDE3C8);
    public static final Color BUCCANEER = new Color(0xA63232);
    public static final Color BUCCANEER_SAIL = new Color(0xC9B79A);
    public static final Color STONE = new Color(0x6E7A75);
    public static final Color SAND = new Color(0xD6BE8E);
    public static final Color MIST = new Color(0xB8C9C6);

    // Feedback tatico
    public static final Color ALLY = new Color(0x5FE3D6);
    public static final Color ENEMY = new Color(0xFF5B4A);
    public static final Color PA_AVAILABLE = new Color(0x7BE38E);
    public static final Color PA_SPENT = new Color(0x69777E);
    public static final Color AMBER = new Color(0xF2A541);
    public static final Color DAMAGE = new Color(0xFF5B4A);
    public static final Color FIRE = new Color(0xE85D2A);
    public static final Color BRASS = new Color(0xD4A03C);
    public static final Color BRASS_DARK = new Color(0x7A5C1E);
    public static final Color DISABLED = new Color(0x69777E);
    public static final Color LIGHTHOUSE_LIGHT = new Color(0xF6E2A0);
    public static final Color THREAT_VIOLET = new Color(0xC879E8);

    // Painéis
    public static final Color PANEL = new Color(0x122C3C);
    public static final Color PANEL_ALT = new Color(0x1A3A4C);
    public static final Color INK = PARCHMENT;
    public static final Color MUTED = new Color(0x9FB2BF);

    private ThemeTokens() {
    }

    /** Fonte sans-serif (fallback logico do sistema: DejaVu Sans/Liberation Sans). */
    public static Font sans(int size, int style) {
        return new Font(Font.SANS_SERIF, style, size);
    }

    public static Font serif(int size, int style) {
        return new Font(Font.SERIF, style, size);
    }

    public static Font mono(int size, int style) {
        return new Font(Font.MONOSPACED, style, size);
    }

    /** Fonte com kerning/tracking leve para titulos (equivalente simples a Barlow/Cinzel). */
    public static Font title(int size) {
        Font base = new Font(Font.SERIF, Font.BOLD, size);
        return base.deriveFont(Map.of(TextAttribute.TRACKING, 0.04f));
    }

    public static Color withAlpha(Color color, int alpha) {
        return new Color(color.getRed(), color.getGreen(), color.getBlue(), Math.max(0, Math.min(255, alpha)));
    }

    public static BasicStroke stroke(float width) {
        return new BasicStroke(width, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    }

    public static BasicStroke dashed(float width, float dash, float gap) {
        return new BasicStroke(width, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f,
                new float[]{dash, gap}, 0f);
    }

    /** Cor de preenchimento do casco pelo jogador (identidade de faccao no greybox). */
    public static Color factionFill(int player) {
        return player == 0 ? CORSAIR : BUCCANEER;
    }

    public static Color factionSail(int player) {
        return player == 0 ? CORSAIR_SAIL : BUCCANEER_SAIL;
    }
}
