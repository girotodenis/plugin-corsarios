package com.dsg.corsarios.core.config;

/** Carrega a config real versionada do classpath para os testes de config/layout. */
public final class TestConfigs {

    private TestConfigs() {
    }

    public static String json() {
        try (java.io.InputStream in = TestConfigs.class.getClassLoader().getResourceAsStream("game_config.json")) {
            if (in == null) {
                throw new IllegalStateException("game_config.json nao encontrado no classpath");
            }
            return new String(in.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        } catch (java.io.IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public static GameConfig load() {
        ConfigLoader.LoadResult r = ConfigLoader.loadDefault();
        if (!r.ok()) {
            throw new IllegalStateException("config invalida: " + r.validation().errorSummary());
        }
        return r.config();
    }

    /** Copia a config trocando os fatores de combate (para provar que as regras leem a config). */
    public static GameConfig withCombat(GameConfig c, double bracePerCharge, double powderFactor,
                                        double angleFrontal, double angleLateral, double angleRear) {
        GameConfig.Combat combat = new GameConfig.Combat(bracePerCharge, powderFactor, c.combat().coveFactor(),
                angleFrontal, angleLateral, angleRear);
        return new GameConfig(c.schemaVersion(), c.gddVersion(), c.board(), c.arena(), c.storm(), combat,
                c.ships(), c.weapons(), c.skills(), c.missions(), c.lighthouse(), c.terrain(), c.fire(),
                c.smoke(), c.readingAids());
    }

    /** Copia a config trocando os raios do tabuleiro (visao, declaracao e puxada de engajamento). */
    public static GameConfig withBoardRadii(GameConfig c, int visionRadius, int declareRadius, int pullRadius) {
        GameConfig.Board b = c.board();
        GameConfig.Board board = new GameConfig.Board(b.size(), visionRadius, b.fogVisionRadius(),
                b.missionInitial(), b.missionMax(), declareRadius, pullRadius);
        return new GameConfig(c.schemaVersion(), c.gddVersion(), board, c.arena(), c.storm(), c.combat(),
                c.ships(), c.weapons(), c.skills(), c.missions(), c.lighthouse(), c.terrain(), c.fire(),
                c.smoke(), c.readingAids());
    }

    /** Copia a config trocando a defesa da Manobra de Evasao. */
    public static GameConfig withEvasionDefense(GameConfig c, int defense) {
        java.util.Map<String, GameConfig.SkillSpec> skills = new java.util.LinkedHashMap<>(c.skills());
        GameConfig.SkillSpec old = skills.get("manobra_evasao");
        skills.put("manobra_evasao", new GameConfig.SkillSpec(old.name(), old.cost(), old.apCost(), old.type(),
                old.armor(), old.boardMoveBonus(), old.heal(), old.usesPerArena(), old.resetOnNewArena(),
                defense, old.usesPerTurn(), old.range(), old.aoe(), old.durationTurns(),
                old.maxActivePerShip(), old.blocksOnly(), old.untilStartOfNextTurn()));
        return new GameConfig(c.schemaVersion(), c.gddVersion(), c.board(), c.arena(), c.storm(), c.combat(),
                c.ships(), c.weapons(), skills, c.missions(), c.lighthouse(), c.terrain(), c.fire(),
                c.smoke(), c.readingAids());
    }
}
