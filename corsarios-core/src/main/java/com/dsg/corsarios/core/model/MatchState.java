package com.dsg.corsarios.core.model;

/**
 * Agregado raiz imutavel da partida (F1-S2: subconjunto minimo para determinismo/hash).
 * F1-S3+ acrescenta frotas, navios, tabuleiro e arena; os campos base aqui ja sao os do contrato
 * da arquitetura 03 e participam do {@code StateHash}.
 *
 * @param schemaVersion versao do schema de estado (hoje "1.0")
 * @param seed semente mestra do RNG contrafactual
 * @param mapId layout do tabuleiro (ex.: "layout_01")
 * @param phase fase atual da maquina de estados
 * @param round rodada (0 em FLEET_BUILD)
 * @param initiativePlayer quem inicia o tabuleiro (-1 enquanto nao sorteado)
 * @param activePlayer jogador do turno/ativacao atual (-1 quando nao ha jogador ativo)
 * @param rngCounters contadores de consumo por stream do RNG
 */
public record MatchState(
        String schemaVersion,
        long seed,
        String mapId,
        MatchPhase phase,
        int round,
        int initiativePlayer,
        int activePlayer,
        RngCounters rngCounters
) {

    public static final String SCHEMA_VERSION = "1.0";

    public MatchState {
        if (schemaVersion == null || schemaVersion.isBlank()) {
            throw new IllegalArgumentException("schemaVersion obrigatoria");
        }
        if (mapId == null || mapId.isBlank()) {
            throw new IllegalArgumentException("mapId obrigatorio");
        }
        if (phase == null) {
            throw new IllegalArgumentException("phase obrigatoria");
        }
        if (round < 0) {
            throw new IllegalArgumentException("round deve ser >= 0: " + round);
        }
        if (initiativePlayer < -1) {
            throw new IllegalArgumentException("initiativePlayer invalido: " + initiativePlayer);
        }
        if (activePlayer < -1) {
            throw new IllegalArgumentException("activePlayer invalido: " + activePlayer);
        }
        rngCounters = rngCounters == null ? RngCounters.empty() : rngCounters;
    }

    /** Estado inicial de uma partida (FLEET_BUILD, rodada 0, sem RNG consumido). */
    public static MatchState initial(long seed, String mapId) {
        return new MatchState(SCHEMA_VERSION, seed, mapId, MatchPhase.FLEET_BUILD, 0, -1, -1, RngCounters.empty());
    }

    public MatchState withRngCounters(RngCounters counters) {
        return new MatchState(schemaVersion, seed, mapId, phase, round, initiativePlayer, activePlayer, counters);
    }

    public MatchState withPhase(MatchPhase newPhase, int newRound, int newInitiativePlayer, int newActivePlayer) {
        return new MatchState(schemaVersion, seed, mapId, newPhase, newRound, newInitiativePlayer, newActivePlayer,
                rngCounters);
    }
}
