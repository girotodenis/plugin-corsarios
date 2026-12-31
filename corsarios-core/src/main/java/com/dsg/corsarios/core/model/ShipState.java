package com.dsg.corsarios.core.model;

import java.util.List;
import java.util.TreeSet;

/**
 * Estado minimo de uma embarcacao na F1-S3 (tabuleiro).
 * Campos de arena (PA, giro gratis, Brace, Evasao, Sobrecarga, armas disparadas) entram na F1-S4.
 *
 * @param missionBonuses tipos de missao carregados pelo navio (conjunto ordenado, max. 1 por tipo;
 *                       um novo bonus do mesmo tipo substitui o anterior)
 * @param activatedThisTurn se o navio ja foi ativado no turno de tabuleiro do dono
 * @param movedThisActivation se o navio ja usou o movimento desta ativacao
 */
public record ShipState(
        String id,
        int owner,
        String classId,
        String name,
        int hull,
        int hullMax,
        int sail,
        int sailMax,
        List<String> weaponIds,
        List<String> skillIds,
        Direction bowHeading,
        Sector boardPos,
        List<String> missionBonuses,
        boolean activatedThisTurn,
        boolean movedThisActivation,
        boolean sunk
) {

    public ShipState {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id de navio obrigatorio");
        }
        if (owner != 0 && owner != 1) {
            throw new IllegalArgumentException("owner deve ser 0 ou 1: " + owner);
        }
        if (classId == null || classId.isBlank()) {
            throw new IllegalArgumentException("classId obrigatorio");
        }
        if (name == null) {
            throw new IllegalArgumentException("name obrigatorio");
        }
        if (hullMax <= 0 || hull < 0 || hull > hullMax) {
            throw new IllegalArgumentException("Casco invalido: " + hull + "/" + hullMax);
        }
        if (sailMax < 0 || sail < 0 || sail > sailMax) {
            throw new IllegalArgumentException("Velame invalido: " + sail + "/" + sailMax);
        }
        weaponIds = weaponIds == null ? List.of() : List.copyOf(weaponIds);
        skillIds = skillIds == null ? List.of() : List.copyOf(skillIds);
        if (bowHeading == null) {
            throw new IllegalArgumentException("proa (bowHeading) obrigatoria");
        }
        missionBonuses = normalizeBonuses(missionBonuses);
    }

    private static List<String> normalizeBonuses(List<String> bonuses) {
        TreeSet<String> sorted = new TreeSet<>();
        if (bonuses != null) {
            for (String bonus : bonuses) {
                if (bonus == null || bonus.isBlank()) {
                    throw new IllegalArgumentException("tipo de bonus de missao invalido");
                }
                sorted.add(bonus);
            }
        }
        return List.copyOf(sorted);
    }

    public boolean alive() {
        return !sunk;
    }

    public ShipState withBoardPos(Sector pos, Direction bow) {
        return new ShipState(id, owner, classId, name, hull, hullMax, sail, sailMax, weaponIds, skillIds,
                bow == null ? bowHeading : bow, pos, missionBonuses, activatedThisTurn, movedThisActivation, sunk);
    }

    public ShipState withFlags(boolean activated, boolean moved) {
        return new ShipState(id, owner, classId, name, hull, hullMax, sail, sailMax, weaponIds, skillIds,
                bowHeading, boardPos, missionBonuses, activated, moved, sunk);
    }

    public ShipState withMoved(boolean moved) {
        return withFlags(activatedThisTurn, moved);
    }

    public ShipState withSail(int newSail) {
        return new ShipState(id, owner, classId, name, hull, hullMax, newSail, sailMax, weaponIds, skillIds,
                bowHeading, boardPos, missionBonuses, activatedThisTurn, movedThisActivation, sunk);
    }

    public ShipState withHull(int newHull) {
        return new ShipState(id, owner, classId, name, newHull, hullMax, sail, sailMax, weaponIds, skillIds,
                bowHeading, boardPos, missionBonuses, activatedThisTurn, movedThisActivation, sunk);
    }

    public ShipState withSunk(boolean newSunk) {
        return new ShipState(id, owner, classId, name, hull, hullMax, sail, sailMax, weaponIds, skillIds,
                bowHeading, newSunk ? null : boardPos, missionBonuses, activatedThisTurn, movedThisActivation, newSunk);
    }

    /**
     * Copia o navio com a lista de bonus de missao informada (normalizada em ordem canonica).
     * Aplica um bonus de missao: max. 1 por tipo; um novo bonus do mesmo tipo substitui o anterior
     * (conjunto, sem acumular). Retorna o novo estado do navio.
     */
    public ShipState withMissionBonuses(List<String> bonuses) {
        return new ShipState(id, owner, classId, name, hull, hullMax, sail, sailMax, weaponIds, skillIds,
                bowHeading, boardPos, normalizeBonuses(bonuses), activatedThisTurn, movedThisActivation, sunk);
    }

    public ShipState addMissionBonus(String missionType) {
        if (missionType == null || missionType.isBlank()) {
            throw new IllegalArgumentException("tipo de missao obrigatorio");
        }
        TreeSet<String> bonuses = new TreeSet<>(missionBonuses);
        bonuses.add(missionType);
        return new ShipState(id, owner, classId, name, hull, hullMax, sail, sailMax, weaponIds, skillIds,
                bowHeading, boardPos, List.copyOf(bonuses), activatedThisTurn, movedThisActivation, sunk);
    }
}
