package com.dsg.corsarios.java2d.render;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.ArenaShipState;
import com.dsg.corsarios.core.model.ArenaState;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.AngleRules;
import com.dsg.corsarios.core.rules.ArenaMovementRules;
import com.dsg.corsarios.core.rules.LineOfSight;
import com.dsg.corsarios.core.rules.RangeRules;
import com.dsg.corsarios.core.rules.WeaponRules;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Pre-visualizacao de tiro da arena (F1-S6 {@code TargetPreview}): alcance, LoS, area 3x3, custo
 * em PA, angulo e dano estimado. Usa EXATAMENTE as mesmas funcoes de regra do
 * {@code ActionResolver} ({@link RangeRules}, {@link LineOfSight}, {@link WeaponRules}) — nunca
 * duplica formula — para garantir {@code previa == dano aplicado}. Consulta pura: nao muta o
 * estado nem consome RNG.
 */
public final class TargetPreview {

    /** Acerto previsto para um alvo na area (um unico alvo em arma direta). */
    public record HitPreview(String targetShipId, int owner, Sector cell, int finalDamage, int hpBefore,
                             int hpAfter, boolean sunk, boolean evasionActive, int braceConsumed,
                             String angle) {
    }

    public record Preview(boolean supported, String weaponId, int weaponSlot, int apCost, int apRemaining,
                          int range, Sector origin, Sector target, boolean arc, boolean valid,
                          String reason, boolean losRequired, boolean losBlocked,
                          List<Sector> blockingCells, List<Sector> areaCells, List<HitPreview> hits,
                          int totalDamage, int alliedDamage, int enemyDamage, String angleSummary) {
        public Preview {
            blockingCells = blockingCells == null ? List.of() : List.copyOf(blockingCells);
            areaCells = areaCells == null ? List.of() : List.copyOf(areaCells);
            hits = hits == null ? List.of() : List.copyOf(hits);
        }

        public boolean wouldSinkAny() {
            return hits.stream().anyMatch(HitPreview::sunk);
        }

        /** Ha alvo do mesmo lado do atirador na area (fogo amigo do Morteiro)? */
        public boolean hitsAlly(int shooterOwner) {
            return hits.stream().anyMatch(h -> h.owner() == shooterOwner);
        }
    }

    private TargetPreview() {
    }

