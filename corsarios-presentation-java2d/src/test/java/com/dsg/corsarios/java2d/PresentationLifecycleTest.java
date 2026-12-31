package com.dsg.corsarios.java2d;

import com.dsg.corsarios.app.GameSession;
import com.dsg.corsarios.app.MatchController;
import com.dsg.corsarios.core.command.DeclareEngagement;
import com.dsg.corsarios.core.command.EndActivation;
import com.dsg.corsarios.core.command.EndTurn;
import com.dsg.corsarios.core.command.MoveShip;
import com.dsg.corsarios.core.command.PlaceShip;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.flow.Resolution;
import com.dsg.corsarios.core.flow.StateHash;
import com.dsg.corsarios.core.model.ArenaEdge;
import com.dsg.corsarios.core.model.ArenaShipState;
import com.dsg.corsarios.core.model.ArenaState;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.BoardMovementRules;
import com.dsg.corsarios.core.rules.EngagementRules;
import com.dsg.corsarios.core.rules.RangeRules;
import com.dsg.corsarios.java2d.render.Pathfinder;
import com.dsg.corsarios.java2d.screens.MenuPanel;
import com.dsg.corsarios.java2d.widgets.DebugOverlayPanel;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Ciclo de vida do host (arquitetura 02 §6 / ADR-0009): o host descarta o controller da tela ao
 * navegar e a factory cria um novo {@code CorsariosScreenController} para a mesma {@code GameSession}.
 * A partida ({@code MatchController}/{@code MatchState}) vive na sessao; um novo painel se
 * re-vincula como RenderPort e retoma a tela/fase/hash em que estava, sem reter o painel antigo.
 */
class PresentationLifecycleTest {

    private static void buildFleets(GameRootPanel root) {
        assertTrue(root.fleetBuilderPanel().addShip("escuna"));
        root.fleetBuilderPanel().setWeapon(0, 0, "canhao_leve");
        root.fleetBuilderPanel().setSkill(0, 0, "manobra_evasao");
        assertTrue(root.fleetBuilderPanel().submitCurrent());
        assertTrue(root.fleetBuilderPanel().addShip("escuna"));
        root.fleetBuilderPanel().setWeapon(0, 0, "canhao_leve");
        root.fleetBuilderPanel().setSkill(0, 0, "manobra_evasao");
        assertTrue(root.fleetBuilderPanel().submitCurrent());
        assertEquals(MatchPhase.BOARD_TURN, root.controller().state().phase());
    }

