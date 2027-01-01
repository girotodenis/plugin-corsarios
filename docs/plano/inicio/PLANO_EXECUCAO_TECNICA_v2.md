# [ROADMAP TÉCNICO] Corsários vs Bucaneiros — v2 (Java 2D + libGDX · plugin NexusMod)

**Versão:** 2.0 (revisão sobre a v1.1; originais preservados em `PLANO_EXECUCAO_TECNICA.md` e `ORDEM_SERVICO_FASE1.md`)
**Autoria:** Coordenador Técnico (Tech Lead)
**Fontes normativas:** `GDD_v1.2_Completo.md` (1.032 linhas — inclui §I Pacote Leitura Tática, §J Farol do Arquipélago, §K Reparo de Emergência, AC-I1..I10, AC-J1..J10, AC-K1..AC-K5), `Guia_de_Arte.md` v1.2.1 harmonizado (395 linhas), `arquitetura/README.md` + docs `00..13` (stack Java/Java2D/libGDX, plugin NexusMod), `BRIEFING_FONTE.md`.
**Escopo do MVP:** PC, 1 bioma (Arquipélago do Farol) com 3 layouts, 4 cascos, 5 armas, 6 equipamentos/habilidades, 4 missões, 5 telas, hotseat local + Duelo 1v1 vs Bot, **Pacote Leitura Tática (Mapa de Ameaça, Mesa Aberta, Prévia de Engajamento)** e **Farol do Arquipélago / Vigia do Farol como módulo MVP opcional/desligável** (flag), com **Reparo de Emergência 1 uso por navio por arena** (GDD §K, sujeito a confirmação do Produtor).
**Companheiro:** `ORDEM_SERVICO_FASE1_v2.md`.

> **Registro de Revisão — v2.0 (reconciliação com a arquitetura Java e o GDD v1.2):**
> - **Stack substituída:** Godot 4.4+/GDScript/GUT → **Java 25 + Java2D/Swing (apresentação primária embutida no NexusMod via PF4J) + libGDX/LWJGL3 (front-end desktop secundário)**, núcleo determinístico em Java puro, Maven multi-módulo, JUnit 5 (`ADR-0001..0004`, `09`). A proposta Godot da v1.1 está **rejeitada** por conflitar com o remit vinculante. Estrutura de pastas, comandos, eventos e stack de testes foram traduzidos; escopo, fases e critérios de aceite preservados.
> - **GDD v1.2 incorporado:** nomes canônicos — missão **Posto de Vigia** (sem “/Farol”; config `posto_de_vigia`, substitui `posto_de_vigia_farol`), marco fixo **Farol do Arquipélago**, efeito **Vigia do Farol**; Farol no setor central fixo **(5,5) 1-indexado = (4,4) 0-indexado**, navegável, sem spawn de missão, não é missão; pipeline de início de rodada **Tempestade → spawn de missões → encerra Vigia/verifica Farol → contadores de revelação → primeiro turno** (GDD §J.3 + arquitetura `03`/`09`); se o setor do Farol está em Tempestade, ninguém recebe o efeito.
> - **Leitura Tática (GDD §I) ajustada ao v1.2:** F1 Mapa de Ameaça só na Arena, **desligado por padrão**, `V`/botão, **apenas inimigos que ainda não ativaram na rodada**, PA previsto = `PA_Base + bônus pendente` (Sobrecarga não reduz PA de tiro), armas individuais, **sem previsão de movimento/rota**, fogo ativo e contorno de poças apagadas, estado vazio; F2 Mesa Aberta com os campos do §I.3 (inclui “Vigia do Farol ativo”, Reparo “0/1 ou 1/1 nesta arena”); F3 Prévia de Engajamento **não revela ocultos em Neblina Densa** (exibe aviso) e traz **indicador de distância por candidato** (não só do atacante), ordem sugerida F3 → F2 → F1. **Prevalece o GDD v1.2** onde D19–D21 da v1.1 divergiam (ver §5.2).
> - **Reparo de Emergência (GDD §K):** 1 uso por navio por arena, redefinido ao entrar em nova arena; não acumula, não recupera no tabuleiro/Posto de Vigia/Farol; uso só em arena; custo 5 pts, 2 PA, cura 15 inalterados (AC-K1..AC-K5, `ADR-0011`).
> - **Divergências entre arquitetura e plano v1.1** registradas na §5.2 (Godot×Java, Godot×libGDX embutido, nomes, D19–D21, `DECISOES_TECNICAS.md` inexistente, build não validado).
> - **Esforço:** estimativa qualitativa por fase na §3.5 (não há cronograma em datas; base para o Orquestrador/Produtor).

> **Convenção:** **[PROPOSTA TÉCNICA]** = operacionalização de engenharia de ponto descrito sem nível de implementação no GDD; validar com Game Designer/Produtor. Valores marcados como proposta no GDD (Casco, Velame, dano, alcance, Tempestade etc.) ficam **somente** em `game_config.json`, nunca em arte ou código.

---

## 1. Arquitetura Base & Padrões

### 1.1 Stack e ferramentas (arquitetura `00`/`01`/`11`)

| Item | Escolha | Justificativa |
| :--- | :--- | :--- |
| Linguagem | **Java 25** | Remit vinculante; host NexusMod e API usam Java 25 |
| Núcleo | **Java puro** (records/classes imutáveis, sem IO/Swing/GL) | Determinismo, testes headless, replay, bot pela mesma porta |
| Apresentação primária | **Java2D + Swing**, embutida no NexusMod como `ScreenProvider`/`ControllerContent<JPanel>` | É o que roda na janela do host; sem GL embutido no MVP (`ADR-0004`) |
| Apresentação secundária | **libGDX/LWJGL3**, executável desktop (janela própria) | 60 fps, atlas/VFX/arte final reutilizando o mesmo núcleo; esqueleto desde a F1, paridade visual na F3 |
| Integração host | **Plugin JAR PF4J** (`com.dsg.nexusmod:nexusmod-api:1.0.0`, `provided`) | Hot deploy em `plugins/`; uma única tela central `corsarios.tela` (`ADR-0003`/`0008`) |
| Build | **Maven multi-módulo**; shade com relocations (Gson → `com.dsg.corsarios.shaded.gson`) | Reaproveita fluxo NexusMod; `core` sem IO |
| Dados | JSON versionado em `core`/classpath (`game_config.json`, `maps/layout_01..03.json`) | Fonte única de tuning; `gddVersion: "1.2"` e `schemaVersion` obrigatórios (`ADR-0006`) |
| Testes | **JUnit 5** + `ScenarioRunner` headless (`-Djava.awt.headless=true`) | Vetores do Anexo A, cenários, golden hashes, testes de config/UI |
| Áudio | **javax.sound.sampled** (WAV PCM 16-bit 44.1 kHz no MVP), via `AudioPort` | Um motor nas duas apresentações, sem OpenAL/nativos extras (`ADR-0013`) |
| Versionamento | Git; `main` sempre compilável; branches curtas; tags `v0.Fase.Patch` | Rastreabilidade por fase |

### 1.2 Princípios arquiteturais obrigatórios

1. **Núcleo determinístico puro.** Regras em `corsarios-core` (sem Swing/GL/IO/tempo real). Apresentações (`presentation-java2d`, `presentation-gdx`) apenas leem estado e reagem a eventos.
2. **Comando → Evento.** Única porta de mutação: `ActionResolver.resolve(state, Command) -> Resolution{state, events, stateChanged}`. Comando inválido não muta estado e emite `CommandRejected`. Humano, bot, replay e testes são todos `InputSource`.
3. **Dados dirigidos por configuração.** `ConfigLoader`/`ConfigValidator` validam `game_config.json` e layouts na carga; custos, PA, slots, dano, alcance, bônus, duração, grades, Tempestade, Farol e textos saem da config. Proibido número de regra hard-coded.
4. **Aleatoriedade controlada.** `RngService` contrafactual por stream/counter (`board_init`, `mission_spawn`, `bot`); consultas (prévia, Mapa de Ameaça, visão) **não consomem RNG** (`ADR-0012`); seed no `MatchState`/hash/log.
5. **Fonte única da verdade.** `MatchState` imutável, serializável (`to_dict`/`from_dict`), com `StateHash` canônico.
6. **Sem regra na UI.** Tooltips, prévia de dano/alcance/LoS, Mapa de Ameaça, Mesa Aberta e Prévia de Engajamento chamam as mesmas funções puras de `core.rules` e leem a config — “prévia = resultado”.
7. **Teste primeiro nas regras.** Cada fórmula/regra tem vetor no Anexo A e, a partir da F2, cenários de regressão de partida.
8. **Leitura tática é somente leitura.** F1/F2/F3 não geram comando nem evento de domínio; cada consulta recebe `viewerPlayer` e aplica `VisibilityRules`.
9. **Sessão no host.** `GameSession` vive em `PluginRuntime` (sobrevive à troca de tela do host); `stop()`/`@OnDispose` liberam timers/threads/áudio; snapshot opcional na F2 (`ADR-0009`).

### 1.3 Estrutura de módulos e pastas (Maven; substitui `res://`)

```text
corsarios-vs-bucaneiros/
├── pom.xml                          # parent Maven multi-módulo
├── corsarios-core/                  # SIMULAÇÃO PURA (sem Swing/GL/IO)
│   └── src/main/java/com/dsg/corsarios/core/
│       ├── model/                   # MatchState, ShipState, BoardState, ArenaState, MissionState,
│       │                            # FirePoolState, SmokeCloudState, LighthouseState, RngCounters
│       ├── command/                 # Command (sealed), MoveShip, RotateShip, FireWeapon, UseSkill, ...
│       ├── event/                   # DomainEvent {type, seq, payload}
│       ├── rules/                   # FleetValidator, AngleRules, DamageCalculator, RangeRules, LineOfSight,
│       │                            # BoardMovementRules, ArenaMovementRules, WeaponRules, SkillRules,
│       │                            # StatusRules, FireRules, SmokeRules, EngagementRules, MissionRules,
│       │                            # StormRules, VisibilityRules, LighthouseRules, VictoryChecker,
│       │                            # ThreatRules (consulta pura F1), EngagementPreview (consulta pura F3)
│       ├── flow/                    # ActionResolver, MatchFlow, TurnScheduler, StateHash
│       ├── config/                  # GameConfig, ConfigLoader, ConfigValidator, LayoutLoader
│       └── replay/                  # ReplayLog (seed + comandos)
├── corsarios-app/                   # Caso de uso/coordenação compartilhada
│   └── src/main/java/com/dsg/corsarios/app/
│       ├── GameSession, MatchController, InputSource, HumanInputSource, BotInputSource,
│       ├── ScreenRouter (interno), ViewModel/Projection (estado → dados de tela),
│       └── ports/                   # RenderPort, AudioPort, StoragePort, ClockPort
├── corsarios-bot/                   # F2: BotFleetBuilder, BoardHeuristic, ArenaHeuristic, BotObservation
├── corsarios-presentation-java2d/   # APRESENTAÇÃO PRIMÁRIA (Swing/Java2D)
│   └── src/main/java/com/dsg/corsarios/java2d/
│       ├── CorsariosScreenController (ControllerContent<JPanel>), screens/ (Menu, Montagem,
│       │   Tabuleiro, Arena, Resultado, Pausa/Opções), widgets/, theme/ (tokens)
│       ├── board/ (BoardPanel, BoardCamera, IsoMath/Picker), arena/ (ArenaPanel, PlacementController,
│       │   TargetPreview, ThreatMapOverlay, EngagementPreviewOverlay),
│       ├── units/ (ShipView, ShipAnimator), overlay/ (ShipStatePanel, DebugOverlay, ReplayLog)
│       └── audio/ (JavaSoundAudioAdapter) e assets/ no classpath (atlas+JSON)
├── corsarios-presentation-gdx/      # APRESENTAÇÃO SECUNDÁRIA (libGDX/LWJGL3 desktop)
│   └── src/main/java/com/dsg/corsarios/gdx/ (Lwjgl3Launcher, GdxMatchApp, screens, assets loader)
├── corsarios-plugin/                # Plugin NexusMod (PF4J)
│   └── src/main/java/com/dsg/corsarios/plugin/ (CorsariosPlugin, CorsariosScreenProvider,
│       HostAdapter, PluginRuntime) + src/main/resources/plugin.properties
├── corsarios-testing/               # JUnit 5: unit/, scenario/, fixtures/, golden/
└── tools/                           # test.sh, build.sh, build-release.sh, run-scenarios.sh
```

Regras de dependência: `core` não depende de ninguém (exceto Gson para codec, sem IO); `app` depende de `core`; `bot` de `app`/`core`; `presentation-*` de `app`/`core`; `plugin` de `app` + `presentation-java2d`; `testing` de todos os módulos testáveis. Nenhuma regra duplicada entre as duas apresentações (`ADR-0004`).

### 1.4 Serviços e portas (substituem os autoloads Godot)

| Componente | Papel | Entrada → Saída |
| :--- | :--- | :--- |
| `PluginRuntime` | Bootstrap/sessão do plugin; versão, flags de debug | `start()`, `stop()`, `getSession()` |
| `ConfigLoader` / `GameConfig` | Carrega e valida `game_config.json` e layouts; acesso tipado imutável | `getShip(id)`, `getWeapon(id)`, `getSkill(id)`, `getMission(id)`, `getTerrain(id)`, `getMap(id)`; erro bloqueante se inválido |
| `MatchController` (app) | Loop: pede comando à `InputSource` → `ActionResolver.resolve` → publica eventos para `RenderPort`/`AudioPort` | `MatchState` + `InputSource` → estado atualizado + eventos |
| `InputSource` (interface) | Humano, bot, replay e testes | `state` → `Command` (ou vazio enquanto aguarda) |
| `RngService` | RNG contrafactual por stream/counter | `nextInt(stream)`, `shuffle(stream, list)`; não muda em consultas |
| `ScreenRouter` (interno ao controller/Swing) | Troca de telas internas (Menu→Montagem→Tabuleiro⇄Arena→Resultado) e overlays (Pausa/Opções) | `goto(screenId, payload)` |
| `StoragePort` / `GameSettings` | Preferências locais (áudio, vídeo, acessibilidade, toggles F1/F2/F3, flag Farol) e snapshot opcional (F2) | `saveSettings/loadSettings`, `saveMatch/loadMatch` |
| `AudioPort` / `JavaSoundAudioAdapter` | Barramentos Master/Música/SFX/Ambiente e pools | `playSfx(id)`, `playMusic(id)`, volumes/mudo persistidos |
| `RenderPort` (por apresentação) | Contrato de render/overlay/HUD; Java2D e GDX implementam | `render(viewModel)`, `onEvents(events)` |
| `DebugOverlay` / `ReplayLog` | Somente build debug: fase, rodada, jogador ativo, PA/status, seed, hash; log estruturado | comandos de debug/seed |

### 1.5 Sistemas centrais — classes, entradas e saídas

**Núcleo (`core`)**

