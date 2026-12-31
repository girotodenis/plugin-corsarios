package com.dsg.corsarios.plugin;

import com.dsg.corsarios.app.GameSession;
import com.dsg.nexusmod.osgi.PluginServices;

/**
 * Encapsula o acesso ao {@link PluginServices} do host para o restante do plugin.
 * Mantem a obtencao da {@link GameSession} (via {@link PluginRuntime}) isolada da UI.
 */
public final class HostAdapter {

    private final PluginServices services;

    private HostAdapter(PluginServices services) {
        this.services = services;
    }

    public static HostAdapter of(PluginServices services) {
        return new HostAdapter(services);
    }

    public PluginServices services() {
        return services;
    }

    /** Sessao viva do plugin (config + layout_01 validados). Nunca lanca por config invalida. */
    public GameSession session() {
        return PluginRuntime.session(services);
    }
}
