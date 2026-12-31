package com.dsg.corsarios.java2d.render;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.ArenaShipState;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.java2d.assets.ArtAssets;
import com.dsg.corsarios.java2d.theme.ThemeTokens;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.awt.RenderingHints;

/**
 * Desenho greybox compartilhado entre Tabuleiro e Arena: tiles isometricos, destaques de celula,
 * marcadores de missao/Farol e navios (silhueta por porte, proa inequivoca, anel aliado ciano
 * solido + triangulo / inimigo coral tracejado + losango, selecao em latao). Formas e cores do
 * Guia de Arte §2/§7; nada depende apenas de cor.
 */
final class RenderSupport {

    private RenderSupport() {
    }

    static Shape diamond(Camera2D cam, Sector cell) {
        Point2D.Double c = cam.cellCenter(cell.x(), cell.y());
        double[][] pts = IsoMath.diamond(c.x, c.y, cam.scaledTileW(), cam.scaledTileH());
        Path2D.Double path = new Path2D.Double();
        path.moveTo(pts[0][0], pts[0][1]);
        for (int i = 1; i < pts.length; i++) {
            path.lineTo(pts[i][0], pts[i][1]);
        }
        path.closePath();
        return path;
    }

    static void fillCell(Graphics2D g, Camera2D cam, Sector cell, Color color, float alpha) {
        Shape d = diamond(cam, cell);
        Composite old = g.getComposite();
        g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g.setColor(color);
        g.fill(d);
        g.setComposite(old);
    }

    static void strokeCell(Graphics2D g, Camera2D cam, Sector cell, Color color, BasicStroke stroke) {
        g.setColor(color);
        g.setStroke(stroke);
        g.draw(diamond(cam, cell));
    }

    static Color terrainFill(String terrain) {
        if (terrain == null) {
            return ThemeTokens.SEA_DEEP;
        }
        return switch (terrain) {
            case "island" -> ThemeTokens.STONE;
            case "cove", "reef" -> ThemeTokens.SEA_SHALLOW;
            case "fog" -> new Color(0x35505C);
            case "storm" -> ThemeTokens.SEA_DEEP_DARK;
            default -> ThemeTokens.SEA_DEEP;
        };
    }

    static Color terrainStroke(String terrain) {
        if ("island".equals(terrain)) {
            return ThemeTokens.SAND;
        }
        return ThemeTokens.withAlpha(ThemeTokens.FOAM, 110);
    }

