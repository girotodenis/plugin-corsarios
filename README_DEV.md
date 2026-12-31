# plugin-corsarios — Corsários vs Bucaneiros (Fase 1 · F1-S1)

Plugin JAR do NexusMod (PF4J) com núcleo de regras determinístico em Java 25 e apresentação
Java2D/Swing embutida no host. Build Maven multi-módulo alinhado ao `PLANO_EXECUCAO_TECNICA_v2.md`
(§1.3 módulos/pacotes, §1.7 config v2) e à pasta `arquitetura/` (docs 01, 02, 05, 08, 13).

## Estrutura

| Módulo | Papel |
| :--- | :--- |
| `corsarios-core` | Núcleo puro: config (`GameConfig`, `ConfigLoader`, `ConfigValidator`, `GameConfigCodec`), layout (`MapLayout`, `LayoutLoader`), modelo `Sector`. Guarda os dados versionados `src/main/resources/game_config.json` e `src/main/resources/maps/layout_01.json` (vão para a raiz do JAR do plugin). |
| `corsarios-app` | `GameSession` (bootstrap: carrega e valida config + `layout_01`; sessão viva do plugin). Sem Swing/host. |
| `corsarios-bot` | Esqueleto vazio do bot heurístico (F2). |
| `corsarios-presentation-java2d` | `com.dsg.corsarios.java2d.CorsariosScreenController` (`ControllerContent<JPanel>`) e painel placeholder `com.dsg.corsarios.java2d.screens.MainPanel`. |
| `corsarios-presentation-gdx` | Esqueleto libGDX/LWJGL3 compilando (`com.dsg.corsarios.gdx.GdxMatchApp`, `Lwjgl3Launcher`); sem renderização. |
| `corsarios-testing` | Apoio a fixtures/cenários (`TestSupport`). |
| `corsarios-plugin` | Adaptador NexusMod/PF4J: `CorsariosPlugin`, `CorsariosScreenProvider` (`@Extension`), `HostAdapter`, `PluginRuntime`; `plugin.properties`; shade final. **artifactId `plugin-corsarios`** → `target/plugin-corsarios-0.1.0-SNAPSHOT.jar`. |
| `tools/` | `test.sh`, `build.sh` e `settings.xml` do projeto. |

## Como rodar

```bash
./tools/test.sh      # suíte headless (JUnit 5) — mvn test
./tools/build.sh     # clean verify: testes + package + shade + JarContentTest (fase verify)
```

O JAR final sai em `corsarios-plugin/target/plugin-corsarios-0.1.0-SNAPSHOT.jar`.
Instalação no host: copiar para `<NexusMod>/dist/target/NexusMod-app/plugins/` (hot deploy em até
~2 s) ou Configurações → Plugins → instalar por upload.

### Observação sobre o Maven deste ambiente

O `~/.m2/settings.xml` local aponta o espelho `dpf-m2` para um Nexus interno inacessível neste
host. Por isso os scripts usam `tools/settings.xml`, que mantém o mesmo id de espelho (para
aproveitar o cache local) resolvendo pelo Maven Central. O artefato
`com.dsg.nexusmod:nexusmod-api:1.0.0` vem do repositório Maven local.

## Config (`§1.7 v2`)

- `gddVersion: "1.2"`, `schemaVersion: "1.0"`.
- Missões canônicas: `naufrago`, `polvora`, `blindagem`, **`posto_de_vigia`** (o validador rejeita
  `posto_de_vigia_farol` e qualquer id fora da lista).
- `lighthouse`: `enabled`, `center {x:4,y:4}`, `effect: vigia_farol`,
  `evaluateAt: start_of_round_after_mission_spawn`, `requiresSoleOccupant:true`, `blockedByStorm:true`,
  `revealsPositions:true`, `revealsExecutedMoves:true`, `duration`, `isMissionCard:false`,
  `excludesMissionSpawn:true`. O validador rejeita `lighthouse.center != (4,4)` no tabuleiro 9×9,
  bloqueia os invariantes acima e o `LayoutLoader` rejeita `lighthouse.enabled=true` sem
  `lighthouseSector` no layout.
