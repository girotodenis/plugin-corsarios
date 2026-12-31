package com.dsg.corsarios.java2d.screens;

import com.dsg.corsarios.core.command.BuildFleet;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.rules.FleetValidator;
import com.dsg.corsarios.java2d.assets.ArtAssets;
import com.dsg.corsarios.java2d.ScreenActions;
import com.dsg.corsarios.java2d.Textos;
import com.dsg.corsarios.java2d.theme.ThemeTokens;
import com.dsg.corsarios.java2d.theme.UiStyles;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.ImageIcon;
import javax.swing.JScrollPane;
import javax.swing.plaf.basic.BasicComboBoxUI;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Tela 2 — Montagem de Frota (greybox F1, CA-F1-01): Jogador 1 monta e confirma, depois o
 * Jogador 2 (hotseat). 1–5 navios, 4 cascos, orcamento 100 pts, armas/skills do subconjunto F1
 * (Canhao Leve, Morteiro, Manobra de Evasao). A validacao usa {@link FleetValidator} do core; a
 * tela so envia {@code BuildFleet} — nunca muta o estado.
 */
public final class FleetBuilderPanel extends JPanel {

    private final ScreenActions actions;
    private final GameConfig config;
    private final List<Draft> drafts = new ArrayList<>();
    private final JLabel titleLabel = new JLabel(" ");
    private final JLabel budgetLabel = new JLabel(" ");
    private final JLabel errorsLabel = new JLabel(" ");
    private final BudgetBar budgetBar = new BudgetBar();
    private final JPanel cardsPanel = new JPanel();
    private final JPanel addButtonsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
    private int buildingPlayer = -1;
    private boolean rebuilding;

    private static final class Draft {
        final String classId;
        final String[] weapons;
        final String[] skills;

        Draft(String classId, GameConfig.ShipSpec spec) {
            this.classId = classId;
            this.weapons = new String[spec.slotsWeapons()];
            this.skills = new String[spec.slotsSkills()];
            java.util.Arrays.fill(weapons, "");
            java.util.Arrays.fill(skills, "");
        }

        FleetValidator.ShipSelection toSelection() {
            List<String> w = new ArrayList<>();
            for (String id : weapons) {
                if (id != null && !id.isBlank()) {
                    w.add(id);
                }
            }
            List<String> s = new ArrayList<>();
            for (String id : skills) {
                if (id != null && !id.isBlank()) {
                    s.add(id);
                }
            }
            return new FleetValidator.ShipSelection(classId, w, s);
        }
    }

