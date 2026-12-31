package com.dsg.corsarios.java2d.screens;

import com.dsg.corsarios.app.GameSession;
import com.dsg.corsarios.core.config.GameConfig;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;

/**
 * Tela central greybox (F1-S1): placeholder vazio do jogo dentro do host.
 * Mostra titulo e status da carga/validacao da config e do layout_01. Sem timers nem recursos
 * nativos; segura para instanciar em ambiente headless.
 */
public final class MainPanel extends JPanel {

    private static final Color BG = new Color(0x14202A);
    private static final Color PANEL = new Color(0x1E2E3A);
    private static final Color INK = new Color(0xF4EBD9);
    private static final Color MUTED = new Color(0x9FB2BF);
    private static final Color OK = new Color(0x7BE38E);
    private static final Color ERROR = new Color(0xFF5B4A);

    private final JLabel statusLabel = new JLabel();
    private final JLabel detailLabel = new JLabel();
    private GameSession session;

    public MainPanel(GameSession session) {
        super(new BorderLayout());
        setBackground(BG);
        setPreferredSize(new Dimension(960, 640));
        setBorder(BorderFactory.createEmptyBorder(24, 24, 24, 24));

        JPanel card = new JPanel();
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBackground(PANEL);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xF2A541), 2),
                BorderFactory.createEmptyBorder(28, 32, 28, 32)));

        JLabel title = new JLabel("Corsários vs Bucaneiros");
        title.setForeground(INK);
        title.setFont(new Font(Font.SERIF, Font.BOLD, 34));
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Estratégia tática naval em turnos — greybox Fase 1");
        subtitle.setForeground(MUTED);
        subtitle.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 15));
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        statusLabel.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 15));
        statusLabel.setAlignmentX(CENTER_ALIGNMENT);
        statusLabel.setHorizontalAlignment(SwingConstants.CENTER);

        detailLabel.setForeground(MUTED);
        detailLabel.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        detailLabel.setAlignmentX(CENTER_ALIGNMENT);
        detailLabel.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(Box.createVerticalGlue());
        card.add(title);
        card.add(Box.createVerticalStrut(8));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(28));
        card.add(statusLabel);
        card.add(Box.createVerticalStrut(10));
        card.add(detailLabel);
        card.add(Box.createVerticalGlue());

        JPanel center = new JPanel(new GridBagLayout());
        center.setBackground(BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weightx = 1;
        gbc.weighty = 1;
        center.add(card, gbc);

        add(center, BorderLayout.CENTER);
        setSession(session);
    }

    /** Atualiza o painel com a sessao atual (nao recarrega nada nem altera estado de dominio). */
    public void setSession(GameSession session) {
        this.session = session;
        refresh();
    }

    /** Re-exibe o estado atual (chamado em @OnChange quando a tela volta a ficar visivel). */
    public void refresh() {
        if (session != null && session.ok()) {
            GameConfig cfg = session.config();
            statusLabel.setForeground(OK);
            statusLabel.setText("Configuração válida · configHash "
                    + shortHash(session.configResult().configHash()));
            detailLabel.setText(session.statusSummary());
        } else {
            statusLabel.setForeground(ERROR);
            statusLabel.setText("Configuração inválida — a partida não pode iniciar");
            String summary = session == null ? "sessao ausente" : session.errorSummary();
            detailLabel.setText("<html><div style='width:520px;text-align:center'>"
                    + escapeHtml(summary) + "</div></html>");
        }
        revalidate();
        repaint();
    }

    public boolean configOk() {
        return session != null && session.ok();
    }

    /** Libera recursos (F1-S1: nenhum recurso vivo; mantido para o contrato de ciclo de vida). */
    public void dispose() {
        session = null;
    }

    private static String shortHash(String hash) {
        if (hash == null || hash.isEmpty()) {
            return "-";
        }
        return hash.substring(0, Math.min(12, hash.length()));
    }

    private static String escapeHtml(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\n", "<br>");
    }
}
