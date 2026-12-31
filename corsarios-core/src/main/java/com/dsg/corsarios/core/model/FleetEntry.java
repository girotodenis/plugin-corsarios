package com.dsg.corsarios.core.model;

import java.util.List;

/**
 * Entrada de frota validada de um jogador (ordem de montagem): navio + armas + skills escolhidas.
 * O {@code shipId} e o id estavel da embarcacao (ex.: {@code p0_escuna_1}).
 */
public record FleetEntry(String shipId, String shipClassId, List<String> weaponIds, List<String> skillIds) {

    public FleetEntry {
        if (shipId == null || shipId.isBlank()) {
            throw new IllegalArgumentException("shipId obrigatorio");
        }
        if (shipClassId == null || shipClassId.isBlank()) {
            throw new IllegalArgumentException("shipClassId obrigatorio");
        }
        weaponIds = weaponIds == null ? List.of() : List.copyOf(weaponIds);
        skillIds = skillIds == null ? List.of() : List.copyOf(skillIds);
    }
}
