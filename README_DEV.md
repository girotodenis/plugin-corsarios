# plugin-corsarios — Corsários vs Bucaneiros (Fase 1 · release v0.1.1 — arte F1 sobre greybox)

Plugin JAR do NexusMod (PF4J) com núcleo de regras determinístico em Java 25 e apresentação
Java2D/Swing embutida no host. Build Maven multi-módulo alinhado ao `PLANO_EXECUCAO_TECNICA_v2.md`
(§1.3 módulos/pacotes, §1.7 config v2) e à pasta `arquitetura/` (docs 01, 02, 05, 08, 13).

Histórico local na `main` (sem push): F1-S1 `264466e` · F1-S2 `c214ffd` · F1-S3 `0fd05dc` · F1-S4 `e08362b` · F1-S5 `3262d88` · F1-S6 `d1c3124` · F1-P5 `4180bce` · F1-P6 `30755a1` · F1-P7 `5ca922f` · release `v0.1.0` `66decb9` (tag anotada `v0.1.0`) · integração de arte F1 `6e49b9e` · release `v0.1.1` (bump 8 poms + correções de UI; tag anotada `v0.1.1`).

## Estrutura

| Módulo | Papel |
| :--- | :--- |
| `corsarios-core` | Núcleo puro: config/layout (`GameConfig`, `ConfigLoader`, `ConfigValidator`, `LayoutLoader`), modelo (`MatchState`, `ArenaState`, `ShipState`, `BoardState`...), comandos/eventos, regras F1 (`core.rules`), fluxo (`ActionResolver`, `MatchFlow`, `StateHash`) e debug (`core.debug`). Dados versionados `src/main/resources/game_config.json` e `maps/layout_01.json` (raiz do JAR do plugin). |
| `corsarios-app` | `GameSession` (dona do `MatchController`/`HumanInputSource`/`SwitchableRenderPort` da partida em memória), `MatchController`, `ReplayLog` (delega ao `MatchEventLog` JSON do core), portas/`HumanInputSource`, pipeline de assets F1-P7 (`app.assets`). Sem Swing/host. |
| `corsarios-bot` | Esqueleto vazio do bot heurístico (F2). |
| `corsarios-presentation-java2d` | `CorsariosScreenController` (`ControllerContent<JPanel>`) + `GameRootPanel` com 5 telas (Menu, Montagem, Tabuleiro, Arena, Resultado) desenhadas com artes da entrega F1 e fallback greybox (`-Dcorsarios.art.disabled=true`) + `DebugConsolePanel`, widgets (Mesa Aberta, Prévia de Engajamento, DebugOverlay, PA), render isométrico/câmera/`TargetPreview`, `ArtAssets` (artes F1), `J2dAtlasLoader` (F1-P7). |
| `corsarios-presentation-gdx` | Esqueleto libGDX/LWJGL3 compilando (`com.dsg.corsarios.gdx.GdxMatchApp`, `Lwjgl3Launcher`); sem renderização. |
| `corsarios-testing` | `ScenarioRunner` (13 cenários determinísticos em 3 execuções, hash golden), `TestSupport` e fixtures (`damage_vectors`, `movement_vectors`, `fleet_vectors`, 3 blueprints de teste, cenários). |
| `corsarios-plugin` | Adaptador NexusMod/PF4J: `CorsariosPlugin`, `CorsariosScreenProvider` (`@Extension`), `HostAdapter`, `PluginRuntime`; `plugin.properties`; shade final. **artifactId `plugin-corsarios`** → `target/plugin-corsarios-0.1.1.jar`. |
| `tools/` | `test.sh`, `build.sh` e `settings.xml` do projeto. |

## Como rodar

```bash
./tools/test.sh      # suíte headless (JUnit 5) — mvn test
./tools/build.sh     # clean verify: testes + package + shade + JarContentTest (fase verify)
```

O JAR final sai em `corsarios-plugin/target/plugin-corsarios-0.1.1.jar`.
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

## Verificação (build/testes · F1-S7: 287 testes no verify)

- `./tools/test.sh`: ConfigValidator/ConfigLoader/LayoutLoader (aceita config/layout reais e
  rejeita inválidos), GameSession, contrato do plugin (descritor, `extensions.idx`, provider,
  controller headless).
