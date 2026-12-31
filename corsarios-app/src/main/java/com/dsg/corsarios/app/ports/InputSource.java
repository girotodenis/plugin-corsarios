package com.dsg.corsarios.app.ports;

import com.dsg.corsarios.core.command.Command;

import java.util.Optional;

/**
 * Porta de entrada de comandos (arquitetura 04 §2). A apresentacao enfileira intencoes ja
 * traduzidas em {@link Command}; o {@code MatchController} e o unico que as resolve no nucleo.
 * Implementacoes: humano (apresentacao), bot (F2) e replay/teste.
 */
public interface InputSource {

    /** Proximo comando pendente, ou vazio se nao houver intencao a processar. */
    Optional<Command> poll();
}
