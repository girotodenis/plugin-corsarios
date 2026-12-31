package com.dsg.corsarios.app.input;

import com.dsg.corsarios.app.ports.InputSource;
import com.dsg.corsarios.core.command.Command;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/**
 * Fila de comandos gerada pela interacao humana (mouse/teclado) na apresentacao. A UI traduz o
 * gesto em um {@link Command} tipado do nucleo (sem calcular regra); o {@code MatchController}
 * drena a fila e resolve pelo {@code ActionResolver}. Poderia ser substituida por bot/replay.
 */
public final class HumanInputSource implements InputSource {

    private final Deque<Command> queue = new ArrayDeque<>();

    public void enqueue(Command command) {
        if (command != null) {
            queue.addLast(command);
        }
    }

    @Override
    public Optional<Command> poll() {
        return Optional.ofNullable(queue.pollFirst());
    }

    public boolean hasPending() {
        return !queue.isEmpty();
    }

    public void clear() {
        queue.clear();
    }
}
