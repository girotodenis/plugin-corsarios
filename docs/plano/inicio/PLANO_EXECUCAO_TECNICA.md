# [ROADMAP TÉCNICO] Corsários vs Bucaneiros

**Versão:** 1.1
**Autoria:** Coordenador Técnico (Tech Lead)
**Fontes:** `GDD.md` (v1.1 Completo; v1.2 em produção incorpora as ideias aprovadas), `Guia_de_Arte.md` (**v1.2 arte**, atualizado em 31/12/2026 com as Ideias 3 e 5), `BRIEFING_FONTE.md` — pastas `Shared/Producao/CorsariosVsBucaneiros/`. Também `IDEIAS_ENRIQUECIMENTO_GAMEPLAY.md` (Documentos), **Ideias 3 e 5 aprovadas pelo usuário**.
**Escopo do MVP:** PC, 1 bioma (Arquipélago do Farol) com 3 layouts, 4 cascos, 5 armas, 6 equipamentos/habilidades, 4 missões, telas Menu/Montagem/Tabuleiro/Arena/Resultado, modo Duelo 1v1 vs Bot (hotseat local aproveitado como ferramenta de teste e, se barato, como modo extra), **+ Pacote Leitura Tática (Mapa de Ameaça, Mesa Aberta, Prévia de Engajamento) e Farol do Arquipélago com o efeito Vigia do Farol** — ver Registro de Revisão.
**Companheiro:** `ORDEM_SERVICO_FASE1.md` — bloco pronto para enviar ao Programador e ao Artista.

> **Registro de Revisão — v1.1 (escopo aprovado pelo usuário):**
> - **Incluída a Ideia 3 — Pacote Leitura Tática** (decisão pura de interface, sem regra nova de combate): **Prévia de Engajamento** (Fase 1, greybox), **Mesa Aberta** (subconjunto F1; completo na Fase 2) e **Mapa de Ameaça** (Fase 2), com acabamento final na Fase 3.
> - **Incluída a Ideia 5 — Farol do Arquipélago** (regra de tabuleiro, setor fixo por mapa, **não** é carta de missão; efeito **Vigia do Farol**): dados do layout reservados na Fase 1, regra + bot + HUD na Fase 2, arte na Fase 3, tuning/QA na Fase 4. A missão mantém o nome **"Posto de Vigia / Farol"** (como no `Guia_de_Arte.md` v1.2 arte) e o marco do mapa chama-se **"Farol do Arquipélago"**; os dois convivem sem colisão de regra (a missão é carta temporária; o Farol é estrutura fixa do setor) e **nunca usam o mesmo sprite/ícone** — o marco é torre permanente com lanterna/haste; o marcador de missão é sinalizador pequeno e flutuante com ícone de olho que some ao ser coletado. Se o GDD v1.2 mudar o nome da missão, é ajuste de texto em `game_config.json`.
> - **Demais ideias do relatório do Pesquisador seguem NÃO aprovadas** (backlog pós-MVP, fora do caminho crítico).
> - **Guia de Arte v1.2 (arte) conferido:** paleta nova — Mapa de Ameaça em violeta `#C879E8` (5,21:1 sobre `#0E2A3A`) com padrões por tipo (hachura = tiro direto, pontilhado = 3×3 do Morteiro, halo âmbar + chama = piche/fogo) e prioridade da prévia da ação ativa; Farol do Arquipélago em 5 estados (neutro, Corsários, Bucaneiros, disputado, apagado/Tempestade) e selo "Vigia do Farol" em `#F6E2A0` sobre `#0E2A3A`; marco separado do marcador da missão "Posto de Vigia / Farol". O Guia classifica o **marco base** do Farol como MVP e o polimento dos 5 estados completos como pós-MVP — o MVP entrega o marco e os estados necessários para ler controlador/contestado/vazio + feixe; o restante fica como polimento opcional.
> - Detalhes finais das duas ideias serão conferidos contra `GDD_v1.2_Completo.md` quando publicado; onde houver divergência, vale a versão mais nova do GDD (as decisões D19–D21 são propostas técnicas).

> **Convenção:** tudo marcado **[PROPOSTA TÉCNICA]** é operacionalização de engenharia de um ponto que o GDD descreve sem nível de implementação. Deve ser validado com Game Designer/Produtor e registrado em `DECISOES_TECNICAS.md`. Nenhuma proposta altera custos, PA, slots, fórmulas ou listas da fonte (briefing). Valores marcados como proposta no GDD (Casco, Velame, dano, alcance, Tempestade etc.) ficam **somente** em configuração, nunca em arte ou código.

---

## 1. Arquitetura Base & Padrões

### 1.1 Engine e stack sugeridos

| Item | Escolha | Justificativa |
| :--- | :--- | :--- |
| Engine | **Godot 4.4+** (2D isométrico) | Gratuita e open-source, sem royalties; `TileMapLayer`, `AStarGrid2D`, Y-sort e exportação Windows/Linux atendem ao alvo PC. Iteração rápida para time indie pequeno. Alternativa aceitável: Unity 6 se o time já dominar C#. |
| Linguagem | **GDScript 2.0 com tipagem estática** | Velocidade de produção; o núcleo de regras é pequeno, puro e testável sem janela. |
| Alvos de build | Windows 10/11 x86_64 (primário) e Linux x86_64 (QA/desenvolvimento) | GDD §A.1: PC, mouse + teclado, 16:9 e 16:10. Sem mobile/console no MVP. |
| Testes | **GUT** headless | Regras puras validadas sem abrir o jogo; roda em script de build. |
| Dados | **JSON** versionado (`res://data/config/game_config.json` + `res://data/maps/layout_*.json`) | GDD §7.2 exige tabela única de tuning fora do código; JSON é diffável e revisável pelo Game Designer. |
| Versionamento | Git; `main` sempre compilável; branches curtas; tags `v0.Fase.Patch` | Builds rastreáveis por fase. |

### 1.2 Princípios arquiteturais obrigatórios

1. **Núcleo determinístico puro (Model/View).** Todas as regras vivem em `res://core/` como classes `RefCounted` (sem nós, sem `Input`, sem `await`, sem `Time`). A apresentação (`res://game/`, `res://ui/`) só lê estado e reage a eventos. Consequência: testes headless, replay por seed, bot pela mesma porta do humano e caminho aberto para o online pós-MVP.
2. **Comando → Evento.** Nenhum sistema altera o estado diretamente. Todo avanço passa por `ActionResolver.resolve(state, command) -> Array[GameEvent]`. A UI e o Bot são clientes do mesmo contrato `IInputSource.next_command(state) -> Command`; o Bot **não** recebe estado oculto nem atalhos.
3. **Dados dirigidos por configuração.** `ConfigDB` carrega e valida `game_config.json` na inicialização (schema + regras de integridade). Custos, PA, slots, dano, alcance, bônus, duração, tamanhos de grade, regra da Tempestade e textos de ajuda saem da mesma fonte. Proibido número de regra hard-coded.
4. **Aleatoriedade controlada.** Toda aleatoriedade passa por `RngService` (seed mestra + streams nomeadas: `board_init`, `mission_spawn`). A seed fica em `MatchState` e no log/hash da partida.
5. **Fonte única da verdade.** `MatchState` é o agregado raiz serializável (`to_dict()`/`from_dict()`), com `StateHash` canônico para testes de determinismo.
6. **Sem código de regra em UI.** Tooltips, pré-visualização de dano/alcance/LoS e textos de motivo de ação inválida chamam os mesmos `core/rules/*` e leem `game_config.json`. A pré-visualização nunca pode divergir do resultado (critério de aceite do GDD §C.3).
7. **Teste primeiro nas regras.** Cada fórmula/regra tem testes vetoriais tabelados (Anexo A) e, a partir da Fase 2, cenários de regressão de partida.

### 1.3 Estrutura de pastas (res://)

```text
res://
├── autoload/                 # serviços globais (singletons)
│   ├── app.gd  config_db.gd  event_bus.gd  rng_service.gd
│   └── scene_router.gd  save_service.gd  audio_manager.gd  settings_service.gd
├── core/                     # SIMULAÇÃO PURA (sem nós)
│   ├── model/                # match_state.gd, ship_state.gd, board_state.gd, arena_state.gd,
│   │                         # mission_state.gd, fire_pool_state.gd, smoke_cloud_state.gd
│   ├── actions/              # comandos (move_ship.gd, fire_weapon.gd, use_skill.gd, ...)
│   ├── events/               # game_event.gd (tipo + payload + seq)
│   ├── rules/                # damages, LoS, alcance, ângulo, movimento, missões, tempestade, fogo...
│   ├── flow/                 # action_resolver.gd, match_flow.gd, turn_scheduler.gd, state_hash.gd
│   └── replay/               # replay_log.gd (seed + lista de comandos)
├── data/
│   ├── config/game_config.json      # FONTE ÚNICA de tuning (todas as tabelas)
│   ├── maps/layout_01.json .. layout_03.json
│   └── localization/pt_BR.csv
├── ai/                       # bot heurístico (Fase 2)
│   ├── bot_controller.gd  bot_fleet_builder.gd  board_heuristic.gd  arena_heuristic.gd
├── game/                     # APRESENTAÇÃO (nós Godot)
│   ├── match_controller.gd           # costura estado ↔ comandos ↔ views
│   ├── input/                # input_source.gd, human_input_source.gd, bot_input_source.gd, replay_input_source.gd
│   ├── board/                # board_view.gd, sector_view.gd, board_camera.gd, board_input.gd
│   ├── arena/                # arena_view.gd, cell_view.gd, arena_camera.gd, arena_input.gd,
│   │                         # placement_controller.gd, target_preview.gd
│   ├── units/                # ship_view.gd, ship_visual_state.gd, ship_animator.gd
│   ├── systems/              # iso_math.gd, occlusion_fader.gd, vfx_pool.gd, audio_bus.gd
│   └── scenes/               # main.tscn, menu/, fleet_builder/, board/, arena/, result/
├── ui/
│   ├── screens/              # main_menu.gd, fleet_builder.gd, board_hud.gd, arena_hud.gd, result_screen.gd,
│   │                         # pause_menu.gd, options_screen.gd
│   ├── widgets/              # ship_card.gd, weapon_card.gd, ap_pips.gd, hull_sail_bars.gd, budget_bar.gd,
│   │                         # mission_card.gd, tooltip.gd, turn_banner.gd, confirm_dialog.gd
│   └── theme/                # game_theme.tres (tokens do Guia de Arte §2/§7)
├── assets/                   # espelha o Guia de Arte §11
│   ├── ships/{escuna,caravela,fragata,galeao}/{corsario,bucaneiro}/
│   ├── tiles/, icons/, vfx/, ui/, audio/, keyart/
│   └── atlas/                # *.png + *.json (frames/anchor)
└── tests/
    ├── unit/                 # regras (GUT)
    ├── scenario/             # partidas roteirizadas headless (seed + comandos → hash/resultado)
    └── fixtures/             # frotas válidas, mapas de teste, vetores de dano
```

### 1.4 Serviços globais (autoloads)

| Autoload | Papel | Entrada → Saída |
| :--- | :--- | :--- |
| `App` | Bootstrap, versão, flags de debug, seed de CLI | args → estado de inicialização |
| `ConfigDB` | Carrega e valida `game_config.json` e mapas; acesso tipado | `get_ship(id)`, `get_weapon(id)`, `get_skill(id)`, `get_mission(id)`, `get_terrain(id)`, `get_map(id)` → dicionário imutável; erro bloqueante se schema inválido |
| `EventBus` | Sinais Godot de apresentação (desacopla UI, VFX, áudio) | `command_applied(events)`, `phase_changed`, `turn_changed`, `ship_moved`, `weapon_fired`, `damage_applied`, `ship_sunk`, `mission_spawned`, `mission_collected`, `engagement_declared`, `arena_started`, `arena_ended`, `match_ended` → ouvintes |
| `RngService` | RNG determinístico por stream | `next_int(stream)`, `shuffle(stream, arr)`; re-semeado a cada `MatchState` |
| `SceneRouter` | Troca de telas com fade e transição de fase | `goto(screen_id, payload)` |
| `SaveService` | `user://settings.cfg` (áudio, vídeo, acessibilidade, controles) e snapshot opcional de partida (Fase 2) | `save_settings(dict)`, `load_settings()`, `save_match(MatchState)`, `load_match()` |
| `SettingsService` | Estado vivo das opções (escala UI, efeitos reduzidos, volume) | sinais `settings_changed` |
| `AudioManager` | Barramentos Master/Música/SFX/Ambiente e pools | `play_sfx(id, position)`, `play_music(id)` |
| `DebugConsole` | Somente build debug: overlay de estado, seed, avanço de fase | comandos de console |

### 1.5 Sistemas centrais — classes, entradas e saídas

**Núcleo (`res://core/`)**

