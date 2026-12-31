package com.dsg.corsarios.core.rng;

import com.dsg.corsarios.core.model.RngCounters;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * RNG contrafactual e deterministico por stream/counter (ADR-0012, arquitetura 06 §3).
 *
 * <p>Algoritmo explicito, sem estado interno mutavel:</p>
 * <ul>
 *   <li>{@code streamSeed = primeiros 8 bytes (big-endian) de SHA-256(seed + "|" + streamName)};</li>
 *   <li>valor cru de um consumo no counter {@code c}: {@code splitmix64(streamSeed + c)}, com
 *       adicao em complemento de dois de 64 bits (wrap-around);</li>
 *   <li>o counter de cada stream vive em {@link RngCounters} (dentro do {@code MatchState} e do
 *       {@code StateHash}); cada consumo devolve os novos contadores.</li>
 * </ul>
 *
 * <p>Consultas puras ({@link #peekLong}, {@link #rawAt}) nao consomem counters. Nao usa
 * {@code Math.random}/{@code java.util.Random}/relogio; apenas operacoes inteiras e SHA-256.</p>
 */
public final class RngService {

    private static final long GAMMA = 0x9E3779B97F4A7C15L;
    private static final long MIX_A = 0xBF58476D1CE4E5B9L;
    private static final long MIX_B = 0x94D049BB133111EBL;

    private final long seed;

    public RngService(long seed) {
        this.seed = seed;
    }

    public long seed() {
        return seed;
    }

    // ------------------------------------------------------------------ derivacao/streams

    /**
     * SplitMix64 com estado inicial embutido: dado {@code state}, devolve
     * {@code mix64(state + GAMMA)}. {@code splitmix64(0) == 0xE220A8397B1DCDAF} (vetor de
     * referencia do algoritmo publico).
     */
    public static long splitmix64(long state) {
        long z = state + GAMMA;
        z = (z ^ (z >>> 30)) * MIX_A;
        z = (z ^ (z >>> 27)) * MIX_B;
        return z ^ (z >>> 31);
    }

    /**
     * Semente do stream: primeiros 8 bytes (big-endian) do SHA-256 de {@code seed + "|" + streamName}.
     */
    public static long streamSeed(long seed, String streamName) {
        requireStream(streamName);
        String text = seed + "|" + streamName;
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(text.getBytes(StandardCharsets.UTF_8));
            long value = 0L;
            for (int i = 0; i < 8; i++) {
                value = (value << 8) | (digest[i] & 0xFFL);
            }
            return value;
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 indisponivel na JVM", e);
        }
    }

    public long streamSeed(String streamName) {
        return streamSeed(seed, streamName);
    }

    /** Valor cru contrafactual do consumo {@code counter} do stream (funcao pura). */
    public static long rawAt(long seed, String streamName, long counter) {
        if (counter < 0) {
            throw new IllegalArgumentException("counter deve ser >= 0: " + counter);
        }
        return splitmix64(streamSeed(seed, streamName) + counter);
    }

    public long rawAt(String streamName, long counter) {
        return rawAt(seed, streamName, counter);
    }

    /** Espia o proximo valor cru do stream sem consumir (consulta pura). */
    public long peekLong(String streamName, RngCounters counters) {
        Objects.requireNonNull(counters, "counters obrigatorio");
        return rawAt(seed, streamName, counters.get(streamName));
    }

    // ------------------------------------------------------------------ consumo

    public record LongDraw(long value, RngCounters counters) {
    }

    public record IntDraw(int value, RngCounters counters) {
    }

    public record ShuffleResult<T>(List<T> items, RngCounters counters) {
    }

    /** Consome 1 counter do stream e devolve o valor cru de 64 bits (signed long). */
    public LongDraw nextLong(String streamName, RngCounters counters) {
        Objects.requireNonNull(counters, "counters obrigatorio");
        long counter = counters.get(streamName);
        long value = rawAt(seed, streamName, counter);
        return new LongDraw(value, counters.withCounter(streamName, counter + 1L));
    }

    /** Consome 1 counter e devolve um inteiro nao negativo uniforme em [0, 2^31-1]. */
    public IntDraw nextInt(String streamName, RngCounters counters) {
        LongDraw draw = nextLong(streamName, counters);
        return new IntDraw((int) (draw.value() >>> 33), draw.counters());
    }

    /**
     * Inteiro uniforme em [0, bound) por amostragem com rejeicao sobre 31 bits: cada tentativa
     * consome 1 counter; tentativas rejeitadas tambem avancam o counter (deterministico).
     * {@code bound == 1} devolve 0 sem consumir counter.
     */
    public IntDraw nextInt(String streamName, int bound, RngCounters counters) {
        requireStream(streamName);
        if (bound <= 0) {
            throw new IllegalArgumentException("bound deve ser > 0: " + bound);
        }
        Objects.requireNonNull(counters, "counters obrigatorio");
        if (bound == 1) {
            return new IntDraw(0, counters);
        }
        long range = 1L << 31;
        long limit = range - (range % bound);
        RngCounters current = counters;
        while (true) {
            IntDraw draw = nextInt(streamName, current);
            current = draw.counters();
            if (draw.value() < limit) {
                return new IntDraw((int) (draw.value() % bound), current);
            }
        }
    }

    /**
     * Fisher-Yates deterministico: devolve uma NOVA lista embaralhada (nao muta a entrada).
     * Listas com 0 ou 1 elemento nao consomem counter.
     */
    public <T> ShuffleResult<T> shuffle(String streamName, List<T> items, RngCounters counters) {
        requireStream(streamName);
        Objects.requireNonNull(items, "items obrigatorio");
        Objects.requireNonNull(counters, "counters obrigatorio");
        List<T> copy = new ArrayList<>(items);
        RngCounters current = counters;
        for (int i = copy.size() - 1; i > 0; i--) {
            IntDraw draw = nextInt(streamName, i + 1, current);
            current = draw.counters();
            Collections.swap(copy, i, draw.value());
        }
        return new ShuffleResult<>(List.copyOf(copy), current);
    }

    private static void requireStream(String streamName) {
        if (streamName == null || streamName.isBlank()) {
            throw new IllegalArgumentException("nome de stream obrigatorio");
        }
    }
}
