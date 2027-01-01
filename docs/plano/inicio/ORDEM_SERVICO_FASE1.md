# [ORDEM DE SERVIÇO — FASE 1: PROTÓTIPO CORE]

> **Revisão v1.1 (escopo aprovado pelo usuário — Ideias 3 e 5):** entram na Fase 1, como **somente leitura/sem regra nova**, a **Prévia de Engajamento** e a **Mesa Aberta — subconjunto F1** (Ideia 3). O **Farol do Arquipélago** (Ideia 5) entra apenas como dado reservado no `layout_01` (`lighthouseSector` + blueprint), **sem regra ativa na F1**. Mapa de Ameaça e a regra do Vigia do Farol ficam para a F2. Demais ideias do relatório do Pesquisador seguem não aprovadas (pós-MVP). Onde o GDD v1.2 ou o Guia de Arte atualizado divergirem deste texto, vale a versão mais nova — avisar o Coordenador Técnico.

**Para:** Agente Programador e Agente Artista
**De:** Coordenador Técnico (Tech Lead) · **cc:** Orquestrador (Produtor)
**Assunto:** Início imediato da Fase 1 — Vertical Slice Greybox (`v0.1.0`)
**Documentos de referência (leiam antes de começar):**
`plano/inicio/PLANO_EXECUCAO_TECNICA.md` (§1 Arquitetura, §1.7 Config, §1.9 Decisões Técnicas, §3 Fase 1, Anexo A), `GDD_v1.1_Completo.md` (= `GDD.md`) e, quando publicado, `GDD_v1.2_Completo.md`, `Guia_de_Arte.md` (versão atualizada), `BRIEFING_FONTE.md` — em `Documentos/corsarios_vs_bucaneiros/`.

---

## 1. Missão da fase (o que o jogo faz ao final)

Jogo em **hotseat local (2 pessoas no mesmo PC)**, em **greybox**, com o loop completo ponta a ponta:
**Montagem (100 pts, 1–5 navios, 4 cascos) → Tabuleiro 9×9 (mover, visão de 3 setores, coletar Pólvora, engajar) → Arena 12×12 (implantar, turnos, PA, giro, ângulo, LoS, Canhão Leve, Morteiro 3×3 com fogo amigo, Brace, Manobra de Evasão) → Retorno (Casco/Velame persistem; afundados saem) → Fim (vitória/derrota/empate) → Resultado (revanche).**

**Build de entrega:** `v0.1.0`, exportada para **Windows x86_64** e **Linux x86_64**.

**Escopo incluído na Fase 1 (e SÓ ele):**
- 4 cascos (Escuna 12, Caravela 18, Fragata 26, Galeão 34; PA, Casco, Velame, Movimento e slots do GDD §3); facção só como cor/rótulo no greybox.
- 2 armas: **Canhão Leve** (direto, 2 PA, alcance 5, dano 12) e **Morteiro** (arco, 3 PA, alcance 8, dano 18, área 3×3, ignora LoS/ângulo/Armadura, atinge aliados).
- 1 skill ativa: **Manobra de Evasão** (4 pts, 1 PA, +3 Defesa até o início do próximo turno do navio, 1 uso/turno) + **Brace** (PA não gasto = carga; −4 por carga; todas consumidas no próximo ataque recebido; expiram no início da próxima ativação).
- 1 missão: **Caixa de Suprimentos de Pólvora** (+25% dano de arma na próxima arena do navio; consumida ao fim dessa arena, mesmo sem uso), com a regra completa de spawn (2 iniciais, máx. 3, +1/rodada, ≥3 setores de qualquer navio, setor navegável/livre), coleta ao terminar a ativação e acúmulo (máx. 1 por tipo; novo substitui).
- Tabuleiro: 1 layout (`layout_01`) com 8–12 blueprints de arena 12×12; mar aberto + ilha/rochedo (intransponível, bloqueia LoS e tiros diretos); visão tática de 3 setores; engajamento a ≤1 setor inimigo puxando participantes a ≤2 setores do atacante (dos dois lados). O `layout_01` já inclui o campo **`lighthouseSector`** (setor fixo do Farol do Arquipélago, área central, fora do anel externo, com seu blueprint), **sem nenhuma regra ativa na F1** — é apenas dado reservado para a F2 (Ideia 5).
- **Leitura tática — Ideia 3 aprovada (somente leitura, sem regra nova):**
  - **Prévia de Engajamento:** ao selecionar um navio elegível a engajar, antes de confirmar, destacar no tabuleiro todos os navios dos dois lados a ≤2 setores do atacante que serão puxados (mesma regra de `EngagementRules.participants`), com contador por lado ("você leva 2 · inimigo leva 1"), destaque do navio atacante e indicação do setor de contato; mostrar o raio de 2 setores para cada navio candidato do jogador ativo; cancelar não altera estado. API: `EngagementRules.preview(state, attackerShipId)`.
  - **Mesa Aberta — subconjunto F1:** ao clicar ou passar o mouse em qualquer navio (aliado ou inimigo visível), painel compacto só com informação pública: armas já disparadas nesta ativação/turno, Evasão (usada/disponível), cargas de Brace, bônus de Pólvora carregado, Casco, Velame e proa; navio inimigo fora da visão não abre painel; somente leitura.
