package com.dsg.corsarios.core.rules;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.TestConfigs;
import com.dsg.corsarios.core.rules.FleetValidator.FleetValidationResult;
import com.dsg.corsarios.core.rules.FleetValidator.ShipSelection;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FleetValidatorTest {

    private static final GameConfig CONFIG = TestConfigs.load();

    @Test
    void exemploValidoDoGddCincoEscunasNoLimiteExato100() {
        List<ShipSelection> fleet = new ArrayList<>();
        for (int i = 0; i < 5; i++) {
            fleet.add(new ShipSelection("escuna", List.of("canhao_leve"), List.of("manobra_evasao")));
        }
        FleetValidationResult r = FleetValidator.validate(fleet, CONFIG);
        assertTrue(r.ok(), r::errorSummary);
        assertEquals(FleetValidator.MAX_BUDGET, r.totalCost());
        assertEquals(100, r.totalCost());
        assertEquals(5, r.perShip().size());
        assertEquals(20, r.perShip().get(0).total());
        assertEquals(CONFIG.ships().get("escuna").cost(), r.perShip().get(0).hullCost());
        assertEquals(CONFIG.weapons().get("canhao_leve").cost(), r.perShip().get(0).weaponsCost());
        assertEquals(CONFIG.skills().get("manobra_evasao").cost(), r.perShip().get(0).skillsCost());
    }

    @Test
    void rejeitaFrotaVaziaENula() {
        FleetValidationResult vazia = FleetValidator.validate(List.of(), CONFIG);
        assertFalse(vazia.ok());
        assertEquals(0, vazia.totalCost());
        assertTrue(vazia.errorSummary().contains("entre 1 e 5"), vazia.errorSummary());

        FleetValidationResult nula = FleetValidator.validate(null, CONFIG);
        assertFalse(nula.ok());
        assertTrue(nula.errorSummary().contains("entre 1 e 5"), nula.errorSummary());
    }

    @Test
    void rejeitaSeisNavios() {
        List<ShipSelection> fleet = new ArrayList<>();
        for (int i = 0; i < 6; i++) {
            fleet.add(new ShipSelection("escuna", List.of("canhao_leve"), List.of()));
        }
        FleetValidationResult r = FleetValidator.validate(fleet, CONFIG);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("entre 1 e 5"), r.errorSummary());
    }

    @Test
    void custo100EValido() {
        // Fragata 26 + 2 Canhoes Leves 8 = 34; x2 = 68. Escuna 12 + Canhao Leve 4 = 16; x2 = 32. Total 100.
        List<ShipSelection> exato100 = List.of(
                new ShipSelection("fragata", List.of("canhao_leve", "canhao_leve"), List.of()),
                new ShipSelection("fragata", List.of("canhao_leve", "canhao_leve"), List.of()),
                new ShipSelection("escuna", List.of("canhao_leve"), List.of()),
                new ShipSelection("escuna", List.of("canhao_leve"), List.of()));
        FleetValidationResult ok100 = FleetValidator.validate(exato100, CONFIG);
        assertTrue(ok100.ok(), ok100::errorSummary);
        assertEquals(100, ok100.totalCost());
    }

    @Test
    void rejeitaOrcamento101() {
        // Galeao 34 + (leve 4 + corrente 5 + caronada 6 = 15) + (manobra 4 + blindagem 5 = 9) = 58
        // Fragata 26 + 2x leve 8 + (manobra 4 + velas 5 = 9) = 43 -> total 101.
        List<ShipSelection> over = List.of(
                new ShipSelection("galeao",
                        List.of("canhao_leve", "tiro_corrente", "caronada"),
                        List.of("manobra_evasao", "blindagem_reforcada")),
                new ShipSelection("fragata",
                        List.of("canhao_leve", "canhao_leve"),
                        List.of("manobra_evasao", "velas_de_corrida")));
        FleetValidationResult r = FleetValidator.validate(over, CONFIG);
        assertFalse(r.ok());
        assertEquals(101, r.totalCost());
        assertTrue(r.errorSummary().contains("excede 100"), r.errorSummary());
        assertEquals(58, r.perShip().get(0).total());
        assertEquals(43, r.perShip().get(1).total());
    }

    @Test
    void rejeitaNavioSemArma() {
        FleetValidationResult r = FleetValidator.validate(
                List.of(new ShipSelection("escuna", List.of(), List.of("manobra_evasao"))), CONFIG);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("ao menos 1 arma"), r.errorSummary());
    }

    @Test
    void rejeitaArmasOuSkillsAcimaDosSlots() {
        FleetValidationResult armas = FleetValidator.validate(
                List.of(new ShipSelection("escuna", List.of("canhao_leve", "canhao_leve"), List.of())), CONFIG);
        assertFalse(armas.ok());
        assertTrue(armas.errorSummary().contains("armas excedem slots"), armas.errorSummary());

        FleetValidationResult skills = FleetValidator.validate(
                List.of(new ShipSelection("escuna", List.of("canhao_leve"),
                        List.of("manobra_evasao", "barris_piche"))), CONFIG);
        assertFalse(skills.ok());
        assertTrue(skills.errorSummary().contains("skills excedem slots"), skills.errorSummary());
    }

    @Test
    void armasRepetidasSaoPermitidasESlotsVaziosSemReembolso() {
        FleetValidationResult r = FleetValidator.validate(
                List.of(new ShipSelection("galeao", List.of("canhao_leve", "canhao_leve", "canhao_leve"),
                        List.of())), CONFIG);
        assertTrue(r.ok(), r::errorSummary);
        int expected = CONFIG.ships().get("galeao").cost() + 3 * CONFIG.weapons().get("canhao_leve").cost();
        assertEquals(expected, r.totalCost());
        assertEquals(0, r.perShip().get(0).skillsCost());
    }

    @Test
    void rejeitaSkillDuplicadaNoMesmoNavio() {
        FleetValidationResult r = FleetValidator.validate(
                List.of(new ShipSelection("fragata", List.of("canhao_leve"),
                        List.of("manobra_evasao", "manobra_evasao"))), CONFIG);
        assertFalse(r.ok());
        assertTrue(r.errorSummary().contains("skill duplicada"), r.errorSummary());
    }

    @Test
    void rejeitaIdsInexistentes() {
        FleetValidationResult casco = FleetValidator.validate(
                List.of(new ShipSelection("navio_fantasma", List.of("canhao_leve"), List.of())), CONFIG);
        assertFalse(casco.ok());
        assertTrue(casco.errorSummary().contains("casco inexistente"), casco.errorSummary());

        FleetValidationResult arma = FleetValidator.validate(
                List.of(new ShipSelection("escuna", List.of("photon_cannon"), List.of())), CONFIG);
        assertFalse(arma.ok());
        assertTrue(arma.errorSummary().contains("arma inexistente"), arma.errorSummary());

        FleetValidationResult skill = FleetValidator.validate(
                List.of(new ShipSelection("escuna", List.of("canhao_leve"), List.of("invisibilidade"))), CONFIG);
        assertFalse(skill.ok());
        assertTrue(skill.errorSummary().contains("skill inexistente"), skill.errorSummary());
    }

    @Test
    void selecaoNulaNaoQuebraValidacaoEConfigNulaFalha() {
        FleetValidationResult nula = FleetValidator.validate(Collections.singletonList(null), CONFIG);
        assertFalse(nula.ok());
        assertTrue(nula.errorSummary().contains("selecao nula"), nula.errorSummary());

        FleetValidationResult semConfig = FleetValidator.validate(
                List.of(new ShipSelection("escuna", List.of("canhao_leve"), List.of())), null);
        assertFalse(semConfig.ok());
        assertTrue(semConfig.errorSummary().contains("config invalida"), semConfig.errorSummary());
    }

    @Test
    void custosESlotsSaoLidosDaConfigNaoDeConstantes() {
        // Cria uma copia da config com custos/slots alterados apenas em memoria e confirma que o
        // validador usa esses valores (prova de que nao ha custo/slot hard-coded).
        GameConfig base = CONFIG;
        java.util.Map<String, GameConfig.ShipSpec> ships = new java.util.LinkedHashMap<>(base.ships());
        GameConfig.ShipSpec escuna = ships.get("escuna");
        ships.put("escuna", new GameConfig.ShipSpec(escuna.name(), 20, escuna.apBase(), escuna.hull(),
                escuna.sail(), escuna.boardMove(), 1, escuna.slotsSkills()));
        java.util.Map<String, GameConfig.WeaponSpec> weapons = new java.util.LinkedHashMap<>(base.weapons());
        GameConfig.WeaponSpec leve = weapons.get("canhao_leve");
        weapons.put("canhao_leve", new GameConfig.WeaponSpec(leve.name(), 10, leve.apCost(), leve.range(),
                leve.damage(), leve.kind(), leve.requiresLoS(), leve.blockedBySmoke(), leve.ignoresArmor(),
                leve.ignoresAngle(), leve.push(), leve.overload(), leve.aoe()));
        GameConfig alt = new GameConfig(base.schemaVersion(), base.gddVersion(), base.board(), base.arena(),
                base.storm(), base.combat(), ships, weapons, base.skills(), base.missions(), base.lighthouse(),
                base.terrain(), base.fire(), base.smoke(), base.readingAids());

        FleetValidationResult r = FleetValidator.validate(
                List.of(new ShipSelection("escuna", List.of("canhao_leve"), List.of())), alt);
        assertTrue(r.ok(), r::errorSummary);
        assertEquals(30, r.totalCost());
        assertEquals(20, r.perShip().get(0).hullCost());
        assertEquals(10, r.perShip().get(0).weaponsCost());
    }
}
