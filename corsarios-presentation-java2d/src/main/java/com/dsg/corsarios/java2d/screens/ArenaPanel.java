package com.dsg.corsarios.java2d.screens;

import com.dsg.corsarios.core.command.EndActivation;
import com.dsg.corsarios.core.command.EndTurn;
import com.dsg.corsarios.core.command.FireWeapon;
import com.dsg.corsarios.core.command.MoveShip;
import com.dsg.corsarios.core.command.PlaceShip;
import com.dsg.corsarios.core.command.RotateShip;
import com.dsg.corsarios.core.command.UseSkill;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.ArenaEdge;
import com.dsg.corsarios.core.model.ArenaShipState;
import com.dsg.corsarios.core.model.ArenaState;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.ArenaMovementRules;
import com.dsg.corsarios.core.rules.DamageCalculator;
import com.dsg.corsarios.core.rules.WeaponRules;
import com.dsg.corsarios.java2d.ScreenActions;
import com.dsg.corsarios.java2d.assets.ArtAssets;
import com.dsg.corsarios.java2d.Textos;
import com.dsg.corsarios.java2d.render.ArenaRenderer;
import com.dsg.corsarios.java2d.render.Pathfinder;
import com.dsg.corsarios.java2d.render.TargetPreview;
import com.dsg.corsarios.java2d.theme.ThemeTokens;
import com.dsg.corsarios.java2d.theme.UiStyles;
import com.dsg.corsarios.java2d.widgets.ApPips;
import com.dsg.corsarios.java2d.widgets.DebugOverlayPanel;
import com.dsg.corsarios.java2d.widgets.ShipStatePanel;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tela 4 — Arena 12x12 (greybox F1-S6): implantacao (borda do defensor, zona de 3 fileiras,
 * proa em 8 direcoes), turnos/ativacoes, PA total x movimento, giro Q/E, selecao de arma e previa
 * (alcance, LoS, area 3x3, custo em PA, dano estimado via {@link TargetPreview} = mesmas regras
 * do core), Brace, Evasao, HUD da ficha do navio ativo e Mesa Aberta de qualquer navio.
 */
public final class ArenaPanel extends JPanel {

    private final ScreenActions actions;
    private final GameConfig config;
    private final ArenaRenderer renderer = new ArenaRenderer();
    private final ShipStatePanel shipStatePanel = new ShipStatePanel();
    private final DebugOverlayPanel debugOverlay = new DebugOverlayPanel();
    private final ApPips apPips = new ApPips();

    private final JLabel headerLabel = new JLabel(" ");
    private final JLabel shipCardLabel = new JLabel(" ");
    private final JLabel previewLabel = new JLabel(" ");
    private final JLabel statusLabel = new JLabel(" ");
    private final JPanel cardsRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
    private final JPanel deployPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
    private final Map<ArenaEdge, JButton> edgeButtons = new EnumMap<>(ArenaEdge.class);
    private final Map<Direction, JButton> proaButtons = new EnumMap<>(Direction.class);
    private final JButton rotateQButton = UiStyles.button("Girar ⟲ (Q)", ThemeTokens.PARCHMENT);
    private final JButton rotateEButton = UiStyles.button("Girar ⟳ (E)", ThemeTokens.PARCHMENT);
    private final JButton endActivationButton = UiStyles.button("Encerrar ativação (Espaço)", ThemeTokens.PARCHMENT);
    private final JButton endTurnButton = UiStyles.button("Encerrar turno (T)", ThemeTokens.PARCHMENT);
    private final JButton homeButton = UiStyles.button("Centrar (Home)", ThemeTokens.MUTED);
    private final JButton debugButton = UiStyles.button("Debug (F3)", ThemeTokens.MUTED);

    private MatchState state;
    private MatchPhase previousPhase;
    private long previousSeed = Long.MIN_VALUE;
    private String selectedShipId;
    private String hoveredShipId;
    private int weaponSlot = -1;
    private ArenaEdge deployEdge;
    private Direction deployProa = Direction.N;
    private Sector hoverCell;
    private TargetPreview.Preview preview;
    private Map<Sector, Integer> reachable = Map.of();
    private String lastLog = "";
    private boolean helpVisible;
    private boolean rebuildingCards;

