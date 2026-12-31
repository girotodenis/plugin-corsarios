package com.dsg.corsarios.java2d;

import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.flow.RejectReason;
import com.dsg.corsarios.core.model.ArenaEdge;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchPhase;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;

import java.util.Locale;
import java.util.Map;

/**
 * Catalogo de textos pt-BR da apresentacao (arquitetura 01 §3: textos centralizados em
 * {@code Textos}; sem embutir numeros de regra em texto fixo — valores vem da config/estado).
 */
public final class Textos {

    private Textos() {
    }

    /** Jogador 0 = Corsarios, jogador 1 = Bucaneiros (rotulo/faccao no greybox). */
    public static String faccao(int player) {
        return player == 0 ? "Corsários" : "Bucaneiros";
    }

    public static String jogador(int player) {
        return "Jogador " + (player + 1) + " · " + faccao(player);
    }

    public static String jogadorCurto(int player) {
        return "J" + (player + 1) + " (" + faccao(player) + ")";
    }

    public static String fase(MatchPhase phase) {
        return switch (phase) {
            case FLEET_BUILD -> "Montagem de Frota";
            case BOARD_SETUP -> "Preparação do Tabuleiro";
            case BOARD_TURN -> "Tabuleiro";
            case ARENA_DEPLOY -> "Arena · Implantação";
            case ARENA_TURNS -> "Arena · Turnos";
            case ARENA_HARVEST -> "Arena · Colheita/Retorno";
            case RESULT -> "Resultado";
        };
    }

    public static String direcao(Direction d) {
        return switch (d) {
            case N -> "N";
            case NE -> "NE";
            case E -> "L";
            case SE -> "SE";
            case S -> "S";
            case SW -> "SO";
            case W -> "O";
            case NW -> "NO";
        };
    }

    public static String direcaoLonga(Direction d) {
        return switch (d) {
            case N -> "Norte";
            case NE -> "Nordeste";
            case E -> "Leste";
            case SE -> "Sudeste";
            case S -> "Sul";
            case SW -> "Sudoeste";
            case W -> "Oeste";
            case NW -> "Noroeste";
        };
    }

    public static String borda(ArenaEdge e) {
        return switch (e) {
            case N -> "Norte";
            case E -> "Leste";
            case S -> "Sul";
            case W -> "Oeste";
        };
    }

    public static String terreno(String terrainId) {
        if (terrainId == null) {
            return "?";
        }
        return switch (terrainId) {
            case "open" -> "Mar aberto";
            case "island" -> "Ilha/Rochedo";
            case "cove" -> "Enseada";
            case "reef" -> "Recife";
            case "fog" -> "Neblina";
            case "wind" -> "Vento";
            case "storm" -> "Tempestade";
            default -> terrainId;
        };
    }

    public static String coordenada(Sector s) {
        return s == null ? "—" : "(" + (s.x() + 1) + ", " + (s.y() + 1) + ")";
    }

    public static String nomeArma(GameConfig config, String weaponId) {
        if (config != null && config.weapons() != null && config.weapons().get(weaponId) != null) {
            return config.weapons().get(weaponId).name();
        }
        return weaponId;
    }

    public static String nomeSkill(GameConfig config, String skillId) {
        if (config != null && config.skills() != null && config.skills().get(skillId) != null) {
            return config.skills().get(skillId).name();
        }
        return skillId;
    }

    public static String nomeCasco(GameConfig config, String classId) {
        if (config != null && config.ships() != null && config.ships().get(classId) != null) {
            return config.ships().get(classId).name();
        }
        return classId;
    }

    public static String nomeMissao(GameConfig config, String type) {
        if (config != null && config.missions() != null && config.missions().get(type) != null) {
            return config.missions().get(type).name();
        }
        return type;
    }

    public static boolean isBonusPolvora(ShipState ship) {
        return ship != null && ship.missionBonuses().contains("polvora");
    }

    /** Traducao pt-BR do motivo de rejeicao vindo de {@code CommandRejected.reasonCode}. */
    public static String motivoRejeicao(String reasonCode, Map<String, Object> details) {
        String detalhe = details == null ? "" : String.valueOf(details.getOrDefault("details", ""));
        String base = switch (reasonCode == null ? "" : reasonCode) {
            case "FASE_INVALIDA" -> "Esta ação não está disponível na fase atual.";
            case "JOGADOR_INVALIDO" -> "Não é o turno deste jogador.";
            case "FROTA_INVALIDA" -> "Frota inválida";
            case "FROTA_JA_DEFINIDA" -> "A frota deste jogador já foi definida.";
            case "NAVIO_INEXISTENTE" -> "Navio inexistente ou afundado.";
            case "NAVIO_NAO_PERTENCE_AO_JOGADOR" -> "Este navio não pertence ao jogador ativo.";
            case "NAVIO_JA_ATIVADO" -> "Este navio já foi ativado neste turno.";
            case "ATIVACAO_EM_ANDAMENTO" -> "Encerre a ativação do navio em andamento primeiro.";
            case "MOVIMENTO_INVALIDO" -> "Movimento inválido.";
            case "ENGAJAMENTO_NAO_PERMITIDO" -> "Nenhum navio inimigo ao alcance de engajamento.";
            case "RESULTADO_NAO_DISPONIVEL" -> "O resultado ainda não está disponível.";
            case "COMANDO_INVALIDO" -> "Comando inválido.";
            case "POSICIONAMENTO_INVALIDO" -> "Posicionamento inválido.";
            case "ROTACAO_INVALIDA" -> "Rotação inválida.";
            case "PA_INSUFICIENTE" -> "PA insuficiente para esta ação.";
            case "ARMA_JA_DISPARADA" -> "Esta arma já disparou neste turno.";
            case "ARMA_NAO_SUPORTADA" -> "Esta arma ainda não está disponível na Fase 1.";
            case "HABILIDADE_NAO_SUPORTADA" -> "Esta habilidade ainda não está disponível na Fase 1.";
            case "ALVO_INVALIDO" -> "Alvo inválido.";
            case "ALVO_FORA_DE_ALCANCE" -> "Alvo fora de alcance.";
            case "LOS_BLOQUEADA" -> "Linha de visão bloqueada por ilha/rochedo.";
            case "SLOT_INVALIDO" -> "Slot inválido.";
            case "USO_ESGOTADO" -> "Uso já esgotado neste turno.";
            case "NAVIO_FORA_DA_ARENA" -> "Este navio não está na arena.";
            default -> reasonCode == null || reasonCode.isBlank() ? "Ação inválida." : reasonCode;
        };
        if (detalhe.isBlank()) {
            return base;
        }
        return base + " (" + detalhe + ")";
    }

