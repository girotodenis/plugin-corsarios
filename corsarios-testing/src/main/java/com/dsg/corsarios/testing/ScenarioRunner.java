package com.dsg.corsarios.testing;

import com.dsg.corsarios.core.command.BuildFleet;
import com.dsg.corsarios.core.command.Command;
import com.dsg.corsarios.core.command.ConfirmResult;
import com.dsg.corsarios.core.command.DeclareEngagement;
import com.dsg.corsarios.core.command.EndActivation;
import com.dsg.corsarios.core.command.EndTurn;
import com.dsg.corsarios.core.command.FireWeapon;
import com.dsg.corsarios.core.command.MoveShip;
import com.dsg.corsarios.core.command.PlaceShip;
import com.dsg.corsarios.core.command.RotateShip;
import com.dsg.corsarios.core.command.UseSkill;
import com.dsg.corsarios.core.config.ConfigLoader;
import com.dsg.corsarios.core.config.GameConfig;
import com.dsg.corsarios.core.config.MapLayout;
import com.dsg.corsarios.core.event.DomainEvent;
import com.dsg.corsarios.core.event.EventType;
import com.dsg.corsarios.core.flow.ActionResolver;
import com.dsg.corsarios.core.flow.Resolution;
import com.dsg.corsarios.core.flow.StateHash;
import com.dsg.corsarios.core.model.ArenaEdge;
import com.dsg.corsarios.core.model.Direction;
import com.dsg.corsarios.core.model.MatchState;
import com.dsg.corsarios.core.model.Sector;
import com.dsg.corsarios.core.model.ShipState;
import com.dsg.corsarios.core.rules.EngagementRules;
import com.dsg.corsarios.core.rules.FleetValidator.ShipSelection;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Runner headless de cenarios da F1-S3 (corsarios-testing).
 *
 * <p>Formato do cenario JSON:</p>
 * <pre>
 * {
 *   "id": "board_basic",
 *   "seed": 1,
 *   "mapId": "layout_01",
 *   "frotas": [ [ {shipId, weaponIds[], skillIds[]} ], [ ... ] ],   // opcional: gera BUILD_FLEET p/ P0 e P1
 *   "commands": [ {"type": "MOVE_SHIP", "payload": {...}}, ... ],   // aplicados em ordem via ActionResolver
 *   "expect": { "finalHash": "&lt;sha256&gt;", "finalPhase": "BOARD_TURN", "round": 2,
 *               "activePlayer": 0, "previewMatchesDeclaration": true }
 * }
 * </pre>
 *
 * <p>O runner executa o cenario 3 vezes e exige o mesmo estado/hash (determinismo), compara o
 * resultado com {@code expect} e, quando {@code previewMatchesDeclaration=true}, verifica que
 * {@code EngagementRules.preview} antes de cada {@code DECLARE_ENGAGEMENT} equivale aos
 * participantes emitidos no evento {@code EngagementDeclared} (consulta pura: hash e contadores
 * de RNG nao mudam).</p>
 */
public final class ScenarioRunner {

    public static final String SCENARIO_DIR = "fixtures/scenarios/";
    public static final List<String> BUILT_IN_SCENARIOS = List.of(
            SCENARIO_DIR + "board_basic.json",
            SCENARIO_DIR + "missions_powder.json",
            SCENARIO_DIR + "engagement_basic.json",
            SCENARIO_DIR + "engagement_preview_matches.json",
            SCENARIO_DIR + "engagement_contact_mission.json",
            SCENARIO_DIR + "arena_duel.json",
            SCENARIO_DIR + "arena_mortar_friendly_fire.json",
            SCENARIO_DIR + "arena_brace.json",
            SCENARIO_DIR + "arena_evasion.json",
            SCENARIO_DIR + "arena_deploy.json",
            SCENARIO_DIR + "slice_full_match.json",
            SCENARIO_DIR + "return_persistence.json",
            SCENARIO_DIR + "arena_mortar_mutual_draw.json"
    );
    public static final int RUNS = 3;