    public ArenaPanel(ScreenActions actions) {
        super(new BorderLayout(8, 8));
        this.actions = actions;
        this.config = actions.controller().config();
        UiStyles.applyScreen(this);

        JPanel north = new JPanel();
        north.setOpaque(false);
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        headerLabel.setFont(ThemeTokens.sans(17, Font.BOLD));
        headerLabel.setForeground(ThemeTokens.PARCHMENT);
        headerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        shipCardLabel.setFont(ThemeTokens.sans(12, Font.PLAIN));
        shipCardLabel.setForeground(ThemeTokens.INK);
        shipCardLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        JPanel paRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        paRow.setOpaque(false);
        paRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        paRow.add(UiStyles.label("PA (total · disponível):", ThemeTokens.MUTED, ThemeTokens.sans(11, Font.PLAIN)));
        apPips.setPreferredSize(new Dimension(260, 20));
        paRow.add(apPips);
        north.add(headerLabel);
        north.add(Box.createVerticalStrut(2));
        north.add(shipCardLabel);
        north.add(paRow);
        add(north, BorderLayout.NORTH);

        add(renderer, BorderLayout.CENTER);

        JPanel east = new JPanel();
        east.setOpaque(false);
        east.setLayout(new BoxLayout(east, BoxLayout.Y_AXIS));
        previewLabel.setFont(ThemeTokens.sans(12, Font.BOLD));
        previewLabel.setForeground(ThemeTokens.LIGHTHOUSE_LIGHT);
        previewLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeTokens.BRASS_DARK, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        previewLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        previewLabel.setPreferredSize(new Dimension(320, 132));
        previewLabel.setMaximumSize(new Dimension(320, 160));
        previewLabel.setVerticalAlignment(JLabel.TOP);
        shipStatePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        debugOverlay.setAlignmentX(Component.LEFT_ALIGNMENT);
        east.add(previewLabel);
        east.add(Box.createVerticalStrut(6));
        east.add(shipStatePanel);
        east.add(Box.createVerticalStrut(6));
        east.add(debugOverlay);
        east.add(Box.createVerticalGlue());
        add(east, BorderLayout.EAST);

        JPanel south = new JPanel();
        south.setOpaque(false);
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
        cardsRow.setOpaque(false);
        cardsRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        deployPanel.setOpaque(false);
        deployPanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        // Controles de implantacao: borda e proa
        deployPanel.add(UiStyles.label("Borda do defensor:", ThemeTokens.MUTED, ThemeTokens.sans(11, Font.PLAIN)));
        for (ArenaEdge edge : ArenaEdge.values()) {
            JButton b = UiStyles.button(Textos.borda(edge), ThemeTokens.AMBER);
            b.addActionListener(e -> {
                chooseDeployEdge(edge);
            });
            edgeButtons.put(edge, b);
            deployPanel.add(b);
        }
        deployPanel.add(UiStyles.label("  Proa:", ThemeTokens.MUTED, ThemeTokens.sans(11, Font.PLAIN)));
        for (Direction dir : Direction.values()) {
            JButton b = UiStyles.button(Textos.direcao(dir), ThemeTokens.PARCHMENT);
            b.addActionListener(e -> {
                chooseDeployProa(dir);
            });
            proaButtons.put(dir, b);
            deployPanel.add(b);
        }
        south.add(cardsRow);
        south.add(deployPanel);

        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        actionRow.setOpaque(false);
        actionRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        actionRow.add(rotateQButton);
        actionRow.add(rotateEButton);
        actionRow.add(endActivationButton);
        actionRow.add(endTurnButton);
        actionRow.add(homeButton);
        actionRow.add(debugButton);
        statusLabel.setFont(ThemeTokens.sans(12, Font.BOLD));
        statusLabel.setForeground(ThemeTokens.LIGHTHOUSE_LIGHT);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        south.add(actionRow);
        south.add(statusLabel);
        add(south, BorderLayout.SOUTH);

        rotateQButton.addActionListener(e -> rotateSelected(-1));
        rotateEButton.addActionListener(e -> rotateSelected(1));
        endActivationButton.addActionListener(e -> endActivationAction());
        endTurnButton.addActionListener(e -> endTurnAction());
        homeButton.addActionListener(e -> {
            int size = state != null && state.arena() != null ? state.arena().size() : 12;
            renderer.camera().home(size);
            renderer.repaint();
        });
        debugButton.addActionListener(e -> toggleDebug());

        renderer.setListener(new ArenaRenderer.Listener() {
            @Override
            public void onCellClicked(Sector cell, boolean secondary) {
                handleCellClick(cell, secondary);
            }

            @Override
            public void onHoverCell(Sector cell) {
                handleHover(cell);
            }
        });

        installKeyBindings();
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
        ArtAssets.scrim(g, 0, 0, getWidth(), getHeight(), ThemeTokens.SEA_DEEP_DARK, 228, 240);
        g.dispose();
    }

