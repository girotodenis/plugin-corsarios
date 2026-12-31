package com.dsg.corsarios.core.model;

/** Borda de implantacao na arena 12x12 (D11): Norte, Leste, Sul, Oeste. */
public enum ArenaEdge {
    N,
    E,
    S,
    W;

    /** Borda oposta (o atacante implanta na borda oposta a escolhida pelo defensor). */
    public ArenaEdge opposite() {
        return switch (this) {
            case N -> S;
            case S -> N;
            case E -> W;
            case W -> E;
        };
    }

    /**
     * A celula esta nas {@code deployRows} fileiras desta borda da grade {@code size x size}?
     * N: y em [0, deployRows); S: y em [size-deployRows, size); W: x em [0, deployRows);
     * E: x em [size-deployRows, size).
     */
    public boolean inDeployZone(Sector cell, int size, int deployRows) {
        if (cell == null || cell.x() < 0 || cell.y() < 0 || cell.x() >= size || cell.y() >= size) {
            return false;
        }
        if (deployRows < 1 || deployRows > size / 2) {
            throw new IllegalArgumentException("deployRows invalido: " + deployRows);
        }
        return switch (this) {
            case N -> cell.y() < deployRows;
            case S -> cell.y() >= size - deployRows;
            case W -> cell.x() < deployRows;
            case E -> cell.x() >= size - deployRows;
        };
    }
}
