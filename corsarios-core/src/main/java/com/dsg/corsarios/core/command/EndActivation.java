package com.dsg.corsarios.core.command;

/**
 * Encerra a ativacao do navio no tabuleiro: coleta a missao do setor onde o navio esta parado
 * (se houver) e marca o navio como ativado neste turno.
 */
public record EndActivation(String shipId) implements Command {

    public EndActivation {
        if (shipId == null || shipId.isBlank()) {
            throw new IllegalArgumentException("shipId obrigatorio");
        }
    }
}