| Sistema / classe | Entrada | Saída / efeito | Observações |
| :--- | :--- | :--- | :--- |
| `MatchState` | seed, mapId, frotas validadas | agregado raiz: `phase`, `round`, `initiative_player`, `board`, `arena` (ou null), `fleets`, `missions`, `winner`, `stats` | `to_dict`/`from_dict`; `StateHash` canônico |
| `FleetValidator.validate(fleetDto, config)` | lista de navios (casco, armas[], skills[]) | `{ok, errors[], totalCost, perShip[]}` | 1–5 navios; total ≤ 100; ≥1 arma por navio; armas ≤ slots; skills ≤ slots; armas repetidas permitidas; skills sem duplicata no mesmo navio; slot vazio permitido |
| `ActionResolver.resolve(state, cmd)` | `MatchState` + `Command` | `{events[], stateChanged}`; comando inválido → `CommandRejected{reasonCode}` sem mutar estado | **Única** porta de mutação; usado por humano, bot, replay e testes |
| `MatchFlow` | estado + eventos | transições de `MatchPhase` | `FLEET_BUILD → BOARD_SETUP → BOARD_TURN → ARENA_DEPLOY → ARENA_TURNS → ARENA_HARVEST → BOARD_TURN … → RESULT` |
| `TurnScheduler` | estado | próxima ativação/turno (ordem, quem age, quem já ativou) | Tabuleiro: alterna turnos completos; Arena: atacante primeiro |
| `BoardMovementRules` | navio, `BoardState`, mapa, vetor de vento | `reachableSectors`, `pathCost`, eventos de recife | Fórmula do GDD §4.1; exploração por orçamento de passos (ver 1.9) |
| `ArenaMovementRules` | navio, `ArenaState` | `paTotal`, `paMoveMax`, `freeRotationUsed`, células alcançáveis | `PA_turno = PA_Base + bônus`; `PA_move_max = min(PA_Base, máx(0, Velame − Sobrecarga))`; giro 90° grátis no início, cada 90° extra = 1 PA; recife = 2 PA de movimento + 1 Velame |
| `RangeRules` | arena, arma, origem | células-alvo válidas (Chebyshev; teto 4 em neblina) | Morteiro escolhe célula-alvo (não exige LoS) |
| `LineOfSight` | arena, origem, destino, tipo de arma | `{visible, blockedBy, blockingCells}` | Ilhas bloqueiam tiros diretos; fumaça bloqueia só Canhão Longo; Morteiro ignora |
| `AngleRules.classify(origem, alvo)` | célula do atacante, célula e proa do alvo | `FRONTAL (×1.0) / LATERAL (×1.25) / POPA (×1.50)` | Morteiro força `1.0`; regra discreta em 1.9 |
| `DamageCalculator.compute(req, config)` | `danoBase, arma, ângulo, pólvora, enseada, armadura, defesa, cargasBrace` | `{danoFinal, breakdown{...}, braceConsumido}` | Ordem GDD §5.4: `máx(0, piso(base×ângulo×bônus×enseada) − armadura − defesa − 4×brace)` |
| `StatusRules` | estado do navio | aplica/expira Brace, Evasão, Sobrecarga, bônus de missão | Momentos de reset/expiração do GDD §5.2/§6 |
| `WeaponRules` | comando de tiro + estado | eventos `WeaponFired`, `DamageApplied`, `ShipSunk` | Diretas: 1 alvo; Morteiro: 3×3 com aliados; empurrão da Caronada; Sobrecarga do Tiro de Corrente |
| `SkillRules` | comando de skill + estado | eventos de efeito (reparo, evasão, fumaça, poça, passivos) | Limites: Reparo 1/batalha; Evasão 1/turno; poça 1 ativa por navio [PROPOSTA TÉCNICA] |
| `LineOfSight` / `FireRules` (piche) | ataque de Morteiro, poças | poças acesas, área 3×3 em chamas por 2 rodadas, dano 8 no início do turno do controlador | Aliados atingidos; 1×/rodada por navio mesmo com sobreposição; Armadura não se aplica; Defesa e Brace sim |
| `SmokeRules` | criação/expiração de fumaça | nuvem 3×3, 2 turnos, só bloqueia Canhão Longo | Não reduz dano |
| `EngagementRules` | `BoardState` + navio ativo | `canDeclare`, `participants[≤2 setores]` | Inclui os dois lados; raio Chebyshev |
| `MissionRules` | `BoardState`, `RngService` | `spawn` (2 iniciais, máx. 3, +1/rodada), `collect`, `applyBonus`, `expire` | Setor navegável, livre, fora da Tempestade, ≥3 setores de qualquer navio; sem setor válido → não surge. Missão de informação: **Posto de Vigia / Farol** (carta temporária; distinta do marco fixo do Farol do Arquipélago) |
| `LighthouseRules` (Ideia 5, F2) | `BoardState` (`lighthouseSector`, posições dos navios) | `evaluateRoundStart(board) -> {controller\|null, contested, sector}` + evento `LighthouseControlChanged` | Setor fixo do **Farol do Arquipélago** (não é missão). No início da rodada, se **só um** jogador tiver ≥1 navio no setor, ele recebe **Vigia do Farol** até o início da próxima rodada; com os dois lados ou nenhum, ninguém recebe. Ver D19 |
| `StormRules` | rodada, `BoardState` | setores em Tempestade, descarte de missões, dano 10 ao fim da ativação | Rodada 8 = anel 0; avança 1 anel/rodada; rodada 12 = todo o mapa |
| `VisibilityRules` | `BoardState`, jogador ativo | conjunto de inimigos visíveis + fontes de revelação ativas | Base 3 setores (1 em neblina); revelação total por **Posto de Vigia / Farol** (missão, 2 rodadas) ou **Vigia do Farol** (controle do Farol); ver D7/D19 |
| `VictoryChecker.evaluate(state)` | `MatchState` | `{result: VICTORY/DEFEAT/DRAW/NONE, reason}` | Frota inimiga = 0; 0×0 no mesmo evento = empate |
| `StateHash.of(state)` | `MatchState` | string canônica | Usado em testes de determinismo/replay |

**Apresentação (`res://game/`, `res://ui/`)**

| Sistema / classe | Entrada | Saída / efeito |
| :--- | :--- | :--- |
| `MatchController` | `MatchState` inicial + `IInputSource` ativo | loop: pede comando → `ActionResolver.resolve` → `EventBus.command_applied(events)` → views atualizam |
| `IInputSource` (interface) | `state` | `Command` (ou `null` enquanto aguarda) |
| `HumanInputSource` | input mouse/teclado do jogador ativo | comandos de seleção, movimento, rotação, arma/skill, alvo, encerrar ativação/turno |
| `BotInputSource` (F2) | `state` filtrado pela visão do bot | mesma `Command` API; `BotController` delega a `BoardHeuristic` / `ArenaHeuristic` |
| `BoardView` / `BoardHUD` | `BoardState` + eventos | grade 9×9 isométrica, navios visíveis, marcadores de missão, anéis da Tempestade, HUD da frota, rodada, vigia |
| `ArenaView` / `ArenaHUD` | `ArenaState` + eventos | grade 12×12, implantação, unidades, efeitos, cartas de arma/skill, pips de PA, barras casco/velame, selos |
| `TargetPreview` | ação pendente + `state` | alcance (verde), LoS (creme/coral), área 3×3 (âmbar), arco de ângulo, custo em PA, dano estimado — via `core/rules` |
| `PlacementController` | `ArenaState.phase == DEPLOY` | escolha de borda pelo defensor, 3 fileiras, proa em 8 direções, alternância defensor→atacante |
| `ShipView` / `ShipAnimator` | `ShipState` + eventos | sprite isométrico na direção da proa; animações idle/navegar/girar/disparar/dano/Brace/afundar; dano visual de casco e velame |
| `IsoMath` / `IsoPicker` | tela ↔ grade (128×64, âncora no centro) | célula/setor sob o cursor |
| `CameraRig` | alvo do jogador | pan WASD/setas/arrastar; zoom na roda; `Home` recentraliza |
| `OcclusionFader` | câmera + navio selecionado | fade de ilhas entre câmera e unidade |
| `FleetBuilderScreen` | `ConfigDB` + `FleetValidator` | montagem 1–5 navios, orçamento 100, slots, `Pronto` habilitado só para frota válida |
| `ResultScreen` | `MatchState.winner` + `stats` | vitória/derrota/empate, motivo, resumo, revanche/menu |
| **`EngagementPreview`** (Ideia 3, F1) | `state`, navio atacante candidato (`EngagementRules.preview`) | antes de confirmar: destaca todos os navios dos dois lados a ≤2 setores do atacante que serão puxados, com contador ("você leva 2 · inimigo leva 1"), destaque diferente para o atacante e o setor de contato (origem da arena). Somente leitura; não altera estado |
| **`ShipStatePanel`** — Mesa Aberta (Ideia 3; F1 subconjunto / F2 completo) | `state`, `shipId` (aliado ou inimigo), clique ou hover | painel compacto só com informação pública: armas já disparadas, skills usadas e usos restantes, bônus de missão carregados, Armadura/Evasão/Sobrecarga ativas e duração; no F1: armas disparadas, Evasão, cargas de Brace, bônus de Pólvora, Casco/Velame/proa |
| **`ThreatMapOverlay`** (Ideia 3, F2) | `state`, aliado selecionado, dados de `ThreatRules` | camada opcional e desligável: para cada inimigo **visível**, células que podem ser alvo de tiro direto na próxima ativação dele (PA, armas instaladas, alcance, LoS, Sobrecarga, neblina), área 3×3 do Morteiro e zonas de piche/fogo existentes; desenhada acima do terreno e abaixo dos navios; nunca mostra inimigo oculto |

### 1.6 Contrato de comandos e eventos

| Comando (`Command.type`) | Fase | Payload | Eventos emitidos |
| :--- | :--- | :--- | :--- |
| `BUILD_FLEET` | FLEET_BUILD | `player, ships[]` | `FleetValidated` / `CommandRejected` |
| `PLACE_SHIP` | ARENA_DEPLOY | `shipId, edge, cell, proa` | `ShipPlaced`, `DeployPhaseChanged` |
| `MOVE_SHIP` | BOARD_TURN | `shipId, path[]` | `ShipMoved`, `SailDamaged` (recife), `MissionCollected` (se parar no setor), `StormDamage` (fim de ativação) |
| `ROTATE_SHIP` | ARENA_TURNS | `shipId, delta90(+1/-1)` | `ShipRotated`, `APSpent` |
| `FIRE_WEAPON` | ARENA_TURNS | `shipId, weaponSlot, targetCell` | `WeaponFired`, `DamageApplied` (1..9 alvos), `ShipSunk`, `PushesApplied`, `OverloadApplied`, `FireIgnited`, `SmokeBlocked` |
| `USE_SKILL` | ARENA_TURNS | `shipId, skillSlot, targetCell?` | `SkillUsed`, `HullRepaired`, `EvasionApplied`, `SmokeCreated`, `FirePoolCreated`, `APSpent` |
| `DECLARE_ENGAGEMENT` | BOARD_TURN | `shipId` | `EngagementDeclared`, `ArenaStarted`, `ArenaRosterBuilt` |
| `END_ACTIVATION` | BOARD_TURN / ARENA_TURNS | `shipId` | `ActivationEnded`, `BraceGained` (arena), `ActivationStarted` (próximo) |
| `END_TURN` | BOARD_TURN / ARENA_TURNS | `player` | `TurnEnded`, `TurnStarted`, `StormAdvanced` (tabuleiro) |
| `CONFIRM_RESULT` | RESULT | — | `MatchClosed` |

**Eventos de domínio** (`GameEvent { type, seq, payload }`): `FleetValidated`, `ShipPlaced`, `DeployPhaseChanged`, `ShipMoved`, `SailDamaged`, `MissionSpawned`, `MissionCollected`, `MissionDiscarded`, `EngagementDeclared`, `ArenaStarted`, `ArenaRosterBuilt`, `TurnStarted`, `TurnEnded`, `ActivationStarted`, `ActivationEnded`, `ShipRotated`, `APSpent`, `BraceGained`, `WeaponFired`, `DamageApplied`, `PushesApplied`, `OverloadApplied`, `SkillUsed`, `HullRepaired`, `EvasionApplied`, `SmokeCreated`, `SmokeExpired`, `FirePoolCreated`, `FireIgnited`, `FireExpired`, `ShipSunk`, `StormAdvanced`, `StormDamage`, `LighthouseControlChanged{round, controller|null, contested, sector}`, `RevealChanged{player, source, active}`, `ArenaEnded`, `ArenaHarvested`, `MatchEnded`, `CommandRejected`. (Prévia de Engajamento, Mesa Aberta e Mapa de Ameaça são **somente leitura**: não geram comando nem evento de domínio.) Cada evento carrega `payload` suficiente para UI/VFX/log (ex.: `DamageApplied{targetId, amount, breakdown, hpBefore, hpAfter, sourceId, isFire, cell}`).

### 1.7 Configuração — esquema resumido de `game_config.json`

```json
{
  "schemaVersion": "1.0",
  "gddVersion": "1.1",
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
    "reparo_emergencia":   { "name": "Reparo de Emergência", "cost": 5, "apCost": 2, "type": "ACTIVE", "heal": 15, "usesPerBattle": 1 },
    "manobra_evasao":      { "name": "Manobra de Evasão",   "cost": 4, "apCost": 1, "type": "ACTIVE", "defense": 3, "usesPerTurn": 1, "untilStartOfNextTurn": true },
    "cortina_fumaca":      { "name": "Cortina de Fumaça",   "cost": 5, "apCost": 2, "type": "ACTIVE", "range": 4, "aoe": 3, "durationTurns": 2, "blocksOnly": "canhao_longo" },
    "barris_piche":        { "name": "Barris de Piche",    "cost": 6, "apCost": 2, "type": "ACTIVE", "range": 3, "aoe": 3, "maxActivePerShip": 1 }
  },
  "missions": {
    "naufrago":  { "name": "Resgate de Náufrago", "type": "COMBAT", "apBonusFirstArenaTurn": 1, "doesNotRaiseMoveCap": true },
    "polvora":   { "name": "Caixa de Suprimentos de Pólvora", "type": "COMBAT", "weaponDamageFactor": 1.25 },
    "blindagem": { "name": "Restos de Blindagem Flutuantes", "type": "COMBAT", "defense": 4 },
    "posto_de_vigia_farol": { "name": "Posto de Vigia / Farol", "type": "INFO", "revealRounds": 2, "startsNextRound": true, "consumedInArena": false }
  },
  "lighthouse": { "effect": "vigia_farol", "evaluateAt": "start_of_round", "requiresSoleOccupant": true, "revealsAllEnemies": true, "revealsEnemyMovement": true, "overridesDistanceAndFog": true, "duration": "until_next_round_start", "isMissionCard": false },
  "terrain": {
    "open": {}, "island": { "blocksLoS": true, "impassable": true },
    "cove": { "longWeaponDamageFactor": 0.75 }, "reef": { "boardExtraMoveCost": 1, "arenaMoveCost": 2, "sailDamageOnEnter": 1 },
    "fog": { "boardVisionRadius": 1, "arenaMaxWeaponRange": 4 },
    "wind": { "boardBonusMove": 1 }, "storm": {}
  },
  "fire": { "damage": 8, "durationRounds": 2, "aoe": 3, "triggers": ["morteiro"], "maxOncePerRoundPerShip": true },
  "smoke": { "aoe": 3, "durationTurns": 2, "blocksOnly": "canhao_longo" }
}
```

> O exemplo acima já traz os valores do GDD v1.1 (propostas incluídas). É **contrato de forma**, não código. `ConfigDB.validate()` deve rejeitar: campo obrigatório ausente, tipo inválido, custo/PA/slot divergente de `BRIEFING_FONTE.md`, ou referência cruzada quebrada (ex.: `blocksOnly` inexistente).

**Mapa (`res://data/maps/layout_XX.json`)** — [PROPOSTA TÉCNICA] para honrar "a arena herda bioma e obstáculos do setor de contato":

