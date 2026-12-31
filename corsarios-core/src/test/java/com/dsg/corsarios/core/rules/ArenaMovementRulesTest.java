package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.TestConfigs;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.rules.ArenaMovementRules.MovementReach;
import com.dsg.corsarios.core.rules.ArenaMovementRules.RotationResult;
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

class ArenaMovementRulesTest {

    private static final GameConfig CONFIG = TestConfigs.load();
    private static final int SIZE = 12;

    private static GameConfig.ShipSpec ship(String id) {
        return CONFIG.ships().get(id);
    }

    private static List<String> openGrid() {
        List<String> cells = new ArrayList<>(Arrays.asList(new String[SIZE * SIZE]));
        Collections.fill(cells, "open");
        return cells;
    }

    @Test
    void paTotalEPaMovimentoMaximoSeguemD5() {
        // Vetor A.3-23: Escuna 6 PA / Velame 6 -> 6/6; Fragata 6/5 -> 6/5; Caravela 5/6 -> 5/5; Galeao 4/4 -> 4/4.
        assertEquals(6, ArenaMovementRules.paTotal(ship("escuna"), 0));
        assertEquals(6, ArenaMovementRules.paMoveMax(ship("escuna"), 6, 0));
        assertEquals(6, ArenaMovementRules.paTotal(ship("fragata"), 0));
        assertEquals(5, ArenaMovementRules.paMoveMax(ship("fragata"), 5, 0));
        assertEquals(5, ArenaMovementRules.paTotal(ship("caravela"), 0));
        assertEquals(5, ArenaMovementRules.paMoveMax(ship("caravela"), 6, 0));
        assertEquals(4, ArenaMovementRules.paTotal(ship("galeao"), 0));
        assertEquals(4, ArenaMovementRules.paMoveMax(ship("galeao"), 4, 0));
        // Pela config (mesmos valores).
        assertEquals(ship("escuna").apBase(), ArenaMovementRules.paTotal(CONFIG, "escuna", 0));
        assertEquals(5, ArenaMovementRules.paMoveMax(CONFIG, "caravela", 6, 0));
    }

    @Test
    void bonusDePaNaoAumentaTetoDeMovimento() {
        // Vetor A.3-24: Escuna com Naufrago no 1o turno -> total 7, mov max 6.
        assertEquals(7, ArenaMovementRules.paTotal(ship("escuna"), 1));
        // Teto de movimento depende de PA_Base, nao do PA com bonus.
        assertEquals(6, ArenaMovementRules.paMoveMax(ship("escuna"), 6, 0));
        // Caravela: PA_Base 5, Velame 6. Com +1 PA (total 6), teto de movimento continua 5.
        assertEquals(6, ArenaMovementRules.paTotal(ship("caravela"), 1));
        assertEquals(5, ArenaMovementRules.paMoveMax(ship("caravela"), 6, 0));
    }

    @Test
    void sobrecargaReduzPaDeMovimento() {
        // Vetor A.3-24: Tiro de Corrente (Sobrecarga -2) -> total 6, mov max 4.
        assertEquals(6, ArenaMovementRules.paTotal(ship("escuna"), 0));
        assertEquals(4, ArenaMovementRules.paMoveMax(ship("escuna"), 6, 2));
        // Sobrecarga maior que Velame nao deixa o teto negativo.
        assertEquals(0, ArenaMovementRules.paMoveMax(ship("escuna"), 1, 2));
        assertEquals(0, ArenaMovementRules.paMoveMax(ship("escuna"), 6, 6));
    }

    @Test
    void argumentosInvalidosDePaFalham() {
        assertThrows(IllegalArgumentException.class, () -> ArenaMovementRules.paTotal(ship("escuna"), -1));
        assertThrows(IllegalArgumentException.class, () -> ArenaMovementRules.paMoveMax(ship("escuna"), 6, -1));
        assertThrows(IllegalArgumentException.class, () -> ArenaMovementRules.paTotal(CONFIG, "nao_existe", 0));
    }

    @Test
    void giroDe90GrausGratisNoInicioEExtrasCustam1Pa() {
        // D4: proa N; primeiro giro +90 (horario) e gratis: N -> E.
        RotationResult first = ArenaMovementRules.rotate(Direction.N, 1, false);
        assertEquals(Direction.E, first.newBow());
        assertEquals(0, first.paCost());
        assertTrue(first.freeRotationUsed());

        // Segundo giro +90 na mesma ativacao custa 1 PA: E -> S.
        RotationResult second = ArenaMovementRules.rotate(Direction.E, 1, true);
        assertEquals(Direction.S, second.newBow());
        assertEquals(1, second.paCost());
        assertTrue(second.freeRotationUsed());

        // Giro anti-horario gratis: N -> W com -90.
        RotationResult ccw = ArenaMovementRules.rotate(Direction.N, -1, false);
        assertEquals(Direction.W, ccw.newBow());
        assertEquals(0, ccw.paCost());
        assertTrue(ccw.freeRotationUsed());

        // 180 graus de uma vez: 1 quarto gratis + 1 pago = 1 PA; N -> S.
        RotationResult half = ArenaMovementRules.rotate(Direction.N, 2, false);
        assertEquals(Direction.S, half.newBow());
        assertEquals(1, half.paCost());
        assertTrue(half.freeRotationUsed());

        // 270 graus (-3): 1 gratis + 2 pagos = 2 PA; N -> E (anti-horario 270 = horario 90).
        RotationResult three = ArenaMovementRules.rotate(Direction.N, -3, false);
        assertEquals(Direction.E, three.newBow());
        assertEquals(2, three.paCost());
        assertTrue(three.freeRotationUsed());

        // Delta zero nao custa nem consome o giro gratis.
        RotationResult none = ArenaMovementRules.rotate(Direction.N, 0, false);
        assertEquals(Direction.N, none.newBow());
        assertEquals(0, none.paCost());
        assertFalse(none.freeRotationUsed());
    }

