# Relatório de Aceite — Fase 1 (`v0.1.0`)

> **Status:** RELATÓRIO FINAL DE ACEITE (F1-S7, pós-F1-S6/F1-P7/F1-P9, release `0.1.0` commitada e
> **tag anotada `v0.1.0` local criada em `66decb9`) — GATE F1 ENCERRADO**. **F1-P9 CONCLUÍDA**
> (`ATA_VALIDACAO_D1_D22.md`, `DECISOES_TECNICAS.md` §9, Guia de Arte **v1.2.2**). **Commit local de
> release `66decb9`** na `main` (`README_DEV.md` + 8 poms `0.1.0`, sem push) e **tag anotada
> `v0.1.0`** em `66decb9` (sem push; objeto de tag `502fd9d868cc432eb54bfd7bd3e9731687fa1ee9`).
> Build limpo verde: **287 testes**, JAR **`plugin-corsarios-0.1.0.jar`**, `JarContentTest` 4/4.
> **CA-F1-10 APROVADO COM RESSALVAS (funcional):** smoke no host NexusMod real (AppImage extraído em
> `/tmp/corsarios-host-smoke/squashfs-root`, Xwayland dedicado `:2`, janela 1920×1080,
> `NEXUSMOD_HOME=/tmp/corsarios-host-smoke/data-f1s7d`) concluiu **2 partidas hotseat completas**
> (vitória/derrota `FROTA_INIMIGA_ANULADA` e empate 0×0 `AMBAS_AS_FROTAS_ANULADAS`), persistência da
> sessão em memória na navegação do host e log do plugin **sem ERROR/Exception**; evidências em
> `evidencias/HOST_SMOKE_CA-F1-10.md`, **18 PNGs `host_*.png`** e `host_log_smoke.txt`.
> **Ressalvas explícitas:** (i) **FPS não instrumentado/N-A no greybox Swing** — a apresentação é
> repintura sob demanda (sem loop contínuo e sem contador de FPS); a evidência funcional é a sessão
> de ~7 min estável (~4% CPU / ~300 MB RSS, ações sem travar) e a **meta de 60 fps medida fica como
> requisito/dívida da apresentação F2/libGDX**; (ii) **AppImage extraído** com `APPDIR`/runtime
> próprio sob Xwayland `:2` = **equivalente funcional ao AppImage montado** (mesmo `AppRun`/JARs),
> com `NEXUSMOD_HOME` temporário que preservou a instalação do usuário; (iii) único WARN do log é
> do catálogo de plugins do **host** (`XmlSupport` ISO-8859-1 vs UTF-8), não do jogo.
> **Gate F1 encerrado e Fase 2 liberada com dívidas F2** (GDX jogável/FPS mensurável, snapshot em
> disco/save, Neblina/F3, `LighthouseRules`, Reparo, demais armas/skills/missões e notas editoriais).
> **Incremento pós-F1 — v0.1.1 (arte F1 sobre greybox):** integração das artes do Artista aprovada
> pelo Arquiteto com ressalvas (`6e49b9e`, 284 arquivos: 10 classes Java de apresentação +
> `ArtAssetsTest` + `README_DEV.md` + 273 PNGs em `resources/assets/art/`), seguida do commit de bump
> `076081a9185a253398d5421d11613847dd6f499b` (8 poms `0.1.1`, correções de legibilidade dos botões de
> latão em `UiStyles.ArtButton`, subtítulo `v0.1.1` no `MenuPanel`, README). **Tag anotada local
> `v0.1.1` criada em `076081a`** (objeto de tag `6cf5c49517178b0914b5b1ee64795d416faf97c0`; sem
> push), ratificada pelo Arquiteto (árvore idêntica a `9cd3d2d`, mesmo JAR/sha256); a tag `v0.1.0`
> permanece em `66decb9`. Adendo: `RELATORIO_ACEITE_v0.1.1.md`. Fallback greybox mantido via
> `-Dcorsarios.art.disabled=true`. Build limpo: **291 testes**, JAR **`plugin-corsarios-0.1.1.jar`**
> (17.676.686 bytes), `JarContentTest` 4/4. Evidências de arte: prévias headless atualizadas em
> `evidencias/art_integration/01..06` e `evidencias/art_integration/v011/{antes,depois}/` (prévias
> headless antes/depois) + 8 PNGs do host `host_art_01..08_*.png`; smoke do Arquiteto em
> `/tmp/corsarios-host-art-review/host_menu_art3.png` (menu com arte carregada pelo classloader do
> plugin, sem erros) e **smoke visual do Programador2 aprovado** (`HOST_SMOKE_ARTE_F1.md`,
> `host_art_log.txt`, 8 PNGs 1920×1080): 1 partida hotseat completa até o Resultado com as artes em
> todas as telas (Menu, Montagem, Tabuleiro, Arena e Resultado), log do host com 32 linhas sem
> ERROR/Exception do plugin (só WARN do catálogo do host); o JAR testado foi o de `6e49b9e`
> (17.675.692 bytes, sha256 `e5e7941c…`). **Smoke rápido do JAR final `0.1.1` solicitado ao
> Programador2** (Menu/Montagem/Resultado) **APROVADO**: `evidencias/HOST_SMOKE_V011.md`,
> `host_v011_01_menu.png`, `host_v011_02_montagem.png`, `host_v011_03_resultado.png` (1920×1080) e
> `host_v011_log.txt` (log sem ERROR/Exception do plugin) — incremento `v0.1.1` encerrado.
> **Dívidas F2 de apresentação:** migrar os PNGs diretos de `ArtAssets` para o
> pipeline atlas/catálogo da F1-P7, ligar sprites 2x e folhas de VFX, FPS mensurável/GDX jogável e
> snapshot em disco/save. A tag `v0.1.0` permanece em `66decb9` (release greybox validado).
>
> **Data:** 31/12/2026 · **Fontes:** `GDD_v1.2_Completo.md`, `Guia_de_Arte.md` (v1.2.2),
> `ATA_VALIDACAO_D1_D22.md`, `PLANO_EXECUCAO_TECNICA_v2.md` (Fases 1 e F1-S7),
> `DECISOES_TECNICAS.md` §§1–9, `README_DEV.md`, `evidencias/HOST_SMOKE_CA-F1-10.md`,
> `evidencias/EVIDENCIAS_F1-S6.md`.

## 1. Resumo executivo e estado do gate da Fase 1

- **Escopo entregue no núcleo (`corsarios-core`, `corsarios-testing`):** loop completo F1 determinístico —
  montagem (4 cascos, orçamento 100, 1–5 navios), tabuleiro 9×9 (movimento, visão 3 setores, missão
  Pólvora, engajamento raio ≤1/participantes ≤2), arena 12×12 (implantação, turnos, PA total ×
  movimento, giro, Canhão Leve/Morteiro, Evasão, Brace, dano/afundamento), colheita/retorno
  (`Casco`/`Velame` persistem, afundados saem, Pólvora consumida, resets), `VictoryChecker`
  (vitória/derrota/empate 0×0), `MatchStats`, `RESULT`/`MatchClosed`, prévia de engajamento
  (`EngagementRules.preview` com distância por candidato) e instrumentação de debug (`core.debug`:
  `EventLogFormatter`, `MatchEventLog`, `DebugSnapshot`, `DebugOverlayModel`).
