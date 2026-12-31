package com.dsg.corsarios.core.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Estado de runtime de um navio participante da arena (F1-S4). O Casco/Velame e os bonus
 * persistentes continuam no {@link ShipState} correspondente (fonte unica); aqui ficam posicao e
 * proa na arena, PA da ativacao, giro gratis, armas disparadas no turno, Evasao, Brace e flags.
 *
 * @param pos posicao na grade 12x12 (null enquanto o navio ainda nao foi implantado)
 * @param apBonus bonus de PA do turno (Naufrago no 1o turno da arena e F2; campo pronto, 0 na F1)
 * @param overload Sobrecarga de movimento (F2; 0 na F1)
 * @param weaponFiredThisTurn um flag por slot de arma instalada (1 uso por turno por arma)
 * @param evasionActive +Defesa da Manobra de Evasao ativo ate o inicio do proximo turno do dono
 * @param braceCharges cargas de Brace (expiram no inicio da proxima ativacao; consumidas todas no ataque)
 */
public record ArenaShipState(
        String shipId,
        int owner,
        Sector pos,
        Direction bow,
        int apRemaining,
        int apMoveMax,
        int movementSpent,
        int apBonus,
        int overload,
        boolean freeRotationUsed,
        List<Boolean> weaponFiredThisTurn,
        boolean evasionUsedThisTurn,
        boolean evasionActive,
        int braceCharges,
        boolean activatedThisTurn
) {

    public ArenaShipState {
        if (shipId == null || shipId.isBlank()) {
            throw new IllegalArgumentException("shipId obrigatorio");
        }
        if (owner != 0 && owner != 1) {
            throw new IllegalArgumentException("owner deve ser 0 ou 1: " + owner);
        }
        if (bow == null) {
            throw new IllegalArgumentException("proa obrigatoria");
        }
        if (apRemaining < 0 || apMoveMax < 0 || movementSpent < 0 || apBonus < 0 || overload < 0
                || braceCharges < 0) {
            throw new IllegalArgumentException("valores numericos nao podem ser negativos");
        }
        if (weaponFiredThisTurn == null) {
            weaponFiredThisTurn = List.of();
        } else {
            List<Boolean> copy = new ArrayList<>(weaponFiredThisTurn.size());
            for (Boolean fired : weaponFiredThisTurn) {
                if (fired == null) {
                    throw new IllegalArgumentException("flag de arma disparada nulo");
                }
                copy.add(fired);
            }
            weaponFiredThisTurn = List.copyOf(copy);
        }
    }

    /** Nave recem-criada na arena (antes da implantacao): sem posicao, proa default N, tudo zerado. */
    public static ArenaShipState fresh(String shipId, int owner, int weaponSlots) {
        if (weaponSlots < 0) {
            throw new IllegalArgumentException("weaponSlots nao pode ser negativo");
        }
        List<Boolean> fired = new ArrayList<>(weaponSlots);
        for (int i = 0; i < weaponSlots; i++) {
            fired.add(false);
        }
        return new ArenaShipState(shipId, owner, null, Direction.N, 0, 0, 0, 0, 0, false, fired,
                false, false, 0, false);
    }

    public ArenaShipState withPos(Sector newPos, Direction newBow) {
        return new ArenaShipState(shipId, owner, newPos, newBow == null ? bow : newBow, apRemaining, apMoveMax,
                movementSpent, apBonus, overload, freeRotationUsed, weaponFiredThisTurn, evasionUsedThisTurn,
                evasionActive, braceCharges, activatedThisTurn);
    }

    /**
     * Inicio do turno do dono: zera flags por turno (armas, Evasao usada, ativacao) e expira a
     * Evasao ativa ("ate o inicio do proximo turno do navio"). Brace NAO expira aqui (expira no
     * inicio da proxima ativacao).
     */
    public ArenaShipState withTurnStartReset() {
        List<Boolean> resetFired = new ArrayList<>(weaponFiredThisTurn.size());
        for (int i = 0; i < weaponFiredThisTurn.size(); i++) {
            resetFired.add(false);
        }
        return new ArenaShipState(shipId, owner, pos, bow, 0, 0, 0, apBonus, overload, false, resetFired,
                false, false, braceCharges, false);
    }

    /**
     * Inicio da ativacao: PA_turno = PA_Base + bonus; PA_move_max dado; zera gasto de movimento e
     * giro gratis; cargas de Brace da ativacao anterior expiram. (Armas/Evacao sao por turno.)
     */
    public ArenaShipState withActivationStart(int newApRemaining, int newApMoveMax) {
        return new ArenaShipState(shipId, owner, pos, bow, newApRemaining, newApMoveMax, 0, apBonus, overload,
                false, weaponFiredThisTurn, evasionUsedThisTurn, evasionActive, 0, activatedThisTurn);
    }

    public ArenaShipState withAp(int newApRemaining) {
        return new ArenaShipState(shipId, owner, pos, bow, newApRemaining, apMoveMax, movementSpent, apBonus,
                overload, freeRotationUsed, weaponFiredThisTurn, evasionUsedThisTurn, evasionActive,
                braceCharges, activatedThisTurn);
    }

    public ArenaShipState withMoved(Sector newPos, int paSpent) {
        return new ArenaShipState(shipId, owner, newPos, bow, apRemaining - paSpent, apMoveMax,
                movementSpent + paSpent, apBonus, overload, freeRotationUsed, weaponFiredThisTurn,
                evasionUsedThisTurn, evasionActive, braceCharges, activatedThisTurn);
    }

    public ArenaShipState withRotated(Direction newBow, int paSpent, boolean newFreeRotationUsed) {
        return new ArenaShipState(shipId, owner, pos, newBow, apRemaining - paSpent, apMoveMax, movementSpent,
                apBonus, overload, newFreeRotationUsed, weaponFiredThisTurn, evasionUsedThisTurn, evasionActive,
                braceCharges, activatedThisTurn);
    }

    public ArenaShipState withWeaponFired(int slot) {
        if (slot < 0 || slot >= weaponFiredThisTurn.size()) {
            throw new IllegalArgumentException("slot de arma invalido: " + slot);
        }
        List<Boolean> copy = new ArrayList<>(weaponFiredThisTurn);
        copy.set(slot, true);
        return new ArenaShipState(shipId, owner, pos, bow, apRemaining, apMoveMax, movementSpent, apBonus,
                overload, freeRotationUsed, List.copyOf(copy), evasionUsedThisTurn, evasionActive,
                braceCharges, activatedThisTurn);
    }

    public ArenaShipState withEvasionActivated() {
        return new ArenaShipState(shipId, owner, pos, bow, apRemaining, apMoveMax, movementSpent, apBonus,
                overload, freeRotationUsed, weaponFiredThisTurn, true, true, braceCharges, activatedThisTurn);
    }

    public ArenaShipState withBrace(int newBraceCharges) {
        if (newBraceCharges < 0) {
            throw new IllegalArgumentException("braceCharges nao pode ser negativo");
        }
        return new ArenaShipState(shipId, owner, pos, bow, apRemaining, apMoveMax, movementSpent, apBonus,
                overload, freeRotationUsed, weaponFiredThisTurn, evasionUsedThisTurn, evasionActive,
                newBraceCharges, activatedThisTurn);
    }

    /** Encerra a ativacao: PA nao gasto vira carga de Brace; PA/giro da ativacao sao zerados. */
    public ArenaShipState withEndActivation(int newBraceCharges) {
        if (newBraceCharges < 0) {
            throw new IllegalArgumentException("braceCharges nao pode ser negativo");
        }
        return new ArenaShipState(shipId, owner, pos, bow, 0, 0, 0, apBonus, overload, false,
                weaponFiredThisTurn, evasionUsedThisTurn, evasionActive, newBraceCharges, true);
    }
}
