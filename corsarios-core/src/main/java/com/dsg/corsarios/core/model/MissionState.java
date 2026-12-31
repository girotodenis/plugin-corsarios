package com.dsg.corsarios.core.model;

/**
 * Missao ativa no tabuleiro. Na F1-S3 o tipo e sempre {@code polvora}
 * ("Caixa de Suprimentos de Polvora"); demais missoes sao F2.
 *
 * @param id identificador estavel (ex.: {@code m1}, {@code m2})
 * @param type id canonico na config (ex.: {@code polvora})
 * @param sector setor do tabuleiro onde a missao esta
 * @param spawnRound rodada em que surgiu
 */
public record MissionState(String id, String type, Sector sector, int spawnRound) {

    public MissionState {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("id de missao obrigatorio");
        }
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("type de missao obrigatorio");
        }
        if (sector == null) {
            throw new IllegalArgumentException("setor da missao obrigatorio");
        }
        if (spawnRound < 1) {
            throw new IllegalArgumentException("spawnRound deve ser >= 1: " + spawnRound);
        }
    }
}
