package com.dsg.corsarios.core.command;

/**
 * Uso de habilidade ativa na arena (F1-S4): {@code shipId} e indice do slot de skill
 * ({@code skillSlot}). Na F1 somente Manobra de Evasao e suportada.
 */
public record UseSkill(String shipId, int skillSlot) implements Command {

    public UseSkill {
        if (shipId == null || shipId.isBlank()) {
            throw new IllegalArgumentException("shipId obrigatorio");
        }
        if (skillSlot < 0) {
            throw new IllegalArgumentException("skillSlot nao pode ser negativo: " + skillSlot);
        }
    }
}