    public FleetBuilderPanel(ScreenActions actions) {
        super(new BorderLayout(8, 8));
        this.actions = actions;
        this.config = actions.controller().config();
        UiStyles.applyScreen(this);

        JPanel north = new JPanel();
        north.setOpaque(false);
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        titleLabel.setFont(ThemeTokens.sans(20, Font.BOLD));
        titleLabel.setForeground(ThemeTokens.PARCHMENT);
        titleLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel budgetRow = new JPanel(new BorderLayout(10, 0));
        budgetRow.setOpaque(false);
        budgetRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        budgetRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 30));
        budgetLabel.setFont(ThemeTokens.sans(13, Font.BOLD));
        budgetLabel.setForeground(ThemeTokens.LIGHTHOUSE_LIGHT);
        budgetBar.setPreferredSize(new Dimension(460, 18));
        budgetRow.add(budgetLabel, BorderLayout.WEST);
        budgetRow.add(budgetBar, BorderLayout.CENTER);
        north.add(titleLabel);
        north.add(Box.createVerticalStrut(6));
        north.add(budgetRow);
        add(north, BorderLayout.NORTH);

        cardsPanel.setLayout(new BoxLayout(cardsPanel, BoxLayout.Y_AXIS));
        cardsPanel.setOpaque(false);
        JScrollPane scroll = new JScrollPane(cardsPanel);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getViewport().setBackground(ThemeTokens.SEA_DEEP);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);

        JPanel south = new JPanel();
        south.setOpaque(false);
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
        addButtonsPanel.setOpaque(false);
        addButtonsPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        errorsLabel.setFont(ThemeTokens.sans(13, Font.BOLD));
        errorsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        errorsLabel.setForeground(ThemeTokens.AMBER);
        JPanel actionsRow = new JPanel(new BorderLayout());
        actionsRow.setOpaque(false);
        actionsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionsRow.add(errorsLabel, BorderLayout.CENTER);
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        buttons.setOpaque(false);
        JButton clear = UiStyles.button("Limpar", ThemeTokens.PARCHMENT);
        clear.addActionListener(e -> clearDrafts());
        JButton ready = UiStyles.primaryButton("Pronto");
        ready.addActionListener(e -> submitCurrent());
        buttons.add(clear);
        buttons.add(ready);
        actionsRow.add(buttons, BorderLayout.EAST);
        south.add(addButtonsPanel);
        south.add(errorsLabel);
        south.add(Box.createVerticalStrut(4));
        south.add(actionsRow);
        add(south, BorderLayout.SOUTH);

        buildAddButtons();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        BufferedImage bg = ArtAssets.background("menu");
        if (bg == null) {
            return;
        }
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        ArtAssets.drawCover(g, bg, 0, 0, getWidth(), getHeight());
        ArtAssets.scrim(g, 0, 0, getWidth(), getHeight(), ThemeTokens.SEA_DEEP_DARK, 225, 240);
        g.dispose();
    }

    private void buildAddButtons() {
        addButtonsPanel.removeAll();
        JLabel hint = UiStyles.label("Adicionar navio:", ThemeTokens.MUTED, ThemeTokens.sans(12, Font.PLAIN));
        addButtonsPanel.add(hint);
        for (String classId : config.ships().keySet()) {
            GameConfig.ShipSpec spec = config.ships().get(classId);
            JButton b = UiStyles.button(spec.name() + " · " + spec.cost() + " pts", ThemeTokens.BRASS);
            BufferedImage sprite = ArtAssets.ship(classId, 0, Direction.SE);
            if (sprite != null) {
                b.setIcon(new ImageIcon(scaleImage(sprite, 30, 30)));
                b.setIconTextGap(6);
            }
            b.addActionListener(e -> addShip(classId));
            addButtonsPanel.add(b);
        }
        addButtonsPanel.revalidate();
        addButtonsPanel.repaint();
    }

    /** Atualiza a tela para o estado atual (reconstroi a montagem ao trocar de jogador). */
    public void update(MatchState state, String logLine) {
        if (state == null) {
            return;
        }
        int player = state.fleetOf(0).isEmpty() ? 0 : 1;
        if (player != buildingPlayer) {
            buildingPlayer = player;
            drafts.clear();
            titleLabel.setText("Montagem de Frota — " + Textos.jogador(buildingPlayer)
                    + " · monte 1 a 5 navios com até " + FleetValidator.MAX_BUDGET + " pts (J1 monta, depois J2)");
            rebuildCards();
            addButtonsPanel.setVisible(true);
        }
        if (logLine != null && !logLine.isBlank() && !logLine.startsWith("Frota")) {
            errorsLabel.setForeground(ThemeTokens.AMBER);
            errorsLabel.setText(logLine);
        }
        refreshSummary();
        revalidate();
        repaint();
    }

    public int buildingPlayer() {
        return buildingPlayer;
    }

    public int draftCount() {
        return drafts.size();
    }

    /** Adiciona um casco do catalogo (respeita 5 navios). */
    public boolean addShip(String classId) {
        GameConfig.ShipSpec spec = config.ships().get(classId);
        if (spec == null) {
            showError("Casco inexistente: " + classId);
            return false;
        }
        if (drafts.size() >= FleetValidator.MAX_SHIPS) {
            showError("Máximo de " + FleetValidator.MAX_SHIPS + " navios por frota.");
            return false;
        }
        drafts.add(new Draft(classId, spec));
        rebuildCards();
        refreshSummary();
        return true;
    }

    public void removeShip(int index) {
        if (index >= 0 && index < drafts.size()) {
            drafts.remove(index);
            rebuildCards();
            refreshSummary();
        }
    }

    public void setWeapon(int shipIndex, int slot, String weaponId) {
        if (shipIndex < 0 || shipIndex >= drafts.size()) {
            return;
        }
        Draft d = drafts.get(shipIndex);
        if (slot >= 0 && slot < d.weapons.length) {
            d.weapons[slot] = weaponId == null ? "" : weaponId;
        }
        rebuildCards();
        refreshSummary();
        revalidate();
        repaint();
    }

    public void setSkill(int shipIndex, int slot, String skillId) {
        if (shipIndex < 0 || shipIndex >= drafts.size()) {
            return;
        }
        Draft d = drafts.get(shipIndex);
        if (slot >= 0 && slot < d.skills.length) {
            d.skills[slot] = skillId == null ? "" : skillId;
        }
        rebuildCards();
        refreshSummary();
        revalidate();
        repaint();
    }

    public List<FleetValidator.ShipSelection> selections() {
        List<FleetValidator.ShipSelection> out = new ArrayList<>(drafts.size());
        for (Draft d : drafts) {
            out.add(d.toSelection());
        }
        return out;
    }

    public FleetValidator.FleetValidationResult validation() {
        return FleetValidator.validate(selections(), config);
    }

    public void clearDrafts() {
        drafts.clear();
        rebuildCards();
        refreshSummary();
    }

    /** Valida com o core e envia {@code BuildFleet} se a frota estiver valida. */
    public boolean submitCurrent() {
        if (buildingPlayer < 0 || buildingPlayer > 1) {
            return false;
        }
        FleetValidator.FleetValidationResult result = validation();
        if (!result.ok()) {
            showError("Frota inválida: " + result.errorSummary());
            return false;
        }
        boolean sent = actions.submit(new BuildFleet(buildingPlayer, selections()));
        if (sent) {
            errorsLabel.setForeground(ThemeTokens.PA_AVAILABLE);
            errorsLabel.setText("Frota do J" + (buildingPlayer + 1) + " confirmada (" + result.totalCost() + " pts).");
        }
        return sent;
    }

    public void showRejection(String message) {
        showError(message);
    }

    private void showError(String message) {
        errorsLabel.setForeground(ThemeTokens.DAMAGE);
        errorsLabel.setText(message);
    }

    private void refreshSummary() {
        if (buildingPlayer < 0) {
            return;
        }
        FleetValidator.FleetValidationResult result = validation();
        int spent = result.totalCost();
        budgetBar.setSpent(spent);
        budgetLabel.setText("Pontos: " + spent + " / " + FleetValidator.MAX_BUDGET
                + " · navios: " + drafts.size() + "/" + FleetValidator.MAX_SHIPS);
        if (result.ok()) {
            errorsLabel.setForeground(ThemeTokens.PA_AVAILABLE);
            errorsLabel.setText("Frota válida (" + spent + " pts). Clique Pronto para confirmar.");
        } else if (drafts.isEmpty()) {
            errorsLabel.setForeground(ThemeTokens.MUTED);
            errorsLabel.setText("Adicione ao menos 1 navio e instale ao menos 1 arma por navio.");
        } else {
            errorsLabel.setForeground(ThemeTokens.AMBER);
            errorsLabel.setText(String.join(" · ", result.errors()));
        }
        revalidate();
        repaint();
    }

    private void rebuildCards() {
        rebuilding = true;
        cardsPanel.removeAll();
        for (int i = 0; i < drafts.size(); i++) {
            JComponent card = buildDraftCard(i);
            card.setMaximumSize(new Dimension(Integer.MAX_VALUE, card.getPreferredSize().height));
            cardsPanel.add(card);
            cardsPanel.add(Box.createVerticalStrut(8));
        }
        cardsPanel.add(Box.createVerticalGlue());
        cardsPanel.revalidate();
        cardsPanel.repaint();
        rebuilding = false;
    }

    private JComponent buildDraftCard(int index) {
        Draft draft = drafts.get(index);
        GameConfig.ShipSpec spec = config.ships().get(draft.classId);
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
                g.setComposite(java.awt.AlphaComposite.getInstance(java.awt.AlphaComposite.SRC_OVER, 0.86f));
                ArtAssets.drawNineSlice(g, bg, 0, 0, getWidth(), getHeight(), 26);
                g.dispose();
            }
        };
        card.setOpaque(false);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(UiStyles.titledBorder("Navio " + (index + 1) + " — " + spec.name()
                + " (" + spec.cost() + " pts · PA " + spec.apBase() + " · Casco " + spec.hull()
                + " · Velame " + spec.sail() + " · Mov " + spec.boardMove() + ")"));
        card.setAlignmentX(Component.LEFT_ALIGNMENT);

        BufferedImage shipSprite = ArtAssets.ship(draft.classId, buildingPlayer == 1 ? 1 : 0, Direction.SE);
        if (shipSprite != null) {
            JLabel preview = new JLabel(new ImageIcon(scaleImage(shipSprite, 92, 92)));
            preview.setAlignmentX(Component.LEFT_ALIGNMENT);
            preview.setToolTipText(spec.name());
            card.add(preview);
        }
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 4));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        for (int slot = 0; slot < draft.weapons.length; slot++) {
            row.add(UiStyles.label("Arma " + (slot + 1) + ":", ThemeTokens.MUTED, ThemeTokens.sans(12, Font.PLAIN)));
            JComboBox<String> combo = new JComboBox<>();
            combo.addItem("—");
            for (String weaponId : List.of("canhao_leve", "morteiro")) {
                GameConfig.WeaponSpec ws = config.weapons().get(weaponId);
                if (ws != null) {
                    combo.addItem(ws.name());
                }
            }
            String current = draft.weapons[slot] == null ? "" : draft.weapons[slot];
            combo.setSelectedItem("".equals(current) ? "—" : Textos.nomeArma(config, current));
            int shipIndex = index;
            int slotIndex = slot;
            combo.addActionListener(e -> {
                if (rebuilding) {
                    return;
                }
                String selected = (String) combo.getSelectedItem();
                String id = "—".equals(selected) || selected == null ? "" : idForWeaponName(selected);
                drafts.get(shipIndex).weapons[slotIndex] = id;
                refreshSummary();
            });
            styleCombo(combo);
            row.add(combo);
        }
        for (int slot = 0; slot < draft.skills.length; slot++) {
            row.add(UiStyles.label("Skill " + (slot + 1) + ":", ThemeTokens.MUTED, ThemeTokens.sans(12, Font.PLAIN)));
            JComboBox<String> combo = new JComboBox<>();
            combo.addItem("—");
            GameConfig.SkillSpec ev = config.skills().get("manobra_evasao");
            if (ev != null) {
                combo.addItem(ev.name());
            }
            String current = draft.skills[slot] == null ? "" : draft.skills[slot];
            combo.setSelectedItem("".equals(current) ? "—" : Textos.nomeSkill(config, current));
            int shipIndex = index;
            int slotIndex = slot;
            combo.addActionListener(e -> {
                if (rebuilding) {
                    return;
                }
                String selected = (String) combo.getSelectedItem();
                drafts.get(shipIndex).skills[slotIndex] = "—".equals(selected) || selected == null
                        ? "" : "manobra_evasao";
                refreshSummary();
            });
            styleCombo(combo);
            row.add(combo);
        }
        JButton remove = UiStyles.button("Remover", ThemeTokens.ENEMY);
        remove.addActionListener(e -> removeShip(index));
        row.add(remove);
        card.add(row);
        return card;
    }

    /** Combo escuro com seta visivel em latão (o Metal padrao desenha seta escura sobre painel escuro). */
    private static void styleCombo(JComboBox<String> combo) {
        combo.setBackground(ThemeTokens.PANEL_ALT);
        combo.setForeground(ThemeTokens.INK);
        combo.setFont(ThemeTokens.sans(12, Font.PLAIN));
        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton b = new JButton("▾");
                b.setBackground(ThemeTokens.PANEL_ALT);
                b.setForeground(ThemeTokens.BRASS);
                b.setFont(ThemeTokens.sans(12, Font.BOLD));
                b.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                b.setFocusable(false);
                return b;
            }
        });
        combo.setBorder(BorderFactory.createLineBorder(ThemeTokens.BRASS_DARK, 1));
    }

    private String idForWeaponName(String name) {
        for (var e : config.weapons().entrySet()) {
            if (e.getValue().name().equals(name)) {
                return e.getKey();
            }
        }
        return "";
    }

    private static BufferedImage scaleImage(BufferedImage src, int maxW, int maxH) {
        if (src == null) {
            return null;
        }
        double scale = Math.min(maxW / (double) src.getWidth(), maxH / (double) src.getHeight());
        int w = Math.max(1, (int) Math.round(src.getWidth() * scale));
        int h = Math.max(1, (int) Math.round(src.getHeight() * scale));
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    /** Barra de orcamento 0..MAX_BUDGET (verde ok, ambar perto do limite, coral acima). */
    private static final class BudgetBar extends JComponent {
        private int spent;

        void setSpent(int spent) {
            this.spent = spent;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g.setColor(ThemeTokens.SEA_DEEP_DARK);
            g.fillRoundRect(0, 0, w, h, 8, 8);
            double ratio = Math.min(1.0, spent / (double) FleetValidator.MAX_BUDGET);
            Color fill = spent > FleetValidator.MAX_BUDGET ? ThemeTokens.DAMAGE
                    : ratio > 0.85 ? ThemeTokens.AMBER : ThemeTokens.PA_AVAILABLE;
            g.setColor(fill);
            g.fillRoundRect(2, 2, (int) Math.round((w - 4) * ratio), h - 4, 6, 6);
            g.setColor(ThemeTokens.BRASS);
            g.drawRoundRect(0, 0, w - 1, h - 1, 8, 8);
            g.dispose();
        }
    }
}