    private ScenarioRunner() {
    }

    public record Execution(MatchState finalState, String finalHash, List<String> rejections,
                            List<String> rejectionCodes, int previewChecks, List<String> previewMismatches,
                            int eventCount) {
        public Execution {
            rejections = List.copyOf(rejections);
            rejectionCodes = List.copyOf(rejectionCodes);
            previewMismatches = List.copyOf(previewMismatches);
        }
    }

    public record ScenarioOutcome(String id, String finalHash, int runs, boolean ok, List<String> failures) {
        public ScenarioOutcome {
            failures = List.copyOf(failures);
        }
    }

    /** Executa uma unica vez o cenario (sem checar expect) e devolve estado final/hash/eventos. */
    public static Execution execute(JsonObject scenario) {
        GameConfig config = TestSupport.requireDefaultConfig().config();
        long seed = require(scenario, "seed").getAsLong();
        String mapId = require(scenario, "mapId").getAsString();
        String layoutResource = "maps/" + mapId + ".json";
        com.dsg.corsarios.core.config.LayoutLoader.LayoutLoadResult layoutResult = ConfigLoader.loadLayoutClasspath(layoutResource, config);
        if (!layoutResult.ok()) {
            throw new IllegalArgumentException("layout invalido para " + mapId + ": "
                    + layoutResult.validation().errorSummary());
        }
        MapLayout layout = layoutResult.layout();
        MatchState state = MatchState.initial(seed, mapId);
        List<DomainEvent> allEvents = new ArrayList<>();
        List<String> rejections = new ArrayList<>();
        List<String> rejectionCodes = new ArrayList<>();
        List<String> previewMismatches = new ArrayList<>();
        int previewChecks = 0;

        // Frotas opcionais: gera BUILD_FLEET na ordem dos jogadores 0 e 1.
        if (scenario.has("frotas") && scenario.get("frotas").isJsonArray()) {
            JsonArray fleets = scenario.getAsJsonArray("frotas");
            for (int player = 0; player < fleets.size(); player++) {
                JsonArray list = fleets.get(player).getAsJsonArray();
                if (list.isEmpty()) {
                    continue;
                }
                Resolution r = ActionResolver.resolve(state, new BuildFleet(player, parseSelections(list)), config, layout);
                allEvents.addAll(r.events());
                if (r.rejected()) {
                    rejections.add("BUILD_FLEET(player=" + player + "): " + r.events().get(0).payload());
                    rejectionCodes.add(String.valueOf(r.events().get(0).get("reasonCode")));
                }
                state = r.state();
            }
        }

        boolean checkPreview = scenario.has("expect") && scenario.get("expect").isJsonObject()
                && scenario.getAsJsonObject("expect").has("previewMatchesDeclaration")
                && scenario.getAsJsonObject("expect").get("previewMatchesDeclaration").getAsBoolean();

        if (scenario.has("commands") && scenario.get("commands").isJsonArray()) {
            for (JsonElement el : scenario.getAsJsonArray("commands")) {
                Command command = parseCommand(el.getAsJsonObject());
                Map<String, List<String>> previewIds = null;
                String previewHash = null;
                if (checkPreview && command instanceof DeclareEngagement declare) {
                    ShipState attacker = state.findShip(declare.shipId()).orElse(null);
                    if (attacker != null) {
                        previewHash = StateHash.of(state);
                        var countersBefore = state.rngCounters();
                        EngagementRules.EngagementPreview preview = EngagementRules.preview(
                                state, declare.shipId(), attacker.owner(), config);
                        previewIds = new LinkedHashMap<>();
                        previewIds.put("0", preview.participantsByPlayer().get(0).stream()
                                .map(EngagementRules.Candidate::shipId).toList());
                        previewIds.put("1", preview.participantsByPlayer().get(1).stream()
                                .map(EngagementRules.Candidate::shipId).toList());
                        if (!previewHash.equals(StateHash.of(state))) {
                            previewMismatches.add("preview mutou o estado/hash");
                        }
                        if (!countersBefore.equals(state.rngCounters())) {
                            previewMismatches.add("preview consumiu RNG");
                        }
                        previewChecks++;
                    }
                }
                Resolution r = ActionResolver.resolve(state, command, config, layout);
                allEvents.addAll(r.events());
                if (r.rejected()) {
                    rejections.add(commandType(command) + ": " + r.events().get(0).payload());
                    rejectionCodes.add(String.valueOf(r.events().get(0).get("reasonCode")));
                } else if (previewIds != null) {
                    DomainEvent declared = r.events().stream()
                            .filter(e -> e.type() == EventType.EngagementDeclared)
                            .findFirst().orElse(null);
                    if (declared == null) {
                        previewMismatches.add("EngagementDeclared ausente para " + commandType(command));
                    } else {
                        Object payloadMap = declared.get("participantsByPlayer");
                        if (!(payloadMap instanceof Map<?, ?> actual)) {
                            previewMismatches.add("participantsByPlayer ausente no evento");
                        } else {
                            Map<String, List<String>> normalized = new LinkedHashMap<>();
                            for (String key : List.of("0", "1")) {
                                Object value = actual.get(key);
                                List<String> ids = new ArrayList<>();
                                if (value instanceof List<?> list) {
                                    for (Object o : list) {
                                        ids.add(String.valueOf(o));
                                    }
                                }
                                normalized.put(key, ids);
                            }
                            if (!normalized.equals(previewIds)) {
                                previewMismatches.add("preview=" + previewIds + " != evento=" + normalized);
                            }
                        }
                    }
                }
                state = r.state();
            }
        }
        return new Execution(state, StateHash.of(state), rejections, rejectionCodes, previewChecks,
                previewMismatches, allEvents.size());
    }

