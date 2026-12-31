package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.rules.AngleRules.AngleClass;

/**
 * Formula de dano do GDD §5.4, subconjunto F1:
 * {@code max(0, floor(base * fatorAngulo * fatorPolvora) - defesa - bracePorCarga * cargasBrace)}.
 *
 * <p>Na F1 Armadura = 0 e Enseada = 1 (nao aplicaveis): a defesa vem da Evasao (+3 na config,
 * {@code skills.manobra_evasao.defense}); o fator de Polvora vem de {@code combat.powderFactor};
 * o fator de angulo vem de {@code combat.angleFrontal/Lateral/Rear}; Brace por carga vem de
 * {@code combat.bracePerCharge}. Todos os numeros sao lidos do {@link GameConfig}.</p>
 *
 * <p>Todas as cargas de Brace ativas do alvo sao consumidas no proximo ataque recebido, mesmo
 * quando o dano final e 0 ({@code braceConsumed}); a formula nunca produz dano negativo.</p>
 */
public final class DamageCalculator {

    /**
     * @param baseDamage dano-base da arma
     * @param angle arco de angulo (Morteiro deve chegar como FRONTAL via AngleRules)
     * @param powder bonus de Polvora ativo na proxima arena
     * @param evasion alvo sob Manobra de Evasao (defesa da config)
     * @param braceCharges cargas de Brace ativas no alvo (todas consumidas no ataque)
     */
    public record DamageRequest(int baseDamage, AngleClass angle, boolean powder, boolean evasion,
                                int braceCharges) {
    }

    public record Breakdown(int baseDamage, AngleClass angle, double angleFactor, boolean powder,
                            double powderFactor, boolean evasion, int defense, int braceCharges,
                            double bracePerCharge, double braceReduction, int flooredBase,
                            int finalDamage) {
    }

    public record DamageResult(int finalDamage, int braceConsumed, Breakdown breakdown) {
    }

    private DamageCalculator() {
    }

    /** Valor de defesa da Manobra de Evasao lido da config. */
    public static int evasionDefense(GameConfig config) {
        requireCombat(config);
        GameConfig.SkillSpec evasion = config.skills() == null ? null : config.skills().get("manobra_evasao");
        if (evasion == null || evasion.defense() == null || evasion.defense() < 0) {
            throw new IllegalArgumentException("skills.manobra_evasao.defense ausente na config");
        }
        return evasion.defense();
    }

    public static DamageResult compute(int baseDamage, AngleClass angle, boolean powder, boolean evasion,
                                       int braceCharges, GameConfig config) {
        return compute(new DamageRequest(baseDamage, angle, powder, evasion, braceCharges), config);
    }

    public static DamageResult compute(DamageRequest req, GameConfig config) {
        if (req == null) {
            throw new IllegalArgumentException("requisicao de dano nula");
        }
        requireCombat(config);
        if (req.angle() == null) {
            throw new IllegalArgumentException("classe de angulo obrigatoria");
        }
        if (req.baseDamage() < 0) {
            throw new IllegalArgumentException("dano base nao pode ser negativo: " + req.baseDamage());
        }
        if (req.braceCharges() < 0) {
            throw new IllegalArgumentException("cargas de Brace nao podem ser negativas: " + req.braceCharges());
        }
        GameConfig.Combat combat = config.combat();
        double angleFactor = switch (req.angle()) {
            case FRONTAL -> combat.angleFrontal();
            case LATERAL -> combat.angleLateral();
            case POPA -> combat.angleRear();
        };
        double powderFactor = req.powder() ? combat.powderFactor() : 1.0;
        int defense = req.evasion() ? evasionDefense(config) : 0;
        double braceReduction = req.braceCharges() * combat.bracePerCharge();

        double raw = req.baseDamage() * angleFactor * powderFactor;
        int floored = (int) Math.floor(raw);
        int finalDamage = (int) Math.max(0.0, floored - defense - braceReduction);

        Breakdown breakdown = new Breakdown(
                req.baseDamage(), req.angle(), angleFactor, req.powder(), powderFactor,
                req.evasion(), defense, req.braceCharges(), combat.bracePerCharge(), braceReduction,
                floored, finalDamage);
        return new DamageResult(finalDamage, req.braceCharges(), breakdown);
    }

    private static void requireCombat(GameConfig config) {
        if (config == null || config.combat() == null) {
            throw new IllegalArgumentException("config de combate ausente");
        }
    }
}
