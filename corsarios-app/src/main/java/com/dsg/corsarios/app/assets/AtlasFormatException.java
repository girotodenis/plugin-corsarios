package com.dsg.corsarios.app.assets;

/** JSON de atlas malformado ou com estrutura obrigatoria invalida (mensagem legivel em pt-BR). */
public final class AtlasFormatException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public AtlasFormatException(String message) {
        super(message);
    }

    public AtlasFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
