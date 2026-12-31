package com.dsg.corsarios.app.assets;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Convencao de nomes e ids logicos de assets (Guia de Arte §11 e arquitetura 07 §1/§6).
 *
 * <pre>
 * Nome do frame no atlas (snake_case, sem acento):        logicalId estavel:
 *   ship_{tipo}_{facao}_{dir}_{estado}              <->   ship/{tipo}/{facao}/{dir}/{estado}
 *   tile_{bioma}_{elemento...}                      <->   tile/{bioma}/{elemento...}
 *   icon_{id...}_{estado}                           <->   icon/{id...}/{estado}
 *   vfx_{efeito...}_{fase}                          <->   vfx/{efeito...}/{fase}
 * </pre>
 *
 * <p>{@code dir} = 0..7 (0 = Norte, sentido horario; Guia §11); {@code estado} de navio =
 * idle/navegar/girar/disparar/receber_dano/brace/evasao/afundar; {@code estado} de icone =
 * normal/ativo/desabilitado/bloqueado. Os helpers servem o Programador e o Artista (F1/F2/F3) e
 * alimentam o {@link AssetValidator}. Nao contem regra de jogo.</p>
 */
public final class AssetIds {

    public static final List<String> SHIP_TYPES = List.of("escuna", "caravela", "fragata", "galeao");
    public static final List<String> FACTIONS = List.of("corsario", "bucaneiro");
    public static final List<String> SHIP_STATES = List.of(
            "idle", "navegar", "girar", "disparar", "receber_dano", "brace", "evasao", "afundar");
    public static final List<String> ICON_STATES = List.of("normal", "ativo", "desabilitado", "bloqueado");
    public static final int DIRECTION_COUNT = 8;

    private static final Pattern SNAKE = Pattern.compile("^[a-z][a-z0-9]*(?:_[a-z0-9]+)*$");
    /** Token que aceita variante/fase numerica (ex.: "0", "fase_1"), sem acento/hifen. */
    private static final Pattern TOKEN = Pattern.compile("^[a-z0-9]+(?:_[a-z0-9]+)*$");

    private AssetIds() {
    }

    public enum Category {
        SHIP,
        TILE,
        ICON,
        VFX
    }

    /**
     * Resultado do parse de um nome de frame na convencao. Campos especificos por categoria:
     * {@code shipType}/{@code faction}/{@code direction} para SHIP; {@code state} para SHIP/ICON;
     * {@code area} para TILE (bioma); {@code detail} para TILE (elemento), ICON (id) e VFX (efeito).
     */
    public record ParsedFrame(Category category, String frameName, String logicalId, String shipType,
                              String faction, Integer direction, String state, String area, String detail) {
    }

    // ------------------------------------------------------------------ construtores de nome

    public static String shipFrameName(String shipType, String faction, int direction, String state) {
        requireShipType(shipType);
        requireFaction(faction);
        requireDirection(direction);
        requireShipState(state);
        return "ship_" + shipType + "_" + faction + "_" + direction + "_" + state;
    }

    public static String shipLogicalId(String shipType, String faction, int direction, String state) {
        requireShipType(shipType);
        requireFaction(faction);
        requireDirection(direction);
        requireShipState(state);
        return "ship/" + shipType + "/" + faction + "/" + direction + "/" + state;
    }

    public static String tileFrameName(String bioma, String elemento) {
        requireSnake(bioma, "bioma");
        requireSnake(elemento, "elemento");
        return "tile_" + bioma + "_" + elemento;
    }

    public static String tileLogicalId(String bioma, String elemento) {
        requireSnake(bioma, "bioma");
        requireSnake(elemento, "elemento");
        return "tile/" + bioma + "/" + elemento;
    }

    public static String iconFrameName(String id, String estado) {
        requireSnake(id, "id do icone");
        requireIconState(estado);
        return "icon_" + id + "_" + estado;
    }

    public static String iconLogicalId(String id, String estado) {
        requireSnake(id, "id do icone");
        requireIconState(estado);
        return "icon/" + id + "/" + estado;
    }

    public static String vfxFrameName(String efeito, String fase) {
        requireSnake(efeito, "efeito");
        requireToken(fase, "fase");
        return "vfx_" + efeito + "_" + fase;
    }

    public static String vfxLogicalId(String efeito, String fase) {
        requireSnake(efeito, "efeito");
        requireToken(fase, "fase");
        return "vfx/" + efeito + "/" + fase;
    }

    // ------------------------------------------------------------------ parse/validacao

    /**
     * Interpreta um nome de frame na convencao; vazio se nao for snake_case valido ou nao seguir
     * uma das quatro categorias com os valores canonicos (tipo/faccao/dir/estado).
     */
    public static Optional<ParsedFrame> parseFrameName(String frameName) {
        if (frameName == null || !SNAKE.matcher(frameName).matches()) {
            return Optional.empty();
        }
        String[] t = frameName.split("_");
        if (t.length == 0) {
            return Optional.empty();
        }
        return switch (t[0]) {
            case "ship" -> parseShip(frameName, t);
            case "tile" -> parseTile(frameName, t);
            case "icon" -> parseIcon(frameName, t);
            case "vfx" -> parseVfx(frameName, t);
            default -> Optional.empty();
        };
    }