    @Test
    void disposeENovaAberturaComMesmaSessaoPreservaPartidaTelaFaseEHash() {
        GameSession session = GameSession.bootstrap();
        assertTrue(session.ok(), session::errorSummary);
        CorsariosScreenController c1 = new CorsariosScreenController(session);
        c1.onInit(null);
        GameRootPanel root1 = (GameRootPanel) c1.getPanel();
        assertTrue(root1.isAttached());
        assertTrue(session.isAttached(root1));

        root1.menuPanel().clickPlay();
        buildFleets(root1);
        assertEquals(GameRootPanel.CARD_BOARD, root1.currentCardId());
        MatchController persistent = root1.controller();
        assertSame(persistent, session.matchController());
        assertEquals(1, persistent.listenerCount());

        // Faz um movimento real no tabuleiro via painel (entra em ativacao em andamento)
        MatchState s = persistent.state();
        int active = s.activePlayer();
        ShipState ship = s.ships().stream().filter(x -> x.owner() == active).findFirst().orElseThrow();
        assertTrue(root1.boardPanel().selectShip(ship.id()));
        Sector dest = root1.boardPanel().reachable().keySet().iterator().next();
        root1.boardPanel().clickCell(dest);
        MatchState before = persistent.state();
        String hashBefore = StateHash.of(before);
        assertEquals(dest, before.findShip(ship.id()).orElseThrow().boardPos());
        assertEquals(ship.id(), before.activeShipId());

        // Host navega para fora: controller da tela e descartado (onHide/onDispose)
        c1.onHide();
        c1.onDispose();
        assertFalse(root1.isAttached());
        assertFalse(session.hasRenderPort());
        assertEquals(0, persistent.listenerCount(), "listener do painel descartado deve ser removido");
        // O estado da partida continua na sessao, sem referencia ao painel Swing
        assertEquals(hashBefore, session.matchController().stateHash());
        assertSame(persistent, session.matchController());

        // Host reabre a tela: nova factory/controller com a MESMA GameSession
        CorsariosScreenController c2 = new CorsariosScreenController(session);
        c2.onInit(null);
        GameRootPanel root2 = (GameRootPanel) c2.getPanel();
        assertNotSame(root1, root2);
        assertTrue(root2.isAttached());
        assertTrue(session.isAttached(root2));
        assertFalse(session.isAttached(root1));
        assertSame(persistent, root2.controller(), "mesmo MatchController persistente da sessao");
        assertEquals(1, persistent.listenerCount());
        // Restaura a tela/fase em que estava, a seed e o estado (hash identico)
        assertEquals(GameRootPanel.CARD_BOARD, root2.currentCardId());
        assertEquals(before.phase(), root2.controller().state().phase());
        assertEquals(hashBefore, root2.controller().stateHash());
        assertEquals(before.seed(), root2.seed());
        assertEquals(before.eventSeq(), root2.controller().state().eventSeq());
        assertTrue(root2.boardPanel().fleetText().contains(ship.name()));
        assertEquals(ship.id(), root2.boardPanel().selectedShipId());

        // Continua a partida do novo painel: encerra ativacao e turno no MESMO estado
        root2.boardPanel().pressSpace();
        assertEquals(null, root2.controller().state().activeShipId());
        assertTrue(root2.controller().state().findShip(ship.id()).orElseThrow().activatedThisTurn());
        root2.boardPanel().pressT();
        assertEquals(1 - active, root2.controller().state().activePlayer());
        assertNotEquals(hashBefore, root2.controller().stateHash());
        assertEquals(GameRootPanel.CARD_BOARD, root2.currentCardId());
        // Painel antigo continua desvinculado e nao recebe eventos
        assertFalse(root1.isAttached());
        assertTrue(session.isAttached(root2));
        assertEquals(1, persistent.listenerCount());

        c2.onHide();
        c2.onDispose();
        assertFalse(session.hasRenderPort());
        assertEquals(0, persistent.listenerCount());
        // Estado continua preservado mesmo sem nenhum painel aberto
        assertEquals(root2.controller().stateHash(), StateHash.of(session.matchController().state()));
    }

    @Test
    void reaberturaDuranteArenaPreservaFaseArenaHasESeedEPermiteContinuar() {
        GameSession session = GameSession.bootstrap();
        GameConfig config = session.config();
        CorsariosScreenController c1 = new CorsariosScreenController(session);
        c1.onInit(null);
        GameRootPanel root1 = (GameRootPanel) c1.getPanel();
        root1.startNewMatch(11L);
        buildFleets(root1);
        driveToArenaTurns(root1.controller(), config);

        MatchState before = root1.controller().state();
        assertEquals(MatchPhase.ARENA_TURNS, before.phase());
        String hashBefore = root1.controller().stateHash();
        assertEquals(GameRootPanel.CARD_ARENA, root1.currentCardId());

        c1.onHide();
        c1.onDispose();
        assertFalse(session.hasRenderPort());

        CorsariosScreenController c2 = new CorsariosScreenController(session);
        c2.onInit(null);
        GameRootPanel root2 = (GameRootPanel) c2.getPanel();
        assertEquals(GameRootPanel.CARD_ARENA, root2.currentCardId(), "reabre direto na tela da Arena");
        assertEquals(MatchPhase.ARENA_TURNS, root2.controller().state().phase());
        assertEquals(hashBefore, root2.controller().stateHash());
        assertEquals(before.arena().activePlayer(), root2.controller().state().arena().activePlayer());
        assertEquals(11L, root2.seed());

        // Continua de onde parou: seleciona o navio da vez e gira 90° (primeiro giro gratis)
        MatchState st = root2.controller().state();
        String activeShip = st.arena().ships().stream()
                .filter(a -> a.owner() == st.arena().activePlayer() && a.pos() != null)
                .map(ArenaShipState::shipId).findFirst().orElseThrow();
        Direction bowBefore = st.arena().findShip(activeShip).orElseThrow().bow();
        assertTrue(root2.arenaPanel().selectShip(activeShip));
        root2.arenaPanel().rotate(1);
        assertNotEquals(hashBefore, root2.controller().stateHash());
        assertEquals(bowBefore.rotated90(1),
                root2.controller().state().arena().findShip(activeShip).orElseThrow().bow());
        c2.onHide();
        c2.onDispose();
    }

