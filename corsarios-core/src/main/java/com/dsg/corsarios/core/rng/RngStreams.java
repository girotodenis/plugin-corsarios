package com.dsg.corsarios.core.rng;

/** Nomes canonicos dos streams de RNG (arquitetura 06 §3). */
public final class RngStreams {

    /** Iniciativa de tabuleiro, spawn inicial de missoes, biomas/mapa. */
    public static final String BOARD_INIT = "board_init";
    /** Tipo e posicao de novas missoes. */
    public static final String MISSION_SPAWN = "mission_spawn";
    /** Tie-breaks do bot (F2) — stream propria para nao afetar as streams do jogo. */
    public static final String BOT = "bot";

    private RngStreams() {
    }
}
