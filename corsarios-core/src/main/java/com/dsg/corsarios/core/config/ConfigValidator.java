package com.dsg.corsarios.core.config;

import com.dsg.corsarios.core.model.Sector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Validacao de integridade de {@link GameConfig} (contrato 05 da arquitetura).
 * Invariantes vinculantes do briefing (custos/PA/slots) sao conferidos explicitamente; valores de
 * tuning propostos pelo GDD podem mudar via config sem alterar codigo.
 */
public final class ConfigValidator {

    public static final String SUPPORTED_SCHEMA_VERSION = "1.0";

    private record CostAp(int cost, int ap) {
    }

    private record ShipBinding(int cost, int apBase, int slotsWeapons, int slotsSkills) {
    }

    private static final Map<String, ShipBinding> BINDING_SHIPS = Map.of(
            "escuna", new ShipBinding(12, 6, 1, 1),
            "caravela", new ShipBinding(18, 5, 2, 1),
            "fragata", new ShipBinding(26, 6, 2, 2),
            "galeao", new ShipBinding(34, 4, 3, 2)
    );

    private static final Map<String, CostAp> BINDING_WEAPONS = Map.of(
            "canhao_leve", new CostAp(4, 2),
            "caronada", new CostAp(6, 2),
            "canhao_longo", new CostAp(8, 3),
            "morteiro", new CostAp(10, 3),
            "tiro_corrente", new CostAp(5, 2)
    );

    private static final Map<String, CostAp> BINDING_SKILLS = Map.of(
            "blindagem_reforcada", new CostAp(5, 0),
            "velas_de_corrida", new CostAp(5, 0),
            "reparo_emergencia", new CostAp(5, 2),
            "manobra_evasao", new CostAp(4, 1),
            "cortina_fumaca", new CostAp(5, 2),
            "barris_piche", new CostAp(6, 2)
    );

    private static final Set<String> REQUIRED_TERRAINS = Set.of(
            "open", "island", "cove", "reef", "fog", "wind", "storm");

    /** Lista canonica de missoes (GDD v1.2): o id antigo "posto_de_vigia_farol" e rejeitado. */
    private static final Set<String> CANONICAL_MISSIONS = Set.of(
            "naufrago", "polvora", "blindagem", "posto_de_vigia");

    private ConfigValidator() {
    }

    /**
     * Valida um JSON de config do inicio ao fim (sintaxe, forma e semantica).
     */
    public static ValidationResult validate(String json) {
        GameConfigCodec.Decoded decoded = GameConfigCodec.decode(json);
        List<String> errors = new ArrayList<>(decoded.errors());
        if (decoded.config() != null) {
            errors.addAll(semanticErrors(decoded.config()));
        }
        return new ValidationResult(errors.isEmpty(), errors, List.of(), decoded.configHash());
    }

    /**
     * Valida apenas as regras semanticas (referencias cruzadas, faixas, valores vinculantes).
     */
    public static List<String> semanticErrors(GameConfig config) {
        List<String> errors = new ArrayList<>();
        if (config == null) {
            errors.add("config nula");
            return errors;
        }
        if (!SUPPORTED_SCHEMA_VERSION.equals(config.schemaVersion())) {
            errors.add("schemaVersion nao suportada: " + config.schemaVersion()
                    + " (suportada: " + SUPPORTED_SCHEMA_VERSION + ")");
        }
        if (isBlank(config.gddVersion())) {
            errors.add("gddVersion obrigatoria");
        }

        validateBoard(config, errors);
        validateArena(config, errors);
        validateStorm(config, errors);
        validateCombat(config, errors);
        validateShips(config, errors);
        validateWeapons(config, errors);
        validateSkills(config, errors);
        validateMissions(config, errors);
        validateLighthouse(config, errors);
        validateTerrain(config, errors);
        validateFire(config, errors);
        validateSmoke(config, errors);
        validateReadingAids(config, errors);
        return errors;
    }

