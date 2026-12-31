package com.dsg.corsarios.core.model;

/**
 * Proa em 8 direcoes (D1), em ordem horaria a partir do norte da grade (y cresce para baixo).
 * O indice (0..7) e a base do calculo do arco de angulo; 45 graus por passo.
 */
public enum Direction {
    N(0, -1),
    NE(1, -1),
    E(1, 0),
    SE(1, 1),
    S(0, 1),
    SW(-1, 1),
    W(-1, 0),
    NW(-1, -1);

    private final int dx;
    private final int dy;

    Direction(int dx, int dy) {
        this.dx = dx;
        this.dy = dy;
    }

    public int dx() {
        return dx;
    }

    public int dy() {
        return dy;
    }

    /**
     * Direcao de 8 eixos mais proxima do vetor (dx, dy) nao nulo, por aritmetica inteira exata
     * (sem ponto flutuante, para determinismo entre JVMs). O limite entre cardinal e diagonal e
     * 22,5 graus: a direcao e diagonal sse (|dx|+|dy|)^2 > 2*max(|dx|,|dy|)^2.
     */
    public static Direction fromVector(int dx, int dy) {
        if (dx == 0 && dy == 0) {
            throw new IllegalArgumentException("vetor nulo nao define direcao");
        }
        if (dx == 0) {
            return dy > 0 ? S : N;
        }
        if (dy == 0) {
            return dx > 0 ? E : W;
        }
        long adx = Math.abs((long) dx);
        long ady = Math.abs((long) dy);
        long major = Math.max(adx, ady);
        long minor = Math.min(adx, ady);
        boolean diagonal = (minor + major) * (minor + major) > 2L * major * major;
        int sx = Integer.signum(dx);
        int sy = Integer.signum(dy);
        if (diagonal) {
            return forDelta(sx, sy);
        }
        return adx >= ady ? forDelta(sx, 0) : forDelta(0, sy);
    }

    private static Direction forDelta(int sx, int sy) {
        for (Direction d : values()) {
            if (d.dx == sx && d.dy == sy) {
                return d;
            }
        }
        throw new IllegalStateException("direcao nao mapeada para " + sx + "," + sy);
    }

    /** Rotaciona a proa em passos de 45 graus (positivo = horario; negativo = anti-horario). */
    public Direction rotated(int steps45) {
        return values()[Math.floorMod(ordinal() + steps45, 8)];
    }

    /** Rotaciona a proa em quartos de volta de 90 graus (positivo = horario). */
    public Direction rotated90(int quarterTurns) {
        return rotated(quarterTurns * 2);
    }
}