```json
{
  "id": "layout_01", "name": "Arquipélago do Farol — Enseada do Sino",
  "board": { "width": 9, "height": 9, "wind": { "dx": 1, "dy": 0 },
             "sectors": ["open","open","island","..."],
             "sectorBlueprint": ["bp_01","bp_01","bp_03","..."],
             "lighthouseSector": { "x": 4, "y": 4 } },
  "arenaBlueprints": {
    "bp_01": { "fogDense": false, "cells": ["open","open","island","... 144 entradas ..."] }
  }
}
```

Cada layout traz 9×9 setores (terreno + blueprint da arena), **um setor fixo de Farol (`lighthouseSector`) por mapa** (Ideia 5 — campo já presente no `layout_01` da Fase 1, regra ativa a partir da F2) e 8–12 blueprints 12×12 autorais (distribuição de ilhas, recifes, enseadas, neblina) alinhados ao terreno do setor. Assim a herança é determinística, testável e não exige geração procedural. Blueprints podem ser reutilizados entre setores; a `arena` instanciada guarda `blueprintId` e `sourceSector` para auditoria. O setor do Farol reaproveita o módulo de arte do farol; **não** é uma carta de missão e não interfere em spawn/coleta de missões (apenas substitui o terreno do setor para efeito de LoS/terreno: o setor é navegável e o `arenaBlueprint` correspondente deve conter o farol em escala de arena) [D19].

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

Regras de transição relevantes: a arena resolve-se **imediatamente** e o turno de tabuleiro do atacante continua com os navios ainda não ativados; o turno do defensor não é pulado. A arena só termina com 0 navios de um lado (sem retirada). `RESULT` congela o estado; revanche cria `MatchState` novo com nova seed.

**Pipeline de início de rodada do tabuleiro [D19]** (ordem fixa em `TurnScheduler.start_of_round`): (1) se `round ≥ 8`, avança a Tempestade; (2) descarta missões em setores de Tempestade; (3) **avalia o controle do Farol do Arquipélago** e define/revoga `Vigia do Farol` para a rodada (evento `LighthouseControlChanged`); (4) avança/expira contadores das fontes de revelação (Posto de Vigia / Farol: 2 rodadas completas a partir da rodada seguinte à coleta; Vigia do Farol: vale até o próximo início de rodada); (5) se ativas < 3, tenta surgir 1 nova missão; (6) inicia o turno do primeiro jogador da rodada. O controle do Farol é um retrato do início da rodada: perder o setor durante a rodada não revoga o efeito antes do próximo início de rodada; mantê-lo sozinho renova o efeito automaticamente.

### 1.9 Regras operacionais consolidadas [PROPOSTA TÉCNICA — validar com Game Designer]

| # | Ponto | Operacionalização adotada | Onde fica |
| :-: | :--- | :--- | :--- |
| D1 | Limites do arco de ângulo em grade de 8 direções | `delta = wrap8(rumo(alvo→atacante) − proa_alvo)`; `|delta| ≤ 1` → FRONTAL; `2 ≤ |delta| ≤ 3` → LATERAL; `|delta| = 4` → POPA. Morteiro sempre FRONTAL (×1.0) | `AngleRules` |
| D2 | Linha de visão em grade | Segmento entre centros das células por supercover; qualquer célula atravessada (exceto origem e destino) que bloqueie LoS bloqueia o tiro; empate em quina = bloqueado | `LineOfSight` |
| D3 | Alcance | Distância de Chebyshev; neblina limita qualquer arma a 4 células; arma não pode atirar além do alcance nem sem PA | `RangeRules` |
| D4 | Giro na arena | No máximo 90° grátis por ativação (antes do primeiro giro pago); cada 90° adicional custa 1 PA do total; proa entre 8 direções | `ArenaMovementRules` |
| D5 | PA e movimento com bônus do Náufrago | `PA_turno = PA_Base + bônus` (só 1º turno da arena); `PA_movimento_máx = min(PA_Base, máx(0, Velame − Sobrecarga))` — o +1 PA do Náufrago não aumenta o teto de movimento (GDD §4.3/§5.2) | `ArenaMovementRules` |
| D6 | Movimento no tabuleiro com vento | Exploração por caminho: entrar em recife custa 2 (e −1 Velame); o bônus de +1 setor por vento a favor só se aplica se o caminho percorrido tiver ≥1 passo no sentido do vento; orçamento = `min(Movimento_base + Velas + vento, Velame_atual)`; `Velame 0` = não move | `BoardMovementRules` |
| D7 | Visão tática e neblina | Inimigo visível para o jogador ativo se houver **revelação ativa** (fonte: missão `Posto de Vigia / Farol` — 2 rodadas completas a partir da rodada seguinte à coleta — ou efeito `Vigia do Farol` — ver D19) **ou** existir navio aliado a ≤3 setores; se o setor do inimigo é `fog`, o limiar cai para ≤1. Revelação ativa ignora distância e neblina e mostra também os movimentos inimigos; fontes acumulam por união (basta uma ativa) e têm contadores independentes | `VisibilityRules` |
| D8 | Missões | Spawn inicial 2 (rodada 1); no início de cada rodada ≥2, se ativas <3, sorteia 1 tipo uniforme num setor navegável e livre, fora da Tempestade e a ≥3 setores (Chebyshev) de qualquer navio; sem candidato, não surge. Coleta: primeiro navio que **termina ativação** ali. Bônus por navio, máx. 1 por tipo; novo do mesmo tipo substitui. Bônus de combate ativos durante toda a próxima arena do navio e consumidos no fim dela (mesmo sem uso) | `MissionRules` |
| D9 | Fim de ativação no tabuleiro | Após mover, coleta opcional e declaração de engajamento, a ativação encerra: se o setor estiver em Tempestade, sofre 10 de dano ao Casco ignorando Armadura, Defesa e Brace; afundamento conta para a derrota | `StormRules` |
| D10 | Tempestade | Anel = `min(x, y, 8−x, 8−y)`; para rodada `r ≥ 8`, anéis `≤ r−8` são Tempestade (r8: anel 0; r9: 0–1; r10: 0–2; r11: 0–3; r12: todos) | `StormRules` |
| D11 | Engajamento | Declarável pelo navio ativo que termina o movimento a ≤1 setor de inimigo; participantes: todos os navios dos dois lados a ≤2 setores do atacante; ponto de contato = setor do atacante → `sectorBlueprint`; defensor escolhe a borda; atacante fica com a oposta; defensor posiciona primeiro e alternam-se colocações; cada navio em 3 fileiras da sua borda, célula livre, proa em 8 direções; atacante age primeiro | `EngagementRules`, `PlacementController` |
| D12 | Retorno da arena | Sobreviventes voltam aos setores de origem com Casco/Velame atuais; bônus de combate consumidos; Brace, Evasão, Sobrecarga e usos de Reparo expiram/resetam; Reparo volta a 1 uso ao entrar em nova arena | `MatchFlow`, `StatusRules` |
| D13 | Fogo de piche | Poça criada em célula livre a ≤3 células (não empilhável por navio: máx. 1 ativa por navio); acende quando um ataque de Morteiro inclui a célula dela ou adjacente na área 3×3; área acesa = célula + 8 adjacentes; queima na rodada da ignição e na seguinte; no início do turno de cada jogador cada navio na área sofre 8 de dano ao Casco (aliados inclusive), máx. 1×/rodada por navio; Armadura não se aplica, Defesa e Brace sim | `FireRules` |
| D14 | Cortina de Fumaça | Nuvem 3×3 em célula a ≤4 células (pode sobrepor unidade), dura 2 turnos completos; bloqueia LoS apenas do Canhão Longo | `SmokeRules` |
| D15 | Empurrão da Caronada | Alvo move 1 célula diretamente para longe do atirador se a célula estiver livre e dentro do tabuleiro/fora de ilha; bloqueado = não move; nunca empurra para fora da grade | `WeaponRules` |
| D16 | Alvo do Morteiro | Célula-alvo (não precisa conter navio) dentro do alcance; 3×3 resultante é recortada pelas bordas da grade; atinge todos os navios ali, inclusive aliados | `WeaponRules` |
| D17 | Fumaça/poça e LoS de tiro direto | Canhão Longo é bloqueado por ilha/rochedo e fumaça; Canhão Leve, Caronada e Tiro de Corrente são bloqueados só por ilha/rochedo; Morteiro ignora tudo | `LineOfSight` |
| D18 | Uso de armas/habilidades por ativação | Cada arma instalada dispara 1×/turno; skill ativa paga PA e respeita `usesPerTurn`/`usesPerBattle`; PA nunca é estocado entre turnos | `TurnScheduler`, `SkillRules` |
| D19 | **Farol do Arquipélago / Vigia do Farol** (Ideia 5) | Cada layout tem **um setor fixo de Farol** (`lighthouseSector`), escolhido em área central (fora do anel externo, para a Tempestade só alcançá-lo nas rodadas finais; posição central é [Proposta de Arte]); não é carta de missão e não conta como missão ativa. Apresentação (Guia v1.2 §7): HUD do Tabuleiro com dono/neutro/disputado + selo "Vigia do Farol · até o início da próxima rodada" (`#F6E2A0` sobre `#0E2A3A`); navio inimigo revelado recebe losango vazado + olho, distinto do anel coral; 5 estados visuais do marco (neutro, Corsários, Bucaneiros, disputado, apagado/Tempestade) lidos por bandeira/lanterna/anel, não só por cor; o **marco base** é MVP e o polimento dos 5 estados completos é pós-MVP. No **início da rodada** (etapa 3 do pipeline em 1.8): se exatamente um jogador tiver ≥1 navio no setor, esse jogador recebe `Vigia do Farol` até o início da próxima rodada; se ambos tiverem ou nenhum tiver, ninguém recebe (contestado/vazio). O efeito revela todas as embarcações inimigas e seus movimentos, independentemente de distância/neblina; a visão normal (3 setores; 1 em neblina) continua valendo para todos. É um retrato do início da rodada: sair/afundar durante a rodada não revoga antes do próximo início; manter-se sozinho renova | `LighthouseRules`, `VisibilityRules` |
| D20 | **Prévia de Engajamento** (Ideia 3) | Antes de confirmar, `EngagementRules.preview(state, attackerShipId) -> {participantsByPlayer, attackerShipId, contactSector, blueprintId}` usa exatamente a mesma regra de `participants` (raio ≤2 setores, ambos os lados, Chebyshev). A UI destaca os navios que serão puxados, o atacante e o setor de contato, com contagem por lado; para cada navio candidato do jogador ativo a prévia mostra o raio a partir dele. Confirmar → os participantes da arena são idênticos aos da prévia; cancelar não altera estado | `EngagementRules`, `EngagementPreview` |
| D21 | **Mapa de Ameaça e Mesa Aberta** (Ideia 3) | **Mapa de Ameaça** é overlay opcional (ligável/desligável por botão no topo da Arena, atalho de teclado e preferência persistente em Opções, inclusive em "Efeitos reduzidos"), calculado sob demanda para o **aliado selecionado** e apenas com informação pública: para cada inimigo **visível**, o conjunto de células que ele pode alvejar na próxima ativação = união, sobre cada célula que ele consegue alcançar gastando até `PA_movimento_máx` (teto `min(PA_Base, Velame − Sobrecarga)`, custo de terreno/recife), das células atacáveis pelas armas instaladas com o PA restante (alcance, LoS, neblina; Morteiro expande para 3×3), mais zonas de piche/fogo existentes como perigo. Inimigo oculto não contribui. Na arte/presentação (Guia de Arte v1.2 §7): camada própria acima da grade e abaixo dos navios, violeta `#C879E8` (nunca ciano/coral), hachura = tiro direto, pontilhado = 3×3 do Morteiro, halo âmbar + chama = piche/fogo, preenchimento 35–45%, no máximo 3 camadas por célula (selo "+N" se houver mais fontes), legenda recolhível com rótulo ≥16 px, tooltip de origem por célula e **recuo para 15–20% (ou ocultação) quando a prévia da própria ação está visível** — a prévia da ação tem prioridade. **Mesa Aberta** expõe somente estado público de qualquer navio (armas já disparadas, skills usadas e usos restantes, bônus carregados, Blindagem/Evasão/Sobrecarga ativas e duração, cargas de Brace), sem revelar nada que a regra esconda. Ambos são somente leitura e não geram comando/evento. Nomes: missão = `Posto de Vigia / Farol`; marco do mapa = `Farol do Arquipélago` | `ThreatRules`, `EngagementRules.preview`, `ShipStatePanel` |

> Itens D1, D3, D4, D7, D8, D10, D11, D13, D14, D15, D16 e D19–D21 são as maiores fontes de divergência de interpretação. Cada um deve virar **um teste vetorial** na Fase 1/2 e uma linha em `DECISOES_TECNICAS.md` assinada pelo Game Designer. D19–D21 derivam das Ideias 3 e 5 aprovadas (`IDEIAS_ENRIQUECIMENTO_GAMEPLAY.md`) e devem ser conferidos contra o GDD v1.2 e o Guia de Arte atualizado; o texto das ideias não detalha o pipeline de início de rodada nem a definição exata de "ameaça", que aqui ficam operacionalizados.

### 1.10 Testes, determinismo e replay

- **Unitários (GUT headless):** `FleetValidator`, `DamageCalculator`, `AngleRules`, `RangeRules`, `LineOfSight`, `BoardMovementRules`, `ArenaMovementRules`, `MissionRules`, `StormRules`, `EngagementRules`, `FireRules`, `SmokeRules`, `VictoryChecker`. Vetores no Anexo A.
- **Cenários headless:** `tests/scenario/*.json` = `{seed, mapId, frotas, comandos[]}` → executa pelo `ActionResolver` e compara `StateHash`/resultado. Serve de regressão de regras e de base para o replay.
- **Replay:** `ReplayLog {seed, mapId, comandos[]}`. Mesma seed + mesmos comandos = mesmo `StateHash`. Todo bug de regra reportado deve virar um cenário em `tests/scenario/regress_XXXX.json`.
- **Comandos de teste:** `godot --headless --path . -s res://tests/run_unit.gd` e exportação via script (`tools/build.sh`).

### 1.11 Convenções de código, build e versionamento

- Nomes de arquivos em `snake_case`; classes `PascalCase`; constantes `MAIÚSCULA`; sinais no passado (`command_applied`).
- Sem `await`, `Time`, `OS.get_ticks_msec`, `randi()` ou nós dentro de `res://core/`.
- IDs de configuração em `snake_case` sem acento (`canhao_leve`, `manobra_evasao`, `escuna`, `corsario`, `bucaneiro`).
- Versionamento de build: `v0.1.0` (Fase 1), `v0.2.0` (Fase 2), `v0.3.0` (Fase 3), `v1.0.0` (Fase 4). Tags no Git a cada entrega de fase.
- Branches curtas por tarefa (`feat/f1-damage-calculator`), merge em `main` só com build verde e testes passando.
- Exportações: `builds/windows/CorsariosVsBucaneiros.exe`, `builds/linux/CorsariosVsBucaneiros.x86_64`.

