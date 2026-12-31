package com.dsg.corsarios.core.flow;

import com.dsg.corsarios.core.model.MissionState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Montagem deterministica de payloads de evento (mapas ordenados pelo proprio DomainEvent). */
final class FlowPayloads {

    private FlowPayloads() {
    }

    static Map<String, Object> of(Object... keyValues) {
        if (keyValues.length % 2 != 0) {
            throw new IllegalArgumentException("keyValues deve ter pares chave/valor");
        }
        Map<String, Object> map = new LinkedHashMap<>();
        for (int i = 0; i < keyValues.length; i += 2) {
            map.put((String) keyValues[i], keyValues[i + 1]);
        }
        return map;
    }

    static Map<String, Object> sector(Sector s) {
        return of("x", s.x(), "y", s.y());
    }

    static Map<String, Object> fleetValidated(int player, int totalCost, List<String> shipIds) {
        return of("player", player, "totalCost", totalCost, "shipIds", List.copyOf(shipIds));
    }

    static Map<String, Object> shipPlaced(ShipState ship) {
        return of("shipId", ship.id(), "owner", ship.owner(), "sector", sector(ship.boardPos()),
                "bow", ship.bowHeading().name());
    }

    static Map<String, Object> missionSpawned(MissionState mission) {
        return of("missionId", mission.id(), "type", mission.type(), "sector", sector(mission.sector()),
                "spawnRound", mission.spawnRound());
    }

    static Map<String, Object> shipMoved(ShipState ship, Sector from, Sector to, int steps) {
        return of("shipId", ship.id(), "owner", ship.owner(), "from", sector(from), "to", sector(to),
                "steps", steps);
    }

    static Map<String, Object> activationStarted(ShipState ship, int round) {
        return of("shipId", ship.id(), "owner", ship.owner(), "round", round);
    }

    static Map<String, Object> activationEnded(ShipState ship, int round) {
        return of("shipId", ship.id(), "owner", ship.owner(), "round", round);
    }

    static Map<String, Object> missionCollected(ShipState ship, MissionState mission) {
        return of("shipId", ship.id(), "owner", ship.owner(), "missionId", mission.id(),
                "type", mission.type(), "sector", sector(mission.sector()),
                "bonuses", new ArrayList<>(ship.missionBonuses()));
    }

    static Map<String, Object> engagementDeclared(String shipId, Sector contact, String blueprintId,
                                                   List<EngagementParticipant> participants) {
        Map<String, List<String>> byPlayer = new LinkedHashMap<>();
        byPlayer.put("0", new ArrayList<>());
        byPlayer.put("1", new ArrayList<>());
        Map<String, Integer> distances = new LinkedHashMap<>();
        for (EngagementParticipant p : participants) {
            byPlayer.get(String.valueOf(p.owner())).add(p.shipId());
            distances.put(p.shipId(), p.distance());
        }
        return of("shipId", shipId, "contactSector", sector(contact), "blueprintId", blueprintId,
                "participantsByPlayer", byPlayer, "distances", distances);
    }

    static Map<String, Object> turnStarted(int round, int player) {
        return of("round", round, "player", player);
    }

    static Map<String, Object> turnEnded(int round, int player) {
        return of("round", round, "player", player);
    }

    static Map<String, Object> commandRejected(String reasonCode, String details, String command) {
        return of("reasonCode", reasonCode, "details", details == null ? "" : details, "command", command);
    }

    /** Par participante usado apenas para montar o payload de EngagementDeclared. */
    record EngagementParticipant(String shipId, int owner, int distance) {
    }
}