| Sistema / classe | Entrada | Saída / efeito | Observações |
| :--- | :--- | :--- | :--- |
| `MatchState` | seed, mapId, frotas validadas | agregado raiz: `phase`, `round`, `initiativePlayer`, `board`, `arena` (ou null), `fleets`, `missions`, `lighthouse`, `revelations`, `winner`, `stats` | imutável; `to_dict`/`from_dict`; `StateHash` canônico |
| `FleetValidator.validate(fleetDto, config)` | lista de navios (casco, armas[], skills[]) | `{ok, errors[], totalCost, perShip[]}` | 1–5 navios; total ≤ 100; ≥1 arma/navio; armas ≤ slots; skills ≤ slots; armas repetidas permitidas; skills sem duplicata no mesmo navio; slot vazio permitido |
| `ActionResolver.resolve(state, cmd)` | `MatchState` + `Command` | `Resolution{state, events[], stateChanged}`; inválido → `CommandRejected{reasonCode}` sem mutar estado | **Única** porta de mutação |
| `MatchFlow` | estado + eventos | transições de `MatchPhase` | `FLEET_BUILD → BOARD_SETUP → BOARD_TURN → ARENA_DEPLOY → ARENA_TURNS → ARENA_HARVEST → BOARD_TURN … → RESULT` |
| `TurnScheduler` | estado | próxima ativação/turno; `startOfRound()` aplica o pipeline do §1.8 | Tabuleiro: alterna turnos completos; Arena: atacante age primeiro |
| `BoardMovementRules` | navio, `BoardState`, mapa, vento | `reachableSectors`, `pathCost`, eventos de recife | GDD §4.1 e D6 |
| `ArenaMovementRules` | navio, `ArenaState` | `paTotal`, `paMoveMax`, `freeRotationUsed`, células alcançáveis | `PA_turno = PA_Base + bônus`; `PA_move_max = min(PA_Base, máx(0, Velame − Sobrecarga))`; giro 90° grátis no início, extra 1 PA; recife = 2 PA de movimento + 1 Velame |
| `RangeRules` | arena, arma, origem | células-alvo válidas (Chebyshev; teto 4 em neblina densa) | Morteiro escolhe célula-alvo (não exige LoS) |
| `LineOfSight` | arena, origem, destino, tipo de arma | `{visible, blockedBy, blockingCells}` | Ilhas bloqueiam diretos; fumaça bloqueia só Canhão Longo; Morteiro ignora |
| `AngleRules.classify(origem, alvo)` | célula do atacante, célula e proa do alvo | `FRONTAL ×1.0 / LATERAL ×1.25 / POPA ×1.50` | Morteiro força 1.0; D1 |
| `DamageCalculator.compute(req, config)` | danoBase, arma, ângulo, pólvora, enseada, armadura, defesa, cargasBrace | `{danoFinal, breakdown, braceConsumido}` | `máx(0, piso(base×ângulo×bônus×enseada) − armadura − defesa − 4×brace)` |
| `StatusRules` | estado do navio | aplica/expira Brace, Evasão, Sobrecarga, Armadura, Defesa, bônus de missão | resets/expirações GDD §5.2/§6/§K |
| `WeaponRules` | comando de tiro + estado | eventos `WeaponFired`, `DamageApplied`, `ShipSunk`, `PushesApplied`, `OverloadApplied`, `FireIgnited` | 5 armas; Morteiro 3×3 com aliados; empurrão da Caronada; Sobrecarga do Tiro de Corrente |
| `SkillRules` | comando de skill + estado | eventos de efeito (reparo, evasão, fumaça, poça, passivos) | Limites: Reparo 1/arena (reset em nova arena, §K); Evasão 1/turno; poça 1 ativa/navio |
| `FireRules` (piche) | ataque de Morteiro, poças | poças acesas, área 3×3 em chamas por 2 rodadas, dano 8 no início do turno do controlador | aliados atingidos; 1×/rodada/navio; Armadura não se aplica; Defesa/Brace sim |
| `SmokeRules` | criação/expiração de fumaça | nuvem 3×3, 2 turnos, só bloqueia Canhão Longo | não reduz dano |
| `EngagementRules` | `BoardState` + navio ativo | `canDeclare`, `participants[≤2 setores]`, `preview(state, attackerId)` (F3/D20) | inclui os dois lados; raio Chebyshev; `preview` = mesma regra de `participants`, respeitando visão |
| `MissionRules` | `BoardState`, `RngService` | `spawn` (2 iniciais, máx. 3, +1/rodada), `collect`, `applyBonus`, `expire` | setor navegável, livre, fora da Tempestade, a ≥3 setores de qualquer navio e **≠ setor do Farol**; missão de informação = **Posto de Vigia** (`posto_de_vigia`, 2 rodadas completas a partir da rodada seguinte; não consumida em arena) |
| `LighthouseRules` (GDD §J, F2) | `BoardState` (`lighthouseSector` fixo `(4,4)`, posições dos navios, Tempestade, flag `lighthouse.enabled`) | `evaluateRoundStart(board) -> {controller|null, contested, sector, blockedByStorm}` + evento `LighthouseControlChanged` | setor fixo do **Farol do Arquipélago**, não é missão; única fonte do efeito **Vigia do Farol**; se Tempestade no setor → ninguém recebe; módulo desligável |
| `StormRules` | rodada, `BoardState` | setores em Tempestade, descarte de missões, dano 10 ao fim da ativação | rodada 8 = anel 0; avança 1 anel/rodada; rodada 12 = todo o mapa |
| `VisibilityRules` | `BoardState`/`ArenaState`, jogador consultante | conjunto de inimigos visíveis + fontes de revelação ativas + movimentos executados revelados | visão base 3 setores (1 em neblina); revelação do **Posto de Vigia** (2 rodadas) e do **Vigia do Farol** (até o próximo início de rodada); união, contadores independentes |
| `ThreatRules` (F1/D21, consulta pura) | `ArenaState`, `config`, `viewerPlayer`, filtro opcional por inimigo | células de ameaça: tiro direto por arma, 3×3 do Morteiro, fogo ativo + contorno de poças apagadas | só inimigos visíveis que **ainda não ativaram na rodada**; PA previsto = `PA_Base + bônus pendente` (Sobrecarga não reduz PA de tiro); armas individuais; sem previsão de movimento; não consome RNG |
| `VictoryChecker.evaluate(state)` | `MatchState` | `{result: VICTORY/DEFEAT/DRAW/NONE, reason}` | frota inimiga = 0; 0×0 no mesmo evento = empate |
| `StateHash.of(state)` | `MatchState` | string canônica | determinismo/replay |

**Apresentação (`app` + `presentation-*`)**

| Sistema / classe | Entrada | Saída / efeito |
| :--- | :--- | :--- |
| `MatchController` (app) | `MatchState` inicial + `InputSource` ativo | loop comando → `ActionResolver.resolve` → eventos → `RenderPort`/`AudioPort` |
| `HumanInputSource` | mouse/teclado do jogador ativo | comandos de seleção, movimento, rotação, arma/skill, alvo, encerrar ativação/turno |
| `BotInputSource` (F2) | `BotObservation` filtrada pela visão do bot | mesma `Command` API; delega a `BoardHeuristic`/`ArenaHeuristic` |
| `BoardPanel`/`BoardHUD` (Java2D) e `GdxBoardScreen` | `BoardState` + eventos | grade 9×9 isométrica, navios visíveis, missões (Posto de Vigia), anéis da Tempestade, Farol e estado de controle, HUD da frota, rodada |
| `ArenaPanel`/`ArenaHUD` e `GdxArenaScreen` | `ArenaState` + eventos | grade 12×12, implantação, unidades, efeitos, cartas de arma/skill, pips de PA, barras casco/velame, selos |
| `TargetPreview` | ação pendente + `state` | alcance (verde), LoS (creme/coral), área 3×3 (âmbar), arco de ângulo, custo em PA, dano estimado — via `core.rules` |
| `PlacementController` | `ArenaState.phase == ARENA_DEPLOY` | borda do defensor, 3 fileiras, proa em 8 direções, alternância defensor→atacante |
| `ShipView`/`ShipAnimator` | `ShipState` + eventos | sprite na direção da proa; idle/navegar/girar/disparar/dano/Brace/afundar; dano visual de casco e velame |
| `IsoMath`/`IsoPicker` | tela ↔ grade (128×64, âncora no centro) | célula/setor sob o cursor |
| `CameraRig` | alvo do jogador | pan WASD/setas/arrastar; zoom na roda; `Home` recentraliza |
| `OcclusionFader` | câmera + navio selecionado | fade de ilhas entre câmera e unidade |
| `FleetBuilderScreen` | `GameConfig` + `FleetValidator` | montagem 1–5 navios, orçamento 100, slots, `Pronto` só para frota válida |
| `ResultScreen` | `MatchState.winner` + `stats` | vitória/derrota/empate, motivo, resumo, revanche/menu |
| **`EngagementPreviewOverlay`** (F3, F1) | `state`, navio ativo/candidato (`EngagementRules.preview`) | contato, raio 2, todos os navios dos dois lados a ≤2 setores visíveis, contador por lado (“Você leva N · Inimigo leva M”), indicador de distância por candidato (0/1/2), aviso em Neblina Densa; somente leitura |
| **`ShipStatePanel`** — Mesa Aberta (F2; subconjunto F1) | `state`, `shipId`, `viewerPlayer` | painel compacto com os dados públicos do §I.3: identificação, Casco/Velame, PA, armas (usadas/disponíveis), skills e usos restantes (Reparo 0/1 ou 1/1 nesta arena; Evasão 0/1 turno), bônus carregados, estados ativos e duração, efeitos globais (Posto de Vigia, Vigia do Farol ativo); no Tabuleiro só navio visível; não bloqueia seleção/ação |
| **`ThreatMapOverlay`** (F1, F2) | `state`, aliado selecionado, filtro, resultado de `ThreatRules` | camada opcional **desligada por padrão**, `V`/botão, filtro por inimigo/“Todos”, legenda recolhível, estado vazio; acima do terreno e abaixo dos navios; violeta `#C879E8`, hachura/pontilhado/halo+fogo; nunca mostra inimigo oculto; recua quando a prévia da ação está visível |

### 1.6 Contrato de comandos e eventos

| Comando (`Command`) | Fase | Payload | Eventos emitidos |
| :--- | :--- | :--- | :--- |
| `BUILD_FLEET` | FLEET_BUILD | `player, ships[]` | `FleetValidated` / `CommandRejected` |
| `PLACE_SHIP` | ARENA_DEPLOY | `shipId, edge, cell, proa` | `ShipPlaced`, `DeployPhaseChanged` |
| `MOVE_SHIP` | BOARD_TURN / ARENA_TURNS | `shipId, path[]` (custo em PA na arena validado por `ArenaMovementRules`) | `ShipMoved`, `SailDamaged`, `MissionCollected` (se parar no setor ao encerrar), `StormDamage` (fim de ativação) |
| `ROTATE_SHIP` | ARENA_TURNS | `shipId, delta90(+1/-1)` | `ShipRotated`, `APSpent` |
| `FIRE_WEAPON` | ARENA_TURNS | `shipId, weaponSlot, targetCell` | `WeaponFired`, `DamageApplied` (1..9 alvos), `ShipSunk`, `PushesApplied`, `OverloadApplied`, `FireIgnited`, `SmokeBlocked` |
| `USE_SKILL` | ARENA_TURNS | `shipId, skillSlot, targetCell?` | `SkillUsed`, `HullRepaired`, `EvasionApplied`, `SmokeCreated`, `FirePoolCreated`, `APSpent`, `CommandRejected` (Reparo já usado nesta arena) |
| `DECLARE_ENGAGEMENT` | BOARD_TURN | `shipId` | `EngagementDeclared`, `ArenaStarted`, `ArenaRosterBuilt` |
| `END_ACTIVATION` | BOARD_TURN / ARENA_TURNS | `shipId` | `ActivationEnded`, `BraceGained` (arena), `ActivationStarted` (próximo) |
| `END_TURN` | BOARD_TURN / ARENA_TURNS | `player` | `TurnEnded`, `TurnStarted`, `StormAdvanced` (tabuleiro) |
| `CONFIRM_RESULT` | RESULT | — | `MatchClosed` |

**Eventos de domínio** (`DomainEvent { type, seq, payload }`): `FleetValidated`, `ShipPlaced`, `DeployPhaseChanged`, `ShipMoved`, `SailDamaged`, `MissionSpawned`, `MissionCollected`, `MissionDiscarded`, `EngagementDeclared`, `ArenaStarted`, `ArenaRosterBuilt`, `TurnStarted`, `TurnEnded`, `ActivationStarted`, `ActivationEnded`, `ShipRotated`, `APSpent`, `BraceGained`, `WeaponFired`, `DamageApplied`, `PushesApplied`, `OverloadApplied`, `SkillUsed`, `HullRepaired`, `EvasionApplied`, `SmokeCreated`, `SmokeExpired`, `FirePoolCreated`, `FireIgnited`, `FireExpired`, `ShipSunk`, `StormAdvanced`, `StormDamage`, `LighthouseControlChanged{round, controller|null, contested, blockedByStorm, sector}`, `RevealChanged{player, source, active}`, `EnemyMoveObserved{shipId, from, to, source}`, `ArenaEnded`, `ArenaHarvested`, `MatchEnded`, `CommandRejected`. Prévia de Engajamento, Mesa Aberta e Mapa de Ameaça são **somente leitura**: não geram comando nem evento de domínio.

### 1.7 Configuração — esquema resumido de `game_config.json` (v1.2)

```json
{
  "schemaVersion": "1.0",
  "gddVersion": "1.2",
  "board": { "size": 9, "visionRadius": 3, "fogVisionRadius": 1, "missionInitial": 2, "missionMax": 3, "engagementDeclareRadius": 1, "engagementPullRadius": 2 },
  "arena": { "size": 12, "deployRows": 3, "fogMaxWeaponRange": 4 },
  "storm": { "startRound": 8, "ringsPerRound": 1, "damage": 10, "ignoresArmorDefenseBrace": true },
  "combat": { "bracePerCharge": 4, "powderFactor": 1.25, "coveFactor": 0.75, "angleFrontal": 1.0, "angleLateral": 1.25, "angleRear": 1.5 },
  "ships": {
    "escuna":    { "name": "Escuna",    "cost": 12, "apBase": 6, "hull": 28, "sail": 6, "boardMove": 4, "slotsWeapons": 1, "slotsSkills": 1 },
    "caravela":  { "name": "Caravela",  "cost": 18, "apBase": 5, "hull": 42, "sail": 6, "boardMove": 3, "slotsWeapons": 2, "slotsSkills": 1 },
    "fragata":   { "name": "Fragata",   "cost": 26, "apBase": 6, "hull": 58, "sail": 5, "boardMove": 3, "slotsWeapons": 2, "slotsSkills": 2 },
    "galeao":    { "name": "Galeão",    "cost": 34, "apBase": 4, "hull": 86, "sail": 4, "boardMove": 2, "slotsWeapons": 3, "slotsSkills": 2 }
  },
  "weapons": {
    "canhao_leve":    { "name": "Canhão Leve",    "cost": 4,  "apCost": 2, "range": 5, "damage": 12, "kind": "DIRECT", "requiresLoS": true,  "blockedBySmoke": false, "ignoresArmor": false, "ignoresAngle": false, "push": 0, "overload": 0, "aoe": 1 },
    "caronada":       { "name": "Caronada",       "cost": 6,  "apCost": 2, "range": 2, "damage": 22, "kind": "DIRECT", "requiresLoS": true,  "blockedBySmoke": false, "ignoresArmor": false, "ignoresAngle": false, "push": 1, "overload": 0, "aoe": 1 },
    "canhao_longo":   { "name": "Canhão Longo",   "cost": 8,  "apCost": 3, "range": 8, "damage": 24, "kind": "DIRECT", "requiresLoS": true,  "blockedBySmoke": true,  "ignoresArmor": false, "ignoresAngle": false, "push": 0, "overload": 0, "aoe": 1 },
    "morteiro":       { "name": "Morteiro",       "cost": 10, "apCost": 3, "range": 8, "damage": 18, "kind": "ARC",    "requiresLoS": false, "blockedBySmoke": false, "ignoresArmor": true,  "ignoresAngle": true,  "push": 0, "overload": 0, "aoe": 3 },
    "tiro_corrente":  { "name": "Tiro de Corrente","cost": 5, "apCost": 2, "range": 5, "damage": 6,  "kind": "DIRECT", "requiresLoS": true,  "blockedBySmoke": false, "ignoresArmor": false, "ignoresAngle": false, "push": 0, "overload": 2, "aoe": 1 }
  },
  "skills": {
    "blindagem_reforcada": { "name": "Blindagem Reforçada", "cost": 5, "apCost": 0, "type": "PASSIVE", "armor": 4 },
    "velas_de_corrida":    { "name": "Velas de Corrida",    "cost": 5, "apCost": 0, "type": "PASSIVE", "boardMoveBonus": 1 },
    "reparo_emergencia":   { "name": "Reparo de Emergência", "cost": 5, "apCost": 2, "type": "ACTIVE", "heal": 15, "usesPerArena": 1, "resetOnNewArena": true },
    "manobra_evasao":      { "name": "Manobra de Evasão",   "cost": 4, "apCost": 1, "type": "ACTIVE", "defense": 3, "usesPerTurn": 1, "untilStartOfNextTurn": true },
    "cortina_fumaca":      { "name": "Cortina de Fumaça",   "cost": 5, "apCost": 2, "type": "ACTIVE", "range": 4, "aoe": 3, "durationTurns": 2, "blocksOnly": "canhao_longo" },
    "barris_piche":        { "name": "Barris de Piche",    "cost": 6, "apCost": 2, "type": "ACTIVE", "range": 3, "aoe": 3, "maxActivePerShip": 1 }
  },
  "missions": {
    "naufrago":  { "name": "Resgate de Náufrago", "type": "COMBAT", "apBonusFirstArenaTurn": 1, "doesNotRaiseMoveCap": true },
    "polvora":   { "name": "Caixa de Suprimentos de Pólvora", "type": "COMBAT", "weaponDamageFactor": 1.25 },
    "blindagem": { "name": "Restos de Blindagem Flutuantes", "type": "COMBAT", "defense": 4 },
    "posto_de_vigia": { "name": "Posto de Vigia", "type": "INFO", "revealRounds": 2, "startsNextRound": true, "consumedInArena": false }
  },
  "lighthouse": { "enabled": true, "center": { "x": 4, "y": 4 }, "effect": "vigia_farol", "evaluateAt": "start_of_round_after_mission_spawn", "requiresSoleOccupant": true, "blockedByStorm": true, "revealsPositions": true, "revealsExecutedMoves": true, "duration": "until_next_round_start", "isMissionCard": false, "excludesMissionSpawn": true },
  "terrain": {
    "open": {}, "island": { "blocksLoS": true, "impassable": true },
    "cove": { "longWeaponDamageFactor": 0.75 }, "reef": { "boardExtraMoveCost": 1, "arenaMoveCost": 2, "sailDamageOnEnter": 1 },
    "fog": { "boardVisionRadius": 1, "arenaMaxWeaponRange": 4 },
    "wind": { "boardBonusMove": 1 }, "storm": {}
  },
  "fire": { "damage": 8, "durationRounds": 2, "aoe": 3, "triggers": ["morteiro"], "maxOncePerRoundPerShip": true },
  "smoke": { "aoe": 3, "durationTurns": 2, "blocksOnly": "canhao_longo" },
  "readingAids": { "threatMapDefaultOn": false, "threatMapOnlyNotActivatedEnemies": true, "threatMapPredictsMovement": false, "mesaAberta": true, "engagementPreview": true }
}
```

