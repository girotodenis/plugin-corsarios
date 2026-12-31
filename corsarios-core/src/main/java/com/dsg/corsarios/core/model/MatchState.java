package com.dsg.corsarios.core.model;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Agregado raiz imutavel da partida (F1-S3: nucleo do tabuleiro).
 *
 * @param schemaVersion versao do schema de estado (hoje "1.0")
 * @param seed semente mestra do RNG contrafactual
 * @param mapId layout do tabuleiro (ex.: "layout_01")
 * @param phase fase atual da maquina de estados
 * @param round rodada (0 em FLEET_BUILD; 1+ apos o BOARD_SETUP)
 * @param initiativePlayer quem inicia o tabuleiro (-1 enquanto nao sorteado)
 * @param activePlayer jogador do turno/ativacao atual (-1 quando nao ha jogador ativo)
 * @param activeShipId navio com ativacao em andamento no turno de tabuleiro (null se nenhum)
 * @param eventSeq ultimo seq de evento emitido (proximo evento usa eventSeq+1)
 * @param rngCounters contadores de consumo por stream do RNG
 * @param fleets frotas validadas por jogador (indice 0/1; lista vazia = frota ainda nao montada)
 * @param ships todas as embarcacoes da partida (ordem deterministica: P0 depois P1, ordem da frota)
 * @param board estado do tabuleiro (null em FLEET_BUILD)
 * @param stats estatisticas minimas
 * @param arena estado da arena quando a partida esta em ARENA_DEPLOY/ARENA_TURNS/ARENA_HARVEST (null fora dela)
 * @param winner resultado da partida: -1 em andamento, 0 = P0 venceu, 1 = P1 venceu, 2 = empate
 * @param endReason motivo estavel do fim da partida (null enquanto em andamento)
 */