- `./tools/build.sh`: gera o JAR sombreado e roda `JarContentTest` na fase `verify` (relocations
  Gson→`com.dsg.corsarios.shaded.gson`, `META-INF/services`, ausência de classes do host/PF4J/
  SLF4J/FlatLaf/libGDX/LWJGL e de Gson sem relocação, recursos obrigatórios).

## F1-S2 — Regras puras (commit local c214ffd)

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

## F1-S3 — Núcleo do tabuleiro (commit local 0fd05dc)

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

## F1-S4 — Núcleo da arena (commit local e08362b)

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

## F1-S5 — Colheita/Retorno/Fim (commit local 3262d88)

- **Colheita automática da arena:** ao terminar a arena (`ARENA_HARVEST`), a resolução do disparo que
  zerou um lado executa a colheita de forma determinística: emite `ArenaEnded` → `ArenaHarvested` →
  (`MatchEnded` se a partida acabar); `ArenaState` é limpo (`MatchState.arena=null`). Se a frota global
  de um lado não zerou, volta a `BOARD_TURN` do mesmo jogador ativo (atacante que declarou), com
  `activeShipId=null`, para continuar ativando os navios restantes; se zerou, vai a `RESULT`.
  Comandos de arena em `ARENA_HARVEST` (estado transitório/manual) são rejeitados com `FASE_INVALIDA`.
- **Retorno:** navios afundados saem de `ships` e das `fleets`; sobreviventes mantêm Casco/Velame no
  `ShipState` (fonte única) e posição/proa no tabuleiro; PA/Brace/Evasão são de `ArenaShipState`
  (descartado, portanto resetados). Bônus de missão de tipo `COMBAT` (na F1: `polvora`) são
  consumidos ao fim da arena para os navios que participaram, mesmo sem uso; quem não participou
  mantém o bônus.
- **VictoryChecker** (`core.rules.VictoryChecker.evaluate(state) → {result, winner, reason}`, visão P0
  `VICTORY/DEFEAT/DRAW/NONE`; `winner` 0/1, 2 empate, -1 em andamento): frota de P1 zerada → `VICTORY`
  (`FROTA_INIMIGA_ANULADA`); frota de P0 zerada → `DEFEAT` (`FROTA_PROPRIA_ANULADA`); as duas frotas
  globais zeradas no mesmo evento → `DRAW` (`AMBAS_AS_FROTAS_ANULADAS`). O empate/fim da arena
  (`winner=-1`/`AMBOS_ANULADOS` ou `FROTA_ANULADA`) é distinto do empate da partida.
- **`MatchState`:** campos novos `winner` (-1/0/1/2) e `endReason` (null em andamento), incluídos no
  codec/`StateHash` (goldens atualizados). `RESULT` congela o estado: `activePlayer=-1`,
  `activeShipId=null`, `arena=null`; somente `CONFIRM_RESULT` é aceito (emite `MatchClosed`, novo tipo
  em `EventType`, e avança `eventSeq`); demais comandos são rejeitados com `FASE_INVALIDA`/
  `RESULTADO_NAO_DISPONIVEL`.
- **`MatchStats` mínimo ampliado:** `arenasPlayed`, `shipsSunk`, `damageDealt` (dano efetivo ao Casco =
  Σ(hpBefore−hpAfter), ambos os lados; golpe final limitado ao Casco restante), `rounds` (maior rodada
  de tabuleiro na colheita), além de `missionsSpawned/Collected`, `moves` (tabuleiro + arena),
  `engagements`.
- **Cenários novos:** `slice_full_match` (montagem → tabuleiro → 2 arenas com retorno no meio →
  `RESULT` com `CONFIRM_RESULT`; CA-F1-09, hash estável em 3 execuções) e `return_persistence`
  (Casco/Velame persistem, afundado não volta, Pólvora consumida ao fim da arena, Evasão/Brace
  resetam via descarte da arena). Todos os 12 cenários tiveram goldens atualizados (novos campos de
  estado/estatísticas) e seguem determinísticos em 3 execuções.

## F1-S6 — Apresentação greybox Java2D/Swing (aprovada pelo Arquiteto; commit local d1c3124)

