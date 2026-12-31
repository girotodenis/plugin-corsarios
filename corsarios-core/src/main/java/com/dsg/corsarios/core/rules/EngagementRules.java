package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.model.BoardState;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * D11/D20 — regras de engajamento no tabuleiro.
 *
 * <p>{@link #canDeclare}: o navio atacante precisa estar vivo e posicionado e ter ao menos um
 * navio inimigo vivo a <= {@code board.engagementDeclareRadius} setores (Chebyshev).
 * {@link #participants}: todos os navios vivos dos dois lados a <=
 * {@code board.engagementPullRadius} setores do atacante, inclusive o atacante (distancia 0).
 * {@link #preview}: mesma regra de {@code participants}, filtrada pela visao do consultante
 * ({@link VisibilityRules}), com a distancia individual de cada candidato e o setor de contato
 * (cujo {@code blueprintId} herda os obstaculos/bioma da arena). Consulta pura: nao consome RNG
 * e nao altera o estado.</p>
 */
public final class EngagementRules {

    /** Candidato a participante da arena, com a distancia (0/1/2...) ateh o setor de contato. */
    public record Candidate(String shipId, int owner, int distance) {
        public Candidate {
            if (shipId == null || shipId.isBlank()) {
                throw new IllegalArgumentException("shipId obrigatorio");
            }
            if (owner != 0 && owner != 1) {
                throw new IllegalArgumentException("owner deve ser 0 ou 1: " + owner);
            }
            if (distance < 0) {
                throw new IllegalArgumentException("distancia nao pode ser negativa: " + distance);
            }
        }
    }

    /**
     * Previa de engajamento (F3/D20). {@code hiddenWarning} e reservado para F2/Neblina Densa;
     * na F1 e sempre {@code false}.
     */
    public record EngagementPreview(String attackerShipId, Sector contactSector, String blueprintId,
                                    Map<Integer, List<Candidate>> participantsByPlayer, boolean hiddenWarning) {
        public EngagementPreview {
            if (attackerShipId == null || attackerShipId.isBlank()) {
                throw new IllegalArgumentException("attackerShipId obrigatorio");
            }
            if (contactSector == null) {
                throw new IllegalArgumentException("contactSector obrigatorio");
            }
            if (blueprintId == null || blueprintId.isBlank()) {
                throw new IllegalArgumentException("blueprintId obrigatorio");
            }
            LinkedHashMap<Integer, List<Candidate>> copy = new LinkedHashMap<>();
            copy.put(0, participantsByPlayer != null && participantsByPlayer.get(0) != null
                    ? List.copyOf(participantsByPlayer.get(0)) : List.of());
            copy.put(1, participantsByPlayer != null && participantsByPlayer.get(1) != null
                    ? List.copyOf(participantsByPlayer.get(1)) : List.of());
            participantsByPlayer = Collections.unmodifiableMap(copy);
        }

        public int countFor(int player) {
            if (player != 0 && player != 1) {
                throw new IllegalArgumentException("jogador invalido: " + player);
            }
            return participantsByPlayer.get(player).size();
        }

        /** Todos os candidatos em ordem deterministica (distancia, shipId). */
        public List<Candidate> allCandidates() {
            List<Candidate> all = new ArrayList<>();
            all.addAll(participantsByPlayer.get(0));
            all.addAll(participantsByPlayer.get(1));
            all.sort(Comparator.comparingInt(Candidate::distance).thenComparing(Candidate::shipId));
            return List.copyOf(all);
        }
    }

    private EngagementRules() {
    }

    /** O navio atacante pode declarar engajamento? (existe inimigo vivo a <= raio de declaracao) */
    public static boolean canDeclare(MatchState state, String attackerId, GameConfig config) {
        if (state == null || config == null || config.board() == null) {
            throw new IllegalArgumentException("state e config obrigatorios");
        }
        if (attackerId == null || state.board() == null) {
            return false;
        }
        ShipState attacker = state.findShip(attackerId).orElse(null);
        if (attacker == null || attacker.sunk() || attacker.boardPos() == null) {
            return false;
        }
        int radius = config.board().engagementDeclareRadius();
        for (ShipState other : state.ships()) {
            if (other.owner() != attacker.owner() && other.alive() && other.boardPos() != null
                    && RangeRules.chebyshev(attacker.boardPos(), other.boardPos()) <= radius) {
                return true;
            }
        }
        return false;
    }

    /**
     * Participantes reais (sem filtro de visao): navios vivos dos dois lados a <=
     * {@code engagementPullRadius} setores do atacante, inclusive o atacante. Ordenados por
     * (distancia, shipId).
     */
    public static List<Candidate> participants(MatchState state, String attackerId, GameConfig config) {
        if (state == null || config == null || config.board() == null) {
            throw new IllegalArgumentException("state e config obrigatorios");
        }
        if (state.board() == null) {
            throw new IllegalArgumentException("tabuleiro ausente no estado");
        }
        ShipState attacker = state.findShip(attackerId)
                .orElseThrow(() -> new IllegalArgumentException("navio atacante inexistente: " + attackerId));
        if (attacker.sunk() || attacker.boardPos() == null) {
            throw new IllegalArgumentException("navio atacante sem posicao ou afundado: " + attackerId);
        }
        int radius = config.board().engagementPullRadius();
        List<Candidate> out = new ArrayList<>();
        for (ShipState other : state.ships()) {
            if (!other.alive() || other.boardPos() == null) {
                continue;
            }
            int distance = RangeRules.chebyshev(attacker.boardPos(), other.boardPos());
            if (distance <= radius) {
                out.add(new Candidate(other.id(), other.owner(), distance));
            }
        }
        out.sort(Comparator.comparingInt(Candidate::distance).thenComparing(Candidate::shipId));
        return List.copyOf(out);
    }

    /**
     * Previa de engajamento (D20/F3): participantes filtrados pela visao de {@code viewerPlayer},
     * com distancia individual por candidato, setor de contato e blueprint herdado. Somente
     * leitura; nao consome RNG; {@code hiddenWarning=false} na F1 (reservado para F2).
     */
    public static EngagementPreview preview(MatchState state, String attackerId, int viewerPlayer, GameConfig config) {
        if (state == null || config == null || config.board() == null) {
            throw new IllegalArgumentException("state e config obrigatorios");
        }
        if (viewerPlayer != 0 && viewerPlayer != 1) {
            throw new IllegalArgumentException("viewerPlayer deve ser 0 ou 1: " + viewerPlayer);
        }
        BoardState board = state.board();
        if (board == null) {
            throw new IllegalArgumentException("tabuleiro ausente no estado");
        }
        ShipState attacker = state.findShip(attackerId)
                .orElseThrow(() -> new IllegalArgumentException("navio atacante inexistente: " + attackerId));
        if (attacker.sunk() || attacker.boardPos() == null) {
            throw new IllegalArgumentException("navio atacante sem posicao ou afundado: " + attackerId);
        }
        List<Candidate> all = participants(state, attackerId, config);
        List<Candidate> p0 = new ArrayList<>();
        List<Candidate> p1 = new ArrayList<>();
        for (Candidate candidate : all) {
            ShipState ship = state.findShip(candidate.shipId())
                    .orElseThrow(() -> new IllegalStateException("candidato inexistente: " + candidate.shipId()));
            if (!VisibilityRules.isVisible(state, viewerPlayer, ship, config)) {
                continue;
            }
            if (candidate.owner() == 0) {
                p0.add(candidate);
            } else {
                p1.add(candidate);
            }
        }
        LinkedHashMap<Integer, List<Candidate>> byPlayer = new LinkedHashMap<>();
        byPlayer.put(0, List.copyOf(p0));
        byPlayer.put(1, List.copyOf(p1));
        Sector contact = attacker.boardPos();
        // hiddenWarning: reservado para Neblina Densa (F2); na F1 nao existe ocultacao no raio 2.
        return new EngagementPreview(attackerId, contact, board.blueprintAt(contact), byPlayer, false);
    }
}