- `skills.reparo_emergencia`: `usesPerArena: 1`, `resetOnNewArena: true`, `heal: 15` (GDD §K —
  invariantes bloqueados pelo validador).
- `readingAids`: `threatMapDefaultOn:false`, `threatMapOnlyNotActivatedEnemies:true`,
  `threatMapPredictsMovement:false` são invariantes bloqueantes (GDD §I); `mesaAberta:true` e
  `engagementPreview:true` são preferências/defaults e aceitam `false`.
- `layout_01.json`: 9×9 setores, 10 `arenaBlueprints` 12×12, `lighthouseSector`
  `{x:4, y:4, blueprint:"bp_lighthouse"}` navegável, com blueprint próprio exclusivo.
  **Escopo F1:** o `layout_01` usa somente terrenos `open` e `island` (e `bp_lighthouse` é todo
  `open`, sem ilha/obstáculo); os terrenos `cove`/`reef`/`fog`/`wind`/`storm` continuam na config
  para F2, mas não são adiantados no mapa da F1.

## Verificação (F1-S1)

- `./tools/test.sh`: ConfigValidator/ConfigLoader/LayoutLoader (aceita config/layout reais e
  rejeita inválidos), GameSession, contrato do plugin (descritor, `extensions.idx`, provider,
  controller headless).
- `./tools/build.sh`: gera o JAR sombreado e roda `JarContentTest` na fase `verify` (relocations
  Gson→`com.dsg.corsarios.shaded.gson`, `META-INF/services`, ausência de classes do host/PF4J/
  SLF4J/FlatLaf/libGDX/LWJGL e de Gson sem relocação, recursos obrigatórios).

## F1-S2 — Regras puras (working tree, sem commit até validação do Arquiteto)

Implementadas em `corsarios-core` (Java puro, sem IO/relógio/RNG de JDK):

- `core.rules.FleetValidator` — montagem de frota (CA-F1-01), custos/slots lidos de `GameConfig`.
- `core.rules.AngleRules` (+ `core.model.Direction`) — D1: 8 direções, wrap8, FRONTAL/LATERAL/POPA;
  arma de arco (`ignoresAngle`/`kind=ARC`) força FRONTAL.
- `core.rules.DamageCalculator` — subconjunto F1: `max(0, floor(base×ângulo×pólvora) − defesa − bracePorCarga×cargas)`;
  Evasão e Pólvora vêm da config; todas as cargas de Brace são consumidas no ataque mesmo com dano 0.
- `core.rules.RangeRules` — Chebyshev, alcance da config, hook `fogDense` para F2, área 3×3 recortada.
- `core.rules.LineOfSight` — D2 supercover; origem/destino não bloqueiam; empate de quina inclui as
  duas células laterais (se qualquer uma bloquear, bloqueia).
- `core.rules.ArenaMovementRules` — D4–D5: `PA_turno = PA_Base + bônus`;
  `PA_movimento_máx = min(PA_Base, max(0, Velame − Sobrecarga))` (bônus não eleva o teto);
  90° grátis + giros extras a 1 PA; alcance de movimento em grade (BFS 8 vizinhos, ilha bloqueia).
- `core.rules.BoardMovementRules` — F1: orçamento `min(boardMove, max(0, Velame))`, ilha intransponível.
- `core.rng.RngService`/`RngStreams` + `core.model.RngCounters` — ADR-0012: stream seed =
  SHA-256(`seed|stream`) primeiros 8 bytes; SplitMix64; contadores imutáveis no estado; consultas não consomem RNG.
- `core.flow.StateHash` + `core.model.MatchState`/`MatchPhase` — JSON canônico e SHA-256 do estado mínimo.

Fixture reutilizável: `corsarios-testing/src/main/resources/fixtures/damage_vectors.json` (Anexo A.1, vetores 1–12),
verificada por `DamageVectorsFixtureTest`.

## F1-S3 — Núcleo do tabuleiro (working tree, sem commit até validação do Arquiteto)