    /** Desenha a grade inteira com terreno por celula (lista linear y*size+x). */
    static void drawGrid(Graphics2D g, Camera2D cam, int size, java.util.function.BiFunction<Integer, Integer, String> terrainAt) {
        Object oldInterp = g.getRenderingHint(RenderingHints.KEY_INTERPOLATION);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                Sector cell = new Sector(x, y);
                String terrain = terrainAt.apply(x, y);
                Shape d = diamond(cam, cell);
                boolean nearIsland = nearIsland(terrainAt, size, x, y);
                BufferedImage tile = ArtAssets.tile(terrain, x, y, nearIsland);
                if (tile != null) {
                    Graphics2D tg = (Graphics2D) g.create();
                    tg.clip(d);
                    Rectangle2D b = d.getBounds2D();
                    int ix = (int) Math.floor(b.getMinX()) - 1;
                    int iy = (int) Math.floor(b.getMinY()) - 1;
                    int iw = (int) Math.ceil(b.getWidth()) + 2;
                    int ih = (int) Math.ceil(b.getHeight()) + 2;
                    tg.drawImage(tile, ix, iy, iw, ih, null);
                    tg.dispose();
                    // grade discreta para leitura tatica das celulas
                    g.setColor(ThemeTokens.withAlpha(ThemeTokens.SEA_DEEP_DARK,
                            "island".equals(terrain) ? 65 : 34));
                    g.setStroke(new BasicStroke(1f));
                    g.draw(d);
                    continue;
                }
                // fallback greybox geometrico
                g.setColor(terrainFill(terrain));
                g.fill(d);
                if ("island".equals(terrain)) {
                    Point2D.Double c = cam.cellCenter(x, y);
                    Path2D.Double rock = new Path2D.Double();
                    rock.moveTo(c.x, c.y - cam.scaledTileH() * 0.26);
                    rock.lineTo(c.x + cam.scaledTileW() * 0.20, c.y);
                    rock.lineTo(c.x, c.y + cam.scaledTileH() * 0.16);
                    rock.lineTo(c.x - cam.scaledTileW() * 0.20, c.y);
                    rock.closePath();
                    g.setColor(new Color(0x8B968F));
                    g.fill(rock);
                }
                g.setColor(terrainStroke(terrain));
                g.setStroke(new BasicStroke(1f));
                g.draw(d);
            }
        }
        if (oldInterp != null) {
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, oldInterp);
        }
    }

    private static boolean nearIsland(java.util.function.BiFunction<Integer, Integer, String> terrainAt,
                                      int size, int x, int y) {
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                if (dx == 0 && dy == 0) {
                    continue;
                }
                int nx = x + dx;
                int ny = y + dy;
                if (nx < 0 || ny < 0 || nx >= size || ny >= size) {
                    continue;
                }
                if ("island".equals(terrainAt.apply(nx, ny))) {
                    return true;
                }
            }
        }
        return false;
    }

    /** Coordenadas do centro do tile em pixels de tela. */
    static Point2D.Double center(Camera2D cam, Sector cell) {
        return cam.cellCenter(cell.x(), cell.y());
    }

    /** Marcador de missao (Polvora): arte quando disponivel + rotulo de acessibilidade. */
    static void drawMission(Graphics2D g, Camera2D cam, Sector sector, String label) {
        Point2D.Double c = center(cam, sector);
        double z = cam.zoom();
        BufferedImage marker = ArtAssets.mission("polvora");
        if (marker != null) {
            double size = 46 * z;
            // sombra/brilho suave sobre a agua e marcador com ancora na base
            g.setColor(ThemeTokens.withAlpha(ThemeTokens.SEA_DEEP_DARK, 95));
            g.fill(new Ellipse2D.Double(c.x - size * 0.30, c.y + size * 0.10, size * 0.60, size * 0.24));
            g.setColor(ThemeTokens.withAlpha(ThemeTokens.LIGHTHOUSE_LIGHT, 55));
            g.fill(new Ellipse2D.Double(c.x - size * 0.42, c.y - size * 0.34, size * 0.84, size * 0.68));
            ArtAssets.drawAnchored(g, marker, c.x, c.y + size * 0.20,
                    marker.getWidth() / 2.0, marker.getHeight() * 0.78, size / marker.getWidth(),
                    size / marker.getWidth(), 1f);
        } else {
            double r = 13 * z;
            Composite old = g.getComposite();
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.85f));
            g.setColor(ThemeTokens.CHARCOAL);
            g.fill(new RoundRectangle2D.Double(c.x - r * 1.25, c.y - r, r * 2.5, r * 1.8, 6, 6));
            g.setComposite(old);
            g.setColor(ThemeTokens.AMBER);
            g.setStroke(ThemeTokens.stroke(2f));
            g.draw(new RoundRectangle2D.Double(c.x - r * 1.25, c.y - r, r * 2.5, r * 1.8, 6, 6));
            g.fillOval((int) (c.x - 2), (int) (c.y - r - 4), 4, 4);
        }
        String shortLabel = label == null ? "?" : label.length() > 10 ? label.substring(0, 10) : label;
        g.setFont(ThemeTokens.sans(10, Font.BOLD));
        FontMetrics fm = g.getFontMetrics();
        int tw = fm.stringWidth(shortLabel);
        int ty = (int) (c.y + 24 * z);
        g.setColor(ThemeTokens.withAlpha(ThemeTokens.SEA_DEEP_DARK, 220));
        g.fillRect((int) (c.x - tw / 2.0 - 2), ty, tw + 4, fm.getHeight() - 1);
        g.setColor(ThemeTokens.LIGHTHOUSE_LIGHT);
        g.drawString(shortLabel, (float) (c.x - tw / 2.0), ty + fm.getAscent() - 1);
    }

    /** Farol do Arquipelago (dado reservado na F1: sem regra ativa, arte neutra + rotulo). */
    static void drawLighthouse(Graphics2D g, Camera2D cam, Sector sector) {
        if (sector == null) {
            return;
        }
        Point2D.Double c = center(cam, sector);
        double z = cam.zoom();
        BufferedImage farol = ArtAssets.lighthouse("neutro");
        if (farol != null) {
            double targetW = 72 * z;
            double scale = targetW / farol.getWidth();
            g.setColor(ThemeTokens.withAlpha(ThemeTokens.LIGHTHOUSE_LIGHT, 70));
            g.fill(new Ellipse2D.Double(c.x - 30 * z, c.y - 12 * z, 60 * z, 24 * z));
            ArtAssets.drawAnchored(g, farol, c.x, c.y + 8 * z, farol.getWidth() / 2.0,
                    farol.getHeight() - 12, scale, scale, 1f);
        } else {
            g.setColor(ThemeTokens.withAlpha(ThemeTokens.LIGHTHOUSE_LIGHT, 90));
            g.fill(new Ellipse2D.Double(c.x - 20 * z, c.y - 10 * z, 40 * z, 20 * z));
            g.setColor(ThemeTokens.PARCHMENT);
            Path2D.Double tower = new Path2D.Double();
            tower.moveTo(c.x - 8 * z, c.y + 5 * z);
            tower.lineTo(c.x - 5 * z, c.y - 18 * z);
            tower.lineTo(c.x + 5 * z, c.y - 18 * z);
            tower.lineTo(c.x + 8 * z, c.y + 5 * z);
            tower.closePath();
            g.fill(tower);
            g.setColor(ThemeTokens.CHARCOAL);
            g.setStroke(ThemeTokens.stroke(1.5f));
            g.draw(tower);
            g.setColor(ThemeTokens.LIGHTHOUSE_LIGHT);
            g.fill(new Ellipse2D.Double(c.x - 5 * z, c.y - 23 * z, 10 * z, 8 * z));
        }
        g.setColor(ThemeTokens.BRASS);
        g.setFont(ThemeTokens.sans(10, Font.BOLD));
        String label = "Farol";
        FontMetrics fm = g.getFontMetrics();
        int tw = fm.stringWidth(label);
        int ly = (int) (c.y + 14 * z);
        g.setColor(ThemeTokens.SEA_DEEP_DARK);
        g.fillRect((int) (c.x - tw / 2.0 - 2), ly, tw + 4, fm.getHeight() - 1);
        g.setColor(ThemeTokens.LIGHTHOUSE_LIGHT);
        g.drawString(label, (float) (c.x - tw / 2.0), ly + fm.getAscent() - 1);
    }

    /**
     * Desenha um navio na celula {@code pos}: arte do casco na direcao da proa (kit Corsarios;
     * Bucaneiros usa kit proprio se existir ou tingimento coral/ocre), anel de faccao relativa
     * (aliado ciano solido + triangulo / inimigo coral tracejado + losango), aneis de Brace/Evasao
     * e rotulos de casco/velame/PA. Fallback geometrico greybox quando a arte nao existe.
     */
    static void drawShip(Graphics2D g, Camera2D cam, ShipState ship, ArenaShipState arenaShip, Sector pos,
                         Direction bow, int viewerPlayer, boolean selected, boolean hovered) {
        if (pos == null) {
            return;
        }
        Point2D.Double c = center(cam, pos);
        double z = cam.zoom();
        boolean ally = ship.owner() == viewerPlayer;
        Direction d = bow == null ? Direction.N : bow;
        double rx = cam.scaledTileW() * 0.34;
        double ry = cam.scaledTileH() * 0.34;

        // Anel de faccao relativa: arte quando disponivel, senao forma + cor
        BufferedImage ring = ArtAssets.ring(ally ? "aliado" : "inimigo");
        if (ring != null) {
            double rw = cam.scaledTileW() * 0.74;
            double rh = cam.scaledTileH() * 0.86;
            ArtAssets.drawFit(g, ring, c.x - rw / 2.0, c.y - rh / 2.0 + 2 * z, rw, rh, ally ? 0.95f : 0.88f);
        } else {
            g.setColor(ally ? ThemeTokens.ALLY : ThemeTokens.ENEMY);
            g.setStroke(ally ? ThemeTokens.stroke(2.4f * (float) Math.sqrt(z))
                    : ThemeTokens.dashed(2.2f * (float) Math.sqrt(z), 6f, 4f));
            g.draw(new Ellipse2D.Double(c.x - rx, c.y - ry * 1.6, rx * 2, ry * 3.2));
        }

        // Aneis de estado na arena (Brace/Evasao) com a arte do Guia
        if (arenaShip != null && arenaShip.braceCharges() > 0) {
            BufferedImage brace = ArtAssets.ring("brace");
            if (brace != null) {
                double rw = cam.scaledTileW() * 0.82;
                double rh = cam.scaledTileH() * 0.94;
                ArtAssets.drawFit(g, brace, c.x - rw / 2.0, c.y - rh / 2.0 + 2 * z, rw, rh, 0.95f);
            }
        }
        if (arenaShip != null && arenaShip.evasionActive()) {
            BufferedImage ev = ArtAssets.ring("evasao");
            if (ev != null) {
                double rw = cam.scaledTileW() * 0.90;
                double rh = cam.scaledTileH() * 1.02;
                ArtAssets.drawFit(g, ev, c.x - rw / 2.0, c.y - rh / 2.0, rw, rh, 0.92f);
            }
        }

        // Marcador de forma acima do navio: triangulo (aliado) / losango (inimigo)
        double my = c.y - ry * 2.3;
        Path2D.Double marker = new Path2D.Double();
        double ms = 5.5 * Math.sqrt(z);
        if (ally) {
            marker.moveTo(c.x, my - ms);
            marker.lineTo(c.x + ms, my + ms);
            marker.lineTo(c.x - ms, my + ms);
        } else {
            marker.moveTo(c.x, my - ms);
            marker.lineTo(c.x + ms, my);
            marker.lineTo(c.x, my + ms);
            marker.lineTo(c.x - ms, my);
        }
        marker.closePath();
        g.setColor(ally ? ThemeTokens.ALLY : ThemeTokens.ENEMY);
        g.fill(marker);

        // Halo de selecao/hover
        if (selected || hovered) {
            g.setColor(selected ? ThemeTokens.BRASS : ThemeTokens.withAlpha(ThemeTokens.PARCHMENT, 160));
            g.setStroke(ThemeTokens.stroke(selected ? 3.0f : 1.8f));
            double sr = rx * 1.22;
            g.draw(new Ellipse2D.Double(c.x - sr, c.y - sr * 1.55, sr * 2, sr * 3.1));
        }

        BufferedImage sprite = ArtAssets.ship(ship.classId(), ship.owner(), d);
        if (sprite != null) {
            // sombra suave na linha d'agua + sprite ancorado no pivo (base/linha d'agua)
            g.setColor(new Color(0, 0, 0, 70));
            g.fill(new Ellipse2D.Double(c.x - cam.scaledTileW() * 0.26, c.y - cam.scaledTileH() * 0.04,
                    cam.scaledTileW() * 0.52, cam.scaledTileH() * 0.26));
            double scale = 0.95 * z;
            double pivotX = sprite.getWidth() / 2.0;
            double pivotY = sprite.getHeight() - 16.0;
            ArtAssets.drawAnchored(g, sprite, c.x, c.y + 6 * z, pivotX, pivotY, scale, scale, 1f);
        } else {
            // Fallback geometrico greybox orientado pela proa
            double size = hullScale(ship.classId());
            double[] vec = IsoMath.directionScreenVector(d.dx(), d.dy(), cam.scaledTileW(), cam.scaledTileH());
            double angle = Math.atan2(vec[1], vec[0]);
            AffineTransform old = g.getTransform();
            g.translate(c.x, c.y);
            g.rotate(angle);
            double len = 38 * size * z;
            double wid = 17 * size * z;
            g.setColor(ThemeTokens.factionFill(ship.owner()));
            Shape hull = new Ellipse2D.Double(-len * 0.52, -wid * 0.5, len, wid);
            g.fill(hull);
            g.setColor(ThemeTokens.CHARCOAL);
            g.setStroke(ThemeTokens.stroke(1.6f));
            g.draw(hull);
            g.setColor(ThemeTokens.factionSail(ship.owner()));
            Shape sail = new RoundRectangle2D.Double(-len * 0.10, -wid * 0.32, len * 0.42, wid * 0.64, 6, 6);
            g.fill(sail);
            g.setColor(ThemeTokens.CHARCOAL);
            g.draw(sail);
            g.setColor(ThemeTokens.WOOD_LIGHT);
            g.setStroke(ThemeTokens.stroke(1.4f));
            g.drawLine((int) (-len * 0.30), 0, (int) (len * 0.44), 0);
            g.setColor(ThemeTokens.PARCHMENT);
            g.setStroke(ThemeTokens.stroke(2f));
            double tipX = len * 0.64;
            g.drawLine((int) (len * 0.38), 0, (int) tipX, 0);
            Path2D.Double arrow = new Path2D.Double();
            arrow.moveTo(tipX, 0);
            arrow.lineTo(tipX - 6, -4);
            arrow.lineTo(tipX - 6, 4);
            arrow.closePath();
            g.fill(arrow);
            g.setTransform(old);
        }

        // Rotulo compacto em uma linha: nome curto + casco/velame (+ PA na arena)
        String name = shortName(ship.name()) + " C" + ship.hull() + " V" + ship.sail();
        if (arenaShip != null) {
            name += " PA" + arenaShip.apRemaining();
        }
        g.setFont(ThemeTokens.sans(10, Font.BOLD));
        FontMetrics fm = g.getFontMetrics();
        int tw = fm.stringWidth(name);
        int ty = (int) (c.y + ry * 2.1 + 11 * z);
        g.setColor(ThemeTokens.withAlpha(ThemeTokens.SEA_DEEP_DARK, 210));
        g.fillRect((int) (c.x - tw / 2.0 - 3), ty - fm.getAscent(), tw + 6, fm.getHeight());
        g.setColor(arenaShip != null && arenaShip.activatedThisTurn() ? ThemeTokens.DISABLED : ThemeTokens.INK);
        g.drawString(name, (float) (c.x - tw / 2.0), ty);
    }

    private static String shortName(String name) {
        if (name == null) {
            return "";
        }
        return name.length() > 12 ? name.substring(0, 12) : name;
    }

    private static double hullScale(String classId) {
        if (classId == null) {
            return 1.0;
        }
        return switch (classId) {
            case "escuna" -> 0.72;
            case "caravela" -> 0.86;
            case "fragata" -> 1.02;
            case "galeao" -> 1.18;
            default -> 1.0;
        };
    }

    static void drawText(Graphics2D g, String text, float x, float y, Color color, Font font) {
        g.setFont(font);
        g.setColor(ThemeTokens.withAlpha(ThemeTokens.SEA_DEEP_DARK, 190));
        g.drawString(text, x + 1, y + 1);
        g.setColor(color);
        g.drawString(text, x, y);
    }
}
