package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.model.FleetEntry;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.ShipState;

/**
 * Verificacao de fim de partida (CA-F1-08 / GDD §4.5-4.6):
 *
 * <ul>
 *   <li>frota inimiga (P1) reduzida a 0 navios vivos &rarr; {@code VICTORY} (winner 0);</li>
 *   <li>frota propria (P0) reduzida a 0 navios vivos &rarr; {@code DEFEAT} (winner 1);</li>
 *   <li>as duas frotas globais reduzidas a 0 no mesmo evento &rarr; {@code DRAW} (winner 2);</li>
 *   <li>caso contrario &rarr; {@code NONE} (winner -1).</li>
 * </ul>
 *
 * <p>{@code result} e expresso do ponto de vista de P0 (VICTORY/DEFEAT/DRAW/NONE) e {@code winner}
 * e o indice do jogador vencedor (0/1), 2 para empate ou -1 em andamento. A avaliacao so considera
 * frotas ja montadas (em FLEET_BUILD/BOARD_SETUP retorna NONE) e conta navios vivos das frotas
 * (entradas de {@code fleets} cujo {@code ShipState} exista e nao esteja afundado). O fim/empate
 * da arena (ARENA_HARVEST) e distinto do empate da partida: a partida so termina quando as frotas
 * globais chegam a 0.</p>
 */
public final class VictoryChecker {

    public enum ResultType {
        VICTORY,
        DEFEAT,
        DRAW,
        NONE
    }

    public static final String REASON_ENEMY_FLEET_DESTROYED = "FROTA_INIMIGA_ANULADA";
    public static final String REASON_OWN_FLEET_DESTROYED = "FROTA_PROPRIA_ANULADA";
    public static final String REASON_BOTH_FLEETS_DESTROYED = "AMBAS_AS_FROTAS_ANULADAS";

    /** Resultado da avaliacao: {@code result} (visao P0), {@code winner} (-1/0/1/2) e {@code reason}. */
    public record VictoryEvaluation(ResultType result, int winner, String reason) {
        public VictoryEvaluation {
            if (result == null) {
                throw new IllegalArgumentException("result obrigatorio");
            }
            if (winner < -1 || winner > 2) {
                throw new IllegalArgumentException("winner invalido: " + winner);
            }
        }

        public boolean matchEnded() {
            return result != ResultType.NONE;
        }
    }

    private VictoryChecker() {
    }

    public static VictoryEvaluation evaluate(MatchState state) {
        if (state == null) {
            throw new IllegalArgumentException("state obrigatorio");
        }
        if (state.phase() == MatchPhase.FLEET_BUILD || state.phase() == MatchPhase.BOARD_SETUP) {
            return new VictoryEvaluation(ResultType.NONE, -1, null);
        }
        int alive0 = aliveShips(state, 0);
        int alive1 = aliveShips(state, 1);
        if (alive0 == 0 && alive1 == 0) {
            return new VictoryEvaluation(ResultType.DRAW, 2, REASON_BOTH_FLEETS_DESTROYED);
        }
        if (alive1 == 0) {
            return new VictoryEvaluation(ResultType.VICTORY, 0, REASON_ENEMY_FLEET_DESTROYED);
        }
        if (alive0 == 0) {
            return new VictoryEvaluation(ResultType.DEFEAT, 1, REASON_OWN_FLEET_DESTROYED);
        }
        return new VictoryEvaluation(ResultType.NONE, -1, null);
    }

    /** Numero de navios vivos na frota do jogador (entradas de fleet com ShipState vivo). */
    public static int aliveShips(MatchState state, int player) {
        if (state == null) {
            throw new IllegalArgumentException("state obrigatorio");
        }
        if (player != 0 && player != 1) {
            throw new IllegalArgumentException("jogador invalido: " + player);
        }
        int count = 0;
        for (FleetEntry entry : state.fleetOf(player)) {
            ShipState ship = state.findShip(entry.shipId()).orElse(null);
            if (ship != null && ship.alive()) {
                count++;
            }
        }
        return count;
    }
}