---

## 2. Mapa de Dependências (o que bloqueia o quê)

```mermaid
flowchart LR
  CFG[ConfigDB + game_config.json] --> VAL[FleetValidator]
  CFG --> DMG[DamageCalculator + Angle + Range + LoS]
  CFG --> MOV[Rules de movimento tabuleiro/arena]
  VAL --> BUILD[Tela Montagem]
  DMG --> PREV[TargetPreview / pré-visualização]
  MOV --> BOARD[Board core: tabuleiro, visão, missão, engajamento]
  BOARD --> ARENA[Arena core: implantação, turnos, armas, skills, fogo, fumaça]
  DMG --> ARENA
  ARENA --> RET[Colheita / Retorno / Fim]
  RET --> FLOW[MatchFlow + ActionResolver completos]
  BUILD --> FLOW
  BOARD --> FLOW
  FLOW --> CTRL[MatchController + input humano]
  CTRL --> UI[HUDs e telas]
  EV[Eventos de domínio] --> VFX[VFX / animações / áudio]
  CTRL --> EV
  FLOW --> BOT[Bot heurístico F2]
  UI --> ART[Integração de arte final F3]
  VFX --> ART
  ART --> POL[Polimento, QA, build F4]
```

| Dependência dura | Bloqueia | Fase |
| :--- | :--- | :---: |
| `game_config.json` validado + modelos de estado | todas as regras, UI, testes | 1 |
| `DamageCalculator`/`AngleRules`/`RangeRules`/`LineOfSight` | pré-visualização de tiro, armas da arena, heurística de arena do bot | 1 (base) / 2 (final) |
| `BoardMovementRules` + `EngagementRules` | arena (só existe via engajamento) | 1 |
| Núcleo da arena (PA, turnos, armas, Brace) | retorno, vitória, bot | 1 |
| `ActionResolver` + `MatchFlow` | `MatchController`, UI, bot, replay | 1 |
| `MatchController` + eventos de domínio | HUDs, VFX, animações e áudio | 1 (greybox) / 3 (final) |
| Layouts 01–03 + blueprints de arena | `layout_01` (F1); os demais (F2) | 1 / 2 |
| `EngagementRules.preview` (mesma regra de participantes) | `EngagementPreview` (prévia de engajamento) | 1 |
| `StatusRules` + contexto de ativação (armas/skills usadas, usos restantes) | `ShipStatePanel` — Mesa Aberta completa (subconjunto na F1) | 2 |
| Conjunto completo de armas/skills/status/terreno/LoS/alcance (F2-S2..S5) | `ThreatRules` + `ThreatMapOverlay` (Mapa de Ameaça) | 2 |
| `lighthouseSector` no layout + `LighthouseRules` + `VisibilityRules` (revelação) | Farol do Arquipélago: regra, HUD, heurística do bot (F2); arte/VFX final (F3) | 2 / 3 |
| `BotController` (mesma API de comando) | playtest vs bot e balanceamento com métricas G.2 | 2 |
| Sprites 8 direções + atlas/pivôs + estados visuais | `ShipView` final e VFX de estado | 3 |
| Tema/ícones/fontes + telas finais | aceite visual (Guia de Arte §13) | 3 |
| QA de regras (GDD §G.1) + performance | Release Candidate | 4 |

---

## 3. Fases de Desenvolvimento (Milestones)

> **DoD comum a toda fase:** build exportada (Windows + Linux) e aberta sem erro; testes unitários verdes; critérios de aceite demonstrados com evidência (passo a passo + log/gravação); 0 bugs S1/S2 abertos; `game_config.json` como única fonte de números; tag Git criada; documentação de entrega atualizada.

### Fase 1 — Protótipo Core (Vertical Slice Greybox) · build `v0.1.0`

**Objetivo da Fase.** Loop completo jogável de ponta a ponta em **hotseat local (2 jogadores no mesmo PC)** com regras representativas do núcleo: Montagem (100 pts, 1–5 navios, 4 cascos) → Tabuleiro (9×9, movimento, visão de 3 setores, 1 tipo de missão, engajamento com raio de 2 setores) → Arena (12×12, implantação, turnos, PA total × PA de movimento, giro, ângulo, LoS, Canhão Leve, Morteiro em arco 3×3 com fogo amigo, Brace, Manobra de Evasão) → Retorno (Casco e Velame persistem, afundados saem) → Fim (vitória/derrota/empate) → Resultado. Tudo em **greybox** (formas geométricas), sem arte final, sem bot, sem Tempestade e sem os demais conteúdos. A F1 já entrega a **Prévia de Engajamento** e a **Mesa Aberta (subconjunto F1)** — Ideia 3 aprovada, somente leitura, sem regra nova — e reserva o campo `lighthouseSector` no `layout_01` (Ideia 5, regra ativa a partir da F2).

**Escopo incluído (e somente ele).**
- 4 cascos (Escuna 12, Caravela 18, Fragata 26, Galeão 34; PA/Casco/Velame/Movimento/slots do GDD §3); facções apenas como rótulo de cor no greybox.
- 2 armas: **Canhão Leve** (direto, alcance 5, dano 12, 2 PA) e **Morteiro** (arco, alcance 8, dano 18, 3 PA, 3×3, ignora LoS/ângulo/Armadura).
- 1 skill ativa: **Manobra de Evasão** (4 pts, 1 PA, +3 Defesa até o início do próximo turno do navio, 1 uso/turno) + **Brace** (cada PA não gasto = 1 carga; −4 por carga; consome todas no próximo ataque recebido; expira no início da próxima ativação).
- 1 missão: **Caixa de Suprimentos de Pólvora** (+25% dano de arma na próxima arena do navio; consumida ao fim dessa arena), usando a regra completa de spawn/coleta/acúmulo.
- Tabuleiro: 1 layout (`layout_01`), mar aberto + ilhas/rochedos (bloqueiam LoS e tiros diretos; intransponíveis), visão tática de 3 setores, engajamento ≤1 setor / participantes ≤2 setores, herança de terreno por blueprint.
- Arena: 12×12 com ilhas do blueprint; implantação (borda, 3 fileiras, proa 8 direções, alternância defensor→atacante); atacante age primeiro; turnos completos; todas as regras de PA/giro/arma/Brace/Evasão/afundamento; fim com 0 navios de um lado.
- Retorno/Colheita/Fim: persistência de Casco e Velame, remoção de afundados, consumo de bônus, reset de Brace/Evasão, `VictoryChecker` (vitória/derrota/empate 0×0), estatísticas mínimas (rodadas, arenas, navios perdidos).
- 5 telas greybox: Menu Principal (Jogar/Sair), Montagem da Frota (P1 e P2 em sequência), Tabuleiro, Arena, Resultado (com motivo e revanche). HUD em texto/números + barras simples. Sem pausa elaborada.
- **Leitura tática (Ideia 3 aprovada, somente leitura, sem regra nova):** (a) **Prévia de Engajamento** — antes de confirmar o engajamento, destacar no tabuleiro todos os navios dos dois lados a ≤2 setores do atacante que serão puxados, com contador por lado ("você leva 2 · inimigo leva 1"), destaque do navio atacante e indicação do setor de contato (origem da arena), usando `EngagementRules.preview`; para cada navio candidato do jogador ativo, mostrar o raio de 2 setores a partir dele; (b) **Mesa Aberta — subconjunto F1** — ao clicar ou passar o mouse em qualquer navio (aliado ou inimigo), painel compacto com o que já está público no F1: armas já disparadas nesta ativação/turno, uso de Evasão e se ainda disponível, cargas de Brace, bônus de Pólvora carregado, Casco, Velame e proa; somente informação que a regra já mostra.
- **Farol do Arquipélago (Ideia 5 aprovada):** apenas o dado no `layout_01` — setor fixo `lighthouseSector` (área central, fora do anel externo) com seu `arenaBlueprint`. **Sem regra ativa na F1**: controle do Farol e efeito Vigia do Farol ficam para a F2.
- Ferramentas internas: `DebugConsole` (seed, estado), `ReplayLog`, script de exportação, suíte GUT.

**Fora do escopo da Fase 1 (não fazer ainda).** Tempestade; nevoeiro, recifes, enseadas, vento; Caronada, Canhão Longo, Tiro de Corrente; Blindagem Reforçada, Velas de Corrida, Reparo de Emergência, Barris de Piche, Cortina de Fumaça; fogo de piche; Sobrecarga; empurrão; missões Náufrago/Blindagem/Posto de Vigia / Farol; visão por neblina; **Mapa de Ameaça; regra do Farol do Arquipélago/Vigia do Farol**; bot; layouts 02–03; arte final, animação, VFX, áudio final; menu de opções/acessibilidade; online; save de partida.

**Entregável Funcional (critério de aceite).** Build `v0.1.0` exportada para Windows e Linux que abre no Menu, permite ao Jogador 1 montar a frota, ao Jogador 2 montar a frota, e conclui **duas partidas hotseat completas sem erro** até a tela Resultado — uma encerrada por vitória/derrota e outra por empate 0×0 no mesmo evento (Morteiro). Checklist objetivo:

| ID | Critério de aceite (teste) | Evidência |
| :--- | :--- | :--- |
| CA-F1-01 | Montagem aceita exatamente 5 Escunas × (Canhão Leve 4 + Evasão 4) = 100 pts e rejeita 101 pts, 0 navios, 6 navios, navio sem arma, arma além do slot, skill duplicada no mesmo navio (tooltip/rótulo com o motivo) | teste unitário `FleetValidator` + captura |
| CA-F1-02 | `DamageCalculator` reproduz todos os vetores F1 do Anexo A, inclusive `piso`, bônus de Pólvora, Evasão e múltiplas cargas de Brace (consumidas no ataque mesmo se o dano for 0) | suíte GUT verde |
| CA-F1-03 | Tabuleiro 9×9: navio anda 0..N setores, não atravessa ilha, não excede Velame; inimigo só aparece a ≤3 setores; coleta da Pólvora ao terminar ativação; spawn 2 iniciais/máx. 3/+1 por rodada; bônus excedente do mesmo tipo substitui o anterior | testes de cenário + captura |
| CA-F1-04 | Engajamento: só declara a ≤1 setor inimigo; puxa todos os navios (dos dois lados) a ≤2 setores do atacante; defensor escolhe borda e posiciona primeiro, alternando; proa em 8 direções e nas 3 fileiras da borda; atacante age primeiro; turno de tabuleiro do atacante continua após a arena | teste de cenário `engagement_basic` + captura |
| CA-F1-05 | Arena: Canhão Leve exige LoS (ilha bloqueia; sem ilha acerta) e alcance ≤5; Morteiro acerta célula a ≤8 sem LoS, atinge 3×3 (aliados inclusive, recortado pela borda) e ignora ângulo; pré-visualização de dano/alcance antes de confirmar = resultado aplicado (comparação automática) | testes de cenário + captura |
| CA-F1-06 | PA: Escuna 6/6; Fragata 6 total / 5 de movimento; Caravela 5/5; Galeão 4/4; giro de 90° grátis no início da ativação e cada 90° extra custa 1 PA; arma disparada 1×/turno; sobra vira cargas de Brace ao encerrar; nada persiste para o próximo turno | suíte GUT + captura |
| CA-F1-07 | Persistência: casco e velame danificados persistem ao voltar ao tabuleiro; navio afundado não volta; bônus de Pólvora é consumido ao fim da próxima arena do navio (mesmo sem uso); Evasão/Brace resetam conforme o GDD | cenário `return_persistence` |
| CA-F1-08 | Fim: frota inimiga 0 → vitória; própria frota 0 → derrota; 0×0 no mesmo Morteiro → empate na tela Resultado com o motivo; "Jogar novamente" abre Montagem zerada | capturas das três telas |
| CA-F1-09 | Determinismo: mesma seed + mesmos comandos (`tests/scenario/slice_full_match.json`) reproduzem o mesmo `StateHash` em 3 execuções consecutivas | log do runner |
| CA-F1-10 | Build exportada Windows e Linux abre no menu, joga as 2 partidas de aceite com 60 fps estáveis em 1920×1080 (máquina de dev) e sem erros/avisos no log | build + log + gravação |
| CA-F1-11 | **Prévia de Engajamento (Ideia 3):** ao selecionar um navio elegível a engajar, a prévia destaca exatamente os participantes que `EngagementRules.participants` retornaria (inclui navio a exatamente 2 setores; exclui a 3), com contador por lado, destaque do atacante, setor de contato e raio de 2 setores por navio candidato do jogador ativo; cancelar não altera estado; confirmar gera arena com os mesmos participantes da prévia (cenário `engagement_preview_matches`) | testes de cenário + captura |
| CA-F1-12 | **Mesa Aberta — F1 (Ideia 3):** ao selecionar/passar o mouse em qualquer navio, o painel mostra valores idênticos ao `MatchState` para armas já disparadas, Evasão (usada/disponível), cargas de Brace, bônus de Pólvora carregado, Casco, Velame e proa; não exibe informação oculta pelo estado (ex.: navio inimigo fora da visão não abre painel); somente leitura (não altera estado) | testes de cenário + captura |

**Trilha Sequencial (bloqueantes — só começa o próximo após o anterior verde).**

