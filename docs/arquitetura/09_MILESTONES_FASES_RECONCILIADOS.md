# 09 — Milestones e Fases Reconciliados (Godot → Java/libGDX/NexusMod)

## 1. O que foi reconciliado

O Plano de Execução Técnica do Coordenador Técnico foi escrito para **Godot 4.4+ / GDScript / GUT** (`res://`, autoloads, nós, `export` Windows/Linux). Esta arquitetura **rejeita Godot** (remit vinculante: Java + Java2D + libGDX + plugin NexusMod) e traduz o plano mantendo **objetivos, escopo de fase, ordem bloqueante, critérios de aceite e regras de saída**.

| Plano original (Godot) | Equivalente nesta arquitetura (Java/NexusMod) |
| :--- | :--- |
| Projeto Godot, pastas `res://` | Projeto Maven multi-módulo (`01`), recursos no classpath |
| `res://core/*.gd` (`RefCounted`) | `corsarios-core` (Java records/classes puras) |
| Autoloads (`App`, `ConfigDB`, `EventBus`, `RngService`, `SceneRouter`, `SaveService`, `SettingsService`, `AudioManager`, `DebugConsole`) | `ConfigLoader`/`GameConfig`, `MatchController` + `RenderPort`, `RngService`, `ScreenRouter` (interno ao controller), `StoragePort`, `GameSettings`, `AudioPort`, `DebugOverlay` — sem singletons globais estáticos; injeção explícita |
| `res://game/`, `res://ui/` (nós Godot) | `corsarios-presentation-java2d` (host) + `corsarios-presentation-gdx` (desktop) |
| `res://ai/` | `corsarios-bot` |
| `res://data/config/game_config.json` | `game_config.json` no classpath |
| `res://data/maps/layout_XX.json` | `maps/layout_XX.json` no classpath |
| `res://tests/` com GUT | `corsarios-testing` + JUnit 5 + `ScenarioRunner` (`08`) |
| Export `builds/windows/*.exe` e `builds/linux/*.x86_64` | JAR do plugin NexusMod (alvo principal) + distribuição desktop libGDX (alvo secundário) |
| Sinais Godot | `DomainEvent` + `RenderPort`/`AudioPort` |
| `IInputSource` | `InputSource` (mesma interface para humano/bot/replay/teste) |
| `TileMapLayer`, `AStarGrid2D`, Y-sort | Java2D: `IsoMath`, `Path2D`/`Shape`, ordenação por profundidade; GDX: `TileMap`/atores/ordenção própria |
| GUT headless | `mvn test` com `-Djava.awt.headless=true` |

**Não foram herdados:** Godot, GDScript, GUT, autoloads globais, `.tscn`/`.tres`, exportação Godot. **Foram herdados integralmente:** escopo funcional de cada fase, D1–D21, Anexo A, ca critérios de aceite CA-F1/F2/F3/F4, DoD e severidade de bugs.

Documento de divergências e decisões: `11_ADRS_DECISOES.md` e `12_RISCOS_E_PENDENCIAS.md`.

## 2. Fase 1 — Protótipo Core (Vertical Slice Greybox) · build `v0.1.0`

**Objetivo:** loop completo jogável em **hotseat local (2 jogadores no mesmo PC)** dentro do NexusMod (apresentação Java2D greybox) e, se ativo, no desktop libGDX: Montagem (100 pts, 1–5 navios, 4 cascos) → Tabuleiro 9×9 (movimento, visão 3 setores, missão Pólvora, engajamento com raio 2) → Arena 12×12 (implantação, turnos, PA total × PA movimento, giro, ângulo, LoS, Canhão Leve, Morteiro 3×3 com fogo amigo, Brace, Manobra de Evasão) → Retorno (Casco/Velame persistem, afundados saem) → Fim (vitória/derrota/empate) → Resultado. Inclui **Prévia de Engajamento (F3)** e **Mesa Aberta (subconjunto F1, F2)** (Ideia 3 aprovada, somente leitura, opcionais nas Opções) e reserva `lighthouseSector` central `(4,4)` no `layout_01` (Ideia 5, sem regra ativa na F1).

