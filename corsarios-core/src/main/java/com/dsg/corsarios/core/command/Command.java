package com.dsg.corsarios.core.command;

/**
 * Comando de dominio (contrato §1.6). Unica porta de mutacao: {@code ActionResolver.resolve}.
 * F1-S3: BUILD_FLEET, MOVE_SHIP, END_ACTIVATION, DECLARE_ENGAGEMENT, END_TURN e CONFIRM_RESULT
 * (este ultimo apenas reservado; nao ha RESULT na F1-S3). Comandos de arena (PLACE_SHIP,
 * ROTATE_SHIP, FIRE_WEAPON, USE_SKILL) entram na F1-S4.
 */
public sealed interface Command permits BuildFleet, MoveShip, EndActivation, DeclareEngagement, EndTurn,
        ConfirmResult {
}
