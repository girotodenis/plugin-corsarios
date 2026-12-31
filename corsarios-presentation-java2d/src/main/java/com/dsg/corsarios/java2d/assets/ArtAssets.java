package com.dsg.corsarios.java2d.assets;

import com.dsg.corsarios.core.model.Direction;

import javax.imageio.ImageIO;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Biblioteca de artes da apresentacao Java2D (Fase 1 artistica): carrega PNGs do classpath em
 * {@code assets/art/...} com cache e devolve {@code null} quando o arquivo nao existe, permitindo
 * que os renderizadores/paineis mantenham o greybox como fallback. Pode ser desligada para testes
 * com {@code -Dcorsarios.art.disabled=true}.
 */
public final class ArtAssets {

    private static final String ROOT = "assets/art/";
    private static final Map<String, BufferedImage> CACHE = new HashMap<>();
    private static final Map<String, BufferedImage> TINT_CACHE = new HashMap<>();

    private ArtAssets() {
    }

    /** Artes ligadas por padrao; desligaveis via propriedade para comparar com o greybox. */
    public static boolean enabled() {
        return !Boolean.getBoolean("corsarios.art.disabled");
    }

    public static void clearCache() {
        synchronized (CACHE) {
            CACHE.clear();
            TINT_CACHE.clear();
        }
    }

    /** Carrega (com cache) um PNG relativo a {@code assets/art/}; null se ausente ou arte desligada. */
    public static BufferedImage image(String relativePath) {
        if (!enabled() || relativePath == null || relativePath.isBlank()) {
            return null;
        }
        synchronized (CACHE) {
            if (CACHE.containsKey(relativePath)) {
                return CACHE.get(relativePath);
            }
            BufferedImage loaded = null;
            try (InputStream in = ArtAssets.class.getClassLoader().getResourceAsStream(ROOT + relativePath)) {
                if (in != null) {
                    loaded = ImageIO.read(in);
                }
            } catch (Exception ignored) {
                loaded = null;
            }
            CACHE.put(relativePath, loaded);
            return loaded;
        }
    }

    /** Tile isometrico 2:1 conforme terreno e variacao deterministica de agua. */
    public static BufferedImage tile(String terrain, int x, int y, boolean nearIsland) {
        String path;
        if ("island".equals(terrain)) {
            path = "tiles/ilha_rochedo.png";
        } else if ("reef".equals(terrain)) {
            path = "tiles/recife.png";
        } else if ("cove".equals(terrain)) {
            path = "tiles/enseada.png";
        } else if ("fog".equals(terrain)) {
            path = "tiles/neblina_densa.png";
        } else if ("storm".equals(terrain)) {
            path = "tiles/anel_tempestade.png";
        } else {
            // Mar aberto: variacao sutil e deterministica (sem RNG) de agua rasa/espuma.
            int h = Math.floorMod(x * 17 + y * 31 + x * y * 7, 41);
            if (nearIsland) {
                path = h % 7 == 0 ? "tiles/mar_espuma.png" : "tiles/mar_profundo.png";
            } else if (h == 0) {
                path = "tiles/mar_raso.png";
            } else if (h == 1) {
                path = "tiles/mar_espuma.png";
            } else {
                path = "tiles/mar_profundo.png";
            }
        }
        return image(path);
    }

    public static BufferedImage tile(String terrain) {
        return tile(terrain, 0, 0, false);
    }

    /** Farol do Arquipelago por estado (F1 usa neutro; estados completos ficam prontos para F2). */
    public static BufferedImage lighthouse(String state) {
        String st = state == null || state.isBlank() ? "neutro" : state;
        return image("lighthouse/" + st + ".png");
    }

    /** Marcador de missao por id/tipo (fallback para polvora). */
    public static BufferedImage mission(String type) {
        String t = type == null ? "" : type;
        String file = switch (t) {
            case "naufrago", "naufrago_sinalizador" -> "missions/naufrago_64.png";
            case "blindagem", "restos_blindagem" -> "missions/blindagem_64.png";
            case "posto_de_vigia", "posto_vigia" -> "missions/posto_vigia_64.png";
            default -> "missions/polvora_128.png";
        };
        return image(file);
    }