### Trilha sequencial do Programador (tradução de F1-S1..S7)

| Ordem | ID | Tarefa (Java) | Entregável/aceite mínimo |
| :---: | :---: | :--- | :--- |
| 1 | F1-S1 | Fundação: parent Maven + módulos `core`, `app`, `presentation-java2d`, `presentation-gdx` (esqueleto), `plugin`, `testing`; `pom` com deps; `ConfigLoader`+`ConfigValidator`; `game_config.json` completo com `gddVersion: "1.2"` (todas as seções, inclusive `lighthouse`, missão `posto_de_vigia`) + `layout_01` com `lighthouseSector` central e flag; JUnit 5 configurado; `tools/test.sh`/`build.sh`; `plugin.properties`/`CorsariosPlugin`/`ScreenProvider` esqueleto | Build gera JAR do plugin que carrega no NexusMod e abre tela vazia; `ConfigValidator` aceita config e rejeita inválida (teste); suíte roda headless |
| 2 | F1-S2 | Regras puras + testes: `FleetValidator`, `AngleRules` (D1), `DamageCalculator` (ângulo/pólvora/Evasão/Brace; Armadura=0/Enseada=1 na F1), `RangeRules`, `LineOfSight` (ilha; D2), `ArenaMovementRules` (D4–D5), `BoardMovementRules` (subconjunto F1), `RngService` contrafactual, `StateHash` | JUnit verde com vetores F1 do Anexo A (1–12) + FleetValidator (CA-F1-01) + LoS/alcance/PA + determinismo de hash |
| 3 | F1-S3 | Núcleo do tabuleiro: `MatchState`/`BoardState`, comandos/eventos, `ActionResolver`, `MatchFlow`, `TurnScheduler`, ativação de navio, visão 3 setores, missão Pólvora (spawn/acúmulo/consumo), `EngagementRules` + `preview` (D20), `layout_01` com 8–12 blueprints, herança por `sectorBlueprint`, `lighthouseSector` reservado | Cenários `board_basic`, `missions_powder`, `engagement_basic`, `engagement_preview_matches` verdes e determinísticos |
| 4 | F1-S4 | Núcleo da arena: `ArenaState`, implantação, turnos/ativações, PA total × movimento, giro/arcos, `WeaponRules` (Canhão Leve; Morteiro 3×3 com aliados/recorte de borda), `SkillRules` (Evasão), Brace, dano, afundamento, fim da arena | Cenários `arena_duel`, `arena_mortar_friendly_fire`, `arena_brace` verdes |
| 5 | F1-S5 | Colheita/Retorno/Fim: persistência Casco/Velame, consumo de bônus, remoção de afundados, resets, `VictoryChecker` (vitória/derrota/empate 0×0), `MatchStats` mínimo, transição Resultado | Cenário `slice_full_match` com `StateHash` estável em 3 execuções |
| 6 | F1-S6 | Apresentação Java2D greybox: `CorsariosScreenController` (`ControllerContent<JPanel>`), `HumanInputSource`, `IsoMath`/picking/`Camera2D`, `BoardPanel`/`ArenaPanel`/HUDs, `PreviewRenderer` (alcance/LoS/área 3×3/PA/dano via core), `EngagementPreviewOverlay`, `ShipStatePanel` (subconjunto F1), 5 telas greybox (Menu/Montagem/Tabuleiro/Arena/Resultado), input mouse+teclado GDD §C.1, `DebugOverlay`, `ReplayLog`; esqueleto `presentation-gdx` compilando | Duas partidas hotseat completas dentro do NexusMod sem erro; pré-visualização = dano aplicado; prévia de engajamento = participantes reais; Mesa Aberta = estado; GDX desktop abre e renderiza greybox (opcional para aceite F1) |
| 7 | F1-S7 | Estabilização e entrega: corrigir bugs, build JAR do plugin `v0.1.0` (e desktop se ativo), tag Git, relatório de aceite CA-F1-01..12, `DECISOES_TECNICAS.md` D1–D21 **conferidas e alinhadas ao GDD v1.2 §§I/J/K e Guia v1.2.1**, `README_DEV.md` | JAR instala/carrega no NexusMod; relatório aprovado; 0 S1/S2 |

