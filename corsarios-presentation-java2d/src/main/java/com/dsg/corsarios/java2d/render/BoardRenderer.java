package com.dsg.corsarios.java2d.render;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.BoardState;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.MissionState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.EngagementRules;
import com.dsg.corsarios.core.rules.RangeRules;
import com.dsg.corsarios.core.rules.VisibilityRules;
import com.dsg.corsarios.java2d.Textos;
import com.dsg.corsarios.java2d.theme.ThemeTokens;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.BasicStroke;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Ellipse2D;
import java.util.List;
import java.util.Map;

/**
 * Canvas isometrico do Tabuleiro 9x9 (F1-S6 {@code BoardView}/{@code BoardRenderer}). Desenha
 * terreno, Farol (dado reservado), missoes, alcance de movimento, previa de engajamento (raio 2,
 * setor de contato, candidatos) e navios visiveis pela visao do jogador do turno. Camera: pan por
 * WASD/setas/arrastar com botao do meio, zoom na roda, Home recentraliza. Cliques viram celula
 * para o {@link BoardPanel} decidir a acao (nenhuma regra aqui).
 */
public final class BoardRenderer extends JComponent {

    public interface Listener {
        void onCellClicked(Sector cell, boolean secondary);

        void onHoverCell(Sector cell);
    }

    private final Camera2D camera = new Camera2D();
    private GameConfig config;
    private MatchState state;
    private Listener listener;
    private String selectedShipId;
    private Sector hoverCell;
    private Map<Sector, Integer> reachable = Map.of();
    private EngagementRules.EngagementPreview engagementPreview;
    private boolean cameraFittedForSize;
    private int fittedSize = -1;
    private Point dragAnchor;

