package com.dsg.corsarios.java2d;

import com.dsg.corsarios.app.GameSession;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Fluxo completo da apresentacao Java2D headless: Menu -> Montagem (J1/J2) -> Tabuleiro -> Debug. */
class PresentationFlowTest {

    @Test
    void menuMontagemDoisJogadoresChegaAoTabuleiro() {
        GameSession session = GameSession.bootstrap();
        assertTrue(session.ok(), session::errorSummary);
        GameRootPanel root = new GameRootPanel(session);
        assertEquals(GameRootPanel.CARD_MENU, root.currentCardId());

        root.menuPanel().clickPlay();
        assertEquals(GameRootPanel.CARD_FLEET, root.currentCardId());
        assertEquals(0, root.fleetBuilderPanel().buildingPlayer());

        // Frota invalida: escuna sem arma nao confirma
        assertTrue(root.fleetBuilderPanel().addShip("escuna"));
        assertFalse(root.fleetBuilderPanel().submitCurrent());
        assertEquals(GameRootPanel.CARD_FLEET, root.currentCardId());
        assertEquals(12, root.fleetBuilderPanel().validation().totalCost());
        assertFalse(root.fleetBuilderPanel().validation().ok());

        root.fleetBuilderPanel().setWeapon(0, 0, "canhao_leve");
        root.fleetBuilderPanel().setSkill(0, 0, "manobra_evasao");
        assertEquals(20, root.fleetBuilderPanel().validation().totalCost());
        assertTrue(root.fleetBuilderPanel().submitCurrent());
        assertEquals(GameRootPanel.CARD_FLEET, root.currentCardId());
        assertEquals(1, root.fleetBuilderPanel().buildingPlayer());
        assertEquals(0, root.fleetBuilderPanel().draftCount());

        assertTrue(root.fleetBuilderPanel().addShip("escuna"));
        root.fleetBuilderPanel().setWeapon(0, 0, "canhao_leve");
        root.fleetBuilderPanel().setSkill(0, 0, "manobra_evasao");
        assertTrue(root.fleetBuilderPanel().submitCurrent());
        assertEquals(GameRootPanel.CARD_BOARD, root.currentCardId());
        MatchState state = root.controller().state();
        assertEquals(MatchPhase.BOARD_TURN, state.phase());
        assertEquals(1, state.ships().stream().filter(s -> s.owner() == 0).count());
        assertEquals(1, state.ships().stream().filter(s -> s.owner() == 1).count());

        // Tabuleiro: seleciona navio ativo, move para um destino alcancavel e encerra ativacao
        int active = state.activePlayer();
        ShipState activeShip = state.ships().stream().filter(s -> s.owner() == active).findFirst().orElseThrow();
        assertTrue(root.boardPanel().selectShip(activeShip.id()));
        assertNotNull(root.boardPanel().selectedShipId());
        assertFalse(root.boardPanel().reachable().isEmpty());
        Sector destination = root.boardPanel().reachable().keySet().iterator().next();
        root.boardPanel().clickCell(destination);
        MatchState afterMove = root.controller().state();
        assertEquals(destination, afterMove.findShip(activeShip.id()).orElseThrow().boardPos());
        assertEquals(activeShip.id(), afterMove.activeShipId());
        assertEquals(GameRootPanel.CARD_BOARD, root.currentCardId());
        assertFalse(root.boardPanel().statusText().isBlank());

        // Mesa Aberta com dados publicos do navio selecionado
        assertTrue(root.boardPanel().shipStatePanel().text().contains("Casco:"));
        assertTrue(root.boardPanel().shipStatePanel().text().contains("Proa:"));

        // Encerrar ativacao e turno
        root.boardPanel().pressSpace();
        MatchState afterEnd = root.controller().state();
        assertEquals(null, afterEnd.activeShipId());
        assertTrue(afterEnd.findShip(activeShip.id()).orElseThrow().activatedThisTurn());
        root.boardPanel().pressT();
        assertEquals(1 - active, root.controller().state().activePlayer());

        // DebugConsole: abre, mostra hash/estado e fecha sem alterar estado
        String hashBefore = root.controller().stateHash();
        root.openDebugConsole();
        assertEquals(GameRootPanel.CARD_DEBUG, root.currentCardId());
        assertTrue(root.debugConsolePanel().infoText().contains("hash:"));
        assertTrue(root.debugConsolePanel().infoText().contains("\"phase\""));
        root.closeDebugConsole();
        assertEquals(GameRootPanel.CARD_BOARD, root.currentCardId());
        assertEquals(hashBefore, root.controller().stateHash());

        // Revanche / nova partida limpa selecao e volta para a Montagem do J1
        root.startNewMatch(77L);
        assertEquals(GameRootPanel.CARD_FLEET, root.currentCardId());
        assertEquals(0, root.fleetBuilderPanel().buildingPlayer());
        assertEquals(0, root.fleetBuilderPanel().draftCount());
        assertEquals(null, root.boardPanel().selectedShipId());
        assertEquals(77L, root.controller().state().seed());
    }

    @Test
    void cicloDeVidaDoControllerDoHostEmHeadless() {
        CorsariosScreenController controller = new CorsariosScreenController(GameSession.bootstrap());
        assertNotNull(controller.getPanel());
        controller.onInit(null);
        controller.onChange(null);
        controller.onHide();
        controller.onDispose();
        assertNotNull(controller.getPanel());
    }

    @Test
    void configInvalidaMostraErroSemQuebrar() {
        GameRootPanel root = new GameRootPanel(null);
        assertFalse(root.configOk());
        assertNotNull(root.getComponents());
    }
}