- Arena: implantação (defensor escolhe a borda; 3 fileiras; proa em 8 direções; defensor posiciona primeiro, alternando; atacante age primeiro), turnos completos, ativação de cada navio, PA total × PA de movimento, movimento, giro 90° grátis + giros extras a 1 PA, armas, skill, Brace, dano, afundamento, fim da arena com 0 navios de um lado.
- Retorno/Colheita/Fim: persistência de Casco e Velame, remoção de afundados, consumo de bônus, resets, `VictoryChecker` (vitória, derrota, empate 0×0 no mesmo evento).
- 5 telas greybox: Menu Principal (Jogar/Sair), Montagem (P1 depois P2), Tabuleiro, Arena, Resultado (motivo + revanche + menu).
- Ferramentas: `DebugConsole` (seed/estado), `ReplayLog`, suíte de testes GUT headless, script de exportação, cenários de teste.

**NÃO faz parte da Fase 1 — proibido adiantar:** Tempestade; recife, enseada, vento, neblina; Caronada, Canhão Longo, Tiro de Corrente; Blindagem Reforçada, Velas de Corrida, Reparo de Emergência, Barris de Piche, Cortina de Fumaça; fogo de piche; Sobrecarga; empurrão; missões Náufrago/Blindagem/Posto de Vigia / Farol; **Mapa de Ameaça**; **regra do Farol do Arquipélago / efeito Vigia do Farol** (só o dado `lighthouseSector` no layout); IA/bot; layouts 02–03; arte final, animação, VFX, áudio de produção; opções/acessibilidade; online; save de partida; telas de tutorial.

---

## 2. AGENTE PROGRAMADOR — Trilha Sequencial (bloqueante: só avance com a anterior verde)

**Regras gerais:** Godot 4.4+ com GDScript tipado; `res://core/` é simulação pura (sem nós, sem `Input`, sem `Time`, sem `randi()` fora de `RngService`); toda mutação passa por `ActionResolver.resolve(state, command) -> Array[GameEvent]`; todos os números de regra ficam em `res://data/config/game_config.json` (nunca no código); `ConfigDB` valida o arquivo na carga e falha com mensagem clara. Consulte nomes de classes e pastas no §1.3–1.7 do `PLANO_EXECUCAO_TECNICA.md` (use exatamente esses nomes).