### Trilha paralela do Programador

| ID | Tarefa | Entrega |
| :--- | :--- | :--- |
| F1-P5 | Fixtures e cenários de regressão (`damage_vectors.json`, `movement_vectors.json`, frotas válidas/inválidas, `slice_full_match.json`, `engagement_preview_matches.json`, 3 blueprints de teste, `layout_01` com `lighthouseSector`); redação de `DECISOES_TECNICAS.md` (D1–D21) | Contínuo; fechado em F1-S7 |
| F1-P6 | Instrumentação de debug: overlay (fase, rodada, jogador ativo, PA/status, seed, hash) e log estruturado de eventos | Até F1-S6 |
| F1-P7 | Pipeline de assets: loader de atlas JSON+PNG com âncora/pivô e nomenclatura do Guia de Arte §11, mesmo em greybox | Até F1-S6 (prepara F2/F3) |

### Trilha do Artista (inalterada em escopo)

- **F1-P2** kit greybox legível até o fim de F1-S3 (tiles geométricos 128×64, silhuetas por porte, marcador Pólvora, footprint 3×3, alcance/LoS/ângulo, anéis, marcadores da prévia de engajamento, ícone "arma já disparada").
- **F1-P1** POC de legibilidade da Escuna 8 direções + mar + seleção/alcance; relatório 2D pintado × 3D low-poly até F1-S4; decisão do Produtor antes da F2.
- **F1-P3** tokens de tema + 8 ícones 96×96 até F1-S6.
- **F1-P4** áudio placeholder (6 SFX + loop de mar) + `LICENCAS_AUDIO.md` até F1-S6 (não bloqueia entrega, constar no relatório).
- **F1-P8** silhuetas/estudo dos 4 cascos e kit de facção até F1-S6.

### Critérios de aceite da Fase 1

Os **CA-F1-01..12** do Plano/Ordem de Serviço permanecem os mesmos em conteúdo (adaptados ao host/Java):
- CA-F1-01 montagem/validações; CA-F1-02 dano Anexo A 1–12; CA-F1-03 tabuleiro/visão/Pólvora; CA-F1-04 engajamento/implantação; CA-F1-05 arena/LoS/Morteiro/3×3; CA-F1-06 PA/giro/Brace; CA-F1-07 persistência/retorno; CA-F1-08 vitória/derrota/empate; CA-F1-09 determinismo por seed; CA-F1-10 desempenho/jogabilidade (2 partidas de aceite hotseat no NexusMod, 60 fps em 1080p na apresentação usada); CA-F1-11 prévia de engajamento (vetor 36); CA-F1-12 Mesa Aberta subconjunto F1.
- Arte: F1-P2 no prazo; F1-P1/F1-P4/F1-P8 no relatório; tokens/ícones até F1-S6.
- Gate: 0 S1/S2; testes verdes; `DECISOES_TECNICAS.md` D1–D21 assinado; `v0.1.0` tagueada; **JAR do plugin carrega no NexusMod**.

## 3. Fase 2 — Sistemas Secundários (Regras Completas do MVP + Bot) · build `v0.2.0`

**Objetivo:** todas as regras do **GDD v1.2** (§§I/J/K; base v1.1 + Ideias 3 e 5) para o MVP + Duelo 1v1 contra Bot (heurística de tabuleiro/arena, 2 níveis), nos 3 layouts do bioma Arquipélago do Farol, com 5 armas, 6 skills, 4 missões (incl. **Posto de Vigia**), todos os terrenos, fogo de piche, Tempestade, **Pacote Leitura Tática completo (F1 Mapa de Ameaça / F2 Mesa Aberta / F3 Prévia de Engajamento)** e **Farol do Arquipélago/Vigia do Farol** como **módulo MVP opcional/desligável** (flag; GDD §J.8), Resultado com resumo, pausa/opções, ajuda contextual — ainda com arte em produção/placeholder. Reparo de Emergência conforme GDD §K (1 uso por arena, reset em nova arena).

### Tarefas (tradução de F2-S1..S8)

