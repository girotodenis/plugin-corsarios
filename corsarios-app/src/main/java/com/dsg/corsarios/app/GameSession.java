package com.dsg.corsarios.app;

import com.dsg.corsarios.core.config.ConfigLoader;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.LayoutLoader;
import com.dsg.corsarios.core.config.MapLayout;

/**
 * Sessao viva do jogo no plugin (sobrevive a troca de tela do host; guardada no PluginRuntime).
 * Na F1-S1 e minima: carrega e valida a config e o {@code layout_01} do classpath e expoe o
 * resultado; nenhuma regra de jogo ou mutacao de partida existe ainda.
 */
public final class GameSession {

    private final ConfigLoader.LoadResult configResult;
    private final LayoutLoader.LayoutLoadResult layout01Result;

    private GameSession(ConfigLoader.LoadResult configResult, LayoutLoader.LayoutLoadResult layout01Result) {
        this.configResult = configResult;
        this.layout01Result = layout01Result;
    }

    /** Carrega config + layout_01 do classpath do plugin e valida ambos (nunca lanca por config invalida). */
    public static GameSession bootstrap() {
        ConfigLoader.LoadResult cfg = ConfigLoader.loadDefault();
        LayoutLoader.LayoutLoadResult layout = cfg.ok()
                ? ConfigLoader.loadLayoutClasspath(ConfigLoader.LAYOUT_01_RESOURCE, cfg.config())
                : null;
        return new GameSession(cfg, layout);
    }

    public boolean ok() {
        return configResult.ok() && layout01Result != null && layout01Result.ok();
    }

    public GameConfig config() {
        return configResult.config();
    }

    public MapLayout layout01() {
        return layout01Result == null ? null : layout01Result.layout();
    }

    public ConfigLoader.LoadResult configResult() {
        return configResult;
    }

    public LayoutLoader.LayoutLoadResult layout01Result() {
        return layout01Result;
    }

    /** Texto curto de status para a tela placeholder. */
    public String statusSummary() {
        if (!ok()) {
            return "Configuracao invalida - a partida nao pode iniciar: " + errorSummary();
        }
        GameConfig c = config();
        return c.ships().size() + " cascos, " + c.weapons().size() + " armas, " + c.skills().size()
                + " habilidades, " + c.missions().size() + " missoes; tabuleiro "
                + c.board().size() + "x" + c.board().size() + ", arena " + c.arena().size() + "x"
                + c.arena().size() + ", " + layout01().arenaBlueprints().size() + " blueprints";
    }

    public String errorSummary() {
        StringBuilder sb = new StringBuilder();
        if (!configResult.ok()) {
            sb.append("config: ").append(configResult.validation().errorSummary());
        }
        if (layout01Result != null && !layout01Result.ok()) {
            if (sb.length() > 0) {
                sb.append(" | ");
            }
            sb.append("layout_01: ").append(layout01Result.validation().errorSummary());
        }
        return sb.toString();
    }
}