| Ordem | ID | Tarefa | Entregável / aceite mínimo |
| :---: | :---: | :--- | :--- |
| 1 | **F1-S1** | Fundação: projeto Godot, pastas do §1.3, autoloads `App`, `ConfigDB`, `EventBus`, `RngService`, `SceneRouter`; `game_config.json` completo conforme §1.7 (todas as seções do GDD já presentes, mesmo as não usadas na F1) + validação de schema/integridade; GUT configurado; script de exportação Windows/Linux | Build vazia exporta e abre; `ConfigDB` aceita a config e rejeita config inválida (teste); `./tools/test.sh` e `./tools/build.sh` funcionam |
| 2 | **F1-S2** | Regras puras + testes: `FleetValidator`, `AngleRules` (D1), `DamageCalculator` (ângulo/pólvora/Evasão/Brace; Armadura=0 e Enseada=1 nesta fase), `RangeRules`, `LineOfSight` (bloqueio por ilha; D2), `ArenaMovementRules` (D4–D5), `BoardMovementRules` (subconjunto F1), `StateHash` | Suíte GUT verde com todos os vetores F1 do Anexo A (itens 1–12) + `FleetValidator` (CA-F1-01) + testes de LoS/alcance/PA |
| 3 | **F1-S3** | Núcleo do tabuleiro: `MatchState`, `BoardState`, comandos/eventos, `ActionResolver`, `MatchFlow`, `TurnScheduler`, ativação de navio (mover/coletar/engajar/encerrar), visão 3 setores, missões Pólvora (spawn/acúmulo/consumo), `EngagementRules` + **`EngagementRules.preview(state, attackerShipId)`** (D20), `layout_01.json` com 8–12 blueprints 12×12, herança por `sectorBlueprint` e campo reservado **`lighthouseSector`** (sem regra na F1) | Cenários headless `board_basic`, `missions_powder`, `engagement_basic`, **`engagement_preview_matches`** verdes e determinísticos |
| 4 | **F1-S4** | Núcleo da arena: `ArenaState`, implantação (`PlacementController`), turnos/ativações, PA total × movimento, giro/arcos, `WeaponRules` (Canhão Leve; Morteiro 3×3 com aliados e recorte de borda), `SkillRules` (Evasão), Brace, dano, afundamento, fim da arena | Cenários `arena_duel`, `arena_mortar_friendly_fire`, `arena_brace` verdes |
| 5 | **F1-S5** | Colheita/Retorno/Fim: retorno com persistência de Casco/Velame, consumo de bônus, remoção de afundados, resets, `VictoryChecker` (vitória/derrota/empate 0×0), `MatchStats` mínimo, transição para Resultado | Cenário `slice_full_match` (partida inteira roteirizada) com `StateHash` estável em 3 execuções |
| 6 | **F1-S6** | Apresentação greybox: `MatchController`, `IInputSource`/`HumanInputSource`, `IsoMath`/picking, câmera isométrica (pan WASD/setas/arrastar, zoom na roda, `Home`), `BoardView`/`BoardHUD`, `ArenaView`/`ArenaHUD`, `TargetPreview` (alcance, LoS, área 3×3, custo em PA, dano estimado — usando as mesmas regras do core), **`EngagementPreview` (prévia de engajamento — Ideia 3)** e **`ShipStatePanel` (Mesa Aberta — subconjunto F1, Ideia 3)**, telas Menu/Montagem/Tabuleiro/Arena/Resultado em greybox, input mouse+teclado do GDD §C.1 no subconjunto F1, `DebugConsole`, `ReplayLog` | Duas partidas hotseat completas jogadas no editor sem erro; pré-visualização = dano aplicado; prévia de engajamento idêntica aos participantes reais; painel da Mesa Aberta idêntico ao estado |
| 7 | **F1-S7** | Estabilização e entrega: corrigir bugs, exportar `v0.1.0` Windows e Linux, tag Git, relatório de aceite com evidência de cada CA-F1-01..12, `DECISOES_TECNICAS.md` preenchido com D1–D21 (D19–D21 = Ideias 3 e 5, a conferir com o GDD v1.2), `README_DEV.md` (como rodar testes, exportar, usar console/seed) | Build `v0.1.0` nas duas plataformas + relatório aprovado |

**Programador — trilha paralela (não bloqueia, mas corre junto):**

| ID | Tarefa | Entrega |
| :---: | :--- | :--- |
| **F1-P5** | Fixtures e cenários de regressão (`tests/fixtures/damage_vectors.json`, `movement_vectors.json`, frotas válidas/inválidas, roteiro `slice_full_match.json`, cenário `engagement_preview_matches`, 3 blueprints de teste, `layout_01` com `lighthouseSector` reservado) e redação de `DECISOES_TECNICAS.md` com as decisões D1–D21 propostas no `PLANO_EXECUCAO_TECNICA.md` §1.9 (D19–D21 = Ideias 3 e 5, a conferir com o GDD v1.2) | Contínuo; fechado em F1-S7 |
| **F1-P6** | Instrumentação de debug: overlay de estado (fase, rodada, jogador ativo, PA/status do navio selecionado, seed), log estruturado de eventos por partida | Até F1-S6 |
| **F1-P7** | Pipeline de importação de assets: leitura de atlas JSON + PNG com âncora/pivô e nomenclatura do Guia de Arte §11, mesmo que os sprites ainda sejam greybox | Até F1-S6 (prepara F2/F3) |

---

## 3. AGENTE ARTISTA — Trilha Paralela (simultânea à do Programador, sem conflito de arquivos)

**Regras gerais:** arte de Fase 1 é **POC + greybox + tokens**, não arte final. Nada de valores numéricos (dano, casco, alcance, duração) gravados em imagem. Exportar PNG RGBA sRGB com alpha limpo; sprites com 16 px de padding e pivô no centro da linha d'água; paleta e formas do Guia de Arte §2/§4/§8/§11. Todo arquivo vai para `assets/` com a nomenclatura do Guia de Arte §11 (`ship_*`, `tile_*`, `icon_*`, `vfx_*`).