    /** logicalId canonico derivado do nome do frame, ou vazio se o nome for invalido. */
    public static Optional<String> canonicalLogicalId(String frameName) {
        return parseFrameName(frameName).map(ParsedFrame::logicalId);
    }

    private static Optional<ParsedFrame> parseShip(String frameName, String[] t) {
        if (t.length < 5) {
            return Optional.empty();
        }
        String shipType = t[1];
        String faction = t[2];
        String dirToken = t[3];
        // Estados como "receber_dano" tem underscore: o estado e o restante apos a direcao.
        String state = join(t, 4, t.length);
        if (!SHIP_TYPES.contains(shipType) || !FACTIONS.contains(faction) || !SHIP_STATES.contains(state)) {
            return Optional.empty();
        }
        if (dirToken.length() != 1 || dirToken.charAt(0) < '0' || dirToken.charAt(0) > '7') {
            return Optional.empty();
        }
        int dir = dirToken.charAt(0) - '0';
        String logical = "ship/" + shipType + "/" + faction + "/" + dir + "/" + state;
        return Optional.of(new ParsedFrame(Category.SHIP, frameName, logical, shipType, faction, dir, state,
                shipType, faction));
    }

    private static Optional<ParsedFrame> parseTile(String frameName, String[] t) {
        if (t.length < 3) {
            return Optional.empty();
        }
        String bioma = t[1];
        String elemento = join(t, 2, t.length);
        return Optional.of(new ParsedFrame(Category.TILE, frameName, "tile/" + bioma + "/" + elemento,
                null, null, null, null, bioma, elemento));
    }

    private static Optional<ParsedFrame> parseIcon(String frameName, String[] t) {
        if (t.length < 3) {
            return Optional.empty();
        }
        String estado = t[t.length - 1];
        if (!ICON_STATES.contains(estado)) {
            return Optional.empty();
        }
        String id = join(t, 1, t.length - 1);
        return Optional.of(new ParsedFrame(Category.ICON, frameName, "icon/" + id + "/" + estado,
                null, null, null, estado, null, id));
    }

    private static Optional<ParsedFrame> parseVfx(String frameName, String[] t) {
        if (t.length < 3) {
            return Optional.empty();
        }
        String efeito = join(t, 1, t.length - 1);
        String fase = t[t.length - 1];
        return Optional.of(new ParsedFrame(Category.VFX, frameName, "vfx/" + efeito + "/" + fase,
                null, null, null, fase, null, efeito));
    }

    private static String join(String[] tokens, int from, int toExclusive) {
        StringBuilder sb = new StringBuilder();
        for (int i = from; i < toExclusive; i++) {
            if (sb.length() > 0) {
                sb.append('_');
            }
            sb.append(tokens[i]);
        }
        return sb.toString();
    }

    /** true se o texto e um token snake_case valido (minusculas/digitos, sem acento, sem vazio). */
    public static boolean isSnakeCase(String text) {
        return text != null && SNAKE.matcher(text).matches();
    }

    private static void requireSnake(String value, String label) {
        if (!isSnakeCase(value)) {
            throw new IllegalArgumentException(label + " deve ser snake_case minusculo sem acento: " + value);
        }
    }

    private static void requireToken(String value, String label) {
        if (value == null || !TOKEN.matcher(value).matches()) {
            throw new IllegalArgumentException(label + " deve ser token minusculo sem acento: " + value);
        }
    }

    private static void requireShipType(String shipType) {
        if (shipType == null || !SHIP_TYPES.contains(shipType)) {
            throw new IllegalArgumentException("tipo de casco invalido: " + shipType + " (use " + SHIP_TYPES + ")");
        }
    }

    private static void requireFaction(String faction) {
        if (faction == null || !FACTIONS.contains(faction)) {
            throw new IllegalArgumentException("faccao invalida: " + faction + " (use " + FACTIONS + ")");
        }
    }

    private static void requireShipState(String state) {
        if (state == null || !SHIP_STATES.contains(state)) {
            throw new IllegalArgumentException("estado de navio invalido: " + state + " (use " + SHIP_STATES + ")");
        }
    }

    private static void requireIconState(String estado) {
        if (estado == null || !ICON_STATES.contains(estado)) {
            throw new IllegalArgumentException("estado de icone invalido: " + estado + " (use " + ICON_STATES + ")");
        }
    }

    private static void requireDirection(int direction) {
        if (direction < 0 || direction >= DIRECTION_COUNT) {
            throw new IllegalArgumentException("direcao deve estar em 0..7: " + direction);
        }
    }
}