    /** Executa o cenario 3x, valida determinismo e compara com o bloco {@code expect}. */
    public static ScenarioOutcome run(JsonObject scenario) {
        String id = scenario.has("id") ? scenario.get("id").getAsString() : "(sem id)";
        List<String> failures = new ArrayList<>();
        Execution first = execute(scenario);
        for (int i = 1; i < RUNS; i++) {
            Execution again = execute(scenario);
            if (!again.finalHash().equals(first.finalHash()) || !again.finalState().equals(first.finalState())) {
                failures.add("determinismo: execucao " + (i + 1) + " divergiu da primeira ("
                        + first.finalHash() + " vs " + again.finalHash() + ")");
            }
        }
        if (!scenario.has("expect") || !scenario.get("expect").isJsonObject()) {
            failures.add("expect ausente");
        } else {
            JsonObject expect = scenario.getAsJsonObject("expect");
            if (!expect.has("finalHash")) {
                failures.add("expect.finalHash ausente");
            } else if (!expect.get("finalHash").getAsString().equals(first.finalHash())) {
                failures.add("finalHash esperado " + expect.get("finalHash").getAsString()
                        + " != obtido " + first.finalHash());
            }
            if (expect.has("finalPhase")) {
                String expectedPhase = expect.get("finalPhase").getAsString();
                if (!first.finalState().phase().name().equals(expectedPhase)) {
                    failures.add("finalPhase esperado " + expectedPhase + " != "
                            + first.finalState().phase());
                }
            }
            if (expect.has("round") && expect.get("round").getAsInt() != first.finalState().round()) {
                failures.add("round esperado " + expect.get("round").getAsInt() + " != "
                        + first.finalState().round());
            }
            if (expect.has("activePlayer")
                    && expect.get("activePlayer").getAsInt() != first.finalState().activePlayer()) {
                failures.add("activePlayer esperado " + expect.get("activePlayer").getAsInt() + " != "
                        + first.finalState().activePlayer());
            }
            if (expect.has("initiativePlayer")
                    && expect.get("initiativePlayer").getAsInt() != first.finalState().initiativePlayer()) {
                failures.add("initiativePlayer esperado " + expect.get("initiativePlayer").getAsInt() + " != "
                        + first.finalState().initiativePlayer());
            }
            if (expect.has("winner")) {
                int expectedWinner = expect.get("winner").getAsInt();
                if (first.finalState().winner() != expectedWinner) {
                    failures.add("winner esperado " + expectedWinner + " != " + first.finalState().winner());
                }
            }
            if (expect.has("endReason")) {
                String expectedReason = expect.get("endReason").isJsonNull() ? null
                        : expect.get("endReason").getAsString();
                if (!java.util.Objects.equals(expectedReason, first.finalState().endReason())) {
                    failures.add("endReason esperado " + expectedReason + " != " + first.finalState().endReason());
                }
            }
            if (expect.has("missionCount") && first.finalState().board() != null
                    && expect.get("missionCount").getAsInt() != first.finalState().board().missions().size()) {
                failures.add("missionCount esperado " + expect.get("missionCount").getAsInt() + " != "
                        + first.finalState().board().missions().size());
            }
            boolean allowRejections = expect.has("allowRejections")
                    && expect.get("allowRejections").getAsBoolean();
            List<String> expectedCodes = new ArrayList<>();
            if (expect.has("expectedRejectionCodes")) {
                for (JsonElement el : expect.getAsJsonArray("expectedRejectionCodes")) {
                    expectedCodes.add(el.getAsString());
                }
            }
            if (!allowRejections && !expectedCodes.equals(first.rejectionCodes())) {
                failures.add("comandos rejeitados: esperado " + expectedCodes + " obtido "
                        + first.rejectionCodes() + " detalhes=" + first.rejections());
            }
            boolean checkPreview = expect.has("previewMatchesDeclaration")
                    && expect.get("previewMatchesDeclaration").getAsBoolean();
            if (checkPreview) {
                if (first.previewChecks() == 0) {
                    failures.add("previewMatchesDeclaration=true mas nenhum DECLARE_ENGAGEMENT foi verificado");
                }
                failures.addAll(first.previewMismatches());
            }
        }
        return new ScenarioOutcome(id, first.finalHash(), RUNS, failures.isEmpty(), failures);
    }