    /**
     * Sprite do navio na direcao da proa. Usa o kit Corsarios como base; para o jogador 2 procura
     * primeiro {@code sprites/bucaneiros/...} e, se ausente, aplica tingimento coral/ocre no kit
     * Corsarios (mantendo o asset original intacto).
     */
    public static BufferedImage ship(String classId, int owner, Direction bow) {
        String cls = normalizeClass(classId);
        String dir = (bow == null ? Direction.N : bow).name();
        if (owner == 1) {
            BufferedImage enemyKit = image("sprites/bucaneiros/" + cls + "/" + dir + ".png");
            if (enemyKit != null) {
                return enemyKit;
            }
            return tintedEnemy(image("sprites/corsarios/" + cls + "/" + dir + ".png"), cls + "/" + dir);
        }
        return image("sprites/corsarios/" + cls + "/" + dir + ".png");
    }

    public static BufferedImage ship(String classId, int owner) {
        return ship(classId, owner, Direction.N);
    }

    private static String normalizeClass(String classId) {
        if (classId == null) {
            return "escuna";
        }
        return switch (classId) {
            case "caravela", "fragata", "galeao", "escuna" -> classId;
            default -> "escuna";
        };
    }

    /** Converte o azul-imperial do kit Corsarios em vermelho/ocre dos Bucaneiros. */
    private static BufferedImage tintedEnemy(BufferedImage src, String cacheKey) {
        if (src == null) {
            return null;
        }
        synchronized (TINT_CACHE) {
            if (TINT_CACHE.containsKey(cacheKey)) {
                return TINT_CACHE.get(cacheKey);
            }
            int w = src.getWidth();
            int h = src.getHeight();
            BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            float[] hsb = new float[3];
            for (int y = 0; y < h; y++) {
                for (int x = 0; x < w; x++) {
                    int argb = src.getRGB(x, y);
                    int a = (argb >>> 24) & 0xFF;
                    if (a == 0) {
                        continue;
                    }
                    int r = (argb >> 16) & 0xFF;
                    int g = (argb >> 8) & 0xFF;
                    int b = argb & 0xFF;
                    Color.RGBtoHSB(r, g, b, hsb);
                    float hue = hsb[0] * 360f;
                    if (b > r + 18 && b > g * 1.08f && hue >= 185f && hue <= 260f) {
                        // leque azul -> vermelho/ocre: escuros viram vermelho-sangue, claros viram ocre
                        float brightness = hsb[2];
                        float targetHue = brightness > 0.62f ? 28f : 354f;
                        float targetSat = Math.min(1f, hsb[1] * 0.92f);
                        Color c = Color.getHSBColor(targetHue / 360f, targetSat,
                                Math.min(1f, brightness * 1.04f));
                        argb = (a << 24) | (c.getRed() << 16) | (c.getGreen() << 8) | c.getBlue();
                    }
                    out.setRGB(x, y, argb);
                }
            }
            TINT_CACHE.put(cacheKey, out);
            return out;
        }
    }

    // ---------------------------------------------------------------- UI

    public static BufferedImage panel(String key) {
        String file = switch (key == null ? "" : key) {
            case "hud_top" -> "ui/panels/ui_painel_hud_topo.png";
            case "sheet" -> "ui/panels/ui_painel_ficha_navio.png";
            case "mesa" -> "ui/panels/ui_painel_mesa_aberta.png";
            case "mission" -> "ui/panels/ui_painel_missao.png";
            case "tooltip" -> "ui/panels/ui_painel_tooltip.png";
            case "parchment" -> "ui/panels/ui_painel_pergaminho.png";
            default -> "ui/panels/ui_painel_escuro_latao.png";
        };
        return image(file);
    }

    public static BufferedImage pip(String key) {
        String file = switch (key == null ? "" : key) {
            case "gasto" -> "ui/panels/ui_pip_pa_gasto_24x24.png";
            case "movimento" -> "ui/panels/ui_pip_pa_movimento_24x24.png";
            case "sobrecarga" -> "ui/panels/ui_pip_pa_sobrecarga_24x24.png";
            default -> "ui/panels/ui_pip_pa_disponivel_24x24.png";
        };
        return image(file);
    }

    public static BufferedImage button(String kind, String state) {
        String k = switch (kind == null ? "" : kind) {
            case "contorno" -> "contorno";
            case "icone" -> "icone";
            default -> "latao";
        };
        String st = switch (state == null ? "" : state) {
            case "ativo", "rollover" -> "ativo";
            case "pressionado", "pressed" -> "pressionado";
            case "desabilitado", "disabled" -> "desabilitado";
            default -> "normal";
        };
        // botao de icone nao tem variante "normal" com esse nome? tem: ui_botao_icone_normal
        return image("ui/buttons/ui_botao_" + k + "_" + st + ".png");
    }

