package com.dsg.corsarios.core.config;

import com.dsg.corsarios.core.command.BuildFleet;
import com.dsg.corsarios.core.command.Command;
import com.dsg.corsarios.core.flow.ActionResolver;
import com.dsg.corsarios.core.flow.Resolution;
import com.dsg.corsarios.core.model.ArenaEdge;
import com.dsg.corsarios.core.model.ArenaShipState;
import com.dsg.corsarios.core.model.ArenaState;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.FleetValidator.ShipSelection;

import java.util.ArrayList;
import java.util.Collections;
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

    // ------------------------------------------------------------------ apoio a arena (F1-S4)

    public static List<String> openArenaCells() {
        return Collections.nCopies(12 * 12, "open");
    }

    public static List<String> arenaCellsWithIslands(Sector... islands) {
        List<String> cells = new ArrayList<>(openArenaCells());
        for (Sector s : islands) {
            cells.set(s.y() * 12 + s.x(), "island");
        }
        return List.copyOf(cells);
    }

    /** Cria o estado de arena de um navio ja existente no tabuleiro, posicionado na celula/proa. */
    public static ArenaShipState arenaShip(MatchState board, String shipId, int x, int y, Direction bow) {
        ShipState ship = board.findShip(shipId).orElseThrow();
        return ArenaShipState.fresh(shipId, ship.owner(), ship.weaponIds().size())
                .withPos(new Sector(x, y), bow);
    }

    private static List<String> deploymentOrder(List<ArenaShipState> ships, int defender) {
        List<String> def = new ArrayList<>();
        List<String> att = new ArrayList<>();
        for (ArenaShipState a : ships) {
            if (a.owner() == defender) {
                def.add(a.shipId());
            } else {
                att.add(a.shipId());
            }
        }
        List<String> order = new ArrayList<>();
        for (int i = 0; i < Math.max(def.size(), att.size()); i++) {
            if (i < def.size()) {
                order.add(def.get(i));
            }
            if (i < att.size()) {
                order.add(att.get(i));
            }
        }
        return order;
    }

    /** Estado em ARENA_TURNS (todos implantados), grade e roster informados, sem consumir RNG. */
    public static MatchState arenaTurns(MatchState board, int attacker, int defender, int activePlayer,
                                       List<ArenaShipState> arenaShips, List<String> cells) {
        List<String> order = deploymentOrder(arenaShips, defender);
        ArenaState arena = new ArenaState(12, "bp_lighthouse", new Sector(4, 4), cells, attacker, defender,
                ArenaEdge.S, order, order.size(), arenaShips, activePlayer, 1, 0);
        return board.withPhase(MatchPhase.ARENA_TURNS, board.round(), board.initiativePlayer(), activePlayer)
                .withActive(activePlayer, null)
                .withArena(arena);
    }

    public static MatchState arenaTurns(MatchState board, int attacker, int defender, int activePlayer,
                                       List<ArenaShipState> arenaShips) {
        return arenaTurns(board, attacker, defender, activePlayer, arenaShips, openArenaCells());
    }

    /** Estado em ARENA_DEPLOY (nenhum navio posicionado), grade aberta, defensor posiciona primeiro. */
    public static MatchState arenaDeploy(MatchState board, int attacker, int defender,
                                        List<ArenaShipState> unplacedShips) {
        List<String> order = deploymentOrder(unplacedShips, defender);
        ArenaState arena = new ArenaState(12, "bp_lighthouse", new Sector(4, 4), openArenaCells(), attacker,
                defender, null, order, 0, unplacedShips, defender, 1, 0);
        return board.withPhase(MatchPhase.ARENA_DEPLOY, board.round(), board.initiativePlayer(), defender)
                .withActive(defender, null)
                .withArena(arena);
    }

    /** Navio de arena ainda sem posicao (para ARENA_DEPLOY). */
    public static ArenaShipState unplacedArenaShip(MatchState board, String shipId) {
        ShipState ship = board.findShip(shipId).orElseThrow();
        return ArenaShipState.fresh(shipId, ship.owner(), ship.weaponIds().size());
    }
}