- **Apresentação (`corsarios-app` + `corsarios-presentation-java2d`) — F1-S6 aprovada/commitada:**
  5 telas greybox (Menu, Montagem, Tabuleiro, Arena, Resultado) + `DebugConsolePanel`,
  `TargetPreview` (mesma regra do `ActionResolver`), `PlacementController`, prévia de engajamento
  (contadores/contato/distância por candidato), Mesa Aberta (`ShipStatePanel`), `DebugOverlayPanel`
  consumindo `DebugOverlayModel` e `ReplayLog` delegando ao `MatchEventLog(Format.JSON)`. Ciclo de
  vida: `GameSession` é dona de `MatchController`/`HumanInputSource`/`SwitchableRenderPort` e
  sobrevive ao descarte do painel pelo host; `GameRootPanel` registra/desregistra como `RenderPort`
  e, ao ser recriado, re-vincula-se à mesma sessão retomando tela/fase/seed/hash
  (`PresentationLifecycleTest`).
- **Persistência (escopo F1):** a partida é preservada **em memória** enquanto o plugin/carregamento
  durar (sessão do host). Não há snapshot em disco — persistência em disco/save é **F2** (ADR-0009).
- **Pipeline de assets F1-P7 integrado à `main` local:** parser/validador de atlas JSON+PNG,
  âncoras/pivôs e `J2dAtlasLoader` (`app.assets` + `java2d.assets`), sem trocar ainda o greybox por
  atlas (a apresentação continua desenhando formas geométricas da paleta).
- **F1-P9 (D1–D22) CONCLUÍDA:** `ATA_VALIDACAO_D1_D22.md` + `DECISOES_TECNICAS.md` §9 (Produtor,
  31/12/2026). 20 decisões aprovadas; **D20/D21 com ajuste apenas de redação já incorporado à matriz
  §2 do `DECISOES_TECNICAS.md` em 31/12/2026** (D20: prévia destaca/conta só os visíveis e os
  participantes reais podem incluir ocultos em Neblina Densa; D21: filtro por inimigo, não por
  aliado selecionado — sem impacto na F1); D5 prevalece (`PA_movimento_máximo = min(PA_Base,
  máx(0, Velame − Sobrecarga))`) com erratum das redações do GDD §5.2/§I.3 para a próxima revisão;
  Reparo de Emergência confirmado como 1 uso por navio por arena (Guia de Arte **v1.2.2** corrigiu o
  texto para "1 uso por arena, redefinido ao entrar em nova arena"); Farol no MVP confirmado como
  módulo opcional/desligável com `lighthouse.enabled=true` por padrão; `layout_01`, 3 blueprints de
  teste e nomes canônicos (Posto de Vigia / Farol do Arquipélago / Vigia do Farol) validados.
- **Commits locais na `main` (sem push):** F1-S1 `264466e`; F1-S2 `c214ffd`; F1-S3 `0fd05dc`;
  F1-S4 `e08362baa89d8ed0cd6d8d8f1f605e6cc6ce9c04`; F1-S5 `3262d882a8bb9369b80ab4e1617c30878a58625d`;
  F1-P6 `30755a13afac0bc1cf47d81994dfe2c16a4b720e`; F1-P5 `4180bce04fec3fe055dd621e327a0ea87755d71d`;
  F1-S6 `d1c312496f4be92fd68b5a95d413570e841a91af`; F1-P7 `5ca922f` (rebaseada sobre a F1-S6 e
  integrada à `main` local); **F1-S7 release `66decb9cd676d666a342d8abae585f79ef8bb611`** (`release:
  v0.1.0 — Fase 1 vertical slice greybox`: `README_DEV.md` + 8 poms alterados de `0.1.0-SNAPSHOT`
  para `0.1.0`, commit local sem push). **Tag anotada local `v0.1.0` criada em 31/12/2026 sobre
  `66decb9`** (objeto de tag `502fd9d868cc432eb54bfd7bd3e9731687fa1ee9`; sem push).
- **Build/testes finais (versão `0.1.0`):**
  - **Build limpo (`./tools/build.sh` → clean verify + shade + `JarContentTest`, árvore estável/sem
    concorrência): BUILD SUCCESS — 287 testes** (core 216, app 20, presentation-java2d 30, testing
    12, plugin 5, `JarContentTest` 4 na fase `verify`); **JAR
    `corsarios-plugin/target/plugin-corsarios-0.1.0.jar`** gerado (749.101 bytes;
    `original-plugin-corsarios-0.1.0.jar` 6.980 bytes); `plugin.properties` filtrado com
    `plugin.version=0.1.0`; `JarContentTest` 4/4 verde.
  - `./tools/test.sh` (sem `clean`, executado isoladamente após o merge): **283 testes verdes**
    (core 216, app 20, presentation-java2d 30, testing 12, plugin 5).
  - Histórico: na F1-P5 o build tinha 259 testes; após F1-S6/F1-P7 passou a 287 (com `JarContentTest`
    e F1-P7). Uma execução de `./tools/test.sh` durante um `clean verify` concorrente falhou
    transitoriamente (`NoClassDefFoundError`); aguardado o build paralelo, a reexecução isolada
    passou 100%. O build limpo final de release (versão `0.1.0`) passou com a árvore estável.
- **Situação do gate:** CA-F1-01..09, 11 e 12 com evidência de regra/fixtures e de UI headless +
  capturas (`evidencias/`); **D1–D22 ratificadas/assinadas (F1-P9 concluída — ata
  `ATA_VALIDACAO_D1_D22.md` + `DECISOES_TECNICAS.md` §9; Guia v1.2.2; D20/D21 ajustados na matriz
  §2)**; `README_DEV.md` e poms `0.1.0` **commitados na `main` local (`66decb9`, sem push)**;
  build limpo final verde (287 testes, JAR `plugin-corsarios-0.1.0.jar`, `JarContentTest` 4/4);
  **CA-F1-10 APROVADO COM RESSALVAS (funcional)** — smoke no host NexusMod real (AppImage extraído
  em `/tmp/corsarios-host-smoke/squashfs-root`, Xwayland `:2`, 1920×1080,
  `NEXUSMOD_HOME=/tmp/corsarios-host-smoke/data-f1s7d`): 2 partidas hotseat completas
  (vitória/derrota e empate 0×0), persistência da sessão em memória e log do plugin sem
  ERROR/Exception, com evidências em `evidencias/HOST_SMOKE_CA-F1-10.md`, 18 PNGs `host_*.png` e
  `host_log_smoke.txt`. **Ressalvas formais:** (i) FPS não instrumentado/N-A no greybox Swing
  (repintura sob demanda, sem loop contínuo; ~7 min estável, ~4% CPU/~300 MB RSS, ações sem travar
  = evidência funcional; meta de 60 fps medida = requisito/dívida da apresentação F2/libGDX); (ii)
  AppImage extraído com `APPDIR`/runtime próprio sob Xwayland `:2` = equivalente funcional ao
  AppImage montado (mesmo `AppRun`/JARs), `NEXUSMOD_HOME` temporário preservou a instalação do
  usuário; (iii) único WARN do log é do catálogo do host (`XmlSupport` ISO-8859-1 vs UTF-8), não
  do jogo. **Tag anotada `v0.1.0` local criada em `66decb9`** (sem push) — **gate F1 encerrado e
  Fase 2 liberada com dívidas F2**.

