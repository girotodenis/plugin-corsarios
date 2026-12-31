package com.dsg.corsarios.java2d.assets;

import com.dsg.corsarios.app.assets.AssetValidator;
import com.dsg.corsarios.app.assets.AtlasDocument;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringReader;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Testes do loader Java2D de atlas (F1-P7), headless: cortes, cache, coordenadas de desenho, rotacao e erros. */
class J2dAtlasLoaderTest {

    private static final String JSON_RES = "fixtures/atlas/atlas_greybox_exemplo.json";
    private static final String PNG_RES = "fixtures/atlas/atlas_greybox_exemplo.png";

    private static J2dAtlasLoader fixture() {
        return J2dAtlasLoader.fromResources(JSON_RES, PNG_RES);
    }

    private static Color rgb(BufferedImage img, int x, int y) {
        return new Color(img.getRGB(x, y));
    }

    private static void assertColor(Color expected, BufferedImage img, int x, int y) {
        Color actual = rgb(img, x, y);
        assertEquals(expected.getRed(), actual.getRed(), "R em (" + x + "," + y + ")");
        assertEquals(expected.getGreen(), actual.getGreen(), "G em (" + x + "," + y + ")");
        assertEquals(expected.getBlue(), actual.getBlue(), "B em (" + x + "," + y + ")");
    }