    private static void validateBoard(GameConfig c, List<String> errors) {
        GameConfig.Board b = c.board();
        if (b == null) {
            errors.add("board ausente");
            return;
        }
        if (b.size() != 9) {
            errors.add("board.size deve ser 9 (encontrado " + b.size() + ")");
        }
        if (b.visionRadius() < 1) {
            errors.add("board.visionRadius deve ser >= 1");
        }
        if (b.fogVisionRadius() < 1) {
            errors.add("board.fogVisionRadius deve ser >= 1");
        }
        if (b.missionMax() < 1) {
            errors.add("board.missionMax deve ser >= 1");
        }
        if (b.missionInitial() < 0 || b.missionInitial() > b.missionMax()) {
            errors.add("board.missionInitial deve estar entre 0 e board.missionMax");
        }
        if (b.engagementDeclareRadius() < 0) {
            errors.add("board.engagementDeclareRadius deve ser >= 0");
        }
        if (b.engagementPullRadius() < b.engagementDeclareRadius()) {
            errors.add("board.engagementPullRadius deve ser >= board.engagementDeclareRadius");
        }
    }

    private static void validateArena(GameConfig c, List<String> errors) {
        GameConfig.Arena a = c.arena();
        if (a == null) {
            errors.add("arena ausente");
            return;
        }
        if (a.size() != 12) {
            errors.add("arena.size deve ser 12 (encontrado " + a.size() + ")");
        }
        if (a.deployRows() < 1 || a.deployRows() > a.size() / 2) {
            errors.add("arena.deployRows deve estar entre 1 e arena.size/2");
        }
        if (a.fogMaxWeaponRange() < 1) {
            errors.add("arena.fogMaxWeaponRange deve ser >= 1");
        }
    }

    private static void validateStorm(GameConfig c, List<String> errors) {
        GameConfig.Storm s = c.storm();
        if (s == null) {
            errors.add("storm ausente");
            return;
        }
        if (s.startRound() < 1) {
            errors.add("storm.startRound deve ser >= 1");
        }
        if (s.ringsPerRound() < 1) {
            errors.add("storm.ringsPerRound deve ser >= 1");
        }
        if (s.damage() < 0) {
            errors.add("storm.damage deve ser >= 0");
        }
    }

    private static void validateCombat(GameConfig c, List<String> errors) {
        GameConfig.Combat m = c.combat();
        if (m == null) {
            errors.add("combat ausente");
            return;
        }
        if (!(m.bracePerCharge() > 0)) {
            errors.add("combat.bracePerCharge deve ser > 0");
        }
        for (Map.Entry<String, Double> e : Map.of(
                "powderFactor", m.powderFactor(),
                "coveFactor", m.coveFactor(),
                "angleFrontal", m.angleFrontal(),
                "angleLateral", m.angleLateral(),
                "angleRear", m.angleRear()).entrySet()) {
            Double v = e.getValue();
            if (v == null || !Double.isFinite(v) || v <= 0) {
                errors.add("combat." + e.getKey() + " deve ser um numero finito > 0");
            }
        }
    }

    private static void validateShips(GameConfig c, List<String> errors) {
        if (c.ships() == null || c.ships().isEmpty()) {
            errors.add("ships ausente ou vazio");
            return;
        }
        for (Map.Entry<String, ShipBinding> e : BINDING_SHIPS.entrySet()) {
            GameConfig.ShipSpec s = c.ships().get(e.getKey());
            if (s == null) {
                errors.add("ships." + e.getKey() + ": casco vinculante ausente");
                continue;
            }
            ShipBinding b = e.getValue();
            if (s.cost() != b.cost()) {
                errors.add("ships." + e.getKey() + ".cost vinculante deve ser " + b.cost()
                        + " (encontrado " + s.cost() + ")");
            }
            if (s.apBase() != b.apBase()) {
                errors.add("ships." + e.getKey() + ".apBase vinculante deve ser " + b.apBase()
                        + " (encontrado " + s.apBase() + ")");
            }
            if (s.slotsWeapons() != b.slotsWeapons()) {
                errors.add("ships." + e.getKey() + ".slotsWeapons vinculante deve ser " + b.slotsWeapons()
                        + " (encontrado " + s.slotsWeapons() + ")");
            }
            if (s.slotsSkills() != b.slotsSkills()) {
                errors.add("ships." + e.getKey() + ".slotsSkills vinculante deve ser " + b.slotsSkills()
                        + " (encontrado " + s.slotsSkills() + ")");
            }
        }
        for (Map.Entry<String, GameConfig.ShipSpec> e : c.ships().entrySet()) {
            GameConfig.ShipSpec s = e.getValue();
            String path = "ships." + e.getKey();
            if (s == null) {
                errors.add(path + ": nulo");
                continue;
            }
            if (isBlank(s.name())) {
                errors.add(path + ".name obrigatorio");
            }
            if (s.hull() <= 0) {
                errors.add(path + ".hull deve ser > 0");
            }
            if (s.sail() < 0) {
                errors.add(path + ".sail deve ser >= 0");
            }
            if (s.boardMove() < 0) {
                errors.add(path + ".boardMove deve ser >= 0");
            }
            if (s.slotsWeapons() < 0 || s.slotsSkills() < 0) {
                errors.add(path + ": slots nao podem ser negativos");
            }
        }
    }

