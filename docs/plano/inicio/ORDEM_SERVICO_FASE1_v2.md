# [ORDEM DE SERVIÇO — FASE 1: PROTÓTIPO CORE] — v2 (Java 2D + libGDX · plugin NexusMod)

> **Revisão v2.0:** substitui a v1.1 (Godot) por **Java 25 + Java2D/Swing embutido no NexusMod (PF4J) + libGDX/LWJGL3 desktop secundário**, alinhada à `arquitetura/` (`ADR-0001..0005`, `09`), ao **GDD v1.2** (§§I/J/K; AC-I/J/K) e ao Guia de Arte v1.2.1. Escopo funcional da Fase 1 preservado: o **Farol do Arquipélago** entra apenas como dado reservado (`lighthouseSector` no centro `(4,4)` do `layout_01`, sem regra ativa); **Prévia de Engajamento (F3)** e **Mesa Aberta — subconjunto F1 (F2)** entram como somente leitura; **Mapa de Ameaça (F1)** e a regra do **Vigia do Farol** ficam para a F2. Demais ideias do Pesquisador seguem não aprovadas (pós-MVP).

**Para:** Agente Programador e Agente Artista
**De:** Coordenador Técnico (Tech Lead) · **cc:** Orquestrador (Produtor)
**Assunto:** Início imediato da Fase 1 — Vertical Slice Greybox (`v0.1.0`) como plugin NexusMod
**Documentos de referência (ler antes de começar):**
`plano/inicio/PLANO_EXECUCAO_TECNICA_v2.md` (§1 Arquitetura, §1.7 Config, §1.8 Pipeline, §1.9 D1–D22, §3 Fase 1, Anexo A), `GDD_v1.2_Completo.md`, `Guia_de_Arte.md` (v1.2.1 harmonizado), `arquitetura/README.md` e docs `00..13` (`02_CONTRATO_PLUGIN_NEXUSMOD.md`, `03_MODELO_DADOS_ESTADOS.md`, `04_INTEGRACAO_LIBGDX_JAVA2D.md`, `05_CONTRATO_DADOS_CONFIG.md`, `06_DETERMINISMO_SEED_REPLAY.md`, `08_ESTRATEGIA_TESTES.md`, `13_GUIA_DEV_E_SKILLS.md`), `BRIEFING_FONTE.md`.

---

## 1. Missão da fase (o que o jogo faz ao final)

Jogo em **hotseat local (2 pessoas no mesmo PC)** em **greybox**, com loop completo ponta a ponta, rodando como **plugin JAR no NexusMod** (apresentação Java2D):
**Montagem (100 pts, 1–5 navios, 4 cascos) → Tabuleiro 9×9 (mover, visão 3 setores, coletar Pólvora, engajar) → Arena 12×12 (implantar, turnos, PA, giro, ângulo, LoS, Canhão Leve, Morteiro 3×3 com fogo amigo, Brace, Manobra de Evasão) → Retorno (Casco/Velame persistem; afundados saem) → Fim (vitória/derrota/empate) → Resultado (revanche).**

**Build de entrega:** `v0.1.0` — **JAR do plugin** `plugin-corsarios-0.1.0.jar` (entrega primária, carrega no NexusMod). **Desktop libGDX:** esqueleto compilando (recomendado: abrindo o mesmo slice greybox) — se não ativo nesta fase, registrar como dívida planejada para F2/F3.

