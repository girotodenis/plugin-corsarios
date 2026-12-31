package com.dsg.corsarios.core.model;

import com.dsg.corsarios.core.config.MapLayout;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Estado do tabuleiro 9x9 na F1-S3: terreno de cada setor (somente open/island na F1), heranca
 * por {@code sectorBlueprint}, missoes ativas e o setor reservado do Farol (sem regra ativa).
 * Tempestade/vento/revelacoes/estado de controle do Farol entram na F2.
 */
public record BoardState(
        int size,
        List<String> sectors,
        List<String> sectorBlueprints,
        List<MissionState> missions,
        Sector lighthouseSector,
        int nextMissionSeq
) {

    public BoardState {
        if (size <= 0) {
            throw new IllegalArgumentException("size deve ser > 0: " + size);
        }
        int cells = size * size;
        if (sectors == null || sectors.size() != cells) {
            throw new IllegalArgumentException("sectors deve ter " + cells + " entradas");
        }
        if (sectorBlueprints == null || sectorBlueprints.size() != cells) {
            throw new IllegalArgumentException("sectorBlueprints deve ter " + cells + " entradas");
        }
        sectors = List.copyOf(sectors);
        sectorBlueprints = List.copyOf(sectorBlueprints);
        missions = missions == null ? List.of() : List.copyOf(missions);
        if (nextMissionSeq < 1) {
            throw new IllegalArgumentException("nextMissionSeq deve ser >= 1: " + nextMissionSeq);
        }
    }

    /** Monta o tabuleiro a partir do layout (terreno efetivo = setores do layout; Farol reservado). */
    public static BoardState fromLayout(MapLayout layout) {
        if (layout == null || layout.board() == null) {
            throw new IllegalArgumentException("layout invalido");
        }
        MapLayout.BoardLayout b = layout.board();
        if (b.width() != b.height()) {
            throw new IllegalArgumentException("tabuleiro deve ser quadrado");
        }
        Sector lighthouse = b.lighthouseSector() == null
                ? null
                : new Sector(b.lighthouseSector().x(), b.lighthouseSector().y());
        return new BoardState(b.width(), b.sectors(), b.sectorBlueprint(), List.of(), lighthouse, 1);
    }

    public int index(Sector s) {
        return s.y() * size + s.x();
    }

    public boolean inBounds(Sector s) {
        return s != null && s.x() >= 0 && s.y() >= 0 && s.x() < size && s.y() < size;
    }

    public String terrainAt(Sector s) {
        requireInBounds(s);
        return sectors.get(index(s));
    }

    public String blueprintAt(Sector s) {
        requireInBounds(s);
        return sectorBlueprints.get(index(s));
    }

    public Optional<MissionState> missionAt(Sector s) {
        if (s == null) {
            return Optional.empty();
        }
        for (MissionState m : missions) {
            if (m.sector().equals(s)) {
                return Optional.of(m);
            }
        }
        return Optional.empty();
    }

    public BoardState withMissions(List<MissionState> newMissions) {
        return new BoardState(size, sectors, sectorBlueprints, newMissions, lighthouseSector, nextMissionSeq);
    }

    /** Adiciona uma missao ja com id valido; nao avanca {@code nextMissionSeq} por conta propria. */
    public BoardState withMissionAdded(MissionState mission, int newNextMissionSeq) {
        List<MissionState> copy = new ArrayList<>(missions);
        copy.add(mission);
        return new BoardState(size, sectors, sectorBlueprints, copy, lighthouseSector, newNextMissionSeq);
    }

    public BoardState withoutMission(String missionId) {
        List<MissionState> copy = new ArrayList<>();
        for (MissionState m : missions) {
            if (!m.id().equals(missionId)) {
                copy.add(m);
            }
        }
        return withMissions(copy);
    }

    private void requireInBounds(Sector s) {
        if (!inBounds(s)) {
            throw new IllegalArgumentException("setor fora do tabuleiro " + size + "x" + size + ": " + s);
        }
    }
}
