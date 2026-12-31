package com.dsg.corsarios.app.assets;

import java.util.ArrayList;
import java.util.List;

/**
 * Resultado da validacao de um atlas (ou de um lote): lista imutavel e ordenada de
 * {@link AssetIssue}; {@code ok()} quando nao ha nenhum ERROR (avisos nao bloqueiam o build).
 */
public record AssetValidationResult(List<AssetIssue> issues) {

    public AssetValidationResult {
        issues = issues == null ? List.of() : List.copyOf(issues);
    }

    public static AssetValidationResult empty() {
        return new AssetValidationResult(List.of());
    }

    public boolean ok() {
        return errors().isEmpty();
    }

    public List<AssetIssue> errors() {
        List<AssetIssue> out = new ArrayList<>();
        for (AssetIssue issue : issues) {
            if (issue.isError()) {
                out.add(issue);
            }
        }
        return List.copyOf(out);
    }

    public List<AssetIssue> warnings() {
        List<AssetIssue> out = new ArrayList<>();
        for (AssetIssue issue : issues) {
            if (!issue.isError()) {
                out.add(issue);
            }
        }
        return List.copyOf(out);
    }

    public boolean hasCode(String code) {
        for (AssetIssue issue : issues) {
            if (issue.code().equals(code)) {
                return true;
            }
        }
        return false;
    }

    public List<AssetIssue> issuesWithCode(String code) {
        List<AssetIssue> out = new ArrayList<>();
        for (AssetIssue issue : issues) {
            if (issue.code().equals(code)) {
                out.add(issue);
            }
        }
        return List.copyOf(out);
    }

    /** Apenas os erros (ERROR) com o codigo informado, na ordem original. */
    public List<AssetIssue> errorsWithCode(String code) {
        List<AssetIssue> out = new ArrayList<>();
        for (AssetIssue issue : issues) {
            if (issue.isError() && issue.code().equals(code)) {
                out.add(issue);
            }
        }
        return List.copyOf(out);
    }

    /** Resumo curto legivel (para logs/CI), uma linha por problema. */
    public String summary() {
        if (issues.isEmpty()) {
            return "OK (nenhum problema)";
        }
        StringBuilder sb = new StringBuilder();
        for (AssetIssue issue : issues) {
            if (sb.length() > 0) {
                sb.append('\n');
            }
            sb.append('[').append(issue.severity()).append("] ").append(issue.code());
            if (!issue.frameName().isBlank()) {
                sb.append(" (").append(issue.frameName()).append(')');
            }
            sb.append(": ").append(issue.message());
        }
        return sb.toString();
    }
}
