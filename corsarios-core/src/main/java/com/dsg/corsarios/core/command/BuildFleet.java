package com.dsg.corsarios.core.command;

import com.dsg.corsarios.core.rules.FleetValidator;

import java.util.List;

/**
 * Monta a frota de um jogador (fase FLEET_BUILD). A validacao usa {@code FleetValidator}.
 */
public record BuildFleet(int player, List<FleetValidator.ShipSelection> ships) implements Command {

    public BuildFleet {
        ships = ships == null ? List.of() : List.copyOf(ships);
    }
}