    private static byte[] pngBytes(BufferedImage image) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        return out.toByteArray();
    }

    @Test
    void carregaFixtureDoClasspathECortaCadaFrameNaOrientacaoCerta() {
        J2dAtlasLoader loader = fixture();
        assertEquals(128, loader.atlasWidth());
        assertEquals(128, loader.atlasHeight());
        AtlasDocument doc = loader.document();
        assertEquals("1.0", doc.schemaVersion());
        assertEquals(List.of(
                "ship/escuna/corsario/0/idle",
                "ship/escuna/corsario/1/idle",
                "tile/arquipelago/mar_profundo",
                "icon/arma_canhao_leve/normal",
                "vfx/disparo_direto/0"), loader.logicalIds());
        assertTrue(loader.hasRegion("ship/escuna/corsario/0/idle"));
        assertFalse(loader.hasRegion("ship/nao/existe"));
        assertTrue(loader.describe().contains("128x128"));
        assertTrue(loader.describe().contains("ship/escuna/corsario/0/idle"));

        // ship dir 0: JSON y=0 (origem embaixo) -> Java2D y=64; cor vermelha do fixture
        AtlasRegion ship0 = loader.region("ship/escuna/corsario/0/idle");
        assertEquals("ship_escuna_corsario_0_idle", ship0.frameName());
        assertEquals("ship/escuna/corsario/0/idle", ship0.logicalId());
        assertEquals(64, ship0.width());
        assertEquals(64, ship0.height());
        assertEquals(0, ship0.facing());
        assertEquals("escuna", ship0.sizeClass());
        assertEquals(16, ship0.padding());
        assertColor(new Color(200, 30, 30), ship0.image(), 0, 0);
        assertColor(new Color(200, 30, 30), ship0.image(), 63, 63);

        // ship dir 1: retangulo x=64 -> verde
        AtlasRegion ship1 = loader.region("ship/escuna/corsario/1/idle");
        assertEquals(1, ship1.facing());
        assertColor(new Color(30, 180, 60), ship1.image(), 0, 0);
        assertColor(new Color(30, 180, 60), ship1.image(), 63, 63);

        // tile: x=0, y=64 (y-up), w=64, h=32 -> Java2D y = 128-64-32 = 32 -> azul
        AtlasRegion tile = loader.regionByFrameName("tile_arquipelago_mar_profundo");
        assertEquals("tile/arquipelago/mar_profundo", tile.logicalId());
        assertEquals(64, tile.width());
        assertEquals(32, tile.height());
        assertColor(new Color(20, 80, 160), tile.image(), 0, 0);
        assertColor(new Color(20, 80, 160), tile.image(), 63, 31);

        // icon e vfx
        AtlasRegion icon = loader.region("icon/arma_canhao_leve/normal");
        assertEquals(32, icon.width());
        assertEquals(32, icon.height());
        assertColor(new Color(230, 200, 40), icon.image(), 16, 16);
        AtlasRegion vfx = loader.region("vfx/disparo_direto/0");
        assertColor(new Color(160, 60, 200), vfx.image(), 0, 0);
        assertColor(new Color(160, 60, 200), vfx.image(), 31, 31);
    }

    @Test
    void cacheDevolveMesmaRegiaoEPivoConvertidoParaJava2D() {
        J2dAtlasLoader loader = fixture();
        AtlasRegion a = loader.region("ship/escuna/corsario/0/idle");
        AtlasRegion b = loader.region("ship/escuna/corsario/0/idle");
        AtlasRegion c = loader.regionByFrameName("ship_escuna_corsario_0_idle");
        assertSame(a, b, "cache por logicalId");
        assertSame(a, c, "regionByFrameName compartilha o cache");

        // JSON pivot {32, 40} com h=64 e y-up -> Java2D pivotX=32, pivotY=64-40=24 (a partir do topo)
        assertEquals(32, a.pivotX());
        assertEquals(24, a.pivotY());
        assertEquals(0.5, a.anchorX(), 1e-9);
        assertEquals(0.625, a.anchorY(), 1e-9);

        // Desenho em (cx - pivotX, cy - pivotY)
        assertEquals(68.0, a.drawX(100), 1e-9);
        assertEquals(76.0, a.drawY(100), 1e-9);
        Point2D.Double anchor = a.anchorPoint(100, 100);
        assertEquals(100.0, anchor.x, 1e-9);
        assertEquals(100.0, anchor.y, 1e-9);

        // Sem pivot no JSON: derivado do anchor normalizado (tile 64x32, anchor 0.5,0.5)
        AtlasRegion tile = loader.region("tile/arquipelago/mar_profundo");
        assertEquals(32, tile.pivotX());
        assertEquals(16, tile.pivotY());
        assertEquals(18.0, tile.drawX(50), 1e-9);
        assertEquals(34.0, tile.drawY(50), 1e-9);
        Point2D.Double tileAnchor = tile.anchorPoint(50, 50);
        assertEquals(50.0, tileAnchor.x, 1e-9);
        assertEquals(50.0, tileAnchor.y, 1e-9);
    }

    @Test
    void desenhaEmGraphics2DComPivoEmCxCyEAnelNaAncora() {
        J2dAtlasLoader loader = fixture();
        AtlasRegion ship = loader.region("ship/escuna/corsario/0/idle");
        BufferedImage canvas = new BufferedImage(200, 200, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = canvas.createGraphics();
        try {
            ship.draw(g, 100, 100);
        } finally {
            g.dispose();
        }
        // Canto superior esquerdo desenhado em (100-32, 100-24) = (68, 76)
        assertColor(new Color(200, 30, 30), canvas, 68, 76);
        assertColor(new Color(200, 30, 30), canvas, 68 + 63, 76 + 63);
        assertEquals(0, new Color(canvas.getRGB(67, 76), true).getAlpha(), "fora a esquerda continua transparente");
        assertEquals(0, new Color(canvas.getRGB(68 + 64, 76), true).getAlpha(), "fora a direita continua transparente");
        assertEquals(0, new Color(canvas.getRGB(68, 76 + 64), true).getAlpha(), "abaixo continua transparente");
        // A ancora (linha d'agua) cai exatamente em (100,100) para este fixture coerente
        Point2D.Double anchor = ship.anchorPoint(100, 100);
        assertEquals(100.0, anchor.x, 1e-9);
        assertEquals(100.0, anchor.y, 1e-9);
        assertColor(new Color(200, 30, 30), canvas, 100, 100);
    }

    @Test
    void rotacao90DesfazORecorteGirandoDeVolta() throws Exception {
        // Frame original 4x2; cada pixel tem cor unica por (x,y). Packed rotate=90 (horario):
        // largura=2, altura=4; original (x,y) -> packed (px = (h-1)-y, py = x).
        int w = 4;
        int h = 2;
        BufferedImage atlas = new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                atlas.setRGB((h - 1) - y, 4 + x, new Color(10 + x * 50, 20 + y * 100, 77).getRGB());
            }
        }
        String json = """
                {
                  "frames": {
                    "icon_teste_normal": { "x": 0, "y": 0, "w": 4, "h": 2, "rotate": 90 }
                  },
                  "corsarios": {
                    "schemaVersion": "1.0",
                    "frames": {
                      "icon_teste_normal": {
                        "logicalId": "icon/teste/normal",
                        "anchor": { "x": 0.5, "y": 0.5 },
                        "padding": 0,
                        "sizeClass": "icon"
                      }
                    }
                  }
                }
                """;
        J2dAtlasLoader loader = J2dAtlasLoader.fromStreams(new StringReader(json),
                new ByteArrayInputStream(pngBytes(atlas)), AssetValidator.Options.defaults());
        AtlasRegion region = loader.region("icon/teste/normal");
        assertEquals(4, region.width());
        assertEquals(2, region.height());
        assertEquals(90, region.rotationDegrees());
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                Color expected = new Color(10 + x * 50, 20 + y * 100, 77);
                Color actual = rgb(region.image(), x, y);
                assertEquals(expected.getRed(), actual.getRed(), "R (" + x + "," + y + ")");
                assertEquals(expected.getGreen(), actual.getGreen(), "G (" + x + "," + y + ")");
                assertEquals(expected.getBlue(), actual.getBlue(), "B (" + x + "," + y + ")");
            }
        }
        // Pivot derivado do anchor 0.5,0.5 -> (2,1)
        assertEquals(2, region.pivotX());
        assertEquals(1, region.pivotY());
    }

    @Test
    void rotacao270DesfazORecorteGirandoDeVolta() throws Exception {
        // Frame original 4x2; rotate=270 (girado 90° anti-horario no pack):
        // packed 2x4; original (x,y) -> packed (px = y, py = (w-1)-x).
        int w = 4;
        int h = 2;
        BufferedImage atlas = new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB);
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                atlas.setRGB(y, 4 + ((w - 1) - x), new Color(15 + x * 50, 25 + y * 100, 88).getRGB());
            }
        }
        String json = """
                {
                  "frames": {
                    "icon_teste_normal": { "x": 0, "y": 0, "w": 4, "h": 2, "rotate": 270 }
                  },
                  "corsarios": {
                    "schemaVersion": "1.0",
                    "frames": {
                      "icon_teste_normal": {
                        "logicalId": "icon/teste/normal",
                        "anchor": { "x": 0.5, "y": 0.5 },
                        "padding": 0,
                        "sizeClass": "icon"
                      }
                    }
                  }
                }
                """;
        J2dAtlasLoader loader = J2dAtlasLoader.fromStreams(new StringReader(json),
                new ByteArrayInputStream(pngBytes(atlas)), AssetValidator.Options.defaults());
        AtlasRegion region = loader.region("icon/teste/normal");
        assertEquals(4, region.width());
        assertEquals(2, region.height());
        assertEquals(270, region.rotationDegrees());
        for (int x = 0; x < w; x++) {
            for (int y = 0; y < h; y++) {
                Color expected = new Color(15 + x * 50, 25 + y * 100, 88);
                Color actual = rgb(region.image(), x, y);
                assertEquals(expected.getRed(), actual.getRed(), "R (" + x + "," + y + ")");
                assertEquals(expected.getGreen(), actual.getGreen(), "G (" + x + "," + y + ")");
                assertEquals(expected.getBlue(), actual.getBlue(), "B (" + x + "," + y + ")");
            }
        }
    }

    @Test
    void fromStreamsNaoFechaOsStreamsDoChamadorEOverloadComOptionsFunciona() throws Exception {
        String json;
        byte[] png;
        try (var jin = getClass().getClassLoader().getResourceAsStream(JSON_RES);
             var pin = getClass().getClassLoader().getResourceAsStream(PNG_RES)) {
            json = new String(jin.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
            png = pin.readAllBytes();
        }
        final boolean[] readerClosed = {false};
        StringReader reader = new StringReader(json) {
            @Override
            public void close() {
                readerClosed[0] = true;
                super.close();
            }
        };
        final boolean[] streamClosed = {false};
        ByteArrayInputStream pngStream = new ByteArrayInputStream(png) {
            @Override
            public void close() throws IOException {
                streamClosed[0] = true;
                super.close();
            }
        };
        J2dAtlasLoader loader = J2dAtlasLoader.fromStreams(reader, pngStream);
        assertEquals(5, loader.logicalIds().size());
        assertFalse(readerClosed[0], "fromStreams nao deve fechar o Reader do chamador");
        assertFalse(streamClosed[0], "fromStreams nao deve fechar o InputStream do chamador");

        // Overload de fromResources com Options (inclusive relaxadas para greybox)
        J2dAtlasLoader byOptions = J2dAtlasLoader.fromResources(JSON_RES, PNG_RES,
                AssetValidator.Options.defaults().withShipMinPadding(16));
        assertTrue(byOptions.hasRegion("ship/escuna/corsario/0/idle"));
        assertEquals(loader.logicalIds(), byOptions.logicalIds());
    }

    @Test
    void errosClarosParaIdFrameRecursoEPngInvalidos() {
        J2dAtlasLoader loader = fixture();

        AtlasLoadException idErr = assertThrows(AtlasLoadException.class,
                () -> loader.region("ship/nao_existe/0/idle"));
        assertTrue(idErr.getMessage().contains("ship/nao_existe/0/idle"), idErr.getMessage());
        assertTrue(idErr.getMessage().contains("desconhecido"), idErr.getMessage());
        assertThrows(AtlasLoadException.class, () -> loader.region(" "));
        assertThrows(AtlasLoadException.class, () -> loader.region(null));

        AtlasLoadException frameErr = assertThrows(AtlasLoadException.class,
                () -> loader.regionByFrameName("ship_fantasma_corsario_0_idle"));
        assertTrue(frameErr.getMessage().contains("ship_fantasma_corsario_0_idle"), frameErr.getMessage());

        AtlasLoadException noJson = assertThrows(AtlasLoadException.class,
                () -> J2dAtlasLoader.fromResources("fixtures/atlas/nao_existe.json", PNG_RES));
        assertTrue(noJson.getMessage().contains("nao_existe.json"), noJson.getMessage());
        assertTrue(noJson.getMessage().contains("classpath"), noJson.getMessage());

        AtlasLoadException noPng = assertThrows(AtlasLoadException.class,
                () -> J2dAtlasLoader.fromResources(JSON_RES, "fixtures/atlas/nao_existe.png"));
        assertTrue(noPng.getMessage().contains("nao_existe.png"), noPng.getMessage());

        AtlasLoadException badPng = assertThrows(AtlasLoadException.class,
                () -> J2dAtlasLoader.fromStreams(new StringReader(jsonItens()),
                        new ByteArrayInputStream(new byte[]{1, 2, 3, 4})));
        assertTrue(badPng.getMessage().contains("PNG"), badPng.getMessage());
    }

    private static String jsonItens() {
        return """
                {
                  "frames": { "icon_teste_normal": { "x": 0, "y": 0, "w": 8, "h": 8 } },
                  "corsarios": {
                    "schemaVersion": "1.0",
                    "frames": {
                      "icon_teste_normal": {
                        "logicalId": "icon/teste/normal",
                        "anchor": { "x": 0.5, "y": 0.5 }, "padding": 0, "sizeClass": "icon"
                      }
                    }
                  }
                }
                """;
    }

    @Test
    void frameForaDosLimitesDoPngEJsonInvalidoFalhamComMensagemClara() throws Exception {
        // JSON valido (retangulo cabe no papel), mas PNG 32x32 e frame 64x64 -> erro do loader
        String json = """
                {
                  "frames": { "tile_arquipelago_mar_profundo": { "x": 0, "y": 0, "w": 64, "h": 64 } },
                  "corsarios": {
                    "schemaVersion": "1.0",
                    "frames": {
                      "tile_arquipelago_mar_profundo": {
                        "logicalId": "tile/arquipelago/mar_profundo",
                        "anchor": { "x": 0.5, "y": 0.5 }, "padding": 0, "sizeClass": "tile"
                      }
                    }
                  }
                }
                """;
        BufferedImage small = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        J2dAtlasLoader loader = J2dAtlasLoader.fromStreams(new StringReader(json),
                new ByteArrayInputStream(pngBytes(small)));
        AtlasLoadException fora = assertThrows(AtlasLoadException.class,
                () -> loader.region("tile/arquipelago/mar_profundo"));
        assertTrue(fora.getMessage().contains("fora dos limites"), fora.getMessage());
        assertTrue(fora.getMessage().contains("tile_arquipelago_mar_profundo"), fora.getMessage());

        AtlasLoadException malformado = assertThrows(AtlasLoadException.class,
                () -> J2dAtlasLoader.fromStreams(new StringReader("{\"frames\": {"), new ByteArrayInputStream(pngBytes(small))));
        assertTrue(malformado.getMessage().contains("malformado"), malformado.getMessage());

        // Atlas invalido pela validacao (padding de navio insuficiente) e rejeitado na carga
        String invalido = """
                {
                  "frames": { "ship_escuna_corsario_0_idle": { "x": 0, "y": 0, "w": 64, "h": 64 } },
                  "corsarios": {
                    "schemaVersion": "1.0",
                    "frames": {
                      "ship_escuna_corsario_0_idle": {
                        "logicalId": "ship/escuna/corsario/0/idle",
                        "anchor": { "x": 0.5, "y": 0.5 }, "facing": 0, "padding": 4, "sizeClass": "escuna"
                      }
                    }
                  }
                }
                """;
        AtlasLoadException invalidoErr = assertThrows(AtlasLoadException.class,
                () -> J2dAtlasLoader.fromStreams(new StringReader(invalido), new ByteArrayInputStream(pngBytes(small)),
                        AssetValidator.Options.defaults()));
        assertTrue(invalidoErr.getMessage().contains("Atlas inválido"), invalidoErr.getMessage());
        assertTrue(invalidoErr.getMessage().contains("PADDING_INSUFFICIENT"), invalidoErr.getMessage());
        // Com opcoes explicitas de greybox (min 4), o mesmo atlas carrega
        J2dAtlasLoader relaxed = J2dAtlasLoader.fromStreams(new StringReader(invalido),
                new ByteArrayInputStream(pngBytes(small)), AssetValidator.Options.defaults().withShipMinPadding(4));
        assertEquals(1, relaxed.logicalIds().size());

        AtlasLoadException nulo = assertThrows(AtlasLoadException.class, () -> J2dAtlasLoader.fromStreams(null, null));
        assertTrue(nulo.getMessage().contains("nulo") || nulo.getMessage().contains("ausente"), nulo.getMessage());
        assertNotNull(relaxed);
    }
}
