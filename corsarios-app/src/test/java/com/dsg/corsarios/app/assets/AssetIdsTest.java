package com.dsg.corsarios.app.assets;

import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AssetIdsTest {

    @Test
    void helpersDeNavioCobremTodasAsCombinacoesCanonicas() {
        for (String tipo : AssetIds.SHIP_TYPES) {
            for (String faccao : AssetIds.FACTIONS) {
                for (int dir = 0; dir < AssetIds.DIRECTION_COUNT; dir++) {
                    for (String estado : AssetIds.SHIP_STATES) {
                        String frame = AssetIds.shipFrameName(tipo, faccao, dir, estado);
                        String logical = AssetIds.shipLogicalId(tipo, faccao, dir, estado);
                        assertEquals("ship_" + tipo + "_" + faccao + "_" + dir + "_" + estado, frame);
                        assertEquals("ship/" + tipo + "/" + faccao + "/" + dir + "/" + estado, logical);

                        Optional<AssetIds.ParsedFrame> parsed = AssetIds.parseFrameName(frame);
                        assertTrue(parsed.isPresent(), frame);
                        assertEquals(AssetIds.Category.SHIP, parsed.get().category());
                        assertEquals(tipo, parsed.get().shipType());
                        assertEquals(faccao, parsed.get().faction());
                        assertEquals(dir, parsed.get().direction());
                        assertEquals(estado, parsed.get().state());
                        assertEquals(logical, parsed.get().logicalId());
                        assertEquals(Optional.of(logical), AssetIds.canonicalLogicalId(frame));
                    }
                }
            }
        }
    }

    @Test
    void helpersDeTileIconeVfxFazemRoundTrip() {
        String tile = AssetIds.tileFrameName("arquipelago", "mar_profundo");
        assertEquals("tile_arquipelago_mar_profundo", tile);
        assertEquals("tile/arquipelago/mar_profundo", AssetIds.tileLogicalId("arquipelago", "mar_profundo"));
        AssetIds.ParsedFrame pTile = AssetIds.parseFrameName(tile).orElseThrow();
        assertEquals(AssetIds.Category.TILE, pTile.category());
        assertEquals("arquipelago", pTile.area());
        assertEquals("mar_profundo", pTile.detail());
        assertEquals("tile/arquipelago/mar_profundo", pTile.logicalId());

        String icon = AssetIds.iconFrameName("arma_canhao_leve", "normal");
        assertEquals("icon_arma_canhao_leve_normal", icon);
        assertEquals("icon/arma_canhao_leve/normal", AssetIds.iconLogicalId("arma_canhao_leve", "normal"));
        AssetIds.ParsedFrame pIcon = AssetIds.parseFrameName(icon).orElseThrow();
        assertEquals(AssetIds.Category.ICON, pIcon.category());
        assertEquals("normal", pIcon.state());
        assertEquals("arma_canhao_leve", pIcon.detail());
        AssetIds.ParsedFrame pIconState = AssetIds.parseFrameName("icon_pa_disponivel_desabilitado").orElseThrow();
        assertEquals("icon/pa_disponivel/desabilitado", pIconState.logicalId());

        String vfx = AssetIds.vfxFrameName("disparo_direto", "0");
        assertEquals("vfx_disparo_direto_0", vfx);
        assertEquals("vfx/disparo_direto/0", AssetIds.vfxLogicalId("disparo_direto", "0"));
        AssetIds.ParsedFrame pVfx = AssetIds.parseFrameName("vfx_anel_tempestade_0").orElseThrow();
        assertEquals(AssetIds.Category.VFX, pVfx.category());
        assertEquals("anel_tempestade", pVfx.detail());
        assertEquals("0", pVfx.state());
        assertEquals("vfx/anel_tempestade/0", pVfx.logicalId());
    }

    @Test
    void nomesForaDaConvencaoOuComAcentoSaoRejeitados() {
        for (String invalido : new String[]{
                "", " ", "Ship_escuna_corsario_0_idle", "ship_escuna_corsário_0_idle",
                "ship-escuna-corsario-0-idle", "ship_escuna_corsario_0__idle", "ship_escuna_corsario_8_idle",
                "ship_escuna_corsario_00_idle", "ship_naoexiste_corsario_0_idle", "ship_escuna_pirata_0_idle",
                "ship_escuna_corsario_0_voar", "ship_escuna_corsario_0_idle_extra", "banner_qualquer_coisa",
                "tile_arquipelago", "tile__mar_profundo", "icon_arma_invalido", "icon_normal",
                "vfx_disparo", "vfx__0", null}) {
            assertTrue(AssetIds.parseFrameName(invalido).isEmpty(), "deveria rejeitar: " + invalido);
        }
        assertTrue(AssetIds.isSnakeCase("receber_dano"));
        assertTrue(AssetIds.isSnakeCase("ship_escuna_corsario_8_idle"));
        assertFalse(AssetIds.isSnakeCase("Receber_Dano"));
        assertFalse(AssetIds.isSnakeCase("ship_escuna_corsário_0_idle"));
        assertFalse(AssetIds.isSnakeCase("ship-escuna-corsario-0-idle"));
        assertFalse(AssetIds.isSnakeCase("ship_escuna_corsario_0__idle"));
        assertFalse(AssetIds.isSnakeCase(null));
        assertFalse(AssetIds.isSnakeCase(""));
        assertThrows(IllegalArgumentException.class, () -> AssetIds.shipFrameName("x", "corsario", 0, "idle"));
        assertThrows(IllegalArgumentException.class, () -> AssetIds.shipFrameName("escuna", "corsario", 8, "idle"));
        assertThrows(IllegalArgumentException.class, () -> AssetIds.shipLogicalId("escuna", "corsario", 0, "x"));
        assertThrows(IllegalArgumentException.class, () -> AssetIds.tileFrameName("arquipélago", "mar"));
        assertThrows(IllegalArgumentException.class, () -> AssetIds.iconFrameName("pa", "xyz"));
        assertThrows(IllegalArgumentException.class, () -> AssetIds.vfxFrameName("disparo", ""));
    }
}
