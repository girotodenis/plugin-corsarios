package com.dsg.corsarios.java2d.assets;

import com.dsg.corsarios.app.assets.AssetValidationResult;
import com.dsg.corsarios.app.assets.AssetValidator;
import com.dsg.corsarios.app.assets.AtlasDocument;
import com.dsg.corsarios.app.assets.AtlasFormatException;
import com.dsg.corsarios.app.assets.AtlasFrame;
import com.dsg.corsarios.app.assets.AtlasMeta;
import com.dsg.corsarios.app.assets.AtlasParser;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Loader de atlas JSON+PNG para a apresentacao Java2D (F1-P7). Le o JSON do {@link AtlasParser}
 * (modelo puro em {@code corsarios-app}), valida com {@link AssetValidator} (opcoes padrao:
 * padding de navio 16 px, sem exigir lote completo de F2/F3) e recorta {@link AtlasRegion} do PNG
 * via {@link ImageIO}, com cache por {@code logicalId}. Funciona headless
 * ({@code -Djava.awt.headless=true}).
 *
 * <p><b>Convencao de coordenadas:</b> o JSON segue libGDX TextureAtlas (origem no canto inferior
 * esquerdo, y para cima; {@code w,h} sao as dimensoes sem rotacao; {@code rotate:true}/{@code 90}
 * indica que o retangulo empacotado no PNG ocupa {@code h x w}, girado 90° horario). O loader
 * converte para o espaco Java2D (y para baixo) e desfaz a rotacao 90/270 ao recortar.</p>
 *
 * <p><b>Falhas claras:</b> recurso ausente, PNG ilegivel, JSON malformado, atlas invalido, id
 * logico/frame desconhecido ou frame fora dos limites do PNG lancam {@link AtlasLoadException}
 * com mensagem em pt-BR.</p>
 */
public final class J2dAtlasLoader {

    private final AtlasDocument document;
    private final BufferedImage atlas;
    private final int imageWidth;
    private final int imageHeight;
    private final Map<String, String> logicalToFrame = new HashMap<>();
    private final Map<String, AtlasRegion> cache = new HashMap<>();

    private J2dAtlasLoader(AtlasDocument document, BufferedImage atlas) {
        this.document = document;
        this.atlas = atlas;
        this.imageWidth = atlas.getWidth();
        this.imageHeight = atlas.getHeight();
        for (Map.Entry<String, AtlasMeta> entry : document.metaFrames().entrySet()) {
            String logicalId = entry.getValue().logicalId();
            if (logicalId != null && !logicalId.isBlank()) {
                logicalToFrame.putIfAbsent(logicalId, entry.getKey());
            }
        }
    }

    /**
     * Carrega a partir de um reader JSON e de um stream PNG. Os streams do chamador sao apenas
     * consumidos, NAO sao fechados (o chamador permanece dono de fecha-los).
     */
    public static J2dAtlasLoader fromStreams(Reader json, InputStream png) {
        return fromStreams(json, png, pngLabel("stream"), AssetValidator.Options.defaults());
    }

    /** Carrega a partir de streams com opcoes de validacao explicitas (ex.: padding customizado em greybox). */
    public static J2dAtlasLoader fromStreams(Reader json, InputStream png, AssetValidator.Options options) {
        return fromStreams(json, png, pngLabel("stream"), options);
    }

    /**
     * Carrega JSON e PNG do classpath pelo ClassLoader do contexto (ou desta classe como fallback),
     * com as opcoes padrao de validacao. Os streams abertos por este metodo sao fechados aqui.
     */
    public static J2dAtlasLoader fromResources(String jsonResource, String pngResource) {
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        if (loader == null) {
            loader = J2dAtlasLoader.class.getClassLoader();
        }
        return fromResources(jsonResource, pngResource, loader, AssetValidator.Options.defaults());
    }

    /** Carrega JSON e PNG do classpath usando o ClassLoader informado e as opcoes padrao. */
    public static J2dAtlasLoader fromResources(String jsonResource, String pngResource, ClassLoader loader) {
        return fromResources(jsonResource, pngResource, loader, AssetValidator.Options.defaults());
    }

