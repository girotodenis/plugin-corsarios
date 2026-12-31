package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.TestStates;
import com.dsg.corsarios.core.flow.StateHash;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VisibilityRulesTest {

    private static final GameConfig CONFIG = TestStates.CONFIG;

    private static ShipState ship(MatchState state, String id) {
        return state.findShip(id).orElseThrow();
    }

    private static MatchState withPositions(MatchState state, String p0Pos, String p1Pos) {
        String[] a = p0Pos.split(",");
        String[] b = p1Pos.split(",");
        ShipState s0 = ship(state, "p0_escuna_1").withBoardPos(
                new Sector(Integer.parseInt(a[0]), Integer.parseInt(a[1])), ship(state, "p0_escuna_1").bowHeading());
        ShipState s1 = ship(state, "p1_escuna_1").withBoardPos(
                new Sector(Integer.parseInt(b[0]), Integer.parseInt(b[1])), ship(state, "p1_escuna_1").bowHeading());
        return state.withShip(s0).withShip(s1);
    }

    @Test
    void naviosPropriosSaoSempreVisiveisESemPosicaoInimigoOculto() {
        MatchState fleet = MatchState.initial(1L, "layout_01");
        fleet = TestStates.apply(fleet,
                new com.dsg.corsarios.core.command.BuildFleet(0, List.of(TestStates.escuna()))).state();
        ShipState own = ship(fleet, "p0_escuna_1");
        assertTrue(VisibilityRules.isVisible(fleet, 0, own, CONFIG),
                "navio proprio e visivel mesmo antes do posicionamento");
        assertFalse(VisibilityRules.isVisible(fleet, 1, own, CONFIG),
                "navio de P0 sem posicao nao e visivel para P1");
    }

    @Test
    void raioDeVisaoTaticaVemDaConfig() {
        MatchState state = TestStates.board1v1(1L); // P0 em (4,8), P1 em (4,0)
        ShipState own = ship(state, "p0_escuna_1");
        ShipState enemy = ship(state, "p1_escuna_1");
        assertEquals(3, CONFIG.board().visionRadius());

        // A 8 setores: oculto.
        assertFalse(VisibilityRules.isVisible(state, 0, enemy, CONFIG));
        // A 3 setores (Chebyshev): visivel; a 4: oculto.
        for (String[] visible : new String[][]{{"4,4", "4,1"}, {"4,4", "7,4"}, {"4,4", "7,5"}, {"4,4", "1,1"}}) {
            MatchState s = withPositions(state, visible[0], visible[1]);
            assertTrue(VisibilityRules.isVisible(s, 0, ship(s, "p1_escuna_1"), CONFIG),
                    "inimigo a <=3 setores deveria ser visivel: " + visible[0] + " x " + visible[1]);
        }
        for (String[] hidden : new String[][]{{"4,4", "8,4"}, {"4,4", "4,0"}, {"0,0", "4,0"}}) {
            MatchState s = withPositions(state, hidden[0], hidden[1]);
            assertFalse(VisibilityRules.isVisible(s, 0, ship(s, "p1_escuna_1"), CONFIG),
                    "inimigo a >3 setores deveria ser oculto: " + hidden[0] + " x " + hidden[1]);
        }
        // Simetrico: P1 ve P0 se estiver a <=3 de um navio de P1.
        MatchState s = withPositions(state, "4,4", "4,1");
        assertTrue(VisibilityRules.isVisible(s, 1, ship(s, "p0_escuna_1"), CONFIG));
        MatchState far = withPositions(state, "4,8", "4,0");
        assertFalse(VisibilityRules.isVisible(far, 1, ship(far, "p0_escuna_1"), CONFIG));
    }

    @Test
    void navioAfundadoNaoVeNemEVisivel() {
        MatchState state = withPositions(TestStates.board1v1(1L), "4,4", "4,2");
        assertTrue(VisibilityRules.isVisible(state, 0, ship(state, "p1_escuna_1"), CONFIG));
        // Alvo afundado nunca e visivel.
        MatchState sunkEnemy = state.withShip(ship(state, "p1_escuna_1").withSunk(true));
        assertFalse(VisibilityRules.isVisible(sunkEnemy, 0, ship(sunkEnemy, "p1_escuna_1"), CONFIG));
        // Aliado afundado nao concede visao.
        MatchState sunkAlly = state.withShip(ship(state, "p0_escuna_1").withSunk(true));
        assertFalse(VisibilityRules.isVisible(sunkAlly, 0, ship(sunkAlly, "p1_escuna_1"), CONFIG));
    }

    @Test
    void listasDeVisiveisRespeitamOrdemCanonicaEEstadoEMantido() {
        MatchState state = withPositions(TestStates.board1v1(1L), "4,4", "4,2");
        String hashBefore = StateHash.of(state);
        List<ShipState> visible0 = VisibilityRules.visibleShips(state, 0, CONFIG);
        assertEquals(List.of("p0_escuna_1", "p1_escuna_1"), visible0.stream().map(ShipState::id).toList());
        List<ShipState> enemies0 = VisibilityRules.visibleEnemies(state, 0, CONFIG);
        assertEquals(List.of("p1_escuna_1"), enemies0.stream().map(ShipState::id).toList());
        List<ShipState> enemies1 = VisibilityRules.visibleEnemies(state, 1, CONFIG);
        assertEquals(List.of("p0_escuna_1"), enemies1.stream().map(ShipState::id).toList());
        // Consultas nao mutam estado/hash.
        assertEquals(hashBefore, StateHash.of(state));
        assertEquals(hashBefore, StateHash.of(StateHashRoundtrip.again(state)));
    }

    @Test
    void visibilidadePorIdEValidacoes() {
        MatchState state = withPositions(TestStates.board1v1(1L), "4,4", "4,2");
        assertTrue(VisibilityRules.isVisible(state, 0, "p1_escuna_1", CONFIG));
        assertFalse(VisibilityRules.isVisible(state, 0, "navio_inexistente", CONFIG));
        assertFalse(VisibilityRules.isVisible(state, 0, (String) null, CONFIG));
        assertThrows(IllegalArgumentException.class, () -> VisibilityRules.isVisible(state, 2, "p1_escuna_1", CONFIG));
        assertThrows(IllegalArgumentException.class, () -> VisibilityRules.isVisible(state, 0, (ShipState) null, CONFIG));
    }

    /** Roundtrip pelo codec para provar que consultas nao alteram o estado serializado. */
    private static final class StateHashRoundtrip {
        static MatchState again(MatchState s) {
            return com.dsg.corsarios.core.model.MatchStateCodec.fromJson(
                    com.dsg.corsarios.core.model.MatchStateCodec.toJson(s));
        }
    }
}