> Contrato de forma, não código. `ConfigValidator` rejeita: campo obrigatório ausente, tipo inválido, custo/PA/slot divergente de `BRIEFING_FONTE.md`, referência cruzada quebrada, `lighthouse.center != (4,4)` para o tabuleiro 9×9, `lighthouse.enabled` sem `lighthouseSector` nos layouts, ou mission id fora da lista canônica (`posto_de_vigia`, não `posto_de_vigia_farol`).

**Layout (`maps/layout_XX.json`)** — herança setor→blueprint; um `lighthouseSector` por mapa no centro `(4,4)` (0-indexado):

```json
{
  "id": "layout_01", "name": "Arquipélago do Farol — Enseada do Sino",
  "board": { "width": 9, "height": 9, "wind": { "dx": 1, "dy": 0 },
             "sectors": ["open","open","island","..."],
             "sectorBlueprint": ["bp_01","bp_01","bp_03","..."],
             "lighthouseSector": { "x": 4, "y": 4, "blueprint": "bp_lighthouse" } },
  "arenaBlueprints": {
    "bp_01": { "fogDense": false, "cells": ["open","open","island","... 144 entradas ..."] },
    "bp_lighthouse": { "fogDense": false, "cells": ["open","..."] }
  }
}
```

Cada layout tem 9×9 setores, 8–12 blueprints 12×12 autorais e **exatamente 1 `lighthouseSector` central** (navegável, sem obstáculo, com `arenaBlueprint` próprio; se o módulo estiver desligado, o setor volta ao terreno normal do layout). `lighthouseSector` é reservado no `layout_01` da F1 (sem regra ativa); regra e layouts 02–03 na F2.

### 1.8 Máquina de estados da partida

```mermaid
stateDiagram-v2
    [*] --> FLEET_BUILD: menu "Jogar"
    FLEET_BUILD --> FLEET_BUILD: BUILD_FLEET inválido (rejeitado)
    FLEET_BUILD --> BOARD_SETUP: P1 e P2 com frota válida
    BOARD_SETUP --> BOARD_TURN: seed de iniciativa, 2 missões (rodada 1)
    BOARD_TURN --> ARENA_DEPLOY: DECLARE_ENGAGEMENT (navio ativo a ≤1 setor)
    ARENA_DEPLOY --> ARENA_TURNS: posições e proas confirmadas
    ARENA_TURNS --> ARENA_HARVEST: um lado com 0 navios em arena
    ARENA_HARVEST --> BOARD_TURN: ambos ainda têm navios (continua ativação de onde parou)
    ARENA_HARVEST --> RESULT: frota de um lado = 0
    BOARD_TURN --> RESULT: VictoryChecker != NONE (inclui Tempestade)
    RESULT --> FLEET_BUILD: "Jogar novamente" (novo MatchState, nada herdado)
    RESULT --> [*]: "Menu principal"
```

A arena resolve-se **imediatamente** e o turno de tabuleiro do atacante continua com os navios ainda não ativados; o turno do defensor não é pulado. A arena só termina com 0 navios de um lado (sem retirada). `RESULT` congela o estado; revanche cria `MatchState` novo com nova seed.

**Pipeline de início de rodada (`TurnScheduler.startOfRound`) — GDD v1.2 §J.3 + arquitetura `03`:**
1. Se `round ≥ 8`, a Tempestade avança/instala-se (anel `≤ r−8`).
2. Descarta missões em setores de Tempestade e faz o **spawn de missões** (2 iniciais na rodada 1; depois, se ativas < 3, tenta 1 nova; setor do Farol excluído).
3. **Encerra o Vigia do Farol vigente e verifica o controle do Farol do Arquipélago** (se o setor não está em Tempestade: exatamente um jogador com ≥1 navio → recebe; ambos ou nenhum → ninguém); emite `LighthouseControlChanged`.
4. Atualiza contadores das fontes de revelação (Posto de Vigia: 2 rodadas completas a partir da seguinte; Vigia do Farol: até o próximo início de rodada); emite `RevealChanged`.
5. Inicia o turno do primeiro jogador da rodada.

O controle do Farol é um retrato do início da rodada: sair/afundar durante a rodada não revoga antes do próximo início; manter-se sozinho renova. A verificação não roda durante a arena e o efeito não é consumido por arena. Onde a v1.1 previa Farol antes do spawn, **prevalece a ordem do GDD v1.2** (spawn antes do Farol).

### 1.9 Regras operacionais consolidadas [PROPOSTA TÉCNICA — validar com Game Designer]

| # | Ponto | Operacionalização adotada | Onde fica |
| :-: | :--- | :--- | :--- |
| D1 | Ângulo em 8 direções | `delta = wrap8(rumo(alvo→atacante) − proa_alvo)`; `|delta| ≤ 1` → FRONTAL; `2 ≤ |delta| ≤ 3` → LATERAL; `|delta| = 4` → POPA; Morteiro sempre FRONTAL (×1.0) | `AngleRules` |
| D2 | Linha de visão | Segmento por supercover; qualquer célula atravessada que bloqueie bloqueia; empate em quina = bloqueado | `LineOfSight` |
| D3 | Alcance | Chebyshev; neblina densa limita qualquer arma a 4; sem PA/alcance não atira | `RangeRules` |
| D4 | Giro na arena | 90° grátis por ativação antes do primeiro giro pago; extra custa 1 PA do total; proa em 8 direções | `ArenaMovementRules` |
| D5 | PA e Náufrago | `PA_turno = PA_Base + bônus` (1º turno da arena); `PA_movimento_máx = min(PA_Base, máx(0, Velame − Sobrecarga))`; Náufrago não aumenta o teto de movimento | `ArenaMovementRules` |
| D6 | Movimento no tabuleiro com vento | Entrar em recife custa 2 (e −1 Velame); +1 setor por vento a favor só se houver ≥1 passo no sentido do vento; orçamento = `min(Movimento_base + Velas + vento, Velame_atual)`; Velame 0 = não move | `BoardMovementRules` |
| D7 | Visão tática e revelações | Inimigo visível se houver revelação ativa (Posto de Vigia ou Vigia do Farol) **ou** navio aliado a ≤3 setores; setor `fog` → ≤1. Revelação ativa ignora distância/neblina e revela posição e movimentos executados; fontes em união, contadores independentes | `VisibilityRules` |
| D8 | Missões | 2 iniciais; máx. 3; +1/rodada se <3; setor navegável, livre, fora da Tempestade, a ≥3 setores de qualquer navio e **≠ setor do Farol**; coleta ao terminar ativação; bônus por navio, máx. 1/tipo, novo substitui; combate consumido no fim da próxima arena; **Posto de Vigia**: 2 rodadas completas a partir da rodada seguinte, não consumido em arena | `MissionRules` |
| D9 | Fim de ativação no tabuleiro | Na Tempestade: 10 de dano ao Casco ignorando Armadura, Defesa e Brace; afundamento conta para a derrota | `StormRules` |
| D10 | Tempestade | Anel = `min(x, y, 8−y, 8−x)`; rodada `r ≥ 8` → anéis `≤ r−8` (r8: 0; r9: 0–1; r10: 0–2; r11: 0–3; r12: todos) | `StormRules` |
| D11 | Engajamento | Declarado pelo navio ativo que termina o movimento a ≤1 setor de inimigo; participantes: todos os navios dos dois lados a ≤2 setores do atacante; contato = setor do atacante → `sectorBlueprint`; defensor escolhe borda; 3 fileiras; proa em 8 direções; defensor posiciona primeiro alternando; atacante age primeiro | `EngagementRules`, `PlacementController` |
| D12 | Retorno da arena | Sobreviventes voltam aos setores de origem com Casco/Velame atuais; bônus de combate consumidos; Brace/Evasão/Sobrecarga expiram/resetam; **Reparo: 1 uso por navio por arena, redefinido ao entrar em nova arena** (GDD §K) | `MatchFlow`, `StatusRules` |
| D13 | Fogo de piche | Poça em célula livre a ≤3 (máx. 1 ativa/navio); acende quando Morteiro inclui a célula ou adjacente na área 3×3; área acesa 3×3 por 2 rodadas; início do turno de cada jogador: 8 de dano ao Casco (aliados inclusive), 1×/rodada/navio; Armadura não se aplica, Defesa/Brace sim | `FireRules` |
| D14 | Cortina de Fumaça | Nuvem 3×3 a ≤4 células (pode sobrepor unidade), 2 turnos completos; bloqueia LoS só do Canhão Longo | `SmokeRules` |
| D15 | Empurrão da Caronada | Alvo move 1 célula para longe do atirador se livre e dentro do tabuleiro/fora de ilha; bloqueado = não move | `WeaponRules` |
| D16 | Alvo do Morteiro | Célula-alvo a ≤8 (4 em neblina densa); 3×3 recortada pelas bordas; atinge todos os navios ali, inclusive aliados | `WeaponRules` |
| D17 | LoS das armas | Canhão Longo bloqueado por ilha e fumaça; Canhão Leve, Caronada e Tiro de Corrente só por ilha; Morteiro ignora tudo | `LineOfSight` |
| D18 | Uso por ativação | Cada arma instalada 1×/turno; skills ativas pagam PA e respeitam limites; PA não estoca | `TurnScheduler`, `SkillRules` |
| D19 | **Farol do Arquipélago / Vigia do Farol** (GDD §J — prevalece sobre a v1.1) | Exatamente 1 Farol por mapa no **centro fixo (5,5) 1-indexado = (4,4) 0-indexado**, navegável, sem custo extra, sem bloquear LoS, sem dano próprio; **não é missão**, não ocupa vaga, não é coletado/descartado, **não recebe spawn de missão**; se o módulo está desligado, o setor volta ao terreno normal. No início da rodada (etapa 3 do pipeline): **após o spawn de missões**, se o setor **não está em Tempestade** e exatamente um jogador tem ≥1 navio vivo no setor → recebe **Vigia do Farol** até o início da próxima rodada; ambos ou nenhum → ninguém; múltiplos navios do mesmo lado não acumulam; verificação não roda durante arena. O efeito revela **posição atual de todas as embarcações inimigas** e **cada deslocamento efetivamente executado** (origem→destino) no tabuleiro, ignorando distância/Neblina Densa, sem revelar planos/alvos/bônus; visibilidade = união com a visão normal e com o Posto de Vigia, contadores independentes. Retrato do início da rodada: sair/afundar/entrar durante a rodada só vale na próxima verificação; manter-se sozinho renova. Se Tempestade no setor: ninguém recebe, efeito anterior termina, dano normal de Tempestade se aplica. Módulo **MVP opcional/desligável** (`lighthouse.enabled`; recomendação do GD: habilitado por padrão nos 3 layouts se implementado). HUD mostra neutro/controlado/contestado e o efeito ativo com expiração; ajuda explica os três nomes | `LighthouseRules`, `TurnScheduler.startOfRound`, `VisibilityRules` |
| D20 | **Prévia de Engajamento (F3)** (GDD §I.4 — prevalece) | No Tabuleiro, quando o navio ativo termina o movimento/está elegível (inimigo a ≤1 setor), `EngagementRules.preview(state, attackerId, viewerPlayer) -> {participantsByPlayer, attackerShipId, contactSector, blueprintId, hiddenWarning}` usa a mesma regra de `participants` (raio ≤2, ambos os lados, Chebyshev, inclui o atacante). A UI destaca todos os navios **visíveis** elegíveis (contador “Você leva N · Inimigo leva M”), o setor de contato e um **indicador de distância (0/1/2) por candidato** (não só do atacante). Em **Neblina Densa**, não revela nem conta inimigos ocultos e exibe o aviso “Pode haver navios inimigos ocultos no raio (Neblina Densa)”; inimigos revelados por Posto de Vigia/Vigia do Farol entram na contagem. Confirmar → participantes reais = prévia para os visíveis; cancelar não altera estado; nenhuma alteração de regra de visão | `EngagementRules.preview`, `EngagementPreviewOverlay` |
| D21 | **Mapa de Ameaça (F1) e Mesa Aberta (F2)** (GDD §I.2/I.3 — prevalece) | **Mapa de Ameaça**: só na **Arena**, **desligado por padrão**, `V`/botão, preferência persistente; por demanda para o **aliado selecionado**, usando só informação pública e **apenas inimigos visíveis que ainda não ativaram na rodada**. `PA_disponivel = PA_Base + bônus de PA pendente` (Sobrecarga **não** reduz PA de tiro); cada arma individual cujo `apCost ≤ PA_disponivel` (arma 1×/turno, ainda disponível); `Alcance_efetivo = min(alcance, 4)` em Neblina Densa; Chebyshev; tiro direto exige mesma LoS do tiro real (ilha bloqueia; fumaça só bloqueia Canhão Longo); Morteiro cobre a união das áreas 3×3 sem LoS; fogo ativo 3×3 e contorno de poças apagadas (sem simular ignição); **sem previsão de movimento/rota, dano ou alvo da IA**; filtro por inimigo/“Todos”; estado vazio “nenhuma ameaça pendente nesta rodada”. Camada acima do terreno e abaixo dos navios; violeta `#C879E8`, hachura = tiro direto, pontilhado = 3×3 do Morteiro, halo âmbar + chama = fogo; legenda recolhível; recua quando a prévia da ação está visível. **Mesa Aberta**: painel compacto com os campos do §I.3 (identificação, Casco/Velame, PA, armas, skills/usos restantes com Reparo “0/1 ou 1/1 nesta arena” e Evasão 0/1 turno, bônus carregados, estados ativos e duração, efeitos globais Posto de Vigia/Vigia do Farol ativo); no Tabuleiro só navio visível pela visão do jogador do turno; na Arena todos; não modal, não bloqueia ação, fecha sem alterar estado. Ambos somente leitura, sem comando/evento de domínio; cada componente (F1/F2/F3) e o pacote podem ser desligados individualmente nas Opções | `ThreatRules`, `ShipStatePanel`, `EngagementRules.preview` |
| D22 | **Reparo de Emergência = 1 uso por arena** (GDD §K, `ADR-0011`) | Custo 5 pts, 2 PA, cura 15 sem exceder o máximo; só em arena; **1 uso por navio por arena**, redefinido ao entrar em nova arena (inclusive nova abertura da mesma arena); não acumula; não recupera por rodadas no tabuleiro, Posto de Vigia ou Farol; afundado não retorna; Mesa Aberta mostra “0/1 ou 1/1 nesta arena” | `SkillRules`, `StatusRules`, `MatchFlow` |

> D1, D3, D4, D7, D8, D10, D11, D13, D14, D15, D16, D19–D22 são as maiores fontes de divergência de interpretação e viram **teste vetorial/cenário** + linha em `DECISOES_TECNICAS.md` assinada pelo GD/Produtor. D19–D22 estão alinhados ao GDD v1.2/Guia v1.2.1.

### 1.10 Testes, determinismo e replay

- **Unitários (JUnit 5):** `FleetValidator`, `DamageCalculator`, `AngleRules`, `RangeRules`, `LineOfSight`, `BoardMovementRules`, `ArenaMovementRules`, `MissionRules`, `StormRules`, `EngagementRules`, `FireRules`, `SmokeRules`, `LighthouseRules`, `VisibilityRules`, `ThreatRules`, `VictoryChecker`. Vetores no Anexo A.
- **Cenários headless (`corsarios-testing`/`ScenarioRunner`):** `{seed, mapId, frotas, comandos[]}` → executa pelo `ActionResolver` e compara `StateHash`/resultado. Serve de regressão e base de replay.
- **Replay:** `ReplayLog {seed, mapId, comandos[]}`; mesma seed + mesmos comandos = mesmo `StateHash`. Todo bug de regra vira cenário `regress_XXXX`.
- **Comandos:** `mvn test` (`-Djava.awt.headless=true`), `tools/test.sh`, `tools/build.sh`, `tools/run-scenarios.sh`.
- **Golden hashes** por cenário e `configHash` no log/snapshot; alterar RNG/ordem de resolução exige revisão de goldens.

### 1.11 Convenções de código, build e versionamento

- Pacotes `com.dsg.corsarios.*`; classes `PascalCase`; métodos/IDs `snake_case` (config) e `camelCase` (Java); constantes `UPPER_SNAKE`.
- Nada de `System.currentTimeMillis`, `Math.random`, threads ou IO em `core`; tempo/aleatoriedade via portas/`RngService`.
- IDs de config em `snake_case` sem acento (`canhao_leve`, `manobra_evasao`, `posto_de_vigia`, `escuna`).
- Versionamento: `v0.1.0` (F1), `v0.2.0` (F2), `v0.3.0` (F3), `v1.0.0` (F4). Tags Git a cada fase.
- Branches curtas (`feat/f1-damage-calculator`); merge em `main` só com build verde e testes passando.
- Empacotamento: JAR do plugin NexusMod `plugin-corsarios-<versao>.jar` (entrega primária) + distribuição desktop libGDX `CorsariosVsBucaneiros-v<versao>-win64.zip` / `-linux.zip` (secundária, sujeita a aprovação do Produtor).

