package com.dsg.corsarios.app.assets;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Validador de atlas/lote de assets (roda em teste/CI, sem UI/IO). Regras (arquitetura 07 §6):
 *
 * <ul>
 *   <li>chaves duplicadas em {@code frames}/{@code corsarios.frames} e {@code logicalId} duplicado
 *       ({@code DUPLICATE_FRAME_NAME}/{@code DUPLICATE_LOGICAL_ID});</li>
 *   <li>todo frame de {@code corsarios.frames} existe em {@code frames}
 *       ({@code MISSING_ATLAS_FRAME}) e todo frame de {@code frames} tem metadados
 *       ({@code ORPHAN_FRAME} — orfaos sao ERRO, conforme checklist 07 §9);</li>
 *   <li>nome do frame na convencao do Guia §11/{@link AssetIds} ({@code INVALID_FRAME_NAME}) e
 *       {@code logicalId} igual ao canonico derivado do nome ({@code INVALID_LOGICAL_ID});</li>
 *   <li>{@code pivot} dentro do frame ({@code PIVOT_OUT_OF_BOUNDS}) e coerente com o
 *       {@code anchor} (aviso {@code ANCHOR_PIVOT_MISMATCH});</li>
 *   <li>{@code anchor} normalizada em 0..1 ({@code MISSING_ANCHOR}/{@code ANCHOR_OUT_OF_RANGE});</li>
 *   <li>{@code padding} minimo para sprites de navio (padrao 16 px, configuravel em
 *       {@link Options#shipMinPadding()}; codigos {@code MISSING_PADDING},
 *       {@code PADDING_INSUFFICIENT}, {@code PADDING_EXCEEDS_FRAME});</li>
 *   <li>{@code facing} 0..7 e igual a direcao do nome em frames de navio
 *       ({@code MISSING_FACING}, {@code FACING_OUT_OF_RANGE}, {@code FACING_MISMATCH});</li>
 *   <li>lote de navios: para cada {@link ShipRequirement} configurado, exige as 8 direcoes
 *       0..7 ({@code MISSING_DIRECTION}); lista vazia por padrao (greybox/F1 nao exige lote
 *       completo; F2/F3 configuram os cascos/faccoes/estados exigidos);</li>
 *   <li>{@code corsarios.schemaVersion} presente e igual a {@link AtlasParser#SUPPORTED_SCHEMA_VERSION}
 *       ({@code MISSING_CORSARIOS_BLOCK}, {@code MISSING_SCHEMA_VERSION}, {@code UNSUPPORTED_SCHEMA_VERSION}).</li>
 * </ul>
 *
 * <p>Erros bloqueiam ({@code ok()==false}); avisos nao bloqueiam. Nao valida pixels do PNG (isso e
 * feito pelo loader Java2D, que conhece as dimensoes da imagem).</p>
 */
public final class AssetValidator {

    /** Padding minimo padrao de sprites de navio (Guia de Arte §11 / arquitetura 07 §3). */
    public static final int DEFAULT_SHIP_MIN_PADDING = 16;

    private AssetValidator() {
    }

    /** Exigencia de lote de navios: casco + faccao + estado, com as 8 direcoes 0..7 presentes. */
    public record ShipRequirement(String shipType, String faction, String state) {
        public ShipRequirement {
            if (shipType == null || !AssetIds.SHIP_TYPES.contains(shipType)) {
                throw new IllegalArgumentException("tipo de casco invalido: " + shipType);
            }
            if (faction == null || !AssetIds.FACTIONS.contains(faction)) {
                throw new IllegalArgumentException("faccao invalida: " + faction);
            }
            if (state == null || !AssetIds.SHIP_STATES.contains(state)) {
                throw new IllegalArgumentException("estado de navio invalido: " + state);
            }
        }
    }

    /** Opcoes do validador: padding minimo de navio e lote de navios exigido (configuravel). */
    public record Options(int shipMinPadding, Set<ShipRequirement> requiredShipBatches) {

        public Options {
            if (shipMinPadding < 0) {
                throw new IllegalArgumentException("shipMinPadding nao pode ser negativo: " + shipMinPadding);
            }
            requiredShipBatches = requiredShipBatches == null ? Set.of()
                    : Collections.unmodifiableSet(new LinkedHashSet<>(requiredShipBatches));
        }

        public static Options defaults() {
            return new Options(DEFAULT_SHIP_MIN_PADDING, Set.of());
        }

        public Options withShipMinPadding(int padding) {
            return new Options(padding, requiredShipBatches);
        }

        /** Acrescenta um lote de navios exigido (8 direcoes de casco/faccao/estado). */
        public Options requireShipBatch(String shipType, String faction, String state) {
            LinkedHashSet<ShipRequirement> set = new LinkedHashSet<>(requiredShipBatches);
            set.add(new ShipRequirement(shipType, faction, state));
            return new Options(shipMinPadding, set);
        }

        /** Opcoes para o lote completo de um casco/faccao nos estados informados. */
        public Options requireShipStates(String shipType, String faction, List<String> states) {
            Options out = this;
            if (states != null) {
                for (String state : states) {
                    out = out.requireShipBatch(shipType, faction, state);
                }
            }
            return out;
        }
    }

    /** Valida com as opcoes padrao (padding de navio 16 px, nenhum lote de navios exigido). */
    public static AssetValidationResult validate(AtlasDocument document) {
        return validate(document, Options.defaults());
    }

    /** Valida o documento com as opcoes informadas. */
    public static AssetValidationResult validate(AtlasDocument document, Options options) {
        if (document == null) {
            throw new IllegalArgumentException("documento de atlas obrigatorio");
        }
        Options opts = options == null ? Options.defaults() : options;
        List<AssetIssue> issues = new ArrayList<>(document.parseIssues());

        if (!document.hasCorsariosBlock()) {
            issues.add(AssetIssue.error("MISSING_CORSARIOS_BLOCK", "",
                    "Bloco 'corsarios' ausente no JSON do atlas"));
        } else {
            String sv = document.schemaVersion();
            if (sv == null || sv.isBlank()) {
                issues.add(AssetIssue.error("MISSING_SCHEMA_VERSION", "corsarios.schemaVersion",
                        "'corsarios.schemaVersion' ausente"));
            } else if (!AtlasParser.SUPPORTED_SCHEMA_VERSION.equals(sv)) {
                issues.add(AssetIssue.error("UNSUPPORTED_SCHEMA_VERSION", "corsarios.schemaVersion",
                        "schemaVersion '" + sv + "' nao suportada (esperada "
                                + AtlasParser.SUPPORTED_SCHEMA_VERSION + ")"));
            }
        }

        Map<String, String> logicalIdToFrame = new LinkedHashMap<>();
        for (AtlasMeta meta : document.metaFrames().values()) {
            String frameName = meta.frameName();
            AtlasFrame frame = document.frames().get(frameName);
            Optional<AssetIds.ParsedFrame> parsedOpt = AssetIds.parseFrameName(frameName);

            if (frame == null) {
                issues.add(AssetIssue.error("MISSING_ATLAS_FRAME", frameName,
                        "Frame referenciado em corsarios.frames nao existe em 'frames'"));
            } else {
                if (frame.x() < 0 || frame.y() < 0 || frame.w() <= 0 || frame.h() <= 0) {
                    issues.add(AssetIssue.error("INVALID_FRAME_RECT", frameName,
                            "Retangulo invalido em frames: x=" + frame.x() + ", y=" + frame.y()
                                    + ", w=" + frame.w() + ", h=" + frame.h()));
                }
            }

            if (parsedOpt.isEmpty()) {
                issues.add(AssetIssue.error("INVALID_FRAME_NAME", frameName,
                        "Nome fora da convencao snake_case/Guia §11 (ship_/tile_/icon_/vfx_) ou com valor invalido: "
                                + frameName));
            } else {
                AssetIds.ParsedFrame parsed = parsedOpt.get();
                String logical = meta.logicalId();
                if (logical == null || logical.isBlank()) {
                    issues.add(AssetIssue.error("MISSING_LOGICAL_ID", frameName,
                            "Metadados sem 'logicalId'"));
                } else if (!logical.equals(parsed.logicalId())) {
                    issues.add(AssetIssue.error("INVALID_LOGICAL_ID", frameName,
                            "logicalId '" + logical + "' difere do canonico '" + parsed.logicalId()
                                    + "' derivado de '" + frameName + "'"));
                }
            }

            String logical = meta.logicalId();
            if (logical != null && !logical.isBlank()) {
                String previous = logicalIdToFrame.putIfAbsent(logical, frameName);
                if (previous != null) {
                    issues.add(AssetIssue.error("DUPLICATE_LOGICAL_ID", frameName,
                            "logicalId duplicado '" + logical + "' (ja usado por '" + previous + "')"));
                }
            }

            if (meta.missingAnchor()) {
                issues.add(AssetIssue.error("MISSING_ANCHOR", frameName,
                        "Metadados sem 'anchor' numerico {x,y}"));
            } else if (meta.anchorX() < 0.0 || meta.anchorX() > 1.0
                    || meta.anchorY() < 0.0 || meta.anchorY() > 1.0) {
                issues.add(AssetIssue.error("ANCHOR_OUT_OF_RANGE", frameName,
                        "anchor fora de 0..1: x=" + meta.anchorX() + ", y=" + meta.anchorY()));
            }

            if (meta.sizeClass() != null && !AssetIds.isSnakeCase(meta.sizeClass())) {
                issues.add(AssetIssue.error("INVALID_SIZE_CLASS", frameName,
                        "sizeClass deve ser snake_case: '" + meta.sizeClass() + "'"));
            }

            Optional<AssetIds.ParsedFrame> parsed = parsedOpt;
            boolean isShip = parsed.isPresent() && parsed.get().category() == AssetIds.Category.SHIP;
            if (isShip) {
                AssetIds.ParsedFrame ship = parsed.get();
                if (meta.facing() == null) {
                    issues.add(AssetIssue.error("MISSING_FACING", frameName,
                            "Frame de navio exige 'facing' 0..7"));
                } else if (meta.facing() < 0 || meta.facing() >= AssetIds.DIRECTION_COUNT) {
                    issues.add(AssetIssue.error("FACING_OUT_OF_RANGE", frameName,
                            "facing deve estar em 0..7: " + meta.facing()));
                } else if (meta.facing() != ship.direction()) {
                    issues.add(AssetIssue.error("FACING_MISMATCH", frameName,
                            "facing=" + meta.facing() + " difere da direcao " + ship.direction()
                                    + " do nome do frame"));
                }
                if (meta.sizeClass() == null) {
                    issues.add(AssetIssue.warning("MISSING_SIZE_CLASS", frameName,
                            "Frame de navio sem 'sizeClass' (recomendado: " + ship.shipType() + ")"));
                }
                if (meta.padding() == null) {
                    issues.add(AssetIssue.error("MISSING_PADDING", frameName,
                            "Frame de navio exige 'padding' >= " + opts.shipMinPadding() + " px"));
                } else {
                    validatePadding(meta, frame, opts, issues);
                }
            } else {
                if (meta.facing() != null && (meta.facing() < 0 || meta.facing() >= AssetIds.DIRECTION_COUNT)) {
                    issues.add(AssetIssue.error("FACING_OUT_OF_RANGE", frameName,
                            "facing deve estar em 0..7: " + meta.facing()));
                }
                if (meta.padding() != null && meta.padding() < 0) {
                    issues.add(AssetIssue.error("PADDING_INSUFFICIENT", frameName,
                            "padding nao pode ser negativo: " + meta.padding()));
                }
            }

            if (frame != null && frame.hasPivot()) {
                int px = frame.pivotX();
                int py = frame.pivotY();
                if (px < 0 || px > frame.w() || py < 0 || py > frame.h()) {
                    issues.add(AssetIssue.error("PIVOT_OUT_OF_BOUNDS", frameName,
                            "pivot (" + px + "," + py + ") fora do frame " + frame.w() + "x" + frame.h()));
                } else if (!meta.missingAnchor() && meta.anchorX() >= 0 && meta.anchorX() <= 1
                        && meta.anchorY() >= 0 && meta.anchorY() <= 1) {
                    double expectedX = meta.anchorX() * frame.w();
                    double expectedY = meta.anchorY() * frame.h();
                    if (Math.abs(px - expectedX) > 1.0 || Math.abs(py - expectedY) > 1.0) {
                        issues.add(AssetIssue.warning("ANCHOR_PIVOT_MISMATCH", frameName,
                                "pivot (" + px + "," + py + ") difere do anchor normalizado equivalente ("
                                        + String.format(java.util.Locale.ROOT, "%.2f,%.2f", expectedX, expectedY)
                                        + ")"));
                    }
                }
            }
        }

        // Frames presentes no PNG sem metadados em corsarios.frames -> orfaos (erro, checklist 07 §9).
        for (String frameName : document.frames().keySet()) {
            if (!document.metaFrames().containsKey(frameName)) {
                issues.add(AssetIssue.error("ORPHAN_FRAME", frameName,
                        "Frame presente em 'frames' sem metadados em 'corsarios.frames'"));
            }
        }

        // Lote de navios exigido: 8 direcoes 0..7 por casco/faccao/estado.
        for (ShipRequirement req : opts.requiredShipBatches()) {
            for (int dir = 0; dir < AssetIds.DIRECTION_COUNT; dir++) {
                String frameName = AssetIds.shipFrameName(req.shipType(), req.faction(), dir, req.state());
                boolean hasMeta = document.metaFrames().containsKey(frameName);
                boolean hasFrame = document.frames().containsKey(frameName);
                if (!hasMeta || !hasFrame) {
                    issues.add(AssetIssue.error("MISSING_DIRECTION", frameName,
                            "Lote de navios exige direcao " + dir + " de " + req.shipType() + "/"
                                    + req.faction() + "/" + req.state() + " (frame "
                                    + (hasMeta ? "" : "sem metadados") + (hasMeta && hasFrame ? "" : "; ")
                                    + (hasFrame ? "" : "sem retangulo em frames") + ")"));
                }
            }
        }
        return new AssetValidationResult(issues);
    }

    private static void validatePadding(AtlasMeta meta, AtlasFrame frame, Options opts, List<AssetIssue> issues) {
        int padding = meta.padding();
        String frameName = meta.frameName();
        if (padding < opts.shipMinPadding()) {
            issues.add(AssetIssue.error("PADDING_INSUFFICIENT", frameName,
                    "padding " + padding + " px menor que o minimo " + opts.shipMinPadding()
                            + " px para sprites de navio"));
        }
        if (frame != null && (frame.w() - 2 * padding <= 0 || frame.h() - 2 * padding <= 0)) {
            issues.add(AssetIssue.error("PADDING_EXCEEDS_FRAME", frameName,
                    "padding " + padding + " px nao cabe no frame " + frame.w() + "x" + frame.h()));
        }
    }
}
