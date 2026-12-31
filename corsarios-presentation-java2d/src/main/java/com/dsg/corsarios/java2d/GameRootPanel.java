package com.dsg.corsarios.java2d;

import com.dsg.corsarios.app.GameSession;
import com.dsg.corsarios.app.MatchController;
import com.dsg.corsarios.app.ports.RenderPort;
import com.dsg.corsarios.core.command.Command;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.java2d.screens.ArenaPanel;
import com.dsg.corsarios.java2d.screens.BoardPanel;
import com.dsg.corsarios.java2d.screens.DebugConsolePanel;
import com.dsg.corsarios.java2d.screens.FleetBuilderPanel;
import com.dsg.corsarios.java2d.screens.MenuPanel;
import com.dsg.corsarios.java2d.screens.ResultPanel;
import com.dsg.corsarios.java2d.theme.ThemeTokens;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * Raiz da apresentacao Java2D (F1-S6): um unico painel central do host com {@code CardLayout}
 * para as 5 telas greybox (Menu, Montagem, Tabuleiro, Arena, Resultado) + DebugConsole. Faz a
 * ponte com o {@link MatchController} (RenderPort/ScreenActions) e guarda apenas estado efemero
 * de navegacao. Nao contem regra de jogo.
 */
public final class GameRootPanel extends JPanel implements RenderPort, ScreenActions {

    public static final String CARD_MENU = "menu";
    public static final String CARD_FLEET = "fleet";
    public static final String CARD_BOARD = "board";
    public static final String CARD_ARENA = "arena";
    public static final String CARD_RESULT = "result";
    public static final String CARD_DEBUG = "debug";

    private final GameSession session;
    private final CardLayout cards = new CardLayout();
    private final JPanel deck = new JPanel(cards);
    private MatchController controller;
    private Consumer<MatchController> controllerListener;
    private MenuPanel menuPanel;
    private FleetBuilderPanel fleetBuilderPanel;
    private BoardPanel boardPanel;
    private ArenaPanel arenaPanel;
    private ResultPanel resultPanel;
    private DebugConsolePanel debugConsolePanel;

    private long seed = 20261231L;
    private String currentCard = CARD_MENU;
    private String previousCard = CARD_MENU;
    private String currentStatus = "";
    private MatchPhase debugPhase;

    public GameRootPanel(GameSession session) {
        super(new BorderLayout());
        this.session = session;
        setBackground(ThemeTokens.SEA_DEEP);
        setPreferredSize(new Dimension(1280, 800));
        setMinimumSize(new Dimension(960, 640));

        if (session == null || !session.ok()) {
            add(buildErrorPanel(session), BorderLayout.CENTER);
            return;
        }
        // Controller persistente da sessao (GameSession): sobrevive ao dispose deste painel
        // quando o host navega para fora e volta a abrir a tela (novo GameRootPanel na mesma sessao).
        this.controller = session.matchController();
        this.controllerListener = c -> {
            if (!c.hasActiveMatch()) {
                showCard(CARD_MENU);
                menuPanel.setSeed(seed);
                menuPanel.setStatus("");
            }
        };
        controller.addListener(controllerListener);

        menuPanel = new MenuPanel(this::onPlay, this::onQuit);
        fleetBuilderPanel = new FleetBuilderPanel(this);
        boardPanel = new BoardPanel(this);
        arenaPanel = new ArenaPanel(this);
        resultPanel = new ResultPanel(this);
        debugConsolePanel = new DebugConsolePanel(this, this::closeDebugConsole);

        deck.add(menuPanel, CARD_MENU);
        deck.add(fleetBuilderPanel, CARD_FLEET);
        deck.add(boardPanel, CARD_BOARD);
        deck.add(arenaPanel, CARD_ARENA);
        deck.add(resultPanel, CARD_RESULT);
        deck.add(debugConsolePanel, CARD_DEBUG);
        add(deck, BorderLayout.CENTER);

        // Re-vincula a saida (RenderPort) deste painel ao controller persistente da sessao.
        session.attachRenderPort(this);
        menuPanel.setSeed(seed);
        if (controller.hasActiveMatch()) {
            // Reabertura da tela com partida em andamento: restaura seed, tela e fase do estado atual.
            seed = controller.state().seed();
            menuPanel.setSeed(seed);
            currentStatus = "";
            route(controller.state());
        } else {
            showCard(CARD_MENU);
        }
    }

    private JPanel buildErrorPanel(GameSession s) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(ThemeTokens.SEA_DEEP);
        panel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        JLabel label = new JLabel("<html><div style='text-align:center'><b>Configuração inválida — a partida não pode iniciar</b><br><br>"
                + escape(s == null ? "sessão ausente" : s.errorSummary()) + "</div></html>", SwingConstants.CENTER);
        label.setForeground(ThemeTokens.DAMAGE);
        label.setFont(ThemeTokens.sans(14, Font.PLAIN));
        panel.add(label, BorderLayout.CENTER);
        return panel;
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void showCard(String card) {
        currentCard = card;
        cards.show(deck, card);
    }

    private void onPlay() {
        startNewMatch(seed);
    }

    private void onQuit() {
        // Embutido no host: nao ha janela propria para fechar; o MenuPanel orienta o jogador.
    }

