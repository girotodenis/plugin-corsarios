package com.dsg.corsarios.core.command;

import com.dsg.corsarios.core.model.ArenaEdge;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.Sector;

/**
 * Implantacao na arena (F1-S4, D11): {@code shipId}, borda escolhida ({@code edge}), celula e proa.
 * O defensor escolhe a borda no seu primeiro PLACE_SHIP; o atacante usa a borda oposta.
 */
public record PlaceShip(String shipId, ArenaEdge edge, Sector cell, Direction proa) implements Command {

    public PlaceShip {
        if (shipId == null || shipId.isBlank()) {
            throw new IllegalArgumentException("shipId obrigatorio");
        }
    }
}