    private void installKeyBindings() {
        InputMap im = getInputMap(WHEN_ANCESTOR_OF_FOCUSED_COMPONENT);
        ActionMap am = getActionMap();
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_Q, 0), "rotQ", () -> rotateSelected(-1));
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_E, 0), "rotE", () -> rotateSelected(1));
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "endAct", this::endActivationAction);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_T, 0), "endTurn", this::endTurnAction);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel", this::cancelAction);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_TAB, 0), "cycle", this::cycleShip);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0), "debug", this::toggleDebug);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), "help", this::toggleHelp);
        int[] digits = {KeyEvent.VK_1, KeyEvent.VK_2, KeyEvent.VK_3, KeyEvent.VK_4, KeyEvent.VK_5,
                KeyEvent.VK_6, KeyEvent.VK_7, KeyEvent.VK_8, KeyEvent.VK_9};
        for (int i = 0; i < digits.length; i++) {
            int keyIndex = i;
            bind(im, am, KeyStroke.getKeyStroke(digits[i], 0), "num" + i, () -> handleNumberKey(keyIndex));
        }
    }

    private void bind(InputMap im, ActionMap am, KeyStroke key, String name, Runnable action) {
        im.put(key, name);
        am.put(name, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    /** Chamado pelo root a cada estado novo da partida na arena. */
    public void update(MatchState newState, String logLine) {
        boolean enteringDeploy = newState != null && newState.phase() == MatchPhase.ARENA_DEPLOY
                && (previousPhase != MatchPhase.ARENA_DEPLOY || previousSeed != newState.seed());
        this.previousPhase = newState == null ? null : newState.phase();
        this.previousSeed = newState == null ? Long.MIN_VALUE : newState.seed();
        this.state = newState;
        if (newState == null || newState.arena() == null) {
            return;
        }
        if (enteringDeploy) {
            deployEdge = null;
            deployProa = Direction.N;
            weaponSlot = -1;
            preview = null;
            hoveredShipId = null;
            helpVisible = false;
            lastLog = logLine == null ? "" : logLine;
        }
        if (logLine != null && !logLine.isBlank()) {
            lastLog = logLine;
        }
        ArenaState arena = state.arena();
        if (state.phase() == MatchPhase.ARENA_DEPLOY) {
            weaponSlot = -1;
            preview = null;
            hoveredShipId = null;
            selectedShipId = currentDeployShipId();
            if (arena.defenderEdge() != null) {
                deployEdge = arena.defenderEdge();
            }
        } else if (state.phase() == MatchPhase.ARENA_TURNS) {
            // Mantem a selecao somente se o navio ainda pode agir no turno do jogador ativo
            if (selectedShipId == null && state.activeShipId() != null) {
                selectedShipId = state.activeShipId();
            }
            if (!isSelectable(selectedShipId)) {
                selectedShipId = state.activeShipId() != null && isSelectable(state.activeShipId())
                        ? state.activeShipId() : null;
                weaponSlot = -1;
                preview = null;
            }
            if (weaponSlot >= 0) {
                ShipState ship = selectedShipId == null ? null : state.findShip(selectedShipId).orElse(null);
                ArenaShipState as = selectedShipId == null ? null : arena.findShip(selectedShipId).orElse(null);
                if (ship == null || as == null || weaponSlot >= ship.weaponIds().size()
                        || as.weaponFiredThisTurn().get(weaponSlot)
                        || !WeaponRules.isSupportedF1(ship.weaponIds().get(weaponSlot))) {
                    weaponSlot = -1;
                    preview = null;
                }
            }
        }
        renderer.setState(state, config);
        refreshAll();
    }

    private String currentDeployShipId() {
        ArenaState arena = state.arena();
        if (arena.deploymentIndex() >= arena.deploymentOrder().size()) {
            return null;
        }
        return arena.deploymentOrder().get(arena.deploymentIndex());
    }

    private boolean isSelectable(String shipId) {
        if (state == null || state.arena() == null || shipId == null) {
            return false;
        }
        ArenaState arena = state.arena();
        ShipState ship = state.findShip(shipId).orElse(null);
        ArenaShipState as = arena.findShip(shipId).orElse(null);
        if (ship == null || as == null || ship.sunk() || as.pos() == null) {
            return false;
        }
        if (ship.owner() != arena.activePlayer() || as.activatedThisTurn()) {
            return false;
        }
        return state.activeShipId() == null || state.activeShipId().equals(shipId);
    }

    private ShipState selectedShip() {
        return state == null || selectedShipId == null ? null : state.findShip(selectedShipId).orElse(null);
    }

    private ArenaShipState selectedArenaShip() {
        return state == null || state.arena() == null || selectedShipId == null ? null
                : state.arena().findShip(selectedShipId).orElse(null);
    }

    private boolean activationStarted(String shipId) {
        return state != null && shipId != null && shipId.equals(state.activeShipId());
    }

    private int effectiveAvailablePa(ShipState ship, ArenaShipState as) {
        if (ship == null || as == null) {
            return 0;
        }
        if (activationStarted(ship.id()) || as.activatedThisTurn()) {
            return as.apRemaining();
        }
        GameConfig.ShipSpec spec = config.ships().get(ship.classId());
        return spec == null ? 0 : ArenaMovementRules.paTotal(spec, as.apBonus());
    }

    private void refreshAll() {
        if (state == null || state.arena() == null) {
            return;
        }
        ArenaState arena = state.arena();
        boolean deploy = state.phase() == MatchPhase.ARENA_DEPLOY;
        String faseCurta = switch (state.phase()) {
            case ARENA_DEPLOY -> "Implantação";
            case ARENA_TURNS -> "Turnos";
            case ARENA_HARVEST -> "Colheita";
            default -> Textos.fase(state.phase());
        };
        headerLabel.setText("Arena 12×12 · " + faseCurta + " · Rodada " + arena.round()
                + " · Turno de " + Textos.jogador(arena.activePlayer()) + " · " + arena.blueprintId());
        deployPanel.setVisible(deploy);
        cardsRow.setVisible(!deploy);

        updateShipCard();
        refreshReachable();
        refreshPreview();
        rebuildCards();
        refreshButtons();
        renderer.setSelectedShipId(selectedShipId);
        renderer.setReachable(reachable);
        renderer.setWeaponSlot(weaponSlot);
        renderer.setPreview(preview);
        renderer.setDeploySelection(deployEdge, deployProa);
        debugOverlay.update(actions.controller(), selectedShipId);
        refreshShipStatePanel();
        refreshStatus();
        revalidate();
        repaint();
    }

    private void updateShipCard() {
        boolean deploy = state.phase() == MatchPhase.ARENA_DEPLOY;
        ShipState ship = selectedShip();
        ArenaShipState as = selectedArenaShip();
        if (ship == null || as == null) {
            shipCardLabel.setText(deploy
                    ? "Implantação: escolha a borda (defensor) e a proa, depois clique numa célula da zona destacada."
                    : "Selecione um navio do jogador ativo (clique ou Tab) para movimentar, girar, atirar ou usar habilidade.");
            apPips.setValues(0, 0);
            return;
        }
        GameConfig.ShipSpec spec = config.ships().get(ship.classId());
        int paTotal = spec == null ? 0 : ArenaMovementRules.paTotal(spec, as.apBonus());
        int paAvail = effectiveAvailablePa(ship, as);
        apPips.setValues(paTotal, paAvail);
        int paMoveMax = spec == null ? 0 : ArenaMovementRules.paMoveMax(spec, ship.sail(), as.overload());
        int paMoveRestante = Math.max(0, Math.min(paMoveMax - as.movementSpent(), paAvail));
        StringBuilder sb = new StringBuilder("<html>");
        sb.append("<b>").append(ship.name()).append("</b> (").append(Textos.nomeCasco(config, ship.classId()))
                .append(") · ").append(Textos.jogador(ship.owner())).append(" · proa ")
                .append(Textos.direcaoLonga(as.bow())).append("<br>");
        sb.append("Casco ").append(ship.hull()).append('/').append(ship.hullMax())
                .append(" · Velame ").append(ship.sail()).append('/').append(ship.sailMax())
                .append(" · PA ").append(paAvail).append('/').append(paTotal)
                .append(" · movimento restante ").append(paMoveRestante)
                .append(" · giro grátis ").append(as.freeRotationUsed() ? "usado" : "disponível").append("<br>");
        sb.append("Brace: ").append(as.braceCharges()).append(" carga(s) (")
                .append(config.combat().bracePerCharge()).append(" cada) · Evasão: ")
                .append(as.evasionActive() ? "ATIVA (+" + DamageCalculator.evasionDefense(config) + " Defesa)"
                        : as.evasionUsedThisTurn() ? "usada neste turno" : "disponível");
        if (as.activatedThisTurn()) {
            sb.append(" · <i>ativado neste turno</i>");
        }
        if (!ship.missionBonuses().isEmpty()) {
            sb.append(" · bônus: ").append(String.join(", ", ship.missionBonuses()));
        }
        sb.append("</html>");
        shipCardLabel.setText(sb.toString());
    }

    private void refreshReachable() {
        Map<Sector, Integer> map = new HashMap<>();
        if (state.phase() == MatchPhase.ARENA_TURNS && selectedShipId != null && weaponSlot < 0) {
            ShipState ship = selectedShip();
            ArenaShipState as = selectedArenaShip();
            if (ship != null && as != null && as.pos() != null && isSelectable(ship.id())) {
                GameConfig.ShipSpec spec = config.ships().get(ship.classId());
                ArenaState arena = state.arena();
                var passable = ArenaMovementRules.passable(arena.cells(), arena.size(), config);
                Set<Sector> occupied = occupiedArena(ship.id());
                int moveAp = activationStarted(ship.id())
                        ? Math.min(as.apRemaining(), Math.max(0, as.apMoveMax() - as.movementSpent()))
                        : ArenaMovementRules.paTotal(spec, as.apBonus());
                if (spec != null && moveAp > 0) {
                    for (ArenaMovementRules.MovementReach reach : ArenaMovementRules.reachableCells(
                            as.pos(), spec, ship.sail(), as.overload(), moveAp, arena.size(), passable)) {
                        if (occupied.contains(reach.cell())) {
                            continue;
                        }
                        if (Pathfinder.shortestPath(as.pos(), reach.cell(), arena.size(), passable, occupied,
                                reach.paCost()) != null) {
                            map.put(reach.cell(), reach.paCost());
                        }
                    }
                }
            }
        }
        this.reachable = Map.copyOf(map);
    }

    private void refreshPreview() {
        TargetPreview.Preview newPreview = null;
        if (state.phase() == MatchPhase.ARENA_TURNS && weaponSlot >= 0 && selectedShipId != null) {
            newPreview = TargetPreview.compute(state, selectedShipId, weaponSlot, hoverCell, config);
        }
        this.preview = newPreview;
        previewLabel.setText(buildPreviewHtml());
    }

    private String buildPreviewHtml() {
        if (state == null || state.arena() == null) {
            return "";
        }
        if (state.phase() == MatchPhase.ARENA_DEPLOY) {
            StringBuilder sb = new StringBuilder("<html><b>Implantação</b><br>");
            String shipId = currentDeployShipId();
            ShipState ship = shipId == null ? null : state.findShip(shipId).orElse(null);
            if (ship != null) {
                sb.append("Navio: <b>").append(ship.name()).append("</b> (").append(Textos.jogador(ship.owner()))
                        .append(")<br>");
            }
            ArenaState arena = state.arena();
            if (ship != null && ship.owner() == arena.defenderPlayer() && arena.defenderEdge() == null) {
                sb.append("Defensor escolhe a borda: ").append(deployEdge == null ? "— (clique numa das bordas)"
                        : Textos.borda(deployEdge)).append("<br>");
            } else if (arena.defenderEdge() != null) {
                sb.append("Borda: ").append(Textos.borda(arena.defenderEdge())).append(" (defensor) / ")
                        .append(Textos.borda(arena.defenderEdge().opposite())).append(" (atacante)<br>");
            }
            sb.append("Proa: ").append(Textos.direcaoLonga(deployProa))
                    .append(" · Q/E ou botões giram a proa<br>")
                    .append("WASD/setas câmera · roda zoom · Home centra.");
            return sb.append("</html>").toString();
        }
        if (weaponSlot < 0) {
            return "<html><b>Prévia de ação</b><br>Selecione uma arma (teclas 1–5 ou botão) e passe o mouse numa célula-alvo.<br>"
                    + "Verde = movimento/alcance · âmbar = alvo/área 3×3 · coral = LoS bloqueada.<br>"
                    + "Q/E giram 90° · Espaço encerra ativação · T encerra turno.</html>";
        }
        ShipState ship = selectedShip();
        if (ship == null || preview == null) {
            return "<html><b>Prévia de ação</b><br>Sem alvo.</html>";
        }
        StringBuilder sb = new StringBuilder("<html><body style='width:296px'><b>Prévia de tiro</b><br>");
        sb.append(Textos.nomeArma(config, preview.weaponId())).append(" · ").append(preview.apCost())
                .append(" PA · alcance ").append(preview.range())
                .append(" · PA restante ").append(preview.apRemaining()).append("<br>");
        if (preview.target() == null) {
            sb.append("Escolha uma célula-alvo (verde = dentro do alcance).");
        } else if (!preview.valid()) {
            sb.append("<span style='color:#FF5B4A'>Inválido: ").append(preview.reason()).append("</span>");
        } else {
            sb.append("Alvo ").append(Textos.coordenada(preview.target()));
            if (preview.arc()) {
                sb.append(" · área ").append(preview.areaCells().size()).append(" célula(s)");
            } else {
                sb.append(" · ângulo ").append(preview.angleSummary());
            }
            sb.append("<br>");
            if (preview.hits().isEmpty()) {
                sb.append("Nenhum navio atingido na área.");
            } else {
                for (TargetPreview.HitPreview hit : preview.hits()) {
                    String name = state.findShip(hit.targetShipId()).map(ShipState::name).orElse(hit.targetShipId());
                    sb.append("• ").append(name).append(": ").append(hit.finalDamage()).append(" de dano (C")
                            .append(hit.hpBefore()).append("→").append(hit.hpAfter()).append(")")
                            .append(hit.sunk() ? " <b>AFUNDA</b>" : "")
                            .append(hit.evasionActive() ? " [Evasão]" : "")
                            .append(hit.braceConsumed() > 0 ? " [Brace -" + hit.braceConsumed() + "]" : "")
                            .append("<br>");
                }
                sb.append("Total: ").append(preview.totalDamage()).append(" · inimigo ")
                        .append(preview.enemyDamage()).append(" · aliado ").append(preview.alliedDamage());
                if (preview.hitsAlly(ship.owner())) {
                    sb.append("<br><span style='color:#F2A541'>⚠ Fogo amigo: atinge navio do seu lado!</span>");
                }
            }
            sb.append("<br>Clique esquerdo confirma · direito/Esc cancela.");
        }
        return sb.append("</body></html>").toString();
    }

    private void rebuildCards() {
        rebuildingCards = true;
        cardsRow.removeAll();
        ShipState ship = selectedShip();
        ArenaShipState as = selectedArenaShip();
        boolean turns = state.phase() == MatchPhase.ARENA_TURNS;
        if (turns && ship != null && as != null) {
            cardsRow.add(UiStyles.label("Armas:", ThemeTokens.MUTED, ThemeTokens.sans(11, Font.PLAIN)));
            for (int i = 0; i < ship.weaponIds().size(); i++) {
                String weaponId = ship.weaponIds().get(i);
                GameConfig.WeaponSpec ws = config.weapons().get(weaponId);
                boolean supported = WeaponRules.isSupportedF1(weaponId) && ws != null;
                boolean fired = i < as.weaponFiredThisTurn().size() && as.weaponFiredThisTurn().get(i);
                String text = (i + 1) + " · " + Textos.nomeArma(config, weaponId)
                        + (ws == null ? "" : " (" + ws.apCost() + " PA)");
                if (fired) {
                    text += " — já disparada";
                } else if (!supported) {
                    text += " — F2";
                }
                JButton b = UiStyles.button(text, !supported || fired ? ThemeTokens.DISABLED
                        : weaponSlot == i ? ThemeTokens.AMBER : ThemeTokens.PARCHMENT);
                BufferedImage wicon = ArtAssets.weaponIcon(weaponId, weaponSlot == i, !supported || fired);
                if (wicon != null) {
                    b.setIcon(new ImageIcon(scaleArt(wicon, 26, 26)));
                    b.setIconTextGap(6);
                }
                b.setEnabled(supported && !fired);
                int slot = i;
                b.addActionListener(e -> {
                    chooseWeaponSlot(slot);
                });
                b.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(weaponSlot == i ? ThemeTokens.AMBER : ThemeTokens.BRASS_DARK,
                                weaponSlot == i ? 2 : 1, true),
                        BorderFactory.createEmptyBorder(5, 9, 5, 9)));
                cardsRow.add(b);
            }
            cardsRow.add(UiStyles.label("  Habilidades:", ThemeTokens.MUTED, ThemeTokens.sans(11, Font.PLAIN)));
            for (int j = 0; j < ship.skillIds().size(); j++) {
                String skillId = ship.skillIds().get(j);
                GameConfig.SkillSpec ss = config.skills().get(skillId);
                boolean isEvasion = "manobra_evasao".equals(skillId);
                boolean usable = isEvasion && !as.evasionUsedThisTurn() && effectiveAvailablePa(ship, as) >= (ss == null ? 0 : ss.apCost());
                String text = (6 + j) + " · " + Textos.nomeSkill(config, skillId)
                        + (ss == null ? "" : " (" + ss.apCost() + " PA)");
                if (isEvasion && as.evasionUsedThisTurn()) {
                    text += " — usada";
                } else if (!isEvasion) {
                    text += " — F2";
                }
                JButton b = UiStyles.button(text, usable ? ThemeTokens.PA_AVAILABLE : ThemeTokens.DISABLED);
                BufferedImage sicon = ArtAssets.skillIcon(skillId, usable, !usable);
                if (sicon != null) {
                    b.setIcon(new ImageIcon(scaleArt(sicon, 26, 26)));
                    b.setIconTextGap(6);
                }
                b.setEnabled(usable);
                int slot = j;
                b.addActionListener(e -> useSkill(slot));
                cardsRow.add(b);
            }
        } else if (!turns) {
            cardsRow.add(UiStyles.label(" ", ThemeTokens.MUTED, ThemeTokens.sans(11, Font.PLAIN)));
        } else {
            cardsRow.add(UiStyles.label("Sem navio selecionado — clique num navio do jogador ativo ou use Tab.",
                    ThemeTokens.MUTED, ThemeTokens.sans(12, Font.PLAIN)));
        }
        cardsRow.revalidate();
        cardsRow.repaint();
        rebuildingCards = false;
    }

    private static BufferedImage scaleArt(BufferedImage src, int maxW, int maxH) {
        if (src == null) {
            return null;
        }
        double scale = Math.min(maxW / (double) src.getWidth(), maxH / (double) src.getHeight());
        int w = Math.max(1, (int) Math.round(src.getWidth() * scale));
        int h = Math.max(1, (int) Math.round(src.getHeight() * scale));
        BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        java.awt.Graphics2D g = out.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g.drawImage(src, 0, 0, w, h, null);
        g.dispose();
        return out;
    }

    private void refreshButtons() {
        ArenaState arena = state.arena();
        boolean deploy = state.phase() == MatchPhase.ARENA_DEPLOY;
        boolean turns = state.phase() == MatchPhase.ARENA_TURNS;
        ShipState sel = selectedShip();
        boolean canRotate = turns && sel != null && isSelectable(sel.id());
        rotateQButton.setEnabled(canRotate || deploy);
        rotateEButton.setEnabled(canRotate || deploy);
        rotateQButton.setVisible(!deploy);
        rotateEButton.setVisible(!deploy);
        endActivationButton.setEnabled(canRotate);
        endActivationButton.setVisible(!deploy);
        boolean canEndTurn = turns && arena.activePlayer() == state.activePlayer() && state.activeShipId() == null;
        endTurnButton.setEnabled(canEndTurn);
        endTurnButton.setVisible(!deploy);

        String deployShipId = currentDeployShipId();
        ShipState deployShip = deployShipId == null ? null : state.findShip(deployShipId).orElse(null);
        boolean defenderChoosingEdge = deploy && deployShip != null && deployShip.owner() == arena.defenderPlayer()
                && arena.defenderEdge() == null;
        for (Map.Entry<ArenaEdge, JButton> e : edgeButtons.entrySet()) {
            ArenaEdge edge = e.getKey();
            boolean selected = defenderChoosingEdge ? edge == deployEdge : arena.defenderEdge() == edge;
            e.getValue().setEnabled(defenderChoosingEdge);
            e.getValue().setForeground(selected ? ThemeTokens.LIGHTHOUSE_LIGHT : ThemeTokens.AMBER);
            e.getValue().setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(selected ? ThemeTokens.AMBER : ThemeTokens.BRASS_DARK,
                            selected ? 2 : 1, true),
                    BorderFactory.createEmptyBorder(5, 9, 5, 9)));
        }
        for (Map.Entry<Direction, JButton> e : proaButtons.entrySet()) {
            boolean selected = e.getKey() == deployProa && deploy;
            e.getValue().setEnabled(deploy);
            e.getValue().setForeground(selected ? ThemeTokens.SEA_DEEP_DARK : ThemeTokens.PARCHMENT);
            e.getValue().setBackground(selected ? ThemeTokens.AMBER : ThemeTokens.PANEL_ALT);
        }
        revalidate();
        repaint();
    }

    private void refreshShipStatePanel() {
        String target = hoveredShipId;
        if (target != null) {
            ShipState ship = state.findShip(target).orElse(null);
            if (ship == null || ship.sunk()) {
                target = null;
            }
        }
        if (target == null && selectedShipId != null) {
            ShipState sel = state.findShip(selectedShipId).orElse(null);
            if (sel != null && !sel.sunk()) {
                target = selectedShipId;
            }
        }
        shipStatePanel.showShip(state, config, target);
    }

    private void refreshStatus() {
        if (helpVisible) {
            statusLabel.setForeground(ThemeTokens.LIGHTHOUSE_LIGHT);
            statusLabel.setText("Controles: clique seleciona/move · Q/E giram 90° · 1–5 armas · 6–9 habilidades · "
                    + "clique no alvo confirma o tiro · direito/Esc cancela · Espaço encerra ativação · T encerra turno · "
                    + "Tab próximo navio · WASD/setas câmera · roda zoom · Home centra · F1 ajuda · F3 debug");
        } else {
            statusLabel.setForeground(ThemeTokens.LIGHTHOUSE_LIGHT);
            statusLabel.setText(lastLog == null ? "" : lastLog);
        }
    }

    public void showRejection(String message) {
        helpVisible = false;
        statusLabel.setForeground(ThemeTokens.DAMAGE);
        statusLabel.setText(message);
    }

    private List<ShipState> shipsOnCell(Sector cell) {
        List<ShipState> out = new ArrayList<>();
        if (cell == null || state == null || state.arena() == null) {
            return out;
        }
        for (ArenaShipState as : state.arena().ships()) {
            if (as.pos() != null && as.pos().equals(cell)) {
                ShipState s = state.findShip(as.shipId()).orElse(null);
                if (s != null && s.alive()) {
                    out.add(s);
                }
            }
        }
        return out;
    }

    private void handleCellClick(Sector cell, boolean secondary) {
        if (state == null || state.arena() == null) {
            return;
        }
        if (secondary || cell == null) {
            cancelAction();
            return;
        }
        if (state.phase() == MatchPhase.ARENA_DEPLOY) {
            handleDeployClick(cell);
            return;
        }
        if (state.phase() != MatchPhase.ARENA_TURNS) {
            return;
        }
        ArenaState arena = state.arena();
        ShipState sel = selectedShip();
        if (weaponSlot >= 0 && sel != null) {
            TargetPreview.Preview pv = TargetPreview.compute(state, sel.id(), weaponSlot, cell, config);
            if (pv.valid()) {
                actions.submit(new FireWeapon(sel.id(), weaponSlot, cell));
            } else {
                showRejection("Tiro inválido: " + (pv.reason().isBlank() ? "alvo inválido" : pv.reason()));
            }
            return;
        }
        if (sel != null && isSelectable(sel.id()) && reachable.containsKey(cell)) {
            ArenaShipState as = arena.findShip(sel.id()).orElse(null);
            if (as != null) {
                var passable = ArenaMovementRules.passable(arena.cells(), arena.size(), config);
                List<Sector> path = Pathfinder.shortestPath(as.pos(), cell, arena.size(), passable,
                        occupiedArena(as.shipId()), reachable.get(cell));
                if (path != null && !path.isEmpty()) {
                    actions.submit(new MoveShip(sel.id(), path));
                    return;
                }
            }
        }
        ShipState clicked = shipsOnCell(cell).stream()
                .filter(s -> s.owner() == arena.activePlayer()).findFirst().orElse(null);
        if (clicked != null && isSelectable(clicked.id())) {
            selectedShipId = clicked.id();
            hoveredShipId = null;
            weaponSlot = -1;
            preview = null;
            refreshAll();
            return;
        }
        if (clicked != null) {
            hoveredShipId = clicked.id();
            refreshShipStatePanel();
            return;
        }
        ShipState any = shipsOnCell(cell).stream().findFirst().orElse(null);
        if (any != null) {
            hoveredShipId = any.id();
            refreshShipStatePanel();
            return;
        }
        if (sel != null) {
            showRejection("Destino fora do movimento possível de " + sel.name() + ".");
        }
    }

    private void handleDeployClick(Sector cell) {
        ArenaState arena = state.arena();
        String shipId = currentDeployShipId();
        if (shipId == null) {
            return;
        }
        ShipState ship = state.findShip(shipId).orElse(null);
        if (ship == null) {
            return;
        }
        boolean isDefender = ship.owner() == arena.defenderPlayer();
        ArenaEdge edge;
        if (isDefender) {
            edge = arena.defenderEdge() != null ? arena.defenderEdge() : deployEdge;
            if (edge == null) {
                showRejection("O defensor escolhe a borda primeiro (botões acima).");
                return;
            }
        } else {
            if (arena.defenderEdge() == null) {
                showRejection("O defensor escolhe a borda primeiro.");
                return;
            }
            edge = arena.defenderEdge().opposite();
        }
        actions.submit(new PlaceShip(shipId, edge, cell, deployProa));
    }

    private void handleHover(Sector cell) {
        if (state == null || state.arena() == null) {
            return;
        }
        hoverCell = cell;
        renderer.setHoverCell(cell);
        if (state.phase() == MatchPhase.ARENA_TURNS && weaponSlot >= 0 && selectedShipId != null) {
            preview = TargetPreview.compute(state, selectedShipId, weaponSlot, cell, config);
            renderer.setPreview(preview);
            previewLabel.setText(buildPreviewHtml());
        }
        String newHover = shipsOnCell(cell).stream().map(ShipState::id).findFirst().orElse(null);
        if (newHover == null ? hoveredShipId != null : !newHover.equals(hoveredShipId)) {
            hoveredShipId = newHover;
            refreshShipStatePanel();
        }
    }

    /** Seleciona uma arma pelo slot (teclas 1–5 ou botão); re-clicar desmarca. */
    public void chooseWeaponSlot(int slot) {
        if (state == null || state.phase() != MatchPhase.ARENA_TURNS) {
            return;
        }
        ShipState ship = selectedShip();
        ArenaShipState as = selectedArenaShip();
        if (ship == null || as == null || slot < 0 || slot >= ship.weaponIds().size()) {
            return;
        }
        if (as.weaponFiredThisTurn().get(slot) || !WeaponRules.isSupportedF1(ship.weaponIds().get(slot))) {
            showRejection("Esta arma não pode ser usada neste turno.");
            return;
        }
        if (weaponSlot == slot) {
            weaponSlot = -1;
            preview = null;
        } else {
            weaponSlot = slot;
            preview = TargetPreview.compute(state, selectedShipId, weaponSlot, hoverCell, config);
        }
        refreshAll();
    }

    public void useSkill(int slot) {
        ShipState ship = selectedShip();
        ArenaShipState as = selectedArenaShip();
        if (state == null || state.phase() != MatchPhase.ARENA_TURNS || ship == null || as == null) {
            return;
        }
        if (slot < 0 || slot >= ship.skillIds().size() || !"manobra_evasao".equals(ship.skillIds().get(slot))) {
            showRejection("Habilidade não disponível na Fase 1.");
            return;
        }
        actions.submit(new UseSkill(ship.id(), slot));
    }

    private void handleNumberKey(int index) {
        if (state == null) {
            return;
        }
        if (index < 5) {
            chooseWeaponSlot(index);
        } else {
            useSkill(index - 5);
        }
    }

    private void rotateSelected(int delta90) {
        if (state == null || state.arena() == null) {
            return;
        }
        if (state.phase() == MatchPhase.ARENA_DEPLOY) {
            deployProa = deployProa.rotated90(delta90);
            renderer.setDeploySelection(deployEdge, deployProa);
            refreshPreview();
            previewLabel.setText(buildPreviewHtml());
            refreshButtons();
            return;
        }
        ShipState sel = selectedShip();
        if (state.phase() != MatchPhase.ARENA_TURNS || sel == null || !isSelectable(sel.id())) {
            showRejection("Selecione um navio ativo para girar (Q/E).");
            return;
        }
        actions.submit(new RotateShip(sel.id(), delta90));
    }

    public void chooseDeployEdge(ArenaEdge edge) {
        if (state == null || state.phase() != MatchPhase.ARENA_DEPLOY || edge == null) {
            return;
        }
        ArenaState arena = state.arena();
        String shipId = currentDeployShipId();
        ShipState ship = shipId == null ? null : state.findShip(shipId).orElse(null);
        if (ship == null || ship.owner() != arena.defenderPlayer() || arena.defenderEdge() != null) {
            return;
        }
        deployEdge = edge;
        renderer.setDeploySelection(deployEdge, deployProa);
        refreshAll();
    }

    public void chooseDeployProa(Direction dir) {
        if (dir == null) {
            return;
        }
        deployProa = dir;
        if (state != null && state.phase() == MatchPhase.ARENA_DEPLOY) {
            renderer.setDeploySelection(deployEdge, deployProa);
            refreshPreview();
            refreshButtons();
        }
    }

    private void cancelAction() {
        if (state == null) {
            return;
        }
        if (state.phase() == MatchPhase.ARENA_TURNS && weaponSlot >= 0) {
            weaponSlot = -1;
            preview = null;
            refreshAll();
            return;
        }
        if (state.phase() == MatchPhase.ARENA_DEPLOY) {
            deployProa = Direction.N;
            if (state.arena().defenderEdge() == null) {
                deployEdge = null;
            }
            renderer.setDeploySelection(deployEdge, deployProa);
            refreshPreview();
            refreshButtons();
            return;
        }
        if (state.phase() == MatchPhase.ARENA_TURNS) {
            weaponSlot = -1;
            preview = null;
            hoveredShipId = null;
            refreshAll();
        }
    }

    private void endActivationAction() {
        if (state == null || state.phase() != MatchPhase.ARENA_TURNS) {
            return;
        }
        ShipState ship = selectedShip();
        if (ship == null || !isSelectable(ship.id())) {
            showRejection("Selecione um navio do jogador ativo para encerrar a ativação.");
            return;
        }
        actions.submit(new EndActivation(ship.id()));
    }

    private void endTurnAction() {
        if (state == null || state.phase() != MatchPhase.ARENA_TURNS) {
            return;
        }
        if (state.activeShipId() != null) {
            showRejection("Encerre a ativação de " + state.activeShipId() + " antes de encerrar o turno.");
            return;
        }
        actions.submit(new EndTurn(state.arena().activePlayer()));
    }

    private void cycleShip() {
        if (state == null || state.phase() != MatchPhase.ARENA_TURNS) {
            return;
        }
        List<ShipState> candidates = new ArrayList<>();
        for (ArenaShipState as : state.arena().ships()) {
            ShipState ship = state.findShip(as.shipId()).orElse(null);
            if (ship != null && as.pos() != null && as.owner() == state.arena().activePlayer()
                    && isSelectable(as.shipId())) {
                candidates.add(ship);
            }
        }
        if (candidates.isEmpty()) {
            return;
        }
        int idx = -1;
        for (int i = 0; i < candidates.size(); i++) {
            if (candidates.get(i).id().equals(selectedShipId)) {
                idx = i;
                break;
            }
        }
        ShipState next = candidates.get((idx + 1) % candidates.size());
        selectedShipId = next.id();
        hoveredShipId = null;
        weaponSlot = -1;
        preview = null;
        refreshAll();
    }

    private Set<Sector> occupiedArena(String exceptShipId) {
        Set<Sector> occupied = new HashSet<>();
        for (ArenaShipState as : state.arena().ships()) {
            if (!as.shipId().equals(exceptShipId) && as.pos() != null) {
                ShipState ship = state.findShip(as.shipId()).orElse(null);
                if (ship != null && ship.alive()) {
                    occupied.add(as.pos());
                }
            }
        }
        return occupied;
    }

    private void toggleDebug() {
        debugOverlay.toggle();
        debugOverlay.update(actions.controller(), selectedShipId);
        revalidate();
        repaint();
    }

    private void toggleHelp() {
        helpVisible = !helpVisible;
        refreshStatus();
    }

    // ------------------------------------------------------------------ API de teste/smoke headless

    public void clickCell(Sector cell) {
        handleCellClick(cell, false);
    }

    public void rightClick() {
        handleCellClick(null, true);
    }

    public boolean selectShip(String shipId) {
        if (state == null || state.phase() != MatchPhase.ARENA_TURNS || !isSelectable(shipId)) {
            return false;
        }
        selectedShipId = shipId;
        hoveredShipId = null;
        weaponSlot = -1;
        preview = null;
        refreshAll();
        return true;
    }

    public void hover(Sector cell) {
        handleHover(cell);
    }

    public void pressSpace() {
        endActivationAction();
    }

    public void pressT() {
        endTurnAction();
    }

    public void rotate(int delta90) {
        rotateSelected(delta90);
    }

    public void pressNumber(int index) {
        handleNumberKey(index);
    }

    public String selectedShipId() {
        return selectedShipId;
    }

    public int weaponSlot() {
        return weaponSlot;
    }

    public TargetPreview.Preview preview() {
        return preview;
    }

    public Map<Sector, Integer> reachable() {
        return reachable;
    }

    public ArenaEdge deployEdge() {
        return deployEdge;
    }

    public Direction deployProa() {
        return deployProa;
    }

    public String statusText() {
        return statusLabel.getText();
    }

    public String previewText() {
        return previewLabel.getText();
    }

    public ShipStatePanel shipStatePanel() {
        return shipStatePanel;
    }

    public ArenaRenderer renderer() {
        return renderer;
    }

    public boolean endTurnEnabled() {
        return endTurnButton.isEnabled();
    }

    public boolean endActivationEnabled() {
        return endActivationButton.isEnabled();
    }
}