    /** Linha de log curta e legivel para o evento recem-aplicado (HUD/rodape). */
    public static String eventoResumo(DomainEvent event, MatchState state, GameConfig config) {
        if (event == null) {
            return "";
        }
        String who = state == null ? "" : "J" + (state.activePlayer() + 1) + ": ";
        return switch (event.type()) {
            case FleetValidated -> "Frota validada (J" + (intNum(event.get("player")) + 1) + ") — "
                    + intNum(event.get("totalCost")) + " pts";
            case ShipPlaced -> "Navio posicionado em " + coordenada(sector(event.get("sector"), event.get("cell")));
            case ShipMoved -> "Navio moveu " + coordenada(sector(event.get("from"), null)) + " → "
                    + coordenada(sector(event.get("to"), null));
            case MissionCollected -> "Missão coletada: " + nomeMissao(config, String.valueOf(event.get("type")))
                    + (event.get("shipId") == null ? "" : " por " + event.get("shipId"));
            case MissionSpawned -> "Nova missão: " + nomeMissao(config, String.valueOf(event.get("type")))
                    + " em " + coordenada(sector(event.get("sector"), null));
            case EngagementDeclared -> "Engajamento declarado em " + coordenada(sector(event.get("contactSector"), null));
            case TurnStarted -> "Rodada " + event.get("round") + " — turno de "
                    + jogador(intNum(event.get("player")));
            case TurnEnded -> "Turno encerrado (J" + (intNum(event.get("player")) + 1) + ")";
            case ActivationStarted -> "Ativação iniciada: " + event.get("shipId");
            case ActivationEnded -> "Ativação encerrada" + (event.get("shipId") == null ? "" : ": " + event.get("shipId"));
            case WeaponFired -> "Tiro: " + nomeArma(config, String.valueOf(event.get("weaponId"))) + " → "
                    + coordenada(sector(event.get("targetCell"), null));
            case DamageApplied -> "Dano aplicado: " + event.get("amount") + " em " + event.get("targetId")
                    + " (C" + event.get("hpBefore") + "→" + event.get("hpAfter") + ")";
            case ShipSunk -> "Navio afundado: " + event.get("shipId");
            case BraceGained -> "Brace: +" + event.get("charges") + " carga(s)";
            case SkillUsed -> "Habilidade usada: " + nomeSkill(config, String.valueOf(event.get("skillId")));
            case APSpent -> "PA gasto: " + event.get("amount") + " (restam " + event.get("apRemaining") + ")";
            case ShipRotated -> "Proa: " + event.get("fromBow") + " → " + event.get("toBow")
                    + (intNum(event.get("paCost")) > 0 ? " (" + event.get("paCost") + " PA)" : " (grátis)");
            case EvasionApplied -> "Evasão ativada (+" + event.get("defense") + " Defesa até o início do próximo turno)";
            case ArenaStarted -> "Arena iniciada · " + event.get("blueprintId") + " em "
                    + coordenada(sector(event.get("sourceSector"), null));
            case ArenaEnded -> "Arena encerrada" + (event.get("winner") == null ? ""
                    : " — vencedor: " + (intNum(event.get("winner")) < 0 ? "empate" : jogador(intNum(event.get("winner")))));
            case ArenaHarvested -> "Retorno da arena concluído";
            case MatchEnded -> "Partida encerrada";
            case MatchClosed -> "Resultado confirmado";
            case CommandRejected -> motivoRejeicao(String.valueOf(event.get("reasonCode")),
                    event.payload().get("details") instanceof Map<?, ?> m ? castMap(m) : Map.of());
            default -> event.type().name();
        };
    }

    private static Map<String, Object> castMap(Map<?, ?> m) {
        @SuppressWarnings("unchecked")
        Map<String, Object> cast = (Map<String, Object>) m;
        return cast;
    }

    private static int intNum(Object v) {
        if (v instanceof Number n) {
            return n.intValue();
        }
        try {
            return Integer.parseInt(String.valueOf(v));
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    private static Sector sector(Object value, Object ignored) {
        if (value instanceof Sector s) {
            return s;
        }
        if (value instanceof Map<?, ?> map && map.containsKey("x") && map.containsKey("y")) {
            return new Sector(intNum(map.get("x")), intNum(map.get("y")));
        }
        if (value instanceof String s) {
            String cleaned = s.replace("Sector[x=", "").replace(", y=", ",").replace("]", "");
            String[] parts = cleaned.split(",");
            if (parts.length == 2) {
                try {
                    return new Sector(Integer.parseInt(parts[0].trim()), Integer.parseInt(parts[1].trim()));
                } catch (NumberFormatException ignoredEx) {
                    return null;
                }
            }
        }
        return null;
    }

    public static String percentual(double factor) {
        return String.format(Locale.ROOT, "%.0f%%", factor * 100.0);
    }
}