    /** Reavalia a tela atual (chamado em @OnInit/@OnChange do controller do host). */
    public void refresh() {
        if (controller == null) {
            return;
        }
        if (!controller.hasActiveMatch()) {
            showCard(CARD_MENU);
            menuPanel.setSeed(seed);
            return;
        }
        if (CARD_DEBUG.equals(currentCard)) {
            debugConsolePanel.refresh();
            return;
        }
        route(controller.state());
    }

    private void route(MatchState state) {
        if (state == null) {
            showCard(CARD_MENU);
            return;
        }
        MatchPhase phase = state.phase();
        if (phase == MatchPhase.FLEET_BUILD) {
            fleetBuilderPanel.update(state, currentStatus);
            showCard(CARD_FLEET);
        } else if (phase == MatchPhase.BOARD_SETUP || phase == MatchPhase.BOARD_TURN) {
            boardPanel.update(state, currentStatus);
            showCard(CARD_BOARD);
        } else if (phase == MatchPhase.ARENA_DEPLOY || phase == MatchPhase.ARENA_TURNS
                || phase == MatchPhase.ARENA_HARVEST) {
            arenaPanel.update(state, currentStatus);
            showCard(CARD_ARENA);
        } else if (phase == MatchPhase.RESULT) {
            resultPanel.update(state, currentStatus);
            showCard(CARD_RESULT);
        }
    }

    // ------------------------------------------------------------------ RenderPort

    @Override
    public void onStateChanged(MatchState state, List<DomainEvent> events) {
        String configLog = "";
        if (events != null && !events.isEmpty()) {
            DomainEvent last = events.get(events.size() - 1);
            configLog = Textos.eventoResumo(last, state, controller.config());
        }
        currentStatus = configLog;
        if (CARD_DEBUG.equals(currentCard)) {
            // So sai do console se a FASE mudar; na mesma fase apenas atualiza o texto de debug.
            MatchPhase phase = state == null ? null : state.phase();
            if (phase != debugPhase) {
                route(state);
            } else {
                debugConsolePanel.refresh();
            }
            return;
        }
        route(state);
    }

    @Override
    public void onRejected(String reasonCode, Map<String, Object> details) {
        String message = Textos.motivoRejeicao(reasonCode, details);
        currentStatus = message;
        switch (currentCard) {
            case CARD_FLEET -> fleetBuilderPanel.showRejection(message);
            case CARD_BOARD -> boardPanel.showRejection(message);
            case CARD_ARENA -> arenaPanel.showRejection(message);
            case CARD_MENU -> menuPanel.setStatus(message);
            default -> {
            }
        }
    }

    // ------------------------------------------------------------------ ScreenActions

    @Override
    public MatchController controller() {
        return controller;
    }

    @Override
    public boolean submit(Command command) {
        if (controller == null || !controller.hasActiveMatch()) {
            return false;
        }
        session.input().enqueue(command);
        controller.pumpInput();
        return controller.lastRejection() == null;
    }

    @Override
    public void startNewMatch(long newSeed) {
        if (controller == null) {
            return;
        }
        this.seed = newSeed == 0L ? 1L : newSeed;
        currentStatus = "";
        menuPanel.setSeed(this.seed);
        if (CARD_DEBUG.equals(currentCard)) {
            showCard(previousCard);
        }
        controller.startMatch(this.seed);
    }

    @Override
    public void closeToMenu() {
        if (controller == null) {
            return;
        }
        currentStatus = "";
        controller.closeMatch();
    }

    @Override
    public void openDebugConsole() {
        if (controller == null) {
            return;
        }
        previousCard = currentCard;
        MatchState st = controller.state();
        debugPhase = st == null ? null : st.phase();
        debugConsolePanel.refresh();
        showCard(CARD_DEBUG);
    }

    @Override
    public void closeDebugConsole() {
        showCard(previousCard);
        if (controller != null && controller.hasActiveMatch()) {
            route(controller.state());
        }
    }

    @Override
    public long seed() {
        return seed;
    }

    @Override
    public String currentStatus() {
        return currentStatus;
    }

    /**
     * Desvincula este painel do controller persistente da sessao (host descartou o controller da
     * tela): remove o listener e a porta de saida. O {@code MatchState}/partida continuam em
     * {@link GameSession}; um novo {@code GameRootPanel} na mesma sessao retoma a tela/fase atual.
     * Nao mantem referencia a este painel Swing no controller/sessao apos o dispose.
     */
    public void dispose() {
        if (controller != null && controllerListener != null) {
            controller.removeListener(controllerListener);
        }
        if (session != null) {
            session.detachRenderPort(this);
        }
    }

    /** true se este painel ainda esta registrado como porta de saida ativa da sessao. */
    public boolean isAttached() {
        return session != null && session.isAttached(this);
    }

    // ------------------------------------------------------------------ Acessores de teste/smoke

    public String currentCardId() {
        return currentCard;
    }

    public MenuPanel menuPanel() {
        return menuPanel;
    }

    public FleetBuilderPanel fleetBuilderPanel() {
        return fleetBuilderPanel;
    }

    public BoardPanel boardPanel() {
        return boardPanel;
    }

    public ArenaPanel arenaPanel() {
        return arenaPanel;
    }

    public ResultPanel resultPanel() {
        return resultPanel;
    }

    public DebugConsolePanel debugConsolePanel() {
        return debugConsolePanel;
    }

    public boolean configOk() {
        return controller != null;
    }
}