## 2. Critérios de aceite CA-F1-01..12 — evidências finais

Legenda de status: **Verde (regra + UI headless)** = testes/cenários do núcleo e testes headless de
apresentação + captura PNG em `evidencias/`; **Verde com ressalvas (CA-F1-10)** = smoke no host
NexusMod real (AppImage extraído em `/tmp/corsarios-host-smoke/squashfs-root`, Xwayland `:2`,
1920×1080, `NEXUSMOD_HOME=/tmp/corsarios-host-smoke/data-f1s7d`) com 2 partidas hotseat completas,
persistência da sessão em memória e log do plugin sem ERROR/Exception
(`evidencias/HOST_SMOKE_CA-F1-10.md`, 18 PNGs `host_*.png`, `host_log_smoke.txt`); ressalvas: FPS
não instrumentado (greybox Swing; meta de 60 fps mensurável → dívida/requisito F2/libGDX) e
AppImage extraído/Xwayland `:2` equivalendo funcionalmente ao mount AppImage. As 12 capturas de
`evidencias/` são **headless** (`BufferedImage` via `HeadlessPaintTest`, ver `EVIDENCIAS_F1-S6.md`,
1280×800 e 1920×1080) e **não** substituem o smoke do host; o GDX é apenas esqueleto (dívida F2).