- **`corsarios-app` (sem Swing/host):** portas `InputSource`/`RenderPort`/`AudioPort`/`ClockPort`/
  `StoragePort` + `SwitchableRenderPort` (delegate trocável); `MatchController` (resolve via
  `ActionResolver`, publica estado/eventos, registra rejeição e hash/JSON para debug);
  `HumanInputSource` (fila de comandos); `ReplayLog` (delega ao `MatchEventLog(Format.JSON)` do
  `core.debug` — F1-P6 — uma linha JSON canônica por evento com `stateHash`, persistível via
  `StoragePort`); **`GameSession` é a dona do `MatchController`/`HumanInputSource`/`SwitchableRenderPort`
  da partida em andamento** (sem Swing/JPanel): sobrevive ao descarte do controller da tela pelo host
  (arquitetura 02 §6 / ADR-0009).
- **Ciclo de vida / reabertura da tela (correção obrigatória do Arquiteto):** `GameRootPanel` se
  registra como `RenderPort` ativo em `GameSession.attachRenderPort(this)` e, no `dispose()`, remove
  seu listener do `MatchController` e se desregistra (`detachRenderPort(this)`, sem derrubar um painel
  mais novo); a `GameSession` guarda apenas estado/aplicação e não retém painel Swing descartado.
  Quando o host cria um novo `CorsariosScreenController`/`GameRootPanel` com a mesma sessão, o painel
  se re-vincula ao mesmo `MatchController` e retoma a tela/fase/seed/hash do `MatchState` em que estava
  (Menu sem partida; Montagem/Tabuleiro/Arena/Resultado conforme a fase), inclusive com partida em
  andamento na Arena; comandos do novo painel seguem no mesmo estado.
- **`corsarios-presentation-java2d`:** `CorsariosScreenController` agora entrega o `GameRootPanel`
  com `CardLayout` nas 5 telas greybox + `DebugConsolePanel`:
  - **Menu** (`Jogar` e botão secundário "Sair do jogo (pelo NexusMod)", seed padrão visível; no modo
    embutido o botão orienta a usar a navegação do host e informa que a partida fica guardada — não
    promete fechar o aplicativo); **Montagem** (J1 depois J2, 4 cascos, 1–5 navios,
    orçamento 100 pts, armas/skills F1, validação pelo `FleetValidator` do core); **Tabuleiro 9×9**
    (seleção/movimento, encerrar ativação com coleta de Pólvora, encerrar turno, prévia de
    engajamento com Confirmar/Cancelar, Mesa Aberta, HUD de frota/missões/log); **Arena 12×12**
    (implantação com borda/proa/zona de 3 fileiras, turnos, PA total × movimento em pips, giro
    Q/E, armas 1–5, skills 6–9, Brace/Evasão, prévia de tiro, Mesa Aberta, HUD da ficha do navio
    ativo); **Resultado** (vitória/derrota/empate 0×0 via `winner`/`endReason`, estatísticas,
    Revanche/Menu).
  - **Render:** `IsoMath` 2:1 + picking exato, `Camera2D` (fit inicial, pan WASD/setas/arrastar botão
    do meio, zoom na roda 0.4–1.25/2.5, Home), `BoardRenderer`/`ArenaRenderer`, `PreviewRenderer`
    (destaques verdes/âmbar/coral), `TargetPreview` (alcance, LoS, área 3×3, custo PA, ângulo e dano
    estimado usando `RangeRules`/`LineOfSight`/`WeaponRules.computeHit` — mesma regra do
    `ActionResolver`, garantindo prévia = dano aplicado), `Pathfinder` (caminho mínimo para `MOVE_SHIP`).
  - **Widgets:** `ShipStatePanel` (Mesa Aberta F1, somente leitura: armas já disparadas, Evasão,
    Brace, Pólvora, Casco/Velame/proa, PA; no Tabuleiro só navio visível pela `VisibilityRules`),
    `EngagementPreviewOverlay` (contadores “Você leva N · Inimigo leva M”, contato, blueprint,
    distância 0/1/2 por candidato, aviso de Neblina reservado), `ApPips`, `DebugOverlayPanel`
    (consome `DebugOverlayModel.of(state, selectedId).text()` do `core.debug` — F1-P6; F3/botão Debug).
  - **Input:** HumanInputSource → `MatchController`; teclas: `Tab` próximo navio, `Espaço` encerrar
    ativação, `E` engajar/prévia, `T` encerrar turno, `Q/E` girar, `1–5` armas, `6–9` skills, `Esc`
    cancela, `WASD`/setas câmera, roda zoom, `Home` centra, `F1` ajuda, `F3` debug.
  - **Debug:** `DebugConsolePanel` (seed/estado/hash/JSON canônico/últimas linhas do ReplayLog e nova
    partida com seed escolhida) — sem `JFrame` top-level (modo embutido do host). `GameRootPanel`
    mantém o console aberto quando um comando muda o estado mas NÃO a fase (apenas atualiza o texto) e
    só sai para a tela da nova fase quando `phase` muda (`debugPhase` capturado na abertura).