    public static ScenarioOutcome runResource(String resourcePath) {
        return run(loadResource(resourcePath));
    }

    public static ScenarioOutcome runJson(String json) {
        return run(parse(json));
    }

    public static JsonObject loadResource(String resourcePath) {
        String normalized = resourcePath.startsWith("/") ? resourcePath.substring(1) : resourcePath;
        try (InputStream in = ScenarioRunner.class.getClassLoader().getResourceAsStream(normalized)) {
            if (in == null) {
                throw new IllegalArgumentException("cenario nao encontrado no classpath: " + resourcePath);
            }
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new IllegalArgumentException("falha ao ler cenario " + resourcePath + ": " + e.getMessage(), e);
        }
    }

    private static JsonObject parse(String json) {
        try {
            JsonElement root = JsonParser.parseString(json);
            if (root == null || !root.isJsonObject()) {
                throw new IllegalArgumentException("raiz do cenario deve ser objeto JSON");
            }
            return root.getAsJsonObject();
        } catch (JsonParseException e) {
            throw new IllegalArgumentException("JSON de cenario invalido: " + e.getMessage(), e);
        }
    }

    private static Command parseCommand(JsonObject cmd) {
        String type = require(cmd, "type").getAsString();
        JsonObject payload = cmd.has("payload") && cmd.get("payload").isJsonObject()
                ? cmd.getAsJsonObject("payload") : new JsonObject();
        return switch (type) {
            case "BUILD_FLEET" -> new BuildFleet(require(payload, "player").getAsInt(),
                    parseSelections(require(payload, "ships").getAsJsonArray()));
            case "MOVE_SHIP" -> new MoveShip(require(payload, "shipId").getAsString(),
                    parsePath(require(payload, "path").getAsJsonArray()));
            case "END_ACTIVATION" -> new EndActivation(require(payload, "shipId").getAsString());
            case "DECLARE_ENGAGEMENT" -> new DeclareEngagement(require(payload, "shipId").getAsString());
            case "END_TURN" -> new EndTurn(require(payload, "player").getAsInt());
            case "CONFIRM_RESULT" -> new ConfirmResult();
            case "PLACE_SHIP" -> new PlaceShip(require(payload, "shipId").getAsString(),
                    ArenaEdge.valueOf(require(payload, "edge").getAsString()),
                    parseSector(require(payload, "cell")),
                    Direction.valueOf(require(payload, "proa").getAsString()));
            case "ROTATE_SHIP" -> new RotateShip(require(payload, "shipId").getAsString(),
                    require(payload, "delta90").getAsInt());
            case "FIRE_WEAPON" -> new FireWeapon(require(payload, "shipId").getAsString(),
                    require(payload, "weaponSlot").getAsInt(),
                    parseSector(require(payload, "targetCell")));
            case "USE_SKILL" -> new UseSkill(require(payload, "shipId").getAsString(),
                    require(payload, "skillSlot").getAsInt());
            default -> throw new IllegalArgumentException("tipo de comando desconhecido no cenario: " + type);
        };
    }