| Ordem | ID | Tarefa | Saída/aceite |
| :---: | :---: | :--- | :--- |
| 1 | F2-S1 | Fechamento de config + decisões: `game_config.json` v1.0 completo/congelado com `gddVersion: "1.2"` (inclui `lighthouse` com flag/centro `(4,4)` e missão `posto_de_vigia`); D1–D21 aplicados e divergências com GDD v1.2 §§I/J/K resolvidas a favor do GDD; fixtures/roteiros F2 e AC-I/J/K; conferir com Guia v1.2.1 | config congelada + regressão F1 verde |
| 2 | F2-S2 | Pipeline de efeitos/status: `StatusRules` (Brace, Evasão, Sobrecarga, Armadura, Defesa, bônus de missão, contadores de revelação), `DamageCalculator` completo (armadura, enseada, sobrecarga, pólvora, brace), `FireRules` (poça/ignição/queima), `SmokeRules` | testes `status_*`, `fire_piche`, `smoke` |
| 3 | F2-S3 | Armas e skills restantes: Caronada (empurrão), Canhão Longo (LoS+fumaça), Tiro de Corrente (Sobrecarga), Blindagem, Velas de Corrida, Reparo, Piche, Fumaça; limites por turno/batalha | cenários `weapons_all`, `skills_all` |
| 4 | F2-S4 | Tabuleiro completo: recife, enseada, vento, neblina, Tempestade, 4 missões (spawn/acúmulo/substituição/expiração; setor do Farol sem spawn), visão com neblina e revelações, layouts 01–03 + blueprints com `lighthouseSector` central; Farol (módulo opcional/flag): `LighthouseRules`, pipeline **Tempestade → spawn de missões → encerra Vigia/verifica Farol (bloqueado por Tempestade) → contadores de revelação → primeiro turno**, efeito Vigia em `VisibilityRules` (posições + movimentos executados), eventos `LighthouseControlChanged`/`RevealChanged`, HUD/indicador; **AC-J1..J10**; Reparo conforme §K (AC-K1..K5) | cenários `terrain_all`, `storm_clock`, `missions_all`, `inherit_all_layouts`, `lighthouse_control`, `lighthouse_reveal_fog`, `lighthouse_with_posto_de_vigia`, `lighthouse_storm_block`, `lighthouse_disabled`, `lighthouse_movements_log`, `reparo_duas_arenas` |
| 5 | F2-S5 | Arena completa + colheita: terrenos na arena (recife, neblina, enseada, fumaça, fogo), empurrão, skills, fim de arena com consumo de bônus e resets, retorno | cenários `arena_full_*` |
| 6 | F2-S6 | Bot: `BotInputSource` sobre `BotObservation` filtrada por visão, `BotFleetBuilder`, `BoardHeuristic` (coesão, missão próxima, evita Tempestade, valoriza/contesta Farol conforme D19, engaja em vantagem local), `ArenaHeuristic` (alvos frágeis, LoS/ângulo/PA, Brace, skills simples), 2 níveis (`easy`, `normal`); legalidade (0 comando rejeitado, sem estado oculto) | cenários `bot_full_layout_01..03` |
| 7 | F2-S7 | Meta-jogo, leitura tática e ferramentas: Resultado com resumo, pausa, Opções (volume, tela cheia, efeitos reduzidos, escala UI 100/125%, **toggle individual de F1/F2/F3 e do pacote**), ajuda contextual, hotseat polido, log CSV/JSON por partida, overlay de debug; **Leitura Tática completa conforme GDD v1.2 §I (ordem sugerida F3 → F2 → F1):** `EngagementRules.preview`/`EngagementPreview` final (F3: contadores, indicador de distância por candidato, aviso em Neblina Densa, não revela ocultos), `ShipStatePanel` completo (F2: mesmo componente em Tabuleiro/Arena, campos §I.3, inclui “Vigia do Farol ativo”, Reparo 0/1 nesta arena), `ThreatRules` + `ThreatMapOverlay` (F1: desligado por padrão, `V`/botão, por inimigo ainda não ativado / união, isolamento por clique/hover, PA previsto, Sobrecarga não reduz PA de tiro, sem previsão de movimento, fogo ativo + contorno de poças apagadas, estado vazio) | capturas/logs + cenários `threat_map_cells` (AC-I1..I5), `ship_state_panel` (AC-I6/I7), `engagement_preview_matches`/`engagement_preview_fog_hidden` (AC-I8/I9), `threat_map_visibility`; CA-F2-12/13 |
| 8 | F2-S8 | Tuning e entrega: playtests (10–15 por layout), ajustes 2–3 números/rodada em `TUNING_LOG.md`, correções, build `v0.2.0`, tag, relatório CA-F2-01..13 | build `v0.2.0` + relatório |