| Ordem | ID | Tarefa (Programador) | Depende de | Saída |
| :---: | :---: | :--- | :--- | :--- |
| 1 | F1-S1 | **Fundação do projeto:** projeto Godot 4.4+, estrutura de pastas, autoloads vazios (`App`, `ConfigDB`, `EventBus`, `RngService`, `SceneRouter`), `ConfigDB` com validação de schema e `game_config.json` completo (seção 1.7, todos os itens do GDD já na config, mesmo os não usados na F1), GUT configurado, script de exportação Windows/Linux | — | build vazia exportando + `ConfigDB` validando; teste de config inválida |
| 2 | F1-S2 | **Regras puras + testes:** `FleetValidator`, `AngleRules`, `DamageCalculator` (só ângulo/pólvora/defesa/brace/armadura=0/enseada=1), `RangeRules`, `LineOfSight` (bloqueio por ilha), `ArenaMovementRules` e `BoardMovementRules` (subconjunto F1), `StateHash` | F1-S1 | suíte GUT verde (Anexo A) |
| 3 | F1-S3 | **Núcleo do tabuleiro:** `MatchState`, `BoardState`, comandos/eventos, `ActionResolver`, `MatchFlow`, `TurnScheduler`, ativação de navio (mover/coletar Pólvora/engajar/encerrar), visão 3 setores, spawn de missões, `EngagementRules` + `EngagementRules.preview(state, attackerShipId)` (D20) + herança por blueprint (`layout_01.json` com 8–12 blueprints, incluindo o campo reservado `lighthouseSector` sem efeito de regra na F1) | F1-S2 | cenários headless `board_basic`, `engagement_basic`, `engagement_preview_matches` |
| 4 | F1-S4 | **Núcleo da arena:** `ArenaState`, implantação, turnos/ativações, PA total × movimento, giro/arcos, `WeaponRules` (Canhão Leve direto; Morteiro 3×3 com fogo amigo), `SkillRules` (Evasão), Brace, dano, afundamento, fim da arena | F1-S3 | cenários `arena_duel`, `arena_mortar_friendly_fire`, `arena_brace` |
| 5 | F1-S5 | **Colheita/Retorno/Fim:** retorno com persistência, consumo de bônus, remoção de afundados, `VictoryChecker`, `MatchStats`, transições para Resultado; cenário de partida completa `slice_full_match` | F1-S4 | cenário de partida completa com hash estável |
| 6 | F1-S6 | **Apresentação greybox:** `MatchController`, `IInputSource`/`HumanInputSource`, `IsoMath`/picking, câmera isométrica com pan/zoom/Home, `BoardView`/`BoardHUD`, `ArenaView`/`ArenaHUD`, `PlacementController`, `TargetPreview`, **`EngagementPreview` (prévia de engajamento — Ideia 3)** e **`ShipStatePanel` (Mesa Aberta — subconjunto F1)**, telas Menu/Montagem/Tabuleiro/Arena/Resultado em greybox, input mouse+teclado do GDD §C.1 no subconjunto F1, `DebugConsole` | F1-S5 | jogo jogável em hotseat no editor |
| 7 | F1-S7 | **Estabilização e entrega:** 2 partidas de aceite, correções, build `v0.1.0` Windows/Linux, tag, relatório de aceite com as evidências CA-F1-01..12 | F1-S6 | build `v0.1.0` + relatório |

**Trilha Paralela (simultâneas, sem conflito com a sequencial).**

