package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.TestConfigs;
import com.dsg.corsarios.core.config.TestStates;
import com.dsg.corsarios.core.flow.StateHash;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.EngagementRules.Candidate;
import com.dsg.corsarios.core.rules.EngagementRules.EngagementPreview;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EngagementRulesTest {

    private static final GameConfig CONFIG = TestStates.CONFIG;

    private static MatchState place(MatchState state, String shipId, int x, int y) {
        ShipState ship = state.findShip(shipId).orElseThrow();
        return state.withShip(ship.withBoardPos(new Sector(x, y), ship.bowHeading()));
    }

    /**
     * Estado geometrico de referencia (seed 1, iniciativa 0):
     * P0: p0_escuna_1 em (4,4) [contato, d0], p0_escuna_2 em (6,6) [d2], p0_escuna_3 em (7,4) [d3, fora].
     * P1: p1_escuna_1 em (4,3) [d1], p1_escuna_2 em (4,1) [d3, fora].
     */
    private static MatchState referenceState() {
        MatchState s = TestStates.startBoard(1L,
                List.of(TestStates.escuna(), TestStates.escuna(), TestStates.escuna()),
                List.of(TestStates.escuna(), TestStates.escuna()));
        s = place(s, "p0_escuna_1", 4, 4);
        s = place(s, "p0_escuna_2", 6, 6);
        s = place(s, "p0_escuna_3", 7, 4);
        s = place(s, "p1_escuna_1", 4, 3);
        s = place(s, "p1_escuna_2", 4, 1);
        return s;
    }

    @Test
    void canDeclareExigeInimigoDentroDoRaioDeDeclaracaoDaConfig() {
        MatchState s = referenceState(); // p1_escuna_1 a 1 setor (4,3)-(4,4)
        assertTrue(EngagementRules.canDeclare(s, "p0_escuna_1", CONFIG));
        // Afasta o inimigo para 2 setores: deixa de poder declarar.
        MatchState far = place(s, "p1_escuna_1", 4, 2);
        assertFalse(EngagementRules.canDeclare(far, "p0_escuna_1", CONFIG));
        // Adjacencia diagonal tambem conta (Chebyshev = 1).
        MatchState diag = place(s, "p1_escuna_1", 5, 5);
        assertTrue(EngagementRules.canDeclare(diag, "p0_escuna_1", CONFIG));
        // Raio vem da config (se o config declarar 0, nao declara nem a 1 setor).
        GameConfig raioZero = TestConfigs.withBoardRadii(CONFIG, 3, 0, 2);
        assertFalse(EngagementRules.canDeclare(s, "p0_escuna_1", raioZero));
        // Navio inexistente/nulo/afundado: nao declara.
        assertFalse(EngagementRules.canDeclare(s, "nao_existe", CONFIG));
        assertFalse(EngagementRules.canDeclare(s, null, CONFIG));
        MatchState sunk = s.withShip(s.findShip("p0_escuna_1").orElseThrow().withSunk(true));
        assertFalse(EngagementRules.canDeclare(sunk, "p0_escuna_1", CONFIG));
    }

    @Test
    void participantsIncluiAtacanteDosDoisLadosAteRaio2EExcluiA3() {
        List<Candidate> participants = EngagementRules.participants(referenceState(), "p0_escuna_1", CONFIG);
        assertEquals(List.of(
                new Candidate("p0_escuna_1", 0, 0),
                new Candidate("p1_escuna_1", 1, 1),
                new Candidate("p0_escuna_2", 0, 2)), participants);
        assertFalse(participants.stream().anyMatch(c -> c.shipId().equals("p0_escuna_3")));
        assertFalse(participants.stream().anyMatch(c -> c.shipId().equals("p1_escuna_2")));
        // Raio de puxada vem da config: com raio 1, o aliado a 2 setores fica de fora.
        GameConfig raio1 = TestConfigs.withBoardRadii(CONFIG, 3, 1, 1);
        assertEquals(List.of(
                new Candidate("p0_escuna_1", 0, 0),
                new Candidate("p1_escuna_1", 1, 1)), EngagementRules.participants(referenceState(), "p0_escuna_1", raio1));
    }

    @Test
    void previewRetornaContadoresContatoBlueprintEDistanciaPorCandidato() {
        MatchState s = referenceState();
        EngagementPreview preview = EngagementRules.preview(s, "p0_escuna_1", 0, CONFIG);
        assertEquals("p0_escuna_1", preview.attackerShipId());
        assertEquals(new Sector(4, 4), preview.contactSector());
        assertEquals("bp_lighthouse", preview.blueprintId(), "contato herda o blueprint do setor");
        assertEquals(2, preview.countFor(0), "voce leva 2 (atacante + aliado a 2)");
        assertEquals(1, preview.countFor(1), "inimigo leva 1");
        assertEquals(List.of(
                new Candidate("p0_escuna_1", 0, 0),
                new Candidate("p0_escuna_2", 0, 2)), preview.participantsByPlayer().get(0));
        assertEquals(List.of(new Candidate("p1_escuna_1", 1, 1)), preview.participantsByPlayer().get(1));
        assertEquals(List.of(
                new Candidate("p0_escuna_1", 0, 0),
                new Candidate("p1_escuna_1", 1, 1),
                new Candidate("p0_escuna_2", 0, 2)), preview.allCandidates());
        assertFalse(preview.hiddenWarning(), "F1: sem Neblina Densa, aviso reservado e false");
        assertTrue(preview.participantsByPlayer().containsKey(0));
        assertTrue(preview.participantsByPlayer().containsKey(1));
    }

    @Test
    void previewIgualAParticipantesParaOAtacanteEmVisaoNormal() {
        MatchState s = referenceState();
        List<Candidate> real = EngagementRules.participants(s, "p0_escuna_1", CONFIG);
        EngagementPreview preview = EngagementRules.preview(s, "p0_escuna_1", 0, CONFIG);
        assertEquals(real, preview.allCandidates(), "em visao normal, previa = participantes reais");
        // Distancia individual de cada candidato (0, 1, 2).
        assertEquals(0, real.get(0).distance());
        assertEquals(1, real.get(1).distance());
        assertEquals(2, real.get(2).distance());
    }

    @Test
    void previewFiltraPelaVisaoDoConsultante() {
        // Para o ponto de vista do inimigo (viewerPlayer=1), com os navios de P1 longe (>3 setores),
        // os participantes de P0 nao sao visiveis e nao entram na contagem da previa.
        MatchState s = referenceState();
        s = place(s, "p1_escuna_1", 0, 8);
        s = place(s, "p1_escuna_2", 0, 7);
        EngagementPreview preview = EngagementRules.preview(s, "p0_escuna_1", 1, CONFIG);
        assertEquals(0, preview.countFor(0));
        assertEquals(0, preview.countFor(1));
        assertTrue(preview.allCandidates().isEmpty());
        // Participantes reais (sem filtro de visao): os 2 navios de P0 no raio 2 de (4,4)
        // (os navios de P1 foram afastados para (0,8)/(0,7), fora do raio 2).
        assertEquals(2, EngagementRules.participants(s, "p0_escuna_1", CONFIG).size());
        assertFalse(preview.hiddenWarning());
    }

    @Test
    void previewEConsultaPuraNaoMutaEstadoNemConsomeRng() {
        MatchState s = referenceState();
        String hash = StateHash.of(s);
        var counters = s.rngCounters();
        EngagementPreview first = EngagementRules.preview(s, "p0_escuna_1", 0, CONFIG);
        EngagementPreview second = EngagementRules.preview(s, "p0_escuna_1", 0, CONFIG);
        assertEquals(first, second);
        assertEquals(hash, StateHash.of(s));
        assertEquals(counters, s.rngCounters());
        assertEquals("bp_lighthouse", s.board().blueprintAt(new Sector(4, 4)));
        // Setor de contato em outro ponto usa o blueprint daquele setor (heranca via sectorBlueprint).
        MatchState outro = place(s, "p0_escuna_1", 0, 0);
        outro = place(outro, "p0_escuna_2", 1, 1);
        EngagementPreview p2 = EngagementRules.preview(outro, "p0_escuna_1", 0, CONFIG);
        assertEquals(new Sector(0, 0), p2.contactSector());
        assertEquals(outro.board().blueprintAt(new Sector(0, 0)), p2.blueprintId());
    }

    @Test
    void entradasInvalidasFalham() {
        MatchState s = referenceState();
        assertThrows(IllegalArgumentException.class,
                () -> EngagementRules.participants(s, "inexistente", CONFIG));
        assertThrows(IllegalArgumentException.class,
                () -> EngagementRules.preview(s, "p0_escuna_1", 2, CONFIG));
        assertThrows(IllegalArgumentException.class,
                () -> EngagementRules.preview(s, "p0_escuna_1", 0, null));
    }
}