    private static void validateWeapons(GameConfig c, List<String> errors) {
        if (c.weapons() == null || c.weapons().isEmpty()) {
            errors.add("weapons ausente ou vazio");
            return;
        }
        for (Map.Entry<String, CostAp> e : BINDING_WEAPONS.entrySet()) {
            GameConfig.WeaponSpec w = c.weapons().get(e.getKey());
            if (w == null) {
                errors.add("weapons." + e.getKey() + ": arma vinculante ausente");
                continue;
            }
            CostAp b = e.getValue();
            if (w.cost() != b.cost()) {
                errors.add("weapons." + e.getKey() + ".cost vinculante deve ser " + b.cost()
                        + " (encontrado " + w.cost() + ")");
            }
            if (w.apCost() != b.ap()) {
                errors.add("weapons." + e.getKey() + ".apCost vinculante deve ser " + b.ap()
                        + " (encontrado " + w.apCost() + ")");
            }
        }
        for (Map.Entry<String, GameConfig.WeaponSpec> e : c.weapons().entrySet()) {
            GameConfig.WeaponSpec w = e.getValue();
            String path = "weapons." + e.getKey();
            if (w == null) {
                errors.add(path + ": nulo");
                continue;
            }
            if (isBlank(w.name())) {
                errors.add(path + ".name obrigatorio");
            }
            if (!"DIRECT".equals(w.kind()) && !"ARC".equals(w.kind())) {
                errors.add(path + ".kind deve ser DIRECT ou ARC (encontrado " + w.kind() + ")");
            }
            if (w.range() < 1) {
                errors.add(path + ".range deve ser >= 1");
            }
            if (w.damage() < 0) {
                errors.add(path + ".damage deve ser >= 0");
            }
            if (w.aoe() < 1 || w.aoe() % 2 == 0) {
                errors.add(path + ".aoe deve ser impar e >= 1 (grade centrada)");
            }
            if (w.apCost() < 0 || w.cost() < 0) {
                errors.add(path + ": custo/PA nao podem ser negativos");
            }
        }
    }

    private static void validateSkills(GameConfig c, List<String> errors) {
        if (c.skills() == null || c.skills().isEmpty()) {
            errors.add("skills ausente ou vazio");
            return;
        }
        for (Map.Entry<String, CostAp> e : BINDING_SKILLS.entrySet()) {
            GameConfig.SkillSpec s = c.skills().get(e.getKey());
            if (s == null) {
                errors.add("skills." + e.getKey() + ": skill vinculante ausente");
                continue;
            }
            CostAp b = e.getValue();
            if (s.cost() != b.cost()) {
                errors.add("skills." + e.getKey() + ".cost vinculante deve ser " + b.cost()
                        + " (encontrado " + s.cost() + ")");
            }
            if (s.apCost() != b.ap()) {
                errors.add("skills." + e.getKey() + ".apCost vinculante deve ser " + b.ap()
                        + " (encontrado " + s.apCost() + ")");
            }
        }
        for (Map.Entry<String, GameConfig.SkillSpec> e : c.skills().entrySet()) {
            GameConfig.SkillSpec s = e.getValue();
            String path = "skills." + e.getKey();
            if (s == null) {
                errors.add(path + ": nula");
                continue;
            }
            if (isBlank(s.name())) {
                errors.add(path + ".name obrigatorio");
            }
            if (!"PASSIVE".equals(s.type()) && !"ACTIVE".equals(s.type())) {
                errors.add(path + ".type deve ser PASSIVE ou ACTIVE (encontrado " + s.type() + ")");
            }
            if ("PASSIVE".equals(s.type()) && s.apCost() != 0) {
                errors.add(path + ": skill passiva deve ter apCost 0");
            }
            if (s.blocksOnly() != null && !c.weapons().containsKey(s.blocksOnly())) {
                errors.add(path + ".blocksOnly referencia arma inexistente: " + s.blocksOnly());
            }
            if (s.aoe() != null && (s.aoe() < 1 || s.aoe() % 2 == 0)) {
                errors.add(path + ".aoe deve ser impar e >= 1");
            }
        }
        GameConfig.SkillSpec reparo = c.skills().get("reparo_emergencia");
        if (reparo != null) {
            if (!Integer.valueOf(1).equals(reparo.usesPerArena())) {
                errors.add("skills.reparo_emergencia.usesPerArena deve ser 1 (1 uso por navio por arena)");
            }
            if (reparo.resetOnNewArena() == null || !reparo.resetOnNewArena()) {
                errors.add("skills.reparo_emergencia.resetOnNewArena deve ser true");
            }
            if (!Integer.valueOf(15).equals(reparo.heal())) {
                errors.add("skills.reparo_emergencia.heal deve ser 15");
            }
        }
    }