    @Test
    void debugConsoleSoSaiQuandoAFaseMuda() {
        GameSession session = GameSession.bootstrap();
        GameRootPanel root = new GameRootPanel(session);
        root.startNewMatch(5L);
        buildFleets(root);
        assertEquals(GameRootPanel.CARD_BOARD, root.currentCardId());
        int active = root.controller().state().activePlayer();

        root.openDebugConsole();
        assertEquals(GameRootPanel.CARD_DEBUG, root.currentCardId());
        String infoBefore = root.debugConsolePanel().infoText();

        // Comando aceito que muda o estado mas NAO a fase: continua no DebugConsole atualizado
        Resolution r = root.controller().submit(new EndTurn(active));
        assertTrue(r.stateChanged(), r.events().toString());
        assertEquals(MatchPhase.BOARD_TURN, root.controller().state().phase());
        assertEquals(1 - active, root.controller().state().activePlayer());
        assertEquals(GameRootPanel.CARD_DEBUG, root.currentCardId());
        String infoAfter = root.debugConsolePanel().infoText();
        assertNotEquals(infoBefore, infoAfter, "console deve refletir o estado atualizado");
        assertTrue(infoAfter.contains("eventSeq"));
        assertEquals(1 - active, root.controller().state().activePlayer());

        // Mudanca de fase enquanto o console esta aberto: sai para a tela da nova fase
        root.controller().startMatch(99L);
        assertEquals(MatchPhase.FLEET_BUILD, root.controller().state().phase());
        assertEquals(GameRootPanel.CARD_FLEET, root.currentCardId());
        root.dispose();
    }

    @Test
    void debugOverlayConsomeDebugOverlayModelDoCore() {
        GameSession session = GameSession.bootstrap();
        GameRootPanel root = new GameRootPanel(session);
        root.startNewMatch(7L);
        buildFleets(root);
        ShipState ship = root.controller().state().ships().get(0);
        DebugOverlayPanel overlay = new DebugOverlayPanel();
        overlay.update(root.controller(), ship.id());
        String text = overlay.text();
        assertTrue(text.contains("seed 7"), text);
        assertTrue(text.contains("fase BOARD_TURN"), text);
        assertTrue(text.contains("hash "), text);
        assertTrue(text.contains("navio ativo"), text);
        assertTrue(text.contains("selecionado: " + ship.id()), text);
        root.dispose();
    }

    @Test
    void menuNaoPrometeFecharAplicativoNoModoEmbutido() {
        MenuPanel menu = new MenuPanel(null, null);
        assertTrue(menu.quitLabel().contains("NexusMod"), menu.quitLabel());
        assertNotEquals("Sair", menu.quitLabel());
        menu.clickQuit();
        assertTrue(menu.statusText().contains("NexusMod"), menu.statusText());
        assertTrue(menu.statusText().contains("partida fica guardada"), menu.statusText());
    }

    // ------------------------------------------------------------------ roteiro headless ate a arena