**Escopo incluído (e SÓ ele):**
- 4 cascos (Escuna 12, Caravela 18, Fragata 26, Galeão 34; PA, Casco, Velame, Movimento e slots do GDD §3); facção como cor/rótulo no greybox.
- 2 armas: **Canhão Leve** (direto, 2 PA, alcance 5, dano 12) e **Morteiro** (arco, 3 PA, alcance 8, dano 18, 3×3, ignora LoS/ângulo/Armadura, atinge aliados).
- 1 skill ativa: **Manobra de Evasão** (4 pts, 1 PA, +3 Defesa até o início do próximo turno do navio, 1 uso/turno) + **Brace** (PA não gasto = carga; −4 por carga; consumidas no próximo ataque recebido; expiram no início da próxima ativação).
- 1 missão: **Caixa de Suprimentos de Pólvora** (+25% dano na próxima arena do navio; consumida ao fim dessa arena, mesmo sem uso), com regra completa de spawn (2 iniciais, máx. 3, +1/rodada, ≥3 setores de qualquer navio, setor navegável/livre, **≠ setor do Farol**), coleta ao terminar ativação e acúmulo (máx. 1/tipo; novo substitui).
- Tabuleiro: 1 layout (`layout_01`) com 8–12 blueprints 12×12; mar aberto + ilha/rochedo (intransponível, bloqueia LoS e diretos); visão tática 3 setores; engajamento a ≤1 setor inimigo puxando participantes a ≤2 setores do atacante (dos dois lados); `layout_01` inclui **`lighthouseSector`** fixo no centro `(4,4)` 0-indexado (linha 5, coluna 5), navegável, com `arenaBlueprint` próprio, **sem nenhuma regra ativa na F1**.
- **Leitura tática — Ideia 3 aprovada (somente leitura, sem regra nova):**
  - **Prévia de Engajamento (F3):** ao selecionar navio elegível (inimigo a ≤1 setor), `EngagementRules.preview(state, attackerId, viewerPlayer)` destaca todos os navios **visíveis** dos dois lados a ≤2 setores do atacante (inclui o próprio atacante), contador por lado (“Você leva N · Inimigo leva M”), destaque do atacante, setor de contato, raio de 2 setores e **indicador de distância (0/1/2) por navio candidato**; cancelar não altera estado. (Tratamento de Neblina Densa fica para a F2; a consulta já recebe `viewerPlayer`.)
  - **Mesa Aberta — subconjunto F1 (F2):** ao clicar/passar o mouse em qualquer navio visível (aliado ou inimigo), painel compacto só com informação pública do F1: armas já disparadas, Evasão (usada/disponível), cargas de Brace, bônus de Pólvora carregado, Casco, Velame e proa; navio inimigo fora da visão não abre painel; somente leitura.
- Arena: implantação (defensor escolhe borda; 3 fileiras; proa 8 direções; defensor posiciona primeiro, alternando; atacante age primeiro), turnos completos, ativação, PA total × PA de movimento, movimento, giro 90° grátis + extras a 1 PA, armas, skill, Brace, dano, afundamento, fim com 0 navios de um lado.
- Retorno/Colheita/Fim: persistência de Casco e Velame, remoção de afundados, consumo de bônus, resets, `VictoryChecker` (vitória, derrota, empate 0×0 no mesmo evento).
- 5 telas greybox em Java2D no host: Menu Principal, Montagem (P1 depois P2), Tabuleiro, Arena, Resultado (motivo + revanche + menu).
- Ferramentas: `DebugOverlay`, `ReplayLog`, suíte JUnit 5 + `ScenarioRunner`, `tools/test.sh`/`build.sh`, cenários.

**NÃO faz parte da Fase 1 — proibido adiantar:** Tempestade; recife, enseada, vento, neblina; Caronada, Canhão Longo, Tiro de Corrente; Blindagem Reforçada, Velas de Corrida, Reparo de Emergência, Barris de Piche, Cortina de Fumaça; fogo de piche; Sobrecarga; empurrão; missões Náufrago/Blindagem/Posto de Vigia; **Mapa de Ameaça**; **regra do Farol do Arquipélago/efeito Vigia do Farol** (só o dado `lighthouseSector`); IA/bot; layouts 02–03; arte final, animação, VFX, áudio de produção; opções/acessibilidade; online; save de partida; tutorial estruturado.

---

## 2. AGENTE PROGRAMADOR — Trilha Sequencial (bloqueante)

**Regras gerais:** Java 25 + Maven multi-módulo (`01_ESTRUTURA_MODULOS_PACOTES.md`); `corsarios-core` é simulação pura (sem Swing/GL/IO/relógio/`Math.random`); toda mutação passa por `ActionResolver.resolve(state, command) -> Resolution{state, events, stateChanged}`; todos os números de regra em `game_config.json` (`gddVersion: "1.2"`, nome da missão `posto_de_vigia`), nunca no código; `ConfigValidator` valida na carga e falha com mensagem clara; `nexusmod-api:1.0.0` deve estar no repositório Maven local (`mvn -pl nexusmod-api -am install -DskipTests` no clone do host). Use exatamente os nomes de módulos/pacotes/classes do §1.3–1.7 do `PLANO_EXECUCAO_TECNICA_v2.md`.