    public static BufferedImage card(String kind, boolean selected, boolean disabled) {
        String base = "skill".equals(kind) ? "skill" : "arma";
        String state = disabled ? "desabilitada" : selected ? "selecionada" : "normal";
        return image("ui/cards/ui_carta_" + base + "_" + state + ".png");
    }

    public static BufferedImage bar(String kind, String state) {
        String k = "velame".equals(kind) ? "velame" : "casco";
        String st = state == null ? "cheia" : state;
        return image("ui/bars/ui_barra_" + k + "_" + st + ".png");
    }

    public static BufferedImage ring(String key) {
        String file = switch (key == null ? "" : key) {
            case "aliado" -> "ui/rings/ui_anel_selecao_aliado.png";
            case "inimigo" -> "ui/rings/ui_anel_inimigo.png";
            case "brace" -> "ui/rings/ui_anel_brace.png";
            case "evasao" -> "ui/rings/ui_anel_evasao.png";
            case "alcance" -> "ui/rings/ui_anel_alcance.png";
            case "bloqueio" -> "ui/rings/ui_anel_bloqueio.png";
            case "contato" -> "ui/rings/ui_anel_contato.png";
            case "ameaca_hachura" -> "ui/rings/ui_anel_ameaca_hachura.png";
            case "ameaca_morteiro" -> "ui/rings/ui_anel_ameaca_morteiro.png";
            case "ameaca_fogo" -> "ui/rings/ui_anel_ameaca_fogo.png";
            default -> null;
        };
        return file == null ? null : image(file);
    }

    public static BufferedImage seal(String key) {
        String file = switch (key == null ? "" : key) {
            case "frontal" -> "ui/seals/ui_marcador_angulo_frontal.png";
            case "flanco" -> "ui/seals/ui_marcador_angulo_flanco.png";
            case "popa" -> "ui/seals/ui_marcador_angulo_popa.png";
            case "vigia" -> "ui/seals/ui_selo_vigia_farol.png";
            default -> null;
        };
        return file == null ? null : image(file);
    }

    public static BufferedImage background(String key) {
        String file = switch (key == null ? "" : key) {
            case "result_victory" -> "backgrounds/result_victory.png";
            case "result_defeat" -> "backgrounds/result_defeat.png";
            default -> "backgrounds/menu_key_art.png";
        };
        return image(file);
    }

    /** Icone 96x96 do catalogo (arma/skill/status/missao/recurso); tenta normal/ativo/desabilitado. */
    public static BufferedImage icon(String logicalName, String state) {
        if (logicalName == null || logicalName.isBlank()) {
            return null;
        }
        String st = switch (state == null ? "" : state) {
            case "ativo" -> "ativo";
            case "desabilitado" -> "desabilitado";
            default -> "normal";
        };
        BufferedImage img = image("ui/icons/icon_" + logicalName + "_" + st + ".png");
        if (img == null && !"normal".equals(st)) {
            img = image("ui/icons/icon_" + logicalName + "_normal.png");
        }
        return img;
    }

    public static BufferedImage weaponIcon(String weaponId, boolean active, boolean disabled) {
        String name = weaponId == null ? "" : weaponId;
        String id = switch (name) {
            case "canhao_leve" -> "arma_canhao_leve";
            case "morteiro" -> "arma_morteiro";
            case "caronada" -> "arma_caronada";
            case "canhao_longo" -> "arma_canhao_longo";
            case "tiro_corrente" -> "arma_tiro_corrente";
            default -> null;
        };
        if (id == null) {
            return null;
        }
        return icon(id, disabled ? "desabilitado" : active ? "ativo" : "normal");
    }

    public static BufferedImage skillIcon(String skillId, boolean active, boolean disabled) {
        String name = skillId == null ? "" : skillId;
        String id = switch (name) {
            case "manobra_evasao" -> "skill_manobra_evasao";
            case "reparo_emergencia" -> "skill_reparo_emergencia";
            case "blindagem_reforcada" -> "skill_blindagem_reforcada";
            case "velas_de_corrida" -> "skill_velas_corrida";
            case "cortina_fumaca" -> "skill_cortina_fumaca";
            case "barris_piche" -> "skill_barris_piche";
            default -> null;
        };
        if (id == null) {
            return null;
        }
        return icon(id, disabled ? "desabilitado" : active ? "ativo" : "normal");
    }

    // ---------------------------------------------------------------- desenho