| ID | Responsável | Tarefa | Entrega / critério |
| :---: | :--- | :--- | :--- |
| F1-P1 | Artista | **POC de legibilidade "setor de mar + Escuna + seleção/alcance + proa"**: 1 setor de mar 128×64 (2:1, âncora no centro), Escuna corsária em 8 direções (~192×192, 16 px de padding, pivô no centro da linha d'água), anel ciano sólido (aliado) e coral tracejado (inimigo), pips de PA, arco/seta de ângulo; cena de teste em 1920×1080 e 1280×800; emitir recomendação fundamentada da rota de produção (2D pintado × 3D low-poly estilizado, Guia de Arte §1/§11) | Pasta `assets/poc_legibilidade/` + relatório curto de decisão; aprovado até F1-S4 (para não atrasar a F2) |
| F1-P2 | Artista | **Kit greybox legível:** tiles geométricos 9×9 e 12×12 (mar, mar raso, ilha/rochedo), 4 silhuetas de casco em blocos distintos por porte (Escuna < Caravela < Fragata < Galeão), marcador de missão Pólvora, projétil de arco do Morteiro, área 3×3, sobreposições de alcance/LoS/ângulo; **marcadores da prévia de engajamento** (raio de 2 setores, destaque do atacante, marca de participante puxado, setor de contato) e ícone de "arma já disparada" para a Mesa Aberta — para o Programador já usar com contraste e sem depender de cor | Entrega até o fim de F1-S3; PNGs + JSON de âncoras em `assets/greybox/` |
| F1-P3 | Artista | **Tokens visuais do tema:** paleta HEX do Guia de Arte §2 em `ui/theme/` (cores + fontes Cinzel/Barlow Condensed/IBM Plex Mono com fallbacks offline) e 8 ícones 96×96 (Canhão Leve, Morteiro, Evasão, Brace, PA, Casco, Velame, Pólvora) | Entrega até F1-S6; arquivos em `assets/icons/` e `ui/theme/game_theme.tres` (ou spec para o Programador montar) |
| F1-P4 | Artista | **Direção de áudio e placeholders:** 6 SFX livres/registrados (canhão direto, morteiro, impacto no casco, afundar, coleta de missão, clique de UI) + loop de mar 30 s; lista de licenças | Entrega até F1-S6; `assets/audio/` |
| F1-P5 | Programador (paralelo) | **Cenários e fixtures de regressão:** ampliar `tests/fixtures/` com frotas válidas/inválidas, vetores do Anexo A, 3 blueprints de teste e roteiro do cenário de partida completa e do cenário `engagement_preview_matches`; documento `DECISOES_TECNICAS.md` com D1–D21 (D19–D21 = Ideias 3 e 5 aprovadas, a conferir com o GDD v1.2) para assinatura do Game Designer | Contínuo; fechado em F1-S7 |
| F1-P6 | Orquestrador/Game Designer (não-programação) | **Validação das decisões técnicas D1–D21**, do texto do GDD v1.2 e do Guia de Arte atualizado (Ideias 3 e 5) e do `layout_01` (mapa + blueprints + setor do Farol) para desbloquear F2 | Até o fim de F1-S5 |

**Critério de saída da Fase 1 (gate):** CA-F1-01..12 aprovados; F1-P1 com rota de arte decidida; `DECISOES_TECNICAS.md` assinado; `v0.1.0` tagueada. Só então abrir a Fase 2.

### Fase 2 — Sistemas Secundários (Regras Completas do MVP + Bot) · build `v0.2.0`

**Objetivo da Fase.** O jogo passa a conter **todas as regras do GDD (v1.1 + Ideias 3 e 5 aprovadas; consolidado no GDD v1.2) para o MVP** e um adversário: Duelo 1v1 contra Bot (frota válida + heurística de tabuleiro e arena, 2 níveis), nos 3 layouts do bioma Arquipélago do Farol, com as 5 armas, 6 equipamentos/habilidades, 4 missões, todos os terrenos, fogo de piche, Tempestade, **o Pacote Leitura Tática completo (Mapa de Ameaça + Mesa Aberta completa + Prévia de Engajamento polida — Ideia 3)** e o **Farol do Arquipélago com o efeito Vigia do Farol (Ideia 5)**, Resultado com resumo, pausa/opções e ajuda contextual — ainda com arte de produção em andamento/placeholder.

**Escopo incluído.**
- **Armas restantes:** Caronada (alcance 2, dano 22, empurrão 1 célula), Canhão Longo (alcance 8, dano 24, LoS bloqueada por ilha e fumaça), Tiro de Corrente (alcance 5, dano 6, Sobrecarga −2 PA de movimento no próximo turno, não acumula, renova duração).
- **Skills restantes:** Blindagem Reforçada (+4 Armadura contra diretos e Tiro de Corrente; Morteiro/fogo ignoram), Velas de Corrida (+1 Movimento de tabuleiro respeitando Velame), Reparo de Emergência (2 PA, +15 Casco, 1 uso/navio/batalha, reseta ao entrar em nova arena), Barris de Piche (2 PA, poça a ≤3 células, máx. 1 ativa por navio), Cortina de Fumaça (2 PA, 3×3 a ≤4 células, 2 turnos, só bloqueia Canhão Longo).
- **Missões:** Náufrago (+1 PA no 1º turno da próxima arena, sem aumentar o teto de movimento), Pólvora, Blindagem (+4 Defesa na próxima arena), **Posto de Vigia / Farol** (revela inimigos e movimentos por 2 rodadas completas a partir da rodada seguinte; não consumido em arena; distinto do marco fixo do Farol do Arquipélago).
- **Terrenos e clima:** enseada (×0,75 dano de armas Longas), recife (2 de movimento e −1 Velame ao entrar, no tabuleiro e na arena), vento no tabuleiro (+1 setor se mover ≥1 no sentido do vento), neblina densa (visão 1 setor; arena: alcance máx. 4 de qualquer arma), Tempestade (rodada 8 → anel 0; avança 1 anel/rodada; 10 de dano ao fim da ativação; descarta missões; afundamento conta).
- **Fogo de piche:** poça apagada → ignição por Morteiro (célula da poça ou adjacente na área 3×3) → área 3×3 acesa por 2 rodadas → 8 de dano no início do turno do controlador, 1×/rodada por navio, aliados inclusive, Armadura não se aplica, Defesa/Brace sim.
- **Layouts 02 e 03** (mesmo bioma, distribuição diferente de ilhas, recifes, enseadas, neblina) + blueprints de arena; **cada layout com 1 setor fixo de Farol (`lighthouseSector`)**.
- **Farol do Arquipélago — Ideia 5 aprovada (regra de tabuleiro):** setor fixo do Farol por mapa, **não é carta de missão** e não interfere em spawn/coleta; no início da rodada, se **só um** jogador tiver ≥1 navio no setor, ele recebe o efeito **Vigia do Farol** até o início da próxima rodada — revela todas as embarcações inimigas e seus movimentos (a visão normal de 3 setores / 1 em neblina continua valendo); com navios dos dois lados ou nenhum, ninguém recebe; `LighthouseRules` + `VisibilityRules` com fontes de revelação independentes (Posto de Vigia / Farol × Vigia do Farol); HUD/mapa indicam controlador, contestado ou vazio e o Farol aceso enquanto o efeito estiver ativo; bot valoriza o Farol quando está a ≤2 setores sem missão mais próxima e contesta quando o inimigo controla (D19).
- **Leitura tática — Ideia 3 aprovada (somente UI, sem regra nova):** **Mapa de Ameaça** (overlay opcional e desligável, por aliado selecionado, com cálculo sob demanda via `ThreatRules`: para cada inimigo visível, células que podem ser alvo de tiro direto na próxima ativação dele considerando PA, armas instaladas, alcance, LoS, Sobrecarga e neblina, área 3×3 do Morteiro e zonas de piche/fogo existentes; só informação pública; camada acima do terreno e abaixo dos navios — D21); **Mesa Aberta completa** (qualquer navio, aliado ou inimigo: armas já disparadas, skills usadas e usos restantes, bônus de missão carregados, Blindagem/Evasão/Sobrecarga ativas e duração, cargas de Brace); **Prévia de Engajamento** final com contagem por lado para cada navio candidato do jogador ativo.
- **Bot:** `BotFleetBuilder` (gasta exatamente ≤100 pts com frota válida variada por seed), `BoardHeuristic` (mantém coesão, busca missão próxima, evita Tempestade, valoriza/contesta o Farol do Arquipélago conforme D19, engaja em vantagem local) e `ArenaHeuristic` (foca alvos frágeis, respeita LoS/ângulo/PA, poupa PA em Brace, usa skills com regra simples), 2 níveis (`easy`, `normal`); consome apenas informação visível ao jogador (incluindo o que o Vigia do Farol/Posto de Vigia / Farol revelem); nenhuma ação fora do `ActionResolver`.
- **Meta-jogo:** tela Resultado com resumo (navios perdidos, arenas disputadas, dano relevante), pausa, Opções (volume, tela cheia, efeitos reduzidos, escala de UI 100/125%), ajuda contextual (F1) e dicas de primeira partida; hotseat polido; log de partida exportável (`user://logs/match_*.json` + CSV de estatísticas para tuning G.2).
- **Persistência:** `SaveService` de settings + snapshot de partida em andamento (opcional, desejável).

**Fora do escopo da Fase 2 (vai para F3/F4 ou pós-MVP).** Arte final, animações, VFX e áudio de produção; telas finais; key art; acessibilidade completa (só preparar settings); online; campanha; biomas 2–5; tutorial estruturado; **demais ideias do relatório do Pesquisador não aprovadas** (ex.: Carta de Vento, Último Canhão, Última Posição Avistada) — pós-MVP.

**Entregável Funcional (critério de aceite).** Build `v0.2.0` em que o jogador inicia **Duelo vs Bot**, monta sua frota e joga partidas completas nos 3 layouts até a tela Resultado, com todas as regras ativas. Checklist:

| ID | Critério de aceite (teste) | Evidência |
| :--- | :--- | :--- |
| CA-F2-01 | Vetores de dano do Anexo A (F1 + F2) 100% verdes, incluindo o exemplo do GDD (Canhão Longo lateral 24 → 30 −4 Armadura −3 Evasão = 23; com 2 Brace = 15), Pólvora + enseada e Morteiro ignorando Armadura | suíte GUT |
| CA-F2-02 | As 5 armas funcionam: Caronada empurra 1 célula (bloqueio não move, nunca sai da grade); Canhão Longo bloqueado por ilha e fumaça; Tiro de Corrente aplica Sobrecarga (−2 PA de movimento no próximo turno, não acumula, renova); Morteiro em 3×3 com aliados | cenários `weapons_all` |
| CA-F2-03 | As 6 skills funcionam com limites: Blindagem só em diretos/Corrente; Velas +1 no tabuleiro respeitando Velame; Reparo +15 até o máximo, 1/batalha, reseta em nova arena; Evasão 1/turno e expira no início do próximo turno; Fumaça 3×3/2 turnos/só Canhão Longo; Piche acende com Morteiro e queima conforme D13 (8 de dano, 1×/rodada, 2 rodadas, aliados, Armadura não se aplica, Defesa/Brace sim) | cenários `skills_all`, `fire_piche` |
| CA-F2-04 | Terrenos: recife custa 2 e −1 Velame (tabuleiro e arena); enseada ×0,75 para Canhão Longo e Morteiro; vento +1 setor quando ≥1 passo a favor; neblina → visão 1 setor e alcance máx. 4 na arena; herança de terreno do setor → arena correta nos 3 layouts | cenários `terrain_all`, `inherit_all_layouts` |
| CA-F2-05 | Tempestade: rodada 8 anel 0; 9 → 0–1; 10 → 0–2; 11 → 0–3; 12 → todo o mapa; 10 de dano ignorando Armadura/Defesa/Brace ao terminar ativação; missões em setores tomados são descartadas e não surgem ali; afundamento por Tempestade conta para a derrota | cenário `storm_clock` |
| CA-F2-06 | Missões: 4 tipos, spawn 2 iniciais / máx. 3 / +1 por rodada / ≥3 setores de navios / fora da Tempestade; coleta ao terminar ativação; máx. 1 bônus por tipo (novo substitui); combate consumido no fim da próxima arena do navio; Posto de Vigia / Farol revela por 2 rodadas completas a partir da rodada seguinte e não é consumido em arena; Náufrago: 7 PA e teto de movimento 6 para Escuna no 1º turno da arena | cenários `missions_all` |
| CA-F2-07 | Bot: monta frota válida para cada seed; conclui 3 partidas completas (uma por layout) sem comando rejeitado e sem consultar estado oculto; níveis `easy` e `normal` produzem comportamento distinto; log de partida exportado | log + cenários `bot_full_layout_01..03` |
| CA-F2-08 | Meta-jogo: pausa, opções persistentes entre sessões, ajuda contextual, Resultado com resumo, revanche zera tudo; hotseat e vs Bot sem erro no log | capturas + checklist |
| CA-F2-09 | Determinismo e regressão: todos os cenários F1 + F2 reproduzem `StateHash` em 3 execuções; `game_config.json` alterado (ex.: dano do Morteiro 18→20) reflete em jogo e testes sem tocar em código | log do runner + teste de config |
| CA-F2-10 | Playtest interno: ≥10 partidas por layout registradas (rodadas, arenas, duração, vencedor/atacante) em CSV; relatório com ajustes de tuning propostos (GDD §G.3) | CSV + relatório |
| CA-F2-11 | **Farol do Arquipélago / Vigia do Farol (Ideia 5):** início da rodada com só um jogador no setor do Farol → só ele recebe Vigia do Farol e vê todos os inimigos e seus movimentos (inclusive além de 3 setores e em neblina); com os dois lados ou nenhum → ninguém recebe e vale a visão normal (3, ou 1 em neblina); efeito vale até o início da próxima rodada (sair/afundar durante a rodada não revoga; manter-se sozinho renova); fontes de revelação acumulam por união com Posto de Vigia / Farol, cada uma com sua contagem; o Farol não é missão, não consome vaga de missão, não surge nem é descartado como missão; HUD mostra dono/neutro/disputado e selo "Vigia do Farol" com duração, e o marco visual usa sprite/ícone próprio, separado do marcador da missão "Posto de Vigia / Farol"; cenários `lighthouse_control`, `lighthouse_reveal_fog`, `lighthouse_with_posto_de_vigia` verdes | cenários + captura |
| CA-F2-12 | **Mapa de Ameaça (Ideia 3):** para frota 5×5 com as 5 armas, Sobrecarga, neblina, recife e poça/fogo, o overlay (por aliado selecionado) marca exatamente a união das células alcançáveis/atacáveis de cada inimigo visível conforme D21 (tiro direto com PA restante após movimento; 3×3 do Morteiro; zonas de piche/fogo), não marca nada de inimigo oculto e não altera o estado; ligar/desligar (botão, atalho e preferência persistente) é instantâneo e mantém 60 fps no pior caso; camada em violeta `#C879E8` com hachura/pontilhado/halo+fogo, legenda e recuo quando a prévia da ação está ativa (Guia v1.2 §7/§10) | cenário `threat_map_cells` + captura + perfil |
| CA-F2-13 | **Mesa Aberta completa e Prévia de Engajamento final (Ideia 3):** qualquer navio (aliado ou inimigo visível) mostra armas já disparadas, skills usadas e usos restantes (ex.: Reparo 1/batalha, Evasão 1/turno), bônus de missão carregados, Blindagem/Evasão/Sobrecarga ativas e duração, cargas de Brace — idênticos ao `MatchState`; a prévia de engajamento mostra o raio de 2 setores e a contagem para **cada** navio candidato do jogador ativo e coincide com os participantes reais em 100% dos cenários testados | cenários `ship_state_panel`, `engagement_preview_matches` + captura |

**Trilha Sequencial (bloqueantes).**

| Ordem | ID | Tarefa (Programador) | Depende de | Saída |
| :---: | :---: | :--- | :--- | :--- |
| 1 | F2-S1 | **Fechamento de config + decisões:** `game_config.json` v1.0 completo e congelado (todas as seções do GDD v1.2, incluindo `lighthouse` e `posto_de_vigia_farol`), `DECISOES_TECNICAS.md` aplicado (D1–D21), fixtures e roteiros dos cenários F2 | gate F1 | config congelada + testes de regressão F1 verdes |
| 2 | F2-S2 | **Pipeline de efeitos/status:** `StatusRules` (Brace, Evasão, Sobrecarga, Armadura, Defesa, bônus de missão, contadores de revelação), `DamageCalculator` completo (armadura, enseada, sobrecarga, pólvora, brace), `FireRules` (poça/ignição/queima) e `SmokeRules` | F2-S1 | testes `status_*`, `fire_piche`, `smoke` |
| 3 | F2-S3 | **Armas e skills restantes:** Caronada (empurrão), Canhão Longo (LoS+fumaça), Tiro de Corrente (Sobrecarga), Blindagem, Velas de Corrida, Reparo, Piche, Fumaça; limites por turno/batalha | F2-S2 | cenários `weapons_all`, `skills_all` |
| 4 | F2-S4 | **Tabuleiro completo:** recife, enseada, vento, neblina, Tempestade, 4 missões com spawn/acúmulo/substituição/expiração, visão com neblina e fontes de revelação (Posto de Vigia / Farol), layouts 01–03 + blueprints com `lighthouseSector`; **Farol do Arquipélago:** `LighthouseRules`, pipeline de início de rodada (D19), efeito Vigia do Farol em `VisibilityRules`, eventos `LighthouseControlChanged`/`RevealChanged`, HUD indicando controlador/contestado/vazio e efeito ativo | F2-S3 (status) | cenários `terrain_all`, `storm_clock`, `missions_all`, `inherit_all_layouts`, `lighthouse_control`, `lighthouse_reveal_fog`, `lighthouse_with_posto_de_vigia` |
| 5 | F2-S5 | **Arena completa + colheita:** efeitos de terreno na arena (recife, neblina, enseada, fumaça, fogo), empurrão, todas as skills, fim de arena com consumo de bônus e resets, retorno | F2-S4 | cenários `arena_full_*` |
| 6 | F2-S6 | **Bot:** `BotController` como `IInputSource`, `BotFleetBuilder`, `BoardHeuristic` (inclui valorizar o Farol a ≤2 setores sem missão mais próxima e contestar quando o inimigo controla — D19), `ArenaHeuristic`, 2 níveis; testes de legalidade (nenhum comando rejeitado; informação apenas do que é visível, incluindo revelações ativas) | F2-S5 | cenários `bot_full_layout_01..03` |
| 7 | F2-S7 | **Meta-jogo, leitura tática e ferramentas:** Resultado com resumo, pausa, Opções, ajuda contextual, hotseat polido, log CSV/JSON por partida, overlay de debug; **Pacote Leitura Tática completo (Ideia 3):** `ThreatRules` + `ThreatMapOverlay` (Mapa de Ameaça, toggle, por aliado selecionado, sob demanda — D21), `ShipStatePanel` completo (Mesa Aberta) e `EngagementPreview` final (contagem por candidato) | F2-S6 | capturas + logs + cenários `threat_map_cells`, `ship_state_panel`, `engagement_preview_matches` |
| 8 | F2-S8 | **Tuning e entrega:** playtests internos (10–15 por layout), ajustes 2–3 números por rodada registrados em `TUNING_LOG.md`, correções, build `v0.2.0`, tag, relatório CA-F2-01..13 | F2-S7 | build `v0.2.0` + relatório |

**Trilha Paralela.**

| ID | Responsável | Tarefa | Entrega / critério |
| :---: | :--- | :--- | :--- |
| F2-P1 | Artista | **Lote de cenário (produção alfa→final):** tiles de mar profundo/raso/espuma, ilha/rochedo (com fade de oclusão), enseada, recife/banco de areia, **Farol do Arquipélago em estados de controle** (neutro, controlado por Corsários, controlado por Bucaneiros, contestado; setor e arena) + feixe de luz do Vigia do Farol, neblina, ventos/correntes, anel de Tempestade — nas duas escalas (setor 128×64 e célula 128×64) | Até F2-S4; entrega por elemento, checklist de contraste do Guia de Arte §13 |
| F2-P2 | Artista | **4 chassis × 2 facções:** seguir a rota aprovada em F1-P1; começar por Escuna e Caravela (Corsário e Bucaneiro) em 8 direções, depois Fragata e Galeão; estados idle/bob, navegar, girar, disparar, receber dano, Brace e afundar; variação de casco danificado e velame rasgado | Até F2-S5 (versão alfa jogável) e concluir até F3-S1 |
| F2-P3 | Artista | **Armas/skills e ícones:** 5 armas + 6 skills como objeto no convés e ícone 96×96 (48 px legível) nos estados normal/ativo/desabilitado; 4 marcadores de missão (o de informação = **Posto de Vigia / Farol**) + ícone de bônus carregado; ícones de PA, casco, velame, evasão, sobrecarga, fogo, fumaça; ícones do Farol (controlador, contestado, Vigia do Farol) e de "arma já disparada" para a Mesa Aberta | Até F2-S5; `assets/icons/` + folha de contato |
| F2-P4 | Artista | **VFX de produção (primeira leva):** disparo direto, arco do Morteiro + respingo 3×3, impactos, fogo de piche (apagado/aceso), fumaça, tiro de corrente, afundamento, marcadores de ângulo; **feixe/varredura de revelação do Vigia do Farol e do Posto de Vigia / Farol**; respeitar limite de 3 camadas e limpeza (Guia de Arte §6) | Até F2-S5; `assets/vfx/` |
| F2-P5 | Artista / Áudio | **SFX e ambiente de produção:** canhões (3 variações), impactos, morteiro, fogo, fumaça, afundar, spawn/coleta de missão, Tempestade, UI; ambiência do mar e 2 faixas musicais (menu, combate) livres/registradas | Até F2-S7 |
| F2-P6 | Artista | **HUD de alta fidelidade (layout):** mockups 1920×1080 e 1280×800 de Montagem, Tabuleiro, Arena e Resultado seguindo Guia de Arte §7 e o Guia atualizado (barra de orçamento, cards de casco, HUD de frota, cartas de armas, pips, barras, selos); incluir **indicador do Farol do Arquipélago / Vigia do Farol**, **Mapa de Ameaça** (camada por aliado selecionado, legenda e estados ligado/desligado), **Mesa Aberta** (painel compacto de estado público de qualquer navio) e **Prévia de Engajamento** (contorno dos puxados, destaque do atacante, contador por lado, setor de contato) | Até F2-S6; entrega em `assets/ui/mockups/` para F3 |
| F2-P7 | Programador (paralelo) | **Ferramentas de QA e performance:** runner de cenários, export de log CSV (métricas G.2), overlay de debug, perfil de performance com 5 navios por lado na arena e com o Mapa de Ameaça ligado | Até F2-S7 |
| F2-P8 | Game Designer / Orquestrador | **Aprovação de tuning e decisões:** validar D1–D21 (incluindo posição do Farol, efeito Vigia do Farol e definição de ameaça do Mapa de Ameaça), revisar CSV de playtest, aprovar números finais de `game_config.json` para a F3 | Até F2-S8 |

**Critério de saída da Fase 2 (gate):** CA-F2-01..13 aprovados; config congelada v1.0 aprovada pelo GD; nenhum sistema do MVP sem teste; `v0.2.0` tagueada.

### Fase 3 — Integração de Arte & UI (Produção Visual e Sonora) · build `v0.3.0`

**Objetivo da Fase.** O jogo passa de "todas as regras com placeholders" para **jogabilidade completa com apresentação final**: todo greybox substituído pela arte do Guia de Arte (4 cascos × 2 facções × 8 direções, tiles, VFX, ícones, retratos/key art), as 5 telas na aparência final, áudio integrado, acessibilidade e feedback tático completo — sem adicionar regras novas.

**Escopo incluído.**
- Importação de sprites/atlas (PNG + JSON), animações e estados visuais derivados dos eventos de domínio; dano de Casco/ Velame visível no navio.
- Tilesets finais do bioma Arquipélago do Farol nas duas escalas + marcadores de missão (incl. Posto de Vigia / Farol) + anel de Tempestade animado + oclusão com fade + **Farol do Arquipélago em estados de controle e feixe de revelação do Vigia do Farol** (Guia de Arte atualizado).
- VFX de produção: tiros diretos, arco do Morteiro e área 3×3, fogo de piche (apagado/aceso/propagação), fumaça, Tiro de Corrente, impactos, afundamento, marcadores de ângulo/bônus, anel de Brace, Evasão, Sobrecarga; **feixe/varredura de revelação (Vigia do Farol / Posto de Vigia / Farol)** e **camada visual do Mapa de Ameaça**.
- Pré-visualização tática final: alcance verde, LoS tracejada creme/coral, área 3×3 âmbar, seta de ângulo, custo em PA e dano estimado; motivo legível de ação inválida.
- **Pacote Leitura Tática final (Ideia 3):** `ThreatMapOverlay` com arte final (legenda, ícone de alternância, estados ligado/desligado, opacidade que não polui a grade, por aliado selecionado, compatível com "Efeitos reduzidos"); `ShipStatePanel` (Mesa Aberta) final; `EngagementPreview` (prévia de engajamento) final com contagem por lado para cada candidato, destaque do atacante e setor de contato.
- UI final: Menu Principal (key art, título em Cinzel, coluna de botões, rodapé de versão), Montagem da Frota (barra de orçamento segmentada, cards dos 4 cascos, pré-visualização da frota, painel de slots, botão Pronto com bloqueios e tooltip), HUD do Tabuleiro (rodada, fase, Tempestade, HUD da frota, cartões de missão, indicador do Posto de Vigia / Farol e **indicador do Farol do Arquipélago: controlador/contestado/vazio + Vigia do Farol ativo**), HUD da Arena (barra de turno/ordem, ficha do navio ativo, pips de PA total × movimento, cartas de arma/skill, log de uma linha, encerrar turno), Resultado, Pausa/Opções, tooltips e estados normal/ativo/desabilitado/bloqueado.
- Áudio: SFX, ambiência e músicas integrados com barramentos e volumes; mixagem básica.
- Acessibilidade visual: nunca só cor (formas/ícones/anel duplo), contraste AA, texto ≥16 px, escala de UI 100%/125%, efeitos reduzidos (corta partículas/fumaça secundária mantendo marcadores), sem flashes >3 Hz.
- Teste de layout em 1920×1080 e 1280×800 (zona segura 5%).

**Fora do escopo da Fase 3.** Novas regras, novos conteúdos (armas, mapas, modos), online, tutorial estruturado, pós-MVP.

**Entregável Funcional (critério de aceite).** Build `v0.3.0` "Conteúdo Completo" com a mesma jogabilidade da F2 e apresentação final; **checklist do Guia de Arte §13 todos marcados**, aprovada em revisão visual. Checklist:

| ID | Critério de aceite (teste) | Evidência |
| :--- | :--- | :--- |
| CA-F3-01 | As 5 telas aparecem na arte final em 1920×1080 e 1280×800 sem corte, sobreposição ou texto <16 px; zona segura de 5% respeitada | capturas nas duas resoluções |
| CA-F3-02 | Unidades: 4 cascos × 2 facções × 8 direções com proa legível; estados idle, navegar, girar, disparar, receber dano, Brace, Evasão, afundar; casco e velame danificados visíveis no próprio navio (não só na barra) | captura/vídeo + checklist §13 |
| CA-F3-03 | Aliado (ciano + anel sólido + triângulo) × inimigo (coral + anel tracejado + losango) distinguíveis em simulação de protanopia, deuteranopia e tritanopia; facção lida por velas/bandeiras/materiais | relatório de acessibilidade |
| CA-F3-04 | Pré-visualização idêntica ao resultado em 100% dos casos testados (alcance, LoS, ângulo, 3×3, dano, custo em PA); ação inválida exibe motivo | cenário `preview_matches_result` |
| CA-F3-05 | VFX de todas as armas/skills/estados/afundamento/Tempestade disparam pelos eventos corretos; no máximo 3 camadas simultâneas; nunca ocultam anel de seleção, barras ou pré-visualização; opção "Efeitos reduzidos" funciona | capturas + teste de opção |
| CA-F3-06 | Áudio: todos os eventos-chave têm SFX; música de menu e de combate; volumes e mudo persistem entre sessões; sem cliques/estouros | checklist de áudio |
| CA-F3-07 | Acessibilidade: escala de UI 100%/125% aplicada a todas as telas; contraste AA conforme medições do Guia de Arte §2; informações de dano/estado em dois canais (visual + texto/log) | checklist §10 |
| CA-F3-08 | Desempenho: 60 fps estáveis em 1080p com 5×5 navios, VFX, Tempestade ativa e Mapa de Ameaça ligado na máquina de dev; sem vazamento de nós/partículas após 3 partidas seguidas | perfil + log |
| CA-F3-09 | Nenhuma regressão de regra: todos os cenários F1/F2 continuam verdes após a integração | runner |
| CA-F3-10 | Revisão visual final: checklist Guia de Arte §13 (versão atualizada) 100% marcado e aprovado pelo Diretor de Arte/Orquestrador | checklist assinado |
| CA-F3-11 | **Leitura tática e Farol na arte final (Ideias 3 e 5):** Mapa de Ameaça em violeta `#C879E8` distinguível do alcance/LoS/área 3×3 do `TargetPreview` (camada, padrão — hachura/pontilhado/halo — e rótulo próprios), legível em protanopia/deuteranopia/tritanopia e em 1280×800, desligável, com legenda recolhível e recuo quando a prévia da ação está visível; painel da Mesa Aberta (estados disponível/já usado/ativo/expirando por ícone + texto) e prévia de engajamento (raio tracejado, setor de contato, anel duplo do atacante, contadores "Você leva X · Inimigo leva Y", Confirmar/Cancelar) na aparência final; Farol do Arquipélago com marco base e estados de dono/disputa lidos por forma + cor + texto, distinto do marcador da missão "Posto de Vigia / Farol"; selo "Vigia do Farol" e marcador de visão revelada visíveis sem ocultar unidades | capturas + checklist §13 |

**Trilha Sequencial (bloqueantes).**

| Ordem | ID | Tarefa (Programador) | Depende de | Saída |
| :---: | :---: | :--- | :--- | :--- |
| 1 | F3-S1 | **Pipeline de assets e tema:** contrato de atlas+JSON (nomenclatura do Guia de Arte §11: `ship_{tipo}_{facao}_{dir}_{estado}`, `tile_*`, `icon_*`, `vfx_*`), importação de sprites/âncoras/pivôs, `game_theme.tres` com cores/tipografia/fontes e estilos de botão/placa; cena de inspeção de sprites | gate F2 + assets finais iniciais (F2-P1/P2) | cena de inspeção + tema aplicado |
| 2 | F3-S2 | **Mundo visual:** `TileSet` 9×9 e 12×12 com tiles finais, marcadores de missão, animação/anel da Tempestade, `OcclusionFader`, fundo do menu com key art, **Farol do Arquipélago visual com estados de controle e feixe do Vigia do Farol** | F3-S1 | tabuleiro e arena com arte final |
| 3 | F3-S3 | **Unidades e animações:** `ShipView`/`ShipAnimator` com 8 direções, estados e reações aos eventos; dano visual de casco/velame; seleção/aliado/inimigo; Brace/Evasão/Sobrecarga no navio | F3-S2 + F2-P2 | captura/vídeo das unidades |
| 4 | F3-S4 | **VFX e feedback tático:** todos os VFX por evento, `TargetPreview` final, marcadores de ângulo, projéteis, áreas 3×3, textos de dano/log, `vfx_pool.gd` com teto de camadas e opção de efeitos reduzidos; **`ThreatMapOverlay` (Mapa de Ameaça), `ShipStatePanel` (Mesa Aberta) e `EngagementPreview` na apresentação final** | F3-S3 | CA-F3-04/05/11 |
| 5 | F3-S5 | **Telas finais:** Menu Principal, Montagem da Frota, HUD do Tabuleiro (com indicador do Farol do Arquipélago e do Posto de Vigia / Farol), HUD da Arena, Resultado, Pausa/Opções — conforme mockups F2-P6 e Guia de Arte §7 atualizado; ícones, tooltips e estados | F3-S4 | 5 telas finais |
| 6 | F3-S6 | **Áudio e acessibilidade:** `AudioManager` com barramentos, importação de SFX/músicas/ambiência, eventos sonoros; escala de UI 100/125%, efeitos reduzidos, contraste, persistência de settings | F3-S5 + F2-P5 | CA-F3-06/07 |
| 7 | F3-S7 | **Otimização e Q.A. visual:** perfil 5×5 + VFX + Mapa de Ameaça, pools, correções; rodada de revisão contra checklist §13 (Guia atualizado); build `v0.3.0`, tag, relatório CA-F3-01..11 | F3-S6 | build `v0.3.0` + checklist assinado |

**Trilha Paralela.**

| ID | Responsável | Tarefa | Entrega / critério |
| :---: | :--- | :--- | :--- |
| F3-P1 | Artista | **Concluir lote de embarcações:** Fragata e Galeão (ambas as facções, 8 direções, estados), variações de dano de casco/velame, polimento de Escuna/Caravela | Até F3-S3; aprovado no checklist §13 |
| F3-P2 | Artista | **Key art e telas ilustradas:** key art do confronto das duas frotas para o Menu (Guia de Arte §7/§9/§12), fundo/ilustrações de Resultado e créditos | Até F3-S5 |
| F3-P3 | Artista | **HUD final em produção:** exportar/entregar ícones finais 96×96 com estados, molduras, botões, barras, pips, cartões, tooltips (SVG/PNG) conforme tokens do tema; ícones do Farol do Arquipélago/Vigia do Farol e do Mapa de Ameaça; arte final do painel da Mesa Aberta e da prévia de engajamento | Até F3-S5 |
| F3-P4 | Artista | **VFX final e pós-processo:** VFX de fogo/fumaça/afundamento/Tempestade polidos, **feixe/varredura do Vigia do Farol e do Posto de Vigia / Farol**, camada do Mapa de Ameaça, revisão de legibilidade em 1280×800, animações extras de Brace/evasão (pós-MVP se necessário) | Até F3-S6 |
| F3-P5 | Artista / Áudio | **Músicas e SFX finais:** tema do menu, temas de tabuleiro/arena, stinger de vitória/derrota, ambiência; variações de canhão/impacto | Até F3-S6 |
| F3-P6 | Programador (paralelo) | **Acessibilidade e settings:** estrutura de opções (áudio, vídeo, acessibilidade, controles), presets, persistência; ferramenta de captura de tela para 1920×1080 e 1280×800 | Até F3-S6 |
| F3-P7 | Q.A. / Produtor | **Roteiro de revisão visual:** checklist §13 do Guia de Arte atualizado, matriz de resoluções, simulação de daltonismo, revisão de textos; incluir a leitura do Mapa de Ameaça, Mesa Aberta, Prévia de Engajamento e estados do Farol do Arquipélago | Relatório assinado em F3-S7 |

**Critério de saída da Fase 3 (gate):** CA-F3-01..11 aprovados; checklist do Guia de Arte §13 completo; nenhuma regressão de regra; `v0.3.0` tagueada.

### Fase 4 — Polimento & Build (Hardening, Balanceamento e Release Candidate) · build `v1.0.0`

**Objetivo da Fase.** Transformar a build "Conteúdo Completo" no **MVP lançável**: todos os bugs de regra e de UI fechados, desempenho e estabilidade verificados, tuning final ajustado com dados de playtest, acessibilidade auditada, build empacotada e testada em PC limpo, com documentação de release.

**Escopo incluído.** QA completo contra o checklist do GDD §G.1 (estendido para verificar também o Farol do Arquipélago/Vigia do Farol e a leitura tática: Mapa de Ameaça, Mesa Aberta e Prévia de Engajamento); playtest com ≥10–15 partidas por layout e coleta das métricas da §G.2; ajustes de tuning em `game_config.json` com registro em `TUNING_LOG.md` (data, hipótese, valor antigo/novo, métrica); correção de bugs por severidade; performance (1080p/60 fps, 1280×800, tempo de carregamento, memória); save/opções; polish de texto e localização pt-BR; empacotamento Windows/Linux; smoke test em máquina limpa; notas de release, créditos e known issues.

**Fora do escopo da Fase 4.** Qualquer funcionalidade nova ou conteúdo de pós-MVP (online, campanha, biomas 2–5, liga, cosméticos). Apenas correção, estabilização, tuning e empacotamento.

**Entregável Funcional (critério de aceite).** Build **`v1.0.0` (Release Candidate → Final)** instalável/executável em Windows 10/11 (e Linux), aprovada em teste em máquina limpa, com o checklist GDD §G.1 100% verificado e sem bugs S1/S2 abertos. Checklist:

| ID | Critério de aceite (teste) | Evidência |
| :--- | :--- | :--- |
| CA-F4-01 | Checklist GDD §G.1 (Montagem, Loop completo, Anti-fadiga, PA, Fórmulas, Estados, Missões, Herança de terreno, Persistência, Legibilidade, Fogo de piche/Morteiro; **+ Farol do Arquipélago/Vigia do Farol e leitura tática**) 100% marcado como verificado | planilha de QA assinada |
| CA-F4-02 | Matriz de regras: cada item de D–H do GDD tem ao menos um teste automatizado ou roteiro manual aprovado; 100% dos cenários de regressão verdes | runner + relatório |
| CA-F4-03 | Bug tracker: 0 bugs S1 (crash/bloqueio/perda de progresso) e S2 (regra errada) abertos; S3 abertos com workaround documentado (máx. 5); S4 documentados em known issues | backlog exportado |
| CA-F4-04 | Playtest com ≥10–15 partidas por layout registradas; métricas G.2 reportadas (duração, rodadas, arenas, taxa de uso, primeiro golpe, bola de neve, compreensão); alvos fora da faixa têm plano/ação registrada em `TUNING_LOG.md` | CSV + relatório de balanceamento |
| CA-F4-05 | Performance: 1080p/60 fps com 5×5 + VFX; 1280×800 jogável; carregamento do menu ≤5 s e de partida ≤10 s na máquina de referência; sem crescimento de memória após 5 partidas | perfis + log |
| CA-F4-06 | Estabilidade: 10 partidas completas consecutivas (mistura Bot/hotseat nos 3 layouts, incluindo Tempestade e pique) sem crash, erro no log ou comando rejeitado indevidamente | log das sessões |
| CA-F4-07 | Acessibilidade e textos: revisão final de contraste/daltonismo, escala de UI, efeitos reduzidos, textos pt-BR sem erros, créditos e versão visível | checklist + capturas |
| CA-F4-08 | Empacotamento: `CorsariosVsBucaneiros-v1.0.0-win64.zip` e `-linux.zip` gerados por script reproduzível; instalação/execução em máquina limpa; atalhos e desinstalação simples (sem instalador obrigatório) | build + smoke test documentado |
| CA-F4-09 | Documentação: README de jogador (controles, regras resumidas, requisitos), notas de release, créditos de assets (licenças de fontes/sons/arte), `CHANGELOG.md`, known issues | arquivos na entrega |
| CA-F4-10 | Go/No-Go do Produtor: aceite formal do MVP com escopo vs. GDD §D.2 (+ Ideias 3 e 5 aprovadas) | termo de aceite |
| CA-F4-11 | **Farol e leitura tática no release (Ideias 3 e 5):** em 10 partidas consecutivas com Bot nos 3 layouts, o controle do Farol no início da rodada e o Vigia do Farol batem com o HUD em 100% dos casos; o Mapa de Ameaça pode ser ligado/desligado em todas as situações (inclusive pausa e Efeitos reduzidos) sem erro e sem revelar inimigo oculto; Mesa Aberta e Prévia de Engajamento permanecem somente leitura e idênticas ao estado; textos e ícones revisados; `DECISOES_TECNICAS.md` D19–D21 assinado e conferido contra o GDD v1.2/Guia de Arte atualizado | log de sessões + checklist + capturas |

**Trilha Sequencial (bloqueantes).**

| Ordem | ID | Tarefa | Depende de | Saída |
| :---: | :---: | :--- | :--- | :--- |
| 1 | F4-S1 | **Feature freeze e baseline:** congelar conteúdo e regras; criar baseline de builds por tag (`v0.3.1-rc1`…); garantir `TUNING_LOG.md` e `DECISOES_TECNICAS.md` atualizados | gate F3 | tag de baseline + escopo congelado |
| 2 | F4-S2 | **QA funcional completo:** executar o checklist GDD §G.1 item a item nos 3 layouts, nos modos vs Bot e hotseat; abrir bugs com passos e severidade; automatizar o que for regra | F4-S1 | planilha QA + backlog classificado |
| 3 | F4-S3 | **Correção e estabilização:** corrigir S1 e S2 em ordem de prioridade, depois S3; cada bug de regra vira cenário `regress_XXXX`; rodar regressão completa a cada rodada | F4-S2 | 0 S1/S2 abertos |
| 4 | F4-S4 | **Tuning final:** playtests com ≥10–15 partidas por layout; analisar CSV; ajustar 2–3 números por rodada em `game_config.json`; congelar config `v1.0-final` com aprovação do GD | F4-S3 | `TUNING_LOG.md` + config congelada |
| 5 | F4-S5 | **Performance e compatibilidade:** perf 5×5, pools, tempo de carregamento, memória, 1280×800, teste em outra máquina/GPU; corrigir hotspots | F4-S3 | perfis dentro dos alvos |
| 6 | F4-S6 | **Empacotamento e smoke test:** script de build reproduzível, ícone/versão, exportação Windows e Linux, execução em PC limpo, verificação de assets/fontes/áudio embutidos | F4-S4, F4-S5 | zips v1.0.0-rc + smoke test |
| 7 | F4-S7 | **Release:** notas de release, README do jogador, créditos/licenças, known issues, `CHANGELOG.md`; Go/No-Go; tag `v1.0.0` | F4-S6 | build `v1.0.0` + documentação |

**Trilha Paralela.**

| ID | Responsável | Tarefa | Entrega / critério |
| :---: | :--- | :--- | :--- |
| F4-P1 | Artista / Áudio | **Asset freeze e revisão final:** polimento visual de baixo risco, créditos e licenças de todos os assets, conferência final do checklist §13; nenhum asset novo após F4-S1 | Créditos + declaração de congelamento |
| F4-P2 | Programador (paralelo) | **Limpeza técnica e telemetria local:** remover código morto/flags de debug em release, melhorar mensagens de erro, export CSV de sessão de playtest, script de build versionado | Até F4-S6 |
| F4-P3 | Game Designer / Produtor | **Sessões de playtest e aceite:** recrutar testadores, aplicar entrevista de compreensão (PA/Brace/ângulo, leitura do Mapa de Ameaça/Mesa Aberta/Prévia de Engajamento e do estado do Farol), avaliar alvos G.2, aprovar tuning e assinar Go/No-Go | Relatório de playtest + termo de aceite |
| F4-P4 | Q.A. (ou Programador designado) | **Matriz de regressão e known issues:** manter o backlog, reexecutar roteiros manuais críticos, validar acessibilidade e textos | Backlog final + known issues |
| F4-P5 | Todos | **Bug bash final:** sessão dedicada de caça a bugs antes do RC | Lista triada em F4-S3 |

**Critério de saída da Fase 4 (gate):** CA-F4-01..11 aprovados; build `v1.0.0` publicada no diretório de entrega; termo de aceite do Produtor.

---

## 4. Rastreabilidade — GDD/Guia de Arte → Fase

| Conteúdo | Fase 1 | Fase 2 | Fase 3 | Fase 4 |
| :--- | :---: | :---: | :---: | :---: |
| 4 cascos (Escuna, Caravela, Fragata, Galeão), orçamento 100, 1–5 navios | ✓ regras | — | arte final | — |
| Canhão Leve, Morteiro | ✓ | — | arte/VFX | — |
| Caronada, Canhão Longo, Tiro de Corrente | — | ✓ regras | arte/VFX | — |
| Manobra de Evasão, Brace | ✓ | — | arte/VFX | — |
| Blindagem, Velas, Reparo, Pique, Fumaça | — | ✓ regras | arte/VFX | — |
| Missão Pólvora | ✓ | — | arte | — |
| Missões Náufrago, Blindagem, Posto de Vigia / Farol | — | ✓ regras | arte | — |
| **Farol do Arquipélago / Vigia do Farol** (Ideia 5 aprovada) | dado `lighthouseSector` no layout | ✓ regra + HUD + bot | arte/VFX | tuning + QA |
| **Prévia de Engajamento** (Ideia 3 aprovada — só UI) | ✓ greybox | polida | arte final | QA |
| **Mesa Aberta** (Ideia 3 aprovada — só UI) | ✓ subconjunto F1 | ✓ completa | arte final | QA |
| **Mapa de Ameaça** (Ideia 3 aprovada — só UI) | — | ✓ overlay + regras de ameaça | arte final | perf + QA |
| Demais ideias do relatório do Pesquisador (não aprovadas) | — | — | — | pós-MVP |
| Ilhas/rochedos + LoS direta | ✓ | — | arte | — |
| Fogo de piche × Morteiro | — | ✓ | arte/VFX | — |
| Recife, enseada, vento, neblina | — | ✓ | arte/VFX | — |
| Tempestade (rodada 8→12) | — | ✓ | arte/VFX | — |
| Herança de terreno tabuleiro→arena (blueprints) | ✓ 1 layout | ✓ 3 layouts | arte | — |
| Layouts 02–03 | — | ✓ | arte | — |
| Hotseat local | ✓ | polido | UI final | QA |
| Bot heurístico 2 níveis | — | ✓ | — | tuning |
| Telas Menu/Montagem/Tabuleiro/Arena/Resultado | ✓ greybox | meta-jogo | ✓ final | QA |
| Textos do GDD §B (premissa/facções), ajuda contextual | — | ✓ | ✓ | revisão |
| Guia de Arte: sprites, tiles, VFX, ícones, tema, key art, áudio | POC + greybox + tokens | produção | ✓ integração | freeze |
| Acessibilidade (Guia de Arte §10) | — | settings base | ✓ completo | auditoria |
| Save/opções/estatísticas de partida | — | ✓ | persistência | QA |
| Online 1v1, tutoriais estruturados, campanha, biomas 2–5, liga | — | — | — | pós-MVP |

---

## 5. Riscos Técnicos e Mitigação

| Risco | Prob. / Impacto | Mitigação no plano |
| :--- | :---: | :--- |
| Volume de arte (4 cascos × 2 facções × 8 direções × estados) estourar o cronograma | Alta / Alto | Decidir rota (2D pintado × 3D low-poly) já na Fase 1 (F1-P1) com POC; chassi compartilhado + kit de facção (Guia de Arte §1/§4); começar por Escuna/Caravela; espelhamento quando a silhueta permitir; arte em lotes paralelos a partir da F2 |
| Regras ambíguas (ângulo em grade, neblina, LoS, PA com Náufrago, herança de terreno, controle do Farol, definição de "ameaça") gerarem retrabalho | Alta / Médio | Decisões D1–D21 documentadas em `DECISOES_TECNICAS.md`, assinadas pelo GD antes da F2; testes vetoriais isolam cada regra; números só em config. D19–D21 (Ideias 3 e 5) são conferidas contra o GDD v1.2 e o Guia de Arte atualizado antes da F2-S1; qualquer divergência vira ajuste de config/regra, sem ampliar escopo |
| Ideias 3 e 5 aumentarem o escopo do MVP além do orçamento | Média / Médio | Ideia 3 é só UI (Prévia de Engajamento na F1; Mesa Aberta e Mapa de Ameaça na F2, sem regra de combate nova); Ideia 5 é uma regra localizada em um setor fixo do mapa, sem arte nova além do módulo de Farol já previsto; ambas entram no lugar de conteúdo adiado, não somam uma fase; demais ideias seguem pós-MVP |
| Mapa de Ameaça custar desempenho ou poluir a leitura em 5×5 | Média / Médio | Cálculo sob demanda por aliado selecionado (`ThreatRules` puro e testável), overlay desligável, camada própria acima do terreno e abaixo dos navios, perfil em F2-P7/F3-S7/F4-S5 |
| Confusão visual entre a missão "Posto de Vigia / Farol" e o marco fixo "Farol do Arquipélago" | Média / Médio | Regra separada (`MissionRules` × `LighthouseRules`); arte separada no Guia de Arte v1.2 (marco = torre permanente com lanterna/haste; missão = sinalizador pequeno e flutuante com olho que some ao ser coletado); nunca reutilizar sprite/ícone; validar nomes contra o GDD v1.2 antes da F2-S1 |
| Custo da IA tática | Média / Alto | Bot heurístico simples (não aprendizado) pela mesma `Command` API; nunca lê estado oculto; 2 níveis; não bloqueia o loop (hotseat existe desde a F1) |
| Integração arte↔código atrasar a F3 | Média / Médio | Contrato de atlas/pivôs/nomenclatura definido na F3-S1 (já antecipado na F2-P3/P2); `ShipView` orientado a eventos; cenas de inspeção; placeholders funcionais até a arte chegar |
| Escopo inflar (online, novos biomas, cosméticos) | Média / Alto | Fora do escopo declarado em cada fase; gate de fase; novas ideias vão para backlog pós-MVP |
| Bugs de regra entre arenas (persistência, bônus, resets) | Média / Alto | `StateHash` + cenários de regressão + `regress_XXXX` obrigatório para cada bug; `MatchState` serializável |
| Performance com 10 navios + VFX + fumaça/fogo | Baixa / Médio | Pools de VFX, teto de 3 camadas, `Options` de efeitos reduzidos, perfil já na F2-P7 e otimização na F3-S7/F4-S5 |
| Equipe sem Programador dedicado no organograma atual | Alta / Alto | Orquestrador precisa criar/prover o Agente Programador antes de disparar a F1; a Ordem de Serviço já está pronta para entrega |
| Perda de trabalho por ausência de versionamento | Baixa / Alto | Git desde F1-S1, `main` sempre compilável, tags por build, branches curtas |

---

## 6. Definição de Pronto (DoD) e severidade de bugs

**DoD de tarefa:** código/asset na branch; build compila; testes da área verdes; critério de aceite da tarefa demonstrado; sem números de regra fora de `game_config.json`; documentação/`DECISOES_TECNICAS.md` atualizados quando aplicável; revisado por par (ou pelo Orquestrador em time solo).

**Severidade:** `S1` crash, perda de progresso, bloqueio total de partida; `S2` regra do GDD errada, resultado incorreto, tela inutilizável; `S3` defeito com contorno aceitável; `S4` cosmético/texto. Gate de fase exige 0 S1/S2 abertos.

---

## 7. Pós-MVP — como a arquitetura prepara

O núcleo determinístico com `ActionResolver` + eventos + seed já é a base para o online 1v1 (autoridade no host/servidor, comandos como unidade de rede, reconexão por snapshot do `MatchState`). Duelo online é o primeiro item pós-MVP sugerido pelo GDD §D.4, seguido de tutoriais estruturados, cosméticos, campanha curta e biomas 2–5. Nada disso entra no caminho crítico das Fases 1–4.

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
| 18 | Tiro de Corrente (6) lateral ×1,25 = `piso(7,5)=7` contra Blindagem: `7 − 4 = 3` → **3** e aplica Sobrecarga |
| 19 | Caronada (22) frontal `22` contra Blindagem: `22 − 4` → **18** e empurra 1 célula |
| 20 | Fogo de piche (8) em navio com Evasão (+3) e 1 carga de Brace, com Blindagem: `8 − 3 − 4` → **1** (Armadura não se aplica) |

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
| 29 | Missões: 2 iniciais; máx. 3; +1 por rodada se <3 e houver setor válido (navegável, livre, fora da Tempestade, ≥3 setores de qualquer navio); novo bônus do mesmo tipo substitui; combate consumido ao fim da próxima arena do navio; **Posto de Vigia / Farol** dura 2 rodadas completas a partir da rodada seguinte | — |
| 30 | Fogo: 8 de dano, 1×/rodada por navio, 2 rodadas (ignição + seguinte), aliados atingidos, Armadura ignorada, Defesa/Brace aplicados | — |

### A.4 Farol do Arquipélago, leitura tática e leitura de estado (Ideias 3 e 5 aprovadas — Fases 1–2)

| # | Cenário | Resultado esperado |
| :-: | :--- | :--- |
| 31 | Início da rodada R; navio de P1 no setor do Farol, nenhum de P2 → `LighthouseRules.evaluateRoundStart` | `{controller: P1, contested: false}`; só P1 recebe `Vigia do Farol`; evento `LighthouseControlChanged`; P1 vê todos os inimigos e movimentos (inclusive a >3 setores e em neblina); P2 mantém visão normal |
| 32 | Início da rodada R+1; P2 também tem navio no setor do Farol (ambos) → | `{controller: null, contested: true}`; ninguém recebe o efeito; vale só a visão normal (3; 1 em neblina); o efeito anterior de P1 não persiste |
| 33 | P1 sozinho no Farol no início da rodada R; durante R todos os navios de P1 saem do setor (ou afundam) e não voltam até o início de R+1 | Vigia do Farol continua valendo durante toda a rodada R (retrato do início); em R+1 ninguém recebe |
| 34 | P1 sozinho no Farol no início de R e de R+1; P1 também coletou Posto de Vigia / Farol em R-1 | Em R, P1 vê tudo (união das fontes); em R+1, Vigia do Farol renova por mais uma rodada e Posto de Vigia / Farol segue com sua contagem própria até expirar; efeitos não se somam nem se anulam |
| 35 | Farol não é missão: `MissionRules.spawn` com 3 missões ativas (sem Posto de Vigia / Farol) e nenhuma vaga | Farol nunca surge como carta, não ocupa contagem, não é descartado por Tempestade e não é consumido por arena; `invariant lighthouse.isMissionCard == false` |
| 36 | **Prévia de Engajamento:** atacante P1 sozinho; P1 tem navio a 2 setores e outro a 3; P2 tem navio a 1 setor e outro a 3 | Prévia retorna P1 com 2 navios (atacante + o de 2 setores) e P2 com 1 navio (o de 1 setor), `contactSector` = setor do atacante; confirmar gera arena exatamente com esses 3 navios; cancelar mantém `StateHash` |
| 37 | **Mapa de Ameaça:** inimigo visível com 6 PA, 1 movimento no recife (custo 2) e Canhão Leve (2 PA, alcance 5) | Células de ameaça = união, sobre as posições alcançáveis com PA de movimento, das células dentro do alcance 5 com LoS no PA restante; sem violar neblina; o mesmo inimigo oculto não contribui com nenhuma célula |
| 38 | **Mesa Aberta:** Fragata inimiga visível que já disparou Canhão Leve e Morteiro, usou Evasão e tem 2 cargas de Brace e bônus de Pólvora | Painel mostra exatamente esses valores e "1 uso restante de Evasão neste turno não disponível"; campos derivados só do que é público; nenhuma escrita em `MatchState` |

> Estes vetores são a fonte de `tests/fixtures/damage_vectors.json`, `movement_vectors.json` e dos cenários correspondentes. Se uma decisão D1–D21 mudar, o vetor e `DECISOES_TECNICAS.md` mudam juntos, com aprovação do Game Designer. Os vetores 31–38 são a operacionalização das Ideias 3 e 5 aprovadas e devem ser conferidos contra o GDD v1.2 e o Guia de Arte atualizado.

---

*Fim do ROADMAP TÉCNICO. Artefatos irmãos: `ORDEM_SERVICO_FASE1.md` (bloco de disparo da Fase 1).*