- **Testes (`corsarios-presentation-java2d`, JUnit 5 headless):** `PresentationFlowTest` (Menu →
  Montagem J1/J2 → Tabuleiro → Debug), `BoardPanelTest` (prévia = participantes reais, cancelar não
  altera estado, movimento/coleta/Pólvora, Mesa Aberta oculta inimigo fora da visão), `ArenaPanelTest`
  (implantação, giro grátis/pago, movimento, prévia = dano aplicado com Canhão Leve e Morteiro com
  fogo amigo/Brace, Evasão, encerrar ativação/turno), `RenderMathTest` (IsoMath/câmera/textos),
  `HeadlessPaintTest` (pinta as 5 telas em 1280×800 e 1920×1080 em `BufferedImage`; com
  `-Dcorsarios.screenshots.dir=<pasta>` salva PNGs), **`PresentationLifecycleTest` (5)**: dispose →
  nova abertura com a mesma `GameSession` preservando `MatchState`/hash/tela/fase no Tabuleiro e na
  Arena (e continuando a partida pelo novo painel), remoção de listener/renderPort do painel antigo,
  `DebugConsole` só sai quando a fase muda, `DebugOverlayPanel` consumindo `DebugOverlayModel` e
  rótulo/texto do botão secundário do Menu no modo embutido.
- **Evidência local:** capturas headless geradas em 1280×800 e 1920×1080 (menu, montagem, tabuleiro
  com prévia de engajamento + Mesa Aberta, arena em implantação, arena com prévia de tiro, resultado)
  — pasta fora do repositório `Documentos/corsarios_vs_bucaneiros/evidencias/` (ver
  `EVIDENCIAS_F1-S6.md`) e reproduzíveis por `HeadlessPaintTest` com `-Dcorsarios.screenshots.dir`.
- **Persistência (escopo):** a partida é preservada **em memória** enquanto o plugin/carregamento
  durar (sessão do host); não há snapshot em disco — persistência em disco/save é F2 (ADR-0009).
- **Validação visual no host real:** o smoke visual no NexusMod AppImage (carregar o JAR, abrir
  `corsarios.tela`, jogar as duas partidas hotseat e capturar evidências) segue **pendente** neste
  ambiente — CA-F1-10/F1-S7.

## F1-P5 — Fixtures e cenários de regressão (commit local 4180bce)

- **Fixtures em `corsarios-testing/src/main/resources/fixtures/`:** `damage_vectors.json` (12 vetores
  do Anexo A.1; revisado, sem alteração desde a F1-S2), `movement_vectors.json` (tabuleiro A3-21/22,
  arena PA/movimento A3-23/24, rotação D4-01..06 e `f2Pending`), `fleet_vectors.json` (10 vetores de
  frotas válidas/inválidas para CA-F1-01), 3 blueprints 12×12 de teste em `blueprints/`
  (`bp_teste_aberto`, `bp_teste_corredor`, `bp_teste_arquipelago`) e 13 cenários em `scenarios/`.
- **Cenário novo `arena_mortar_mutual_draw`:** 0×0 no mesmo Morteiro → `RESULT` com winner=2 e
  `AMBAS_AS_FROTAS_ANULADAS` (hash `1126306a3147e94897039b2568da5abc6f0668e6afc164279750e1fa5ed33021`),
  somando 13 cenários determinísticos em 3 execuções (`ScenarioRunnerTest`).
- **Testes de fixture:** `FleetVectorsFixtureTest`, `MovementVectorsFixtureTest`,
  `TestBlueprintsFixtureTest` (4) e `DamageVectorsFixtureTest`.
