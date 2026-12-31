package com.dsg.corsarios.java2d.widgets;

import com.dsg.corsarios.java2d.assets.ArtAssets;
import com.dsg.corsarios.java2d.theme.ThemeTokens;

import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

/**
 * Pips de PA no estilo do Guia de Arte (§2/§7): bala de canhao preenchida (verde #7BE38E) para
 * PA disponivel e vazada cinza (#69777E) para PA gasto. Forma + cor, nunca so cor.
 */
public final class ApPips extends JComponent {

    private int total;
    private int available;

    public ApPips() {
        setOpaque(false);
        setPreferredSize(new Dimension(150, 22));
    }

    public void setValues(int total, int available) {
        this.total = Math.max(0, total);
        this.available = Math.max(0, Math.min(total, available));
        repaint();
    }

    public int total() {
        return total;
    }

    public int available() {
        return available;
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int r = 8;
        int step = 20;
        int x = r + 2;
        int cy = getHeight() / 2;
        BufferedImage pipAvail = ArtAssets.pip("disponivel");
        BufferedImage pipSpent = ArtAssets.pip("gasto");
        for (int i = 0; i < total; i++) {
            boolean filled = i < available;
            BufferedImage pip = filled ? pipAvail : pipSpent;
            if (pip != null) {
                int size = 20;
                ArtAssets.drawFit(g, pip, x - size / 2.0, cy - size / 2.0, size, size, filled ? 1f : 0.8f);
            } else if (filled) {
                g.setColor(ThemeTokens.PA_AVAILABLE);
                g.fillOval(x - r, cy - r, r * 2, r * 2);
                g.setColor(ThemeTokens.CHARCOAL);
                g.drawOval(x - r, cy - r, r * 2, r * 2);
            } else {
                g.setColor(ThemeTokens.PA_SPENT);
                g.fillOval(x - r, cy - r, r * 2, r * 2);
                g.setColor(ThemeTokens.PANEL);
                g.fillOval(x - r + 3, cy - r + 3, (r - 3) * 2, (r - 3) * 2);
            }
            x += step;
        }
        if (total == 0) {
            g.setColor(ThemeTokens.MUTED);
            g.setFont(ThemeTokens.sans(12, Font.PLAIN));
            g.drawString("sem PA", 2, cy + 4);
        }
        g.dispose();
    }
}