    /**
     * Calcula a previa do tiro do navio {@code shooterShipId} com a arma do {@code weaponSlot}
     * visando {@code targetCell} (ou {@code null} para apenas listar o alcance). {@code valid}
     * indica que o comando {@code FIRE_WEAPON} seria aceito com este alvo.
     */
    public static Preview compute(MatchState state, String shooterShipId, int weaponSlot, Sector targetCell,
                                  GameConfig config) {
        if (state == null || state.arena() == null || config == null) {
            return invalid("", weaponSlot, 0, 0, 0, targetCell, false, "Sem arena ativa");
        }
        ArenaState arena = state.arena();
        ShipState shooter = state.findShip(shooterShipId).orElse(null);
        ArenaShipState shooterArena = arena.findShip(shooterShipId).orElse(null);
        if (shooter == null || shooterArena == null || shooterArena.pos() == null) {
            return invalid("", weaponSlot, 0, 0, 0, targetCell, false, "Navio fora da arena");
        }
        if (weaponSlot < 0 || weaponSlot >= shooter.weaponIds().size()) {
            return invalid("", weaponSlot, 0, shooterArena.apRemaining(), 0, targetCell, false, "Slot de arma inválido");
        }
        String weaponId = shooter.weaponIds().get(weaponSlot);
        GameConfig.WeaponSpec weapon = config.weapons() == null ? null : config.weapons().get(weaponId);
        if (weapon == null || !WeaponRules.isSupportedF1(weaponId)) {
            return invalid(weaponId, weaponSlot, 0, shooterArena.apRemaining(), 0, targetCell, false,
                    "Arma não suportada na Fase 1");
        }
        boolean arc = WeaponRules.isArc(weapon);
        int range = RangeRules.effectiveRange(weapon, false, config);
        boolean losRequired = !arc && WeaponRules.requiresLineOfSight(weapon);
        Sector origin = shooterArena.pos();
        int apCost = weapon.apCost();
        // A ativacao inicia automaticamente no primeiro comando do navio (ArenaMovementRules):
        // antes de iniciada, o PA disponivel e o PA_turno total, nao o campo apRemaining (zerado).
        int availableAp = shooterArena.apRemaining();
        if (state.activeShipId() == null && !shooterArena.activatedThisTurn()) {
            GameConfig.ShipSpec spec = config.ships().get(shooter.classId());
            if (spec != null) {
                availableAp = Math.max(availableAp, ArenaMovementRules.paTotal(spec, shooterArena.apBonus()));
            }
        }
        if (state.activeShipId() != null && !state.activeShipId().equals(shooterShipId)) {
            return new Preview(true, weaponId, weaponSlot, apCost, availableAp, range, origin, targetCell,
                    arc, false, "Ativação em andamento com outro navio", losRequired, false, List.of(), List.of(),
                    List.of(), 0, 0, 0, "");
        }
        if (shooter.owner() != arena.activePlayer()) {
            return new Preview(true, weaponId, weaponSlot, apCost, availableAp, range, origin, targetCell,
                    arc, false, "Não é o turno deste navio", losRequired, false, List.of(), List.of(), List.of(),
                    0, 0, 0, "");
        }
        if (shooterArena.activatedThisTurn()) {
            return new Preview(true, weaponId, weaponSlot, apCost, availableAp, range, origin, targetCell,
                    arc, false, "Navio já ativado neste turno", losRequired, false, List.of(), List.of(), List.of(),
                    0, 0, 0, "");
        }
        if (shooterArena.weaponFiredThisTurn().size() > weaponSlot && shooterArena.weaponFiredThisTurn().get(weaponSlot)) {
            return new Preview(true, weaponId, weaponSlot, apCost, availableAp, range, origin, targetCell,
                    arc, false, "Arma já disparou neste turno", losRequired, false, List.of(), List.of(), List.of(),
                    0, 0, 0, "");
        }
        if (availableAp < apCost) {
            return new Preview(true, weaponId, weaponSlot, apCost, availableAp, range, origin, targetCell,
                    arc, false, "PA insuficiente (custa " + apCost + ", restam " + availableAp + ")",
                    losRequired, false, List.of(), List.of(), List.of(), 0, 0, 0, "");
        }
        if (targetCell == null) {
            return new Preview(true, weaponId, weaponSlot, apCost, availableAp, range, origin, null,
                    arc, false, "Escolha uma célula-alvo", losRequired, false, List.of(), List.of(), List.of(),
                    0, 0, 0, "");
        }
        if (!arena.inBounds(targetCell)) {
            return new Preview(true, weaponId, weaponSlot, apCost, availableAp, range, origin, targetCell,
                    arc, false, "Célula-alvo fora da arena", losRequired, false, List.of(), List.of(), List.of(),
                    0, 0, 0, "");
        }
        if (!RangeRules.inWeaponRange(origin, targetCell, weapon, false, config)) {
            return new Preview(true, weaponId, weaponSlot, apCost, availableAp, range, origin, targetCell,
                    arc, false, "Alvo fora de alcance (" + RangeRules.chebyshev(origin, targetCell) + "/" + range + ")",
                    losRequired, false, List.of(), List.of(), List.of(), 0, 0, 0, "");
        }

        List<HitPreview> hits = new ArrayList<>();
        List<Sector> areaCells = List.of();
        List<Sector> blocking = List.of();
        boolean losBlocked = false;
        String angleSummary;
        if (arc) {
            areaCells = RangeRules.areaCells(targetCell, weapon.aoe(), arena.size());
            List<ArenaShipState> targets = WeaponRules.areaTargets(arena, state.ships(), targetCell, weapon.aoe());
            for (ArenaShipState as : targets) {
                ShipState ts = state.findShip(as.shipId()).orElse(null);
                if (ts == null) {
                    continue;
                }
                WeaponRules.Hit hit = WeaponRules.computeHit(shooter, weaponId, weapon, arena, as, ts, config);
                hits.add(new HitPreview(hit.targetShipId(), hit.owner(), hit.cell(), hit.finalDamage(), hit.hpBefore(),
                        hit.hpAfter(), hit.sunk(), hit.evasionActive(), hit.braceConsumed(), "FRONTAL (arco)"));
            }
            angleSummary = hits.isEmpty() ? "Área " + weapon.aoe() + "×" + weapon.aoe() + " — sem alvos"
                    : "Área " + weapon.aoe() + "×" + weapon.aoe() + " — " + hits.size() + " alvo(s)";
        } else {
            Optional<ArenaShipState> targetOpt = WeaponRules.directTarget(arena, state.ships(), targetCell,
                    arena.activePlayer());
            if (targetOpt.isEmpty()) {
                return new Preview(true, weaponId, weaponSlot, apCost, availableAp, range, origin,
                        targetCell, false, false, "Tiro direto exige navio inimigo vivo na célula-alvo",
                        losRequired, false, List.of(), List.of(), List.of(), 0, 0, 0, "");
            }
            ArenaShipState as = targetOpt.get();
            if (losRequired) {
                LineOfSight.Result los = LineOfSight.between(origin, targetCell, arena.size(), arena.cells(), config);
                if (!los.visible()) {
                    return new Preview(true, weaponId, weaponSlot, apCost, availableAp, range, origin,
                            targetCell, false, false, "Linha de visão bloqueada", true, true,
                            los.blockingCells(), List.of(), List.of(), 0, 0, 0, "");
                }
            }
            ShipState ts = state.findShip(as.shipId()).orElseThrow();
            AngleRules.AngleClass angle = AngleRules.classify(origin, targetCell, as.bow(), config, weaponId);
            WeaponRules.Hit hit = WeaponRules.computeHit(shooter, weaponId, weapon, arena, as, ts, config);
            hits.add(new HitPreview(hit.targetShipId(), hit.owner(), hit.cell(), hit.finalDamage(), hit.hpBefore(),
                    hit.hpAfter(), hit.sunk(), hit.evasionActive(), hit.braceConsumed(), angle.name()));
            angleSummary = angle.name();
        }
        int total = hits.stream().mapToInt(HitPreview::finalDamage).sum();
        int allied = 0;
        int enemy = 0;
        for (HitPreview h : hits) {
            if (h.owner() == shooter.owner()) {
                allied += h.finalDamage();
            } else {
                enemy += h.finalDamage();
            }
        }
        return new Preview(true, weaponId, weaponSlot, apCost, availableAp, range, origin, targetCell,
                arc, true, "", losRequired, losBlocked, blocking, areaCells, hits, total, allied, enemy,
                angleSummary);
    }