    private static void validateMissions(GameConfig c, List<String> errors) {
        if (c.missions() == null || c.missions().isEmpty()) {
            errors.add("missions ausente ou vazio");
            return;
        }
        for (String id : CANONICAL_MISSIONS) {
            if (!c.missions().containsKey(id)) {
                errors.add("missions." + id + ": missao obrigatoria ausente");
            }
        }
        for (Map.Entry<String, GameConfig.MissionSpec> e : c.missions().entrySet()) {
            GameConfig.MissionSpec m = e.getValue();
            String path = "missions." + e.getKey();
            if (!CANONICAL_MISSIONS.contains(e.getKey())) {
                errors.add(path + ": id de missao fora da lista canonica " + CANONICAL_MISSIONS
                        + " (use posto_de_vigia, nunca posto_de_vigia_farol)");
                continue;
            }
            if (m == null) {
                errors.add(path + ": nula");
                continue;
            }
            if (isBlank(m.name())) {
                errors.add(path + ".name obrigatorio");
            }
            if (!"COMBAT".equals(m.type()) && !"INFO".equals(m.type())) {
                errors.add(path + ".type deve ser COMBAT ou INFO (encontrado " + m.type() + ")");
            }
            if (m.weaponDamageFactor() != null && !(m.weaponDamageFactor() > 0)) {
                errors.add(path + ".weaponDamageFactor deve ser > 0");
            }
        }
    }

    private static void validateLighthouse(GameConfig c, List<String> errors) {
        GameConfig.Lighthouse l = c.lighthouse();
        if (l == null) {
            errors.add("lighthouse ausente");
            return;
        }
        if (!"vigia_farol".equals(l.effect())) {
            errors.add("lighthouse.effect deve ser vigia_farol (encontrado " + l.effect() + ")");
        }
        if (!"start_of_round_after_mission_spawn".equals(l.evaluateAt())) {
            errors.add("lighthouse.evaluateAt deve ser start_of_round_after_mission_spawn"
                    + " (encontrado " + l.evaluateAt() + ")");
        }
        if (!"until_next_round_start".equals(l.duration())) {
            errors.add("lighthouse.duration deve ser until_next_round_start");
        }
        if (l.isMissionCard()) {
            errors.add("lighthouse.isMissionCard deve ser false (Farol nao e missao)");
        }
        if (!l.blockedByStorm()) {
            errors.add("lighthouse.blockedByStorm deve ser true");
        }
        if (!l.revealsPositions()) {
            errors.add("lighthouse.revealsPositions deve ser true");
        }
        if (!l.revealsExecutedMoves()) {
            errors.add("lighthouse.revealsExecutedMoves deve ser true");
        }
        if (!l.excludesMissionSpawn()) {
            errors.add("lighthouse.excludesMissionSpawn deve ser true (Farol nao recebe spawn de missao)");
        }
        if (!l.requiresSoleOccupant()) {
            errors.add("lighthouse.requiresSoleOccupant deve ser true");
        }
        Sector center = l.center();
        if (center == null) {
            errors.add("lighthouse.center ausente");
            return;
        }
        int boardSize = c.board() == null ? 9 : c.board().size();
        if (boardSize == 9 && (center.x() != 4 || center.y() != 4)) {
            errors.add("lighthouse.center deve ser o centro fixo do tabuleiro 9x9 (4,4) 0-indexado"
                    + " (encontrado " + center.x() + "," + center.y() + ")");
        }
        if (center.x() < 0 || center.y() < 0 || center.x() >= boardSize || center.y() >= boardSize) {
            errors.add("lighthouse.center fora do tabuleiro");
        }
    }

