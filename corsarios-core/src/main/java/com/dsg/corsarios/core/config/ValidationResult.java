package com.dsg.corsarios.core.config;

import java.util.List;

/**
 * Resultado de validacao de config/layout.
 *
 * @param ok true se nao ha nenhum erro
 * @param errors erros bloqueantes (mensagens legiveis para o desenvolvedor/operador)
 * @param warnings avisos nao bloqueantes
 * @param configHash SHA-256 do JSON canonico da config (vazio quando nao aplicavel)
 */
public record ValidationResult(boolean ok, List<String> errors, List<String> warnings, String configHash) {

    public ValidationResult {
        errors = errors == null ? List.of() : List.copyOf(errors);
        warnings = warnings == null ? List.of() : List.copyOf(warnings);
    }

    public static ValidationResult failure(List<String> errors) {
        return new ValidationResult(false, errors, List.of(), "");
    }

    public String errorSummary() {
        return String.join("; ", errors);
    }
}