| CA | Critério (resumo) | Evidência core/testing (teste/cenário/hash) | Evidência UI/captura (F1-S6) | Status atual | Pendência |
| :---: | :--- | :--- | :--- | :--- | :--- |
| **CA-F1-01** | Montagem aceita 5 Escunas × (Canhão Leve + Evasão) = 100 e rejeita 101, 0, 6, sem arma, arma além do slot, skill duplicada (motivo legível) | `FleetValidatorTest`; `fleet_vectors.json` F1-01..F1-10 + `FleetVectorsFixtureTest`; `FleetValidator` no `FleetBuilderPanel` | `02_montagem_1280x800.png`, `02_montagem_1920x1080.png`; `EVIDENCIAS_F1-S6.md`; `PresentationFlowTest.menuMontagemDoisJogadoresChegaAoTabuleiro`; `FleetBuilderPanel` | **Verde (regra + UI headless)** | Atendido pelo CA-F1-10 (host real, aprovado com ressalvas) |
| **CA-F1-02** | `DamageCalculator` reproduz todos os vetores F1 do Anexo A, inclusive piso, Pólvora, Evasão e múltiplas cargas de Brace (consumidas mesmo com dano 0) | `DamageVectorsFixtureTest` + `damage_vectors.json` A1-01..A1-12; `DamageCalculatorTest`; `WeaponRulesTest` | — (JUnit) | **Verde** | — |
| **CA-F1-03** | Tabuleiro 9×9: anda 0..N sem atravessar ilha nem exceder Velame; inimigo só visível a ≤3; coleta de Pólvora ao terminar ativação; spawn 2 iniciais/máx 3/+1 por rodada; bônus do mesmo tipo substitui | `board_basic` (`59520b4f…`), `missions_powder` (`a1136163…`), `engagement_contact_mission` (`4a08c8db…`); `BoardMovementRulesTest`, `MissionRulesTest`, `VisibilityRulesTest`, `ActionResolverTest`; `movement_vectors.json` A3-21/22 + `MovementVectorsFixtureTest` | `03_tabuleiro_previas_1280x800.png`, `03_tabuleiro_previas_1920x1080.png`; `EVIDENCIAS_F1-S6.md`; `BoardPanelTest.movimentoNoTabuleiroColetaMissaoEEncerraAtivacaoETurno`, `BoardPanelTest.mesaAbertaNaoMostraInimigoOcultoNoTabuleiro`; `HeadlessPaintTest` | **Verde (regra + UI headless)** | Atendido pelo CA-F1-10 (host real, aprovado com ressalvas) |
| **CA-F1-04** | Engajamento: declara só a ≤1 setor de inimigo; puxa todos os navios dos dois lados a ≤2 setores do atacante; defensor escolhe borda e posiciona primeiro alternando; proa 8 direções e 3 fileiras; atacante age primeiro; turno do atacante continua após a arena | `EngagementRulesTest`, `ArenaFlowTest`, `ActionResolverTest`; `engagement_basic` (`9fe9ce78…`), `arena_deploy` (`3404090e…`, 4×`POSICIONAMENTO_INVALIDO`); turno continua após arena em `return_persistence` (`12ea8fe4…`) e `slice_full_match` (`e3bd17c6…`) | `04_arena_implantacao_1280x800.png`, `04_arena_implantacao_1920x1080.png`; `EVIDENCIAS_F1-S6.md`; `ArenaPanelTest.implantacaoPeloPainelSetaProaEIniciaTurnos`; `PlacementController`; `HeadlessPaintTest` | **Verde (regra + UI headless)** | Atendido pelo CA-F1-10 (host real, aprovado com ressalvas) |
| **CA-F1-05** | Arena: Canhão Leve exige LoS (ilha bloqueia; sem ilha acerta) e alcance ≤5; Morteiro acerta a ≤8 sem LoS, 3×3 (aliados inclusive, recortado pela borda) e ignora ângulo; pré-visualização = resultado aplicado (comparação automática) | `arena_duel` (`a3f38de2…`, 1×`LOS_BLOQUEADA`), `arena_mortar_friendly_fire` (`d2b202b3…`), `arena_mortar_mutual_draw` (`1126306a…`); `WeaponRulesTest`, `LineOfSightTest`, `RangeRulesTest`, `WeaponRules.computeHit`; `TestBlueprintsFixtureTest` (LoS ilha/gap + recorte 3×3) | `05_arena_previa_tiro_1280x800.png`, `05_arena_previa_tiro_1920x1080.png`; `EVIDENCIAS_F1-S6.md`; `ArenaPanelTest.giroMovimentoPreviaIgualAoDanoAplicadoEEstadoDoNavio` e `ArenaPanelTest.morteiroComFogoAmigoPreviaIgualAoAplicado` (prévia = dano aplicado); `TargetPreview` via `WeaponRules.computeHit` | **Verde (regra + UI headless)** | Atendido pelo CA-F1-10 (host real, aprovado com ressalvas) |
| **CA-F1-06** | PA: Escuna 6/6; Fragata 6 total/5 movimento; Caravela 5/5; Galeão 4/4; giro 90° grátis + extras 1 PA; arma 1×/turno; sobra vira Brace ao encerrar; nada persiste para o próximo turno | `ArenaMovementRulesTest`, `ArenaFlowTest`; `arena_brace` (`3032b5e2…`), `arena_evasion` (`e6342d43…`); `movement_vectors.json` A3-23/A3-24 + rotação D4-01..06 + `MovementVectorsFixtureTest` | `04_arena_implantacao_{1280x800,1920x1080}.png`, `05_arena_previa_tiro_{1280x800,1920x1080}.png`; `EVIDENCIAS_F1-S6.md`; `ArenaPanelTest` (implantação, giro grátis/pago, movimento, Evasão, encerrar ativação/turno); `HeadlessPaintTest` | **Verde (regra + UI headless)** | Atendido pelo CA-F1-10 (host real, aprovado com ressalvas) |
| **CA-F1-07** | Persistência: Casco/Velame danificados persistem ao voltar; afundado não volta; Pólvora consumida ao fim da próxima arena do navio (mesmo sem uso); Evasão/Brace resetam | `HarvestFlowTest` (5 testes); cenário `return_persistence` (`12ea8fe4…`); `slice_full_match` (`e3bd17c6…`) | — (cenário; persistência de sessão em memória coberta em `PresentationLifecycleTest`) | **Verde** | — |
| **CA-F1-08** | Fim: frota inimiga 0 → vitória; própria 0 → derrota; 0×0 no mesmo Morteiro → empate com motivo; "Jogar novamente" abre Montagem zerada | `VictoryCheckerTest`; `HarvestFlowTest`; `arena_mortar_mutual_draw` (`1126306a…`: Morteiro em (8,8) atinge P1 (8,8) e o próprio P0 (7,7) → `RESULT` winner=2/`AMBAS_AS_FROTAS_ANULADAS`); `slice_full_match` (`e3bd17c6…`, vitória P0/`FROTA_INIMIGA_ANULADA`) | `06_resultado_1280x800.png`, `06_resultado_1920x1080.png`; `EVIDENCIAS_F1-S6.md` (vitória/derrota/empate 0×0, estatísticas, Revanche/Menu); `HeadlessPaintTest` (`ResultPanel`); `PresentationFlowTest.menuMontagemDoisJogadoresChegaAoTabuleiro` (Revanche/nova partida limpa seleção e volta à Montagem do J1 com nova seed) | **Verde (regra + UI headless + captura)** | Atendido pelo CA-F1-10 (host real, aprovado com ressalvas) |
| **CA-F1-09** | Determinismo: mesma seed + mesmos comandos (`slice_full_match.json`) reproduzem o mesmo `StateHash` em 3 execuções | `ScenarioRunnerTest` (`RUNS=3`, hash golden para os 13 cenários; `slice_full_match` = `e3bd17c6f436df363ba99b4359c91ea7735216edd6ef512d0b6c122ae2b57c82`); `ActionResolverTest` (3 execuções) | — (log do runner) | **Verde** | — |
| **CA-F1-10** | JAR do plugin carrega no NexusMod, joga as 2 partidas hotseat de aceite a 60 fps estáveis em 1920×1080 na máquina de dev, sem erros/avisos no log; `JarContentTest` verde; (se GDX ativo) abre/renderiza o slice | `JarContentTest` 4/4 verde; build limpo **287 testes**; JAR **`plugin-corsarios-0.1.0.jar`** (749.101 bytes; `plugin.properties` `plugin.version=0.1.0`; sha256 `4a5735e3529f0fe5f511bce9cd25cdd5e828c6214a7672b31e6f06264a516ed5`, 446 entries) | **Evidência real do host NexusMod** (`HOST_SMOKE_CA-F1-10.md` + 18 PNGs `host_*.png` + `host_log_smoke.txt`): AppImage extraído `/tmp/corsarios-host-smoke/squashfs-root`, Xwayland `:2`, janela 1920×1080, `NEXUSMOD_HOME=/tmp/corsarios-host-smoke/data-f1s7d`; **Partida 1** hotseat Fragata+2×Canhão Leve vs Escuna+Canhão Leve → arena `bp_lighthouse`, 2 tiros POPA 18 → afundada → Resultado **Vitória de Jogador 1 / `FROTA_INIMIGA_ANULADA`**; **Partida 2** Escuna+Morteiro 22 pts cada → Morteiro 3×3 com fogo amigo → **Empate 0×0 / `AMBAS_AS_FROTAS_ANULADAS`**; Revanche abre Montagem zerada; navegação Mermar→Sala em rede→volta reabriu no Resultado (persistência em memória); log 32 linhas sem ERROR/Exception do plugin (único WARN é do catálogo do host) | **Verde com ressalvas (funcional)** | Atendido pelo CA-F1-10; **ressalvas:** (i) FPS não instrumentado/N-A no greybox Swing (repintura sob demanda, sem loop contínuo; ~7 min estável, ~4% CPU/~300 MB RSS, ações sem travar; meta de 60 fps medida = requisito/dívida F2/libGDX); (ii) AppImage extraído com `APPDIR`/runtime próprio sob Xwayland `:2` = equivalente funcional ao AppImage montado (mesmo `AppRun`/JARs), `NEXUSMOD_HOME` temporário preservou a instalação; (iii) único WARN é do catálogo do host (`XmlSupport` ISO-8859-1 vs UTF-8); GDX esqueleto = dívida F2 |
| **CA-F1-11** | Prévia de Engajamento (F3): destaca exatamente os participantes visíveis de `EngagementRules.participants` (inclui a 2, exclui a 3), contadores por lado, atacante, contato, distância por candidato e raio 2; cancelar não altera estado; confirmar gera arena com os mesmos participantes visíveis (`engagement_preview_matches`) | `EngagementRulesTest`; `engagement_preview_matches` (`1741ef10…`, `previewMatchesDeclaration`, 1 checagem sem divergência em 3 execuções); `ScenarioRunnerTest` | `03_tabuleiro_previas_{1280x800,1920x1080}.png`; `EVIDENCIAS_F1-S6.md` (prévia: raio 2, contadores, candidatos); `BoardPanelTest.previaDeEngajamentoIgualAosParticipantesReaisECancelarNaoMudaEstado`; `EngagementPreviewOverlay`; `HeadlessPaintTest` | **Verde (regra + UI headless + captura)** | Atendido pelo CA-F1-10 (host real, aprovado com ressalvas); Neblina Densa/aviso = F2 |
| **CA-F1-12** | Mesa Aberta F1: ao selecionar/passar o mouse em navio visível, mostra valores idênticos ao `MatchState` (armas já disparadas, Evasão, Brace, Pólvora, Casco, Velame, proa); inimigo fora da visão não abre; somente leitura | Estado completo em `MatchState`/`ArenaShipState`; `VisibilityRules`/`EngagementRules` no core; `core.debug`/`ShipStatePanel` lêem o mesmo estado | `03_tabuleiro_previas_{1280x800,1920x1080}.png`; `EVIDENCIAS_F1-S6.md` (Mesa Aberta); `BoardPanelTest.mesaAbertaNaoMostraInimigoOcultoNoTabuleiro`; `ArenaPanelTest`; `ShipStatePanel`; `HeadlessPaintTest` | **Verde (UI headless + captura)** | Atendido pelo CA-F1-10 (host real, aprovado com ressalvas); campos completos da Mesa Aberta = F2 |

