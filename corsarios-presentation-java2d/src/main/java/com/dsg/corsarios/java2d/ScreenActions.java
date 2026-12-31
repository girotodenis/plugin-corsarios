package com.dsg.corsarios.java2d;

import com.dsg.corsarios.app.MatchController;
import com.dsg.corsarios.core.command.Command;

/**
 * Acoes que as telas pedem ao {@code GameRootPanel} (sem acoplar as telas ao controller):
 * enviar comando, iniciar partida/revanche, voltar ao menu, abrir o console de debug.
 */
public interface ScreenActions {

    MatchController controller();

    /** Enfileira no HumanInputSource e drena pelo {@code MatchController}; devolve se foi aceito. */
    boolean submit(Command command);

    void startNewMatch(long seed);

    void closeToMenu();

    void openDebugConsole();

    void closeDebugConsole();

    long seed();

    /** Texto de status atual (ultimo evento/erro) para a tela que esta em foco. */
    String currentStatus();
}
