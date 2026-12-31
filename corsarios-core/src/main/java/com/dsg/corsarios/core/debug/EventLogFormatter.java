package com.dsg.corsarios.core.debug;

import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.flow.StateHash;
import com.dsg.corsarios.core.model.MatchState;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.TreeMap;

/**
 * Formatador deterministico de eventos de dominio para debug/replay (F1-P6).
 *
 * <p>Core puro: nao faz I/O, nao imprime e nao depende de Swing/apresentacao. Devolve strings
 * deterministicas para a mesma entrada (payload ja ordenado por {@link DomainEvent}; mapas aninhados
 * tambem sao ordenados por chave). Pode ser reutilizado pelo overlay
 * de debug, pelo log de replay ou por testes de cenario.</p>
 *
 * <p>No formato textual, caracteres de controle das strings do payload sao escapados
 * (quebra de linha, retorno, tab e escapes unicode para os demais controles C0), preservando a
 * invariante de uma unica linha; no JSON o escape e o padrao JSON.</p>
 *
 * <p>Formato textual (uma linha):</p>
 * <pre>seq=&lt;n&gt; phase=&lt;FASE&gt; round=&lt;r&gt; active=&lt;J1|J2|-&gt; type=&lt;Tipo&gt; payload=&lt;k=v,...&gt; hash=&lt;sha256&gt;</pre>
 *
 * <p>Formato JSON (uma linha, chaves em ordem fixa):</p>
 * <pre>{"seq":n,"type":"...","phase":"...","round":n,"activePlayer":p,"stateHash":"...","payload":{...}}</pre>
 */
public final class EventLogFormatter {

    /** Limite de caracteres para um valor textual resumido no payload (excedente vira "..."). */
    public static final int MAX_VALUE_CHARS = 120;

    private EventLogFormatter() {
    }

    /** Linha textual deterministica do evento; se {@code stateHash} for nulo, calcula {@link StateHash#of}. */
    public static String formatLine(MatchState state, String stateHash, DomainEvent event) {
        Objects.requireNonNull(state, "state obrigatorio");
        Objects.requireNonNull(event, "event obrigatorio");
        String hash = resolveHash(state, stateHash);
        StringBuilder sb = new StringBuilder(128);
        sb.append("seq=").append(event.seq())
                .append(" phase=").append(state.phase().name())
                .append(" round=").append(state.round())
                .append(" active=").append(formatPlayer(state.activePlayer()))
                .append(" type=").append(event.type().name())
                .append(" payload=").append(summarizePayload(event.payload()))
                .append(" hash=").append(hash);
        return sb.toString();
    }

    /**
     * Linha JSON deterministica do evento (sem quebras de linha). Se {@code stateHash} for nulo,
     * calcula {@link StateHash#of}. Chaves do objeto externo e do payload em ordem fixa/ordenada.
     */
    public static String formatJsonLine(MatchState state, String stateHash, DomainEvent event) {
        Objects.requireNonNull(state, "state obrigatorio");
        Objects.requireNonNull(event, "event obrigatorio");
        String hash = resolveHash(state, stateHash);
        StringBuilder sb = new StringBuilder(160);
        sb.append("{\"seq\":").append(event.seq())
                .append(",\"type\":");
        appendJsonString(sb, event.type().name());
        sb.append(",\"phase\":");
        appendJsonString(sb, state.phase().name());
        sb.append(",\"round\":").append(state.round())
                .append(",\"activePlayer\":").append(state.activePlayer())
                .append(",\"stateHash\":");
        appendJsonString(sb, hash);
        sb.append(",\"payload\":");
        appendJsonValue(sb, event.payload());
        sb.append('}');
        return sb.toString();
    }

    /** Resumo textual deterministico do payload: {@code chave=valor} separados por ", ". */
    public static String summarizePayload(Map<String, Object> payload) {
        if (payload == null || payload.isEmpty()) {
            return "{}";
        }
        TreeMap<String, Object> sorted = new TreeMap<>(payload);
        StringBuilder sb = new StringBuilder();
        sb.append('{');
        boolean first = true;
        for (Map.Entry<String, Object> entry : sorted.entrySet()) {
            if (!first) {
                sb.append(", ");
            }
            first = false;
            sb.append(entry.getKey()).append('=').append(compactValue(entry.getValue()));
        }
        sb.append('}');
        return sb.toString();
    }

