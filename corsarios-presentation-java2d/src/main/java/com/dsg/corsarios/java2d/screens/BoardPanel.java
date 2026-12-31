package com.dsg.corsarios.java2d.screens;

import com.dsg.corsarios.core.command.DeclareEngagement;
import com.dsg.corsarios.core.command.EndActivation;
import com.dsg.corsarios.core.command.EndTurn;
import com.dsg.corsarios.core.command.MoveShip;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.MissionState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.BoardMovementRules;
import com.dsg.corsarios.core.rules.EngagementRules;
import com.dsg.corsarios.core.rules.VisibilityRules;
import com.dsg.corsarios.java2d.ScreenActions;
import com.dsg.corsarios.java2d.assets.ArtAssets;
import com.dsg.corsarios.java2d.Textos;
import com.dsg.corsarios.java2d.render.BoardRenderer;
import com.dsg.corsarios.java2d.render.Pathfinder;
import com.dsg.corsarios.java2d.theme.ThemeTokens;
import com.dsg.corsarios.java2d.theme.UiStyles;
import com.dsg.corsarios.java2d.widgets.DebugOverlayPanel;
import com.dsg.corsarios.java2d.widgets.EngagementPreviewOverlay;
import com.dsg.corsarios.java2d.widgets.ShipStatePanel;

import javax.swing.AbstractAction;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.InputMap;
import javax.swing.ActionMap;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.KeyStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Tela 3 — Tabuleiro 9x9 (greybox F1-S6): selecao/movimento, encerrar ativacao (coleta a missao
 * do setor), previa de engajamento (EngagementRules.preview) com Confirmar/Cancelar, Mesa Aberta
 * somente leitura (ShipStatePanel) e HUD de frota/missoes. Toda mutacao vira {@code Command}
 * enviado ao {@link ScreenActions}; a tela guarda apenas estado efemero (selecao, hover, camera).
 */
public final class BoardPanel extends JPanel {

    private final ScreenActions actions;
    private final GameConfig config;
    private final BoardRenderer renderer = new BoardRenderer();
    private final ShipStatePanel shipStatePanel = new ShipStatePanel();
    private final EngagementPreviewOverlay engagementOverlay;
    private final DebugOverlayPanel debugOverlay = new DebugOverlayPanel();

    private final JLabel headerLabel = new JLabel(" ");
    private final JLabel fleetLabel = new JLabel(" ");
    private final JLabel missionsLabel = new JLabel(" ");
    private final JLabel statusLabel = new JLabel(" ");
    private final JButton engageButton = UiStyles.button("Prévia de engajamento", ThemeTokens.AMBER);
    private final JButton endActivationButton = UiStyles.button("Encerrar ativação", ThemeTokens.PARCHMENT);
    private final JButton endTurnButton = UiStyles.button("Encerrar turno", ThemeTokens.PARCHMENT);
    private final JButton homeButton = UiStyles.button("Centrar (Home)", ThemeTokens.MUTED);
    private final JButton debugButton = UiStyles.button("Debug (F3)", ThemeTokens.MUTED);

    private MatchState state;
    private MatchState previousState;
    private String selectedShipId;
    private String hoveredShipId;
    private String previewCancelledKey;
    private Map<Sector, Integer> reachable = Map.of();
    private String lastLog = "";
    private boolean helpVisible;