    /** Desenha a imagem cobrindo o retangulo (cover/crop central), sem distorcer. */
    public static void drawCover(Graphics2D g, BufferedImage img, int x, int y, int w, int h) {
        if (img == null || w <= 0 || h <= 0) {
            return;
        }
        double sx = w / (double) img.getWidth();
        double sy = h / (double) img.getHeight();
        double scale = Math.max(sx, sy);
        int dw = (int) Math.ceil(img.getWidth() * scale);
        int dh = (int) Math.ceil(img.getHeight() * scale);
        int dx = x + (w - dw) / 2;
        int dy = y + (h - dh) / 2;
        Composite old = g.getComposite();
        java.awt.Shape oldClip = g.getClip();
        g.clipRect(x, y, w, h);
        g.drawImage(img, dx, dy, dw, dh, null);
        g.setClip(oldClip);
        g.setComposite(old);
    }

    /** Desenha a imagem escalada dentro de um retangulo (sem cortar). */
    public static void drawFit(Graphics2D g, BufferedImage img, double x, double y, double w, double h,
                               double alpha) {
        if (img == null || w <= 0 || h <= 0) {
            return;
        }
        Composite old = g.getComposite();
        if (alpha < 0.999f) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, (float) alpha)));
        }
        g.drawImage(img, (int) Math.round(x), (int) Math.round(y), (int) Math.round(w), (int) Math.round(h), null);
        g.setComposite(old);
    }

    /** Desenha a imagem com pivo em (px, py) do bitmap posicionado em (ax, ay) na tela. */
    public static void drawAnchored(Graphics2D g, BufferedImage img, double ax, double ay, double px, double py,
                                    double scaleX, double scaleY, double alpha) {
        if (img == null) {
            return;
        }
        Composite old = g.getComposite();
        if (alpha < 0.999f) {
            g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, (float) alpha)));
        }
        int w = (int) Math.round(img.getWidth() * scaleX);
        int h = (int) Math.round(img.getHeight() * scaleY);
        int x = (int) Math.round(ax - px * scaleX);
        int y = (int) Math.round(ay - py * scaleY);
        g.drawImage(img, x, y, w, h, null);
        g.setComposite(old);
    }

    /** 9-slice: estica centro/bordas mantendo cantos de {@code corner} px. */
    public static void drawNineSlice(Graphics2D g, BufferedImage img, int x, int y, int w, int h, int corner) {
        if (img == null || w <= 0 || h <= 0) {
            return;
        }
        int iw = img.getWidth();
        int ih = img.getHeight();
        int c = Math.max(0, Math.min(corner, Math.min(iw / 2, ih / 2)));
        int cw = Math.min(c, Math.max(0, w / 2));
        int ch = Math.min(c, Math.max(0, h / 2));
        int[] xs = {0, c, iw - c, iw};
        int[] ys = {0, c, ih - c, ih};
        int[] dxs = {x, x + cw, x + w - cw, x + w};
        int[] dys = {y, y + ch, y + h - ch, y + h};
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                int sw = xs[col + 1] - xs[col];
                int sh = ys[row + 1] - ys[row];
                int dw = dxs[col + 1] - dxs[col];
                int dh = dys[row + 1] - dys[row];
                if (sw <= 0 || sh <= 0 || dw <= 0 || dh <= 0) {
                    continue;
                }
                g.drawImage(img, dxs[col], dys[row], dxs[col + 1], dys[row + 1],
                        xs[col], ys[row], xs[col + 1], ys[row + 1], null);
            }
        }
    }

    /** Overlay escuro em gradiente vertical para legibilidade de texto sobre ilustracoes. */
    public static void scrim(Graphics2D g, int x, int y, int w, int h, Color base, int topAlpha, int bottomAlpha) {
        java.awt.GradientPaint paint = new java.awt.GradientPaint(0, y,
                new Color(base.getRed(), base.getGreen(), base.getBlue(), topAlpha),
                0, y + h, new Color(base.getRed(), base.getGreen(), base.getBlue(), bottomAlpha));
        Composite old = g.getComposite();
        g.setPaint(paint);
        g.fillRect(x, y, w, h);
        g.setComposite(old);
    }

    /** Area util para testes/inspecao: retorna uma copia do retangulo (nao usado em producao). */
    public static Rectangle bounds(BufferedImage img) {
        return img == null ? new Rectangle() : new Rectangle(0, 0, img.getWidth(), img.getHeight());
    }
}
