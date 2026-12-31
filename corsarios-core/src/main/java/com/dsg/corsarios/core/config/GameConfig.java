package com.dsg.corsarios.core.config;

import com.dsg.corsarios.core.model.Sector;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Espelho tipado e imutavel de {@code game_config.json} (PLANO v2 §1.7 / GDD v1.2).
 * Fonte unica de tuning: nenhum numero de regra deve viver no codigo.
 */
public record GameConfig(
        String schemaVersion,
        String gddVersion,
        Board board,
        Arena arena,
        Storm storm,
        Combat combat,
        Map<String, ShipSpec> ships,
        Map<String, WeaponSpec> weapons,
        Map<String, SkillSpec> skills,
        Map<String, MissionSpec> missions,
        Lighthouse lighthouse,
        Map<String, TerrainSpec> terrain,
        Fire fire,
        Smoke smoke,
        ReadingAids readingAids
) {

    public GameConfig {
        ships = ships == null ? null : Collections.unmodifiableMap(new LinkedHashMap<>(ships));
        weapons = weapons == null ? null : Collections.unmodifiableMap(new LinkedHashMap<>(weapons));
        skills = skills == null ? null : Collections.unmodifiableMap(new LinkedHashMap<>(skills));
        missions = missions == null ? null : Collections.unmodifiableMap(new LinkedHashMap<>(missions));
        terrain = terrain == null ? null : Collections.unmodifiableMap(new LinkedHashMap<>(terrain));
    }

    public record Board(int size, int visionRadius, int fogVisionRadius, int missionInitial, int missionMax,
                        int engagementDeclareRadius, int engagementPullRadius) {
    }

    public record Arena(int size, int deployRows, int fogMaxWeaponRange) {
    }

    public record Storm(int startRound, int ringsPerRound, int damage, boolean ignoresArmorDefenseBrace) {
    }

    public record Combat(double bracePerCharge, double powderFactor, double coveFactor,
                         double angleFrontal, double angleLateral, double angleRear) {
    }

    public record ShipSpec(String name, int cost, int apBase, int hull, int sail, int boardMove,
                           int slotsWeapons, int slotsSkills) {
    }

    public record WeaponSpec(String name, int cost, int apCost, int range, int damage, String kind,
                             boolean requiresLoS, boolean blockedBySmoke, boolean ignoresArmor,
                             boolean ignoresAngle, int push, int overload, int aoe) {
    }

    public record SkillSpec(String name, int cost, int apCost, String type, Integer armor,
                            Integer boardMoveBonus, Integer heal, Integer usesPerArena,
                            Boolean resetOnNewArena, Integer defense, Integer usesPerTurn, Integer range,
                            Integer aoe, Integer durationTurns, Integer maxActivePerShip,
                            String blocksOnly, Boolean untilStartOfNextTurn) {
    }

    public record MissionSpec(String name, String type, Integer apBonusFirstArenaTurn,
                              Boolean doesNotRaiseMoveCap, Double weaponDamageFactor, Integer defense,
                              Integer revealRounds, Boolean startsNextRound, Boolean consumedInArena) {
    }

    /**
     * Farol do Arquipelago (GDD §J): na F1 o dado fica reservado no layout; o modulo ja existe na
     * config para a F2 (flag {@code enabled} desligavel).
     */
    public record Lighthouse(boolean enabled, Sector center, String effect, String evaluateAt,
                             boolean requiresSoleOccupant, boolean blockedByStorm,
                             boolean revealsPositions, boolean revealsExecutedMoves,
                             String duration, boolean isMissionCard, boolean excludesMissionSpawn) {
    }

    public record TerrainSpec(Boolean blocksLoS, Boolean impassable, Double longWeaponDamageFactor,
                              Integer boardExtraMoveCost, Integer arenaMoveCost, Integer sailDamageOnEnter,
                              Integer boardVisionRadius, Integer arenaMaxWeaponRange, Integer boardBonusMove) {
    }

    public record Fire(int damage, int durationRounds, int aoe, List<String> triggers,
                       boolean maxOncePerRoundPerShip) {
    }

    public record Smoke(int aoe, int durationTurns, String blocksOnly) {
    }

    /** Preferencias/limites dos recursos de leitura tatica (GDD v1.2 §I). */
    public record ReadingAids(boolean threatMapDefaultOn, boolean threatMapOnlyNotActivatedEnemies,
                              boolean threatMapPredictsMovement, boolean mesaAberta,
                              boolean engagementPreview) {
    }
}
