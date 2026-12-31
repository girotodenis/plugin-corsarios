package com.dsg.corsarios.core.command;

import com.dsg.corsarios.core.model.Sector;

/**
 * Disparo de arma na arena (F1-S4): {@code shipId}, indice do slot de arma ({@code weaponSlot}) e
 * celula-alvo ({@code targetCell}). Para armas diretas a celula deve conter navio inimigo; para o
 * Morteiro pode ser vazia e a area 3x3 atinge todos os navios ali (inclusive aliados).
 */
public record FireWeapon(String shipId, int weaponSlot, Sector targetCell) implements Command {

    public FireWeapon {
        if (shipId == null || shipId.isBlank()) {
            throw new IllegalArgumentException("shipId obrigatorio");
        }
    }
}
