package com.dsg.corsarios.app.assets;

import java.util.Objects;

/**
 * Achado estruturado do pipeline de assets (parse ou validacao). {@code code} e estavel para
 * testes/CI; {@code frameName} identifica o frame/entrada (pode ser vazio em erros globais);
 * {@code message} e legivel em pt-BR e cita o valor esperado quando aplicavel.
 */
public record AssetIssue(Severity severity, String code, String frameName, String message) {

    public enum Severity {
        ERROR,
        WARNING
    }

    public AssetIssue {
        Objects.requireNonNull(severity, "severity obrigatoria");
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException("code obrigatorio");
        }
        frameName = frameName == null ? "" : frameName;
        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("message obrigatoria");
        }
    }

    public static AssetIssue error(String code, String frameName, String message) {
        return new AssetIssue(Severity.ERROR, code, frameName, message);
    }

    public static AssetIssue warning(String code, String frameName, String message) {
        return new AssetIssue(Severity.WARNING, code, frameName, message);
    }

    public boolean isError() {
        return severity == Severity.ERROR;
    }
}
