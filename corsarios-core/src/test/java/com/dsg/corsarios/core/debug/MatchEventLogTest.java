package com.dsg.corsarios.core.debug;

import com.dsg.corsarios.core.command.MoveShip;
import com.dsg.corsarios.core.config.TestStates;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.event.EventType;
import com.dsg.corsarios.core.flow.Resolution;
import com.dsg.corsarios.core.flow.StateHash;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchEventLogTest {

    private static Resolution boardMove() {
        MatchState state = TestStates.board1v1(1);
        return TestStates.apply(state, new MoveShip("p0_escuna_1", List.of(new Sector(4, 7))));
    }

    @Test
    void registraEventosEmLinhasDeterministicasComHashDoEstado() {
        Resolution r = boardMove();
        String hash = StateHash.of(r.state());
        MatchEventLog log = new MatchEventLog();

        List<String> added = log.record(r.state(), r.events());

        assertEquals(r.events().size(), added.size());
        assertEquals(added, log.lines());
        assertEquals(r.events().size(), log.size());
        assertFalse(log.isEmpty());
        for (int i = 0; i < r.events().size(); i++) {
            DomainEvent e = r.events().get(i);
            String line = added.get(i);
            assertTrue(line.startsWith("seq=" + e.seq() + " phase=BOARD_TURN round=1 active=J1 type="
                    + e.type().name() + " payload="), line);
            assertTrue(line.endsWith(" hash=" + hash), line);
        }
        assertEquals(String.join("\n", added), log.text());

        // mesma entrada em outro log -> mesmas linhas (determinismo)
        MatchEventLog other = new MatchEventLog();
        assertEquals(added, other.record(r.state(), r.events()));
        assertEquals(log.text(), other.text());
    }

    @Test
    void modoJsonProduzLinhasJsonDeterministicasComPhaseRodadaAtivoHashEpayload() {
        Resolution r = boardMove();
        String hash = StateHash.of(r.state());
        MatchEventLog log = new MatchEventLog(MatchEventLog.Format.JSON);

        List<String> added = log.record(r.state(), r.events());

        assertEquals(MatchEventLog.Format.JSON, log.format());
        for (int i = 0; i < r.events().size(); i++) {
            DomainEvent e = r.events().get(i);
            String line = added.get(i);
            assertTrue(line.startsWith("{\"seq\":" + e.seq() + ",\"type\":\"" + e.type().name()
                    + "\",\"phase\":\"BOARD_TURN\",\"round\":1,\"activePlayer\":0,\"stateHash\":\"" + hash
                    + "\",\"payload\":{"), line);
            assertTrue(line.endsWith("}"), line);
            assertFalse(line.contains("\n"), line);
        }
        assertEquals(String.join("\n", added), log.text());
    }

    @Test
    void listaVaziaOuNulaNaoAdicionaLinhasEPreservaOrdemDeEntrada() {
        Resolution r = boardMove();
        MatchEventLog log = new MatchEventLog();

        assertEquals(List.of(), log.record(r.state(), List.of()));
        assertEquals(List.of(), log.record(r.state(), (List<DomainEvent>) null));
        assertTrue(log.isEmpty());

        // MatchEventLog preserva a ordem da lista de entrada (nao reordena por seq); o
        // ActionResolver ja emite em seq crescente. Aqui passamos fora de ordem so para provar isso.
        DomainEvent first = r.events().get(0);
        DomainEvent last = r.events().get(r.events().size() - 1);
        List<String> added = log.record(r.state(), List.of(last, first));

        assertEquals(2, added.size());
        assertTrue(added.get(0).contains("seq=" + last.seq()));
        assertTrue(added.get(1).contains("seq=" + first.seq()));
        assertEquals(2, log.size());
    }

    @Test
    void convenienciaDeEventoUnicoEClear() {
        Resolution r = boardMove();
        MatchEventLog log = new MatchEventLog();
        DomainEvent event = r.events().get(0);

        List<String> added = log.record(r.state(), event);

        assertEquals(1, added.size());
        assertTrue(added.get(0).startsWith("seq=" + event.seq() + " phase=BOARD_TURN"));
        log.clear();
        assertTrue(log.isEmpty());
        assertEquals(List.of(), log.lines());
        assertEquals("", log.text());
    }

    @Test
    void rejeitaStateObrigatorioEventoNuloNaListaEFormatoNulo() {
        Resolution r = boardMove();
        MatchEventLog log = new MatchEventLog();
        DomainEvent event = DomainEvent.draft(EventType.TurnStarted, Map.of());

        assertThrows(NullPointerException.class, () -> log.record((MatchState) null, event));
        assertThrows(NullPointerException.class, () -> log.record(r.state(), (DomainEvent) null));
        assertThrows(IllegalArgumentException.class,
                () -> log.record(r.state(), Arrays.asList(event, null)));
        assertThrows(NullPointerException.class, () -> new MatchEventLog(null));
        assertTrue(log.isEmpty());
    }
}