    /**
     * Overload util para greybox/F1: recursos do classpath (ClassLoader de contexto) com opcoes
     * relaxadas (ex.: {@code Options.defaults().withShipMinPadding(8)}).
     */
    public static J2dAtlasLoader fromResources(String jsonResource, String pngResource,
                                               AssetValidator.Options options) {
        ClassLoader loader = Thread.currentThread().getContextClassLoader();
        if (loader == null) {
            loader = J2dAtlasLoader.class.getClassLoader();
        }
        return fromResources(jsonResource, pngResource, loader, options);
    }

    /** Carrega JSON e PNG do classpath usando ClassLoader e opcoes de validacao informados. */
    public static J2dAtlasLoader fromResources(String jsonResource, String pngResource, ClassLoader loader,
                                               AssetValidator.Options options) {
        if (jsonResource == null || jsonResource.isBlank() || pngResource == null || pngResource.isBlank()) {
            throw new AtlasLoadException("Recursos do atlas obrigatorios: jsonResource e pngResource");
        }
        ClassLoader cl = loader == null ? J2dAtlasLoader.class.getClassLoader() : loader;
        try (InputStream jsonIn = cl.getResourceAsStream(jsonResource)) {
            if (jsonIn == null) {
                throw new AtlasLoadException("Recurso JSON do atlas nao encontrado no classpath: " + jsonResource);
            }
            try (InputStream pngIn = cl.getResourceAsStream(pngResource)) {
                if (pngIn == null) {
                    throw new AtlasLoadException("Recurso PNG do atlas nao encontrado no classpath: " + pngResource);
                }
                return fromStreams(new InputStreamReader(jsonIn, StandardCharsets.UTF_8), pngIn, pngResource,
                        options == null ? AssetValidator.Options.defaults() : options);
            }
        } catch (IOException e) {
            throw new AtlasLoadException("Falha ao ler recursos do atlas (" + jsonResource + ", " + pngResource
                    + "): " + e.getMessage(), e);
        }
    }

    private static String pngLabel(String label) {
        return label == null ? "stream" : label;
    }

    private static J2dAtlasLoader fromStreams(Reader json, InputStream png, String pngLabel,
                                              AssetValidator.Options options) {
        if (json == null) {
            throw new AtlasLoadException("Reader JSON do atlas nulo");
        }
        if (png == null) {
            throw new AtlasLoadException("Stream PNG do atlas nulo (" + pngLabel + ")");
        }
        AtlasDocument document;
        try {
            document = AtlasParser.parse(json);
        } catch (AtlasFormatException e) {
            throw new AtlasLoadException(e.getMessage(), e);
        }
        AssetValidationResult validation = AssetValidator.validate(document, options);
        if (!validation.ok()) {
            throw new AtlasLoadException("Atlas inválido:\n" + validation.summary());
        }
        BufferedImage atlas;
        try {
            atlas = ImageIO.read(png);
        } catch (IOException e) {
            throw new AtlasLoadException("Falha ao ler PNG do atlas (" + pngLabel + "): " + e.getMessage(), e);
        }
        if (atlas == null) {
            throw new AtlasLoadException("PNG do atlas inválido ou ilegível: " + pngLabel);
        }
        return new J2dAtlasLoader(document, atlas);
    }

    public AtlasDocument document() {
        return document;
    }

    public int atlasWidth() {
        return imageWidth;
    }

    public int atlasHeight() {
        return imageHeight;
    }

    public boolean hasRegion(String logicalId) {
        return logicalId != null && logicalToFrame.containsKey(logicalId);
    }

    /** Todos os ids logicos do atlas, em ordem do JSON. */
    public List<String> logicalIds() {
        List<String> out = new ArrayList<>();
        for (AtlasMeta meta : document.metaFrames().values()) {
            out.add(meta.logicalId());
        }
        return List.copyOf(out);
    }

    /** Regiao pelo id logico estavel (ex.: {@code ship/escuna/corsario/0/idle}); com cache. */
    public AtlasRegion region(String logicalId) {
        if (logicalId == null || logicalId.isBlank()) {
            throw new AtlasLoadException("ID lógico de atlas ausente");
        }
        String frameName = logicalToFrame.get(logicalId);
        if (frameName == null) {
            throw new AtlasLoadException("ID lógico desconhecido no atlas: '" + logicalId + "'");
        }
        AtlasRegion cached = cache.get(logicalId);
        if (cached != null) {
            return cached;
        }
        AtlasRegion region = cut(frameName, logicalId);
        cache.put(logicalId, region);
        return region;
    }

