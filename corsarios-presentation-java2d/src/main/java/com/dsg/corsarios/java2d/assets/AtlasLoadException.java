package com.dsg.corsarios.java2d.assets;

/** Falha clara ao carregar/cortar um atlas Java2D (recurso ausente, PNG invalido, id desconhecido, frame fora do PNG). */
public final class AtlasLoadException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AtlasLoadException(String message) {
        super(message);
    }

    public AtlasLoadException(String message, Throwable cause) {
        super(message, cause);
    }
}
