package com.dsg.corsarios.core.model;

/** Fases da maquina de estados da partida (arquitetura 03 §3). */
public enum MatchPhase {
    FLEET_BUILD,
    BOARD_SETUP,
    BOARD_TURN,
    ARENA_DEPLOY,
    ARENA_TURNS,
    ARENA_HARVEST,
    RESULT
}
