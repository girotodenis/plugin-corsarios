package com.dsg.corsarios.app;

import com.dsg.corsarios.app.input.HumanInputSource;
import com.dsg.corsarios.app.ports.RenderPort;
import com.dsg.corsarios.app.ports.SwitchableRenderPort;
import com.dsg.corsarios.core.config.ConfigLoader;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.LayoutLoader;
import com.dsg.corsarios.core.config.MapLayout;

/**
 * Sessao viva do jogo no plugin (sobrevive a navegacao para fora da tela; guardada no
 * {@code PluginRuntime}/escopo do host). Na F1-S6, alem de config + {@code layout_01} validados,
 * a sessao e a DONA do {@link MatchController} e do {@link HumanInputSource} da partida em
 * andamento: o host pode descartar o {@code CorsariosScreenController}/painel Swing ao navegar e
 * criar um novo controller depois; o novo painel apenas se registra como {@link RenderPort} ativo
 * (via {@link #attachRenderPort(RenderPort)}) e reexibe o mesmo estado/fase. Nenhuma referencia a
 * Swing/JPanel/host e mantida aqui; apenas estado/aplicacao pura.
 */
public final class GameSession {

    private final ConfigLoader.LoadResult configResult;
    private final LayoutLoader.LayoutLoadResult layout01Result;
    private final HumanInputSource input = new HumanInputSource();
    private final SwitchableRenderPort renderPort = new SwitchableRenderPort();
    private MatchController controller;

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

    /**
     * Fila de entrada humana da sessao (mesma usada pelo controller persistente). A apresentacao
     * enfileira comandos aqui e drena via {@link MatchController#pumpInput()}.
     */
    public HumanInputSource input() {
        return input;
    }

    /**
     * Controller unico e persistente da sessao (criado sob demanda). O {@code RenderPort} dele e o
     * {@link SwitchableRenderPort} interno: a apresentacao ativa se registra com
     * {@link #attachRenderPort(RenderPort)} e o painel descartado se desregistra com
     * {@link #detachRenderPort(RenderPort)}. Sessao invalida (config/layout) lanca excecao clara.
     */
    public synchronized MatchController matchController() {
        if (!ok()) {
            throw new IllegalStateException("Sessao invalida - nao ha partida: " + errorSummary());
        }
        if (controller == null) {
            controller = new MatchController(config(), layout01(), input, renderPort, null);
        }
        return controller;
    }

    /** Registra a porta de saida da apresentacao ativa (substitui a anterior, se houver). */
    public synchronized void attachRenderPort(RenderPort port) {
        renderPort.attach(port);
    }

    /** Remove a porta de saida informada (somente se ainda for a ativa). */
    public synchronized void detachRenderPort(RenderPort port) {
        renderPort.detach(port);
    }

    public synchronized boolean hasRenderPort() {
        return renderPort.hasDelegate();
    }

    /** true se a porta informada e atualmente a porta de saida ativa da sessao. */
    public synchronized boolean isAttached(RenderPort port) {
        return port != null && renderPort.delegate() == port;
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
