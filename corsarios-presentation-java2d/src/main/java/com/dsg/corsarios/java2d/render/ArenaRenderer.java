package com.dsg.corsarios.java2d.render;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.ArenaEdge;
import com.dsg.corsarios.core.model.ArenaShipState;
import com.dsg.corsarios.core.model.ArenaState;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.java2d.Textos;
import com.dsg.corsarios.java2d.theme.ThemeTokens;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.BasicStroke;
import java.awt.Color;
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
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.Map;

/**
 * Canvas isometrico da Arena 12x12 (F1-S6 {@code ArenaView}/{@code ArenaRenderer}). Desenha
 * terreno herdado do blueprint, zona de implantacao da borda, movimento alcancavel, alcance da
 * arma selecionada, area 3x3, linha de visao bloqueada e previa de posicionamento (proa). Toda a
 * decisao de regra fica nos paineis/core; aqui apenas apresentacao.
 */
public final class ArenaRenderer extends JComponent {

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
    private int weaponSlot = -1;
    private TargetPreview.Preview preview;
    private ArenaEdge deployEdge;
    private Direction deployProa = Direction.N;
    private boolean cameraFitted;
    private int fittedSize = -1;
    private Point dragAnchor;

    public ArenaRenderer() {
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
                    cameraFitted = true;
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
        if (size > 0 && (!cameraFitted || fittedSize != size)) {
            camera.setViewport(Math.max(1, getWidth() > 0 ? getWidth() : getPreferredSize().width),
                    Math.max(1, getHeight() > 0 ? getHeight() : getPreferredSize().height));
            camera.fit(size);
            fittedSize = size;
            cameraFitted = true;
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

    public void setWeaponSlot(int weaponSlot) {
        this.weaponSlot = weaponSlot;
        repaint();
    }

    public int weaponSlot() {
        return weaponSlot;
    }

    public void setPreview(TargetPreview.Preview preview) {
        this.preview = preview;
        repaint();
    }

    public TargetPreview.Preview preview() {
        return preview;
    }

    public void setDeploySelection(ArenaEdge edge, Direction proa) {
        this.deployEdge = edge;
        this.deployProa = proa == null ? Direction.N : proa;
        repaint();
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
        if (state == null || state.arena() == null) {
            return -1;
        }
        return state.arena().size();
    }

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
        if (state == null || state.arena() == null || config == null) {
            RenderSupport.drawText(g, "Aguardando a arena…", 24, 40, ThemeTokens.MUTED,
                    ThemeTokens.sans(15, Font.PLAIN));
            g.dispose();
            return;
        }
        ArenaState arena = state.arena();
        int size = arena.size();
        if (getWidth() > 0 && getHeight() > 0) {
            camera.setViewport(getWidth(), getHeight());
        }
        RenderSupport.drawGrid(g, camera, size, (x, y) -> arena.terrainAt(new Sector(x, y)));

        boolean deploy = state.phase() == MatchPhase.ARENA_DEPLOY;
        if (deploy) {
            paintDeployZone(g, arena, size);
        }

        // Movimento alcancavel (verde) quando nenhuma arma esta selecionada
        for (Map.Entry<Sector, Integer> e : reachable.entrySet()) {
            RenderSupport.fillCell(g, camera, e.getKey(), ThemeTokens.PA_AVAILABLE, 0.22f);
            RenderSupport.strokeCell(g, camera, e.getKey(), ThemeTokens.PA_AVAILABLE, new BasicStroke(1.6f));
        }

        // Alcance da arma selecionada (verde suave) e previa (alvo/area/LoS)
        if (!deploy && weaponSlot >= 0 && selectedShipId != null) {
            for (Sector c : TargetPreview.rangeCells(state, selectedShipId, weaponSlot, config)) {
                RenderSupport.fillCell(g, camera, c, ThemeTokens.PA_AVAILABLE, 0.08f);
                RenderSupport.strokeCell(g, camera, c, ThemeTokens.withAlpha(ThemeTokens.PA_AVAILABLE, 130),
                        ThemeTokens.dashed(1.1f, 4f, 4f));
            }
        }
        if (!deploy && preview != null) {
            if (preview.valid() && preview.arc()) {
                for (Sector c : preview.areaCells()) {
                    RenderSupport.fillCell(g, camera, c, ThemeTokens.AMBER, 0.30f);
                    RenderSupport.strokeCell(g, camera, c, ThemeTokens.AMBER, ThemeTokens.stroke(2.2f));
                }
            } else if (preview.valid() && preview.target() != null) {
                RenderSupport.fillCell(g, camera, preview.target(), ThemeTokens.AMBER, 0.38f);
                RenderSupport.strokeCell(g, camera, preview.target(), ThemeTokens.AMBER, ThemeTokens.stroke(2.4f));
            }
            for (Sector b : preview.blockingCells()) {
                RenderSupport.fillCell(g, camera, b, ThemeTokens.DAMAGE, 0.35f);
                RenderSupport.strokeCell(g, camera, b, ThemeTokens.DAMAGE, ThemeTokens.stroke(2f));
            }
            if (preview.target() != null && preview.losRequired() && preview.losBlocked() && preview.origin() != null) {
                Point2D.Double a = RenderSupport.center(camera, preview.origin());
                Point2D.Double bpt = RenderSupport.center(camera, preview.target());
                g.setColor(ThemeTokens.DAMAGE);
                g.setStroke(ThemeTokens.dashed(2f, 6f, 4f));
                g.drawLine((int) a.x, (int) a.y, (int) bpt.x, (int) bpt.y);
            }
        }

        // Navios implantados
        int viewer = arena.activePlayer() < 0 ? 0 : arena.activePlayer();
        for (ArenaShipState as : arena.ships()) {
            if (as.pos() == null) {
                continue;
            }
            ShipState ship = state.findShip(as.shipId()).orElse(null);
            if (ship == null || ship.sunk()) {
                continue;
            }
            boolean selected = as.shipId().equals(selectedShipId) || as.shipId().equals(state.activeShipId());
            boolean hovered = as.pos().equals(hoverCell);
            RenderSupport.drawShip(g, camera, ship, as, as.pos(), as.bow(), viewer, selected, hovered);
        }

        if (hoverCell != null) {
            RenderSupport.strokeCell(g, camera, hoverCell, ThemeTokens.PARCHMENT, ThemeTokens.stroke(1.8f));
            String terr = arena.terrainAt(hoverCell);
            RenderSupport.drawText(g, "Célula " + Textos.coordenada(hoverCell) + " · " + Textos.terreno(terr),
                    (float) (camera.cellCenter(hoverCell.x(), hoverCell.y()).x - 46),
                    (float) (camera.cellCenter(hoverCell.x(), hoverCell.y()).y - camera.scaledTileH() * 0.55),
                    ThemeTokens.PARCHMENT, ThemeTokens.sans(11, Font.BOLD));
        }

        String hint = deploy
                ? "Implantação: escolha borda e proa, clique na zona destacada · Q/E gira proa · Esc cancela"
                : "Clique seleciona/move · Q/E gira · 1–5 arma · 6–9 habilidade · Espaço encerra ativação · "
                + "T encerrar turno · Esc cancela";
        g.setFont(ThemeTokens.sans(11, Font.PLAIN));
        int tw = g.getFontMetrics().stringWidth(hint);
        g.setColor(ThemeTokens.withAlpha(ThemeTokens.SEA_DEEP_DARK, 200));
        g.fillRect(12, h - 30, Math.min(w - 24, tw + 16), 20);
        g.setColor(ThemeTokens.MUTED);
        g.drawString(hint, 20, h - 16);
        g.dispose();
    }

    private void paintDeployZone(Graphics2D g, ArenaState arena, int size) {
        if (arena.deploymentIndex() >= arena.deploymentOrder().size()) {
            return;
        }
        String shipId = arena.deploymentOrder().get(arena.deploymentIndex());
        ArenaShipState as = arena.findShip(shipId).orElse(null);
        if (as == null) {
            return;
        }
        boolean isDefender = as.owner() == arena.defenderPlayer();
        ArenaEdge edge;
        if (isDefender) {
            edge = arena.defenderEdge() != null ? arena.defenderEdge() : deployEdge;
        } else {
            edge = arena.defenderEdge() == null ? null : arena.defenderEdge().opposite();
        }
        if (edge == null) {
            return;
        }
        int rows = config.arena().deployRows();
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                Sector c = new Sector(x, y);
                if (!edge.inDeployZone(c, size, rows)) {
                    continue;
                }
                if ("island".equals(arena.terrainAt(c))) {
                    continue;
                }
                boolean occupied = arena.ships().stream().anyMatch(s -> c.equals(s.pos()));
                Color color = occupied ? ThemeTokens.DISABLED : ThemeTokens.PA_AVAILABLE;
                RenderSupport.fillCell(g, camera, c, color, occupied ? 0.10f : 0.18f);
                RenderSupport.strokeCell(g, camera, c, ThemeTokens.withAlpha(ThemeTokens.PA_AVAILABLE, 130), ThemeTokens.stroke(1.2f));
            }
        }
        if (hoverCell != null && edge.inDeployZone(hoverCell, size, rows) && !"island".equals(arena.terrainAt(hoverCell))) {
            Point2D.Double c = RenderSupport.center(camera, hoverCell);
            double[] vec = IsoMath.directionScreenVector(deployProa.dx(), deployProa.dy(), camera.scaledTileW(),
                    camera.scaledTileH());
            double len = 26 * camera.zoom();
            Path2D.Double arrow = new Path2D.Double();
            arrow.moveTo(c.x + vec[0] * len, c.y + vec[1] * len);
            arrow.lineTo(c.x - vec[0] * 10 - vec[1] * 6, c.y - vec[1] * 10 + vec[0] * 6);
            arrow.lineTo(c.x - vec[0] * 10 + vec[1] * 6, c.y - vec[1] * 10 - vec[0] * 6);
            arrow.closePath();
            g.setColor(ThemeTokens.LIGHTHOUSE_LIGHT);
            g.fill(arrow);
        }
    }
}
