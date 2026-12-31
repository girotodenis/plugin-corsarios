package com.dsg.corsarios.core.model;

/**
 * Estatisticas minimas da partida (hash-covered; metricas ampliadas entram nas fases seguintes).
 *
 * @param missionsSpawned total de missoes geradas
 * @param missionsCollected total de missoes coletadas
 * @param moves comandos MOVE_SHIP aceitos (tabuleiro + arena)
 * @param engagements engajamentos declarados
 * @param arenasPlayed arenas resolvidas (colheita)
 * @param shipsSunk navios afundados (ambos os lados; removidos na colheita)
 * @param damageDealt dano total aplicado ao Casco (soma de hpBefore - hpAfter em DamageApplied, ambos os lados)
 * @param rounds maior rodada de tabuleiro alcancada
 */
public record MatchStats(
        int missionsSpawned,
        int missionsCollected,
        int moves,
        int engagements,
        int arenasPlayed,
        int shipsSunk,
        int damageDealt,
        int rounds
) {

    public MatchStats {
        if (missionsSpawned < 0 || missionsCollected < 0 || moves < 0 || engagements < 0 || arenasPlayed < 0
                || shipsSunk < 0 || damageDealt < 0 || rounds < 0) {
            throw new IllegalArgumentException("estatisticas nao podem ser negativas");
        }
    }

    public static MatchStats empty() {
        return new MatchStats(0, 0, 0, 0, 0, 0, 0, 0);
    }

    public MatchStats withMissionsSpawned(int value) {
        return new MatchStats(value, missionsCollected, moves, engagements, arenasPlayed, shipsSunk, damageDealt,
                rounds);
    }

    public MatchStats withMissionsCollected(int value) {
        return new MatchStats(missionsSpawned, value, moves, engagements, arenasPlayed, shipsSunk, damageDealt,
                rounds);
    }

    public MatchStats withMoves(int value) {
        return new MatchStats(missionsSpawned, missionsCollected, value, engagements, arenasPlayed, shipsSunk,
                damageDealt, rounds);
    }

    public MatchStats withEngagements(int value) {
        return new MatchStats(missionsSpawned, missionsCollected, moves, value, arenasPlayed, shipsSunk, damageDealt,
                rounds);
    }

    public MatchStats withArenasPlayed(int value) {
        return new MatchStats(missionsSpawned, missionsCollected, moves, engagements, value, shipsSunk, damageDealt,
                rounds);
    }

    public MatchStats withShipsSunk(int value) {
        return new MatchStats(missionsSpawned, missionsCollected, moves, engagements, arenasPlayed, value,
                damageDealt, rounds);
    }

    public MatchStats withDamageDealt(int value) {
        return new MatchStats(missionsSpawned, missionsCollected, moves, engagements, arenasPlayed, shipsSunk, value,
                rounds);
    }

    public MatchStats withRounds(int value) {
        return new MatchStats(missionsSpawned, missionsCollected, moves, engagements, arenasPlayed, shipsSunk,
                damageDealt, value);
    }
}