| Ordem | ID | Tarefa | Entregável / aceite mínimo |
| :---: | :---: | :--- | :--- |
| 1 | **F1-S1** | **Fundação Maven/plugin:** parent + módulos `core`, `app`, `presentation-java2d`, `presentation-gdx` (esqueleto), `plugin`, `testing`; POMs com deps (`nexusmod-api`/PF4J/SLF4J/FlatLaf `provided`, Gson 2.13.2, JUnit 5, libGDX/LWJGL3); `ConfigLoader`+`ConfigValidator`; `game_config.json` completo conforme §1.7 v2 (todas as seções, inclusive `lighthouse` e `posto_de_vigia`); `layout_01` com `lighthouseSector` central `(4,4)` + blueprint; `plugin.properties`/`CorsariosPlugin`/`CorsariosScreenProvider` esqueleto; `tools/test.sh`/`build.sh`; shade com relocations e `JarContentTest` | JAR do plugin carrega no NexusMod e abre tela vazia; `ConfigValidator` aceita config válida e rejeita inválida (teste); `mvn test` verde headless |
| 2 | **F1-S2** | **Regras puras + testes:** `FleetValidator`, `AngleRules` (D1), `DamageCalculator` (ângulo/pólvora/Evasão/Brace; Armadura=0 e Enseada=1 na F1), `RangeRules`, `LineOfSight` (ilha; D2), `ArenaMovementRules` (D4–D5), `BoardMovementRules` (subconjunto F1), `RngService` contrafactual (streams/counters), `StateHash` | JUnit verde: vetores F1 do Anexo A (1–12), `FleetValidator` (CA-F1-01), LoS/alcance/PA, determinismo de hash |
| 3 | **F1-S3** | **Núcleo do tabuleiro:** `MatchState`/`BoardState`, comandos/eventos, `ActionResolver`, `MatchFlow`, `TurnScheduler`, ativação (mover/coletar/engajar/encerrar), visão 3 setores, missão Pólvora (spawn/acúmulo/consumo; setor do Farol excluído do spawn), `EngagementRules` + `preview(state, attackerId, viewerPlayer)` (D20), `layout_01` com 8–12 blueprints, herança por `sectorBlueprint`, `lighthouseSector` reservado | Cenários `board_basic`, `missions_powder`, `engagement_basic`, `engagement_preview_matches` verdes e determinísticos |
| 4 | **F1-S4** | **Núcleo da arena:** `ArenaState`, implantação (`PlacementController`), turnos/ativações, PA total × movimento, giro/arcos, `WeaponRules` (Canhão Leve; Morteiro 3×3 com aliados e recorte de borda), `SkillRules` (Evasão), Brace, dano, afundamento, fim da arena | Cenários `arena_duel`, `arena_mortar_friendly_fire`, `arena_brace` verdes |
| 5 | **F1-S5** | **Colheita/Retorno/Fim:** persistência de Casco/Velame, consumo de bônus, remoção de afundados, resets, `VictoryChecker` (vitória/derrota/empate 0×0), `MatchStats` mínimo, transição para Resultado | Cenário `slice_full_match` (partida roteirizada) com `StateHash` estável em 3 execuções |
| 6 | **F1-S6** | **Apresentação Java2D greybox no host:** `CorsariosScreenController` (`ControllerContent<JPanel>`, tela única `corsarios.tela`), `PluginRuntime`/`GameSession`, `HumanInputSource`, `IsoMath`/picking, `CameraRig` (pan WASD/setas/arrastar, zoom roda, `Home`), `BoardPanel`/`BoardHUD`, `ArenaPanel`/`ArenaHUD`, `TargetPreview` (via core), `EngagementPreviewOverlay` (F3), `ShipStatePanel` (Mesa Aberta — subconjunto F1), 5 telas greybox, input mouse+teclado do GDD §C.1 (subconjunto F1), `DebugOverlay`, `ReplayLog`; esqueleto `presentation-gdx` compilando (recomendado: abrindo o slice) | Duas partidas hotseat completas jogadas dentro do NexusMod sem erro; pré-visualização = dano aplicado; prévia de engajamento = participantes reais visíveis; Mesa Aberta = estado |
| 7 | **F1-S7** | **Estabilização e entrega:** corrigir bugs, gerar JAR do plugin `v0.1.0` (+ desktop se ativo), tag Git, relatório de aceite com evidência de cada CA-F1-01..12, `DECISOES_TECNICAS.md` D1–D22 conferidas com GDD v1.2 §§I/J/K e Guia v1.2.1, `README_DEV.md` (como rodar `mvn test`/build/instalar no host/usar debug/seed) | JAR instala/carrega no NexusMod + relatório aprovado + 0 S1/S2 |

