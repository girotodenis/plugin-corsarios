package com.dsg.corsarios.core.flow;

import com.dsg.corsarios.core.model.ArenaEdge;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MissionState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.DamageCalculator;
import com.dsg.corsarios.core.rules.WeaponRules;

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

    // ------------------------------------------------------------------ F1-S3 tabuleiro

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

    // ------------------------------------------------------------------ F1-S4 arena

    static Map<String, Object> arenaStarted(int attackerPlayer, int defenderPlayer, Sector sourceSector,
                                            String blueprintId) {
        return of("attackerPlayer", attackerPlayer, "defenderPlayer", defenderPlayer,
                "sourceSector", sector(sourceSector), "blueprintId", blueprintId);
    }

    static Map<String, Object> arenaRosterBuilt(int attackerPlayer, int defenderPlayer, String blueprintId,
                                                List<String> roster, List<String> deploymentOrder) {
        return of("attackerPlayer", attackerPlayer, "defenderPlayer", defenderPlayer, "blueprintId", blueprintId,
                "roster", List.copyOf(roster), "deploymentOrder", List.copyOf(deploymentOrder));
    }

    static Map<String, Object> shipPlacedArena(String shipId, int owner, ArenaEdge edge, Sector cell,
                                               Direction bow) {
        return of("shipId", shipId, "owner", owner, "edge", edge.name(), "sector", sector(cell),
                "bow", bow.name());
    }

    static Map<String, Object> deployPhaseChanged(String from, String to) {
        return of("from", from, "to", to);
    }

    static Map<String, Object> shipRotated(String shipId, int owner, Direction fromBow, Direction toBow,
                                           int delta90, int paCost) {
        return of("shipId", shipId, "owner", owner, "fromBow", fromBow.name(), "toBow", toBow.name(),
                "delta90", delta90, "paCost", paCost);
    }

    static Map<String, Object> weaponFired(String shipId, int owner, int weaponSlot, String weaponId,
                                           Sector targetCell, int paCost) {
        return of("shipId", shipId, "owner", owner, "weaponSlot", weaponSlot, "weaponId", weaponId,
                "targetCell", sector(targetCell), "paCost", paCost);
    }

    static Map<String, Object> apSpent(String shipId, int amount, int apRemaining) {
        return of("shipId", shipId, "amount", amount, "apRemaining", apRemaining);
    }

    static Map<String, Object> skillUsed(String shipId, int owner, int skillSlot, String skillId) {
        return of("shipId", shipId, "owner", owner, "skillSlot", skillSlot, "skillId", skillId);
    }

    static Map<String, Object> evasionApplied(String shipId, int defense, String until) {
        return of("shipId", shipId, "defense", defense, "until", until);
    }

    static Map<String, Object> braceGained(String shipId, int owner, int charges) {
        return of("shipId", shipId, "owner", owner, "charges", charges);
    }

    static Map<String, Object> damageApplied(WeaponRules.Hit hit, String sourceShipId) {
        return of("targetId", hit.targetShipId(), "amount", hit.finalDamage(),
                "breakdown", breakdown(hit.breakdown()), "hpBefore", hit.hpBefore(), "hpAfter", hit.hpAfter(),
                "sourceId", sourceShipId, "isFire", false, "cell", sector(hit.cell()));
    }

    static Map<String, Object> shipSunk(String shipId, int owner, Sector cell) {
        return of("shipId", shipId, "owner", owner, "cell", sector(cell));
    }

    static Map<String, Object> arenaHarvested(int round, int arenaWinner, String arenaReason,
                                              List<String> returnedShips, List<String> removedShips,
                                              Map<String, List<String>> consumedBonuses) {
        return of("round", round, "arenaWinner", arenaWinner, "arenaReason", arenaReason,
                "returnedShips", List.copyOf(returnedShips), "removedShips", List.copyOf(removedShips),
                "consumedBonuses", consumedBonuses);
    }

    static Map<String, Object> matchEnded(int winner, String result, String reason, int round) {
        return of("winner", winner, "result", result, "reason", reason, "round", round);
    }

    static Map<String, Object> matchClosed(int winner, int round) {
        return of("winner", winner, "round", round);
    }

    private static Map<String, Object> breakdown(DamageCalculator.Breakdown b) {
        return of("baseDamage", b.baseDamage(), "angle", b.angle().name(), "angleFactor", b.angleFactor(),
                "powder", b.powder(), "powderFactor", b.powderFactor(), "evasion", b.evasion(),
                "defense", b.defense(), "braceCharges", b.braceCharges(),
                "bracePerCharge", b.bracePerCharge(), "braceReduction", b.braceReduction(),
                "flooredBase", b.flooredBase(), "finalDamage", b.finalDamage());
    }
}
