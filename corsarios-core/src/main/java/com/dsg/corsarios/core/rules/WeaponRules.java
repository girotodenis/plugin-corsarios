package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.ArenaShipState;
import com.dsg.corsarios.core.model.ArenaState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Regras puras de armas da arena — subconjunto F1 (Canhao Leve direto e Morteiro em arco 3x3).
 *
 * <p>Armas de F2 (Caronada, Canhao Longo, Tiro de Corrente) continuam na config mas nao sao
 * suportadas nesta fase ({@link #isSupportedF1(String)}). Todos os numeros (PA, alcance, dano,
 * area, fatores) veem da config; o calculo de dano reutiliza {@link DamageCalculator} (F1):
 * angulo (Morteiro forca FRONTAL), Polvora se o atirador carrega o bonus, Evasao e Brace do alvo.
 * O Morteiro ignora LoS e atinge TODOS os navios vivos na area 3x3 recortada pelas bordas,
 * inclusive aliados e o proprio atirador se estiver na area (GDD §5.3).</p>
 */
public final class WeaponRules {

    /** Unicas armas implementadas na F1 (ids da config; armas de F2 sao rejeitadas no disparo). */
    public static final Set<String> F1_WEAPONS = Set.of("canhao_leve", "morteiro");

    /** Resultado do calculo de um acerto sobre um alvo (antes de aplicar ao estado). */
    public record Hit(
            String targetShipId,
            int owner,
            Sector cell,
            int finalDamage,
            int braceConsumed,
            int hpBefore,
            int hpAfter,
            boolean sunk,
            boolean evasionActive,
            DamageCalculator.Breakdown breakdown
    ) {
    }

    private WeaponRules() {
    }

    public static boolean isSupportedF1(String weaponId) {
        return weaponId != null && F1_WEAPONS.contains(weaponId);
    }

    /** Arma de arco (Morteiro): kind ARC. */
    public static boolean isArc(GameConfig.WeaponSpec weapon) {
        if (weapon == null) {
            throw new IllegalArgumentException("arma obrigatoria");
        }
        return "ARC".equals(weapon.kind());
    }

    /** A arma exige linha de visao? (config requiresLoS; Morteiro = false) */
    public static boolean requiresLineOfSight(GameConfig.WeaponSpec weapon) {
        if (weapon == null) {
            throw new IllegalArgumentException("arma obrigatoria");
        }
        return weapon.requiresLoS();
    }

    /**
     * Alvo de arma direta: navio inimigo vivo na celula {@code targetCell}. Celula vazia, com
     * navio proprio/aliado ou com navio afundado devolve vazio (direto so atira em inimigo).
     */
    public static Optional<ArenaShipState> directTarget(ArenaState arena, List<ShipState> ships,
                                                        Sector targetCell, int shooterOwner) {
        if (arena == null || ships == null || targetCell == null) {
            throw new IllegalArgumentException("arena, ships e targetCell obrigatorios");
        }
        for (ArenaShipState as : arena.ships()) {
            if (as.pos() == null || !as.pos().equals(targetCell)) {
                continue;
            }
            if (as.owner() == shooterOwner) {
                return Optional.empty();
            }
            ShipState ship = findShip(ships, as.shipId());
            if (ship != null && ship.alive()) {
                return Optional.of(as);
            }
            return Optional.empty();
        }
        return Optional.empty();
    }

    /**
     * Alvos do Morteiro: todos os navios vivos (de ambos os lados, inclusive o atirador se ali
     * estiver) cuja posicao na arena pertence a area quadrada {@code aoe x aoe} centrada em
     * {@code targetCell}, recortada pelas bordas da grade. Ordem deterministica: (y, x, shipId).
     */
    public static List<ArenaShipState> areaTargets(ArenaState arena, List<ShipState> ships,
                                                   Sector targetCell, int aoe) {
        if (arena == null || ships == null || targetCell == null) {
            throw new IllegalArgumentException("arena, ships e targetCell obrigatorios");
        }
        List<Sector> area = RangeRules.areaCells(targetCell, aoe, arena.size());
        List<ArenaShipState> out = new ArrayList<>();
        for (ArenaShipState as : arena.ships()) {
            if (as.pos() == null || !area.contains(as.pos())) {
                continue;
            }
            ShipState ship = findShip(ships, as.shipId());
            if (ship != null && ship.alive()) {
                out.add(as);
            }
        }
        out.sort(Comparator.comparingInt((ArenaShipState a) -> a.pos().y())
                .thenComparingInt(a -> a.pos().x())
                .thenComparing(ArenaShipState::shipId));
        return List.copyOf(out);
    }

    /**
     * Calcula o acerto de {@code shooter} em {@code targetArena} com a arma informada:
     * angulo via AngleRules (Morteiro forca FRONTAL), Polvora se o atirador carrega o bonus,
     * Evasao/Brace do alvo via DamageCalculator (F1: armadura 0). Nao muta estado.
     */
    public static Hit computeHit(ShipState shooter, String weaponId, GameConfig.WeaponSpec weapon,
                                 ArenaState arena, ArenaShipState targetArena, ShipState targetShip,
                                 GameConfig config) {
        if (shooter == null || weaponId == null || weapon == null || arena == null || targetArena == null
                || targetShip == null || config == null) {
            throw new IllegalArgumentException("argumentos obrigatorios para computeHit");
        }
        ArenaShipState shooterArena = arena.findShip(shooter.id())
                .orElseThrow(() -> new IllegalArgumentException("atirador fora da arena: " + shooter.id()));
        if (shooterArena.pos() == null || targetArena.pos() == null) {
            throw new IllegalArgumentException("atirador/alvo sem posicao na arena");
        }
        AngleRules.AngleClass angle = AngleRules.classify(shooterArena.pos(), targetArena.pos(), targetArena.bow(),
                config, weaponId);
        boolean powder = shooter.missionBonuses().contains(MissionRules.TYPE_POLVORA);
        DamageCalculator.DamageResult result = DamageCalculator.compute(weapon.damage(), angle, powder,
                targetArena.evasionActive(), targetArena.braceCharges(), config);
        int hpBefore = targetShip.hull();
        int hpAfter = Math.max(0, hpBefore - result.finalDamage());
        boolean sunk = hpAfter == 0;
        return new Hit(targetArena.shipId(), targetArena.owner(), targetArena.pos(), result.finalDamage(),
                result.braceConsumed(), hpBefore, hpAfter, sunk, targetArena.evasionActive(), result.breakdown());
    }

    private static ShipState findShip(List<ShipState> ships, String shipId) {
        for (ShipState ship : ships) {
            if (ship.id().equals(shipId)) {
                return ship;
            }
        }
        return null;
    }
}