## 3. Golden hashes dos 13 cenários (F1, 3 execuções cada)

| Cenário | `finalHash` (SHA-256) | Fase/expectativa principal |
| :--- | :--- | :--- |
| `board_basic` | `59520b4f6b69b2cbb75fee225165b42fa39b928a15f348f089beafec08e9b7bd` | `BOARD_TURN`, rodada 2, 3 missões |
| `missions_powder` | `a1136163a4eb0833801531ff901eafe7981b12e1b6fbb16a6ef9477e1ba40451` | coleta de Pólvora ao encerrar ativação |
| `engagement_basic` | `9fe9ce78e4abf3da2fc1dd864089bbfdbaab1e4144aff9ada18092276e63cb2d` | `ARENA_DEPLOY`, preview = declaração |
| `engagement_preview_matches` | `1741ef10221c375a3a18599a6f3262b1de163e9297fadf8c47da6596e8a8efd3` | prévia = participantes reais (3×3) |
| `engagement_contact_mission` | `4a08c8dbb4365077d25673bbbe4b3999fd48d0e14bf277a11d1c98e79991fa66` | coleta de missão no contato antes de declarar |
| `arena_duel` | `a3f38de2011b7746199806c15ea51061f24a5001a515ad3107d5db58003f3cb2` | Canhão Leve, `LOS_BLOQUEADA` por ilha |
| `arena_mortar_friendly_fire` | `d2b202b3368cd292a4aa7f4567cddb010d5a19c480093138445abcf97fa53762` | Morteiro 3×3 com fogo amigo |
| `arena_brace` | `3032b5e21a18a04bc45555c359559ed392c5412a2c6f588cdd2ee15e75559bdd` | sobra de PA → Brace; `END_TURN` sem ativar todos |
| `arena_evasion` | `e6342d431af81dfd2cd73bac2a2f990d1727ba4d415e7d38147725ef187abf0f` | Evasão +3 Defesa, expiração |
| `arena_deploy` | `3404090e1fdcb75eb065379f245f3cabcd72f7d62c0b730953d69f7b60bf6797` | implantação 2×2 + 4 rejeições esperadas |
| `return_persistence` | `12ea8fe4b673abf805c8b4e8cdb162db2f0a42ce73e2eb376898e6c291f57c83` | retorno, Casco 23 persistido, Pólvora consumida |
| `slice_full_match` | `e3bd17c6f436df363ba99b4359c91ea7735216edd6ef512d0b6c122ae2b57c82` | partida completa em 2 arenas até `RESULT` (CA-F1-09) |
| `arena_mortar_mutual_draw` | `1126306a3147e94897039b2568da5abc6f0668e6afc164279750e1fa5ed33021` | 0×0 no mesmo Morteiro → `RESULT` empate (`AMBAS_AS_FROTAS_ANULADAS`) |

Rejeições esperadas: `arena_duel` 1×`LOS_BLOQUEADA`; `arena_deploy` 4×`POSICIONAMENTO_INVALIDO`.
Todos os 13 cenários rodam 3 vezes via `ScenarioRunnerTest` com o mesmo hash e
`previewMatchesDeclaration` sem divergências.

## 4. Evidências de UI/capturas F1-S6 (fora do repositório git)

Pasta `/home/dsgiroto/Documentos/corsarios_vs_bucaneiros/evidencias/` (ver `EVIDENCIAS_F1-S6.md`):
12 PNGs headless gerados por `HeadlessPaintTest` em 1280×800 e 1920×1080:
`01_menu_{1280x800,1920x1080}.png`; `02_montagem_{1280x800,1920x1080}.png`;
`03_tabuleiro_previas_{1280x800,1920x1080}.png`; `04_arena_implantacao_{1280x800,1920x1080}.png`;
`05_arena_previa_tiro_{1280x800,1920x1080}.png`; `06_resultado_{1280x800,1920x1080}.png`.
São evidência de UI/regras/desenho Java2D **headless**. **Evidência real do host NexusMod
(CA-F1-10, aprovado com ressalvas):** `evidencias/HOST_SMOKE_CA-F1-10.md`, **18 PNGs `host_*.png`**
e `host_log_smoke.txt`; AppImage extraído em `/tmp/corsarios-host-smoke/squashfs-root`, Xwayland
dedicado `:2` (2400×1320, janela 1920×1080), `NEXUSMOD_HOME=/tmp/corsarios-host-smoke/data-f1s7d`
(temporário, preservou a instalação), automação `java.awt.Robot` + `ffmpeg -f x11grab`; JAR
`plugin-corsarios-0.1.0.jar` (749.101 bytes, 446 entries, `plugin.version=0.1.0`, sha256
`4a5735e3529f0fe5f511bce9cd25cdd5e828c6214a7672b31e6f06264a516ed5`) instalado, `corsarios.tela`
registrada em **Jogos → Corsários vs Bucaneiros**; **Partida 1** hotseat (Fragata+2×Canhão Leve vs
Escuna+Canhão Leve → arena `bp_lighthouse`, 2 tiros POPA 18 → afundada → Resultado **Vitória de
Jogador 1 / `FROTA_INIMIGA_ANULADA`**; Revanche abriu Montagem zerada); **Partida 2** (Escuna+Morteiro
22 pts cada → Morteiro 3×3 com fogo amigo → **Empate 0×0 / `AMBAS_AS_FROTAS_ANULADAS`**; Revanche
abriu Montagem zerada); navegação Mermar→Sala em rede→volta reabriu no Resultado Empate
(persistência em memória); log do host com 32 linhas, **sem ERROR/Exception do plugin** (único WARN é
do catálogo de plugins do host, `XmlSupport` ISO-8859-1 vs UTF-8). **Ressalvas formais:** (i) FPS
não instrumentado/N-A no greybox Java2D/Swing (repintura sob demanda, sem loop contínuo; sessão
~7 min estável, ~4% CPU/~300 MB RSS, ações sem travar = evidência funcional; meta de 60 fps medida
fica como requisito/dívida da apresentação F2/libGDX); (ii) AppImage extraído com `APPDIR`/runtime
próprio sob Xwayland `:2` = equivalente funcional ao AppImage montado (mesmo `AppRun`/JARs),
`NEXUSMOD_HOME` temporário preservou a instalação do usuário; (iii) único WARN é do catálogo do
host, não do jogo. Testes headless: 30 em `corsarios-presentation-java2d` (inclui
`PresentationFlowTest`, `BoardPanelTest`, `ArenaPanelTest`, `PresentationLifecycleTest`,
`HeadlessPaintTest`, `RenderMathTest`, `J2dAtlasLoaderTest`) + 20 em `corsarios-app` (inclui
`MatchControllerTest`, `GameSessionTest`, `AssetIdsTest`, `AtlasParserValidatorTest`).