    public BoardRenderer() {
        setOpaque(true);
        setBackground(ThemeTokens.SEA_DEEP_DARK);
        setPreferredSize(new Dimension(920, 700));
        setFocusable(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.CROSSHAIR_CURSOR));
        addComponentListener(new ComponentAdapter() {
            @Override
            public void componentResized(ComponentEvent e) {
                camera.setViewport(Math.max(1, getWidth()), Math.max(1, getHeight()));
                int size = currentSize();
                if (size > 0) {
                    camera.fit(size);
                    fittedSize = size;
                    cameraFittedForSize = true;
                }
                repaint();
            }
        });
        MouseAdapter mouse = new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                requestFocusInWindow();
                if (e.getButton() == MouseEvent.BUTTON2 || (e.getButton() == MouseEvent.BUTTON1 && e.isAltDown())) {
                    dragAnchor = e.getPoint();
                    return;
                }
                Sector cell = pick(e.getX(), e.getY());
                if (listener != null) {
                    listener.onCellClicked(cell, e.getButton() == MouseEvent.BUTTON3 || e.isPopupTrigger());
                }
            }

            @Override
            public void mouseDragged(MouseEvent e) {
                if (dragAnchor != null) {
                    int dx = e.getX() - dragAnchor.x;
                    int dy = e.getY() - dragAnchor.y;
                    dragAnchor = e.getPoint();
                    camera.pan(dx, dy);
                    repaint();
                }
            }

            @Override
            public void mouseReleased(MouseEvent e) {
                dragAnchor = null;
            }

            @Override
            public void mouseMoved(MouseEvent e) {
                Sector cell = pick(e.getX(), e.getY());
                setHoverCell(cell);
                if (listener != null) {
                    listener.onHoverCell(cell);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                setHoverCell(null);
                if (listener != null) {
                    listener.onHoverCell(null);
                }
            }

            @Override
            public void mouseWheelMoved(MouseWheelEvent e) {
                double factor = e.getWheelRotation() < 0 ? 1.1 : 1 / 1.1;
                camera.zoomAt(e.getX(), e.getY(), factor);
                repaint();
            }
        };
        addMouseListener(mouse);
        addMouseMotionListener(mouse);
        addMouseWheelListener(mouse);
        installCameraKeys();
    }

    private void installCameraKeys() {
        InputMap im = getInputMap(WHEN_FOCUSED);
        ActionMap am = getActionMap();
        int step = 56;
        bindPan(im, am, "pressed LEFT", 0, step);
        bindPan(im, am, "pressed A", 0, step);
        bindPan(im, am, "pressed RIGHT", 0, -step);
        bindPan(im, am, "pressed D", 0, -step);
        bindPan(im, am, "pressed UP", step, 0);
        bindPan(im, am, "pressed W", step, 0);
        bindPan(im, am, "pressed DOWN", -step, 0);
        bindPan(im, am, "pressed S", -step, 0);
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_HOME, 0), "home");
        am.put("home", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                int size = currentSize();
                if (size > 0) {
                    camera.home(size);
                    repaint();
                }
            }
        });
    }

    private void bindPan(InputMap im, ActionMap am, String key, int dx, int dy) {
        im.put(KeyStroke.getKeyStroke(key), "pan_" + key);
        am.put("pan_" + key, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                camera.pan(dx, dy);
                repaint();
            }
        });
    }

    public Camera2D camera() {
        return camera;
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public void setState(MatchState state, GameConfig config) {
        this.state = state;
        this.config = config;
        int size = currentSize();
        if (size > 0 && (!cameraFittedForSize || fittedSize != size)) {
            camera.setViewport(Math.max(1, getWidth() > 0 ? getWidth() : getPreferredSize().width),
                    Math.max(1, getHeight() > 0 ? getHeight() : getPreferredSize().height));
            camera.fit(size);
            fittedSize = size;
            cameraFittedForSize = true;
        }
        repaint();
    }

    public void setSelectedShipId(String selectedShipId) {
        this.selectedShipId = selectedShipId;
        repaint();
    }

    public String selectedShipId() {
        return selectedShipId;
    }

    public void setReachable(Map<Sector, Integer> reachable) {
        this.reachable = reachable == null ? Map.of() : reachable;
        repaint();
    }

    public Map<Sector, Integer> reachable() {
        return reachable;
    }

    public void setEngagementPreview(EngagementRules.EngagementPreview preview) {
        this.engagementPreview = preview;
        repaint();
    }

    public EngagementRules.EngagementPreview engagementPreview() {
        return engagementPreview;
    }

    public void setHoverCell(Sector cell) {
        if (cell == null ? hoverCell == null : cell.equals(hoverCell)) {
            return;
        }
        this.hoverCell = cell;
        repaint();
    }

    public Sector hoverCell() {
        return hoverCell;
    }

    private int currentSize() {
        if (state == null || state.board() == null) {
            return -1;
        }
        return state.board().size();
    }

    /** Celula sob o ponto de tela (coordenadas do componente), ou null. */
    public Sector pick(int sx, int sy) {
        return camera.pick(sx, sy);
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int w = getWidth();
        int h = getHeight();
        g.setColor(ThemeTokens.SEA_DEEP_DARK);
        g.fillRect(0, 0, w, h);

        if (state == null || state.board() == null || config == null) {
            RenderSupport.drawText(g, "Aguardando o tabuleiro…", 24, 40, ThemeTokens.MUTED,
                    ThemeTokens.sans(15, Font.PLAIN));
            g.dispose();
            return;
        }
        BoardState board = state.board();
        int size = board.size();
        if (getWidth() > 0 && getHeight() > 0) {
            camera.setViewport(getWidth(), getHeight());
        }
        RenderSupport.drawGrid(g, camera, size, (x, y) -> board.terrainAt(new Sector(x, y)));
        RenderSupport.drawLighthouse(g, camera, board.lighthouseSector());

        // Alcance de movimento do navio selecionado (verde #7BE38E)
        for (Map.Entry<Sector, Integer> e : reachable.entrySet()) {
            RenderSupport.fillCell(g, camera, e.getKey(), ThemeTokens.PA_AVAILABLE, 0.22f);
            RenderSupport.strokeCell(g, camera, e.getKey(), ThemeTokens.PA_AVAILABLE, new BasicStroke(1.6f));
        }

        // Previa de engajamento: raio de 2 setores ao redor do contato, contato e candidatos
        if (engagementPreview != null) {
            int pull = config.board().engagementPullRadius();
            Sector contact = engagementPreview.contactSector();
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    Sector c = new Sector(x, y);
                    int d = RangeRules.chebyshev(contact, c);
                    if (d <= pull && d > 0) {
                        RenderSupport.fillCell(g, camera, c, ThemeTokens.ALLY, 0.08f);
                        RenderSupport.strokeCell(g, camera, c, ThemeTokens.withAlpha(ThemeTokens.ALLY, 120),
                                ThemeTokens.dashed(1.2f, 4f, 4f));
                    }
                }
            }
            RenderSupport.fillCell(g, camera, contact, ThemeTokens.AMBER, 0.30f);
            RenderSupport.strokeCell(g, camera, contact, ThemeTokens.AMBER, ThemeTokens.stroke(3f));
            for (EngagementRules.Candidate candidate : engagementPreview.allCandidates()) {
                ShipState cs = state.findShip(candidate.shipId()).orElse(null);
                if (cs == null || cs.boardPos() == null) {
                    continue;
                }
                java.awt.geom.Point2D.Double c = RenderSupport.center(camera, cs.boardPos());
                double r = 30 * camera.zoom();
                g.setColor(ThemeTokens.AMBER);
                g.setStroke(ThemeTokens.dashed(2f, 5f, 3f));
                g.draw(new Ellipse2D.Double(c.x - r, c.y - r * 0.62, r * 2, r * 1.24));
                RenderSupport.drawText(g, String.valueOf(candidate.distance()), (float) (c.x + r * 0.78),
                        (float) (c.y - r * 0.35), ThemeTokens.LIGHTHOUSE_LIGHT, ThemeTokens.mono(12, Font.BOLD));
            }
        }

        // Missoes ativas
        for (MissionState mission : board.missions()) {
            String label = "Pólvora";
            if (config.missions() != null && config.missions().get(mission.type()) != null) {
                String full = config.missions().get(mission.type()).name();
                label = full.indexOf(' ') > 0 ? full.substring(full.lastIndexOf(' ') + 1) : full;
            }
            RenderSupport.drawMission(g, camera, mission.sector(), label);
        }

        // Navios visiveis pela visao do jogador do turno
        int viewer = state.activePlayer() < 0 ? 0 : state.activePlayer();
        List<ShipState> visible = VisibilityRules.visibleShips(state, viewer, config);
        for (ShipState ship : visible) {
            if (ship.sunk() || ship.boardPos() == null) {
                continue;
            }
            boolean selected = ship.id().equals(selectedShipId);
            boolean hovered = ship.boardPos().equals(hoverCell);
            RenderSupport.drawShip(g, camera, ship, null, ship.boardPos(), ship.bowHeading(), viewer, selected,
                    hovered);
        }

        // Celula sob o cursor
        if (hoverCell != null) {
            RenderSupport.strokeCell(g, camera, hoverCell, ThemeTokens.PARCHMENT, ThemeTokens.stroke(1.8f));
        }

        // Dicas de controle no rodape
        String hint = "Clique seleciona/move · Tab próximo · Espaço encerra ativação · E engajar · "
                + "T encerrar turno · Esc cancela · WASD câmera · roda zoom · Home centra";
        g.setFont(ThemeTokens.sans(11, Font.PLAIN));
        int tw = g.getFontMetrics().stringWidth(hint);
        g.setColor(ThemeTokens.withAlpha(ThemeTokens.SEA_DEEP_DARK, 200));
        g.fillRect(12, h - 30, Math.min(w - 24, tw + 16), 20);
        g.setColor(ThemeTokens.MUTED);
        g.drawString(hint, 20, h - 16);
        g.dispose();
    }
}