### Trilha paralela (artista/áudio/QA/GD)

F2-P1 lote de cenário (mar/ilha/recife/enseada/farol estados/neblina/vento/Tempestade nas duas escalas); F2-P2 4 cascos × 2 facções (começar Escuna/Caravela); F2-P3 ícones 5 armas+6 skills+4 missões+bônus+status+farol+arma já disparada; F2-P4 VFX primeira leva + feixe do Vigia; F2-P5 SFX/ambiente/músicas; F2-P6 mockups HUD 1920×1080/1280×800 incluindo Farol, Mapa de Ameaça, Mesa Aberta e Prévia de Engajamento; F2-P7 ferramentas QA/perf; F2-P8 aprovação de tuning/decisões pelo GD.

### Critérios de aceite

Mantidos **CA-F2-01..13** do Plano (dano Anexo A completo; 5 armas; 6 skills/fogo; terrenos; Tempestade; missões; bot; meta-jogo; determinismo/tuning; playtest CSV; Farol/Vigia; Mapa de Ameaça; Mesa Aberta/Prévia), **atualizados pelo GDD v1.2** com AC-I1..I10 (§I.6), AC-J1..J10 (§J.7) e AC-K1..K5 (§K.4). Observações: (a) Reparo 1 uso por arena/reset em nova arena (CA-F2-03/06); (b) F1 só considera inimigos que ainda não ativaram na rodada e não prevê movimento (prevalece sobre o D21 do Plano); (c) F3 em Neblina Densa não revela ocultos e exibe o aviso; (d) Farol é módulo **opcional/desligável** — se o Produtor cortar para pós-MVP, CA-F2-11 fica condicionado à flag e o restante do MVP segue sem retrabalho. Adaptações:
- "suíte GUT" → runner JUnit/ScenarioRunner;
- "hotseat e vs Bot" executados na apresentação Java2D dentro do NexusMod; se o release desktop libGDX existir, repetir smoke;
- capturas em 1080p/1280×800 do painel Java2D.

Gate: CA-F2-01..13 (com AC-I/J/K aplicáveis) aprovados; config congelada aprovada pelo GD; nenhum sistema do MVP sem teste; `v0.2.0` tagueada. Se o módulo do Farol for cortado para pós-MVP (opção do Produtor — GDD §J.8), o gate da F2 dispensa CA-F2-11 e a regra já testada fica atrás da flag.

## 4. Fase 3 — Integração de Arte & UI (Produção Visual e Sonora) · build `v0.3.0`

**Objetivo:** arte do Guia de Arte substitui greybox: 4 cascos × 2 facções × 8 direções, tiles, VFX, ícones, key art, 5 telas finais, áudio, acessibilidade e feedback tático completo — sem regra nova.

### Tarefas (tradução de F3-S1..S7)