    private static String resolveHash(MatchState state, String stateHash) {
        if (stateHash == null || stateHash.isBlank()) {
            return StateHash.of(state);
        }
        return stateHash;
    }

    private static String formatPlayer(int player) {
        return (player == 0 || player == 1) ? "J" + (player + 1) : "-";
    }

    private static String compactValue(Object value) {
        if (value == null) {
            return "null";
        }
        if (value instanceof String s) {
            return truncate(sanitizeControlChars(s));
        }
        if (value instanceof Number || value instanceof Boolean) {
            return String.valueOf(value);
        }
        if (value instanceof Enum<?> e) {
            return e.name();
        }
        if (value instanceof Map<?, ?> map) {
            TreeMap<String, Object> sorted = new TreeMap<>();
            for (Map.Entry<?, ?> e : map.entrySet()) {
                sorted.put(String.valueOf(e.getKey()), e.getValue());
            }
            StringBuilder sb = new StringBuilder();
            sb.append('{');
            boolean first = true;
            for (Map.Entry<String, Object> e : sorted.entrySet()) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append(e.getKey()).append('=').append(compactValue(e.getValue()));
            }
            sb.append('}');
            return sb.toString();
        }
        if (value instanceof Iterable<?> iterable) {
            StringBuilder sb = new StringBuilder();
            sb.append('[');
            boolean first = true;
            for (Object item : iterable) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                sb.append(compactValue(item));
            }
            sb.append(']');
            return sb.toString();
        }
        if (value instanceof Object[] array) {
            StringBuilder sb = new StringBuilder();
            sb.append('[');
            for (int i = 0; i < array.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                sb.append(compactValue(array[i]));
            }
            sb.append(']');
            return sb.toString();
        }
        return truncate(sanitizeControlChars(String.valueOf(value)));
    }

    /** Sanitiza controles para manter a invariante de uma unica linha no formato textual. */
    private static String sanitizeControlChars(String s) {
        StringBuilder sb = new StringBuilder(s.length());
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        return sb.toString();
    }

    private static String truncate(String s) {
        if (s.length() <= MAX_VALUE_CHARS) {
            return s;
        }
        return s.substring(0, MAX_VALUE_CHARS - 3) + "...";
    }

    private static void appendJsonValue(StringBuilder sb, Object value) {
        if (value == null) {
            sb.append("null");
        } else if (value instanceof String s) {
            appendJsonString(sb, s);
        } else if (value instanceof Number || value instanceof Boolean) {
            sb.append(value);
        } else if (value instanceof Enum<?> e) {
            appendJsonString(sb, e.name());
        } else if (value instanceof Map<?, ?> map) {
            TreeMap<String, Object> sorted = new TreeMap<>();
            for (Map.Entry<?, ?> e : map.entrySet()) {
                sorted.put(String.valueOf(e.getKey()), e.getValue());
            }
            sb.append('{');
            boolean first = true;
            for (Map.Entry<String, Object> e : sorted.entrySet()) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                appendJsonString(sb, e.getKey());
                sb.append(':');
                appendJsonValue(sb, e.getValue());
            }
            sb.append('}');
        } else if (value instanceof Iterable<?> iterable) {
            sb.append('[');
            boolean first = true;
            for (Object item : iterable) {
                if (!first) {
                    sb.append(',');
                }
                first = false;
                appendJsonValue(sb, item);
            }
            sb.append(']');
        } else if (value instanceof Object[] array) {
            sb.append('[');
            for (int i = 0; i < array.length; i++) {
                if (i > 0) {
                    sb.append(',');
                }
                appendJsonValue(sb, array[i]);
            }
            sb.append(']');
        } else {
            appendJsonString(sb, String.valueOf(value));
        }
    }

    private static void appendJsonString(StringBuilder sb, String s) {
        sb.append('"');
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            switch (c) {
                case '"' -> sb.append("\\\"");
                case '\\' -> sb.append("\\\\");
                case '\n' -> sb.append("\\n");
                case '\r' -> sb.append("\\r");
                case '\t' -> sb.append("\\t");
                default -> {
                    if (c < 0x20) {
                        sb.append(String.format("\\u%04x", (int) c));
                    } else {
                        sb.append(c);
                    }
                }
            }
        }
        sb.append('"');
    }
}
