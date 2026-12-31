package com.dsg.corsarios.core.debug;

import com.dsg.corsarios.core.config.TestStates;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.event.EventType;
import com.dsg.corsarios.core.flow.StateHash;
import com.dsg.corsarios.core.model.MatchState;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EventLogFormatterTest {

    @Test
    void formataLinhaComFaseRodadaAtivoTipoPayloadSeqEHash() {
        MatchState state = TestStates.board1v1(1);
        String hash = StateHash.of(state);
        DomainEvent event = DomainEvent.draft(EventType.MissionCollected, Map.of("shipId", "p0_escuna_1"))
                .withSeq(42L);

        String line = EventLogFormatter.formatLine(state, hash, event);

        assertEquals("seq=42 phase=BOARD_TURN round=1 active=J1 type=MissionCollected "
                + "payload={shipId=p0_escuna_1} hash=" + hash, line);
        // hash nulo -> calcula StateHash.of(state); resultado identico
        assertEquals(line, EventLogFormatter.formatLine(state, null, event));
        // determinismo: mesma entrada, mesma linha
        assertEquals(line, EventLogFormatter.formatLine(state, hash, event));
    }

    @Test
    void resumoDoPayloadOrdenaChavesECompactaValores() {
        Map<String, Object> nested = new LinkedHashMap<>();
        nested.put("b", 2);
        nested.put("a", 1);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("z", List.of(true, "y"));
        payload.put("a", 1);
        payload.put("map", nested);
        payload.put("nulo", null);
        payload.put("enum", EventType.ArenaStarted);
        payload.put("texto", "x".repeat(200));

        String summary = EventLogFormatter.summarizePayload(payload);

        assertTrue(summary.startsWith("{a=1, enum=ArenaStarted, map={a=1,b=2}, nulo=null, texto="));
        assertTrue(summary.contains("z=[true,y]}"));
        // valor textual longo e truncado em MAX_VALUE_CHARS (terminando em "...")
        String longPrefix = "texto=" + "x".repeat(EventLogFormatter.MAX_VALUE_CHARS - 3) + "...";
        assertTrue(summary.contains(longPrefix));
        assertEquals("{}", EventLogFormatter.summarizePayload(Map.of()));
        assertEquals("{}", EventLogFormatter.summarizePayload(null));
    }

    @Test
    void formatJsonLineDeterministicaComChavesOrdenadas() {
        MatchState state = TestStates.board1v1(1);
        String hash = StateHash.of(state);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("z", List.of(true, "y"));
        payload.put("a", 1);
        payload.put("m", "x");
        DomainEvent event = DomainEvent.draft(EventType.MissionCollected, payload).withSeq(7L);

        String expected = "{\"seq\":7,\"type\":\"MissionCollected\",\"phase\":\"BOARD_TURN\",\"round\":1,"
                + "\"activePlayer\":0,\"stateHash\":\"" + hash + "\","
                + "\"payload\":{\"a\":1,\"m\":\"x\",\"z\":[]}}".replace("[]", "[true,\"y\"]");
        assertEquals(expected, EventLogFormatter.formatJsonLine(state, hash, event));
        assertEquals(expected, EventLogFormatter.formatJsonLine(state, null, event));
        assertEquals(expected, EventLogFormatter.formatJsonLine(state, hash, event));
    }

    @Test
    void escapaStringsJsonEtrataTiposExternos() {
        MatchState state = TestStates.board1v1(1);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("msg", "a\"b\\c\nd");
        payload.put("enum", EventType.MatchClosed);
        payload.put("bool", false);
        DomainEvent event = DomainEvent.draft(EventType.CommandRejected, payload).withSeq(3L);

        String json = EventLogFormatter.formatJsonLine(state, "hash", event);

        assertTrue(json.contains("\"payload\":{\"bool\":false,\"enum\":\"MatchClosed\",\"msg\":\"a\\\"b\\\\c\\nd\"}"));
        String line = EventLogFormatter.formatLine(state, "hash", event);
        assertEquals("seq=3 phase=BOARD_TURN round=1 active=J1 type=CommandRejected "
                + "payload={bool=false, enum=MatchClosed, msg=a\"b\\c\\nd} hash=hash", line);
        assertFalse(line.contains("\n"), "linha textual deve permanecer em uma unica linha");
    }

    @Test
    void sanitizaControlesDoPayloadNoFormatoTextual() {
        MatchState state = TestStates.board1v1(1);
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("msg", "a\nb\rc\td\u0001e");
        DomainEvent event = DomainEvent.draft(EventType.CommandRejected, payload).withSeq(1L);

        String line = EventLogFormatter.formatLine(state, "h", event);

        assertEquals("seq=1 phase=BOARD_TURN round=1 active=J1 type=CommandRejected "
                + "payload={msg=a\\nb\\rc\\td\\u0001e} hash=h", line);
        assertFalse(line.contains("\n"));
        assertFalse(line.contains("\r"));
        assertFalse(line.contains("\t"));
    }

    @Test
    void rejeitaStateOuEventoNulo() {
        MatchState state = TestStates.board1v1(1);
        DomainEvent event = DomainEvent.draft(EventType.TurnStarted, Map.of()).withSeq(1L);
        assertThrows(NullPointerException.class, () -> EventLogFormatter.formatLine(null, "h", event));
        assertThrows(NullPointerException.class, () -> EventLogFormatter.formatLine(state, "h", null));
        assertThrows(NullPointerException.class, () -> EventLogFormatter.formatJsonLine(null, "h", event));
        assertThrows(NullPointerException.class, () -> EventLogFormatter.formatJsonLine(state, "h", null));
    }
}
