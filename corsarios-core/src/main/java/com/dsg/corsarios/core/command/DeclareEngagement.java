package com.dsg.corsarios.core.command;

/**
 * Declara engajamento com o navio ativo (exige inimigo a <= engagementDeclareRadius setores).
 * F1-S3: valida e registra a declaracao (sem abrir arena; a transicao a ARENA_DEPLOY e F1-S4).
 */
public record DeclareEngagement(String shipId) implements Command {

    public DeclareEngagement {
        if (shipId == null || shipId.isBlank()) {
            throw new IllegalArgumentException("shipId obrigatorio");
        }
    }
}
