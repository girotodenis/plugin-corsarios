package com.dsg.corsarios.core.command;

import com.dsg.corsarios.core.model.Sector;

import java.util.List;

/**
 * Move o navio pelo caminho informado (lista de setores ENTRADOS, sem incluir a origem).
 * F1-S3: valido em BOARD_TURN (orcamento do tabuleiro via BoardMovementRules).
 */
public record MoveShip(String shipId, List<Sector> path) implements Command {

    public MoveShip {
        path = path == null ? List.of() : List.copyOf(path);
    }
}
