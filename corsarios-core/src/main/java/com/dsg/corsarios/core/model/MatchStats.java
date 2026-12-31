package com.dsg.corsarios.core.model;

/** Estatisticas minimas da partida (hash-covered); metricas ampliadas entram nas fases seguintes. */
public record MatchStats(
        int missionsSpawned,
        int missionsCollected,
        int moves,
        int engagements
) {

    public MatchStats {
        if (missionsSpawned < 0 || missionsCollected < 0 || moves < 0 || engagements < 0) {
            throw new IllegalArgumentException("estatisticas nao podem ser negativas");
        }
    }

    public static MatchStats empty() {
        return new MatchStats(0, 0, 0, 0);
    }

    public MatchStats withMissionsSpawned(int value) {
        return new MatchStats(value, missionsCollected, moves, engagements);
    }

    public MatchStats withMissionsCollected(int value) {
        return new MatchStats(missionsSpawned, value, moves, engagements);
    }

    public MatchStats withMoves(int value) {
        return new MatchStats(missionsSpawned, missionsCollected, value, engagements);
    }

    public MatchStats withEngagements(int value) {
        return new MatchStats(missionsSpawned, missionsCollected, moves, value);
    }
}
