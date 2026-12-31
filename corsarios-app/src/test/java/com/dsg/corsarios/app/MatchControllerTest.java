package com.dsg.corsarios.app;

import com.dsg.corsarios.app.input.HumanInputSource;
import com.dsg.corsarios.app.ports.RenderPort;
import com.dsg.corsarios.app.ports.StoragePort;
import com.dsg.corsarios.core.command.BuildFleet;
import com.dsg.corsarios.core.command.EndTurn;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.flow.Resolution;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.rules.FleetValidator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchControllerTest {

    private static FleetValidator.ShipSelection escuna() {
        return new FleetValidator.ShipSelection("escuna", List.of("canhao_leve"), List.of("manobra_evasao"));
    }

    private static final class RecordingPort implements RenderPort {
        final List<MatchState> states = new ArrayList<>();
        final List<List<DomainEvent>> events = new ArrayList<>();
        final List<String> rejections = new ArrayList<>();

        @Override
        public void onStateChanged(MatchState state, List<DomainEvent> evs) {
            states.add(state);
            events.add(evs);
        }

        @Override
        public void onRejected(String reasonCode, Map<String, Object> details) {
            rejections.add(reasonCode);
        }
    }

    @Test
    void bootstrapResetFluxoDeComandosEPortas() {
        HumanInputSource input = new HumanInputSource();
        RecordingPort port = new RecordingPort();
        StoragePort.InMemory storage = new StoragePort.InMemory();
        MatchController controller = MatchController.fromSession(GameSession.bootstrap(), input, port, storage);

        assertFalse(controller.hasActiveMatch());
        assertNull(controller.state());
        assertThrows(IllegalStateException.class, () -> controller.submit(new EndTurn(0)));

        controller.startMatch(42L);
        assertEquals(42L, controller.state().seed());
        assertEquals(MatchPhase.FLEET_BUILD, controller.state().phase());
        assertEquals(1, port.states.size());

        input.enqueue(new BuildFleet(0, List.of(escuna())));
        input.enqueue(new BuildFleet(1, List.of(escuna())));
        assertEquals(2, controller.pumpInput());
        assertEquals(MatchPhase.BOARD_TURN, controller.state().phase());
        assertEquals(1, controller.state().fleets().get(0).size());
        assertEquals(1, controller.state().fleets().get(1).size());
        assertEquals(3, port.states.size());
        assertTrue(controller.replayLog().size() > 0);
        assertEquals(controller.replayLog().size(), storage.log().size());
        // ReplayLog delega ao MatchEventLog (F1-P6) no formato JSON canonico com stateHash/seq
        assertTrue(storage.log().get(0).contains("\"stateHash\""), storage.log().get(0));
        assertTrue(storage.log().get(0).contains("\"seq\""), storage.log().get(0));
        assertTrue(controller.stateJson().contains("\"phase\""));
        assertEquals(64, controller.stateHash().length());

        // Rejeicao nao altera estado nem registra eventos no log.
        String hashBefore = controller.stateHash();
        int logBefore = controller.replayLog().size();
        Resolution rejected = controller.submit(new EndTurn(1 - controller.state().activePlayer()));
        assertTrue(rejected.rejected());
        assertEquals(hashBefore, controller.stateHash());
        assertEquals(logBefore, controller.replayLog().size());
        assertEquals(1, port.rejections.size());
        assertNotNull(controller.lastRejection());
        assertTrue(controller.lastRejection().containsKey("reasonCode"));
    }

    @Test
    void closeMatchVoltaAoMenuSemEstado() {
        MatchController controller = new MatchController(
                GameSession.bootstrap().config(), GameSession.bootstrap().layout01(),
                new HumanInputSource(), RenderPort.NOOP, null);
        controller.startMatch(7L);
        assertTrue(controller.hasActiveMatch());
        controller.closeMatch();
        assertFalse(controller.hasActiveMatch());
        assertNull(controller.state());
    }
}