**Programador — trilha paralela (não bloqueia, corre junto):**

| ID | Tarefa | Entrega |
| :---: | :--- | :--- |
| **F1-P5** | Fixtures e cenários de regressão (`damage_vectors.json`, `movement_vectors.json`, frotas válidas/inválidas, `slice_full_match.json`, `engagement_preview_matches.json`, 3 blueprints de teste, `layout_01` com `lighthouseSector` reservado) e redação de `DECISOES_TECNICAS.md` D1–D22 | Contínuo; fechado em F1-S7 |
| **F1-P6** | Instrumentação de debug: `DebugOverlay` (fase, rodada, jogador ativo, PA/status do navio selecionado, seed, hash) e log estruturado de eventos por partida | Até F1-S6 |
| **F1-P7** | Pipeline de assets: loader de atlas JSON+PNG com âncora/pivô e nomenclatura do Guia de Arte §11, mesmo em greybox (prepara F2/F3 e o GDX) | Até F1-S6 |

**Pré-requisito de build (DVG-09/DVG-10):** validar cedo no F1-S1 que `nexusmod-api:1.0.0` instala/resolve e que o JAR com shade carrega no host real; o spike anterior em `/tmp/opencode/corsarios-poc` **não foi executado** e serve apenas como referência de POM/config.

---

## 3. AGENTE ARTISTA — Trilha Paralela (simultânea, sem conflito de arquivos)

**Regras gerais:** arte da Fase 1 é **POC + greybox + tokens**, não arte final. Nenhum valor numérico (dano, casco, alcance, duração) gravado em imagem. Exportar PNG RGBA sRGB com alpha limpo; sprites com 16 px de padding e pivô no centro da linha d'água; paleta e formas do Guia de Arte §2/§4/§8/§11. Nomenclatura do Guia §11 (`ship_*`, `tile_*`, `icon_*`, `vfx_*`), consumível pelo loader de atlas (F1-P7). Travessões e nomes na UI devem seguir os nomes canônicos: missão **Posto de Vigia**, marco **Farol do Arquipélago**, efeito **Vigia do Farol**.