- Modelo: `MatchState` ampliado (frotas, navios, tabuleiro, jogador ativo/navio ativo, `eventSeq`,
  `rngCounters`, estatísticas mínimas), `BoardState`, `ShipState`, `MissionState`, `FleetEntry`,
  `MatchStats`, `MatchStateCodec` (`toJson`/`fromJson` + JSON canônico). `StateHash` cobre o estado completo.
- Comandos/eventos: `command/` (`BuildFleet`, `MoveShip`, `EndActivation`, `DeclareEngagement`, `EndTurn`,
  `ConfirmResult`), `event/` (`EventType`, `DomainEvent`) e `flow/ActionResolver` (única porta de mutação;
  rejeição emite `CommandRejected{reasonCode, details, command}` sem mutar estado).
- Fluxo: `MatchFlow` + `TurnScheduler` — `FLEET_BUILD → BOARD_SETUP → BOARD_TURN`, alternância de turnos
  completos, início de rodada F1 (spawn de missão → primeiro turno), `END_TURN`, flags de ativação/movimento.
  Posicionamento inicial determinístico (interpretação documentada): P0 nas 3 fileiras sul, P1 nas 3
  fileiras norte, colunas centro-para-fora, proa N/S. `BOARD_SETUP` roda dentro da resolução que completa
  as duas frotas (eventos `ShipPlaced`, `MissionSpawned`, `TurnStarted`).
- Regras: `VisibilityRules` (visão base `board.visionRadius`), `MissionRules` (Pólvora: spawn 2 iniciais,
  máx. 3, +1/rodada, ≥3 setores de navios, navegável/livre, ≠ Farol, stream `mission_spawn`; coleta ao
  terminar ativação; bônus no navio sem acumular por tipo), `EngagementRules` (`canDeclare`, `participants`,
  `preview(state, attackerId, viewerPlayer)` com contadores/distâncias/contato/blueprint, sem RNG).
  `DECLARE_ENGAGEMENT` na F1-S3 valida, coleta a missão do setor de contato ANTES de declarar
  (`MissionCollected` → `EngagementDeclared` → `ActivationEnded`, aplicando o bônus ao navio e
  removendo a missão do tabuleiro), registra participantes e encerra a ativação permanecendo em
  `BOARD_TURN` (a transição a `ARENA_DEPLOY` e a arena entram na F1-S4, stub temporário).
  O auto-deploy determinístico do `BOARD_SETUP` está registrado em `DECISOES_TECNICAS.md` (nota
  de implementação F1-S3) porque afeta goldens.
- `corsarios-testing`: `ScenarioRunner` (3 execuções, comparação de hash/expect, checagem opcional
  `previewMatchesDeclaration`) e cenários JSON em `fixtures/scenarios/`: `board_basic`, `missions_powder`,
  `engagement_basic`, `engagement_preview_matches`, `engagement_contact_mission`.

## F1-S4 — Núcleo da arena (working tree, sem commit até validação do Arquiteto)

- `DECLARE_ENGAGEMENT` agora transita de verdade `BOARD_TURN → ARENA_DEPLOY`: coleta a missão do
  setor de contato antes da declaração (`MissionCollected` → `EngagementDeclared` → `ArenaStarted` →
  `ArenaRosterBuilt` → `ActivationEnded`), herda o blueprint 12×12 do `sectorBlueprint` do contato,
  monta o roster dos participantes (ambos os lados a ≤2 setores) e a ordem de implantação
  (defensor primeiro, alternando com o atacante). O atacante (quem declarou) age primeiro.
- Modelo: `ArenaState` (grade 12×12, `blueprintId`, `sourceSector`, atacante/defensor, borda do
  defensor, ordem/índice de implantação, roster `ArenaShipState`, jogador ativo, rodada e turnos),
  `ArenaShipState` (posição/proa na arena, PA restante/máximo, bônus de PA e Sobrecarga como campos
  prontos para F2 — 0 na F1, giro grátis, armas disparadas no turno, Evasão, Brace, flag de ativação)
  e `ArenaEdge` (N/E/S/W). `MatchState.arena` entra no codec/`StateHash` (null explícito fora da arena).
