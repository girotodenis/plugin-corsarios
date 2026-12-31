package com.dsg.corsarios.core.rng;

import com.dsg.corsarios.core.model.RngCounters;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RngServiceTest {

    @Test
    void splitmix64ConfereComVetoresDeReferenciaPublicos() {
        // Vetores classicos do SplitMix64 com estado inicial 0 (estado += GAMMA antes de cada mix).
        assertEquals(0xE220A8397B1DCDAFL, RngService.splitmix64(0L));
        assertEquals(0x6E789E6AA1B965F4L, RngService.splitmix64(0x9E3779B97F4A7C15L));
        assertEquals(0x06C45D188009454FL, RngService.splitmix64(uncheckedAdd(0x9E3779B97F4A7C15L,
                0x9E3779B97F4A7C15L)));
    }

    @Test
    void streamSeedUsaSha256DeSeedPipeStreamPrimeiros8BytesBigEndian() {
        // Vetores calculados independentemente a partir da especificacao ADR-0012.
        assertEquals(0x1b76bc346c58a5a8L, RngService.streamSeed(42L, "board_init"));
        assertEquals(0x5c86900f899a6431L, RngService.streamSeed(42L, "mission_spawn"));
        assertEquals(0x2f4946bdb9cb422aL, RngService.streamSeed(0L, "board_init"));
        assertEquals(RngService.streamSeed(42L, "board_init"), new RngService(42L).streamSeed("board_init"));
        assertNotEquals(RngService.streamSeed(42L, "board_init"), RngService.streamSeed(42L, "mission_spawn"));
        assertNotEquals(RngService.streamSeed(42L, "board_init"), RngService.streamSeed(43L, "board_init"));
    }

    @Test
    void goldenDeNextIntENextLongNoStreamBoardInit() {
        RngService rng = new RngService(42L);
        RngCounters counters = RngCounters.empty();

        RngService.IntDraw i0 = rng.nextInt(RngStreams.BOARD_INIT, counters);
        assertEquals(421687305, i0.value());
        assertEquals(1L, i0.counters().get(RngStreams.BOARD_INIT));

        RngService.IntDraw i1 = rng.nextInt(RngStreams.BOARD_INIT, i0.counters());
        assertEquals(87702226, i1.value());
        assertEquals(2L, i1.counters().get(RngStreams.BOARD_INIT));

        RngService.IntDraw i2 = rng.nextInt(RngStreams.BOARD_INIT, i1.counters());
        assertEquals(1948076754, i2.value());
        assertEquals(3L, i2.counters().get(RngStreams.BOARD_INIT));

        RngService.LongDraw l0 = rng.nextLong(RngStreams.BOARD_INIT, counters);
        assertEquals(0x3244E013978283C3L, l0.value());
        assertEquals(i0.value(), (int) (l0.value() >>> 33));
    }

    @Test
    void streamsSaoIndependentesEEmIntercalacaoNaoAlteraValores() {
        RngService rng = new RngService(42L);
        RngCounters c = RngCounters.empty();
        RngService.IntDraw b0 = rng.nextInt(RngStreams.BOARD_INIT, c);
        RngService.IntDraw m0 = rng.nextInt(RngStreams.MISSION_SPAWN, b0.counters());
        RngService.IntDraw b1 = rng.nextInt(RngStreams.BOARD_INIT, m0.counters());

        assertEquals(421687305, b0.value());
        assertEquals(298063505, m0.value());
        assertEquals(87702226, b1.value());
        assertEquals(2L, b1.counters().get(RngStreams.BOARD_INIT));
        assertEquals(1L, b1.counters().get(RngStreams.MISSION_SPAWN));

        // Sem intercalar, board_init produz a mesma sequencia.
        RngCounters isolated = RngCounters.empty();
        RngService.IntDraw a0 = rng.nextInt(RngStreams.BOARD_INIT, isolated);
        RngService.IntDraw a1 = rng.nextInt(RngStreams.BOARD_INIT, a0.counters());
        assertEquals(b0.value(), a0.value());
        assertEquals(b1.value(), a1.value());
    }

    @Test
    void contrafactualPorCounterPermiteReproduzirDeQualquerPonto() {
        RngService rng = new RngService(42L);
        RngCounters c1 = RngCounters.empty().withCounter(RngStreams.BOARD_INIT, 1);
        RngCounters c2 = RngCounters.empty().withCounter(RngStreams.BOARD_INIT, 2);
        assertEquals(87702226, rng.nextInt(RngStreams.BOARD_INIT, c1).value());
        assertEquals(1948076754, rng.nextInt(RngStreams.BOARD_INIT, c2).value());
        assertEquals(RngService.rawAt(42L, RngStreams.BOARD_INIT, 1), rng.rawAt(RngStreams.BOARD_INIT, 1));
        // Mesma seed/stream/counter em outra instancia = mesmo valor.
        assertEquals(rng.nextInt(RngStreams.BOARD_INIT, c1).value(),
                new RngService(42L).nextInt(RngStreams.BOARD_INIT, c1).value());
        // Seed diferente muda o valor.
        assertNotEquals(rng.nextInt(RngStreams.BOARD_INIT, c1).value(),
                new RngService(43L).nextInt(RngStreams.BOARD_INIT, c1).value());
    }

    @Test
    void consultaPeekNaoConsomeCounter() {
        RngService rng = new RngService(42L);
        RngCounters empty = RngCounters.empty();
        long peeked = rng.peekLong(RngStreams.BOARD_INIT, empty);
        assertEquals(RngCounters.empty(), empty);
        RngService.LongDraw draw = rng.nextLong(RngStreams.BOARD_INIT, empty);
        assertEquals(peeked, draw.value());
        assertEquals(0x3244E013978283C3L, peeked);
    }

    @Test
    void nextIntComBoundRespeitaIntervaloEDeterminismo() {
        RngService rng = new RngService(42L);
        // Golden: primeiro nextInt(bound=6) do board_init = 3, consome 1 counter.
        RngService.IntDraw first = rng.nextInt(RngStreams.BOARD_INIT, 6, RngCounters.empty());
        assertEquals(3, first.value());
        assertEquals(1L, first.counters().get(RngStreams.BOARD_INIT));
        // bound == 1 devolve 0 sem consumir counter.
        RngService.IntDraw one = rng.nextInt(RngStreams.BOARD_INIT, 1, RngCounters.empty());
        assertEquals(0, one.value());
        assertEquals(RngCounters.empty(), one.counters());

        // Muitos sorteios: sempre dentro de [0, bound) e reprodutiveis.
        for (int bound : new int[]{2, 3, 6, 10, 100, 9999}) {
            RngCounters c = RngCounters.empty();
            List<Integer> seq1 = new ArrayList<>();
            for (int i = 0; i < 200; i++) {
                RngService.IntDraw d = rng.nextInt(RngStreams.BOARD_INIT, bound, c);
                c = d.counters();
                assertTrue(d.value() >= 0 && d.value() < bound, "valor fora de [0," + bound + "): " + d.value());
                seq1.add(d.value());
            }
            RngCounters c2 = RngCounters.empty();
            List<Integer> seq2 = new ArrayList<>();
            for (int i = 0; i < 200; i++) {
                RngService.IntDraw d = rng.nextInt(RngStreams.BOARD_INIT, bound, c2);
                c2 = d.counters();
                seq2.add(d.value());
            }
            assertEquals(seq1, seq2);
            assertEquals(c, c2);
        }
        assertThrows(IllegalArgumentException.class,
                () -> rng.nextInt(RngStreams.BOARD_INIT, 0, RngCounters.empty()));
        assertThrows(IllegalArgumentException.class,
                () -> rng.nextInt(RngStreams.BOARD_INIT, -5, RngCounters.empty()));
    }

    @Test
    void shuffleGoldenENaoMutaListaOriginal() {
        RngService rng = new RngService(42L);
        List<String> input = List.of("A", "B", "C", "D", "E");
        RngService.ShuffleResult<String> result = rng.shuffle(RngStreams.BOARD_INIT, input, RngCounters.empty());
        assertEquals(List.of("D", "B", "E", "C", "A"), result.items());
        assertEquals(4L, result.counters().get(RngStreams.BOARD_INIT));
        assertEquals(List.of("A", "B", "C", "D", "E"), input, "entrada nao pode ser mutada");
        assertThrows(UnsupportedOperationException.class, () -> result.items().add("X"));

        RngService.ShuffleResult<Integer> mission = rng.shuffle(RngStreams.MISSION_SPAWN,
                List.of(1, 2, 3, 4), RngCounters.empty());
        assertEquals(List.of(4, 1, 3, 2), mission.items());
        assertEquals(3L, mission.counters().get(RngStreams.MISSION_SPAWN));

        // Listas triviais nao consomem counter.
        RngService.ShuffleResult<String> empty = rng.shuffle(RngStreams.BOARD_INIT, List.of(), RngCounters.empty());
        assertTrue(empty.items().isEmpty());
        assertEquals(RngCounters.empty(), empty.counters());
        RngService.ShuffleResult<String> single = rng.shuffle(RngStreams.BOARD_INIT, List.of("A"),
                RngCounters.empty());
        assertEquals(List.of("A"), single.items());
        assertEquals(RngCounters.empty(), single.counters());
    }

    @Test
    void countersSaoOrdenadosCanonicamenteEValidados() {
        RngCounters reversed = new RngCounters(new java.util.LinkedHashMap<>(Map.of(
                "mission_spawn", 3L, "board_init", 2L, "z", 9L, "a", 1L)));
        assertEquals(List.of("a", "board_init", "mission_spawn", "z"), List.copyOf(reversed.counters().keySet()));

        // Contador zero equivale a stream ausente.
        RngCounters zero = RngCounters.empty().withCounter("board_init", 0L);
        assertEquals(RngCounters.empty(), zero);
        assertEquals(0L, zero.get("board_init"));
        assertEquals(1L, RngCounters.empty().increment("board_init").get("board_init"));

        assertThrows(IllegalArgumentException.class, () -> RngCounters.empty().withCounter("board_init", -1L));
        assertThrows(IllegalArgumentException.class, () -> RngCounters.empty().get(" "));
        assertThrows(IllegalArgumentException.class, () -> new RngCounters(Map.of("board_init", -3L)));
    }

    @Test
    void nextIntComBoundForcaRejeicaoEAvancaCounterNaTentativaRejeitada() {
        // bound = 2^30 + 1 = 1073741825. Faixa de 31 bits = 2^31; sobra = 2^31 %% bound = 1073741823;
        // limite de aceitacao = 2^31 - 1073741823 = 1073741825 (metade da faixa).
        int bound = (1 << 30) + 1;
        long limit = 1_073_741_825L;
        // Com seed 42 / board_init: counter 2 produz 1948076754 (>= limite -> REJEITADO, avanca para 3);
        // counter 3 produz 1014659531 (< limite -> aceito; valor = 1014659531 %% bound = 1014659531).
        RngCounters start = RngCounters.empty().withCounter(RngStreams.BOARD_INIT, 2L);
        RngService.IntDraw draw = new RngService(42L).nextInt(RngStreams.BOARD_INIT, bound, start);
        long rejectedAttempt = RngService.rawAt(42L, RngStreams.BOARD_INIT, 2L) >>> 33;
        long acceptedAttempt = RngService.rawAt(42L, RngStreams.BOARD_INIT, 3L) >>> 33;
        assertTrue(rejectedAttempt >= limit, "vetor deve forcar rejeicao na 1a tentativa");
        assertTrue(acceptedAttempt < limit, "vetor deve aceitar na 2a tentativa");
        assertEquals(1_014_659_531L, acceptedAttempt);
        assertEquals(acceptedAttempt, draw.value());
        assertEquals(4L, draw.counters().get(RngStreams.BOARD_INIT),
                "counter avanca tambem na tentativa rejeitada (2 -> 3 rejeitada -> 4)");
        // Repetir da mesma origem e deterministico.
        RngService.IntDraw again = new RngService(42L).nextInt(RngStreams.BOARD_INIT, bound, start);
        assertEquals(draw.value(), again.value());
        assertEquals(draw.counters(), again.counters());
    }

    @Test
    void entradasInvalidasFalham() {
        RngService rng = new RngService(1L);
        assertThrows(IllegalArgumentException.class, () -> RngService.streamSeed(1L, ""));
        assertThrows(IllegalArgumentException.class, () -> RngService.streamSeed(1L, null));
        assertThrows(IllegalArgumentException.class, () -> RngService.rawAt(1L, "board_init", -1L));
        assertThrows(IllegalArgumentException.class, () -> rng.nextInt(" ", RngCounters.empty()));
        assertThrows(NullPointerException.class, () -> rng.nextLong(RngStreams.BOT, null));
    }

    private static long uncheckedAdd(long a, long b) {
        return a + b;
    }
}