    private static void driveToArenaTurns(MatchController controller, GameConfig config) {
        for (int guard = 0; guard < 24; guard++) {
            MatchState s = controller.state();
            if (s.phase() == MatchPhase.ARENA_DEPLOY) {
                break;
            }
            assertEquals(MatchPhase.BOARD_TURN, s.phase(), "fase inesperada: " + s.phase());
            int active = s.activePlayer();
            ShipState own = s.ships().stream().filter(x -> x.owner() == active && x.alive())
                    .findFirst().orElseThrow();
            ShipState enemy = s.ships().stream().filter(x -> x.owner() != active && x.alive())
                    .findFirst().orElseThrow();
            if (EngagementRules.canDeclare(s, own.id(), config)) {
                Resolution r = controller.submit(new DeclareEngagement(own.id()));
                assertTrue(r.stateChanged(), r.events().toString());
                break;
            }
            if (s.activeShipId() == null) {
                GameConfig.ShipSpec spec = config.ships().get(own.classId());
                var passable = BoardMovementRules.passable(s.board().sectors(), s.board().size(), config);
                Set<Sector> occupied = new HashSet<>();
                for (ShipState other : s.ships()) {
                    if (!other.id().equals(own.id()) && other.alive() && other.boardPos() != null) {
                        occupied.add(other.boardPos());
                    }
                }
                int currentDist = RangeRules.chebyshev(own.boardPos(), enemy.boardPos());
                Sector best = null;
                int bestDist = currentDist;
                int bestCost = 0;
                for (BoardMovementRules.MovementReach reach : BoardMovementRules.reachableSectors(
                        own.boardPos(), spec, own.sail(), s.board().size(), passable)) {
                    if (occupied.contains(reach.sector())) {
                        continue;
                    }
                    int d = RangeRules.chebyshev(reach.sector(), enemy.boardPos());
                    if (d < bestDist) {
                        bestDist = d;
                        best = reach.sector();
                        bestCost = reach.cost();
                    }
                }
                if (best != null) {
                    List<Sector> path = Pathfinder.shortestPath(own.boardPos(), best, s.board().size(),
                            passable, occupied, bestCost);
                    assertNotNull(path, "caminho ate " + best);
                    Resolution r = controller.submit(new MoveShip(own.id(), path));
                    assertTrue(r.stateChanged(), r.events().toString());
                }
            }
            s = controller.state();
            if (s.activeShipId() != null) {
                Resolution r = controller.submit(new EndActivation(s.activeShipId()));
                assertTrue(r.stateChanged(), r.events().toString());
            }
            s = controller.state();
            if (s.phase() == MatchPhase.BOARD_TURN && s.activeShipId() == null) {
                Resolution r = controller.submit(new EndTurn(s.activePlayer()));
                assertTrue(r.stateChanged(), r.events().toString());
            }
        }
        assertEquals(MatchPhase.ARENA_DEPLOY, controller.state().phase(), "engajamento nao foi declarado");
        ArenaState arena = controller.state().arena();
        String defId = arena.deploymentOrder().get(0);
        assertTrue(controller.state().findShip(defId).orElseThrow().owner() == arena.defenderPlayer());
        Sector defCell = firstFreeDeployCell(controller.state(), ArenaEdge.S, config);
        Resolution r = controller.submit(new PlaceShip(defId, ArenaEdge.S, defCell, Direction.N));
        assertTrue(r.stateChanged(), r.events().toString());
        arena = controller.state().arena();
        String atkId = arena.deploymentOrder().get(arena.deploymentIndex());
        Sector atkCell = firstFreeDeployCell(controller.state(), ArenaEdge.N, config);
        r = controller.submit(new PlaceShip(atkId, ArenaEdge.N, atkCell, Direction.N));
        assertTrue(r.stateChanged(), r.events().toString());
        assertEquals(MatchPhase.ARENA_TURNS, controller.state().phase());
    }

    private static Sector firstFreeDeployCell(MatchState state, ArenaEdge edge, GameConfig config) {
        ArenaState arena = state.arena();
        for (int y = 0; y < arena.size(); y++) {
            for (int x = 0; x < arena.size(); x++) {
                Sector c = new Sector(x, y);
                if (!edge.inDeployZone(c, arena.size(), config.arena().deployRows())) {
                    continue;
                }
                if ("island".equals(arena.terrainAt(c))) {
                    continue;
                }
                boolean occupied = arena.ships().stream().anyMatch(a -> c.equals(a.pos()));
                if (!occupied) {
                    return c;
                }
            }
        }
        throw new AssertionError("sem celula livre na zona de implantacao " + edge);
    }
}
