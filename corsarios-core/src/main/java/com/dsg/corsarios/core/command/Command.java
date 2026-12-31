package com.dsg.corsarios.core.command;

/**
 * Comando de dominio (contrato §1.6). Unica porta de mutacao: {@code ActionResolver.resolve}.
 * F1-S3: BUILD_FLEET, MOVE_SHIP, END_ACTIVATION, DECLARE_ENGAGEMENT, END_TURN, CONFIRM_RESULT.
 * F1-S4: PLACE_SHIP, ROTATE_SHIP, FIRE_WEAPON, USE_SKILL (subconjunto F1).
 */
public sealed interface Command permits BuildFleet, MoveShip, EndActivation, DeclareEngagement, EndTurn,
        ConfirmResult, PlaceShip, RotateShip, FireWeapon, UseSkill {
}