## 5. Checklist de entrega F1-S7 — concluídos e pendências

Concluído:
- [x] **F1-S6 aprovada e commitada:** `d1c312496f4be92fd68b5a95d413570e841a91af` (42 arquivos de
      `corsarios-app`, `corsarios-presentation-java2d` e `README_DEV.md`), incluindo a correção de
      persistência da sessão (`GameSession` dona do `MatchController`; attach/detach como
      `RenderPort`; retomada na reabertura) e `PresentationLifecycleTest` (5). Persistência em
      memória por carregamento do plugin; snapshot em disco = F2 (ADR-0009).
- [x] **F1-P7 integrada à `main` local:** `5ca922f` (pipeline de assets atlas JSON+PNG,
      âncoras/pivôs, validação, `J2dAtlasLoader`; `J2dAtlasLoaderTest` 8 + `app.assets` 15).
- [x] **F1-P5 commitada:** `4180bce04fec3fe055dd621e327a0ea87755d71d`.
- [x] **Evidências de UI/capturas** dos CA-F1-01/03/04/05/06/08/11/12 na pasta `evidencias/` +
      `EVIDENCIAS_F1-S6.md` (12 PNGs headless em 1280×800 e 1920×1080).
- [x] **F1-P9 (GD/Produtor) CONCLUÍDA em 31/12/2026:** D1–D22 ratificadas/assinadas
      (`ATA_VALIDACAO_D1_D22.md` + `DECISOES_TECNICAS.md` §9); 20 aprovadas, **D20/D21 com ajuste de
      redação já incorporado à matriz §2 do `DECISOES_TECNICAS.md`** (sem impacto na F1); D5
      prevalece com erratum do GDD
      §5.2/§I.3 para a próxima revisão; Reparo de Emergência confirmado como 1 uso por arena (Guia
      de Arte v1.2.2 corrigiu o texto); Farol no MVP confirmado como módulo opcional/desligável com
      `lighthouse.enabled=true` por padrão; `layout_01`, 3 blueprints de teste e nomes canônicos
      validados. D20/D21 já ajustados na matriz §2 do `DECISOES_TECNICAS.md`; notas remanescentes apenas para F2 (erratum GDD, migrar
      `MIN_SPAWN_DISTANCE_FROM_SHIPS=3` para config, tuning da poça, playtest de cura).
- [x] **`README_DEV.md` — passe editorial concluído e commitado (release `66decb9`):** título/
      versão; estrutura atual; hashes corretos (F1-S1 `264466e`, F1-S2 `c214ffd`, F1-S3 `0fd05dc`,
      F1-S4 `e08362b`, F1-S5 `3262d88`, F1-S6 `d1c3124`, F1-P5 `4180bce`, F1-P6 `30755a1`, F1-P7
      `5ca922f`); seção F1-P5 adicionada; F1-P6/F1-P7 marcadas como integradas; pendências
      atualizadas (F1-P9 concluída/Guia v1.2.2; CA-F1-10 em andamento/parcial no host AppImage à
      época do commit; GDX dívida F2; snapshot em disco F2); caminho do JAR atualizado para
      `plugin-corsarios-0.1.0.jar`. (Texto do `README_DEV.md` no commit de release; não alterado
      nesta etapa de fechamento — o estado final do CA-F1-10/tag está neste relatório e no
      `DECISOES_TECNICAS.md`.)
- [x] **Versão `0.1.0` commitada na `main` local (release `66decb9`, sem push):** 8 poms (parent + 7
      módulos) alterados de `0.1.0-SNAPSHOT` para `0.1.0`; `plugin.properties` mantém
      `${project.version}` filtrado (`plugin.version=0.1.0`); nenhuma referência fixa a `SNAPSHOT`
      restante em scripts/testes/poms; JAR sai como `plugin-corsarios-0.1.0.jar`.
- [x] **Build limpo final (`./tools/build.sh`):** BUILD SUCCESS, **287 testes** (core 216, app 20,
      presentation 30, testing 12, plugin 5, `JarContentTest` 4), JAR `plugin-corsarios-0.1.0.jar`
      (749.101 bytes; `plugin.version=0.1.0`) gerado/verificado.
- [x] **Commit local de release `66decb9`** na `main` (sem push): `README_DEV.md` + 8 poms `0.1.0`;
      working tree limpo.
- [x] **Tag anotada local `v0.1.0` criada em `66decb9` (sem push):** objeto de tag
      `502fd9d868cc432eb54bfd7bd3e9731687fa1ee9`; `git show v0.1.0` aponta para
      `66decb9cd676d666a342d8abae585f79ef8bb611`; `git tag -l` = `v0.1.0`; working tree limpo.
- [x] **CA-F1-10 — smoke no host NexusMod real APROVADO COM RESSALVAS (funcional):**
      `evidencias/HOST_SMOKE_CA-F1-10.md` + **18 PNGs `host_*.png`** + `host_log_smoke.txt`;
      AppImage extraído em `/tmp/corsarios-host-smoke/squashfs-root`, Xwayland dedicado `:2`
      (janela 1920×1080), `NEXUSMOD_HOME=/tmp/corsarios-host-smoke/data-f1s7d`; JAR
      `plugin-corsarios-0.1.0.jar` (749.101 bytes; sha256
      `4a5735e3529f0fe5f511bce9cd25cdd5e828c6214a7672b31e6f06264a516ed5`) instalado, `corsarios.tela`
      registrada; **2 partidas hotseat completas** — Partida 1 vitória de Jogador 1
      (`FROTA_INIMIGA_ANULADA`, arena `bp_lighthouse`, 2 tiros POPA 18) e Partida 2 empate 0×0 no
      mesmo ataque de Morteiro (`AMBAS_AS_FROTAS_ANULADAS`); Revanche abriu Montagem zerada;
      navegação Mermar→Sala em rede→volta reabriu no Resultado Empate (persistência em memória);
      log 32 linhas sem ERROR/Exception do plugin (único WARN é do catálogo de plugins do host).
      **Ressalvas formais:** (i) FPS não instrumentado/N-A no greybox Swing (repintura sob demanda,
      sem loop contínuo; ~7 min estável, ~4% CPU/~300 MB RSS, ações sem travar = evidência
      funcional; a meta de 60 fps medida fica como **requisito/dívida da apresentação F2/libGDX**);
      (ii) AppImage **extraído** com `APPDIR`/runtime próprio sob Xwayland `:2` = equivalente
      funcional ao AppImage montado (mesmo `AppRun`/JARs), `NEXUSMOD_HOME` temporário preservou a
      instalação do usuário; (iii) único WARN do log é do catálogo do host (`XmlSupport` ISO-8859-1
      vs UTF-8), não do jogo. GDX apenas esqueleto = dívida F2; snapshot em disco = F2.
