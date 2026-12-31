package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * Validacao de montagem de frota (GDD §3 / CA-F1-01 / briefing vinculante).
 *
 * <p>Regras: 1–5 navios; orcamento total &le; 100 pontos; ao menos 1 arma por navio; armas
 * &le; slots de arma; skills &le; slots de skill; armas repetidas permitidas; skills sem duplicata
 * no mesmo navio; slots vazios permitidos sem reembolso; ids inexistentes bloqueiam. Os custos,
 * PA e slots vem SEMPRE de {@link GameConfig}; as constantes desta classe sao apenas os limites
 * estruturais do briefing (nao sao tuning de casco/arma/skill).</p>
 */
public final class FleetValidator {

    /** Orcamento total da frota em pontos (BRIEFING_FONTE: 100). */
    public static final int MAX_BUDGET = 100;
    /** Minimo de navios na frota (BRIEFING_FONTE: 1). */
    public static final int MIN_SHIPS = 1;
    /** Maximo de navios na frota (BRIEFING_FONTE: 5). */
    public static final int MAX_SHIPS = 5;

    /** Escolha de um navio na montagem: casco + armas + skills (slots vazios omitidos). */
    public record ShipSelection(String shipId, List<String> weaponIds, List<String> skillIds) {
        public ShipSelection {
            weaponIds = weaponIds == null ? List.of() : List.copyOf(weaponIds);
            skillIds = skillIds == null ? List.of() : List.copyOf(skillIds);
        }
    }

    public record ShipCost(String shipId, int hullCost, int weaponsCost, int skillsCost, int total) {
    }

    public record FleetValidationResult(boolean ok, List<String> errors, int totalCost,
                                         List<ShipCost> perShip) {
        public FleetValidationResult {
            errors = List.copyOf(errors);
            perShip = List.copyOf(perShip);
        }

        public String errorSummary() {
            return String.join("; ", errors);
        }
    }

    private FleetValidator() {
    }

    public static FleetValidationResult validate(List<ShipSelection> ships, GameConfig config) {
        List<String> errors = new ArrayList<>();
        List<ShipCost> perShip = new ArrayList<>();
        if (config == null || config.ships() == null || config.weapons() == null || config.skills() == null) {
            return new FleetValidationResult(false, List.of("config invalida para validar frota"), 0, List.of());
        }
        int count = ships == null ? 0 : ships.size();
        if (count < MIN_SHIPS || count > MAX_SHIPS) {
            errors.add("frota deve ter entre " + MIN_SHIPS + " e " + MAX_SHIPS + " navios (encontrado " + count + ")");
        }
        if (ships == null) {
            return new FleetValidationResult(false, errors, 0, perShip);
        }

        int totalCost = 0;
        for (int i = 0; i < ships.size(); i++) {
            ShipSelection selection = ships.get(i);
            String prefix = "navio[" + i + "]";
            if (selection == null) {
                errors.add(prefix + ": selecao nula");
                perShip.add(new ShipCost(null, 0, 0, 0, 0));
                continue;
            }
            GameConfig.ShipSpec ship = selection.shipId() == null ? null : config.ships().get(selection.shipId());
            if (ship == null) {
                errors.add(prefix + ": casco inexistente: " + selection.shipId());
                perShip.add(new ShipCost(selection.shipId(), 0, 0, 0, 0));
                continue;
            }

            List<String> weaponIds = selection.weaponIds();
            List<String> skillIds = selection.skillIds();

            if (weaponIds.isEmpty()) {
                errors.add(prefix + " (" + selection.shipId() + "): deve ter ao menos 1 arma instalada");
            }
            if (weaponIds.size() > ship.slotsWeapons()) {
                errors.add(prefix + " (" + selection.shipId() + "): armas excedem slots ("
                        + weaponIds.size() + " > " + ship.slotsWeapons() + ")");
            }
            if (skillIds.size() > ship.slotsSkills()) {
                errors.add(prefix + " (" + selection.shipId() + "): skills excedem slots ("
                        + skillIds.size() + " > " + ship.slotsSkills() + ")");
            }

            int weaponsCost = 0;
            for (String weaponId : weaponIds) {
                GameConfig.WeaponSpec weapon = weaponId == null ? null : config.weapons().get(weaponId);
                if (weapon == null) {
                    errors.add(prefix + ": arma inexistente: " + weaponId);
                } else {
                    weaponsCost += weapon.cost();
                }
            }

            int skillsCost = 0;
            Set<String> seenSkills = new HashSet<>();
            for (String skillId : skillIds) {
                if (skillId != null && !seenSkills.add(skillId)) {
                    errors.add(prefix + ": skill duplicada no mesmo navio: " + skillId);
                }
                GameConfig.SkillSpec skill = skillId == null ? null : config.skills().get(skillId);
                if (skill == null) {
                    errors.add(prefix + ": skill inexistente: " + skillId);
                } else {
                    skillsCost += skill.cost();
                }
            }

            int shipTotal = ship.cost() + weaponsCost + skillsCost;
            perShip.add(new ShipCost(selection.shipId(), ship.cost(), weaponsCost, skillsCost, shipTotal));
            totalCost += shipTotal;
        }

        if (totalCost > MAX_BUDGET) {
            errors.add("custo total da frota excede " + MAX_BUDGET + " pontos (encontrado " + totalCost + ")");
        }
        return new FleetValidationResult(errors.isEmpty(), errors, totalCost, perShip);
    }
}