| Ordem | ID | Tarefa | Saída |
| :---: | :---: | :--- | :--- |
| 1 | F3-S1 | Pipeline de assets e tema: contrato atlas+JSON (nomenclatura §11), importação de sprites/âncoras/pivôs, tokens de tema (cores/tipografia/estilos), tela de inspeção de sprites | loader Java2D(+GDX) integrado; inspetor |
| 2 | F3-S2 | Mundo visual: tiles 9×9 e 12×12 finais, marcadores de missão, Tempestade animada, `OcclusionFader`, key art de fundo do menu, Farol com estados de controle e feixe do Vigia | tabuleiro/arena com arte final |
| 3 | F3-S3 | Unidades e animações: `ShipView`/`ShipAnimator` 8 direções/estados, reações a eventos, dano visual de casco/velame, seleção/aliado/inimigo, Brace/Evasão/Sobrecarga no navio | capturas/vídeo das unidades |
| 4 | F3-S4 | VFX e feedback tático: VFX por evento, `PreviewRenderer` final, marcadores de ângulo, projéteis, áreas 3×3, textos de dano/log, pool com teto de camadas e "Efeitos reduzidos"; Mapa de Ameaça, Mesa Aberta e Prévia de Engajamento finais | CA-F3-04/05/11 |
| 5 | F3-S5 | Telas finais: Menu, Montagem, HUD Tabuleiro (incl. Farol e Posto de Vigia), HUD Arena, Resultado, Pausa/Opções conforme Guia de Arte §7 | 5 telas finais |
| 6 | F3-S6 | Áudio e acessibilidade: barramentos, SFX/músicas/ambiência, escala UI 100/125%, efeitos reduzidos, contraste, persistência | CA-F3-06/07 |
| 7 | F3-S7 | Otimização e QA visual: perfil 5×5 + VFX + Mapa de Ameaça, pools, correções, revisão checklist §13; build `v0.3.0`, tag, relatório | build + checklist assinado |

Trilha paralela F3-P1..P7 (artista/áudio/QA) mantida: Fragata/Galeão, key art, HUD final, VFX final, músicas finais, acessibilidade/settings, roteiro de revisão visual.

### Critérios de aceite

Mantidos **CA-F3-01..11** (telas 1080p/1280×800; unidades/estados; daltonismo; prévia = resultado 100%; VFX/eventos/3 camadas/efeitos reduzidos; áudio; acessibilidade; 60 fps 5×5 com Mapa de Ameaça; regressão verde; checklist §13; leitura tática e Farol na arte final conforme Guia v1.2.1). Adaptações: "GUT/runner" → JUnit/ScenarioRunner; "capturas/vídeo" no host Java2D (e no desktop GDX se ativo); "node leaks" → vazamento de timers/buffers/listeners. Se o Farol for cortado do MVP, a arte/VFX do marco ficam pós-MVP e CA-F3-11 cobre apenas F1/F2/F3.

Gate: CA-F3-01..11; checklist §13 completo; sem regressão; `v0.3.0`.

## 5. Fase 4 — Polimento & Build (Hardening, Balanceamento e RC) · build `v1.0.0`

**Objetivo:** MVP lançável: bugs fechados, performance/estabilidade, tuning final com playtest, acessibilidade, build empacotada, documentação de release.

### Tarefas (tradução de F4-S1..S7)

1. **F4-S1** Feature freeze e baseline (`v0.3.1-rc`…), `TUNING_LOG.md`, `DECISOES_TECNICAS.md`.
2. **F4-S2** QA funcional completo (GDD §G.1 + Farol/Leitura Tática) nos 3 layouts, vs Bot e hotseat; bugs com severidade.
3. **F4-S3** Correção/estabilização: S1/S2 primeiro; cada bug de regra vira `regress_XXXX`; regressão completa.
4. **F4-S4** Tuning final: ≥10–15 partidas/layout; ajustar 2–3 números/rodada; config `v1.0-final` aprovada pelo GD.
5. **F4-S5** Performance e compatibilidade: 60 fps 1080p 5×5, 1280×800, carregamento, memória, teste em outra máquina/GPU.
6. **F4-S6** Empacotamento e smoke: build reproduzível (script), versão/ícone, JAR do plugin + (se aplicável) desktop Windows/Linux, teste em PC limpo.
7. **F4-S7** Release: notas, README do jogador, créditos/licenças, known issues, `CHANGELOG.md`, Go/No-Go, tag `v1.0.0`.

Trilha paralela F4-P1..P5 (artista/áudio asset freeze; limpeza técnica/telemetria local; GD/Produtor playtest/aceite; QA matriz; bug bash).

### Critérios de aceite