    /** Regiao pelo nome do frame no PNG (ex.: {@code ship_escuna_corsario_0_idle}); com cache. */
    public AtlasRegion regionByFrameName(String frameName) {
        if (frameName == null || frameName.isBlank()) {
            throw new AtlasLoadException("Nome de frame de atlas ausente");
        }
        AtlasMeta meta = document.metaFrames().get(frameName);
        if (meta == null) {
            if (document.frames().containsKey(frameName)) {
                throw new AtlasLoadException("Frame sem metadados lógicos no atlas: '" + frameName + "'");
            }
            throw new AtlasLoadException("Frame desconhecido no atlas: '" + frameName + "'");
        }
        return region(meta.logicalId());
    }

    private AtlasRegion cut(String frameName, String logicalId) {
        AtlasFrame frame = document.frame(frameName)
                .orElseThrow(() -> new AtlasLoadException("Frame '" + frameName
                        + "' sem retangulo em 'frames' do atlas"));
        AtlasMeta meta = document.metaFrames().get(frameName);
        int packedW = frame.packedWidth();
        int packedH = frame.packedHeight();
        int sx = frame.x();
        // JSON y-up (origem embaixo) -> Java2D y-down (origem em cima): topo do retangulo empacotado.
        int sy = imageHeight - frame.y() - packedH;
        if (frame.x() < 0 || frame.y() < 0 || packedW <= 0 || packedH <= 0
                || sx < 0 || sy < 0 || sx + packedW > imageWidth || sy + packedH > imageHeight) {
            throw new AtlasLoadException("Frame '" + frameName + "' fora dos limites do PNG do atlas ("
                    + imageWidth + "x" + imageHeight + "): x=" + frame.x() + ", y=" + frame.y()
                    + ", w=" + frame.w() + ", h=" + frame.h() + ", rotacao=" + frame.rotationDegrees());
        }
        BufferedImage packed = atlas.getSubimage(sx, sy, packedW, packedH);
        BufferedImage image = new BufferedImage(frame.w(), frame.h(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        try {
            switch (frame.rotationDegrees()) {
                case 0 -> g.drawImage(packed, 0, 0, null);
                // JSON rotate=90: o retangulo empacotado e o frame original girado 90° horario.
                case 90 -> {
                    g.translate(0, frame.h());
                    g.rotate(-Math.PI / 2.0);
                    g.drawImage(packed, 0, 0, null);
                }
                // rotate=270: girado 90° anti-horario no pack; desfaz com giro horario.
                case 270 -> {
                    g.translate(frame.w(), 0);
                    g.rotate(Math.PI / 2.0);
                    g.drawImage(packed, 0, 0, null);
                }
                default -> throw new AtlasLoadException("Rotacao nao suportada no frame '" + frameName + "': "
                        + frame.rotationDegrees());
            }
        } finally {
            g.dispose();
        }

        int pivotX;
        int pivotY;
        if (frame.hasPivot()) {
            pivotX = frame.pivotX();
            // pivot JSON e y-up (a partir da base do frame); Java2D usa y-down (a partir do topo).
            pivotY = frame.h() - frame.pivotY();
        } else {
            pivotX = (int) Math.round(meta.anchorX() * frame.w());
            pivotY = (int) Math.round((1.0 - meta.anchorY()) * frame.h());
        }
        int facing = meta.facing() == null ? 0 : meta.facing();
        return new AtlasRegion(image, frameName, logicalId, pivotX, pivotY,
                meta.anchorX(), meta.anchorY(), facing, meta.sizeClass(), meta.padding(), frame.rotationDegrees());
    }

    /** Helper de diagnostico: resumo legivel do documento carregado. */
    public String describe() {
        StringBuilder sb = new StringBuilder();
        sb.append("Atlas ").append(imageWidth).append('x').append(imageHeight)
                .append(" · ").append(document.frames().size()).append(" frame(s) fisico(s) · ")
                .append(document.metaFrames().size()).append(" metadado(s)");
        Optional<AtlasMeta> first = document.metaFrames().values().stream().findFirst();
        if (first.isPresent()) {
            sb.append(" · ex.: ").append(first.get().logicalId());
        }
        return sb.toString();
    }
}
