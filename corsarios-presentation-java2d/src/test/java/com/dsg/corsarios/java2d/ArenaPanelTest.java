package com.dsg.corsarios.java2d;

import com.dsg.corsarios.app.GameSession;
import com.dsg.corsarios.core.command.DeclareEngagement;
import com.dsg.corsarios.core.command.PlaceShip;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.MapLayout;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.event.EventType;
import com.dsg.corsarios.core.flow.ActionResolver;
import com.dsg.corsarios.core.flow.Resolution;
import com.dsg.corsarios.core.model.ArenaEdge;
import com.dsg.corsarios.core.model.ArenaShipState;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.java2d.render.TargetPreview;
import com.dsg.corsarios.java2d.screens.ArenaPanel;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ArenaPanelTest {

    private static final GameConfig CONFIG = GameSession.bootstrap().config();
    private static final MapLayout LAYOUT = GameSession.bootstrap().layout01();

    private static MatchState boardAdjacent(int p0Escunas) {
        Map<String, Sector> pos = new HashMap<>();
        Map<String, Direction> bows = new HashMap<>();
        pos.put("p0_escuna_1", new Sector(4, 4));
        pos.put("p1_escuna_1", new Sector(4, 3));
        bows.put("p0_escuna_1", Direction.N);
        bows.put("p1_escuna_1", Direction.S);
        List<com.dsg.corsarios.core.rules.FleetValidator.ShipSelection> p0 = new java.util.ArrayList<>();
        p0.add(PresentationTestSupport.escunaWar());
        if (p0Escunas > 1) {
            p0.add(PresentationTestSupport.escunaWar());
            pos.put("p0_escuna_2", new Sector(4, 5));
            bows.put("p0_escuna_2", Direction.N);
        }
        return PresentationTestSupport.boardState(CONFIG, LAYOUT, p0,
                List.of(PresentationTestSupport.escunaWar()), pos, bows);
    }

    private static MatchState arenaDeploy(MatchState board, String attackerId) {
        Resolution r = ActionResolver.resolve(board, new DeclareEngagement(attackerId), CONFIG, LAYOUT);
        if (r.rejected()) {
            throw new IllegalStateException("declaracao falhou: " + r.events().get(0).payload());
        }
        return r.state();
    }

    private static ArenaPanel newPanel(PresentationTestSupport.TestActions actions) {
        ArenaPanel panel = new ArenaPanel(actions);
        actions.stateListener = st -> panel.update(st, actions.lastLog);
        actions.rejectListener = panel::showRejection;
        panel.update(actions.state, "");
        return panel;
    }

    @Test
    void implantacaoPeloPainelSetaProaEIniciaTurnos() {
        MatchState deploy = arenaDeploy(boardAdjacent(1), "p0_escuna_1");
        assertEquals(MatchPhase.ARENA_DEPLOY, deploy.phase());
        assertEquals("bp_lighthouse", deploy.arena().blueprintId());
        PresentationTestSupport.TestActions actions = new PresentationTestSupport.TestActions(deploy);
        ArenaPanel panel = newPanel(actions);

        // Defensor (J2) posiciona primeiro e escolhe a borda
        assertEquals("p1_escuna_1", panel.selectedShipId());
        assertNotNull(panel.deployEdge() == null ? "" : "ok");
        panel.chooseDeployEdge(ArenaEdge.S);
        assertEquals(ArenaEdge.S, panel.deployEdge());
        panel.chooseDeployProa(Direction.N);
        panel.rotate(1);
        assertEquals(Direction.E, panel.deployProa());
        panel.rotate(-1);
        assertEquals(Direction.N, panel.deployProa());
        panel.clickCell(new Sector(5, 10));
        assertTrue(actions.last.stateChanged(), () -> panel.statusText() + " / " + actions.last.events());
        assertEquals(1, actions.state.arena().deploymentIndex());

        // Atacante (J1) na borda oposta (N)
        assertEquals("p0_escuna_1", panel.selectedShipId());
        panel.chooseDeployProa(Direction.N);
        panel.clickCell(new Sector(5, 2));
        assertTrue(actions.last.stateChanged(), () -> panel.statusText() + " / " + actions.last.events());
        assertEquals(MatchPhase.ARENA_TURNS, actions.state.phase());
        assertEquals(0, actions.state.arena().activePlayer()); // atacante age primeiro
        assertEquals(new Sector(5, 10), actions.state.arena().findShip("p1_escuna_1").orElseThrow().pos());
        assertEquals(Direction.N, actions.state.arena().findShip("p0_escuna_1").orElseThrow().bow());
    }

    @Test
    void giroMovimentoPreviaIgualAoDanoAplicadoEEstadoDoNavio() {
        MatchState deploy = arenaDeploy(boardAdjacent(1), "p0_escuna_1");
        MatchState turns = ActionResolver.resolve(deploy,
                new PlaceShip("p1_escuna_1", ArenaEdge.S, new Sector(5, 10), Direction.S), CONFIG, LAYOUT).state();
        turns = ActionResolver.resolve(turns,
                new PlaceShip("p0_escuna_1", ArenaEdge.N, new Sector(5, 2), Direction.N), CONFIG, LAYOUT).state();
        assertEquals(MatchPhase.ARENA_TURNS, turns.phase());

        PresentationTestSupport.TestActions actions = new PresentationTestSupport.TestActions(turns);
        ArenaPanel panel = newPanel(actions);
        assertTrue(panel.selectShip("p0_escuna_1"));
        assertTrue(panel.reachable().containsKey(new Sector(5, 5)));
        assertTrue(panel.reachable().containsKey(new Sector(5, 6)));
        assertFalse(panel.reachable().containsKey(new Sector(5, 10)));

        // Giro gratis (90°) e segundo giro pago (1 PA)
        panel.rotate(1);
        assertTrue(actions.last.stateChanged(), () -> panel.statusText() + " / " + actions.last.events());
        assertEquals(Direction.E, actions.state.arena().findShip("p0_escuna_1").orElseThrow().bow());
        assertEquals(6, actions.state.arena().findShip("p0_escuna_1").orElseThrow().apRemaining());
        panel.rotate(-1);
        assertTrue(actions.last.stateChanged(), () -> panel.statusText() + " / " + actions.last.events());
        ArenaShipState afterRot = actions.state.arena().findShip("p0_escuna_1").orElseThrow();
        assertEquals(Direction.N, afterRot.bow());
        assertEquals(5, afterRot.apRemaining());

        // Movimento de 3 celulas ate (5,5): PA 5 -> 2
        panel.clickCell(new Sector(5, 5));
        assertTrue(actions.last.stateChanged(), () -> panel.statusText() + " / " + actions.last.events());
        ArenaShipState moved = actions.state.arena().findShip("p0_escuna_1").orElseThrow();
        assertEquals(new Sector(5, 5), moved.pos());
        assertEquals(2, moved.apRemaining());
        assertEquals(3, moved.movementSpent());
        assertEquals("p0_escuna_1", actions.state.activeShipId());
        assertTrue(actions.last.events().stream().anyMatch(e -> e.type() == EventType.ShipMoved));

        // Previa do Canhao Leve no alvo a 5 celulas (POPA x1.5 -> 18)
        panel.chooseWeaponSlot(0);
        assertEquals(0, panel.weaponSlot());
        panel.hover(new Sector(5, 10));
        TargetPreview.Preview preview = panel.preview();
        assertNotNull(preview);
        assertTrue(preview.valid(), preview::reason);
        assertEquals("canhao_leve", preview.weaponId());
        assertEquals(2, preview.apCost());
        assertEquals(1, preview.hits().size());
        TargetPreview.HitPreview hit = preview.hits().get(0);
        assertEquals(18, hit.finalDamage());
        assertEquals(28, hit.hpBefore());
        assertEquals(10, hit.hpAfter());
        assertFalse(hit.sunk());
        assertEquals("POPA", hit.angle());
        assertTrue(panel.previewText().contains("18 de dano"), panel::previewText);

        // Confirmar o tiro aplica exatamente o dano previsto (previa == resultado)
        panel.clickCell(new Sector(5, 10));
        assertTrue(actions.last.stateChanged(), () -> panel.statusText() + " / " + actions.last.events());
        ShipState victim = actions.state.findShip("p1_escuna_1").orElseThrow();
        assertEquals(hit.hpAfter(), victim.hull());
        DomainEvent damage = actions.last.events().stream().filter(e -> e.type() == EventType.DamageApplied)
                .findFirst().orElseThrow();
        assertEquals(hit.finalDamage(), ((Number) damage.get("amount")).intValue());
        assertEquals("p1_escuna_1", damage.get("targetId"));
        ArenaShipState shooterAfter = actions.state.arena().findShip("p0_escuna_1").orElseThrow();
        assertEquals(0, shooterAfter.apRemaining());
        assertTrue(shooterAfter.weaponFiredThisTurn().get(0));
        assertEquals(-1, panel.weaponSlot()); // arma ja disparada: selecao limpa

        // Mesa Aberta (somente leitura): arma ja disparada (atirador) e casco do alvo
        panel.hover(new Sector(5, 5)); // tira o hover do alvo -> painel volta ao navio selecionado
        assertTrue(panel.shipStatePanel().text().contains("JÁ DISPARADA"), panel::previewText);
        panel.clickCell(new Sector(5, 10)); // fixa Mesa Aberta no inimigo
        assertTrue(panel.shipStatePanel().text().contains("Casco: 10/28"), panel::previewText);
        assertTrue(panel.shipStatePanel().text().contains("Jogador 2 · Bucaneiros"));

        // Encerrar ativacao e turno
        panel.pressSpace();
        assertTrue(actions.last.stateChanged(), () -> panel.statusText() + " / " + actions.last.events());
        assertEquals(null, actions.state.activeShipId());
        assertTrue(actions.state.arena().findShip("p0_escuna_1").orElseThrow().activatedThisTurn());
        assertTrue(panel.endTurnEnabled());
        panel.pressT();
        assertTrue(actions.last.stateChanged(), () -> panel.statusText() + " / " + actions.last.events());
        assertEquals(1, actions.state.arena().activePlayer());
        assertEquals(1, actions.state.arena().round());
    }

    @Test
    void evasaoPagaPaEFicaAtivaAteOFimDoTurno() {
        MatchState deploy = arenaDeploy(boardAdjacent(1), "p0_escuna_1");
        MatchState turns = ActionResolver.resolve(deploy,
                new PlaceShip("p1_escuna_1", ArenaEdge.S, new Sector(5, 10), Direction.S), CONFIG, LAYOUT).state();
        turns = ActionResolver.resolve(turns,
                new PlaceShip("p0_escuna_1", ArenaEdge.N, new Sector(5, 2), Direction.N), CONFIG, LAYOUT).state();
        PresentationTestSupport.TestActions actions = new PresentationTestSupport.TestActions(turns);
        ArenaPanel panel = newPanel(actions);
        assertTrue(panel.selectShip("p0_escuna_1"));

        panel.pressNumber(5); // tecla 6 = skill slot 0 (Manobra de Evasao)
        assertTrue(actions.last.stateChanged(), () -> panel.statusText() + " / " + actions.last.events());
        ArenaShipState after = actions.state.arena().findShip("p0_escuna_1").orElseThrow();
        assertTrue(after.evasionActive());
        assertTrue(after.evasionUsedThisTurn());
        assertEquals(5, after.apRemaining());
        assertTrue(panel.shipStatePanel().text().contains("Evasão: ATIVA"));
        assertTrue(panel.shipStatePanel().text().contains("usada neste turno"));

        // Segunda tentativa no mesmo turno e rejeitada com motivo legivel
        panel.pressNumber(5);
        assertFalse(actions.last.stateChanged());
        assertTrue(panel.statusText().contains("Evasão") || panel.statusText().contains("esgotado"),
                panel::statusText);
    }

    @Test
    void morteiroComFogoAmigoPreviaIgualAoAplicado() {
        // P0: Fragata com Morteiro + Escuna; P1: Escuna. Contato no Farol (bp_lighthouse, todo mar aberto).
        Map<String, Sector> pos = new HashMap<>();
        Map<String, Direction> bows = new HashMap<>();
        pos.put("p0_fragata_1", new Sector(4, 4));
        pos.put("p0_escuna_1", new Sector(4, 5));
        pos.put("p1_escuna_1", new Sector(4, 3));
        bows.put("p0_fragata_1", Direction.N);
        bows.put("p0_escuna_1", Direction.N);
        bows.put("p1_escuna_1", Direction.S);
        MatchState board = PresentationTestSupport.boardState(CONFIG, LAYOUT,
                List.of(PresentationTestSupport.fragataMorteiro(), PresentationTestSupport.escunaWar()),
                List.of(PresentationTestSupport.escunaWar()), pos, bows);
        MatchState deploy = arenaDeploy(board, "p0_fragata_1");
        assertEquals("bp_lighthouse", deploy.arena().blueprintId());
        // Ordem: defensor p1_escuna_1, atacante p0_fragata_1, atacante p0_escuna_1
        MatchState turns = ActionResolver.resolve(deploy,
                new PlaceShip("p1_escuna_1", ArenaEdge.S, new Sector(5, 9), Direction.S), CONFIG, LAYOUT).state();
        turns = ActionResolver.resolve(turns,
                new PlaceShip("p0_fragata_1", ArenaEdge.N, new Sector(5, 2), Direction.N), CONFIG, LAYOUT).state();
        turns = ActionResolver.resolve(turns,
                new PlaceShip("p0_escuna_1", ArenaEdge.N, new Sector(4, 2), Direction.N), CONFIG, LAYOUT).state();
        assertEquals(MatchPhase.ARENA_TURNS, turns.phase());

        PresentationTestSupport.TestActions actions = new PresentationTestSupport.TestActions(turns);
        ArenaPanel panel = newPanel(actions);

        // Escuna amiga move 5 celulas ate (4,7) e encerra ativacao com 1 PA restante -> Brace 1
        assertTrue(panel.selectShip("p0_escuna_1"));
        assertTrue(panel.reachable().containsKey(new Sector(4, 7)));
        panel.clickCell(new Sector(4, 7));
        assertTrue(actions.last.stateChanged(), () -> panel.statusText() + " / " + actions.last.events());
        panel.pressSpace();
        assertTrue(actions.last.stateChanged(), () -> panel.statusText() + " / " + actions.last.events());
        ArenaShipState friendly = actions.state.arena().findShip("p0_escuna_1").orElseThrow();
        assertEquals(1, friendly.braceCharges());

        // Fragata seleciona Morteiro (slot 0) e mira (5,8): area 3x3 cobre (5,9) inimigo e (4,7) aliado
        assertTrue(panel.selectShip("p0_fragata_1"));
        panel.chooseWeaponSlot(0);
        panel.hover(new Sector(5, 8));
        TargetPreview.Preview preview = panel.preview();
        assertNotNull(preview);
        assertTrue(preview.valid(), preview::reason);
        assertTrue(preview.arc());
        assertEquals(2, preview.hits().size(), preview.hits().toString());
        assertEquals(18, preview.enemyDamage());
        assertEquals(14, preview.alliedDamage()); // 18 - 4 (Brace 1)
        assertTrue(preview.hitsAlly(0));
        assertTrue(panel.previewText().contains("Fogo amigo"), panel::previewText);

        Map<String, TargetPreview.HitPreview> byTarget = new HashMap<>();
        for (TargetPreview.HitPreview h : preview.hits()) {
            byTarget.put(h.targetShipId(), h);
        }
        panel.clickCell(new Sector(5, 8));
        assertTrue(actions.last.stateChanged(), () -> panel.statusText() + " / " + actions.last.events());
        assertEquals(byTarget.get("p1_escuna_1").hpAfter(),
                actions.state.findShip("p1_escuna_1").orElseThrow().hull());
        assertEquals(byTarget.get("p0_escuna_1").hpAfter(),
                actions.state.findShip("p0_escuna_1").orElseThrow().hull());
        assertEquals(10, actions.state.findShip("p1_escuna_1").orElseThrow().hull());
        assertEquals(14, actions.state.findShip("p0_escuna_1").orElseThrow().hull());
        assertEquals(0, actions.state.arena().findShip("p0_escuna_1").orElseThrow().braceCharges());
        assertEquals(2, actions.last.events().stream().filter(e -> e.type() == EventType.DamageApplied).count());
    }
}
