package com.dsg.corsarios.java2d;

import com.dsg.corsarios.app.GameSession;
import com.dsg.corsarios.core.command.DeclareEngagement;
import com.dsg.corsarios.core.command.EndTurn;
import com.dsg.corsarios.core.command.MoveShip;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.MapLayout;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.event.EventType;
import com.dsg.corsarios.core.flow.ActionResolver;
import com.dsg.corsarios.core.flow.Resolution;
import com.dsg.corsarios.core.flow.StateHash;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.EngagementRules;
import com.dsg.corsarios.java2d.screens.BoardPanel;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardPanelTest {

    private static GameConfig config() {
        return GameSession.bootstrap().config();
    }

    private static MapLayout layout() {
        return GameSession.bootstrap().layout01();
    }

    private static MatchState adjacentState() {
        GameConfig config = config();
        MapLayout layout = layout();
        Map<String, Sector> pos = new HashMap<>();
        pos.put("p0_escuna_1", new Sector(4, 4)); // setor do Farol (blueprint bp_lighthouse, todo mar aberto)
        pos.put("p1_escuna_1", new Sector(4, 3));
        Map<String, Direction> bows = new HashMap<>();
        bows.put("p0_escuna_1", Direction.N);
        bows.put("p1_escuna_1", Direction.S);
        return PresentationTestSupport.boardState(config, layout,
                List.of(PresentationTestSupport.escunaWar()), List.of(PresentationTestSupport.escunaWar()),
                pos, bows);
    }

    @Test
    void previaDeEngajamentoIgualAosParticipantesReaisECancelarNaoMudaEstado() {
        MatchState state = adjacentState();
        PresentationTestSupport.TestActions actions = new PresentationTestSupport.TestActions(state);
        BoardPanel panel = new BoardPanel(actions);
        actions.stateListener = st -> panel.update(st, actions.lastLog);
        actions.rejectListener = panel::showRejection;
        panel.update(state, "");

        assertTrue(panel.selectShip("p0_escuna_1"));
        // Ao selecionar navio elegivel, a previa aparece automaticamente
        assertTrue(panel.engagementOverlay().hasPreview());
        assertEquals("Você leva 1 · Inimigo leva 1", panel.engagementOverlay().countersText());
        assertTrue(panel.engagementOverlay().detailsText().contains("dist. 0"));
        assertTrue(panel.engagementOverlay().detailsText().contains("dist. 1"));
        assertTrue(panel.engageButtonEnabled());
        // Previa e consulta pura: estado/hash nao mudam
        String hashBefore = StateHash.of(state);
        EngagementRules.EngagementPreview preview = EngagementRules.preview(state, "p0_escuna_1", 0,
                actions.config);
        assertEquals(hashBefore, StateHash.of(state));
        assertEquals(preview.contactSector(), new Sector(4, 4));
        assertEquals("bp_lighthouse", preview.blueprintId());

        // Cancelar remove a previa sem alterar estado
        panel.engagementOverlay().clickCancel();
        assertFalse(panel.engagementOverlay().hasPreview());
        assertEquals("p0_escuna_1", panel.selectedShipId());
        assertEquals(hashBefore, StateHash.of(state));
        assertTrue(panel.statusText() == null || !panel.statusText().contains("engajamento")); // sem log de dominio

        // Reabrir pela acao e confirmar = participantes reais
        panel.pressE();
        assertTrue(panel.engagementOverlay().hasPreview());
        panel.engagementOverlay().clickConfirm();
        Resolution last = actions.last;
        assertNotNull(last);
        assertTrue(last.stateChanged());
        assertEquals(MatchPhase.ARENA_DEPLOY, actions.state.phase());
        DomainEvent declared = last.events().stream().filter(e -> e.type() == EventType.EngagementDeclared)
                .findFirst().orElseThrow();
        @SuppressWarnings("unchecked")
        java.util.Map<String, List<String>> realByPlayer =
                (java.util.Map<String, List<String>>) declared.get("participantsByPlayer");
        List<String> realIds = new java.util.ArrayList<>();
        realIds.addAll(realByPlayer.get("0"));
        realIds.addAll(realByPlayer.get("1"));
        List<String> previewIds = preview.allCandidates().stream().map(EngagementRules.Candidate::shipId).toList();
        assertEquals(previewIds, realIds);
        assertEquals(1, preview.countFor(0));
        assertEquals(1, preview.countFor(1));
        assertEquals("bp_lighthouse", actions.state.arena().blueprintId());
    }

    @Test
    void movimentoNoTabuleiroColetaMissaoEEncerraAtivacaoETurno() {
        GameConfig config = config();
        MapLayout layout = layout();
        MatchState base = PresentationTestSupport.boardState(config, layout,
                List.of(PresentationTestSupport.escunaWar()), List.of(PresentationTestSupport.escunaWar()),
                Map.of("p0_escuna_1", new Sector(0, 4), "p1_escuna_1", new Sector(8, 0)),
                Map.of("p0_escuna_1", Direction.N));
        // Missao de Polvora no destino do movimento de P0 (setor 1,4)
        MatchState withMission = base.withBoard(base.board().withMissions(
                List.of(new com.dsg.corsarios.core.model.MissionState("m1", "polvora", new Sector(1, 4), 1))));
        PresentationTestSupport.TestActions actions = new PresentationTestSupport.TestActions(withMission);
        BoardPanel panel = new BoardPanel(actions);
        actions.stateListener = st -> panel.update(st, actions.lastLog);
        actions.rejectListener = panel::showRejection;
        panel.update(withMission, "");

        assertTrue(panel.missionsText().contains("Pólvora"));
        assertTrue(panel.selectShip("p0_escuna_1"));
        assertTrue(panel.reachable().containsKey(new Sector(1, 4)));
        panel.clickCell(new Sector(1, 4));
        assertTrue(actions.last.stateChanged(), () -> actions.lastLog + " / " + actions.last.events());
        ShipState moved = actions.state.findShip("p0_escuna_1").orElseThrow();
        assertEquals(new Sector(1, 4), moved.boardPos());
        assertTrue(moved.movedThisActivation());
        assertEquals("p0_escuna_1", actions.state.activeShipId());
        // Coleta acontece ao ENCERRAR a ativacao (nao no movimento)
        assertTrue(actions.state.board().missionAt(new Sector(1, 4)).isPresent());

        // Mesa Aberta mostra o estado publico do navio
        String card = panel.shipStatePanel().text();
        assertTrue(card.contains("Casco: 28/28"));
        assertTrue(card.contains("Velame: 6/6"));
        assertTrue(card.contains("Proa: N"));
        assertTrue(card.contains("Canhão Leve"));
        assertTrue(card.contains("Manobra de Evasão"));

        // Encerrar ativacao coleta a missao e aplica bonus de Polvora
        panel.pressSpace();
        assertTrue(actions.last.stateChanged(), () -> actions.lastLog + " / " + actions.last.events());
        ShipState after = actions.state.findShip("p0_escuna_1").orElseThrow();
        assertTrue(after.activatedThisTurn());
        assertTrue(after.missionBonuses().contains("polvora"));
        assertNull(actions.state.activeShipId());
        assertTrue(actions.state.board().missions().isEmpty());
        assertTrue(actions.state.stats().missionsCollected() == 1);

        // Encerrar turno passa a vez
        panel.pressT();
        assertEquals(1, actions.state.activePlayer());
        assertEquals(MatchPhase.BOARD_TURN, actions.state.phase());
    }

    @Test
    void mesaAbertaNaoMostraInimigoOcultoNoTabuleiro() {
        GameConfig config = config();
        MapLayout layout = layout();
        MatchState state = PresentationTestSupport.boardState(config, layout,
                List.of(PresentationTestSupport.escunaWar()), List.of(PresentationTestSupport.escunaWar()),
                Map.of("p0_escuna_1", new Sector(0, 0), "p1_escuna_1", new Sector(8, 8)),
                Map.of("p0_escuna_1", Direction.N, "p1_escuna_1", Direction.S));
        PresentationTestSupport.TestActions actions = new PresentationTestSupport.TestActions(state);
        BoardPanel panel = new BoardPanel(actions);
        actions.stateListener = st -> panel.update(st, actions.lastLog);
        panel.update(state, "");

        // Inimigo a distancia 8 (fora da visao 3): hover/clique nao abrem Mesa Aberta com dados dele
        panel.hoverCell(new Sector(8, 8));
        assertFalse(panel.shipStatePanel().text().contains("Bucaneiros"));
        panel.clickCell(new Sector(8, 8));
        assertFalse(panel.shipStatePanel().text().contains("Bucaneiros"));
        // Navio proprio sempre visivel
        assertTrue(panel.selectShip("p0_escuna_1"));
        assertTrue(panel.shipStatePanel().text().contains("Jogador 1 · Corsários"));
        assertFalse(panel.engageButtonEnabled());
    }

    @Test
    void cliqueForaDoAlcanceMostraRejeicaoLegivelSemMutarEstado() {
        MatchState state = adjacentState();
        PresentationTestSupport.TestActions actions = new PresentationTestSupport.TestActions(state);
        BoardPanel panel = new BoardPanel(actions);
        actions.stateListener = st -> panel.update(st, actions.lastLog);
        actions.rejectListener = panel::showRejection;
        panel.update(state, "");
        assertTrue(panel.selectShip("p0_escuna_1"));
        String hash = StateHash.of(state);
        panel.clickCell(new Sector(8, 8));
        assertTrue(actions.last == null || !actions.last.stateChanged());
        assertEquals(hash, StateHash.of(state));
        assertNotNull(panel.statusText());
    }
}