    private static void validateTerrain(GameConfig c, List<String> errors) {
        if (c.terrain() == null || c.terrain().isEmpty()) {
            errors.add("terrain ausente ou vazio");
            return;
        }
        for (String id : REQUIRED_TERRAINS) {
            if (!c.terrain().containsKey(id)) {
                errors.add("terrain." + id + ": terreno obrigatorio ausente");
            }
        }
        GameConfig.TerrainSpec island = c.terrain().get("island");
        if (island != null) {
            if (!Boolean.TRUE.equals(island.blocksLoS())) {
                errors.add("terrain.island.blocksLoS deve ser true");
            }
            if (!Boolean.TRUE.equals(island.impassable())) {
                errors.add("terrain.island.impassable deve ser true");
            }
        }
        GameConfig.TerrainSpec cove = c.terrain().get("cove");
        if (cove != null && cove.longWeaponDamageFactor() != null && !(cove.longWeaponDamageFactor() > 0)) {
            errors.add("terrain.cove.longWeaponDamageFactor deve ser > 0");
        }
        GameConfig.TerrainSpec reef = c.terrain().get("reef");
        if (reef != null) {
            if (reef.boardExtraMoveCost() != null && reef.boardExtraMoveCost() < 0) {
                errors.add("terrain.reef.boardExtraMoveCost deve ser >= 0");
            }
            if (reef.arenaMoveCost() != null && reef.arenaMoveCost() < 1) {
                errors.add("terrain.reef.arenaMoveCost deve ser >= 1");
            }
            if (reef.sailDamageOnEnter() != null && reef.sailDamageOnEnter() < 0) {
                errors.add("terrain.reef.sailDamageOnEnter deve ser >= 0");
            }
        }
        GameConfig.TerrainSpec fog = c.terrain().get("fog");
        if (fog != null) {
            if (fog.boardVisionRadius() != null && fog.boardVisionRadius() < 1) {
                errors.add("terrain.fog.boardVisionRadius deve ser >= 1");
            }
            if (fog.arenaMaxWeaponRange() != null && fog.arenaMaxWeaponRange() < 1) {
                errors.add("terrain.fog.arenaMaxWeaponRange deve ser >= 1");
            }
        }
    }

    private static void validateFire(GameConfig c, List<String> errors) {
        GameConfig.Fire f = c.fire();
        if (f == null) {
            errors.add("fire ausente");
            return;
        }
        if (f.damage() < 0) {
            errors.add("fire.damage deve ser >= 0");
        }
        if (f.durationRounds() < 1) {
            errors.add("fire.durationRounds deve ser >= 1");
        }
        if (f.aoe() < 1 || f.aoe() % 2 == 0) {
            errors.add("fire.aoe deve ser impar e >= 1");
        }
        if (f.triggers() == null || f.triggers().isEmpty()) {
            errors.add("fire.triggers deve listar ao menos uma arma");
        } else {
            for (String t : f.triggers()) {
                if (!c.weapons().containsKey(t)) {
                    errors.add("fire.triggers referencia arma inexistente: " + t);
                }
            }
        }
    }

    private static void validateSmoke(GameConfig c, List<String> errors) {
        GameConfig.Smoke s = c.smoke();
        if (s == null) {
            errors.add("smoke ausente");
            return;
        }
        if (s.aoe() < 1 || s.aoe() % 2 == 0) {
            errors.add("smoke.aoe deve ser impar e >= 1");
        }
        if (s.durationTurns() < 1) {
            errors.add("smoke.durationTurns deve ser >= 1");
        }
        if (s.blocksOnly() == null || !c.weapons().containsKey(s.blocksOnly())) {
            errors.add("smoke.blocksOnly referencia arma inexistente: " + s.blocksOnly());
        }
    }

    private static void validateReadingAids(GameConfig c, List<String> errors) {
        GameConfig.ReadingAids r = c.readingAids();
        if (r == null) {
            errors.add("readingAids ausente");
            return;
        }
        // Invariantes bloqueantes do GDD v1.2 §I: Mapa de Ameaca desligado por padrao, sem previsao
        // de movimento e apenas inimigos que ainda nao ativaram na rodada.
        // Mesa Aberta e Previa de Engajamento sao preferencias/defaults (aceitam false).
        if (r.threatMapDefaultOn()) {
            errors.add("readingAids.threatMapDefaultOn deve ser false (desligado por padrao)");
        }
        if (!r.threatMapOnlyNotActivatedEnemies()) {
            errors.add("readingAids.threatMapOnlyNotActivatedEnemies deve ser true");
        }
        if (r.threatMapPredictsMovement()) {
            errors.add("readingAids.threatMapPredictsMovement deve ser false");
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.isBlank();
    }
}
