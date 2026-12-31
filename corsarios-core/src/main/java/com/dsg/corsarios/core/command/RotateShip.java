package com.dsg.corsarios.core.command;

/**
 * Giro na arena (F1-S4, D4): {@code delta90} em quartos de volta de 90 graus (+1 horario / -1
 * anti-horario). O primeiro quarto de volta da ativacao e gratis; os adicionais custam 1 PA.
 */
public record RotateShip(String shipId, int delta90) implements Command {

    public RotateShip {
        if (shipId == null || shipId.isBlank()) {
            throw new IllegalArgumentException("shipId obrigatorio");
        }
    }
}