- **Fechamento D1–D22:** conferência registrada em `DECISOES_TECNICAS.md` §§8–9 e validada pelo
  GD/Produtor (`ATA_VALIDACAO_D1_D22.md`); ver seção de pendências.

## F1-P6 — Instrumentação de debug no core (commit local 30755a1; integrada à apresentação na F1-S6 d1c3124)

- **Core puro (`corsarios-core`, novo pacote `core.debug`, sem I/O/Swing):**
  - `EventLogFormatter`: `formatLine(state, stateHash, event)` e `formatJsonLine(...)` determinísticos com
    `seq`, `type`, `phase`, `round`, `activePlayer`, `payload` resumido (chaves ordenadas; texto
    truncado em 120 chars) e `stateHash` (calcula `StateHash.of(state)` se nulo).
  - `MatchEventLog`: logger determinístico em memória (modo `TEXT`/`JSON`), agrupa um lote de eventos
    com fase/rodada/ativo/hash do estado resultante; `lines()`, `text()`, `clear()`; sem I/O.
  - `DebugSnapshot`: snapshot imutável somente-leitura (`of(state)`) com seed, mapa, fase, rodada,
    jogador/navio ativo, `eventSeq`, `stateHash`, `winner`/`endReason`, contagens de frota, `MatchStats`,
    status de cada navio (Casco/Velame/posição/proa/bônus/flags) e runtime de arena (PA/movimento/Brace/
    Evasão/armas) + metadados da arena; `toText()` determinístico.
  - `DebugOverlayModel`: modelo somente-leitura do overlay (`of(state, shipId)`) com `snapshot()`,
    `selectedShip()` e `text()` (inclui PA/status do navio selecionado na arena ou no tabuleiro).
- **Testes (`corsarios-core`):** `EventLogFormatterTest` (6), `MatchEventLogTest` (5) e
  `DebugSnapshotTest` (6) = 17 testes. **Integração na apresentação (F1-S6, commit d1c3124):** `DebugOverlayPanel` consome
  `DebugOverlayModel.of(state, selectedId).text()` e o `ReplayLog`/`MatchController` delega ao
  `MatchEventLog(Format.JSON)` — sem acoplar Swing ao core.

## F1-P7 — Pipeline de assets: atlas JSON+PNG, âncoras/pivôs e validação (aprovada pelo Arquiteto; integrada à main no commit 5ca922f)

Implementado em worktree próprio (`plugin-corsarios-p7`, branch `feat/f1-p7-assets`), rebaseado sobre a `main` pós-F1-S6 e integrado à `main` local no commit `5ca922f` (sem push). A apresentação greybox continua desenhando formas geométricas da paleta; a troca por atlas fica para F2/F3.