| Ordem | ID | Tarefa | Entregável / critério |
| :---: | :---: | :--- | :--- |
| 1 | **F1-P2** | **Kit greybox legível** (prioridade máxima — usado em F1-S3/S6): tiles geométricos 9×9 e 12×12 (mar profundo, mar raso/espuma, ilha/rochedo) em 128×64 (2:1, âncora no centro); 4 silhuetas de casco em blocos distintos por porte — Escuna < Caravela < Fragata < Galeão; marcador de missão Pólvora; projétil/arco do Morteiro; footprint 3×3; marcação de alcance (verde `#7BE38E`), LoS (creme `#F4EBD9` / coral `#FF5B4A`), área 3×3 (âmbar `#F2A541`), arco de ângulo; anéis de seleção (ciano sólido + triângulo) e inimigo (coral tracejado + losango); **marcadores da prévia de engajamento** (raio de 2 setores, destaque do atacante, marca de participante puxado, setor de contato, indicador de distância por candidato) e **ícone de “arma já disparada”** para a Mesa Aberta | Até o fim de **F1-S3**; `assets/greybox/` com PNGs + JSON de âncoras; legível em 1920×1080 e 1280×800; nada depende apenas de cor |
| 2 | **F1-P1** | **POC de legibilidade “setor de mar + Escuna + seleção/alcance + proa”** (Guia §9): 1 setor de mar 128×64; Escuna corsária em **8 direções** (~192×192, 16 px padding, pivô no centro da linha d'água, proa inequívoca); anel ciano/coral; pips de PA; arco/seta de ângulo; cena de teste em 1920×1080 e 1280×800; parecer fundamentado recomendando a rota de produção — **2D isométrico pintado** × **3D estilizado low-poly com iluminação pintada** | Até **F1-S4**; `assets/poc_legibilidade/` + `RELATORIO_POC_LEGIBILIDADE.md` (custo/risco, prós/contras, recomendação); decisão do Produtor registrada antes da F2 |
| 3 | **F1-P3** | **Tokens de tema + ícones F1:** paleta (Guia §2) e tipografia (Cinzel; Barlow Condensed 600/700; IBM Plex Mono 500; fallbacks offline DejaVu/Liberation) como tokens em `theme/tokens.json`; 8 ícones 96×96 (contorno `#26201E` 2 px, acento latão): Canhão Leve, Morteiro, Manobra de Evasão, Brace, PA, Casco, Velame, Pólvora | Até **F1-S6**; `assets/icons/` + `theme/tokens.json`; ícones reconhecíveis a 48 px sem rótulo |
| 4 | **F1-P4** | **Áudio placeholder:** 6 SFX livres/registrados (canhão direto, morteiro, impacto no casco, afundar, coleta de missão, clique de UI) + 1 loop de mar de 30 s; `LICENCAS_AUDIO.md` com origem/licença de cada arquivo | Até **F1-S6**; `assets/audio/placeholder/`; não bloqueia entrega se atrasar, mas deve constar no relatório |
| 5 | **F1-P8** | **Silhuetas/estudo de forma dos 4 cascos** (greyscale, sem acabamento) e do kit de facção (Corsário: velas marfim, latão, linhas retas/simetria; Bucaneiro: velas remendadas, ferro oxidado, assimetria) para placeholder até a arte final da F2/F3 | Até **F1-S6**; `assets/concept/silhuetas_cascos.png` |

---

## 4. Critérios de aceite da fase (o que será cobrado na entrega)

1. **CA-F1-01..12 do PLANO v2 §3** todos demonstrados com evidência (passo a passo + log/captura): montagem e validações; dano (Anexo A 1–12); tabuleiro/visão/Pólvora; engajamento/implantação; arena/LoS/Morteiro/3×3; PA/giro/Brace; persistência/retorno; vitória/derrota/empate; determinismo por seed; **JAR do plugin carrega no NexusMod, joga 2 partidas de aceite a 60 fps em 1080p e `JarContentTest` verde**; **CA-F1-11 Prévia de Engajamento (F3)** (Anexo A vetor 36 + indicador de distância por candidato) e **CA-F1-12 Mesa Aberta — F1** (somente leitura, dados públicos idênticos ao `MatchState`).
2. **Arte:** F1-P2 entregue no prazo (F1-S3); F1-P1 e relatório de rota até F1-S4; F1-P3 até F1-S6; F1-P4 e F1-P8 no relatório final.
3. **Gate:** 0 bugs S1/S2 abertos; `mvn test` verde; `DECISOES_TECNICAS.md` (D1–D22, incluindo GDD v1.2 §§I/J/K conferidos) assinado pelo Game Designer/Produtor; `v0.1.0` tagueada; **JAR carrega no NexusMod**; (se desktop GDX ativo) build desktop abre o slice.
4. Só então a Fase 2 é aberta. Pedidos de mudança de escopo vão para o Orquestrador, não para a branch.

---

## 5. Formato de resposta desta ordem

Responder com: (a) confirmação de leitura e início; (b) dúvidas/objeções técnicas **apenas** sobre a Fase 1 (com proposta objetiva); (c) primeira entrega no prazo combinado com evidência; (d) status por ID (F1-S1..S7 / F1-P1..P9). Não implementar itens fora do escopo desta ordem.

— *Coordenador Técnico*