    private static List<ShipSelection> parseSelections(JsonArray array) {
        List<ShipSelection> out = new ArrayList<>();
        for (JsonElement el : array) {
            JsonObject obj = el.getAsJsonObject();
            List<String> weapons = stringList(obj, "weaponIds");
            List<String> skills = stringList(obj, "skillIds");
            out.add(new ShipSelection(require(obj, "shipId").getAsString(), weapons, skills));
        }
        return out;
    }

    private static Sector parseSector(JsonElement el) {
        JsonObject obj = el.getAsJsonObject();
        return new Sector(require(obj, "x").getAsInt(), require(obj, "y").getAsInt());
    }

    private static List<Sector> parsePath(JsonArray array) {
        List<Sector> out = new ArrayList<>();
        for (JsonElement el : array) {
            JsonObject obj = el.getAsJsonObject();
            out.add(new Sector(require(obj, "x").getAsInt(), require(obj, "y").getAsInt()));
        }
        return out;
    }

    private static List<String> stringList(JsonObject obj, String key) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) {
            return List.of();
        }
        List<String> out = new ArrayList<>();
        for (JsonElement el : obj.getAsJsonArray(key)) {
            out.add(el.getAsString());
        }
        return out;
    }

    private static JsonElement require(JsonObject obj, String key) {
        if (!obj.has(key) || obj.get(key).isJsonNull()) {
            throw new IllegalArgumentException("campo obrigatorio ausente no cenario: " + key);
        }
        return obj.get(key);
    }

    private static String commandType(Command command) {
        return switch (command) {
            case BuildFleet ignored -> "BUILD_FLEET";
            case MoveShip ignored -> "MOVE_SHIP";
            case EndActivation ignored -> "END_ACTIVATION";
            case DeclareEngagement ignored -> "DECLARE_ENGAGEMENT";
            case EndTurn ignored -> "END_TURN";
            case ConfirmResult ignored -> "CONFIRM_RESULT";
            case PlaceShip ignored -> "PLACE_SHIP";
            case RotateShip ignored -> "ROTATE_SHIP";
            case FireWeapon ignored -> "FIRE_WEAPON";
            case UseSkill ignored -> "USE_SKILL";
        };
    }

    /** CLI headless: roda os cenarios embutidos (ou os recursos passados como argumento). */
    public static void main(String[] args) {
        List<String> scenarios = args.length == 0 ? BUILT_IN_SCENARIOS : List.of(args);
        boolean allOk = true;
        for (String resource : scenarios) {
            ScenarioOutcome outcome = runResource(resource);
            if (outcome.ok()) {
                System.out.println("OK   " + outcome.id() + " hash=" + outcome.finalHash()
                        + " runs=" + outcome.runs());
            } else {
                allOk = false;
                System.out.println("FAIL " + outcome.id() + " hash=" + outcome.finalHash()
                        + " failures=" + outcome.failures());
            }
        }
        if (!allOk) {
            System.exit(1);
        }
    }
}