| Ordem | ID | Tarefa | Entregável / critério |
| :---: | :---: | :--- | :--- |
| 1 | **F1-P2** | **Kit greybox legível** (prioridade máxima — o Programador usa em F1-S3/S6): tiles geométricos 9×9 e 12×12 (mar profundo, mar raso/espuma, ilha/rochedo) em 128×64 (2:1, âncora no centro); 4 silhuetas de casco em blocos distintos por porte — Escuna < Caravela < Fragata < Galeão; marcador de missão Pólvora; projétil/arco do Morteiro; footprint 3×3; set de marcação de alcance (verde `#7BE38E`), LoS (creme `#F4EBD9` / coral `#FF5B4A`), área 3×3 (âmbar `#F2A541`), arco de ângulo; anéis de seleção (ciano sólido + triângulo) e inimigo (coral tracejado + losango); **marcadores da prévia de engajamento** (raio de 2 setores, destaque do atacante, marca de participante puxado, setor de contato) e **ícone de "arma já disparada"** para a Mesa Aberta | Até o fim de **F1-S3**; `assets/greybox/` com PNGs + JSON de âncoras; legível em 1920×1080 e 1280×800; nada depende apenas de cor |
| 2 | **F1-P1** | **POC de legibilidade "setor de mar + Escuna + seleção/alcance + proa"** (Guia de Arte §9, ordem sugerida 1): 1 setor de mar 128×64; Escuna corsária em **8 direções** (~192×192, 16 px padding, pivô no centro da linha d'água, proa inequívoca); anel ciano/coral; pips de PA (bala preenchida × vazada); arco/seta de ângulo; cena de teste em 1920×1080 e 1280×800; parecer fundamentado recomendando a rota de produção — **2D isométrico pintado à mão** (Guia de Arte §1/§11) × **3D estilizado low-poly com iluminação pintada** (alternativa do Guia de Arte §1) | Até **F1-S4**; `assets/poc_legibilidade/` + `RELATORIO_POC_LEGIBILIDADE.md` (inclui custo/risco, prós/contras e recomendação); decisão do Produtor registrada antes da F2 |
| 3 | **F1-P3** | **Tokens de tema + ícones F1:** cores da paleta (Guia de Arte §2) e tipografia (Cinzel; Barlow Condensed 600/700; IBM Plex Mono 500; fallbacks offline DejaVu/Liberation disponíveis) como tokens em `ui/theme/`; 8 ícones 96×96 (estilo flat-shaded, contorno `#26201E` 2 px, acento latão): Canhão Leve, Morteiro, Manobra de Evasão, Brace, PA, Casco, Velame, Pólvora | Até **F1-S6**; `assets/icons/` + `ui/theme/tokens.json`; ícones reconhecíveis a 48 px sem rótulo |
| 4 | **F1-P4** | **Áudio placeholder:** 6 SFX livres/registrados (canhão direto, morteiro, impacto no casco, afundar, coleta de missão, clique de UI) + 1 loop de mar de 30 s; `LICENCAS_AUDIO.md` com origem/licença de cada arquivo | Até **F1-S6**; `assets/audio/placeholder/`; não bloqueia entrega se atrasar, mas deve estar no relatório |
| 5 | **F1-P8** | **Silhuetas/estudo de forma dos 4 cascos** (greyscale, sem acabamento) e do kit de facção (Corsário: velas marfim, latão, linhas retas/simetria; Bucaneiro: velas remendadas, ferro oxidado, assimetria), para o Programador usar como placeholder até a arte final da F2/F3 | Até **F1-S6**; `assets/concept/silhuetas_cascos.png` |

---

## 4. Critérios de aceite da fase (o que será cobrado na entrega)

1. **CA-F1-01..12 do ROADMAP §3** todos demonstrados com evidência (passo a passo + log/gravação): montagem e validações; dano (Anexo A 1–12); tabuleiro/visão/Pólvora; engajamento/implantação; arena/LoS/Morteiro/3×3; PA/giro/Brace; persistência/retorno; vitória/derrota/empate; determinismo por seed; build Windows+Linux jogando 2 partidas de aceite a 60 fps em 1080p; **CA-F1-11 prévia de engajamento** (Anexo A, vetor 36) e **CA-F1-12 Mesa Aberta — F1** (somente leitura, dados públicos idênticos ao `MatchState`).
2. **Arte:** F1-P2 entregue no prazo (F1-S3); F1-P1 e relatório de rota até F1-S4; F1-P3 entregue até F1-S6; F1-P4 e F1-P8 no relatório final.
3. **Gate:** 0 bugs S1/S2 abertos; testes verdes; `DECISOES_TECNICAS.md` (D1–D21, incluindo as Ideias 3 e 5 conferidas com o GDD v1.2 e o Guia de Arte atualizado) assinado pelo Game Designer/Produtor; `v0.1.0` tagueada.
4. Só então a Fase 2 é aberta. Pedidos de mudança de escopo vão para o Orquestrador, não para a branch.

## 5. Formato de resposta desta ordem

Responder com: (a) confirmação de leitura e início; (b) dúvidas/objeções técnicas **apenas** sobre a Fase 1 (com proposta objetiva); (c) primeira entrega no prazo combinado com evidência; (d) status por ID (F1-S1..S7 / F1-P1..P8). Não implementar itens fora do escopo desta ordem.

— *Coordenador Técnico*
