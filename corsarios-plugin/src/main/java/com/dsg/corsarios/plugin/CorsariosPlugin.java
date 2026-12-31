package com.dsg.corsarios.plugin;

import org.pf4j.Plugin;
import org.pf4j.PluginWrapper;

/**
 * Classe principal do plugin Corsarios vs Bucaneiros (PF4J/NexusMod).
 * start() e propositalmente leve: config/layouts sao carregados sob demanda ao abrir a tela.
 */
public class CorsariosPlugin extends Plugin {

    public CorsariosPlugin(PluginWrapper wrapper) {
        super(wrapper);
    }

    @Override
    public void start() {
        // Sem recursos nativos/threads no start(): a abertura da tela carrega o PluginRuntime.
    }

    @Override
    public void stop() {
        PluginRuntime.shutdown();
    }
}
