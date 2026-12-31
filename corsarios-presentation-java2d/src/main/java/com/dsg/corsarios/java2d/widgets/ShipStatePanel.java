package com.dsg.corsarios.java2d.widgets;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.ArenaShipState;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.ArenaMovementRules;
import com.dsg.corsarios.java2d.Textos;
import com.dsg.corsarios.java2d.theme.ThemeTokens;

import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.TitledBorder;
import java.awt.BorderLayout;
import java.awt.Dimension;

/**
 * Mesa Aberta — subconjunto F1 (GDD §I.3 / CA-F1-12): painel compacto, SOMENTE LEITURA, com
 * informacao publica do navio selecionado/passado o mouse. Nao altera estado, nao chama comando.
 * No Tabuleiro o chamador so passa navios visiveis pela visao do jogador do turno; na Arena
 * todos sao publicos.
 */
public final class ShipStatePanel extends JPanel {

    private final JTextArea area = new JTextArea();
    private String shipId;

    public ShipStatePanel() {
        super(new BorderLayout());
        setBackground(ThemeTokens.PANEL);
        setPreferredSize(new Dimension(300, 320));
        setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(ThemeTokens.BRASS, 1, true),
                "Mesa Aberta", TitledBorder.LEFT, TitledBorder.TOP,
                ThemeTokens.sans(13, java.awt.Font.BOLD), ThemeTokens.BRASS));
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setBackground(ThemeTokens.PANEL);
        area.setForeground(ThemeTokens.INK);
        area.setFont(ThemeTokens.sans(13, java.awt.Font.PLAIN));
        area.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        area.setText("Passe o mouse ou selecione um navio visível.");
        JScrollPane scroll = new JScrollPane(area);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setBackground(ThemeTokens.PANEL);
        scroll.getViewport().setBackground(ThemeTokens.PANEL);
        add(scroll, BorderLayout.CENTER);
    }

    public String shipId() {
        return shipId;
    }

    /** Conteudo textual atual (para testes e acessibilidade). */
    public String text() {
        return area.getText();
    }

    public void showShip(MatchState state, GameConfig config, String newShipId) {
        this.shipId = newShipId;
        if (state == null || config == null || newShipId == null) {
            area.setText("Passe o mouse ou selecione um navio visível.");
            return;
        }
        ShipState ship = state.findShip(newShipId).orElse(null);
        if (ship == null) {
            area.setText("Navio não encontrado.");
            return;
        }
        area.setText(buildText(state, config, ship));
        area.setCaretPosition(0);
    }

    public void clear() {
        showShip(null, null, null);
    }

    /** Monta o texto publico do navio (funcao pura, testavel headless). */
    public static String buildText(MatchState state, GameConfig config, ShipState ship) {
        StringBuilder sb = new StringBuilder();
        GameConfig.ShipSpec spec = config.ships().get(ship.classId());
        String className = spec != null ? spec.name() : ship.classId();
        sb.append(ship.name()).append(" — ").append(className).append('\n');
        sb.append(Textos.jogador(ship.owner()));
        if (ship.sunk()) {
            sb.append(" · AFUNDADO");
        }
        sb.append('\n');
        sb.append("Casco: ").append(ship.hull()).append('/').append(ship.hullMax())
                .append("   Velame: ").append(ship.sail()).append('/').append(ship.sailMax()).append('\n');
        sb.append("Proa: ").append(Textos.direcao(ship.bowHeading())).append('\n');

        ArenaShipState as = state.arena() == null ? null : state.arena().findShip(ship.id()).orElse(null);
        sb.append("Armas:\n");
        if (ship.weaponIds().isEmpty()) {
            sb.append("  — nenhuma\n");
        } else {
            for (int i = 0; i < ship.weaponIds().size(); i++) {
                String weaponId = ship.weaponIds().get(i);
                sb.append("  ").append(i + 1).append(". ").append(Textos.nomeArma(config, weaponId)).append(" — ");
                if (as == null) {
                    sb.append("disponível");
                } else {
                    boolean fired = i < as.weaponFiredThisTurn().size() && as.weaponFiredThisTurn().get(i);
                    sb.append(fired ? "JÁ DISPARADA" : "disponível");
                }
                sb.append('\n');
            }
        }
        sb.append("Habilidades:\n");
        if (ship.skillIds().isEmpty()) {
            sb.append("  — nenhuma\n");
        } else {
            for (int i = 0; i < ship.skillIds().size(); i++) {
                String skillId = ship.skillIds().get(i);
                sb.append("  ").append(i + 1).append(". ").append(Textos.nomeSkill(config, skillId)).append(" — ");
                if (as == null) {
                    sb.append("disponível na arena");
                } else if ("manobra_evasao".equals(skillId)) {
                    sb.append(as.evasionUsedThisTurn() ? "usada neste turno" : "disponível");
                } else {
                    sb.append("não disponível na Fase 1");
                }
                sb.append('\n');
            }
        }
        if (as == null) {
            sb.append("Evasão: — (somente arena)\n");
            sb.append("Brace: — (somente arena)\n");
        } else {
            sb.append("Evasão: ").append(as.evasionActive() ? "ATIVA (+"
                    + com.dsg.corsarios.core.rules.DamageCalculator.evasionDefense(config) + " Defesa)" : "inativa")
                    .append(as.evasionUsedThisTurn() ? " · usada neste turno" : "").append('\n');
            sb.append("Brace: ").append(as.braceCharges()).append(" carga(s)");
            if (spec != null) {
                sb.append(" (cada carga reduz ").append(config.combat().bracePerCharge()).append(" de dano)");
            }
            sb.append('\n');
        }
        sb.append("Bônus: ");
        if (ship.missionBonuses().isEmpty()) {
            sb.append("nenhum\n");
        } else {
            java.util.List<String> labels = new java.util.ArrayList<>();
            for (String bonus : ship.missionBonuses()) {
                if ("polvora".equals(bonus)) {
                    labels.add("Pólvora (+" + Textos.percentual(config.combat().powderFactor() - 1.0)
                            + " dano de arma na próxima arena)");
                } else {
                    labels.add(Textos.nomeMissao(config, bonus));
                }
            }
            sb.append(String.join(", ", labels)).append('\n');
        }
        if (as != null && spec != null) {
            int paTotal = ArenaMovementRules.paTotal(spec, as.apBonus());
            int paMoveRestante = Math.max(0, Math.min(as.apMoveMax() - as.movementSpent(), as.apRemaining()));
            sb.append("PA: ").append(as.apRemaining()).append('/').append(paTotal)
                    .append(" · movimento restante: ").append(paMoveRestante).append('\n');
            sb.append("Giro grátis: ").append(as.freeRotationUsed() ? "já usado" : "disponível")
                    .append(as.activatedThisTurn() ? " · ativado neste turno" : " · não ativado").append('\n');
        }
        return sb.toString();
    }
}
