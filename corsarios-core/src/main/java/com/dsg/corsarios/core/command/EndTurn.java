package com.dsg.corsarios.core.command;

/** Encerra o turno completo do jogador ativo (deve ser o dono do turno e nao haver ativacao aberta). */
public record EndTurn(int player) implements Command {
}
