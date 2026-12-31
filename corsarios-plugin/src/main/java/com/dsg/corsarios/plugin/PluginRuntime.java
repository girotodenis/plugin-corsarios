package com.dsg.corsarios.plugin;

import com.dsg.corsarios.app.GameSession;
import com.dsg.nexusmod.osgi.PluginScope;
import com.dsg.nexusmod.osgi.PluginServices;
import com.dsg.nexusmod.osgi.PluginSession;

/**
 * Bootstrap/sessao viva do plugin NexusMod (F1-S1 minimo).
 * A {@link GameSession} fica na sessao do escopo do host ({@code services.scope().session()}) e
 * sobrevive a navegacao para fora da tela; {@code shutdown()} e chamado em {@code Plugin.stop()}.
 * Sem campos estaticos de estado e sem timers/threads/audio/nativos a liberar na F1-S1.
 */
public final class PluginRuntime {

    /** Chave da sessao no escopo do plugin. */
    public static final String SESSION_KEY = "corsarios.session";

    private PluginRuntime() {
    }

    /**
     * Devolve a sessao viva do plugin, criando-a (bootstrap de config + layout_01) na primeira
     * demanda. {@code services} pode ser null em teste/sem host: a sessao e criada sem cache.
     */
    public static GameSession session(PluginServices services) {
        PluginSession hostSession = hostSession(services);
        if (hostSession != null) {
            Object cached = hostSession.get(SESSION_KEY);
            if (cached instanceof GameSession existing) {
                return existing;
            }
        }
        GameSession session = GameSession.bootstrap();
        if (hostSession != null) {
            hostSession.put(SESSION_KEY, session);
        }
        return session;
    }

    /** Libera recursos do plugin em desativacao/remocao/hot unload. F1-S1: nada alocado. */
    public static void shutdown() {
        // F1-S1 nao aloca timers/executors/audio/nativos; o escopo e fechado pelo proprio host.
    }

    private static PluginSession hostSession(PluginServices services) {
        if (services == null) {
            return null;
        }
        try {
            PluginScope scope = services.scope();
            return scope == null ? null : scope.session();
        } catch (RuntimeException e) {
            // Host sem escopo ativo: segue sem cache de sessao.
            return null;
        }
    }
}
