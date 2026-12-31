package com.dsg.corsarios.core.flow;

import com.dsg.corsarios.core.config.GameConfigCodec;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.MatchStateCodec;

/**
 * Hash canonico do estado da partida (arquitetura 03 §6 / 06 §4):
 * {@code SHA-256(canonicalJson(state))} em hexadecimal (64 chars).
 *
 * <p>O JSON canonico cobre o {@link MatchState} completo (fase, rodada, jogadores, navio ativo,
 * seq de eventos, contadores de RNG, frotas, navios, tabuleiro/missoes e estatisticas) com
 * chaves de objeto ordenadas recursivamente e sem espacos (via {@link MatchStateCodec}). Dados
 * de apresentacao/UI e preferencias nao fazem parte do estado e nao afetam o hash.</p>
 */
public final class StateHash {

    private StateHash() {
    }

    /** JSON canonico (chaves em ordem alfabetica, sem espacos) do estado completo. */
    public static String canonicalJson(MatchState state) {
        if (state == null) {
            throw new IllegalArgumentException("state nulo");
        }
        return MatchStateCodec.toCanonicalJson(state);
    }

    /** SHA-256 hexadecimal (minusculo, 64 chars) do JSON canonico do estado. */
    public static String of(MatchState state) {
        return GameConfigCodec.sha256(canonicalJson(state));
    }
}
