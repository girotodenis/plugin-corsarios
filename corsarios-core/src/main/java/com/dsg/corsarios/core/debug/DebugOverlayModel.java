package com.dsg.corsarios.core.debug;

import com.dsg.corsarios.core.model.MatchState;

import java.util.Objects;
import java.util.Optional;

/**
 * Modelo somente-leitura do overlay de debug (F1-P6): {@link DebugSnapshot} + navio selecionado
 * + texto deterministico pronto para exibicao (fase, rodada, jogador ativo, navio ativo, seed,
 * hash, PA/status do navio selecionado).
 *
 * <p>Core puro: sem Swing, sem I/O e sem estado mutavel; a apresentacao apenas consome
 * {@link #text()} / {@link #snapshot()}. Pode ser usado por qualquer camada de UI ou por testes.</p>
 */
public final class DebugOverlayModel {

    private final DebugSnapshot snapshot;
    private final String selectedShipId;
    private final String text;

    private DebugOverlayModel(DebugSnapshot snapshot, String selectedShipId, String text) {
        this.snapshot = snapshot;
        this.selectedShipId = selectedShipId;
        this.text = text;
    }

    /** Modelo para o estado atual e o navio selecionado (pode ser null). */
    public static DebugOverlayModel of(MatchState state, String selectedShipId) {
        Objects.requireNonNull(state, "state obrigatorio");
        DebugSnapshot snapshot = DebugSnapshot.of(state);
        String normalized = (selectedShipId == null || selectedShipId.isBlank()) ? null : selectedShipId;
        return new DebugOverlayModel(snapshot, normalized, buildText(snapshot, normalized));
    }

    /** Modelo para o estado atual sem navio selecionado. */
    public static DebugOverlayModel of(MatchState state) {
        return of(state, null);
    }

    public DebugSnapshot snapshot() {
        return snapshot;
    }

    public String selectedShipId() {
        return selectedShipId;
    }

    public Optional<DebugSnapshot.ShipDebug> selectedShip() {
        return snapshot.findShip(selectedShipId);
    }

    /** Texto multilinha deterministico do overlay (base do snapshot + selecao). */
    public String text() {
        return text;
    }

    private static String buildText(DebugSnapshot snapshot, String selectedShipId) {
        StringBuilder sb = new StringBuilder(snapshot.toText());
        if (selectedShipId == null) {
            sb.append("selecionado: -");
            return sb.toString();
        }
        Optional<DebugSnapshot.ShipDebug> found = snapshot.findShip(selectedShipId);
        if (found.isEmpty()) {
            sb.append("selecionado: ").append(selectedShipId).append(" (nao encontrado)");
            return sb.toString();
        }
        DebugSnapshot.ShipDebug ship = found.get();
        sb.append("selecionado: ").append(ship.id())
                .append(" | casco ").append(ship.hull()).append('/').append(ship.hullMax())
                .append(" | velame ").append(ship.sail()).append('/').append(ship.sailMax())
                .append(" | @").append(ship.boardPos() == null ? "-" : ship.boardPos())
                .append(" | proa ").append(ship.bowHeading().name())
                .append(" | ativado=").append(ship.activatedThisTurn())
                .append(" | afundado=").append(ship.sunk());
        if (ship.arena() != null) {
            sb.append('\n').append("  PA ").append(ship.arena().apRemaining())
                    .append('/').append(ship.arena().apMoveMax())
                    .append(" | mov ").append(ship.arena().movementSpent())
                    .append(" | brace ").append(ship.arena().braceCharges())
                    .append(" | evasao=").append(ship.arena().evasionActive())
                    .append(" | armas=").append(ship.arena().weaponFiredThisTurn());
        }
        return sb.toString();
    }
}
