package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.ShipState;

import java.util.ArrayList;
import java.util.List;

/**
 * Visao tatica (D7) — subconjunto F1: um navio inimigo e visivel para o jogador consultante se
 * houver navio aliado vivo a <= {@code board.visionRadius} setores (Chebyshev) do inimigo.
 * Neblina Densa, revelacoes (Posto de Vigia/Vigia do Farol) e movimentos revelados sao F2.
 *
 * <p>Navios do proprio jogador sao sempre visiveis. Consultas sao puras: nao consomem RNG e nao
 * alteram o estado.</p>
 */
public final class VisibilityRules {

    private VisibilityRules() {
    }

    public static boolean isVisible(MatchState state, int viewerPlayer, ShipState target, GameConfig config) {
        if (state == null || target == null || config == null || config.board() == null) {
            throw new IllegalArgumentException("state, alvo e config obrigatorios");
        }
        requireViewer(viewerPlayer);
        if (target.sunk()) {
            return false;
        }
        if (target.owner() == viewerPlayer) {
            return true;
        }
        if (target.boardPos() == null || state.board() == null) {
            return false;
        }
        int radius = config.board().visionRadius();
        for (ShipState friendly : state.ships()) {
            if (friendly.owner() == viewerPlayer && friendly.alive() && friendly.boardPos() != null
                    && RangeRules.chebyshev(friendly.boardPos(), target.boardPos()) <= radius) {
                return true;
            }
        }
        return false;
    }

    public static boolean isVisible(MatchState state, int viewerPlayer, String targetShipId, GameConfig config) {
        if (state == null || targetShipId == null) {
            return false;
        }
        ShipState target = state.findShip(targetShipId).orElse(null);
        return target != null && isVisible(state, viewerPlayer, target, config);
    }

    /** Navios visiveis ao consultante, na ordem canonica de {@code state.ships()}. */
    public static List<ShipState> visibleShips(MatchState state, int viewerPlayer, GameConfig config) {
        List<ShipState> out = new ArrayList<>();
        for (ShipState ship : state.ships()) {
            if (isVisible(state, viewerPlayer, ship, config)) {
                out.add(ship);
            }
        }
        return List.copyOf(out);
    }

    /** Navios inimigos visiveis ao consultante (exclui os proprios navios). */
    public static List<ShipState> visibleEnemies(MatchState state, int viewerPlayer, GameConfig config) {
        List<ShipState> out = new ArrayList<>();
        for (ShipState ship : state.ships()) {
            if (ship.owner() != viewerPlayer && isVisible(state, viewerPlayer, ship, config)) {
                out.add(ship);
            }
        }
        return List.copyOf(out);
    }

    private static void requireViewer(int viewerPlayer) {
        if (viewerPlayer != 0 && viewerPlayer != 1) {
            throw new IllegalArgumentException("viewerPlayer deve ser 0 ou 1: " + viewerPlayer);
        }
    }
}