- **Modelo/parser/validador sem IO de arquivo nem Swing/GL (`corsarios-app`, pacote `com.dsg.corsarios.app.assets`):**
  - `AtlasFrame` (x,y,w,h,rotate?,pivot? em convenção libGDX y-up), `AtlasMeta` (logicalId, anchor normalizada 0..1, facing, padding, sizeClass), `AtlasDocument` (frames físicos + metadados + `parseIssues`).
  - `AtlasParser`: lê JSON estrito via `JsonReader` (`lenient=false`, sem a leniência do `JsonParser`); `parse(Reader)` apenas consome o Reader do chamador (não fecha); detecta chaves duplicadas em `frames`/`corsarios.frames` (`DUPLICATE_FRAME_NAME`) e campos duplicados (`DUPLICATE_FIELD`); JSON malformado/estrutura inválida lança `AtlasFormatException` com mensagem clara. Suporta `rotate` booleano (`true` = 90° horário) ou `90/270`.
  - `AssetIds`: convenção do Guia §11/`07` §1 com helpers reutilizáveis `shipFrameName/shipLogicalId`, `tileFrameName/tileLogicalId`, `iconFrameName/iconLogicalId`, `vfxFrameName/vfxLogicalId` e `parseFrameName`/`canonicalLogicalId`. Formatos: `ship_{tipo}_{facao}_{dir}_{estado}` ↔ `ship/{tipo}/{facao}/{dir}/{estado}` (8 direções 0..7; estados `idle,navegar,girar,disparar,receber_dano,brace,evasao,afundar`); `tile_{bioma}_{elemento…}` ↔ `tile/{bioma}/{elemento…}`; `icon_{id…}_{estado}` ↔ `icon/{id…}/{estado}` (estados `normal,ativo,desabilitado,bloqueado`); `vfx_{efeito…}_{fase}` ↔ `vfx/{efeito…}/{fase}` (fase pode ser numérica, ex.: `0`). Tudo em `snake_case` minúsculo sem acento.
  - `AssetValidator` + `AssetValidationResult`/`AssetIssue` (severidade, código estável, frame, mensagem): ids duplicados (frame/logicalId); frame referenciado inexistente (`MISSING_ATLAS_FRAME`) e **órfão é ERRO** (`ORPHAN_FRAME`, checklist `07` §9); `pivot` dentro do frame (`PIVOT_OUT_OF_BOUNDS`) e aviso de divergência com o anchor (`ANCHOR_PIVOT_MISMATCH`, tolerância 1 px); `anchor` 0..1 (`MISSING_ANCHOR`/`ANCHOR_OUT_OF_RANGE`); `padding` mínimo de navio **16 px por padrão, configurável** (`Options.withShipMinPadding`, `MISSING_PADDING`/`PADDING_INSUFFICIENT`/`PADDING_EXCEEDS_FRAME`); `facing` 0..7 e coerente com a direção do nome em navios (`MISSING_FACING`/`FACING_OUT_OF_RANGE`/`FACING_MISMATCH`); nome fora da convenção (`INVALID_FRAME_NAME`) e `logicalId` diferente do canônico (`INVALID_LOGICAL_ID`/`MISSING_LOGICAL_ID`); `sizeClass` (`INVALID_SIZE_CLASS`, aviso `MISSING_SIZE_CLASS` em navio); `schemaVersion` `1.0` (`MISSING_CORSARIOS_BLOCK`/`MISSING_SCHEMA_VERSION`/`UNSUPPORTED_SCHEMA_VERSION`); `INVALID_FRAME_RECT`.
  - **Lote de navios configurável/por parâmetro:** `Options.requireShipBatch(tipo, faccao, estado)` (ou `requireShipStates(...)`) exige as 8 direções 0..7 (`MISSING_DIRECTION`). Por padrão a lista é vazia para não bloquear o greybox/F1; F2/F3 configuram os lotes exigidos.
  - Nenhum número de regra de jogo no módulo (16 px é a especificação de padding do Guia §11/`07` §3, ajustável nas opções).
- **Loader Java2D (`corsarios-presentation-java2d`, pacote `com.dsg.corsarios.java2d.assets`):**
  - `J2dAtlasLoader.fromResources(json, png[, classLoader[, options]])` / `fromStreams(readerJson, png[, options])`: valida com `AssetValidator` (opções padrão; há overload de `fromResources` com `Options` para greybox) e recorta via `ImageIO`, com **cache por `logicalId`** (mesma instância `AtlasRegion` em `region`/`regionByFrameName`). `fromStreams` apenas consome Reader/InputStream do chamador (não fecha); `fromResources` fecha os streams que abriu. Funciona headless (`-Djava.awt.headless=true`).
  - `AtlasRegion`: imagem recortada ARGB, `frameName`, `logicalId`, `pivotX/pivotY` em px Java2D (x da esquerda, y do topo), `anchorX/anchorY` normalizados, `facing`, `sizeClass`, `padding`; `drawX(cx)=cx-pivotX`, `drawY(cy)=cy-pivotY`, `draw(g,cx,cy)` desenha em `(cx-pivotX, cy-pivotY)`, `anchorPoint(cx,cy)` = ponto da âncora (para anel de seleção) e é `(cx,cy)` quando pivot e anchor são coerentes.
  - **Convenção de coordenadas documentada:** o JSON segue libGDX (origem inferior esquerda, y para cima; `w,h` = dimensões sem rotação; `rotate:true/90/270` = retângulo empacotado girado, ocupando `h×w`). O loader converte para y-down do Java2D (`topo = alturaAtlas - y - alturaEmpacotada`), converte `pivot` libGDX para Java2D (`pivotY = h - pivotY_json`; se ausente, deriva de `anchor`: `round(anchor.x*w)`, `round((1-anchor.y)*h)`) e desfaz a rotação 90/270 no recorte.
  - Erros claros (`AtlasLoadException`, pt-BR): id lógico desconhecido, frame desconhecido/sem metadados, recurso ausente no classpath, PNG inválido/ilegível, JSON malformado, atlas inválido pela validação, frame fora dos limites do PNG.
