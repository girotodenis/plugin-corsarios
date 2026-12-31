package com.dsg.corsarios.core.debug;

import com.dsg.corsarios.core.flow.StateHash;
import com.dsg.corsarios.core.model.ArenaEdge;
import com.dsg.corsarios.core.model.ArenaShipState;
import com.dsg.corsarios.core.model.ArenaState;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.MatchStats;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Snapshot somente-leitura e imutavel do estado para overlay de debug (F1-P6).
 *
 * <p>Core puro: sem Swing, sem I/O, sem referencias ao {@link MatchState} original. Reune fase,
 * rodada, jogador/navio ativo, seed, {@code StateHash}, resultado/motivo, contagens de frota,
 * estatisticas e o status de cada navio (incluindo PA/Brace/Evasao/armas na arena). A ordem das
 * listas segue a ordem canonica do estado (P0 depois P1, roster da arena), garantindo texto
 * deterministico.</p>
 */
public record DebugSnapshot(
        long seed,
        String mapId,
        MatchPhase phase,
        int round,
        int activePlayer,
        String activeShipId,
        long eventSeq,
        String stateHash,
        int winner,
        String endReason,
        int fleetCountP0,
        int fleetCountP1,
        MatchStats stats,
        List<ShipDebug> ships,
        ArenaDebug arena
) {

    /** Status de um navio no tabuleiro + (quando participa) seu runtime de arena. */
    public record ShipDebug(
            String id,
            int owner,
            String classId,
            String name,
            int hull,
            int hullMax,
            int sail,
            int sailMax,
            Sector boardPos,
            Direction bowHeading,
            boolean activatedThisTurn,
            boolean movedThisActivation,
            boolean sunk,
            List<String> missionBonuses,
            List<String> weaponIds,
            List<String> skillIds,
            ArenaShipDebug arena
    ) {
        public ShipDebug {
            missionBonuses = missionBonuses == null ? List.of() : List.copyOf(missionBonuses);
            weaponIds = weaponIds == null ? List.of() : List.copyOf(weaponIds);
            skillIds = skillIds == null ? List.of() : List.copyOf(skillIds);
        }
    }

    /** Runtime de um navio participante da arena (PA, Brace, Evasao, armas por turno). */
    public record ArenaShipDebug(
            Sector pos,
            Direction bow,
            int apRemaining,
            int apMoveMax,
            int movementSpent,
            int apBonus,
            int overload,
            boolean freeRotationUsed,
            boolean evasionUsedThisTurn,
            boolean evasionActive,
            int braceCharges,
            boolean activatedThisTurn,
            List<Boolean> weaponFiredThisTurn
    ) {
        public ArenaShipDebug {
            weaponFiredThisTurn = weaponFiredThisTurn == null ? List.of() : List.copyOf(weaponFiredThisTurn);
        }
    }

    /**
     * Metadados da arena quando {@code MatchState.arena} esta presente (copiado integralmente pelo
     * snapshot); na F1 o estado mantem {@code arena=null} fora de ARENA_DEPLOY/ARENA_TURNS/ARENA_HARVEST.
     */
    public record ArenaDebug(
            String blueprintId,
            Sector sourceSector,
            int size,
            int attackerPlayer,
            int defenderPlayer,
            ArenaEdge defenderEdge,
            int deploymentIndex,
            int deploymentOrderSize,
            int activePlayer,
            int round,
            int turnsTaken
    ) {
    }

    public DebugSnapshot {
        Objects.requireNonNull(mapId, "mapId obrigatorio");
        Objects.requireNonNull(phase, "phase obrigatoria");
        Objects.requireNonNull(stateHash, "stateHash obrigatorio");
        stats = stats == null ? MatchStats.empty() : stats;
        ships = ships == null ? List.of() : List.copyOf(ships);
    }

    /** Constroi o snapshot somente-leitura a partir do estado atual (calcula o StateHash). */
    public static DebugSnapshot of(MatchState state) {
        Objects.requireNonNull(state, "state obrigatorio");
        ArenaState arena = state.arena();
        ArenaDebug arenaDebug = null;
        if (arena != null) {
            arenaDebug = new ArenaDebug(arena.blueprintId(), arena.sourceSector(), arena.size(),
                    arena.attackerPlayer(), arena.defenderPlayer(), arena.defenderEdge(),
                    arena.deploymentIndex(), arena.deploymentOrder().size(), arena.activePlayer(),
                    arena.round(), arena.turnsTaken());
        }
        List<ShipDebug> shipDebugs = new ArrayList<>(state.ships().size());
        for (ShipState ship : state.ships()) {
            ArenaShipDebug arenaShipDebug = null;
            if (arena != null) {
                Optional<ArenaShipState> found = arena.findShip(ship.id());
                if (found.isPresent()) {
                    ArenaShipState a = found.get();
                    arenaShipDebug = new ArenaShipDebug(a.pos(), a.bow(), a.apRemaining(), a.apMoveMax(),
                            a.movementSpent(), a.apBonus(), a.overload(), a.freeRotationUsed(),
                            a.evasionUsedThisTurn(), a.evasionActive(), a.braceCharges(),
                            a.activatedThisTurn(), a.weaponFiredThisTurn());
                }
            }
            shipDebugs.add(new ShipDebug(ship.id(), ship.owner(), ship.classId(), ship.name(),
                    ship.hull(), ship.hullMax(), ship.sail(), ship.sailMax(), ship.boardPos(),
                    ship.bowHeading(), ship.activatedThisTurn(), ship.movedThisActivation(), ship.sunk(),
                    ship.missionBonuses(), ship.weaponIds(), ship.skillIds(), arenaShipDebug));
        }
        return new DebugSnapshot(state.seed(), state.mapId(), state.phase(), state.round(),
                state.activePlayer(), state.activeShipId(), state.eventSeq(), StateHash.of(state),
                state.winner(), state.endReason(), state.fleets().get(0).size(), state.fleets().get(1).size(),
                state.stats(), shipDebugs, arenaDebug);
    }

    /** Navio pelo id (busca linear na ordem canonica). */
    public Optional<ShipDebug> findShip(String shipId) {
        if (shipId == null) {
            return Optional.empty();
        }
        for (ShipDebug ship : ships) {
            if (ship.id().equals(shipId)) {
                return Optional.of(ship);
            }
        }
        return Optional.empty();
    }

    /**
     * Texto multilinha deterministico do snapshot (somente leitura). Separadores ASCII para nao
     * depender de fonte/encoding.
     */
    public String toText() {
        StringBuilder sb = new StringBuilder(256);
        sb.append("seed ").append(seed).append(" | mapa ").append(mapId)
                .append(" | fase ").append(phase.name())
                .append(" | rodada ").append(round).append('\n');
        sb.append("ativo ").append(formatPlayer(activePlayer))
                .append(" | navio ativo ").append(activeShipId == null ? "-" : activeShipId)
                .append(" | eventSeq ").append(eventSeq)
                .append(" | winner ").append(winner)
                .append(" | motivo ").append(endReason == null ? "-" : endReason).append('\n');
        sb.append("hash ").append(stateHash).append('\n');
        sb.append("frotas J1=").append(fleetCountP0).append(" J2=").append(fleetCountP1)
                .append(" | missoes ").append(stats.missionsSpawned()).append('/')
                .append(stats.missionsCollected())
                .append(" | moves ").append(stats.moves())
                .append(" | engajamentos ").append(stats.engagements())
                .append(" | arenas ").append(stats.arenasPlayed())
                .append(" | afundados ").append(stats.shipsSunk())
                .append(" | dano ").append(stats.damageDealt())
                .append(" | rounds ").append(stats.rounds()).append('\n');
        if (arena != null) {
            sb.append("arena ").append(arena.blueprintId()).append(" ").append(arena.size()).append('x')
                    .append(arena.size())
                    .append(" | atacante ").append(formatPlayer(arena.attackerPlayer()))
                    .append(" | defensor ").append(formatPlayer(arena.defenderPlayer()))
                    .append(" | borda ").append(arena.defenderEdge() == null ? "-" : arena.defenderEdge().name())
                    .append(" | rodada ").append(arena.round())
                    .append(" | turnos ").append(arena.turnsTaken())
                    .append(" | deps ").append(arena.deploymentIndex()).append('/')
                    .append(arena.deploymentOrderSize()).append('\n');
        } else {
            sb.append("arena -\n");
        }
        for (ShipDebug ship : ships) {
            sb.append(shipLine(ship)).append('\n');
            if (ship.arena() != null) {
                sb.append("  arena ").append(arenaShipInline(ship.arena())).append('\n');
            }
        }
        return sb.toString();
    }

    /** Linha textual de um navio (tabuleiro); reutilizada pelo {@link DebugOverlayModel}. */
    public static String shipLine(ShipDebug ship) {
        Objects.requireNonNull(ship, "ship obrigatorio");
        StringBuilder sb = new StringBuilder();
        sb.append("navio ").append(ship.id()).append(' ').append(formatPlayer(ship.owner()))
                .append(' ').append(ship.classId())
                .append(" casco ").append(ship.hull()).append('/').append(ship.hullMax())
                .append(" velame ").append(ship.sail()).append('/').append(ship.sailMax())
                .append(" @").append(ship.boardPos() == null ? "-" : ship.boardPos())
                .append(" proa ").append(ship.bowHeading().name())
                .append(" bonus ").append(ship.missionBonuses())
                .append(" ativado=").append(ship.activatedThisTurn())
                .append(" movido=").append(ship.movedThisActivation())
                .append(" afundado=").append(ship.sunk());
        return sb.toString();
    }

    /** Linha resumida do runtime de arena; reutilizada pelo {@link DebugOverlayModel}. */
    public static String arenaShipInline(ArenaShipDebug arenaShip) {
        Objects.requireNonNull(arenaShip, "arenaShip obrigatorio");
        return "pos " + (arenaShip.pos() == null ? "-" : arenaShip.pos())
                + " proa " + arenaShip.bow().name()
                + " PA " + arenaShip.apRemaining() + "/" + arenaShip.apMoveMax()
                + " mov " + arenaShip.movementSpent()
                + " brace " + arenaShip.braceCharges()
                + " evasao=" + arenaShip.evasionActive()
                + " evasaoUsada=" + arenaShip.evasionUsedThisTurn()
                + " giroGratis=" + !arenaShip.freeRotationUsed()
                + " armas=" + arenaShip.weaponFiredThisTurn();
    }

    private static String formatPlayer(int player) {
        return (player == 0 || player == 1) ? "J" + (player + 1) : "-";
    }
}