- [x] **`DECISOES_TECNICAS.md` §§1–9 sincronizadas** (matriz D1–D22, §8.6/§8.7/§9 assinado; cópia
      de `Documentos/` alinhada à compartilhada).
- [x] **Relatório de aceite** (este documento) atualizado com evidências finais.
- [x] **Gate F1 encerrado e Fase 2 liberada com dívidas F2** (CA-F1-01..12 concluídos;
      CA-F1-10 aprovado com ressalvas; tag `v0.1.0` criada em `66decb9`), com dívidas F2 registradas
      (GDX jogável/FPS mensurável, snapshot em disco/save, Neblina/F3, `LighthouseRules`/Farol,
      Reparo, demais armas/skills/missões, Tempestade/fogo/fumaça/Caronada/Sobrecarga, Mesa Aberta
      completa, Mapa de Ameaça/`ThreatRules`, troca do greybox por atlas e notas D20/D21/erratum do
      GDD).

Pendências restantes (fora do escopo F1):
- [ ] **F2:** GDX jogável e meta de 60 fps mensurável/instrumentada, Neblina/F3, `LighthouseRules`,
      Reparo, demais armas/skills/missões, snapshot em disco/save, troca do greybox por atlas,
      notas editoriais D20/D21/erratum do GDD (não bloqueiam a F1).

## 6. Observações sobre o estado da árvore e da execução

- **`main` local:** HEAD **`076081a9185a253398d5421d11613847dd6f499b`** (`release: v0.1.1 — arte F1
  na apresentação e legibilidade de botões`) sobre `6e49b9e4fea41936dca14a801477789eaef12da3`
  (integração de arte F1) sobre `66decb9cd676d666a342d8abae585f79ef8bb611` (`release: v0.1.0 —
  Fase 1 vertical slice greybox`) sobre `5ca922f` (F1-P7) sobre `d1c3124` (F1-S6); histórico
  `c1c37a5 → 264466e → c214ffd → 0fd05dc → e08362b → 3262d88 → 30755a1 → 4180bce → d1c3124 → 5ca922f → 66decb9 → 6e49b9e → 076081a`.
  `git status` limpo. **Tags anotadas locais:** `v0.1.0` em `66decb9` (objeto
  `502fd9d868cc432eb54bfd7bd3e9731687fa1ee9`) e `v0.1.1` em `076081a` (objeto
  `6cf5c49517178b0914b5b1ee64795d416faf97c0`); `git tag -l` = `v0.1.0`, `v0.1.1`; **nenhum push**
  realizado.
- Nenhum código foi alterado nesta etapa (só `README_DEV.md` + 8 poms no commit de release, e
  documentos fora do repo: `DECISOES_TECNICAS.md` e este relatório). O build limpo
  (`./tools/build.sh`) foi executado com a árvore estável após aguardar builds concorrentes,
  gerando o JAR `plugin-corsarios-0.1.0.jar` (749.101 bytes).
- `tools/` contém `build.sh`, `test.sh`, `settings.xml`; não existe `build-release.sh` dedicado (o
  build de release usa o próprio `build.sh` com a versão `0.1.0`; decidir na F2 se faz falta).
- `DECISOES_TECNICAS.md` (cópia de `Documentos/` e compartilhada idênticas): §2 com D20/D21
  ajustados (F1-P9), §9 assinado preservado, §8.6/§8.7 com a evidência final do host NexusMod
  (`HOST_SMOKE_CA-F1-10.md`, 18 PNGs `host_*.png`, `host_log_smoke.txt`), CA-F1-10 aprovado com
  ressalvas, commit de release `66decb9` e tag `v0.1.0`; §9.4 com nota pós-assinatura atualizada.
- Observação de hash: no pedido do Coordenador constava "F1-S2 264466e"; no histórico git real
  `264466e` é a **F1-S1**, `c214ffd` é a **F1-S2** e `0fd05dc` é a **F1-S3** — o README foi
  atualizado com os hashes corretos do histórico.

## 7. Observações e lacunas por responsável

- **Programador2/F1-S6 + CA-F1-10:** F1-S6 concluída/commitada (`d1c3124`); o smoke CA-F1-10 no
  host NexusMod real foi concluído com 2 partidas hotseat completas, persistência de sessão em
  memória e log do plugin sem erros (`HOST_SMOKE_CA-F1-10.md`, 18 PNGs `host_*.png`,
  `host_log_smoke.txt`), **aprovado com ressalvas** (FPS não instrumentado no greybox Swing;
  AppImage extraído/Xwayland `:2`).
- **Arquiteto:** aprovou o bump `0.1.0`, o commit de release local (`66decb9`), o CA-F1-10 como
  **passou com ressalvas** e a criação da tag anotada `v0.1.0` em `66decb9`; **gate F1 encerrado
  e Fase 2 liberada com dívidas F2**.
- **GD/Produtor (F1-P9):** concluída (ata + §9 + Guia v1.2.2); restam apenas notas de redação para a
  F2 (D20/D21 no §2, erratum do GDD §5.2/§I.3, migração da constante de spawn, tuning da poça,
  playtest de cura) — sem pendência para a F1.
- **Ambiente/máquina de dev/Programador2:** CA-F1-10 concluído no host NexusMod real (AppImage
  extraído em `/tmp/corsarios-host-smoke/squashfs-root`, Xwayland `:2`, 1920×1080,
  `NEXUSMOD_HOME` temporário) — aprovado com ressalvas; FPS mensurável/60 fps fica como
  dívida/requisito F2/libGDX.
- **F2 (não antecipar; fora do escopo F1):** D6 parcial, D7 parcial, D8 demais missões, D9/D10
  Tempestade, D12/D22 Reparo, D13 fogo, D14 fumaça, D15 Caronada/empurrão, D17 Canhão Longo/Fumaça,
  D18 skills restantes, D19 LighthouseRules, D20 Neblina/F3, D21 ThreatRules/Mapa de Ameaça e Mesa
  Aberta completa, GDX jogável, snapshot em disco/save, troca do greybox por atlas.

## 8. Histórico de commits locais da Fase 1 (main, sem push)

