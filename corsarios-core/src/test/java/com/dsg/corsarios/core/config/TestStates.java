package com.dsg.corsarios.core.config;

import com.dsg.corsarios.core.command.BuildFleet;
import com.dsg.corsarios.core.command.Command;
import com.dsg.corsarios.core.flow.ActionResolver;
import com.dsg.corsarios.core.flow.Resolution;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.rules.FleetValidator.ShipSelection;

import java.util.List;

/** Apoio a testes de fluxo/tabuleiro: carrega config + layout_01 e aplica comandos em sequencia. */
public final class TestStates {

    public static final GameConfig CONFIG = TestConfigs.load();
    public static final MapLayout LAYOUT_01 = ConfigLoader
            .loadLayoutClasspath(ConfigLoader.LAYOUT_01_RESOURCE, CONFIG).layout();

    private TestStates() {
    }

    public static ShipSelection escuna() {
        return new ShipSelection("escuna", List.of("canhao_leve"), List.of("manobra_evasao"));
    }

    public static ShipSelection escuna(List<String> weapons, List<String> skills) {
        return new ShipSelection("escuna", weapons, skills);
    }

    public static Resolution resolve(MatchState state, Command command) {
        return ActionResolver.resolve(state, command, CONFIG, LAYOUT_01);
    }

    /** Exige que o comando seja aceito; devolve o novo estado. */
    public static Resolution apply(MatchState state, Command command) {
        Resolution r = resolve(state, command);
        if (r.rejected()) {
            throw new IllegalStateException("comando rejeitado: " + r.events().getFirst().payload());
        }
        return r;
    }

    /** Aplica comandos em sequencia, exigindo que todos sejam aceitos. */
    public static MatchState mustResolve(MatchState state, Command... commands) {
        MatchState current = state;
        for (Command c : commands) {
            current = apply(current, c).state();
        }
        return current;
    }

    /** Cria estado em BOARD_TURN com as frotas validadas de P0 e P1 (P0 monta primeiro). */
    public static MatchState startBoard(long seed, List<ShipSelection> fleetP0, List<ShipSelection> fleetP1) {
        MatchState s = MatchState.initial(seed, "layout_01");
        s = apply(s, new BuildFleet(0, fleetP0)).state();
        s = apply(s, new BuildFleet(1, fleetP1)).state();
        return s;
    }

    public static MatchState board1v1(long seed) {
        return startBoard(seed, List.of(escuna()), List.of(escuna()));
    }
}