    @Test
    void giroComGratuitoJaUsadoCustaPaEmTodosOsQuartos() {
        RotationResult r = ArenaMovementRules.rotate(Direction.S, -1, true);
        assertEquals(Direction.E, r.newBow());
        assertEquals(1, r.paCost());
        assertTrue(r.freeRotationUsed());
    }

    @Test
    void movimentoEmGradeAbertaRespeitaOrcamentoEPaRestante() {
        List<String> cells = openGrid();
        Predicate<Sector> passable = ArenaMovementRules.passable(cells, SIZE, CONFIG);
        // Escuna 6 PA / Velame 6 / sem sobrecarga / PA restante 6 -> orcamento 6.
        // De (5,5), distancia Chebyshev maxima ate a borda e 6 -> todo o tabuleiro menos a origem.
        List<MovementReach> all = ArenaMovementRules.reachableCells(new Sector(5, 5),
                CONFIG, "escuna", 6, 0, 6, SIZE, passable);
        assertEquals(SIZE * SIZE - 1, all.size());
        assertFalse(all.stream().anyMatch(m -> m.cell().equals(new Sector(5, 5))));
        assertTrue(all.stream().anyMatch(m -> m.cell().equals(new Sector(11, 11)) && m.paCost() == 6));
        assertTrue(all.stream().anyMatch(m -> m.cell().equals(new Sector(6, 6)) && m.paCost() == 1));

        // Sobrecarga 4 -> PA_mov_max = min(6, 6-4) = 2; PA restante 6 -> 24 celulas (5x5 - 1).
        List<MovementReach> two = ArenaMovementRules.reachableCells(new Sector(5, 5),
                CONFIG, "escuna", 6, 4, 6, SIZE, passable);
        assertEquals(24, two.size());
        assertTrue(two.stream().allMatch(m -> m.paCost() <= 2));

        // PA restante 1 limita ainda mais que o teto de movimento: apenas 8 vizinhos.
        List<MovementReach> one = ArenaMovementRules.reachableCells(new Sector(5, 5),
                CONFIG, "escuna", 6, 0, 1, SIZE, passable);
        assertEquals(8, one.size());
        assertTrue(one.stream().allMatch(m -> m.paCost() == 1));

        // Sem PA restante ou Velame 0 nao ha movimento.
        assertTrue(ArenaMovementRules.reachableCells(new Sector(5, 5), CONFIG, "escuna", 6, 0, 0, SIZE, passable)
                .isEmpty());
        assertTrue(ArenaMovementRules.reachableCells(new Sector(5, 5), CONFIG, "escuna", 0, 0, 6, SIZE, passable)
                .isEmpty());
    }

    @Test
    void ordenacaoPorCustoDepoisYDepoisX() {
        List<MovementReach> reach = ArenaMovementRules.reachableCells(new Sector(5, 5), CONFIG, "galeao",
                4, 0, 2, SIZE, ArenaMovementRules.passable(openGrid(), SIZE, CONFIG));
        for (int i = 1; i < reach.size(); i++) {
            MovementReach a = reach.get(i - 1);
            MovementReach b = reach.get(i);
            boolean ordered = a.paCost() < b.paCost()
                    || (a.paCost() == b.paCost() && (a.cell().y() < b.cell().y()
                    || (a.cell().y() == b.cell().y() && a.cell().x() < b.cell().x())));
            assertTrue(ordered, "ordenacao (custo,y,x) violada entre " + a + " e " + b);
        }
    }

    @Test
    void ilhaBloqueiaPassagemENaoPodeSerOcupada() {
        List<String> cells = openGrid();
        // Parede de ilhas em x=6, y=4..6; origem (5,5).
        for (int y = 4; y <= 6; y++) {
            cells.set(y * SIZE + 6, "island");
        }
        Predicate<Sector> passable = ArenaMovementRules.passable(cells, SIZE, CONFIG);
        List<MovementReach> reach = ArenaMovementRules.reachableCells(new Sector(5, 5), CONFIG, "escuna",
                6, 0, 2, SIZE, passable);
        // Nenhuma ilha da parede entra; (7,5) esta a distancia 2 em linha reta, mas exige desvio
        // (custo 4: 5,5 -> 6,4/6,6 sao ilha; contorna por 6,3 ou 6,7) -> fora do orcamento 2.
        assertTrue(reach.stream().noneMatch(m -> cells.get(m.cell().y() * SIZE + m.cell().x()).equals("island")));
        assertFalse(reach.stream().anyMatch(m -> m.cell().equals(new Sector(7, 5))));
        assertTrue(reach.stream().anyMatch(m -> m.cell().equals(new Sector(6, 3)) && m.paCost() == 2));
    }

    @Test
    void entradasInvalidasDeMovimentoFalham() {
        Predicate<Sector> passable = c -> true;
        assertThrows(IllegalArgumentException.class,
                () -> ArenaMovementRules.reachableCells(new Sector(-1, 0), ship("escuna"), 6, 0, 6, SIZE, passable));
        assertThrows(IllegalArgumentException.class,
                () -> ArenaMovementRules.reachableCells(new Sector(0, 0), ship("escuna"), 6, 0, -1, SIZE, passable));
        assertThrows(IllegalArgumentException.class,
                () -> ArenaMovementRules.reachableCells(new Sector(0, 0), ship("escuna"), 6, 0, 6, SIZE, null));
    }
}
