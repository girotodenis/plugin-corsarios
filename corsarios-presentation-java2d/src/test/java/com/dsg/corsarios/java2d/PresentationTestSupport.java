package com.dsg.corsarios.java2d;

import com.dsg.corsarios.app.GameSession;
import com.dsg.corsarios.app.MatchController;
import com.dsg.corsarios.app.ports.RenderPort;
import com.dsg.corsarios.core.command.BuildFleet;
import com.dsg.corsarios.core.command.Command;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.MapLayout;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.flow.ActionResolver;
import com.dsg.corsarios.core.flow.Resolution;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.FleetValidator.ShipSelection;

import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/** Apoio aos testes headless da apresentacao (estado real montado via core; ScreenActions de teste). */
final class PresentationTestSupport {

    private PresentationTestSupport() {
    }

    static ShipSelection escuna(String weapon, String skill) {
        return new ShipSelection("escuna", List.of(weapon), skill == null ? List.of() : List.of(skill));
    }

    static ShipSelection escunaWar() {
        return new ShipSelection("escuna", List.of("canhao_leve"), List.of("manobra_evasao"));
    }

    static ShipSelection fragataMorteiro() {
        return new ShipSelection("fragata", List.of("morteiro", "canhao_leve"), List.of("manobra_evasao"));
    }

    /**
     * Cria uma partida ja no BOARD_TURN (rodada 1, J1 ativo) com frotas validas e posicoes/proas
     * definidas pelo teste. Missoes do tabuleiro sao removidas para isolar o cenario.
     */
    static MatchState boardState(GameConfig config, MapLayout layout, List<ShipSelection> p0,
                                 List<ShipSelection> p1, Map<String, Sector> positions,
                                 Map<String, Direction> bows) {
        MatchState state = MatchState.initial(1L, layout.id());
        Resolution r0 = ActionResolver.resolve(state, new BuildFleet(0, p0), config, layout);
        if (r0.rejected()) {
            throw new IllegalStateException("frota P0 invalida: " + r0.events().get(0).payload());
        }
        state = r0.state();
        Resolution r1 = ActionResolver.resolve(state, new BuildFleet(1, p1), config, layout);
        if (r1.rejected()) {
            throw new IllegalStateException("frota P1 invalida: " + r1.events().get(0).payload());
        }
        state = r1.state();
        state = state.withPhase(MatchPhase.BOARD_TURN, 1, 0, 0).withActive(0, null);
        if (state.board() != null) {
            state = state.withBoard(state.board().withMissions(List.of()));
        }
        for (ShipState ship : state.ships()) {
            Sector pos = positions.get(ship.id());
            Direction bow = bows.get(ship.id());
            if (pos != null) {
                state = state.withShip(ship.withBoardPos(pos, bow == null ? ship.bowHeading() : bow).withFlags(false, false));
            }
        }
        return state;
    }

    /** ScreenActions de teste: resolve comandos no estado local e notifica a tela pelo listener. */
    static final class TestActions implements ScreenActions {
        final GameConfig config;
        final MapLayout layout;
        final MatchController controller;
        final long seed;
        MatchState state;
        Resolution last;
        String lastLog = "";
        Consumer<MatchState> stateListener;
        Consumer<String> rejectListener;

        TestActions(MatchState initial) {
            GameSession session = GameSession.bootstrap();
            if (!session.ok()) {
                throw new IllegalStateException(session.errorSummary());
            }
            this.config = session.config();
            this.layout = session.layout01();
            this.seed = initial.seed();
            this.controller = new MatchController(config, layout, null, RenderPort.NOOP, null);
            this.controller.startMatch(seed);
            this.state = initial;
        }

        @Override
        public MatchController controller() {
            return controller;
        }

        @Override
        public boolean submit(Command command) {
            last = ActionResolver.resolve(state, command, config, layout);
            if (last.stateChanged()) {
                state = last.state();
                lastLog = last.events().isEmpty() ? ""
                        : Textos.eventoResumo(last.events().get(last.events().size() - 1), state, config);
                if (stateListener != null) {
                    stateListener.accept(state);
                }
            } else {
                DomainEvent ev = last.events().isEmpty() ? null : last.events().get(0);
                String reason = ev == null ? "COMANDO_INVALIDO" : String.valueOf(ev.get("reasonCode"));
                @SuppressWarnings("unchecked")
                Map<String, Object> details = ev != null && ev.get("details") instanceof Map<?, ?> m
                        ? (Map<String, Object>) m : Map.of();
                lastLog = Textos.motivoRejeicao(reason, details);
                if (rejectListener != null) {
                    rejectListener.accept(lastLog);
                }
            }
            return last.stateChanged();
        }

        @Override
        public void startNewMatch(long newSeed) {
            state = MatchState.initial(newSeed, layout.id());
        }

        @Override
        public void closeToMenu() {
        }

        @Override
        public void openDebugConsole() {
        }

        @Override
        public void closeDebugConsole() {
        }

        @Override
        public long seed() {
            return seed;
        }

        @Override
        public String currentStatus() {
            return lastLog;
        }
    }
}