Mantidos **CA-F4-01..11** (checklist GDD v1.2 §G.1 + Farol/Leitura Tática/Reparo (§§I/J/K, AC-I/J/K); matriz de regras; 0 S1/S2; playtest CSV; performance; 10 partidas estáveis; a11y/textos; empacotamento em máquina limpa; documentação; Go/No-Go; Farol/leitura tática no release se o módulo estiver no escopo). Adaptações de empacotamento:
- entrega principal: JAR do plugin NexusMod (`plugin-corsarios-1.0.0.jar`) instalável no host; adicionalmente, se o Produtor aprovar release desktop, `CorsariosVsBucaneiros-v1.0.0-win64.zip` / `-linux.zip` gerados por `tools/build-release.sh` com JAR GDX + scripts;
- "instalação/desinstalação simples" no host = copiar/remover JAR de `plugins/` (hot deploy) ou instalar/remover via Configurações → Plugins; no desktop = extrair pasta/atalhos.

Gate: CA-F4-01..11; build `v1.0.0`; termo de aceite do Produtor.

## 6. Rastreabilidade de fases (resumo)

| Conteúdo | F1 | F2 | F3 | F4 |
| :--- | :---: | :---: | :---: | :---: |
| 4 cascos, orçamento 100, 1–5 navios | ✓ regras | — | arte final | — |
| Canhão Leve, Morteiro, Evasão, Brace | ✓ | — | arte/VFX | — |
| Caronada, Canhão Longo, Corrente, Blindagem, Velas, Reparo, Piche, Fumaça | — | ✓ | arte/VFX | — |
| Pólvora | ✓ | — | arte | — |
| Náufrago, Blindagem, Posto de Vigia | — | ✓ | arte | — |
| Farol do Arquipélago / Vigia do Farol (MVP opcional/flag) | dado `lighthouseSector` central | ✓ regra+HUD+bot | arte/VFX | QA |
| Prévia de Engajamento | ✓ greybox | polida | final | QA |
| Mesa Aberta | ✓ subconjunto | ✓ completa | final | QA |
| Mapa de Ameaça | — | ✓ overlay+regras | final | perf+QA |
| Demais ideias do Pesquisador | — | — | — | pós-MVP |
| Ilhas/LoS, recife, enseada, vento, neblina, Tempestade, herança de terreno | F1: ilha/LoS e 1 layout; F2: restante + 3 layouts | | arte | QA |
| Hotseat | ✓ | polido | UI final | QA |
| Bot 2 níveis | — | ✓ | — | tuning |
| Telas 5 | ✓ greybox | meta-jogo | final | QA |
| Arte/VFX/áudio/UI final | POC+greybox+tokens | produção alfa | ✓ integração | freeze |
| Acessibilidade | — | settings base | ✓ completo | auditoria |
| Save/opções/estatísticas | — | ✓ | persistência | QA |
| Online, campanha, biomas 2–5, tutorial estruturado, liga | — | — | — | pós-MVP |

## 7. Observações sobre o cronograma e a Ordem de Serviço F1

- A Ordem de Serviço F1 original fala em "Godot 4.4+ com GDScript tipado", `res://core/`, GUT e `export` de builds. Esses itens são **substituídos** pelas correspondências da §1; o restante do escopo, IDs (F1-S1..S7, F1-P1..P8) e critérios são os mesmos.
- A F1 **não** inclui Tempestade, recife/enseada/vento/neblina, Caronada/Longo/Corrente, Blindagem/Velas/Reparo/Piche/Fumaça, fogo, Sobrecarga, empurrão, missões Náufrago/Blindagem/Posto de Vigia, Mapa de Ameaça, regra do Farol, IA, layouts 02–03, arte final, áudio de produção, opções/acessibilidade, online, save de partida, tutorial. Inclui apenas o **dado** `lighthouseSector` no `layout_01` (reservado).
- A F1 inclui a **Prévia de Engajamento** e a **Mesa Aberta (subconjunto F1)** por aprovação do usuário.
- A entrega da F1 no NexusMod substitui o critério "exportar `.exe`/`.x86_64` Godot" por: **JAR do plugin carregando e jogando no NexusMod** + build desktop libGDX quando esse front-end estiver ativo (recomendação: ativá-lo já na F1 como esqueleto jogável, para não deixar dívida na F3).