public record MatchState(
        String schemaVersion,
        long seed,
        String mapId,
        MatchPhase phase,
        int round,
        int initiativePlayer,
        int activePlayer,
        String activeShipId,
        long eventSeq,
        RngCounters rngCounters,
        List<List<FleetEntry>> fleets,
        List<ShipState> ships,
        BoardState board,
        MatchStats stats,
        ArenaState arena,
        int winner,
        String endReason
) {

    public static final String SCHEMA_VERSION = "1.0";

    public MatchState {
        if (schemaVersion == null || schemaVersion.isBlank()) {
            throw new IllegalArgumentException("schemaVersion obrigatoria");
        }
        if (mapId == null || mapId.isBlank()) {
            throw new IllegalArgumentException("mapId obrigatorio");
        }
        if (phase == null) {
            throw new IllegalArgumentException("phase obrigatoria");
        }
        if (round < 0) {
            throw new IllegalArgumentException("round deve ser >= 0: " + round);
        }
        if (initiativePlayer < -1 || initiativePlayer > 1) {
            throw new IllegalArgumentException("initiativePlayer invalido: " + initiativePlayer);
        }
        if (activePlayer < -1 || activePlayer > 1) {
            throw new IllegalArgumentException("activePlayer invalido: " + activePlayer);
        }
        if (eventSeq < 0) {
            throw new IllegalArgumentException("eventSeq deve ser >= 0: " + eventSeq);
        }
        rngCounters = rngCounters == null ? RngCounters.empty() : rngCounters;
        if (fleets == null) {
            fleets = List.of(List.of(), List.of());
        } else {
            if (fleets.size() != 2 || fleets.get(0) == null || fleets.get(1) == null) {
                throw new IllegalArgumentException("fleets deve ter exatamente 2 listas (jogadores 0 e 1)");
            }
            fleets = List.of(List.copyOf(fleets.get(0)), List.copyOf(fleets.get(1)));
        }
        ships = ships == null ? List.of() : List.copyOf(ships);
        stats = stats == null ? MatchStats.empty() : stats;
        if (winner < -1 || winner > 2) {
            throw new IllegalArgumentException("winner invalido (use -1 em andamento, 0/1 vencedor, 2 empate): " + winner);
        }
    }

    /** Estado inicial de uma partida (FLEET_BUILD, rodada 0, sem RNG consumido). */
    public static MatchState initial(long seed, String mapId) {
        return new MatchState(SCHEMA_VERSION, seed, mapId, MatchPhase.FLEET_BUILD, 0, -1, -1, null, 0L,
                RngCounters.empty(), List.of(List.of(), List.of()), List.of(), null, MatchStats.empty(), null,
                -1, null);
    }

    public List<FleetEntry> fleetOf(int player) {
        requirePlayer(player);
        return fleets.get(player);
    }

    public Optional<ShipState> findShip(String shipId) {
        if (shipId == null) {
            return Optional.empty();
        }
        for (ShipState ship : ships) {
            if (ship.id().equals(shipId)) {
                return Optional.of(ship);
            }
        }
        return Optional.empty();
    }

    public MatchState withRngCounters(RngCounters counters) {
        return new MatchState(schemaVersion, seed, mapId, phase, round, initiativePlayer, activePlayer, activeShipId,
                eventSeq, counters, fleets, ships, board, stats, arena, winner, endReason);
    }

    public MatchState withPhase(MatchPhase newPhase, int newRound, int newInitiativePlayer, int newActivePlayer) {
        return new MatchState(schemaVersion, seed, mapId, newPhase, newRound, newInitiativePlayer, newActivePlayer,
                activeShipId, eventSeq, rngCounters, fleets, ships, board, stats, arena, winner, endReason);
    }

    public MatchState withActive(int newActivePlayer, String newActiveShipId) {
        return new MatchState(schemaVersion, seed, mapId, phase, round, initiativePlayer, newActivePlayer,
                newActiveShipId, eventSeq, rngCounters, fleets, ships, board, stats, arena, winner, endReason);
    }

    public MatchState withRoundPhase(int newRound, MatchPhase newPhase, int newActivePlayer) {
        return new MatchState(schemaVersion, seed, mapId, newPhase, newRound, initiativePlayer, newActivePlayer,
                null, eventSeq, rngCounters, fleets, ships, board, stats, arena, winner, endReason);
    }

    public MatchState withEventSeq(long newEventSeq) {
        return new MatchState(schemaVersion, seed, mapId, phase, round, initiativePlayer, activePlayer, activeShipId,
                newEventSeq, rngCounters, fleets, ships, board, stats, arena, winner, endReason);
    }

    public MatchState withFleetsAndShips(List<List<FleetEntry>> newFleets, List<ShipState> newShips) {
        return new MatchState(schemaVersion, seed, mapId, phase, round, initiativePlayer, activePlayer, activeShipId,
                eventSeq, rngCounters, newFleets, newShips, board, stats, arena, winner, endReason);
    }

    public MatchState withShips(List<ShipState> newShips) {
        return new MatchState(schemaVersion, seed, mapId, phase, round, initiativePlayer, activePlayer, activeShipId,
                eventSeq, rngCounters, fleets, newShips, board, stats, arena, winner, endReason);
    }

    /** Substitui um navio por sua versao atualizada, preservando a ordem da lista. */
    public MatchState withShip(ShipState updated) {
        List<ShipState> copy = new ArrayList<>(ships.size());
        boolean replaced = false;
        for (ShipState ship : ships) {
            if (ship.id().equals(updated.id())) {
                copy.add(updated);
                replaced = true;
            } else {
                copy.add(ship);
            }
        }
        if (!replaced) {
            throw new IllegalArgumentException("navio inexistente no estado: " + updated.id());
        }
        return withShips(copy);
    }

    public MatchState withBoard(BoardState newBoard) {
        return new MatchState(schemaVersion, seed, mapId, phase, round, initiativePlayer, activePlayer, activeShipId,
                eventSeq, rngCounters, fleets, ships, newBoard, stats, arena, winner, endReason);
    }

    public MatchState withStats(MatchStats newStats) {
        return new MatchState(schemaVersion, seed, mapId, phase, round, initiativePlayer, activePlayer, activeShipId,
                eventSeq, rngCounters, fleets, ships, board, newStats, arena, winner, endReason);
    }

    public MatchState withOutcome(int newWinner, String newEndReason) {
        return new MatchState(schemaVersion, seed, mapId, phase, round, initiativePlayer, activePlayer, activeShipId,
                eventSeq, rngCounters, fleets, ships, board, stats, arena, newWinner, newEndReason);
    }

    /** Congela o estado em RESULT com o resultado final (winner 0/1/2 e motivo). */
    public MatchState withResult(int finalWinner, String reason) {
        return new MatchState(schemaVersion, seed, mapId, MatchPhase.RESULT, round, initiativePlayer, -1, null,
                eventSeq, rngCounters, fleets, ships, board, stats, null, finalWinner, reason);
    }

    public MatchState withArena(ArenaState newArena) {
        return new MatchState(schemaVersion, seed, mapId, phase, round, initiativePlayer, activePlayer, activeShipId,
                eventSeq, rngCounters, fleets, ships, board, stats, newArena, winner, endReason);
    }

    private static void requirePlayer(int player) {
        if (player != 0 && player != 1) {
            throw new IllegalArgumentException("jogador invalido: " + player);
        }
    }
}