- Comandos novos: `PlaceShip{shipId, edge, cell, proa}`, `RotateShip{shipId, delta90}`,
  `FireWeapon{shipId, weaponSlot, targetCell}`, `UseSkill{shipId, skillSlot}`. `MOVE_SHIP`,
  `END_ACTIVATION` e `END_TURN` passam a atuar também em `ARENA_TURNS` conforme a fase.
- Implantação (D11): defensor escolhe a borda no primeiro `PLACE_SHIP`; atacante usa a oposta; cada
  navio em uma das `arena.deployRows` (3) fileiras da sua borda, célula livre e navegável; proa em 8
  direções; ordem defensor→atacante alternada; ao completar: `DeployPhaseChanged` +
  `TurnStarted` (atacante age primeiro) → `ARENA_TURNS`.
- Ativação/turnos: a ativação começa implicitamente no primeiro comando do navio no turno (não há
  comando `ACTIVATE_SHIP` no contrato §1.6); `PA_turno = PA_Base + apBonus`, `PA_movimento_máx =
  min(PA_Base, max(0, Velame − Sobrecarga))`; `MOVE_SHIP` em grade (8 vizinhos, 1 PA por passo, ilha
  bloqueia, não entra em célula ocupada por outro navio, vários `MOVE_SHIP` por ativação dentro do
  teto); `ROTATE_SHIP` ±90° (±1 apenas), 90° grátis por ativação + 1 PA por 90° extra.
- Armas F1 (`WeaponRules`): `canhao_leve` (direto, LoS por ilha, alcance 5, ângulo D1, alvo inimigo
  vivo) e `morteiro` (arco, alcance 8, sem LoS, 3×3 recortado, atinge todos os navios vivos na área
  incluindo aliados e o próprio atirador se estiver nela, ignora ângulo/Armadura). Demais armas da
  config são rejeitadas com `ARMA_NAO_SUPORTADA` (F2). Dano via `DamageCalculator` (Evasão/Brace do
  alvo; Pólvora do atirador); todas as cargas de Brace do alvo são consumidas no ataque recebido
  mesmo com dano 0; `ShipSunk` quando Casco ≤ 0; `ArenaEnded` + `ARENA_HARVEST` quando um lado fica
  sem navios vivos em arena (retorno/colheita = F1-S5, stub).
- Skill F1 (`USE_SKILL`): somente `manobra_evasao` (1 PA, +3 Defesa da config, 1 uso/turno, expira no
  início do próximo turno do dono; `SkillUsed` → `EvasionApplied` → `APSpent`). `Brace`: ao
  `END_ACTIVATION`, cada PA não gasto vira 1 carga (`BraceGained`); sem teto extra além do próprio PA
  do turno; expira no início da próxima ativação; `-4` por carga (config) no próximo ataque recebido.
- Cenários novos em `fixtures/scenarios/`: `arena_duel` (Canhão Leve + ângulo + LoS bloqueada por
  ilha + rejeição esperada), `arena_mortar_friendly_fire` (3×3 com aliado e recorte de borda),
  `arena_brace` (acúmulo, consumo total com dano 0 e segundo tiro), `arena_evasion` (Evasão, dano
  reduzido, expiração e reuso) e `arena_deploy` (2×2, borda/3 fileiras/alternância/proa/atacante age
  primeiro + rejeições esperadas). Cenários da F1-S3 de engajamento passam a terminar em `ARENA_DEPLOY`.

## Pendências declaradas

- **Smoke visual no host NexusMod real** (carregar o JAR, abrir `corsarios.tela` e ver a tela vazia)
  não foi executado neste ambiente: o app host não está buildado/instalado aqui. O contrato foi
  verificado por testes e inspeção do JAR.
- Módulo GDX apenas como esqueleto compilando; execução com display fica para F1-S6/F2.
- F1-S5 em diante (colheita/retorno, VictoryChecker, Resultado) ainda não implementadas — aguardando validação do Arquiteto.
