package com.dsg.corsarios.core.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Estado da arena 12x12 (F1-S4): grade herdada do {@code sectorBlueprint} do setor de contato
 * (somente open/island na F1), roster de participantes, implantacao (defensor escolhe a borda,
 * atacante na oposta; defensor posiciona primeiro e alterna), turnos (atacante age primeiro) e
 * contadores da arena. O fim da arena leva a {@code MatchPhase.ARENA_HARVEST} (retorno = F1-S5).
 */
public record ArenaState(
        int size,
        String blueprintId,
        Sector sourceSector,
        List<String> cells,
        int attackerPlayer,
        int defenderPlayer,
        ArenaEdge defenderEdge,
        List<String> deploymentOrder,
        int deploymentIndex,
        List<ArenaShipState> ships,
        int activePlayer,
        int round,
        int turnsTaken
) {

    public ArenaState {
        if (size <= 0) {
            throw new IllegalArgumentException("size deve ser > 0: " + size);
        }
        if (blueprintId == null || blueprintId.isBlank()) {
            throw new IllegalArgumentException("blueprintId obrigatorio");
        }
        if (sourceSector == null) {
            throw new IllegalArgumentException("sourceSector obrigatorio");
        }
        if (cells == null || cells.size() != size * size) {
            throw new IllegalArgumentException("cells deve ter " + (size * size) + " entradas");
        }
        cells = List.copyOf(cells);
        if (attackerPlayer != 0 && attackerPlayer != 1) {
            throw new IllegalArgumentException("attackerPlayer deve ser 0 ou 1: " + attackerPlayer);
        }
        if (defenderPlayer != 0 && defenderPlayer != 1) {
            throw new IllegalArgumentException("defenderPlayer deve ser 0 ou 1: " + defenderPlayer);
        }
        if (attackerPlayer == defenderPlayer) {
            throw new IllegalArgumentException("atacante e defensor devem ser jogadores distintos");
        }
        deploymentOrder = deploymentOrder == null ? List.of() : List.copyOf(deploymentOrder);
        if (deploymentIndex < 0 || deploymentIndex > deploymentOrder.size()) {
            throw new IllegalArgumentException("deploymentIndex invalido: " + deploymentIndex);
        }
        ships = ships == null ? List.of() : List.copyOf(ships);
        if (activePlayer < -1 || activePlayer > 1) {
            throw new IllegalArgumentException("activePlayer invalido: " + activePlayer);
        }
        if (round < 1) {
            throw new IllegalArgumentException("round da arena deve ser >= 1: " + round);
        }
        if (turnsTaken < 0) {
            throw new IllegalArgumentException("turnsTaken deve ser >= 0: " + turnsTaken);
        }
    }

    public boolean inBounds(Sector s) {
        return s != null && s.x() >= 0 && s.y() >= 0 && s.x() < size && s.y() < size;
    }

    public int index(Sector s) {
        return s.y() * size + s.x();
    }

    public String terrainAt(Sector s) {
        if (!inBounds(s)) {
            throw new IllegalArgumentException("celula fora da arena " + size + "x" + size + ": " + s);
        }
        return cells.get(index(s));
    }

    public Optional<ArenaShipState> findShip(String shipId) {
        if (shipId == null) {
            return Optional.empty();
        }
        for (ArenaShipState ship : ships) {
            if (ship.shipId().equals(shipId)) {
                return Optional.of(ship);
            }
        }
        return Optional.empty();
    }

    public ArenaState withShip(ArenaShipState updated) {
        List<ArenaShipState> copy = new ArrayList<>(ships.size());
        boolean replaced = false;
        for (ArenaShipState ship : ships) {
            if (ship.shipId().equals(updated.shipId())) {
                copy.add(updated);
                replaced = true;
            } else {
                copy.add(ship);
            }
        }
        if (!replaced) {
            throw new IllegalArgumentException("navio fora do roster da arena: " + updated.shipId());
        }
        return new ArenaState(size, blueprintId, sourceSector, cells, attackerPlayer, defenderPlayer, defenderEdge,
                deploymentOrder, deploymentIndex, copy, activePlayer, round, turnsTaken);
    }

    public ArenaState withShips(List<ArenaShipState> newShips) {
        return new ArenaState(size, blueprintId, sourceSector, cells, attackerPlayer, defenderPlayer, defenderEdge,
                deploymentOrder, deploymentIndex, newShips, activePlayer, round, turnsTaken);
    }

    public ArenaState withDeployment(ArenaEdge newDefenderEdge, int newDeploymentIndex) {
        return new ArenaState(size, blueprintId, sourceSector, cells, attackerPlayer, defenderPlayer,
                newDefenderEdge, deploymentOrder, newDeploymentIndex, ships, activePlayer, round, turnsTaken);
    }

    public ArenaState withActivePlayer(int newActivePlayer) {
        return new ArenaState(size, blueprintId, sourceSector, cells, attackerPlayer, defenderPlayer, defenderEdge,
                deploymentOrder, deploymentIndex, ships, newActivePlayer, round, turnsTaken);
    }

    public ArenaState withRoundAndTurns(int newRound, int newTurnsTaken) {
        return new ArenaState(size, blueprintId, sourceSector, cells, attackerPlayer, defenderPlayer, defenderEdge,
                deploymentOrder, deploymentIndex, ships, activePlayer, newRound, newTurnsTaken);
    }
}