---

## 2. Mapa de Dependências (o que bloqueia o quê)

```mermaid
flowchart LR
  CFG[GameConfig + game_config.json validados] --> VAL[FleetValidator]
  CFG --> DMG[DamageCalculator + Angle + Range + LoS]
  CFG --> MOV[Rules de movimento tabuleiro/arena]
  VAL --> BUILD[Tela Montagem]
  DMG --> PREV[TargetPreview / pré-visualização]
  MOV --> BOARD[Board core: tabuleiro, visão, missão, engajamento, Farol]
  BOARD --> ARENA[Arena core: implantação, turnos, armas, skills, fogo, fumaça]
  DMG --> ARENA
  ARENA --> RET[Colheita / Retorno / Fim]
  RET --> FLOW[MatchFlow + ActionResolver completos]
  BUILD --> FLOW
  BOARD --> FLOW
  FLOW --> CTRL[MatchController + InputSource]
  CTRL --> UI[Java2D: HUDs e 5 telas no host]
  CTRL --> GDX[libGDX desktop: mesma view model]
  EV[DomainEvent] --> VFX[VFX / animações / áudio]
  CTRL --> EV
  FLOW --> BOT[Bot heurístico F2]
  FLOW --> AID[ThreatRules / EngagementPreview / ShipStatePanel]
  BOARD --> AID
  UI --> ART[Integração de arte final F3]
  VFX --> ART
  ART --> POL[Polimento, QA, build F4]
```

| Dependência dura | Bloqueia | Fase |
| :--- | :--- | :---: |
| `game_config.json` v1.2 validado + modelos de estado | todas as regras, UI, testes | 1 |
| `DamageCalculator`/`AngleRules`/`RangeRules`/`LineOfSight` | pré-visualização de tiro, armas da arena, heurística de arena do bot | 1 (base) / 2 (final) |
| `BoardMovementRules` + `EngagementRules` | arena (só existe via engajamento) | 1 |
| Núcleo da arena (PA, turnos, armas, Brace) | retorno, vitória, bot | 1 |
| `ActionResolver` + `MatchFlow` | `MatchController`, UI, bot, replay | 1 |
| `MatchController` + eventos de domínio | HUDs, VFX, animações e áudio | 1 (greybox) / 3 (final) |
| Layouts 01–03 + blueprints de arena | `layout_01` (F1); demais (F2) | 1 / 2 |
| `EngagementRules.preview` (mesma regra de participantes + visão) | `EngagementPreviewOverlay` (F3) | 1 |
| `StatusRules` + contexto de ativação (armas/skills usadas, usos restantes) | `ShipStatePanel` — Mesa Aberta completa (subconjunto F1) | 2 |
| Conjunto completo de armas/skills/status/terreno/LoS/alcance (F2-S2..S5) | `ThreatRules` + `ThreatMapOverlay` (F1) | 2 |
| `lighthouseSector` nos layouts + `LighthouseRules` + `VisibilityRules` | Farol do Arquipélago: regra, HUD, bot (F2); arte/VFX final (F3) | 2 / 3 |
| `BotInputSource`/`BotObservation` | playtest vs bot e balanceamento com métricas G.2 | 2 |
| Sprites 8 direções + atlas/pivôs + estados visuais | `ShipView` final e VFX de estado | 3 |
| Tema/ícones/fontes + telas finais | aceite visual (Guia de Arte §13) | 3 |
| QA de regras (GDD §G.1) + performance | Release Candidate | 4 |

---

## 3. Fases de Desenvolvimento (Milestones)

> **DoD comum a toda fase:** JAR do plugin carrega no NexusMod e (se ativo) build desktop GDX abre sem erro; `mvn test` verde; critérios de aceite demonstrados com evidência (passo a passo + log/captura); 0 bugs S1/S2 abertos; `game_config.json` como única fonte de números; tag Git criada; documentação de entrega atualizada; `JarContentTest` (relocations/`META-INF/services`/sem classes do host sombreadas) verde.

### Fase 1 — Protótipo Core (Vertical Slice Greybox) · build `v0.1.0`

**Objetivo.** Loop completo jogável em **hotseat local (2 pessoas no mesmo PC)** em greybox, rodando como **plugin JAR no NexusMod** (apresentação Java2D) e, como esqueleto jogável recomendado (não bloqueante do aceite), no desktop libGDX: Montagem (100 pts, 1–5 navios, 4 cascos) → Tabuleiro 9×9 (mover, visão 3 setores, missão Pólvora, engajamento raio 2) → Arena 12×12 (implantação, turnos, PA total × movimento, giro, ângulo, LoS, Canhão Leve, Morteiro 3×3 com fogo amigo, Brace, Manobra de Evasão) → Retorno (Casco/Velame persistem, afundados saem) → Fim (vitória/derrota/empate) → Resultado. Inclui **Prévia de Engajamento (F3)** e **Mesa Aberta (subconjunto F1)** — somente leitura, opcionais nas Opções — e reserva `lighthouseSector` central `(4,4)` no `layout_01` (sem regra ativa).

**Escopo incluído (e só ele).**
- 4 cascos (Escuna 12, Caravela 18, Fragata 26, Galeão 34; PA/Casco/Velame/Movimento/slots do GDD §3); facção apenas como cor/rótulo no greybox.
- 2 armas: **Canhão Leve** (direto, 2 PA, alcance 5, dano 12) e **Morteiro** (arco, 3 PA, alcance 8, dano 18, 3×3, ignora LoS/ângulo/Armadura, atinge aliados).
- 1 skill ativa: **Manobra de Evasão** (4 pts, 1 PA, +3 Defesa até o início do próximo turno do navio, 1 uso/turno) + **Brace** (PA não gasto = carga; −4 por carga; todas consumidas no próximo ataque recebido; expiram no início da próxima ativação).
- 1 missão: **Caixa de Suprimentos de Pólvora** (+25% dano de arma na próxima arena do navio; consumida ao fim dessa arena, mesmo sem uso), com regra completa de spawn (2 iniciais, máx. 3, +1/rodada, ≥3 setores de qualquer navio, setor navegável/livre, **≠ setor do Farol**), coleta ao terminar ativação e acúmulo (máx. 1/tipo; novo substitui).
- Tabuleiro: 1 layout (`layout_01`) com 8–12 blueprints 12×12, mar aberto + ilha/rochedo (intransponível, bloqueia LoS e diretos), visão tática 3 setores, engajamento ≤1 setor / participantes ≤2 setores, herança de terreno por `sectorBlueprint`, campo reservado `lighthouseSector` `(4,4)` (sem regra na F1).
- **Leitura tática — Ideia 3 aprovada (somente leitura):**
  - **Prévia de Engajamento (F3):** `EngagementRules.preview(state, attackerId, viewerPlayer)`; destaca todos os navios **visíveis** dos dois lados a ≤2 setores do atacante, contador por lado, destaque do atacante, setor de contato, raio de 2 setores e **indicador de distância por candidato**; em Neblina Densa (quando aplicável na F2) não revela ocultos; cancelar não altera estado.
  - **Mesa Aberta — subconjunto F1:** ao clicar/passar o mouse em qualquer navio visível (aliado ou inimigo), painel compacto só com informação pública do F1: armas já disparadas, Evasão (usada/disponível), cargas de Brace, bônus de Pólvora carregado, Casco, Velame e proa; navio inimigo fora da visão não abre painel; somente leitura.
- Arena: implantação (defensor escolhe borda; 3 fileiras; proa 8 direções; defensor posiciona primeiro alternando; atacante age primeiro), turnos completos, ativação, PA total × PA movimento, movimento, giro 90° grátis + extras a 1 PA, armas, skill, Brace, dano, afundamento, fim com 0 navios de um lado.
- Retorno/Colheita/Fim: persistência Casco/Velame, remoção de afundados, consumo de bônus, resets, `VictoryChecker` (vitória/derrota/empate 0×0 no mesmo evento), `MatchStats` mínimo.
- 5 telas greybox em Java2D no host: Menu Principal (Jogar/Sair), Montagem (P1 depois P2), Tabuleiro, Arena, Resultado (motivo + revanche + menu).
- Ferramentas: `DebugOverlay`, `ReplayLog`, suíte JUnit 5/`ScenarioRunner`, `tools/test.sh`/`build.sh`, cenários.

**Fora do escopo da Fase 1 (proibido adiantar).** Tempestade; recife, enseada, vento, neblina; Caronada, Canhão Longo, Tiro de Corrente; Blindagem Reforçada, Velas de Corrida, Reparo de Emergência, Barris de Piche, Cortina de Fumaça; fogo de piche; Sobrecarga; empurrão; missões Náufrago/Blindagem/Posto de Vigia; **Mapa de Ameaça**; **regra do Farol do Arquipélago/Vigia do Farol** (só o dado `lighthouseSector`); bot; layouts 02–03; arte final/VFX/áudio de produção; opções/acessibilidade; online; save de partida; tutorial estruturado.

**Entregável Funcional.** `v0.1.0`: **JAR do plugin** que carrega no NexusMod e abre a tela "Corsários vs Bucaneiros"; jogador 1 e jogador 2 montam frota e o jogo conclui **duas partidas hotseat completas sem erro** até Resultado — uma por vitória/derrota, outra por empate 0×0 no mesmo Morteiro. (Desktop libGDX: esqueleto jogável recomendado; se não ativo, constar no relatório como dívida F2.)

| ID | Critério de aceite (teste) | Evidência |
| :--- | :--- | :--- |
| CA-F1-01 | Montagem aceita 5 Escunas × (Canhão Leve 4 + Evasão 4) = 100 pts e rejeita 101 pts, 0 navios, 6 navios, navio sem arma, arma além do slot, skill duplicada no mesmo navio (motivo legível) | teste `FleetValidator` + captura |
| CA-F1-02 | `DamageCalculator` reproduz todos os vetores F1 do Anexo A, inclusive `piso`, Pólvora, Evasão e múltiplas cargas de Brace (consumidas mesmo com dano 0) | JUnit verde |
| CA-F1-03 | Tabuleiro 9×9: anda 0..N setores, não atravessa ilha, não excede Velame; inimigo só aparece a ≤3 setores; coleta da Pólvora ao terminar ativação; spawn 2 iniciais/máx. 3/+1 por rodada; bônus do mesmo tipo substitui | cenários + captura |
| CA-F1-04 | Engajamento: só declara a ≤1 setor inimigo; puxa todos os navios (dos dois lados) a ≤2 setores do atacante; defensor escolhe borda e posiciona primeiro alternando; proa 8 direções e 3 fileiras; atacante age primeiro; turno do atacante continua após a arena | cenário `engagement_basic` + captura |
| CA-F1-05 | Arena: Canhão Leve exige LoS (ilha bloqueia; sem ilha acerta) e alcance ≤5; Morteiro acerta célula a ≤8 sem LoS, 3×3 (aliados inclusive, recortado pela borda) e ignora ângulo; pré-visualização = resultado aplicado (comparação automática) | cenários + captura |
| CA-F1-06 | PA: Escuna 6/6; Fragata 6 total / 5 movimento; Caravela 5/5; Galeão 4/4; giro 90° grátis no início e cada extra 1 PA; arma 1×/turno; sobra vira Brace ao encerrar; nada persiste para o próximo turno | JUnit + captura |
| CA-F1-07 | Persistência: Casco/Velame danificados persistem ao voltar; afundado não volta; Pólvora consumida ao fim da próxima arena do navio (mesmo sem uso); Evasão/Brace resetam conforme GDD | cenário `return_persistence` |
| CA-F1-08 | Fim: frota inimiga 0 → vitória; própria 0 → derrota; 0×0 no mesmo Morteiro → empate com motivo; "Jogar novamente" abre Montagem zerada | capturas das três telas |
| CA-F1-09 | Determinismo: mesma seed + mesmos comandos (`slice_full_match.json`) reproduzem o mesmo `StateHash` em 3 execuções | log do runner |
| CA-F1-10 | JAR do plugin carrega no NexusMod, joga as 2 partidas de aceite a 60 fps estáveis em 1920×1080 na máquina de dev, sem erros/avisos no log; `JarContentTest` verde; (se desktop GDX ativo) abre e renderiza o mesmo slice | build + log + captura/vídeo |
| CA-F1-11 | **Prévia de Engajamento (F3, AC-I8 parcial):** ao selecionar navio elegível, destaca exatamente os participantes visíveis que `EngagementRules.participants` retornaria (inclui a 2 setores; exclui a 3), com contador por lado, destaque do atacante, setor de contato, **indicador de distância por candidato** e raio de 2 setores; cancelar não altera estado; confirmar gera arena com os mesmos participantes visíveis (`engagement_preview_matches`) | cenários + captura |
| CA-F1-12 | **Mesa Aberta — F1 (AC-I6/I7 parcial):** ao selecionar/passar o mouse em navio visível, o painel mostra valores idênticos ao `MatchState` para armas já disparadas, Evasão, Brace, Pólvora, Casco, Velame e proa; navio inimigo fora da visão não abre painel; somente leitura | cenários + captura |

**Trilha Sequencial (bloqueantes — só avança com a anterior verde).**

| Ordem | ID | Tarefa (Programador) | Depende de | Saída |
| :---: | :---: | :--- | :--- | :--- |
| 1 | F1-S1 | **Fundação Maven/plugin:** parent + módulos `core`, `app`, `presentation-java2d`, `presentation-gdx` (esqueleto), `plugin`, `testing`; POMs com deps (`nexusmod-api`/PF4J/SLF4J/FlatLaf `provided`, Gson, JUnit 5, libGDX); `ConfigLoader`+`ConfigValidator`; `game_config.json` completo com `gddVersion: "1.2"` (todas as seções, incl. `lighthouse` e `posto_de_vigia`); `layout_01` com `lighthouseSector` central e blueprint; `plugin.properties`/`CorsariosPlugin`/`CorsariosScreenProvider` esqueleto; `tools/test.sh`/`build.sh` | — | JAR carrega no NexusMod e abre tela vazia; `ConfigValidator` aceita config válida e rejeita inválida; `mvn test` roda headless |
| 2 | F1-S2 | **Regras puras + testes:** `FleetValidator`, `AngleRules` (D1), `DamageCalculator` (ângulo/pólvora/Evasão/Brace; Armadura=0/Enseada=1 na F1), `RangeRules`, `LineOfSight` (ilha; D2), `ArenaMovementRules` (D4–D5), `BoardMovementRules` (subconjunto F1), `RngService` contrafactual, `StateHash` | F1-S1 | JUnit verde: vetores F1 do Anexo A (1–12), `FleetValidator`, LoS/alcance/PA, hash |
| 3 | F1-S3 | **Núcleo do tabuleiro:** `MatchState`/`BoardState`, comandos/eventos, `ActionResolver`, `MatchFlow`, `TurnScheduler`, ativação (mover/coletar/engajar/encerrar), visão 3 setores, missão Pólvora (spawn/acúmulo/consumo; setor do Farol excluído do spawn), `EngagementRules` + `preview` (D20), `layout_01` com 8–12 blueprints, herança por `sectorBlueprint`, `lighthouseSector` reservado | F1-S2 | cenários `board_basic`, `missions_powder`, `engagement_basic`, `engagement_preview_matches` verdes e determinísticos |
| 4 | F1-S4 | **Núcleo da arena:** `ArenaState`, implantação, turnos/ativações, PA total × movimento, giro/arcos, `WeaponRules` (Canhão Leve; Morteiro 3×3 com aliados/recorte de borda), `SkillRules` (Evasão), Brace, dano, afundamento, fim | F1-S3 | cenários `arena_duel`, `arena_mortar_friendly_fire`, `arena_brace` |
| 5 | F1-S5 | **Colheita/Retorno/Fim:** persistência Casco/Velame, consumo de bônus, remoção de afundados, resets, `VictoryChecker` (vitória/derrota/empate 0×0), `MatchStats` mínimo, transição Resultado | F1-S4 | cenário `slice_full_match` com `StateHash` estável em 3 execuções |
| 6 | F1-S6 | **Apresentação Java2D greybox no host:** `CorsariosScreenController` (`ControllerContent<JPanel>`), `PluginRuntime`/`GameSession`, `HumanInputSource`, `IsoMath`/picking/`CameraRig`, `BoardPanel`/`ArenaPanel`/HUDs, `PlacementController`, `TargetPreview` (via core), `EngagementPreviewOverlay`, `ShipStatePanel` (subconjunto F1), 5 telas greybox, input mouse+teclado GDD §C.1 (subconjunto F1), `DebugOverlay`, `ReplayLog`; esqueleto `presentation-gdx` compilando (recomendado: abrindo o slice) | F1-S5 | duas partidas hotseat completas dentro do NexusMod sem erro; prévia = dano aplicado; prévia de engajamento = participantes reais; Mesa Aberta = estado |
| 7 | F1-S7 | **Estabilização e entrega:** corrigir bugs, build JAR do plugin `v0.1.0` (+ desktop se ativo), tag Git, relatório de aceite CA-F1-01..12, `DECISOES_TECNICAS.md` D1–D22 conferidas com GDD v1.2 §§I/J/K e Guia v1.2.1, `README_DEV.md` | F1-S6 | JAR instala/carrega no NexusMod; relatório aprovado; 0 S1/S2 |

