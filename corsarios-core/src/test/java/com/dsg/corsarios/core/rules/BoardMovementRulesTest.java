package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.TestConfigs;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.rules.BoardMovementRules.MovementReach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardMovementRulesTest {

    private static final GameConfig CONFIG = TestConfigs.load();
    private static final int SIZE = 9;

    private static GameConfig.ShipSpec ship(String id) {
        return CONFIG.ships().get(id);
    }

    private static List<String> openBoard() {
        List<String> cells = new ArrayList<>(Arrays.asList(new String[SIZE * SIZE]));
        Collections.fill(cells, "open");
        return cells;
    }

    @Test
    void orcamentoLimitadoPeloVelameEAjustadoPeloCasco() {
        // Vetor A.3-21: Escuna base 4 / Velame 6 -> 4; Velame 4 -> 4; Velame 3 -> 3; Velame 0 -> 0.
        assertEquals(4, BoardMovementRules.moveBudget(ship("escuna"), 6));
        assertEquals(4, BoardMovementRules.moveBudget(ship("escuna"), 4));
        assertEquals(3, BoardMovementRules.moveBudget(ship("escuna"), 3));
        assertEquals(0, BoardMovementRules.moveBudget(ship("escuna"), 0));

        // Vetor A.3-22: Galeao base 2 / Velame 4 -> 2. Caravela base 3 / Velame 6 -> 3 (F1 sem Velas).
        assertEquals(2, BoardMovementRules.moveBudget(ship("galeao"), 4));
        assertEquals(3, BoardMovementRules.moveBudget(ship("caravela"), 6));
        // Pela config: cada casco usa seu boardMove quando o Velame cobre o movimento base.
        for (String id : List.of("escuna", "caravela", "fragata", "galeao")) {
            assertEquals(ship(id).boardMove(), BoardMovementRules.moveBudget(CONFIG, id, ship(id).boardMove()));
        }
    }

    @Test
    void velameNegativoEZeroNaoMovem() {
        assertEquals(0, BoardMovementRules.moveBudget(ship("escuna"), -2));
        List<MovementReach> reach = BoardMovementRules.reachableSectors(new Sector(4, 4), CONFIG, "escuna",
                0, SIZE, BoardMovementRules.passable(openBoard(), SIZE, CONFIG));
        assertTrue(reach.isEmpty());
    }

    @Test
    void movimentoEmGradeAbertaRespeitaTetoDeSetores() {
        Predicate<Sector> passable = BoardMovementRules.passable(openBoard(), SIZE, CONFIG);
        // Escuna (base 4) / Velame 6 -> orcamento 4. No canto (0,0): (0..4)^2 - 1 = 24 setores.
        List<MovementReach> fromCorner = BoardMovementRules.reachableSectors(new Sector(0, 0),
                CONFIG, "escuna", 6, SIZE, passable);
        assertEquals(24, fromCorner.size());
        assertFalse(fromCorner.stream().anyMatch(m -> m.sector().equals(new Sector(0, 0))));
        assertTrue(fromCorner.stream().anyMatch(m -> m.sector().equals(new Sector(4, 4)) && m.cost() == 4));
        assertTrue(fromCorner.stream().anyMatch(m -> m.sector().equals(new Sector(1, 1)) && m.cost() == 1));

        // Velame 2 limita o orcamento a 2: (0..2)^2 - 1 = 8 setores.
        List<MovementReach> reduced = BoardMovementRules.reachableSectors(new Sector(0, 0),
                CONFIG, "escuna", 2, SIZE, passable);
        assertEquals(8, reduced.size());
        assertTrue(reduced.stream().allMatch(m -> m.cost() <= 2));
    }

    @Test
    void ilhaEIntransponivelEObrigaDesvio() {
        List<String> board = openBoard();
        // Parede de ilhas na coluna x=1, linhas y=0..2; origem (0,0), orcamento 2 (Escuna Velame 2).
        for (int y = 0; y <= 2; y++) {
            board.set(y * SIZE + 1, "island");
        }
        Predicate<Sector> passable = BoardMovementRules.passable(board, SIZE, CONFIG);
        List<MovementReach> reach = BoardMovementRules.reachableSectors(new Sector(0, 0),
                CONFIG, "escuna", 2, SIZE, passable);
        // Alcancaveis: (0,1) custo 1 e (0,2) custo 2; nenhuma ilha e nenhum setor com x>=1
        // (contornar a parede ate y=3 custa ao menos 4).
        assertEquals(List.of(new MovementReach(new Sector(0, 1), 1), new MovementReach(new Sector(0, 2), 2)), reach);
        assertTrue(reach.stream().noneMatch(m -> board.get(m.sector().y() * SIZE + m.sector().x()).equals("island")));
    }

    @Test
    void ordenacaoPorCustoDepoisYDepoisX() {
        List<MovementReach> reach = BoardMovementRules.reachableSectors(new Sector(4, 4), CONFIG, "galeao",
                4, SIZE, BoardMovementRules.passable(openBoard(), SIZE, CONFIG));
        for (int i = 1; i < reach.size(); i++) {
            MovementReach a = reach.get(i - 1);
            MovementReach b = reach.get(i);
            boolean ordered = a.cost() < b.cost()
                    || (a.cost() == b.cost() && (a.sector().y() < b.sector().y()
                    || (a.sector().y() == b.sector().y() && a.sector().x() < b.sector().x())));
            assertTrue(ordered, "ordenacao (custo,y,x) violada entre " + a + " e " + b);
        }
    }

    @Test
    void entradasInvalidasFalham() {
        Predicate<Sector> passable = c -> true;
        assertThrows(IllegalArgumentException.class,
                () -> BoardMovementRules.reachableSectors(new Sector(9, 0), ship("escuna"), 6, SIZE, passable));
        assertThrows(IllegalArgumentException.class,
                () -> BoardMovementRules.reachableSectors(new Sector(0, 0), ship("escuna"), 6, SIZE, null));
        assertThrows(IllegalArgumentException.class,
                () -> BoardMovementRules.passable(List.of("open"), SIZE, CONFIG));
    }
}