    /** Celulas-alvo (alcance) da arma selecionada — usado pelo renderer para o destaque verde. */
    public static List<Sector> rangeCells(MatchState state, String shooterShipId, int weaponSlot, GameConfig config) {
        if (state == null || state.arena() == null || config == null) {
            return List.of();
        }
        ShipState shooter = state.findShip(shooterShipId).orElse(null);
        ArenaShipState as = state.arena().findShip(shooterShipId).orElse(null);
        if (shooter == null || as == null || as.pos() == null || weaponSlot < 0
                || weaponSlot >= shooter.weaponIds().size()) {
            return List.of();
        }
        GameConfig.WeaponSpec weapon = config.weapons().get(shooter.weaponIds().get(weaponSlot));
        if (weapon == null || !WeaponRules.isSupportedF1(shooter.weaponIds().get(weaponSlot))) {
            return List.of();
        }
        return RangeRules.targetCells(as.pos(), weapon, state.arena().size(), false, config);
    }

    private static Preview invalid(String weaponId, int slot, int apCost, int apRemaining, int range, Sector target,
                                   boolean arc, String reason) {
        return new Preview(false, weaponId, slot, apCost, apRemaining, range, null, target, arc, false, reason,
                false, false, List.of(), List.of(), List.of(), 0, 0, 0, "");
    }
}