**Trilha Paralela.**

| ID | Responsável | Tarefa | Entrega / critério |
| :---: | :--- | :--- | :--- |
| F1-P1 | Artista | **POC de legibilidade** “setor de mar + Escuna + seleção/alcance + proa” (8 direções ~192×192, 16 px padding, pivô centro da linha d'água; anéis ciano/coral; pips de PA; arco de ângulo); cena 1920×1080 e 1280×800; parecer 2D pintado × 3D low-poly (Guia §1/§11) | `assets/poc_legibilidade/` + `RELATORIO_POC_LEGIBILIDADE.md`; aprovado até F1-S4; decisão do Produtor antes da F2 |
| F1-P2 | Artista | **Kit greybox legível:** tiles geométricos 9×9 e 12×12 (mar, mar raso, ilha/rochedo), 4 silhuetas por porte, marcador de missão Pólvora, projétil/arco do Morteiro, footprint 3×3, alcance/LoS/ângulo, anéis, marcadores da prévia de engajamento (raio 2, atacante, participante, setor de contato, distância por candidato) e ícone “arma já disparada” | Até F1-S3; PNG + JSON de âncoras em `assets/greybox/`; legível sem depender só de cor |
| F1-P3 | Artista | **Tokens de tema + 8 ícones 96×96:** paleta HEX e tipografia (Cinzel/Barlow Condensed/IBM Plex Mono com fallbacks offline) como tokens; ícones Canhão Leve, Morteiro, Evasão, Brace, PA, Casco, Velame, Pólvora | Até F1-S6; `assets/icons/` + `theme/tokens.json` |
| F1-P4 | Artista | **Áudio placeholder:** 6 SFX (canhão direto, morteiro, impacto, afundar, coleta, clique UI) + loop de mar 30 s; `LICENCAS_AUDIO.md` | Até F1-S6; `assets/audio/placeholder/`; não bloqueia entrega se atrasar, mas consta no relatório |
| F1-P5 | Programador (paralelo) | **Fixtures e cenários de regressão** (`damage_vectors.json`, `movement_vectors.json`, frotas válidas/inválidas, `slice_full_match.json`, `engagement_preview_matches.json`, 3 blueprints de teste, `layout_01` com `lighthouseSector`); redação de `DECISOES_TECNICAS.md` D1–D22 | Contínuo; fechado em F1-S7 |
| F1-P6 | Programador (paralelo) | **Instrumentação de debug:** `DebugOverlay` (fase, rodada, jogador ativo, PA/status, seed, hash) e log estruturado de eventos | Até F1-S6 |
| F1-P7 | Programador (paralelo) | **Pipeline de assets:** loader de atlas JSON+PNG com âncora/pivô e nomenclatura Guia §11, mesmo em greybox; prepara F2/F3 | Até F1-S6 |
| F1-P8 | Artista | **Silhuetas/estudo dos 4 cascos** e kit de facção (Corsário: velas marfim, latão, simetria; Bucaneiro: velas remendadas, ferro oxidado, assimetria) | Até F1-S6; `assets/concept/silhuetas_cascos.png` |
| F1-P9 | GD/Produtor | **Validação de D1–D22, `layout_01` e nomes canônicos** (Posto de Vigia / Farol do Arquipélago / Vigia do Farol), além de confirmar Reparo 1/arena e Farol no MVP (flag) | Até F1-S5; ata/decisão registrada |

**Critério de saída da Fase 1 (gate):** CA-F1-01..12 aprovados; F1-P1/F1-P2 no prazo; `DECISOES_TECNICAS.md` D1–D22 assinado; `v0.1.0` tagueada; **JAR do plugin carrega no NexusMod**. Só então abrir a Fase 2.

### Fase 2 — Sistemas Secundários (Regras Completas do MVP + Bot) · build `v0.2.0`

**Objetivo.** Todas as regras do **GDD v1.2** (§§I/J/K; base v1.1 + Ideias 3 e 5) para o MVP + Duelo 1v1 contra Bot (heurística de tabuleiro/arena, 2 níveis) nos 3 layouts do bioma Arquipélago do Farol, com 5 armas, 6 skills, 4 missões (incl. **Posto de Vigia**), todos os terrenos, fogo de piche, Tempestade, **Pacote Leitura Tática completo (F3 → F2 → F1)** e **Farol do Arquipélago/Vigia do Farol como módulo MVP opcional/desligável** (flag; GDD §J.8), Resultado com resumo, pausa/opções, ajuda contextual — ainda com arte em produção/placeholder. Reparo de Emergência conforme §K (1 uso por arena).

**Escopo incluído.**
- **Armas restantes:** Caronada (alcance 2, dano 22, empurrão 1 célula), Canhão Longo (alcance 8, dano 24, LoS bloqueada por ilha e fumaça), Tiro de Corrente (alcance 5, dano 6, Sobrecarga −2 PA de movimento no próximo turno, não acumula, renova).
- **Skills restantes:** Blindagem Reforçada (+4 Armadura contra diretos e Corrente; Morteiro/fogo ignoram), Velas de Corrida (+1 Movimento de tabuleiro respeitando Velame), Reparo de Emergência (2 PA, +15 Casco, **1 uso por navio por arena, reset ao entrar em nova arena**), Barris de Piche (2 PA, poça a ≤3, máx. 1 ativa/navio), Cortina de Fumaça (2 PA, 3×3 a ≤4, 2 turnos, só bloqueia Canhão Longo).
- **Missões:** Náufrago (+1 PA no 1º turno da próxima arena, sem aumentar teto de movimento), Pólvora, Blindagem (+4 Defesa na próxima arena), **Posto de Vigia** (revela posição e movimentos por 2 rodadas completas a partir da rodada seguinte; não consumido em arena; distinto do marco fixo do Farol do Arquipélago).
- **Terrenos e clima:** enseada (×0,75 dano de armas Longas), recife (2 de movimento e −1 Velame ao entrar, tabuleiro e arena), vento (+1 setor se mover ≥1 no sentido do vento), neblina densa (visão 1 setor; arena: alcance máx. 4), Tempestade (rodada 8 → anel 0; +1 anel/rodada; 10 de dano ao fim da ativação; descarta missões; afundamento conta).
- **Fogo de piche:** poça apagada → ignição por Morteiro (célula da poça ou adjacente na área 3×3) → área 3×3 acesa por 2 rodadas → 8 de dano no início do turno do controlador, 1×/rodada/navio, aliados inclusive, Armadura não se aplica, Defesa/Brace sim.
- **Layouts 02 e 03** (mesmo bioma, distribuição diferente) + blueprints; **cada layout com 1 `lighthouseSector` no centro `(4,4)`**, navegável, sem ilha/recife, com blueprint próprio.
- **Farol do Arquipélago — GDD §J (módulo opcional/flag):** `LighthouseRules`; pipeline do §1.8 (Tempestade → spawn → encerra Vigia/verifica Farol → contadores de revelação → turno); efeito Vigia do Farol em `VisibilityRules` (posições + movimentos executados, origem→destino); eventos `LighthouseControlChanged`/`RevealChanged`/`EnemyMoveObserved`; HUD indicando neutro/controlado/contestado + selo “Vigia do Farol · até o início da próxima rodada”; se Tempestade no setor → ninguém recebe; se `lighthouse.enabled=false` → setor volta ao terreno normal e nenhuma regra do Farol atua; bot valoriza/contesta conforme §J.10; flag ligável/desligável em Opções/partida (padrão a definir pelo Produtor; recomendação GD: ligado nos 3 layouts).
- **Leitura tática completa (GDD §I; ordem F3 → F2 → F1):**
  - **F3 Prévia de Engajamento** final: contadores, indicador de distância por candidato, aviso em Neblina Densa, não revela ocultos, raio/setor de contato, sem alteração de estado.
  - **F2 Mesa Aberta** completa: mesmo componente em Tabuleiro/Arena com todos os campos do §I.3, incluindo “Vigia do Farol ativo” e “Reparo 0/1 ou 1/1 nesta arena”; no Tabuleiro só navio visível (visão do jogador do turno ou revelado).
  - **F1 Mapa de Ameaça**: só Arena, desligado por padrão, `V`/botão, por aliado selecionado / filtro por inimigo / união; apenas inimigos visíveis que **ainda não ativaram na rodada**; PA previsto sem gasto (Sobrecarga não reduz PA de tiro); armas individuais; sem previsão de movimento; fogo ativo 3×3 + contorno de poças apagadas; estado vazio; legenda; acessibilidade por teclado; nunca mostra inimigo oculto.
- **Bot:** `BotFleetBuilder` (frota válida ≤100 pts variada por seed), `BoardHeuristic` (coesão, missão próxima, evita Tempestade, valoriza/contesta Farol se ativo conforme §J.10, engaja em vantagem local), `ArenaHeuristic` (alvos frágeis, LoS/ângulo/PA, poupa PA em Brace, skills simples), 2 níveis (`easy`, `normal`); `BotInputSource` sobre `BotObservation` filtrada pela visão; legalidade (0 comando rejeitado, sem estado oculto).
- **Meta-jogo:** Resultado com resumo, pausa, Opções (volume, tela cheia, efeitos reduzidos, escala UI 100/125%, **toggle individual de F1/F2/F3 e do pacote**, flag do Farol), ajuda contextual, hotseat polido, log CSV/JSON por partida, overlay de debug.
- **Persistência:** settings + snapshot de partida em andamento (opcional/desejável) em `pluginSettings()`/ambiente.

**Fora do escopo da Fase 2.** Arte final, animação, VFX e áudio de produção; telas finais; key art; acessibilidade completa (só settings base); online; campanha; biomas 2–5; tutorial estruturado; demais ideias do Pesquisador não aprovadas (pós-MVP).

**Entregável Funcional.** `v0.2.0` em que o jogador inicia **Duelo vs Bot** dentro do NexusMod (Java2D) e joga partidas completas nos 3 layouts até Resultado com todas as regras ativas; hotseat também funciona; (se desktop GDX ativo) smoke rodando a mesma partida.

| ID | Critério de aceite (teste) | Evidência |
| :--- | :--- | :--- |
| CA-F2-01 | Vetores de dano Anexo A (F1+F2) 100% verdes, incl. exemplo do GDD (Canhão Longo lateral 24 → 30 −4 Armadura −3 Evasão = 23; com 2 Brace = 15), Pólvora + enseada e Morteiro ignorando Armadura | JUnit |
| CA-F2-02 | 5 armas: Caronada empurra 1 célula (bloqueio não move, nunca sai da grade); Canhão Longo bloqueado por ilha e fumaça; Tiro de Corrente aplica Sobrecarga (−2 PA movimento no próximo turno, não acumula, renova); Morteiro 3×3 com aliados | cenário `weapons_all` |
| CA-F2-03 | 6 skills com limites: Blindagem só em diretos/Corrente; Velas +1 no tabuleiro respeitando Velame; **Reparo +15 até o máximo, 1 uso/arena, reset ao entrar em nova arena, não recupera no tabuleiro/Posto de Vigia/Farol (AC-K1..K5)**; Evasão 1/turno e expira no início do próximo turno; Fumaça 3×3/2 turnos/só Canhão Longo; Piche acende com Morteiro e queima conforme D13 | cenários `skills_all`, `fire_piche`, `reparo_duas_arenas` |
| CA-F2-04 | Terrenos: recife custa 2 e −1 Velame (tabuleiro e arena); enseada ×0,75 para Canhão Longo e Morteiro; vento +1 setor quando ≥1 passo a favor; neblina → visão 1 setor e alcance máx. 4 na arena; herança setor → arena correta nos 3 layouts | cenários `terrain_all`, `inherit_all_layouts` |
| CA-F2-05 | Tempestade: r8 anel 0; r9 0–1; r10 0–2; r11 0–3; r12 todo o mapa; 10 de dano ignorando Armadura/Defesa/Brace ao terminar ativação; missões em setores tomados descartadas e não surgem ali; afundamento por Tempestade conta | cenário `storm_clock` |
| CA-F2-06 | Missões: 4 tipos; spawn 2 iniciais/máx. 3/+1 por rodada/≥3 setores de navios/fora da Tempestade; **setor do Farol excluído do spawn**; coleta ao terminar ativação; máx. 1 bônus/tipo (novo substitui); combate consumido no fim da próxima arena; **Posto de Vigia** revela por 2 rodadas completas a partir da seguinte e não é consumido em arena; Náufrago: 7 PA e teto de movimento 6 para Escuna no 1º turno | cenário `missions_all` |
| CA-F2-07 | Bot: monta frota válida por seed; conclui 3 partidas completas (uma por layout) sem comando rejeitado e sem consultar estado oculto; níveis `easy`/`normal` distintos; log exportado | log + cenários `bot_full_layout_01..03` |
| CA-F2-08 | Meta-jogo: pausa, opções persistentes entre sessões, ajuda contextual, Resultado com resumo, revanche zera tudo; hotseat e vs Bot sem erro no log | capturas + checklist |
| CA-F2-09 | Determinismo e regressão: cenários F1+F2 reproduzem `StateHash` em 3 execuções; mudar `game_config.json` (ex.: Morteiro 18→20) reflete em jogo/testes sem tocar código | log do runner + teste de config |
| CA-F2-10 | Playtest interno: ≥10 partidas por layout registradas em CSV (rodadas, arenas, duração, vencedor/atacante); relatório de tuning (GDD §G.3) | CSV + relatório |
| CA-F2-11 | **Farol do Arquipélago / Vigia do Farol (GDD §J, AC-J1..J10):** 1 Farol por mapa no centro `(5,5)` 1-indexado, navegável, sem custo extra, sem LoS, sem ilha/recife; não é missão (não conta, não sorteia, não coleta, não descarta; setor sem spawn); início da rodada: só um jogador com ≥1 navio e setor sem Tempestade → só ele recebe; ambos/nenhum/Tempestade → ninguém; múltiplos do mesmo lado não acumulam; efeito revela **posição atual de todos os inimigos e cada movimento executado** (mesmo em Neblina Densa), sem revelar planos/alvos/bônus; dura até o início da próxima rodada, não cancela se sair/afundar, renova se mantiver; não é consumido por arena; Posto de Vigia e Vigia do Farol independentes (união, contadores próprios); HUD mostra neutro/controlado/contestado e selo com expiração; ajuda distingue os três nomes; IA demonstra controle/contestação; `lighthouse.enabled=false` desliga tudo sem erro. Cenários `lighthouse_control`, `lighthouse_reveal_fog`, `lighthouse_with_posto_de_vigia`, `lighthouse_storm_block`, `lighthouse_disabled`, `lighthouse_movements_log` verdes | cenários + captura |
| CA-F2-12 | **Mapa de Ameaça (GDD §I.2, AC-I1..I5):** overlay desligado por padrão; `V`/botão liga/desliga; para cada inimigo visível **que ainda não ativou**, marca exatamente tiro direto (distância ≤ alcance, LoS válida; fumaça só bloqueia Canhão Longo), união 3×3 do Morteiro (sem LoS), fogo ativo 3×3 e contorno de poças apagadas; arma com custo > PA previsto não gera ameaça; Sobrecarga não reduz PA/alcance; célula fora do alcance ou com LoS bloqueada não marca; filtro por inimigo/isolação; estado vazio; nenhuma célula contradiz o validador real; inimigo oculto ou já ativado não contribui; não altera estado nem consome RNG; 60 fps no pior caso (5 inimigos × 12×12, Neblina Densa) | cenário `threat_map_cells` + `threat_map_visibility` + captura + perfil |
| CA-F2-13 | **Mesa Aberta completa (AC-I6/I7) e Prévia de Engajamento final (AC-I8/I9):** Mesa Aberta mostra todos os campos do §I.3 (identificação, Casco/Velame, PA, armas, skills/usos restantes com Reparo 0/1 ou 1/1 nesta arena e Evasão 0/1 turno, bônus, estados e duração, Posto de Vigia/Vigia do Farol ativo), idênticos ao `MatchState`; no Tabuleiro navio oculto não é consultável; na Arena todos; fecha sem alterar estado. Prévia destaca e conta todos os navios visíveis a ≤2 setores (inclui atacante e aliados; exclui a 3), setor de contato = do atacante, **indicador de distância próprio de cada candidato**, contadores por lado; em Neblina Densa não revela/contа ocultos e exibe aviso; revelados por Posto de Vigia/Farol entram; cancelar não altera estado; confirmar gera arena com os mesmos participantes visíveis | cenários `ship_state_panel`, `engagement_preview_matches`, `engagement_preview_fog_hidden` + captura |

**Trilha Sequencial (bloqueantes).**

| Ordem | ID | Tarefa (Programador) | Depende de | Saída |
| :---: | :---: | :--- | :--- | :--- |
| 1 | F2-S1 | **Fechamento de config + decisões:** `game_config.json` v1.0 completo/congelado com `gddVersion: "1.2"` (incl. `lighthouse` com flag/centro `(4,4)` e `posto_de_vigia`); D1–D22 aplicados e divergências com GDD v1.2 §§I/J/K resolvidas a favor do GDD; fixtures/roteiros F2 e AC-I/J/K; conferir Guia v1.2.1 | gate F1 | config congelada + regressão F1 verde |
| 2 | F2-S2 | **Pipeline de efeitos/status:** `StatusRules` (Brace, Evasão, Sobrecarga, Armadura, Defesa, bônus de missão, contadores de revelação), `DamageCalculator` completo (armadura, enseada, sobrecarga, pólvora, brace), `FireRules` (poça/ignição/queima), `SmokeRules` | F2-S1 | testes `status_*`, `fire_piche`, `smoke` |
| 3 | F2-S3 | **Armas e skills restantes:** Caronada (empurrão), Canhão Longo (LoS+fumaça), Tiro de Corrente (Sobrecarga), Blindagem, Velas de Corrida, Reparo (1/arena, reset), Piche, Fumaça; limites por turno/arena | F2-S2 | cenários `weapons_all`, `skills_all`, `reparo_duas_arenas` |
| 4 | F2-S4 | **Tabuleiro completo:** recife, enseada, vento, neblina, Tempestade, 4 missões (spawn/acúmulo/substituição/expiração; setor do Farol sem spawn), visão com neblina e revelações, layouts 01–03 + blueprints com `lighthouseSector` central; **Farol (módulo por flag):** `LighthouseRules`, pipeline Tempestade → spawn → encerra Vigia/verifica Farol (bloqueado por Tempestade) → contadores de revelação → primeiro turno, efeito em `VisibilityRules` (posições + movimentos executados), eventos `LighthouseControlChanged`/`RevealChanged`/`EnemyMoveObserved`, HUD/indicador; **AC-J1..J10**; Reparo §K (AC-K1..K5) | F2-S3 | cenários `terrain_all`, `storm_clock`, `missions_all`, `inherit_all_layouts`, `lighthouse_*`, `reparo_duas_arenas` |
| 5 | F2-S5 | **Arena completa + colheita:** terrenos na arena (recife, neblina, enseada, fumaça, fogo), empurrão, skills, fim de arena com consumo de bônus e resets, retorno | F2-S4 | cenários `arena_full_*` |
| 6 | F2-S6 | **Bot:** `BotInputSource` sobre `BotObservation` filtrada por visão, `BotFleetBuilder`, `BoardHeuristic` (coesão, missão próxima, evita Tempestade, valoriza/contesta Farol conforme §J.10 quando ativo, engaja em vantagem local), `ArenaHeuristic` (alvos frágeis, LoS/ângulo/PA, Brace, skills simples), 2 níveis; legalidade (0 rejeitado, sem estado oculto) | F2-S5 | cenários `bot_full_layout_01..03` |
| 7 | F2-S7 | **Meta-jogo, leitura tática e ferramentas:** Resultado com resumo, pausa, Opções (volume, tela cheia, efeitos reduzidos, escala UI, toggles F1/F2/F3/pacote e Farol), ajuda contextual, hotseat polido, log CSV/JSON, overlay de debug; **Leitura Tática completa na ordem F3 → F2 → F1:** `EngagementRules.preview`/`EngagementPreviewOverlay` final (F3), `ShipStatePanel` completo (F2), `ThreatRules` + `ThreatMapOverlay` (F1: desligado por padrão, `V`/botão, por inimigo/união, PA previsto, sem previsão de movimento, fogo/poças, estado vazio) | F2-S6 | capturas/logs + cenários `threat_map_cells`, `threat_map_visibility`, `ship_state_panel`, `engagement_preview_matches`, `engagement_preview_fog_hidden`; CA-F2-12/13 |
| 8 | F2-S8 | **Tuning e entrega:** playtests (10–15 por layout), ajustes 2–3 números/rodada em `TUNING_LOG.md`, correções, build `v0.2.0`, tag, relatório CA-F2-01..13 + AC-I/J/K | F2-S7 | build `v0.2.0` + relatório |

**Trilha Paralela.**

| ID | Responsável | Tarefa | Entrega / critério |
| :---: | :--- | :--- | :--- |
| F2-P1 | Artista | **Lote de cenário** (mar/ilha/recife/enseada/farol em estados/neblina/vento/Tempestade nas duas escalas 128×64) | Até F2-S4; checklist de contraste Guia §13 |
| F2-P2 | Artista | **4 cascos × 2 facções** (começar Escuna/Caravela) 8 direções + estados (idle/navegar/girar/disparar/dano/Brace/afundar) | Alfa jogável até F2-S5; concluir até F3-S1 |
| F2-P3 | Artista | **Ícones 96×96:** 5 armas, 6 skills, 4 missões (Posto de Vigia distinto do Farol), bônus, status, Farol (controlador/contestado/Vigia do Farol), “arma já disparada” | Até F2-S5 |
| F2-P4 | Artista | **VFX primeira leva:** disparos, arco/respingo 3×3, fogo, fumaça, corrente, afundamento, ângulo; feixe/varredura do Vigia do Farol e Posto de Vigia; respeitar 3 camadas e limpeza | Até F2-S5 |
| F2-P5 | Artista/Áudio | **SFX/ambiente de produção:** canhões, impactos, morteiro, fogo, fumaça, afundar, spawn/coleta, Tempestade, UI; ambiência + 2 músicas livres/registradas | Até F2-S7 |
| F2-P6 | Artista | **Mockups HUD 1920×1080/1280×800** (Montagem, Tabuleiro, Arena, Resultado) incl. Farol, Mapa de Ameaça, Mesa Aberta e Prévia de Engajamento (Guia §7) | Até F2-S6; `assets/ui/mockups/` |
| F2-P7 | Programador (paralelo) | **QA/perf:** runner de cenários, export CSV (G.2), overlay de debug, perfil 5×5 com Mapa de Ameaça | Até F2-S7 |
| F2-P8 | GD/Produtor | **Aprovação de tuning/decisões:** D1–D22, posição/flag do Farol (§J.8), Reparo 1/arena, CSV, números finais para F3 | Até F2-S8 |

**Critério de saída da Fase 2 (gate):** CA-F2-01..13 aprovados (com AC-I1..I10, AC-J1..J10, AC-K1..K5 aplicáveis); config congelada aprovada pelo GD; nenhum sistema do MVP sem teste; `v0.2.0` tagueada. Se o Produtor cortar o Farol para pós-MVP (opção do GDD §J.8), o gate dispensa CA-F2-11 e a regra testada fica atrás da flag.

### Fase 3 — Integração de Arte & UI (Produção Visual e Sonora) · build `v0.3.0`

**Objetivo.** Substituir greybox pela arte do Guia de Arte v1.2.1: 4 cascos × 2 facções × 8 direções, tiles, VFX, ícones, key art, 5 telas finais, áudio, acessibilidade e feedback tático completo — sem regra nova. Java2D no host é a prioridade de aceite visual; GDX desktop mantém paridade funcional (paridade visual completa na F3 é decisão do Produtor, `12`).

**Escopo incluído.** Atlas PNG+JSON (nomenclatura §11), animações/estados por evento, dano de Casco/Velame visível, tilesets fins das duas escalas, marcadores de missão (Posto de Vigia), Tempestade animada, `OcclusionFader`, **Farol do Arquipélago com estados de controle e feixe do Vigia do Farol**, VFX de todas as armas/skills/estados/afundamento/Tempestade, `TargetPreview` final, **`ThreatMapOverlay`/`ShipStatePanel`/`EngagementPreviewOverlay` na arte final**, 5 telas finais + Pausa/Opções, áudio (barramentos, SFX/música/ambiência, mixagem básica), acessibilidade (nunca só cor, contraste AA, texto ≥16 px, escala UI 100/125%, efeitos reduzidos, sem flashes >3 Hz), layout em 1920×1080 e 1280×800 (zona segura 5%). Fora: novas regras/conteúdos, online, tutorial estruturado, pós-MVP.

**Entregável Funcional.** `v0.3.0` "Conteúdo Completo" com mesma jogabilidade da F2 e apresentação final; checklist do Guia de Arte §13 100% marcado.

| ID | Critério de aceite (teste) | Evidência |
| :--- | :--- | :--- |
| CA-F3-01 | 5 telas na arte final em 1920×1080 e 1280×800 sem corte/sobreposição/texto <16 px; zona segura 5% | capturas nas duas resoluções |
| CA-F3-02 | 4 cascos × 2 facções × 8 direções com proa legível; estados idle/navegar/girar/disparar/dano/Brace/Evasão/afundar; Casco/Velame danificados visíveis no navio | captura/vídeo + checklist §13 |
| CA-F3-03 | Aliado (ciano + anel sólido + triângulo) × inimigo (coral + tracejado + losango) distinguíveis em protanopia/deuteranopia/tritanopia; facção por velas/bandeiras/materiais | relatório de acessibilidade |
| CA-F3-04 | Pré-visualização idêntica ao resultado em 100% dos casos (alcance, LoS, ângulo, 3×3, dano, custo PA); ação inválida exibe motivo | cenário `preview_matches_result` |
| CA-F3-05 | VFX de todas as armas/skills/estados/afundamento/Tempestade disparam pelos eventos corretos; máx. 3 camadas; não ocultam anel/barras/prévia; “Efeitos reduzidos” funciona | capturas + teste de opção |
| CA-F3-06 | Áudio: eventos-chave com SFX; música de menu e combate; volumes/mudo persistem; sem cliques/estouros | checklist de áudio |
| CA-F3-07 | Acessibilidade: escala UI 100/125% em todas as telas; contraste AA (Guia §2); dano/estado em dois canais (visual + texto/log) | checklist §10 |
| CA-F3-08 | 60 fps em 1080p com 5×5, VFX, Tempestade ativa e Mapa de Ameaça ligado na máquina de dev; sem vazamento de timers/buffers/listeners após 3 partidas | perfil + log |
| CA-F3-09 | Sem regressão: todos os cenários F1/F2 verdes após a integração | runner |
| CA-F3-10 | Checklist Guia de Arte §13 (v1.2.1) 100% marcado e aprovado pelo Diretor de Arte/Orquestrador | checklist assinado |
| CA-F3-11 | **Leitura tática e Farol na arte final (GDD §I/J):** Mapa de Ameaça em violeta `#C879E8` distinguível de alcance/LoS/3×3 do `TargetPreview` (camada, padrão hachura/pontilhado/halo, rótulo), legível em daltonismo e 1280×800, desligável, legenda recolhível e recuo quando a prévia da ação está visível; Mesa Aberta (estados disponível/já usado/ativo/expirando por ícone + texto) e Prévia de Engajamento (raio, contato, anel duplo do atacante, contadores “Você leva X · Inimigo leva Y”, distância por candidato, Confirmar/Cancelar) finais; Farol do Arquipélago com marco base e estados dono/disputa lidos por forma + cor + texto, distinto do marcador da missão Posto de Vigia; selo “Vigia do Farol” e marcador de visão revelada visíveis sem ocultar unidades | capturas + checklist §13 |

**Trilha Sequencial.**

| Ordem | ID | Tarefa (Programador) | Depende de | Saída |
| :---: | :---: | :--- | :--- | :--- |
| 1 | F3-S1 | **Pipeline de assets e tema:** loader atlas+JSON (nomenclatura §11), âncoras/pivôs, tokens de tema (cores/tipografia/fontes com fallbacks offline), estilos de botão/placa; tela de inspeção de sprites (Java2D) | gate F2 + assets F2-P1/P2 | inspetor + tema aplicado |
| 2 | F3-S2 | **Mundo visual:** tiles finais 9×9 e 12×12 (Java2D + GDX), marcadores de missão, Tempestade animada, `OcclusionFader`, key art de fundo do menu, Farol com estados e feixe do Vigia do Farol | F3-S1 | tabuleiro/arena com arte final |
| 3 | F3-S3 | **Unidades e animações:** `ShipView`/`ShipAnimator` 8 direções/estados/reações a eventos; dano visual Casco/Velame; seleção/aliado/inimigo; Brace/Evasão/Sobrecarga no navio | F3-S2 + F2-P2 | captura/vídeo das unidades |
| 4 | F3-S4 | **VFX e feedback tático:** VFX por evento, `TargetPreview` final, marcadores de ângulo, projéteis, áreas 3×3, textos de dano/log, pool com teto de 3 camadas e “Efeitos reduzidos”; **`ThreatMapOverlay`, `ShipStatePanel` e `EngagementPreviewOverlay` finais** | F3-S3 | CA-F3-04/05/11 |
| 5 | F3-S5 | **Telas finais:** Menu, Montagem, HUD Tabuleiro (com Farol e Posto de Vigia), HUD Arena, Resultado, Pausa/Opções conforme Guia §7/mockups F2-P6; ícones, tooltips, estados | F3-S4 | 5 telas finais |
| 6 | F3-S6 | **Áudio e acessibilidade:** `JavaSoundAudioAdapter` com barramentos, importação de SFX/músicas/ambiência, eventos sonoros; escala UI 100/125%, efeitos reduzidos, contraste, persistência de settings | F3-S5 + F2-P5 | CA-F3-06/07 |
| 7 | F3-S7 | **Otimização e QA visual:** perfil 5×5 + VFX + Mapa de Ameaça, pools, correções; revisão checklist §13; build `v0.3.0`, tag, relatório CA-F3-01..11 | F3-S6 | build `v0.3.0` + checklist assinado |

**Trilha Paralela:** F3-P1 concluir Fragata/Galeão; F3-P2 key art/telas ilustradas; F3-P3 HUD final em produção (ícones, molduras, painéis, Farol/Mapa de Ameaça/Mesa Aberta/prévia); F3-P4 VFX final + feixe/varredura + camada do Mapa de Ameaça + revisão 1280×800; F3-P5 músicas/SFX finais; F3-P6 acessibilidade/settings e ferramenta de captura; F3-P7 roteiro de revisão visual (checklist §13, resoluções, daltonismo, textos, leitura tática/Farol).

**Critério de saída da Fase 3 (gate):** CA-F3-01..11 aprovados; checklist do Guia de Arte §13 completo; nenhuma regressão; `v0.3.0` tagueada.

### Fase 4 — Polimento & Build (Hardening, Balanceamento e Release Candidate) · build `v1.0.0`

**Objetivo.** MVP lançável: bugs fechados, performance/estabilidade, tuning final com playtest, acessibilidade auditada, build empacotada e testada em PC limpo, documentação de release.

**Escopo incluído.** QA completo contra GDD §G.1 estendido (Farol/Vigia do Farol, Leitura Tática, Reparo §K); playtest ≥10–15 partidas/layout + métricas §G.2; tuning em `game_config.json` com `TUNING_LOG.md`; correção por severidade; performance (1080p/60 fps, 1280×800, carregamento, memória); save/opções; polish de texto pt-BR; empacotamento (JAR do plugin + desktop GDX se aprovado); smoke em máquina limpa; notas de release, créditos, known issues. Fora: qualquer funcionalidade nova/pós-MVP.

**Entregável Funcional.** `v1.0.0` (RC → Final): **JAR do plugin** instalável/carregável no NexusMod e (se aprovado) zips desktop Windows/Linux, aprovados em máquina limpa, checklist GDD §G.1 100% verificado, 0 S1/S2.

| ID | Critério de aceite (teste) | Evidência |
| :--- | :--- | :--- |
| CA-F4-01 | Checklist GDD §G.1 (Montagem, Loop, Anti-fadiga, PA, Fórmulas, Estados, Missões, Herança, Persistência, Legibilidade, Fogo/Morteiro; **+ Farol/Vigia do Farol, Leitura Tática e Reparo §K**) 100% verificado | planilha de QA assinada |
| CA-F4-02 | Matriz de regras: cada item de D–H do GDD tem ao menos um teste automatizado ou roteiro manual aprovado; 100% dos cenários de regressão verdes (incl. AC-I/J/K) | runner + relatório |
| CA-F4-03 | Bug tracker: 0 S1/S2 abertos; S3 abertos com workaround (máx. 5); S4 em known issues | backlog exportado |
| CA-F4-04 | Playtest ≥10–15 partidas/layout; métricas G.2 reportadas (duração, rodadas, arenas, uso, primeiro golpe, bola de neve, compreensão); fora da faixa com plano em `TUNING_LOG.md` | CSV + relatório |
| CA-F4-05 | Performance: 1080p/60 fps com 5×5 + VFX; 1280×800 jogável; menu ≤5 s e partida ≤10 s na máquina de referência; sem crescimento de memória após 5 partidas | perfis + log |
| CA-F4-06 | Estabilidade: 10 partidas completas consecutivas (Bot/hotseat nos 3 layouts, com Tempestade e piche, Farol ligado e desligado) sem crash, erro ou rejeição indevida | log das sessões |
| CA-F4-07 | Acessibilidade e textos: contraste/daltonismo, escala UI, efeitos reduzidos, textos pt-BR revisados, créditos e versão visíveis | checklist + capturas |
| CA-F4-08 | Empacotamento: `plugin-corsarios-1.0.0.jar` (e zips desktop se aprovado) gerados por script reproduzível; instalação/uso em máquina limpa; no host, copiar/remover JAR de `plugins/`; desinstalação simples | build + smoke documentado |
| CA-F4-09 | Documentação: README do jogador (controles, regras resumidas, requisitos), notas de release, créditos/licenças de assets, `CHANGELOG.md`, known issues | arquivos na entrega |
| CA-F4-10 | Go/No-Go do Produtor: aceite formal do MVP com escopo vs GDD §D.2 (+ Ideias 3 e 5 aprovadas) | termo de aceite |
| CA-F4-11 | **Farol e Leitura Tática no release:** em 10 partidas consecutivas com Bot nos 3 layouts, controle do Farol no início da rodada e Vigia do Farol batem com HUD em 100%; Mapa de Ameaça liga/desliga em todas as situações (inclusive pausa/efeitos reduzidos) sem erro e sem revelar oculto; Mesa Aberta e Prévia permanecem somente leitura e idênticas ao estado; textos/ícones revisados; `DECISOES_TECNICAS.md` D19–D22 assinado e conferido com GDD v1.2/Guia v1.2.1 | log + checklist + capturas |

**Trilha Sequencial.**

| Ordem | ID | Tarefa | Depende de | Saída |
| :---: | :---: | :--- | :--- | :--- |
| 1 | F4-S1 | **Feature freeze e baseline:** congelar conteúdo/regras; baseline `v0.3.1-rc1`; `TUNING_LOG.md` e `DECISOES_TECNICAS.md` atualizados | gate F3 | tag de baseline + escopo congelado |
| 2 | F4-S2 | **QA funcional completo:** checklist GDD §G.1 item a item nos 3 layouts (vs Bot/hotseat); bugs com passos/severidade; automatizar regra | F4-S1 | planilha QA + backlog classificado |
| 3 | F4-S3 | **Correção e estabilização:** S1/S2 primeiro, depois S3; cada bug de regra vira `regress_XXXX`; regressão completa | F4-S2 | 0 S1/S2 abertos |
| 4 | F4-S4 | **Tuning final:** playtests ≥10–15/layout; analisar CSV; ajustar 2–3 números/rodada; congelar config `v1.0-final` com aval do GD | F4-S3 | `TUNING_LOG.md` + config congelada |
| 5 | F4-S5 | **Performance e compatibilidade:** perf 5×5, pools, carregamento, memória, 1280×800, outra máquina/GPU; corrigir hotspots | F4-S3 | perfis nos alvos |
| 6 | F4-S6 | **Empacotamento e smoke:** build reproduzível (JAR plugin + zips GDX se aprovado), versão/ícone, execução em PC limpo, verificação de assets/fontes/áudio embutidos e relocations | F4-S4, F4-S5 | artefatos v1.0.0-rc + smoke |
| 7 | F4-S7 | **Release:** notas, README, créditos/licenças, known issues, `CHANGELOG.md`; Go/No-Go; tag `v1.0.0` | F4-S6 | build `v1.0.0` + documentação |

**Trilha Paralela:** F4-P1 asset freeze/créditos; F4-P2 limpeza técnica/telemetria local/CSV; F4-P3 playtest e aceite (compreensão de PA/Brace/ângulo, leitura tática/Farol); F4-P4 matriz de regressão/known issues/acessibilidade; F4-P5 bug bash final.

**Critério de saída da Fase 4 (gate):** CA-F4-01..11 aprovados; build `v1.0.0` no diretório de entrega; termo de aceite do Produtor.

### 3.5 Esforço estimado (qualitativo, relativo a um time indie de 1–3 pessoas)

| Fase | Programador (esforço relativo) | Artista/Áudio (esforço relativo) | Principal risco de esforço |
| :--- | :---: | :---: | :--- |
| F1 | Alto (fundação Maven/plugin + core + Java2D greybox + esqueleto GDX) | Médio (greybox/POC/tokens) | primeira integração PF4J/NexusMod e duas apresentações |
| F2 | Alto (regras completas + Farol + leitura tática + bot) | Alto (produção alfa) | `ThreatRules`/`LighthouseRules`/`VisibilityRules` e paridade Java2D/GDX |
| F3 | Médio-Alto (pipeline de assets + telas + VFX + a11y + otimização) | Alto (arte final, VFX, áudio) | volume de arte 4×2×8×estados e paridade visual |
| F4 | Médio (QA, tuning, perf, empacotamento) | Baixo-Médio (freeze/ajustes) | bugs de regra entre arenas e estabilidade no host |

> O esforço total em Java2D + GDX é maior que apenas Swing; a recomendação da arquitetura é manter o **GDX como esqueleto jogável desde a F1** e priorizar o **Java2D no host** para o aceite visual, decidindo com o Produtor se o release desktop exige paridade visual total (ver §5.2 DVG-17).

---

## 4. Rastreabilidade — GDD/Guia de Arte → Fase

| Conteúdo | Fase 1 | Fase 2 | Fase 3 | Fase 4 |
| :--- | :---: | :---: | :---: | :---: |
| 4 cascos (Escuna, Caravela, Fragata, Galeão), orçamento 100, 1–5 navios | ✓ regras | — | arte final | — |
| Canhão Leve, Morteiro | ✓ | — | arte/VFX | — |
| Caronada, Canhão Longo, Tiro de Corrente | — | ✓ regras | arte/VFX | — |
| Manobra de Evasão, Brace | ✓ | — | arte/VFX | — |
| Blindagem, Velas, Reparo (§K 1/arena), Piche, Fumaça | — | ✓ regras | arte/VFX | — |
| Missão Pólvora | ✓ | — | arte | — |
| Missões Náufrago, Blindagem, **Posto de Vigia** | — | ✓ regras | arte | — |
| **Farol do Arquipélago / Vigia do Farol** (GDD §J, MVP opcional/flag) | dado `lighthouseSector` central `(4,4)` no layout | ✓ regra + HUD + bot (atrás de `lighthouse.enabled`) | arte/VFX | tuning + QA |
| **Prévia de Engajamento (F3)** (GDD §I.4) | ✓ greybox | polida + Neblina Densa | arte final | QA |
| **Mesa Aberta (F2)** (GDD §I.3) | ✓ subconjunto F1 | ✓ completa | arte final | QA |
| **Mapa de Ameaça (F1)** (GDD §I.2) | — | ✓ overlay + `ThreatRules` | arte final | perf + QA |
| Demais ideias do Pesquisador (não aprovadas) | — | — | — | pós-MVP |
| Ilhas/rochedos + LoS direta | ✓ | — | arte | — |
| Fogo de piche × Morteiro | — | ✓ | arte/VFX | — |
| Recife, enseada, vento, neblina | — | ✓ | arte/VFX | — |
| Tempestade (rodada 8→12) | — | ✓ | arte/VFX | — |
| Herança de terreno tabuleiro→arena (blueprints) | ✓ 1 layout | ✓ 3 layouts | arte | — |
| Layouts 02–03 | — | ✓ | arte | — |
| Hotseat local | ✓ | polido | UI final | QA |
| Bot heurístico 2 níveis | — | ✓ | — | tuning |
| Telas Menu/Montagem/Tabuleiro/Arena/Resultado | ✓ greybox | meta-jogo | ✓ final | QA |
| Textos do GDD §B, ajuda contextual | — | ✓ | ✓ | revisão |
| Guia de Arte: sprites, tiles, VFX, ícones, tema, key art, áudio | POC + greybox + tokens | produção | ✓ integração | freeze |
| Acessibilidade (Guia §10) | — | settings base | ✓ completo | auditoria |
| Save/opções/estatísticas de partida | — | ✓ | persistência | QA |
| Online 1v1, tutoriais estruturados, campanha, biomas 2–5, liga | — | — | — | pós-MVP |

---

## 5. Riscos Técnicos, Divergências e Mitigação

### 5.1 Riscos

| Risco | Prob./Impacto | Mitigação no plano |
| :--- | :---: | :--- |
| **libGDX não embute no Swing do host** e a expectativa do Produtor era “libGDX dentro do NexusMod” | Média/Alto | `ADR-0004`: Java2D é a apresentação embutida; libGDX é desktop com o mesmo núcleo; validar com o Produtor antes da F1; GL offscreen em Swing fica fora do MVP |
| **Conflito de classpath no host** (Gson, libGDX/LWJGL, nativos, `META-INF/services`) | Média/Alto | Shade com relocations (`gson` → `com.dsg.corsarios.shaded.gson`), `provided` para API/PF4J/SLF4J/FlatLaf, `JarContentTest`, smoke no host a cada fase |
| **Sessão perdida ao navegar no host** / unload do plugin | Alta/Média | `PluginRuntime` guarda a sessão em memória; snapshot opcional na F2; `stop()` libera timers/threads/áudio; testes de abrir/fechar repetido |
| **Duas apresentações divergirem ou dobrarem manutenção** | Média/Alto | Núcleo/app 100% compartilhados; view models em `app`; Java2D é prioridade de aceite; GDX esqueleto desde F1 e paridade visual na F3; sem duplicar regra |
| **Nativos LWJGL/OpenGL** falharem em PCs sem driver adequado | Média/Médio | Java2D não usa GL no host; GDX restrito a Linux/Windows x64 e testado em máquina limpa; requisitos claros |
| **Volume de arte** (4 cascos × 2 facções × 8 direções × estados + VFX + UI) | Alta/Alto | POC de rota até F1-S4 com decisão do Produtor; kit de facção/chassi compartilhado; começar por Escuna/Caravela; arte paralela a partir da F2; greybox legível desde a F1 |
| **Regras ambíguas** (ângulo, LoS, neblina, PA Náufrago, herança, Farol, “ameaça”, reparo) | Alta/Médio | D1–D22 em `DECISOES_TECNICAS.md` assinadas antes da F2; vetores do Anexo A + AC-I/J/K; números só em config; GDD v1.2 prevalece |
| **Escopo das Ideias 3 e 5 aumentar o MVP** | Média/Médio | Ideia 3 é só UI (F3/F2 na F1; F1 na F2; sem regra de combate); Ideia 5 é 1 setor fixo e **módulo MVP opcional/desligável** (GDD §J.8); demais ideias pós-MVP; gates por fase |
| **Farol cortado/alteração após início da F2** | Média/Médio | Regra isolada em `LighthouseRules`/`VisibilityRules` + flag `lighthouse.enabled`; arte só finaliza após decisão; se cortado, sem retrabalho no loop e CA-F2-11/CA-F3-11 condicionados à flag |
| **Vazamento de informação em hotseat** (F2/F3/Vigia do Farol) | Média/Alto | Toda consulta recebe `viewerPlayer` e aplica `VisibilityRules`; F2 não abre navio oculto; F3 em Neblina Densa não revela ocultos e avisa; testes com visões diferentes por jogador; bot consome `BotObservation` filtrada |
| **Custo de desempenho do Mapa de Ameaça** em 5×5 com 5 armas | Média/Médio | `ThreatRules` puro e sob demanda (só inimigos que não ativaram), cache por (hash, filtro/seleção), toggle instantâneo, perfil F2-P7/F3-S7/F4-S5, cálculo fora da EDT se necessário |
| **Custo da IA tática** e cheating involuntário | Média/Alto | Bot heurístico por `InputSource` + `BotObservation` filtrada; testes de legalidade; hotseat desde F1; 2 níveis |
| **Config divergente do briefing/tuning** | Média/Médio | `ConfigValidator` + `BriefingInvariantsTest`; `configHash` em logs/snapshots; revisão do GD no gate F2 |
| **Áudio WAV grande** no JAR/zip | Baixa/Média | Medir na F3; se proibitivo, adicionar OGG/JOrbis no desktop e/ou no plugin |
| **Snapshot/replay corrompido ou de versão antiga** | Baixa/Médio | Validação de schema/hashes; cair para menu com aviso |
| **Ausência de Programador dedicado / perda de trabalho** | Alta/Alto | Orquestrador provê Programador antes da F1; Git desde F1-S1, `main` compilável, tags por fase, branches curtas; `13_GUIA_DEV_E_SKILLS.md` |
| **Mudança de regra após congelamento** (GDD v1.2 já publicado) | Média/Médio | Config versionada + `configHash`; mudança de regra exige ADR/atualização da matriz e reexecução de goldens |
| **Escopo inflar** (online, biomas, cosméticos, ideias não aprovadas) | Média/Alto | Fora do escopo declarado por fase; backlog pós-MVP; Go/No-Go |
| **Build do plugin não validado** (spike anterior não executado; `nexusmod-api:1.0.0` precisa estar no Maven local) | Média/Alto | Pré-requisito em `01` §4; F1-S1 valida cedo o JAR no host real; smoke de instalação é gate da F1 |

### 5.2 Divergências entre a arquitetura e o plano/insumos

| # | Divergência | Onde | Resolução adotada | Validar? |
| :-: | :--- | :--- | :--- | :---: |
| DVG-01 | Godot 4.4+/GDScript/GUT × remit Java + Java2D + libGDX + plugin NexusMod | Plano v1.1 §1.1/§1.3/§1.10, Ordem F1 v1.1 | Prevalece o remit (`ADR-0001`): plano v2 traduzido para Java/Maven/JUnit/plugin; Godot rejeitado; fases, escopo e CAs preservados | Produtor (formalizar) |
| DVG-02 | Reparo “1 uso por batalha” × “reseta ao entrar em nova arena” | GDD v1.1 §5.5/§6; Plano v1.1 D12 | **GDD v1.2 §K**: 1 uso por navio por arena, reset em nova arena; D22/CA-F2-03/cenário `reparo_duas_arenas` | Produtor (confirmar) |
| DVG-03 | Nomes da missão/efeito/“/Farol” | Plano v1.1 D19–D21 e `posto_de_vigia_farol` × GDD v1.2 §J.1 | **GDD v1.2 §J.1**: missão **Posto de Vigia** (`posto_de_vigia`), marco **Farol do Arquipélago**, efeito **Vigia do Farol**; nunca reutilizar sprite/ícone | GD (alinhado) |
| DVG-04 | “Posto de Vigia” 2 turnos × 2 rodadas completas a partir da seguinte | BRIEFING §5 × GDD v1.2 §4.3/§J.1 | Adotado GDD v1.2 | GD |
| DVG-05 | Blindagem “defesa/armadura” × +4 Defesa | BRIEFING §5 × GDD v1.2 §4.3 | Adotado GDD: +4 Defesa na próxima arena | GD |
| DVG-06 | Recomendações do GD (dano persistente, Tempestade r8, piche×Morteiro, Velame só recifes, sem retirada, cobertura baixa sem bônus) | GDD §H/§7.3 | Operacionalizadas como D1–D18; sujeitas a assinatura do GD/Produtor em `DECISOES_TECNICAS.md` | Produtor/GD |
| DVG-07 | Plano D19–D21 previam Mapa de Ameaça com previsão de movimento/PA restante e pipeline Farol antes do spawn; GDD v1.2 §I.2/§J.3 definem só inimigos que não ativaram, PA previsto sem gasto, sem previsão de movimento, e spawn de missões antes do Farol | Plano v1.1 §1.8/§1.9 | **Prevalece o GDD v1.2**; D19–D21 reescritas; config `readingAids` e testes ajustados | GD/Produtor |
| DVG-08 | Plano cita `DECISOES_TECNICAS.md` como documento do projeto, inexistente nos insumos | Plano v1.1 §1.9/Ordem F1 | Não criado por esta frente; arquitetura registra em `11_ADRS_DECISOES.md`; GD/Produtor devem criar/assinar até o gate F1/F2 | GD/Produtor |
| DVG-09 | Repositório NexusMod não validado por build nesta retomada; `nexusmod-api:1.0.0` precisa estar no Maven local | `12` DVG-11; arquitetura | Pré-requisito de build (`01` §4); F1-S1 valida o JAR no host cedo | Coordenador/Programador |
| DVG-10 | Spike em `/tmp/opencode/corsarios-poc` não concluído/executado; nenhum código incorporado | `12` DVG-12 | Nenhum código foi escrito nesta frente; serve só de referência de dependências | Programador |
| DVG-11 | Farol classificado como MVP opcional/pós-MVP no GDD §J.8; plano v1.1 trata como parte obrigatória da F2 | GDD §J.8 × plano §3 F2 | Mantido como **módulo desligável por flag**; F1 reserva setor; F2 implementa/testa AC-J1..J10 se o Produtor mantiver; se cortado, CA-F2-11/CA-F3-11 condicionados e sem retrabalho | Produtor |
| DVG-12 | Ordem do início de rodada (Farol antes × depois do spawn) | Plano v1.1 D19 × GDD §J.3 | Adotada GDD: Tempestade → spawn → encerra Vigia/verifica Farol → contadores de revelação → turno | GD |
| DVG-13 | Rótulos “F1/F2/F3” do pacote Leitura Tática × fases do projeto | GDD §I | Sempre usar o nome (“Mapa de Ameaça (F1)”) para não confundir com Fase 1/2/3 | GD/Produtor |
| DVG-14 | Plano v1.1 não previa independência de build/entrega em duas apresentações nem critério de aceite no host | Plano v1.1 × arquitetura `04`/`09` | Aceite primário: JAR no NexusMod (Java2D); GDX desktop secundário, esqueleto na F1; definir se release desktop exige paridade visual total | Produtor |
| DVG-15 | Interface do host: `ScreenProvider`/`ControllerContent<JPanel>`, uma única tela, sessão em `PluginRuntime` | Plano v1.1 (telas em Godot) × `ADR-0008`/`0009` | Plano v2 adota tela central única `corsarios.tela` com roteamento interno e sessão no runtime | Produtor |
| DVG-16 | `game_config.json` v1.1 usava `gddVersion: "1.1"` e `posto_de_vigia_farol`/`usesPerBattle` | Plano v1.1 §1.7 × GDD v1.2 | Plano v2 usa `gddVersion: "1.2"`, `posto_de_vigia`, `usesPerArena: 1`, `lighthouse.center (4,4)` | GD (confirmar) |
| DVG-17 | Prazos/esforço: Java2D + GDX é maior que apenas Swing; não há cronograma em datas nos insumos | arquitetura `12`; plano | §3.5 traz esforço qualitativo; Produtor define prazos e se GDX é aceite de release | Produtor |

### 5.3 O que precisa ser validado pelo Produtor

1. **Stack e entrega:** confirmar oficialmente a rejeição do Godot e o modelo **plugin NexusMod com Java2D embutido + desktop libGDX secundário**; definir se o desktop faz parte do aceite de release e se exige paridade visual total.
2. **GDD v1.2 e nomes canônicos:** confirmar vigência do GDD v1.2/Guia v1.2.1 e dos nomes **Posto de Vigia / Farol do Arquipélago / Vigia do Farol**; assinar D1–D22/`DECISOES_TECNICAS.md`.
3. **Reparo de Emergência (§K):** confirmar **1 uso por navio por arena** (redefinido em nova arena) × 1 uso por partida.
4. **Farol do Arquipélago (§J.8):** decidir se entra no MVP como **módulo opcional/desligável** (recomendação GD: habilitado por padrão nos 3 layouts, com opção de desligar) ou pós-MVP; validar centro `(5,5)`, bloqueio por Tempestade e heurística do bot.
5. **Leitura Tática (§I):** validar camada visual F1/F2/F3, tratamento de Neblina Densa em F3, indicador de distância por candidato, densidade de informação e ordem F3 → F2 → F1.
6. **Recomendações do GDD §H/§K:** Tempestade r8/10 de dano, fogo via Morteiro, Velame só recifes, sem retirada, cobertura baixa sem bônus, persistência Casco/Velame.
7. **Ambiguidades técnicas em teste vetorial (F2-S1):** gatilho de Neblina Densa na arena (`fogDense` no blueprint × células `fog`), custo do recife (por entrada, Velame não cai abaixo de 0), quina de LoS, ordem do `ARENA_HARVEST` (dano/afundamento → vitória/empate → colheita/resets → retorno), Náufrago não acumula, poça apagada não bloqueia e Morteiro pode alvejar célula vazia, apresentação/duração do rastro de movimento revelado, contagem de 2 rodadas do Posto de Vigia, padrão de `lighthouse.enabled`.
8. **Assets/arte:** aprovar rota 2D pintado × 3D low-poly após POC (F1-P1); confirmar formato de áudio (WAV PCM × OGG) conforme tamanho do pacote.
9. **Integração com o host:** confirmar tela central única + opções internas, persistência em `pluginSettings()`/ambiente, política de snapshot e telemetria (sem dados pessoais).
10. **Escopo/pós-MVP e documentação:** confirmar que as demais 24 ideias do Pesquisador ficam fora do MVP e que este plano v2 substitui a stack da v1.1; definir se os arquivos v2 substituem ou coexistem com os v1.

---

## 6. Definição de Pronto (DoD) e severidade de bugs

**DoD de tarefa:** código/asset na branch; `mvn clean package` compila; testes da área verdes (`mvn test`); critério de aceite demonstrado; sem números de regra fora de `game_config.json`; `JarContentTest` verde quando mexer em POM/plugin; documentação/`DECISOES_TECNICAS.md` atualizados quando aplicável; revisado por par (ou pelo Orquestrador em time solo).

**Severidade:** `S1` crash, perda de progresso, bloqueio total de partida ou falha ao carregar o plugin no host; `S2` regra do GDD errada, resultado incorreto, vazamento de informação oculta, tela inutilizável; `S3` defeito com contorno aceitável; `S4` cosmético/texto. Gate de fase exige 0 S1/S2 abertos.

---

## 7. Pós-MVP — como a arquitetura prepara

O núcleo determinístico com `ActionResolver` + eventos + seed + `InputSource` já é a base para o online 1v1 (autoridade no host/servidor, comandos como unidade de rede, reconexão por snapshot do `MatchState`, visão por jogador já isolada em `VisibilityRules`). Duelo online é o primeiro item pós-MVP sugerido pelo GDD §D.4, seguido de tutoriais estruturados, cosméticos, campanha curta, biomas 2–5 e as demais ideias não aprovadas. Nada disso entra no caminho crítico das Fases 1–4.

---

## Anexo A — Vetores de teste (resumo normativo)

### A.1 Dano — Fase 1 (sem Armadura; sem Enseada; fórmula `máx(0, piso(base×ângulo×pólvora) − defesa − 4×brace)`)

| # | Arma (base) | Ângulo | Pólvora | Evasão (+3) | Cargas Brace | Resultado esperado |
| :-: | :--- | :---: | :---: | :---: | :---: | :--- |
| 1 | Canhão Leve (12) | Frontal ×1,00 | Não | 0 | 0 | `piso(12,00)=12` → **12** |
| 2 | Canhão Leve (12) | Lateral ×1,25 | Não | 0 | 0 | `piso(15,00)=15` → **15** |
| 3 | Canhão Leve (12) | Popa ×1,50 | Não | 0 | 0 | `piso(18,00)=18` → **18** |
| 4 | Canhão Leve (12) | Lateral ×1,25 | Sim ×1,25 | 0 | 0 | `piso(18,75)=18` → **18** |
| 5 | Canhão Leve (12) | Popa ×1,50 | Sim ×1,25 | 0 | 0 | `piso(22,50)=22` → **22** |
| 6 | Canhão Leve (12) | Lateral ×1,25 | Não | Sim | 2 | `15 − 3 − 8` → **4** |
| 7 | Canhão Leve (12) | Lateral ×1,25 | Não | Sim | 1 | `15 − 3 − 4` → **8** |
| 8 | Canhão Leve (12) | Frontal ×1,00 | Não | Sim | 3 | `12 − 3 − 12 = −3` → **0** (3 cargas consumidas) |
| 9 | Morteiro (18) | qualquer (forçado ×1,00) | Não | 0 | 0 | **18** (mesmo atacando pela popa) |
| 10 | Morteiro (18) | qualquer (×1,00) | Sim ×1,25 | 0 | 0 | `piso(22,50)=22` → **22** |
| 11 | Morteiro (18) | qualquer | Sim ×1,25 | Sim | 2 | `22 − 3 − 8` → **11** |
| 12 | Canhão Leve (12) | Frontal ×1,00 | Não | 0 | 1 | `12 − 4` → **8** (1 carga consumida) |

### A.2 Dano — Fase 2 (fórmula completa `máx(0, piso(base×ângulo×pólvora×enseada) − armadura − defesa − 4×brace)`)

| # | Cenário | Resultado esperado |
| :-: | :--- | :--- |
| 13 | **Exemplo do GDD:** Canhão Longo (24) lateral ×1,25 contra Fragata com Blindagem (+4) e Evasão (+3): `piso(30)=30 − 4 − 3` | **23** |
| 14 | Mesmo caso com 2 cargas de Brace: `23 − 8` | **15** |
| 15 | Canhão Longo (24) popa ×1,50 + Pólvora ×1,25 contra alvo em enseada ×0,75 com Blindagem (+4): `piso(24×1,5×1,25×0,75)=piso(33,75)=33 − 4` | **29** |
| 16 | Morteiro (18) com Pólvora contra alvo em enseada com Blindagem: `piso(18×1,25×0,75)=piso(16,875)=16`, Armadura ignorada | **16** |
| 17 | Morteiro (18) com Pólvora ×1,25 contra alvo com Blindagem (+4), Evasão (+3) e 1 carga de Brace: `piso(22,50)=22`; Armadura ignorada → `22 − 3 − 4` | **15** |
| 18 | Tiro de Corrente (6) lateral ×1,25 = `piso(7,5)=7` contra Blindagem: `7 − 4 = 3` → **3** e aplica Sobrecarga | **3** |
| 19 | Caronada (22) frontal `22` contra Blindagem: `22 − 4` → **18** e empurra 1 célula | **18** |
| 20 | Fogo de piche (8) em navio com Evasão (+3) e 1 carga de Brace, com Blindagem: `8 − 3 − 4` → **1** (Armadura não se aplica) | **1** |

### A.3 Movimento, PA, terreno e relógio

| # | Cenário | Resultado esperado |
| :-: | :--- | :--- |
| 21 | Tabuleiro: Escuna base 4 / Velame 6 → 4 setores; após 2 danos de Velame (4) → 4; após 3 danos (3) → 3; Velame 0 → não move | conforme fórmula |
| 22 | Tabuleiro: Galeão base 2 / Velame 4 → 2; Caravela com Velas de Corrida base 3+1 / Velame 6 → 4 | conforme fórmula |
| 23 | Arena: Escuna 6 PA / Velame 6 → total 6, mov máx 6; Fragata 6 PA / Velame 5 → total 6, mov máx 5; Caravela 5/6 → 5/5; Galeão 4/4 → 4/4 | conforme D5 |
| 24 | Arena: Escuna com Náufrago no 1º turno → total **7**, mov máx **6**; Tiro de Corrente (Sobrecarga −2) → total 6, mov máx **4** | conforme D5 |
| 25 | Recife: entrar custa 2 de Movimento/PA e causa 1 de dano ao Velame (tabuleiro e arena) | — |
| 26 | Vento: navio que percorre ≥1 setor no sentido do vento ganha +1 setor neste turno (respeitando Velame); sem passo a favor, sem bônus | — |
| 27 | Tempestade: r8 → anel 0; r9 → 0–1; r10 → 0–2; r11 → 0–3; r12 → todo o tabuleiro; dano 10 ignora Armadura, Defesa e Brace ao terminar ativação | — |
| 28 | Neblina: visão tática 1 setor; na arena, alcance máximo 4 de qualquer arma (Morteiro 8 → 4) | — |
| 29 | Missões: 2 iniciais; máx. 3; +1 por rodada se <3 e houver setor válido (navegável, livre, fora da Tempestade, ≥3 setores de qualquer navio, **≠ Farol**); novo bônus do mesmo tipo substitui; combate consumido ao fim da próxima arena do navio; **Posto de Vigia** dura 2 rodadas completas a partir da rodada seguinte | — |
| 30 | Fogo: 8 de dano, 1×/rodada/navio, 2 rodadas (ignição + seguinte), aliados atingidos, Armadura ignorada, Defesa/Brace aplicados | — |

### A.4 Farol do Arquipélago, Leitura Tática e Reparo de Emergência (GDD v1.2 §§I/J/K — Fases 1–2)

| # | Cenário | Resultado esperado |
| :-: | :--- | :--- |
| 31 | Início de rodada R (após spawn de missões); P1 tem navio no Farol `(4,4)`, P2 não; setor sem Tempestade → `LighthouseRules.evaluateRoundStart` | `{controller: P1, contested: false}`; só P1 recebe `Vigia do Farol`; evento `LighthouseControlChanged`; P1 vê posição e movimentos de todos os inimigos (inclusive >3 setores e em neblina); P2 mantém visão normal |
| 32 | Início de R+1; P2 também tem navio no Farol (ambos) | `{controller: null, contested: true}`; ninguém recebe; só visão normal (3; 1 em neblina); efeito anterior de P1 não persiste |
| 33 | P1 sozinho no Farol no início de R; durante R todos os navios de P1 saem (ou afundam) e não voltam até R+1 | Vigia do Farol continua valendo durante R (retrato do início); em R+1 ninguém recebe |
| 34 | P1 sozinho no Farol em R e R+1 e também coletou **Posto de Vigia** em R-1 | Em R, P1 vê tudo (união das fontes); em R+1, Vigia renova e Posto de Vigia segue sua contagem própria; efeitos não se somam nem se anulam |
| 35 | Farol não é missão: `MissionRules.spawn` com 3 missões ativas e nenhuma vaga; setor `(4,4)` | Farol nunca surge como carta, não ocupa contagem, não é descartado por Tempestade, não é consumido por arena e o setor `(4,4)` não recebe spawn; `lighthouse.isMissionCard == false` |
| 36 | **Prévia de Engajamento:** atacante P1 sozinho; P1 tem navio a 2 setores e outro a 3; P2 tem navio visível a 1 setor e outro a 3 (visão normal) | Prévia retorna P1 com 2 navios (atacante + o de 2 setores) e P2 com 1 navio (o de 1 setor), `contactSector` = setor do atacante, distância 0/2/1 por candidato; confirmar gera arena exatamente com esses 3 navios; cancelar mantém `StateHash` |
| 37 | **Mapa de Ameaça (v1.2):** na Arena, inimigo visível que **ainda não ativou** na rodada, 6 PA, Canhão Leve (2 PA, alcance 5) e Morteiro (3 PA, alcance 8), sem previsão de movimento | Células de tiro direto = distância ≤5 com LoS válida a partir da **posição atual** (sem simular movimento); 3×3 do Morteiro na união das áreas a ≤8; PA previsto = 6 (Sobrecarga não reduz); inimigo que **já ativou** não contribui; inimigo oculto não contribui; fogo ativo/poças marcados; em Neblina Densa alcance efetivo ≤4; sem movimento/rota |
| 38 | **Mesa Aberta:** Fragata inimiga visível com Canhão Leve/Morteiro (Canhão Leve já disparado), Evasão usada neste turno, 2 cargas de Brace, Pólvora carregada, Reparo 0/1 nesta arena e Posto de Vigia/Vigia do Farol ativo | Painel mostra todos os campos do §I.3 idênticos ao `MatchState` (Casco/Velame, PA, armas usadas/disponíveis, usos restantes, bônus, estados e duração, efeitos globais); nenhuma escrita em `MatchState`; no Tabuleiro somente se visível |
| 39 | **Reparo (§K):** Escuna usa Reparo em arena 1 (Casco cai a 5, usa 2 PA → +15, limitado ao máximo) e tenta de novo na mesma arena; depois entra em nova arena; passa rodadas no tabuleiro/coleta Posto de Vigia/controla Farol | 1º uso OK (AC-K1); 2º uso na mesma arena → `CommandRejected` (AC-K1); em nova arena volta a 1 uso, sem acumular 2 (AC-K2); tabuleiro/Posto de Vigia/Farol não devolvem uso (AC-K3); custo 5 pts/2 PA/15 e Mesa Aberta “0/1 ou 1/1 nesta arena” (AC-K4); afundado não retorna nem recupera uso (AC-K5) |
| 40 | **Farol sob Tempestade:** na verificação do início da rodada, o setor `(4,4)` está em Tempestade; havia controlador anterior | Ninguém recebe Vigia do Farol; efeito anterior termina; o setor continua aplicando 10 de dano a quem termina ativação ali (AC-J8); se `lighthouse.enabled=false`, nenhuma regra do Farol roda e o setor usa o terreno normal |
| 41 | **Mapa de Ameaça em Neblina Densa:** inimigo visível com Canhão Longo (alcance 8) e Morteiro (8), arena com `fogDense=true`; haveria inimigo oculto fora da visão | Alcance efetivo ≤4 para qualquer arma; LoS do Canhão Longo bloqueada por fumaça e ilha; Morteiro cobre 3×3 a ≤4; inimigo oculto não marca nada; filtro por inimigo/“Todos”; estado vazio exibe “nenhuma ameaça pendente nesta rodada” |

> Estes vetores são a fonte de `corsarios-testing/fixtures/*` e dos cenários correspondentes. Se uma decisão D1–D22 mudar, o vetor e `DECISOES_TECNICAS.md` mudam juntos, com aprovação do Game Designer. Os vetores 31–41 operacionalizam o GDD v1.2 §§I/J/K e os critérios AC-I1..I10, AC-J1..J10, AC-K1..K5.

---

*Fim do ROADMAP TÉCNICO v2. Artefatos irmãos: `ORDEM_SERVICO_FASE1_v2.md` (bloco de disparo da Fase 1). Originais v1.1 preservados.*