    public BoardPanel(ScreenActions actions) {
        super(new BorderLayout(8, 8));
        this.actions = actions;
        this.config = actions.controller().config();
        UiStyles.applyScreen(this);
        this.engagementOverlay = new EngagementPreviewOverlay(this::confirmEngagement, this::cancelEngagement);
        engagementOverlay.clear();

        JPanel north = new JPanel();
        north.setOpaque(false);
        north.setLayout(new BoxLayout(north, BoxLayout.Y_AXIS));
        headerLabel.setFont(ThemeTokens.sans(18, Font.BOLD));
        headerLabel.setForeground(ThemeTokens.PARCHMENT);
        headerLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        fleetLabel.setFont(ThemeTokens.sans(12, Font.PLAIN));
        fleetLabel.setForeground(ThemeTokens.INK);
        fleetLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        north.add(headerLabel);
        north.add(Box.createVerticalStrut(2));
        north.add(fleetLabel);
        add(north, BorderLayout.NORTH);

        add(renderer, BorderLayout.CENTER);

        JPanel east = new JPanel();
        east.setOpaque(false);
        east.setLayout(new BoxLayout(east, BoxLayout.Y_AXIS));
        missionsLabel.setFont(ThemeTokens.sans(12, Font.PLAIN));
        missionsLabel.setForeground(ThemeTokens.LIGHTHOUSE_LIGHT);
        missionsLabel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(ThemeTokens.BRASS_DARK, 1),
                BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        missionsLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        missionsLabel.setMaximumSize(new Dimension(340, 128));
        shipStatePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        engagementOverlay.setAlignmentX(Component.LEFT_ALIGNMENT);
        debugOverlay.setAlignmentX(Component.LEFT_ALIGNMENT);
        east.add(missionsLabel);
        east.add(Box.createVerticalStrut(6));
        east.add(shipStatePanel);
        east.add(Box.createVerticalStrut(6));
        east.add(engagementOverlay);
        east.add(Box.createVerticalStrut(6));
        east.add(debugOverlay);
        east.add(Box.createVerticalGlue());
        add(east, BorderLayout.EAST);

        JPanel south = new JPanel();
        south.setOpaque(false);
        south.setLayout(new BoxLayout(south, BoxLayout.Y_AXIS));
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 2));
        buttons.setOpaque(false);
        buttons.setAlignmentX(Component.LEFT_ALIGNMENT);
        buttons.add(engageButton);
        buttons.add(endActivationButton);
        buttons.add(endTurnButton);
        buttons.add(homeButton);
        buttons.add(debugButton);
        statusLabel.setFont(ThemeTokens.sans(12, Font.BOLD));
        statusLabel.setForeground(ThemeTokens.LIGHTHOUSE_LIGHT);
        statusLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        south.add(buttons);
        south.add(statusLabel);
        add(south, BorderLayout.SOUTH);

        engageButton.addActionListener(e -> engageAction());
        endActivationButton.addActionListener(e -> endActivationAction());
        endTurnButton.addActionListener(e -> endTurnAction());
        homeButton.addActionListener(e -> {
            int size = state != null && state.board() != null ? state.board().size() : 9;
            renderer.camera().home(size);
            renderer.repaint();
        });
        debugButton.addActionListener(e -> toggleDebug());

        renderer.setListener(new BoardRenderer.Listener() {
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
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_TAB, 0), "cycle", this::cycleShip);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "endAct", this::endActivationAction);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_E, 0), "engage", this::engageAction);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_T, 0), "endTurn", this::endTurnAction);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel", this::clearSelection);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F3, 0), "debug", this::toggleDebug);
        bind(im, am, KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), "help", this::toggleHelp);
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

    /** Chamado pelo root a cada estado novo da partida no tabuleiro. */
    public void update(MatchState newState, String logLine) {
        boolean newMatch = previousState == null || previousState.phase() == com.dsg.corsarios.core.model.MatchPhase.FLEET_BUILD
                || previousState.seed() != (newState == null ? -1 : newState.seed())
                || previousState.phase() == com.dsg.corsarios.core.model.MatchPhase.RESULT;
        this.previousState = newState;
        this.state = newState;
        if (newState == null || newState.board() == null) {
            return;
        }
        if (newMatch) {
            selectedShipId = null;
            hoveredShipId = null;
            previewCancelledKey = null;
            helpVisible = false;
            lastLog = logLine == null ? "" : logLine;
        }
        if (logLine != null && !logLine.isBlank()) {
            lastLog = logLine;
        }
        // Selecao so permanece se o navio ainda pode agir e e do jogador ativo
        ShipState sel = selectedShip();
        if (sel == null || sel.sunk() || sel.owner() != state.activePlayer() || sel.activatedThisTurn()
                || (state.activeShipId() != null && !state.activeShipId().equals(sel.id()))) {
            selectedShipId = state.activeShipId();
            previewCancelledKey = null;
        }
        // Converte o estado antes de recalcular destaques
        renderer.setState(state, config);
        refreshAll();
    }

    private ShipState selectedShip() {
        if (state == null || selectedShipId == null) {
            return null;
        }
        return state.findShip(selectedShipId).orElse(null);
    }

    private List<ShipState> visibleShips() {
        int viewer = state.activePlayer() < 0 ? 0 : state.activePlayer();
        return VisibilityRules.visibleShips(state, viewer, config);
    }

    private ShipState visibleShipAt(Sector cell) {
        if (cell == null) {
            return null;
        }
        for (ShipState ship : visibleShips()) {
            if (!ship.sunk() && cell.equals(ship.boardPos())) {
                return ship;
            }
        }
        return null;
    }

    private String previewKey(ShipState ship) {
        return ship == null ? "" : ship.id() + "@" + ship.boardPos();
    }

    private void refreshAll() {
        if (state == null || state.board() == null) {
            return;
        }
        headerLabel.setText("Tabuleiro 9×9 · Rodada " + state.round() + " · Turno de "
                + Textos.jogador(state.activePlayer()));
        fleetLabel.setText(buildFleetHtml());
        missionsLabel.setText(buildMissionsHtml());

        ShipState sel = selectedShip();
        Map<Sector, Integer> newReach = new HashMap<>();
        if (sel != null && !sel.movedThisActivation() && sel.boardPos() != null && sel.owner() == state.activePlayer()) {
            GameConfig.ShipSpec spec = config.ships().get(sel.classId());
            Set<Sector> occupied = occupiedSectors(sel.id());
            var passable = BoardMovementRules.passable(state.board().sectors(), state.board().size(), config);
            for (BoardMovementRules.MovementReach reach : BoardMovementRules.reachableSectors(
                    sel.boardPos(), spec, sel.sail(), state.board().size(), passable)) {
                if (!occupied.contains(reach.sector())) {
                    newReach.put(reach.sector(), reach.cost());
                }
            }
        }
        this.reachable = Map.copyOf(newReach);
        renderer.setReachable(reachable);
        renderer.setSelectedShipId(selectedShipId);

        boolean canEngage = sel != null && EngagementRules.canDeclare(state, sel.id(), config);
        boolean showPreview = canEngage && !previewKey(sel).equals(previewCancelledKey);
        if (showPreview) {
            EngagementRules.EngagementPreview preview = EngagementRules.preview(state, sel.id(),
                    state.activePlayer(), config);
            renderer.setEngagementPreview(preview);
            engagementOverlay.showPreview(preview, state, config);
        } else {
            renderer.setEngagementPreview(null);
            engagementOverlay.clear();
        }
        engageButton.setEnabled(canEngage);
        engageButton.setText(showPreview ? "Prévia ativa" : "Prévia de engajamento");
        endActivationButton.setEnabled(sel != null && sel.owner() == state.activePlayer() && !sel.activatedThisTurn());
        endTurnButton.setEnabled(state.activeShipId() == null);
        debugOverlay.update(actions.controller(), selectedShipId);
        refreshShipStatePanel();
        refreshStatus();
        revalidate();
        repaint();
    }

    private Set<Sector> occupiedSectors(String exceptShipId) {
        Set<Sector> occupied = new HashSet<>();
        for (ShipState other : state.ships()) {
            if (!other.id().equals(exceptShipId) && other.alive() && other.boardPos() != null) {
                occupied.add(other.boardPos());
            }
        }
        return occupied;
    }

    private String buildFleetHtml() {
        StringBuilder sb = new StringBuilder("<html>");
        for (int player = 0; player <= 1; player++) {
            sb.append("<b>").append(Textos.jogadorCurto(player)).append("</b>: ");
            List<String> parts = new ArrayList<>();
            for (ShipState ship : state.ships()) {
                if (ship.owner() != player) {
                    continue;
                }
                if (ship.sunk()) {
                    parts.add(ship.name() + " (afundado)");
                    continue;
                }
                GameConfig.ShipSpec spec = config.ships().get(ship.classId());
                int mov = spec == null ? 0 : BoardMovementRules.moveBudget(spec, ship.sail());
                String txt = ship.name() + " C" + ship.hull() + "/" + ship.hullMax() + " V" + ship.sail()
                        + "/" + ship.sailMax() + " Mov" + mov;
                if (ship.activatedThisTurn()) {
                    txt += " [ativado]";
                }
                if (Textos.isBonusPolvora(ship)) {
                    txt += " [Pólvora]";
                }
                parts.add(txt);
            }
            sb.append(parts.isEmpty() ? "—" : String.join(" · ", parts));
            if (player == 0) {
                sb.append("<br>");
            }
        }
        return sb.append("</html>").toString();
    }

    private String buildMissionsHtml() {
        StringBuilder sb = new StringBuilder("<html><body style='width:296px'><b>Missões ativas</b><br>");
        if (state.board().missions().isEmpty()) {
            sb.append("Nenhuma missão no tabuleiro.<br>");
        } else {
            for (MissionState m : state.board().missions()) {
                String nome = Textos.nomeMissao(config, m.type());
                if (nome.startsWith("Caixa de Suprimentos de ")) {
                    nome = nome.substring("Caixa de Suprimentos de ".length());
                }
                sb.append("• ").append(nome).append(" em ").append(Textos.coordenada(m.sector()));
                if ("polvora".equals(m.type())) {
                    sb.append(" (+").append(Textos.percentual(config.combat().powderFactor() - 1.0)).append(")");
                }
                sb.append("<br>");
            }
        }
        if (state.board().lighthouseSector() != null) {
            sb.append("<span style='color:#9FB2BF'>Farol em ")
                    .append(Textos.coordenada(state.board().lighthouseSector()))
                    .append(" (dado reservado · sem regra na F1)</span>");
        }
        return sb.append("</body></html>").toString();
    }

    private void refreshShipStatePanel() {
        String target = hoveredShipId;
        if (target != null) {
            ShipState hovered = state.findShip(target).orElse(null);
            boolean visible = hovered != null && visibleShips().stream().anyMatch(s -> s.id().equals(hovered.id()));
            if (!visible) {
                target = null;
            }
        }
        if (target == null && selectedShipId != null) {
            ShipState sel = state.findShip(selectedShipId).orElse(null);
            boolean visible = sel != null && visibleShips().stream().anyMatch(s -> s.id().equals(sel.id()));
            target = visible ? selectedShipId : null;
        }
        shipStatePanel.showShip(state, config, target);
    }

    private void refreshStatus() {
        if (helpVisible) {
            statusLabel.setForeground(ThemeTokens.LIGHTHOUSE_LIGHT);
            statusLabel.setText("Controles: clique seleciona/move · Tab próximo navio · Espaço encerra ativação · "
                    + "E engajar · T encerrar turno · Esc cancela · WASD/setas movem a câmera · roda = zoom · "
                    + "Home centra · F1 ajuda · F3 debug");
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

    private void handleCellClick(Sector cell, boolean secondary) {
        if (state == null || state.board() == null || state.phase() != com.dsg.corsarios.core.model.MatchPhase.BOARD_TURN) {
            return;
        }
        if (secondary || cell == null) {
            clearSelection();
            return;
        }
        ShipState sel = selectedShip();
        if (sel != null && !sel.movedThisActivation() && reachable.containsKey(cell)) {
            List<Sector> path = Pathfinder.shortestPath(sel.boardPos(), cell, state.board().size(),
                    BoardMovementRules.passable(state.board().sectors(), state.board().size(), config),
                    occupiedSectors(sel.id()), reachable.get(cell));
            if (path != null && !path.isEmpty()) {
                previewCancelledKey = null;
                actions.submit(new MoveShip(sel.id(), path));
                return;
            }
        }
        ShipState clicked = visibleShipAt(cell);
        if (clicked != null && clicked.owner() == state.activePlayer() && clicked.alive()
                && !clicked.activatedThisTurn()
                && (state.activeShipId() == null || state.activeShipId().equals(clicked.id()))) {
            selectedShipId = clicked.id();
            hoveredShipId = null;
            previewCancelledKey = null;
            refreshAll();
            return;
        }
        if (clicked != null) {
            // Mesa Aberta fixa no navio visivel clicado (inclusive inimigo), sem alterar estado
            hoveredShipId = clicked.id();
            refreshShipStatePanel();
            return;
        }
        if (sel != null) {
            showRejection("Destino fora do alcance de movimento de " + sel.name() + ".");
        }
    }

    private void handleHover(Sector cell) {
        if (state == null || state.board() == null) {
            return;
        }
        ShipState hovered = visibleShipAt(cell);
        String newHover = hovered == null ? null : hovered.id();
        if (newHover == null ? hoveredShipId != null : !newHover.equals(hoveredShipId)) {
            hoveredShipId = newHover;
            refreshShipStatePanel();
        }
        renderer.setHoverCell(cell);
    }

    private void engageAction() {
        if (state == null) {
            return;
        }
        ShipState sel = selectedShip();
        if (sel == null || !EngagementRules.canDeclare(state, sel.id(), config)) {
            showRejection("Selecione um navio com inimigo a até "
                    + config.board().engagementDeclareRadius() + " setor(es) para engajar.");
            return;
        }
        previewCancelledKey = null;
        refreshAll();
    }

    private void confirmEngagement() {
        ShipState sel = selectedShip();
        if (state == null || sel == null) {
            return;
        }
        actions.submit(new DeclareEngagement(sel.id()));
    }

    private void cancelEngagement() {
        ShipState sel = selectedShip();
        if (sel != null) {
            previewCancelledKey = previewKey(sel);
        }
        refreshAll();
    }

    private void endActivationAction() {
        ShipState sel = selectedShip();
        if (state == null || sel == null || sel.owner() != state.activePlayer() || sel.activatedThisTurn()) {
            showRejection("Selecione um navio do jogador ativo para encerrar a ativação.");
            return;
        }
        actions.submit(new EndActivation(sel.id()));
    }

    private void endTurnAction() {
        if (state == null || state.phase() != com.dsg.corsarios.core.model.MatchPhase.BOARD_TURN) {
            return;
        }
        if (state.activeShipId() != null) {
            showRejection("Encerre a ativação de " + state.activeShipId() + " antes de encerrar o turno.");
            return;
        }
        actions.submit(new EndTurn(state.activePlayer()));
    }

    private void clearSelection() {
        selectedShipId = null;
        hoveredShipId = null;
        previewCancelledKey = null;
        if (state != null) {
            refreshAll();
        }
    }

    private void cycleShip() {
        if (state == null || state.board() == null) {
            return;
        }
        List<ShipState> candidates = new ArrayList<>();
        for (ShipState ship : state.ships()) {
            if (ship.owner() == state.activePlayer() && ship.alive() && !ship.activatedThisTurn()
                    && ship.boardPos() != null
                    && (state.activeShipId() == null || state.activeShipId().equals(ship.id()))) {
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
        previewCancelledKey = null;
        refreshAll();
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

    /** API de teste/smoke headless: simula clique em celula. */
    public void clickCell(Sector cell) {
        handleCellClick(cell, false);
    }

    /** API de teste/smoke: simula hover em celula (Mesa Aberta). */
    public void hoverCell(Sector cell) {
        handleHover(cell);
    }

    public void rightClick() {
        handleCellClick(null, true);
    }

    /** API de teste: forca selecao de navio visivel do jogador ativo (se elegivel). */
    public boolean selectShip(String shipId) {
        if (state == null || state.board() == null) {
            return false;
        }
        ShipState ship = state.findShip(shipId).orElse(null);
        if (ship == null || ship.sunk() || ship.boardPos() == null || ship.owner() != state.activePlayer()
                || ship.activatedThisTurn()
                || (state.activeShipId() != null && !state.activeShipId().equals(shipId))) {
            return false;
        }
        selectedShipId = shipId;
        hoveredShipId = null;
        previewCancelledKey = null;
        refreshAll();
        return true;
    }

    public void pressTab() {
        cycleShip();
    }

    public void pressSpace() {
        endActivationAction();
    }

    public void pressE() {
        engageAction();
    }

    public void pressT() {
        endTurnAction();
    }

    public boolean engageButtonEnabled() {
        return engageButton.isEnabled();
    }

    public String selectedShipId() {
        return selectedShipId;
    }

    public Map<Sector, Integer> reachable() {
        return reachable;
    }

    public EngagementPreviewOverlay engagementOverlay() {
        return engagementOverlay;
    }

    public ShipStatePanel shipStatePanel() {
        return shipStatePanel;
    }

    public BoardRenderer renderer() {
        return renderer;
    }

    public String statusText() {
        return statusLabel.getText();
    }

    public String fleetText() {
        return fleetLabel.getText();
    }

    public String missionsText() {
        return missionsLabel.getText();
    }
}