- **Fixture de teste (pequena, sem binário grande):** `corsarios-presentation-java2d/src/test/resources/fixtures/atlas/atlas_greybox_exemplo.json` + `.png` (128×128, 662 B, 5 frames: 2 navios Escuna corsária dir 0/1 `idle`, 1 tile, 1 ícone, 1 VFX; cores sólidas distintas por frame para provar o recorte).
- **Testes novos (23):** `corsarios-app` — `AssetIdsTest` (3) e `AtlasParserValidatorTest` (12: inclui Reader do chamador não fechado); `corsarios-presentation-java2d` — `J2dAtlasLoaderTest` (8: carrega/corta o fixture e confere cores/dimensões, cache, coordenadas de desenho/âncora, desenho em `Graphics2D`, rotação 90° e 270°, streams do chamador não fechados + overload com `Options`, erros claros). Cobertura dos casos inválidos pedidos: id duplicado (frame e logicalId), frame referenciado inexistente, órfão, pivô fora do frame, âncora fora de 0..1, padding insuficiente/ausente/excedido, direção faltando em lote de navios, nome fora da convenção, `logicalId` inválido, JSON malformado.
- **Dependência:** `corsarios-app/pom.xml` declara explicitamente `com.google.code.gson:gson` (mesmo artefato/versão já gerenciado no parent e já usado pelo core; continua relocado no shade do plugin — sem nova dependência externa).

## Integração visual — artes da entrega F1 (integrada em `6e49b9e`; release v0.1.1)

- **Entrega do Artista:** pacote `artes/entrega_f1/` (`manifest_f1.json`, `README_ENTREGA_F1.md`),
  incluindo o kit **Bucaneiros** recolorido (64 sprites 8 direções 1x/2x) e os assets F1
  (ilustrações de menu/resultado, tiles HD, farol, marcadores, UI textless, ícones 96x96, VFX).
- **Recursos empacotados (`corsarios-presentation-java2d/src/main/resources/assets/art/`):**
  `backgrounds/` (key art do menu, vitória, derrota), `tiles/` (mar profundo/raso/espuma, ilha,
  rochedo, enseada, neblina, recife, tempestade, vento), `lighthouse/` (5 estados), `missions/`
  (Pólvora e demais marcadores), `sprites/corsarios/` e `sprites/bucaneiros/` (4 cascos × 8 direções),
  `ui/` (painéis, botões, cartas, barras, anéis, selos, pips e 123 ícones).
- **`java2d.assets.ArtAssets`:** carrega os PNGs do classpath com cache (ImageIO, sem Swing/GL),
  escolhe tiles por terreno com variação determinística de água, sprite por casco/direção/facção
  (kit Bucaneiros próprio; fallback de tingimento se ausente), serve UI/ícones e oferece
  `drawCover`/`drawNineSlice`/`drawAnchored`/`scrim`; `-Dcorsarios.art.disabled=true` desliga a arte
  e mantém o greybox como fallback. `ArtAssetsTest` (4) cobre carregamento, kits, UI e fallback.
- **Integração na apresentação:** `RenderSupport` usa tiles/ilha com recorte isométrico, farol
  neutro, marcador de Pólvora, sprites 8 direções dos dois kits, anéis de facção/Brace/Evasão e
  mantém marcadores de forma + rótulos de acessibilidade; `MenuPanel`/`ResultPanel` usam ilustrações
  de fundo + scrim e painéis 9-slice; `FleetBuilderPanel` usa fundo suave, prévia dos cascos e
  painéis 9-slice; `BoardPanel`/`ArenaPanel` têm fundo suave e ícones de armas/skills nas cartas;
  `UiStyles` pinta botões com o kit de latão/contorno por estado; `ApPips` usa os pips de PA.
- **Correções de UI da v0.1.1 (ressalvas do Arquiteto):** `UiStyles.ArtButton` usa a arte de latão
  como moldura externa e pinta uma face única de latão (mais clara no topo) atrás do rótulo,
  garantindo contraste de "Jogar", "Pronto", "Revanche" e "Nova partida com seed" (antes o texto
  cruzava a emenda de duas faixas do PNG); subtítulo do `MenuPanel` atualizado para `v0.1.1`.
