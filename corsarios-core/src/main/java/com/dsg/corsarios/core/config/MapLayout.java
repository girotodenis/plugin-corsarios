package com.dsg.corsarios.core.config;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Layout de tabuleiro 9x9 com heranca deterministica de bioma/obstaculos via {@code sectorBlueprint}.
 * O {@code lighthouseSector} (centro 4,4) existe na F1 apenas como dado reservado (sem regra ativa),
 * com {@code arenaBlueprint} proprio.
 */
public record MapLayout(String id, String name, BoardLayout board, Map<String, ArenaBlueprint> arenaBlueprints) {

    public MapLayout {
        arenaBlueprints = arenaBlueprints == null
                ? Map.of()
                : Collections.unmodifiableMap(new LinkedHashMap<>(arenaBlueprints));
    }

    public record BoardLayout(int width, int height, Wind wind, List<String> sectors,
                              List<String> sectorBlueprint, LighthouseSector lighthouseSector) {

        public BoardLayout {
            sectors = sectors == null ? List.of() : List.copyOf(sectors);
            sectorBlueprint = sectorBlueprint == null ? List.of() : List.copyOf(sectorBlueprint);
        }

        /** Indice linear (y * width + x) do setor. */
        public int index(int x, int y) {
            return y * width + x;
        }

        public String sectorAt(int x, int y) {
            return sectors.get(index(x, y));
        }

        public String blueprintAt(int x, int y) {
            return sectorBlueprint.get(index(x, y));
        }
    }

    public record Wind(int dx, int dy) {
    }

    /** Setor fixo do Farol do Arquipelago: coordenada 0-indexada + blueprint de arena proprio. */
    public record LighthouseSector(int x, int y, String blueprint) {
    }

    public record ArenaBlueprint(boolean fogDense, List<String> cells) {

        public ArenaBlueprint {
            cells = cells == null ? List.of() : List.copyOf(cells);
        }
    }
}
