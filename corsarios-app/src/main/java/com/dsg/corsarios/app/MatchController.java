package com.dsg.corsarios.app;

import com.dsg.corsarios.app.ports.InputSource;
import com.dsg.corsarios.app.ports.RenderPort;
import com.dsg.corsarios.app.ports.StoragePort;
import com.dsg.corsarios.core.command.Command;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.MapLayout;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.flow.ActionResolver;
import com.dsg.corsarios.core.flow.Resolution;
import com.dsg.corsarios.core.flow.StateHash;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.MatchStateCodec;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Orquestrador da partida (arquitetura 04 §2): recebe comandos de um {@link InputSource} (ou de
 * uma acao direta da apresentacao), resolve pelo {@link ActionResolver} e publica estado +
 * eventos no {@link RenderPort} e em listeners sincronos. Nao contem regra de jogo: apenas
 * encaminha, guarda o snapshot atual e registra o {@link ReplayLog} deterministico.
 */
public final class MatchController {

    private final GameConfig config;
    private final MapLayout layout;
    private final InputSource input;
    private final RenderPort renderPort;
    private final StoragePort storage;
    private final ReplayLog replayLog = new ReplayLog();
    private final List<Consumer<MatchController>> listeners = new ArrayList<>();

    private MatchState state;
    private Map<String, Object> lastRejection;

    public MatchController(GameConfig config, MapLayout layout, InputSource input, RenderPort renderPort,
                           StoragePort storage) {
        this.config = Objects.requireNonNull(config, "config obrigatoria");
        this.layout = Objects.requireNonNull(layout, "layout obrigatorio");
        this.input = input;
        this.renderPort = renderPort == null ? RenderPort.NOOP : renderPort;
        this.storage = storage;
    }

    /** Cria o controller a partir da sessao valida do plugin (config + layout_01). */
    public static MatchController fromSession(GameSession session, InputSource input, RenderPort renderPort,
                                              StoragePort storage) {
        if (session == null || !session.ok()) {
            throw new IllegalStateException("sessao invalida: "
                    + (session == null ? "sessao ausente" : session.errorSummary()));
        }
        return new MatchController(session.config(), session.layout01(), input, renderPort, storage);
    }

    public GameConfig config() {
        return config;
    }

    public MapLayout layout() {
        return layout;
    }

    /** Estado atual da partida ou {@code null} antes de {@link #startMatch(long)} (tela de menu). */
    public MatchState state() {
        return state;
    }

    public boolean hasActiveMatch() {
        return state != null;
    }

    public ReplayLog replayLog() {
        return replayLog;
    }

    public Map<String, Object> lastRejection() {
        return lastRejection;
    }

    /** Inicia nova partida no layout_01 em FLEET_BUILD com a seed informada (0 = padrao 1). */
    public MatchState startMatch(long seed) {
        long effectiveSeed = seed == 0L ? 1L : seed;
        replayLog.clear();
        lastRejection = null;
        state = MatchState.initial(effectiveSeed, layout.id());
        renderPort.onStateChanged(state, List.of());
        notifyListeners();
        return state;
    }

    /** Abandona a partida atual e volta ao menu (nenhum estado de dominio e mantido). */
    public void closeMatch() {
        state = null;
        lastRejection = null;
        notifyListeners();
    }

    /**
     * Resolve um comando imediatamente (usado pela apresentacao ao traduzir o gesto do jogador).
     * Comando rejeitado nao altera o estado e nao consome RNG; a UI recebe motivo + detalhes.
     */
    public Resolution submit(Command command) {
        if (state == null) {
            throw new IllegalStateException("nenhuma partida ativa");
        }
        Resolution resolution = ActionResolver.resolve(state, command, config, layout);
        if (resolution.stateChanged()) {
            state = resolution.state();
            lastRejection = null;
            List<String> lines = replayLog.record(state, resolution.events());
            if (storage != null) {
                for (String line : lines) {
                    storage.appendMatchLog(line);
                }
            }
            renderPort.onStateChanged(state, resolution.events());
            notifyListeners();
        } else {
            DomainEvent rejected = resolution.events().isEmpty() ? null : resolution.events().get(0);
            String reasonCode = rejected == null ? "COMANDO_INVALIDO" : String.valueOf(rejected.get("reasonCode"));
            Object details = rejected == null ? Map.of() : rejected.get("details");
            @SuppressWarnings("unchecked")
            Map<String, Object> detailMap = details instanceof Map<?, ?> m
                    ? (Map<String, Object>) m : Map.of("details", String.valueOf(details));
            lastRejection = Map.of("reasonCode", reasonCode, "details", detailMap);
            renderPort.onRejected(reasonCode, detailMap);
        }
        return resolution;
    }

    /** Drena a {@link InputSource} e resolve cada comando pendente na ordem. */
    public int pumpInput() {
        if (input == null || state == null) {
            return 0;
        }
        int count = 0;
        java.util.Optional<Command> next;
        while ((next = input.poll()).isPresent()) {
            submit(next.get());
            count++;
        }
        return count;
    }

    /** Enfileira um comando no InputSource (se houver) — a apresentacao chama e depois drena. */
    public void enqueue(Command command) {
        if (input instanceof com.dsg.corsarios.app.input.HumanInputSource human) {
            human.enqueue(command);
        }
    }

    public void addListener(Consumer<MatchController> listener) {
        if (listener != null) {
            listeners.add(listener);
        }
    }

    public void removeListener(Consumer<MatchController> listener) {
        listeners.remove(listener);
    }

    /** Quantidade de listeners registrados (diagnostico/ciclo de vida: 0 apos dispose do painel). */
    public int listenerCount() {
        return listeners.size();
    }

    /** Snapshot JSON canonico do estado atual (debug console / replay), ou vazio se sem partida. */
    public String stateJson() {
        return state == null ? "" : MatchStateCodec.toJson(state);
    }

    /** Hash SHA-256 do estado atual (debug overlay), ou "-" se sem partida. */
    public String stateHash() {
        return state == null ? "-" : StateHash.of(state);
    }

    public boolean isResultPhase() {
        return state != null && state.phase() == MatchPhase.RESULT;
    }

    private void notifyListeners() {
        List<Consumer<MatchController>> copy = new ArrayList<>(listeners);
        for (Consumer<MatchController> listener : copy) {
            listener.accept(this);
        }
    }
}