- **Dívidas F2 registradas:** migrar os PNGs diretos de `ArtAssets` para o pipeline atlas/catálogo
  da F1-P7 e ligar os sprites 2x e as folhas de VFX (disparo/fogo/fumaça etc.).
- **Build da release v0.1.1:** `./tools/build.sh` limpo verde com **291 testes** (core 216, app 20,
  presentation-java2d 34, testing 12, plugin 5, `JarContentTest` 4), JAR `plugin-corsarios-0.1.1.jar`
  (~17,7 MB) com as artes embarcadas. Capturas de prévia em `evidencias/art_integration/`.

## Pendências e status (F1-S7 / release v0.1.0 e incremento v0.1.1)

- **F1-P9 (GD/Produtor) — concluída em 31/12/2026:** D1–D22 ratificadas/assinadas na
  `ATA_VALIDACAO_D1_D22.md` e em `DECISOES_TECNICAS.md` §9 (20 decisões aprovadas; D20/D21 com
  ajuste de redação para a F2, sem impacto na F1; D5 prevalece com erratum do GDD §5.2/§I.3 para a
  próxima revisão do GDD); `layout_01`, os 3 blueprints de teste e os nomes canônicos (Posto de
  Vigia / Farol do Arquipélago / Vigia do Farol) validados; confirmados Reparo de Emergência
  (1 uso por navio por arena, redefinido ao entrar em nova arena) e Farol no MVP como módulo
  opcional/desligável com `lighthouse.enabled=true` por padrão. O Guia de Arte v1.2.2 corrigiu o
  texto de "Reparo de Emergência" para "1 uso por arena, redefinido ao entrar em nova arena".
  Notas remanescentes para a F2 (não bloqueiam a F1): incorporar os ajustes de redação de D20/D21
  na matriz §2 antes de implementar essas camadas; erratum do GDD §5.2/§I.3; migrar
  `MIN_SPAWN_DISTANCE_FROM_SHIPS=3` para config na F2-S1; revisar tuning da poça de piche.
- **CA-F1-10 — concluído (aprovado com ressalvas, funcional):** smoke no host NexusMod real
  (AppImage extraído em `/tmp/corsarios-host-smoke/squashfs-root`, Xwayland `:2`, janela 1920×1080,
  `NEXUSMOD_HOME` temporário) com 2 partidas hotseat completas (vitória J1 /
  `FROTA_INIMIGA_ANULADA` e empate 0×0 / `AMBAS_AS_FROTAS_ANULADAS`), Revanche abrindo Montagem
  zerada, persistência de sessão em memória e log do plugin sem ERROR/Exception; evidências
  `evidencias/HOST_SMOKE_CA-F1-10.md`, 18 PNGs `host_*.png` e `host_log_smoke.txt`. Ressalvas:
  FPS não instrumentado/N-A no greybox Swing (repintura sob demanda; meta de 60 fps medida =
  dívida/requisito F2/libGDX); AppImage extraído com `APPDIR`/runtime próprio sob Xwayland `:2` =
  equivalente funcional ao montado; único WARN do log é do catálogo do host (`XmlSupport`
  ISO-8859-1 vs UTF-8), não do jogo.
- **libGDX desktop:** apenas esqueleto compilando = dívida da Fase 2 (não bloqueia o gate da F1).
- **Persistência:** a partida é preservada em memória por carregamento do plugin/sessão do host;
  snapshot em disco/save = F2 (ADR-0009).
- **F1-S7 (estabilização/entrega):** relatório de aceite em `RELATORIO_ACEITE_F1.md` (fora do
  repo); release `v0.1.0` em `66decb9` com tag anotada local `v0.1.0` (sem push); gate F1
  encerrado e Fase 2 liberada com dívidas F2.
- **Incremento v0.1.1 (arte F1 sobre greybox):** integração das artes em `6e49b9e`, correções de
  UI/bump para `0.1.1` e tag anotada local `v0.1.1` (sem push); fallback greybox mantido via
  `-Dcorsarios.art.disabled=true`. Dívidas F2 de apresentação: migração dos PNGs diretos de
  `ArtAssets` para o pipeline atlas/catálogo F1-P7, sprites 2x/VFX, FPS mensurável/GDX jogável,
  snapshot em disco/save.