| Ordem | Marco | Commit |
| :---: | :--- | :--- |
| 1 | F1-S1 — Fundação Maven/plugin + config/layout | `264466e` |
| 2 | F1-S2 — Regras puras + testes | `c214ffd` |
| 3 | F1-S3 — Núcleo do tabuleiro | `0fd05dc` |
| 4 | F1-S4 — Núcleo da arena | `e08362baa89d8ed0cd6d8d8f1f605e6cc6ce9c04` |
| 5 | F1-S5 — Colheita/Retorno/Fim | `3262d882a8bb9369b80ab4e1617c30878a58625d` |
| 6 | F1-P6 — Instrumentação de debug (core) | `30755a13afac0bc1cf47d81994dfe2c16a4b720e` |
| 7 | F1-P5 — Fixtures e cenários de regressão | `4180bce04fec3fe055dd621e327a0ea87755d71d` |
| 8 | F1-S6 — Apresentação Java2D/app + ciclo de vida da sessão | `d1c312496f4be92fd68b5a95d413570e841a91af` |
| 9 | F1-P7 — Pipeline de assets (atlas JSON+PNG, âncoras/pivôs) | `5ca922f` |
| 10 | F1-S7 — Release `v0.1.0` (README + 8 poms `0.1.0`; build limpo 287 testes, JAR `0.1.0`) | `66decb9cd676d666a342d8abae585f79ef8bb611` |
| — | F1-S7 — Tag anotada `v0.1.0` (criada em `66decb9`, sem push; objeto de tag `502fd9d868cc432eb54bfd7bd3e9731687fa1ee9`) e fechamento do gate | **concluído:** CA-F1-10 aprovado com ressalvas (host NexusMod real, 2 partidas hotseat, `HOST_SMOKE_CA-F1-10.md` + 18 PNGs `host_*.png` + `host_log_smoke.txt`); ressalvas: FPS não instrumentado (dívida/requisito F2/libGDX) e AppImage extraído/Xwayland `:2` |
| 11 | Pós-F1 — Integração de arte F1 na apresentação Java2D (`feat/f1-art-integration`, aprovada pelo Arquiteto com ressalvas) | `6e49b9e4fea41936dca14a801477789eaef12da3` |
| 12 | Pós-F1 — Release `v0.1.1` (arte F1 sobre greybox; correções de UI dos botões de latão + subtítulo v0.1.1 + 8 poms `0.1.1`; build limpo 291 testes, JAR `0.1.1`) | `076081a9185a253398d5421d11613847dd6f499b` |
| — | Tag anotada `v0.1.1` (criada em `076081a`, sem push; objeto de tag `6cf5c49517178b0914b5b1ee64795d416faf97c0`) | **concluído** — ratificada pelo Arquiteto (árvore idêntica a `9cd3d2d`, mesmo JAR/sha256); `v0.1.0` mantida em `66decb9` |

## 9. Incremento pós-F1 — release `v0.1.1` (arte F1 sobre greybox)

- **Aprovação do Arquiteto (com ressalvas):** integração artística de `6e49b9e` aprovada para entrar
  na `main` por fast-forward sobre `66decb9` (FF executado, sem push), condicionada a: (1) corrigir
  a legibilidade dos botões de latão e o subtítulo fixo `v0.1.0` do `MenuPanel`; (2) registrar as
  dívidas F2 (migração dos PNGs diretos de `ArtAssets` para o pipeline atlas/catálogo da F1-P7 e
  sprites 2x/VFX); (3) versionar `v0.1.1` em commit de bump no topo de `6e49b9e`, mantendo `v0.1.0`
  em `66decb9`. Parecer registrado em 31/12/2026; smoke do Arquiteto no host real com o JAR da arte
  (`/tmp/corsarios-host-art-review/host_menu_art3.png`) abriu o menu com a arte carregada pelo
  classloader do plugin e sem erros. Ratificação do Arquiteto: vale para `076081a` (árvore idêntica
  a `9cd3d2d`, mesmo JAR/sha256); tag anotada local `v0.1.1` criada em `076081a` (objeto de tag
  `6cf5c49517178b0914b5b1ee64795d416faf97c0`, sem push).
- **Correções de UI (`076081a`):** `UiStyles.ArtButton` passou a usar a arte de latão como moldura
  externa e a pintar uma face única de latão (gradiente claro→escuro por estado) atrás do rótulo,
  eliminando a emenda de duas faixas/ornamento que cruzava o texto de "Jogar", "Pronto",
  "Revanche" e "Nova partida com seed"; `MenuPanel` mostra `v0.1.1` no subtítulo. Prévias headless
  atualizadas em `evidencias/art_integration/01_menu_1280x800.png` … `06_resultado_1280x800.png`.
- **Build limpo (`./tools/build.sh`, 31/12/2026):** BUILD SUCCESS — **291 testes** (core 216, app 20,
  presentation-java2d 34, testing 12, plugin 5, `JarContentTest` 4/4), JAR
  **`plugin-corsarios-0.1.1.jar`** (17.676.686 bytes; `plugin.properties` `plugin.version=0.1.1`).
- **Evidências do host com arte:** `evidencias/art_integration/host_art_01_menu.png` …
  `host_art_08_resultado_vitoria.png` (menu, montagem, tabuleiro, prévia, arena, resultado) além das
  6 prévias headless; **smoke visual do Programador2 aprovado** em `HOST_SMOKE_ARTE_F1.md` +
  `host_art_log.txt` (1 partida hotseat completa até o Resultado com artes em todas as telas; log do
  host 32 linhas sem ERROR/Exception do plugin; JAR `6e49b9e` 17.675.692 bytes sha256
  `e5e7941cf662a3136c4a88d0e1645e9128a18aaa01291478f7a08e9b24dec1c3`); o JAR final `0.1.1` difere
  só no fix de UI/subtítulo/bump e foi **re-testado no host pelo smoke rápido aprovado**
  (`HOST_SMOKE_V011.md`, `host_v011_01_menu.png`, `host_v011_02_montagem.png`,
  `host_v011_03_resultado.png`, `host_v011_log.txt`; Menu v0.1.1 → Montagem → Resultado /
  `FROTA_INIMIGA_ANULADA`, botões legíveis, log sem ERROR/Exception do plugin); fallback
  `-Dcorsarios.art.disabled=true` coberto por `ArtAssetsTest` e `HeadlessPaintTest`.
- **Smoke rápido do JAR `0.1.1` no host — APROVADO pelo Programador2** (`evidencias/HOST_SMOKE_V011.md`, `host_v011_01_menu.png`, `host_v011_02_montagem.png`, `host_v011_03_resultado.png`, `host_v011_log.txt`; Menu v0.1.1 → Montagem → Resultado/`FROTA_INIMIGA_ANULADA`, botões legíveis, log sem ERROR/Exception do plugin) — **incremento `v0.1.1` encerrado**, nada pendente.
- **Dívidas F2:** pipeline atlas/catálogo F1-P7 no lugar dos PNGs diretos de `ArtAssets`; sprites 2x
  e folhas de VFX (disparo/fogo/fumaça etc.); FPS mensurável/GDX jogável; snapshot em disco/save.
