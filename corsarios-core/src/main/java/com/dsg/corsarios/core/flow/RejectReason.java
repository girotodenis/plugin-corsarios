package com.dsg.corsarios.core.flow;

/** Codigos estaveis de rejeicao de comando (payload {@code CommandRejected.reasonCode}). */
public enum RejectReason {
    FASE_INVALIDA,
    JOGADOR_INVALIDO,
    FROTA_INVALIDA,
    FROTA_JA_DEFINIDA,
    NAVIO_INEXISTENTE,
    NAVIO_NAO_PERTENCE_AO_JOGADOR,
    NAVIO_JA_ATIVADO,
    ATIVACAO_EM_ANDAMENTO,
    MOVIMENTO_INVALIDO,
    ENGAJAMENTO_NAO_PERMITIDO,
    RESULTADO_NAO_DISPONIVEL,
    COMANDO_INVALIDO
}
