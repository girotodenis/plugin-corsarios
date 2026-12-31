package com.dsg.corsarios.core.flow;

import com.dsg.corsarios.core.command.Command;
import com.dsg.corsarios.core.command.ConfirmResult;
import com.dsg.corsarios.core.command.EndActivation;
import com.dsg.corsarios.core.command.EndTurn;
import com.dsg.corsarios.core.command.FireWeapon;
import com.dsg.corsarios.core.command.MoveShip;
import com.dsg.corsarios.core.command.PlaceShip;
import com.dsg.corsarios.core.command.RotateShip;
import com.dsg.corsarios.core.command.UseSkill;
import com.dsg.corsarios.core.config.TestStates;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.event.EventType;
import com.dsg.corsarios.core.model.ArenaEdge;
import com.dsg.corsarios.core.model.ArenaShipState;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.FleetValidator.ShipSelection;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HarvestFlowTest {

    private static List<EventType> types(Resolution r) {
        return r.events().stream().map(DomainEvent::type).toList();
    }

    private static ShipSelection escuna() {
        return new ShipSelection("escuna", List.of("canhao_leve"), List.of("manobra_evasao"));
    }

    private static Resolution rejected(MatchState state, Command cmd, RejectReason expected) {
        String hashBefore = StateHash.of(state);
        Resolution r = TestStates.resolve(state, cmd);
        assertTrue(r.rejected(), "comando deveria ser rejeitado: " + cmd);
        assertSame(state, r.state());
        assertEquals(expected.name(), r.events().get(0).get("reasonCode"), () -> r.events().toString());
        assertEquals(hashBefore, StateHash.of(r.state()));
        return r;
    }

    @Test
    void retornoDaArenaPersisteCascoVelameRemoveAfundadoEConsomePolvora() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(), escuna()), List.of(escuna(), escuna()));
        // P0_1: carrega Polvora e tem Velame reduzido (4/6) para provar persistencia de Casco/Velame/bonus.
        ShipState p0 = board.findShip("p0_escuna_1").orElseThrow()
                .withSail(4).addMissionBonus("polvora");
        board = board.withShip(p0);
        // P1_1 fragil (Casco 15) para afundar na arena.
        board = board.withShip(board.findShip("p1_escuna_1").orElseThrow().withHull(15));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 2, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 9, Direction.E)));
        // Rodada 1: P0 usa Evasao (1 PA), move 4 (5 PA), encerra com 1 PA -> Brace 1.
        MatchState s = TestStates.mustResolve(arena,
                new UseSkill("p0_escuna_1", 0),
                new MoveShip("p0_escuna_1", List.of(new Sector(5, 3), new Sector(5, 4), new Sector(5, 5),
                        new Sector(5, 6))),
                new EndActivation("p0_escuna_1"),
                new EndTurn(0));
        // P1 atira: 12 FRONTAL - 3 Evasao - 4 Brace(1) = 5 -> P0 Casco 28 -> 23; Brace consumido; P1 ganha 4 Brace.
        Resolution p1Shot = TestStates.apply(s, new FireWeapon("p1_escuna_1", 0, new Sector(5, 6)));
        DomainEvent dmgRound1 = p1Shot.events().stream().filter(e -> e.type() == EventType.DamageApplied)
                .findFirst().orElseThrow();
        assertEquals(5, dmgRound1.get("amount"));
        assertEquals(23, p1Shot.state().findShip("p0_escuna_1").orElseThrow().hull());
        s = TestStates.mustResolve(p1Shot.state(), new EndActivation("p1_escuna_1"), new EndTurn(1));
        assertEquals(4, s.arena().findShip("p1_escuna_1").orElseThrow().braceCharges(),
                "P1 encerrou ativacao com 4 PA -> 4 cargas de Brace (mantidas no inicio do turno de P0)");
        // Rodada 2: P0 atira (LATERAL x1.25 x Polvora 1.25 = 18; P1 Brace 4 reduz 16 -> 2) -> P1 Casco 15 -> 13.
        Resolution p0Shot = TestStates.apply(s, new FireWeapon("p0_escuna_1", 0, new Sector(5, 9)));
        DomainEvent dmgRound2 = p0Shot.events().stream().filter(e -> e.type() == EventType.DamageApplied)
                .findFirst().orElseThrow();
        assertEquals(2, dmgRound2.get("amount"));
        assertEquals(13, p0Shot.state().findShip("p1_escuna_1").orElseThrow().hull());
        s = TestStates.mustResolve(p0Shot.state(), new EndActivation("p0_escuna_1"), new EndTurn(0));
        // P1 nao ativa; volta para P0 na rodada 3.
        s = TestStates.mustResolve(s, new EndTurn(1));
        assertEquals(3, s.arena().round());
        // Rodada 3: P0 atira (18, sem Brace) -> P1_1 Casco 13 -> 0: afunda e a arena termina.
        Resolution lastShot = TestStates.apply(s, new FireWeapon("p0_escuna_1", 0, new Sector(5, 9)));
        assertEquals(List.of(EventType.ActivationStarted, EventType.WeaponFired, EventType.APSpent,
                EventType.DamageApplied, EventType.ShipSunk, EventType.ArenaEnded, EventType.ArenaHarvested),
                types(lastShot));
        DomainEvent sunk = lastShot.events().get(4);
        assertEquals("p1_escuna_1", sunk.get("shipId"));
        DomainEvent harvestedEvent = lastShot.events().get(6);
        assertEquals(List.of("p0_escuna_1"), harvestedEvent.get("returnedShips"));
        assertEquals(List.of("p1_escuna_1"), harvestedEvent.get("removedShips"));
        assertEquals(Map.of("p0_escuna_1", List.of("polvora")), harvestedEvent.get("consumedBonuses"));
        assertEquals(0, lastShot.events().get(5).get("winner"));
        assertEquals("FROTA_ANULADA", lastShot.events().get(5).get("reason"));

        MatchState after = lastShot.state();
        // Ambos os lados ainda tem navios no tabuleiro (p0_2 e p1_2): retorna a BOARD_TURN do atacante.
        assertEquals(MatchPhase.BOARD_TURN, after.phase());
        assertEquals(0, after.activePlayer(), "retorna ao jogador ativo que declarou (atacante)");
        assertEquals(null, after.activeShipId(), "ativacao da arena nao vaza para o tabuleiro");
        assertEquals(null, after.arena(), "ArenaState e limpo (reset de Evasao/Brace/PA)");
        assertEquals(-1, after.winner());
        assertEquals(null, after.endReason());
        assertFalse(lastShot.events().stream().anyMatch(e -> e.type() == EventType.MatchEnded));

        // Afundado sai de ships e da frota; nao volta ao tabuleiro.
        assertTrue(after.findShip("p1_escuna_1").isEmpty());
        assertEquals(List.of("p0_escuna_1", "p0_escuna_2"), after.fleetOf(0).stream().map(e -> e.shipId()).toList());
        assertEquals(List.of("p1_escuna_2"), after.fleetOf(1).stream().map(e -> e.shipId()).toList());
        assertEquals(List.of("p0_escuna_1", "p0_escuna_2", "p1_escuna_2"),
                after.ships().stream().map(ShipState::id).toList());

        // Persistencia: Casco 23 e Velame 4 do sobrevivente P0_1; posicao/proa no tabuleiro mantidas.
        ShipState survivor = after.findShip("p0_escuna_1").orElseThrow();
        assertEquals(23, survivor.hull());
        assertEquals(28, survivor.hullMax());
        assertEquals(4, survivor.sail());
        assertEquals(6, survivor.sailMax());
        assertEquals(new Sector(4, 8), survivor.boardPos());
        assertEquals(Direction.N, survivor.bowHeading());
        assertEquals(List.of(), survivor.missionBonuses(), "Polvora consumida ao fim da arena");
        // Nave que nao participou da arena fica intacta no tabuleiro.
        ShipState idle = after.findShip("p0_escuna_2").orElseThrow();
        assertEquals(28, idle.hull());
        assertEquals(6, idle.sail());
        assertEquals(new Sector(3, 8), idle.boardPos());
        assertEquals(28, after.findShip("p1_escuna_2").orElseThrow().hull());
        assertEquals(new Sector(3, 0), after.findShip("p1_escuna_2").orElseThrow().boardPos());

        // MatchStats minimo atualizado.
        assertEquals(1, after.stats().arenasPlayed());
        assertEquals(1, after.stats().shipsSunk());
        assertEquals(20, after.stats().damageDealt(), "dano efetivo ao Casco: 5 + 2 + 13 (golpe final limitado ao Casco restante)");
        assertEquals(1, after.stats().moves());
        assertEquals(after.round(), after.stats().rounds());

        // Continuidade: o tabuleiro volta a aceitar comandos do jogador ativo.
        Resolution boardMove = TestStates.apply(after, new MoveShip("p0_escuna_2", List.of(new Sector(3, 7))));
        assertTrue(boardMove.stateChanged());
        assertEquals(MatchPhase.BOARD_TURN, boardMove.state().phase());
    }

    @Test
    void colheitaConsomePolvoraSemUsoEMantemBonusDeQuemNaoParticipou() {
        MatchState board = TestStates.startBoard(1L,
                List.of(escuna(), escuna()), List.of(escuna(), escuna()));
        // p0_1 (participante) e p0_2 (nao participa) com Polvora; p0_1 nunca dispara.
        board = board.withShip(board.findShip("p0_escuna_1").orElseThrow().addMissionBonus("polvora"));
        board = board.withShip(board.findShip("p0_escuna_2").orElseThrow().addMissionBonus("polvora"));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 2, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 9, Direction.E)));
        // p1_1 afundado na arena; estado na fase ARENA_HARVEST (gancho da colheita).
        MatchState harvestState = arena
                .withShip(arena.findShip("p1_escuna_1").orElseThrow().withSunk(true))
                .withPhase(MatchPhase.ARENA_HARVEST, arena.round(), arena.initiativePlayer(), 0)
                .withActive(0, null);
        MatchFlow.HarvestOutcome out = MatchFlow.harvestArena(harvestState, 0, "FROTA_ANULADA", TestStates.CONFIG);
        assertEquals(List.of(EventType.ArenaHarvested),
                out.events().stream().map(DomainEvent::type).toList());
        assertEquals(List.of(), out.state().findShip("p0_escuna_1").orElseThrow().missionBonuses(),
                "Polvora de participante consumida mesmo sem uso");
        assertEquals(List.of("polvora"), out.state().findShip("p0_escuna_2").orElseThrow().missionBonuses(),
                "Nave que nao participou da arena mantem o bonus");
        assertEquals(Map.of("p0_escuna_1", List.of("polvora")), out.events().get(0).get("consumedBonuses"));
        assertEquals(MatchPhase.BOARD_TURN, out.state().phase());
        assertEquals(0, out.state().activePlayer());
        assertEquals(null, out.state().arena());
        assertTrue(out.state().findShip("p1_escuna_1").isEmpty());
        assertEquals(List.of("p1_escuna_2"), out.state().fleetOf(1).stream().map(e -> e.shipId()).toList());
    }

    @Test
    void colheitaComAmbasAsFrotasZeradasDeclaraEmpateDaPartida() {
        MatchState board = TestStates.board1v1(1L);
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 5, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 6, Direction.N)));
        MatchState harvestState = arena
                .withShip(arena.findShip("p0_escuna_1").orElseThrow().withSunk(true))
                .withShip(arena.findShip("p1_escuna_1").orElseThrow().withSunk(true))
                .withPhase(MatchPhase.ARENA_HARVEST, arena.round(), arena.initiativePlayer(), 0)
                .withActive(0, null);
        MatchFlow.HarvestOutcome out = MatchFlow.harvestArena(harvestState, -1, "AMBOS_ANULADOS", TestStates.CONFIG);
        assertEquals(List.of(EventType.ArenaHarvested, EventType.MatchEnded),
                out.events().stream().map(DomainEvent::type).toList());
        DomainEvent ended = out.events().get(1);
        assertEquals(2, ended.get("winner"));
        assertEquals("DRAW", ended.get("result"));
        assertEquals("AMBAS_AS_FROTAS_ANULADAS", ended.get("reason"));
        MatchState finalState = out.state();
        assertEquals(MatchPhase.RESULT, finalState.phase());
        assertEquals(2, finalState.winner());
        assertEquals("AMBAS_AS_FROTAS_ANULADAS", finalState.endReason());
        assertEquals(-1, finalState.activePlayer());
        assertEquals(null, finalState.arena());
        assertTrue(finalState.ships().isEmpty());
        assertTrue(finalState.fleetOf(0).isEmpty());
        assertTrue(finalState.fleetOf(1).isEmpty());
        assertEquals(1, finalState.stats().arenasPlayed());
        assertEquals(2, finalState.stats().shipsSunk());
        // CONFIRM_RESULT permitido em RESULT; demais comandos bloqueados.
        Resolution closed = TestStates.apply(finalState, new ConfirmResult());
        assertEquals(List.of(EventType.MatchClosed), types(closed));
        assertEquals(MatchPhase.RESULT, closed.state().phase());
        assertEquals(2, closed.state().winner());
        rejected(finalState, new EndTurn(0), RejectReason.FASE_INVALIDA);
        rejected(finalState, new MoveShip("p0_escuna_1", List.of()), RejectReason.FASE_INVALIDA);
        // confirmResult em fase que nao e RESULT continua rejeitado.
        rejected(TestStates.board1v1(1L), new ConfirmResult(), RejectReason.RESULTADO_NAO_DISPONIVEL);
    }

    @Test
    void colheitaComFrotaDoAtacanteZeradaEDefensorVivoEhDerrota() {
        MatchState board = TestStates.startBoard(1L, List.of(escuna()), List.of(escuna(), escuna()));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 5, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 6, Direction.N)));
        MatchState harvestState = arena
                .withShip(arena.findShip("p0_escuna_1").orElseThrow().withSunk(true))
                .withPhase(MatchPhase.ARENA_HARVEST, arena.round(), arena.initiativePlayer(), 0)
                .withActive(0, null);
        MatchFlow.HarvestOutcome out = MatchFlow.harvestArena(harvestState, 1, "FROTA_ANULADA", TestStates.CONFIG);
        DomainEvent ended = out.events().get(1);
        assertEquals(1, ended.get("winner"));
        assertEquals("DEFEAT", ended.get("result"));
        assertEquals("FROTA_PROPRIA_ANULADA", ended.get("reason"));
        assertEquals(MatchPhase.RESULT, out.state().phase());
        assertEquals(1, out.state().winner());
        assertEquals("FROTA_PROPRIA_ANULADA", out.state().endReason());
        assertTrue(out.state().fleetOf(0).isEmpty());
        assertEquals(2, out.state().fleetOf(1).size(), "P1 ainda tinha outra nave no tabuleiro");
    }

    @Test
    void emARENA_HARVESTComandosDeArenaSaoRejeitadosSemMutarEstado() {
        MatchState board = TestStates.startBoard(1L, List.of(escuna()), List.of(escuna()));
        MatchState arena = TestStates.arenaTurns(board, 0, 1, 0, List.of(
                TestStates.arenaShip(board, "p0_escuna_1", 5, 5, Direction.S),
                TestStates.arenaShip(board, "p1_escuna_1", 5, 6, Direction.N)));
        MatchState harvest = arena
                .withPhase(MatchPhase.ARENA_HARVEST, arena.round(), arena.initiativePlayer(), 0)
                .withActive(0, null);
        assertEquals(MatchPhase.ARENA_HARVEST, harvest.phase());
        rejected(harvest, new MoveShip("p0_escuna_1", List.of(new Sector(5, 4))), RejectReason.FASE_INVALIDA);
        rejected(harvest, new RotateShip("p0_escuna_1", 1), RejectReason.FASE_INVALIDA);
        rejected(harvest, new FireWeapon("p0_escuna_1", 0, new Sector(5, 6)), RejectReason.FASE_INVALIDA);
        rejected(harvest, new UseSkill("p0_escuna_1", 0), RejectReason.FASE_INVALIDA);
        rejected(harvest, new EndActivation("p0_escuna_1"), RejectReason.FASE_INVALIDA);
        rejected(harvest, new EndTurn(0), RejectReason.FASE_INVALIDA);
        rejected(harvest, new PlaceShip("p0_escuna_1", ArenaEdge.S, new Sector(0, 11), Direction.N),
                RejectReason.FASE_INVALIDA);
        rejected(harvest, new ConfirmResult(), RejectReason.RESULTADO_NAO_DISPONIVEL);
        // Fase RESULT tambem bloqueia comandos de tabuleiro.
        MatchState result = harvest.withResult(0, "FROTA_INIMIGA_ANULADA");
        rejected(result, new MoveShip("p0_escuna_1", List.of(new Sector(5, 4))), RejectReason.FASE_INVALIDA);
        rejected(result, new EndTurn(0), RejectReason.FASE_INVALIDA);
        rejected(result, new FireWeapon("p0_escuna_1", 0, new Sector(5, 6)), RejectReason.FASE_INVALIDA);
    }
}
