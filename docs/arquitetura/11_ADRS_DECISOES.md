# 11 — ADRs e Decisões Técnicas

Formato: ADR curto (contexto → decisão → consequências). Decisões D1–D21 do Plano §1.9 são **adotadas** e operacionalizadas nos módulos indicados em `03`/`10`, **ajustadas ao GDD v1.2** (publicado em 31/12/2026; §§I/J/K) e ao Guia de Arte v1.2.1 onde houver divergência; ambiguidades estão em `12`.

## Revisão GDD v1.2 (31/12/2026) — o que mudou em relação ao Plano

- **Nomes canônicos (GDD §J.1):** missão = **Posto de Vigia** (sem “/Farol”); marco fixo = **Farol do Arquipélago**; efeito = **Vigia do Farol**. Config usa `posto_de_vigia` (substitui `posto_de_vigia_farol` do Plano §1.7; sem código implementado ainda).
- **Farol (§J):** 1 por mapa no setor central fixo (linha 5, coluna 5 = `(4,4)` 0-indexado), navegável, sem custo extra, não bloqueia LoS, sem spawn de missão, não é missão; verificação no início da rodada **após o spawn de missões** (Tempestade → spawn → encerra Vigia/verifica Farol → contadores de revelação → primeiro turno); se o setor está em Tempestade, ninguém recebe; revela posições e movimentos executados (origem → destino); módulo **MVP opcional/desligável por flag** (se desligado, setor volta ao terreno normal).
- **Leitura Tática (§I):** F1/F2/F3 opcionais e desligáveis individualmente nas Opções; F1 (Mapa de Ameaça) só Arena, desligado por padrão, `V` alterna, considera **apenas inimigos que ainda não ativaram na rodada**, PA previsto sem gasto (Sobrecarga não reduz PA de tiro), armas individuais, sem previsão de movimento/rota, fogo ativo 3×3 + contorno de poças apagadas; F2 (Mesa Aberta) só navio visível, campos §I.3 (Reparo 0/1 nesta arena); F3 (Prévia de Engajamento) não revela ocultos em Neblina Densa, exibe aviso e indicador de distância por candidato.
- **Reparo de Emergência (§K):** GDD recomenda 1 uso por navio por arena, redefinido ao entrar em nova arena (alinhado à ADR-0011); pendente de validação final do Produtor.
- **Config:** `gddVersion: "1.2"`. Onde Plano D19–D21 divergir do GDD v1.2, prevalece o GDD v1.2.

## Linha do tempo de decisões

| ID | Decisão | Status |
| :--- | :--- | :--- |
| ADR-0001 | Stack Java 25 + Java2D + libGDX; **rejeição do Godot 4.4** | Aceita (remit) |
| ADR-0002 | Build Maven multi-módulo | Aceita |
| ADR-0003 | Plugin JAR PF4J para o NexusMod, sem tocar no host | Aceita |
| ADR-0004 | Java2D é a apresentação embutida (primária); libGDX é o front-end desktop secundário; embed GL em Swing fica fora do MVP | Aceita |
| ADR-0005 | Núcleo imutável + `ActionResolver` comando→evento como única porta de mutação | Aceita |
| ADR-0006 | Config única `game_config.json` + layouts JSON no classpath; validação bloqueante | Aceita |
| ADR-0007 | Gson no core relocado no shade; dependências do host `provided` | Aceita |
| ADR-0008 | Uma única tela central no host (`corsarios.tela`) com roteamento interno | Aceita |
| ADR-0009 | Sessão em `PluginRuntime`, fora do controller descartável; snapshot opcional em `pluginSettings()`/ambiente | Aceita |
| ADR-0010 | `MOVE_SHIP` único para tabuleiro e arena; fases explícitas `BOARD_SETUP`/`ARENA_HARVEST` | Aceita |
| ADR-0011 | Reparo de Emergência: 1 uso por navio por arena, reset ao entrar em nova arena ("batalha" = arena) | Aceita; alinhada ao GDD v1.2 §K; pendência do Produtor |
| ADR-0012 | RNG contrafactual por stream/counter (estado inclui contadores; consultas não consomem RNG) | Aceita |
| ADR-0013 | Áudio via `javax.sound.sampled` (WAV PCM no MVP); áudio libGDX desabilitado | Aceita com risco de tamanho |
| ADR-0014 | Farol do Arquipélago é regra de tabuleiro localizada; Leitura Tática é somente leitura | Aceita (escopo aprovado) |
| ADR-0015 | Sem online/rede no MVP; arquitetura preparada (InputSource + replay + hash) | Aceita |

---

## ADR-0001 — Stack Java/Java2D/libGDX; rejeição do Godot

**Contexto:** o remit do Arquiteto e a instrução do Produtor vinculam o jogo a Java, Java2D e libGDX, como plugin do NexusMod. O Plano do Coordenador Técnico sugeriu Godot 4.4+/GDScript/GUT/export Godot.
**Decisão:** adotar Java 25 + Java2D/Swing (no host) + libGDX/LWJGL3 (desktop) e rejeitar Godot para esta frente. Preservar objetivos, fases, critérios de aceite e decisões D1–D21 do Plano traduzindo os artefatos para a stack Java (`09`).
**Consequências:** Maven/JUnit substituem Godot/GUT; cenas/nós viram módulos/pacotes; export `.exe` vira JAR de plugin (+ zip desktop); equipe precisa de desenvolvedores Java, não GDScript.

## ADR-0002 — Maven multi-módulo

**Contexto:** o NexusMod e seus plugins de exemplo usam Maven com Java 25 e `nexusmod-api:1.0.0`; o plugin precisa de shade com relocations e PF4J annotation processor.
**Decisão:** Maven multi-módulo (`core`, `app`, `bot`, `presentation-java2d`, `presentation-gdx`, `plugin`, `testing`).
**Consequências:** reutiliza o fluxo `mvn -pl nexusmod-api -am install -DskipTests` e `mvn clean package`; sem Gradle (não há necessidade multi-linguagem).

## ADR-0003 — Plugin JAR PF4J para o NexusMod

**Contexto:** o host suporta plugins JAR com `plugin.properties`, classe `org.pf4j.Plugin`, `@Extension` com `@Inject PluginServices`, hot deploy em `plugins/`.
**Decisão:** distribuir o jogo como `plugin.id=corsarios`, `@Extension ScreenProvider`, serviços do host acessados só pelo adaptador `HostAdapter`. Não modificar o repositório NexusMod nem classes do host.
**Consequências:** hot deploy/atualização pelo host; limites do host (Swing/JPanel, sem GL embutido) definem a apresentação; `stop()` precisa liberar tudo; classloader novo por unload não preserva memória.

## ADR-0004 — Java2D primário × libGDX secundário

**Contexto:** a tela central do host é Swing/FlatLaf (`ControllerContent<JPanel>`); libGDX Lwjgl3 abre janela GLFW própria e não tem embed suportado em `JPanel`. O remit exige ambos.
**Decisão:**
1. Apresentação embutida no NexusMod = Java2D + Swing (todos os cinco telas/HUDs/overlays em `JPanel`).
2. Front-end desktop = libGDX/LWJGL3 (janela própria), reutilizando `core`+`app`+`bot`, para 60 fps/atlas/VFX.
3. Embed GL offscreen em Swing (FBO→`BufferedImage`) fica como evolução futura atrás de `RenderPort`, fora do MVP.
**Consequências:** duas apresentações a manter na paridade funcional; Java2D é a prioridade de aceite no host; libGDX deve ficar compilando/jogável desde a F1 (esqueleto) para reduzir risco na F3; nenhuma regra é duplicada.

## ADR-0005 — Núcleo imutável + comando→evento

**Contexto:** requisito de determinismo, replay, bot pela mesma porta, testes headless e base para online.
**Decisão:** `MatchState` record imutável; mutação apenas via `ActionResolver.resolve(state, Command) -> Resolution{state, events, stateChanged}`; comando inválido não muta estado e emite `CommandRejected`; UI/bot/replay/testes são todos `InputSource`.
**Consequências:** núcleo testável sem janela; necessidade de copiar coleções; previews são funções puras e nunca chamam `resolve`; eventos são a única fonte de VFX/áudio/animação.

## ADR-0006 — Config única e layouts JSON

**Contexto:** GDD §7.2 exige tabela única de tuning; o Plano §1.7/§1.9 define `game_config.json` e layouts com blueprints/herança/Farol.
**Decisão:** todos os números de regra em `game_config.json`; mapas em `maps/layout_XX.json` (9×9 setores + 8–12 `arenaBlueprints` 12×12 + `lighthouseSector`); validação bloqueante na carga (`ConfigValidator`); `gddVersion` e `schemaVersion` obrigatórios.
**Consequências:** tuning sem recompilar; cenários/goldens dependem do `configHash`; proibido hard-code de números de regra; layout do Farol deve ter blueprint correspondente.

## ADR-0007 — Gson no core e relocação no shade

**Contexto:** serialização de config/estado/replay; risco de conflito de classpath com o host (mesma JVM, PF4J).
**Decisão:** usar Gson 2.13.2; `core` pode depender de Gson para codec (sem IO); shade reloca `com.google.gson` para `com.dsg.corsarios.shaded.gson`; `nexusmod-api`, PF4J, SLF4J e FlatLaf ficam `provided`.
**Consequências:** um único JSON codec para host/GDX/testes; revisar JAR final (nenhum `com/dsg/nexusmod/**` ou `org/pf4j/**` sombreado; `META-INF/services` mesclados corretamente).

## ADR-0008 — Tela central única

**Contexto:** o host oferece menu lateral com `ScreenDefinition`s e descarta o controller ao navegar para outra tela; o jogo tem fluxo interno Menu→Montagem→Tabuleiro⇄Arena→Resultado.
**Decisão:** registrar uma única tela `corsarios.tela` ("Corsários vs Bucaneiros", grupo "Jogos") cujo controller usa `CardLayout`/estado de fluxo interno para as 5 telas e overlays (Opções/Pausa).
**Consequências:** fluxo preservado, uma entrada no menu; menos integração com navegação do host; todo o ciclo de vida está em `@OnInit/@OnHide/@OnDispose` do controller.

## ADR-0009 — Sessão em `PluginRuntime`

**Contexto:** o host descarta o controller ao trocar de tela (reabrir cria nova instância); o jogador não deve perder a partida ao visitar outra tela do NexusMod.
**Decisão:** manter `GameSession` (estado + config + settings) em `PluginRuntime` ligado ao plugin; controller apenas vincula/desvincula; em `@OnHide` para timers/workers; `Plugin.stop()` faz shutdown e, na F2, salva snapshot se habilitado; snapshot JSON com versões/hashes em `pluginSettings()`/diretório do plugin.
**Consequências:** memória mantida enquanto o plugin está carregado; unload/hot deploy perde memória (retomada via snapshot); snapshot incompatível volta ao menu com aviso.

## ADR-0010 — `MOVE_SHIP` único e fases explícitas

**Contexto:** o Plano lista `MOVE_SHIP` em `BOARD_TURN` e movimento de arena por PA; há também `ROTATE_SHIP`, `FIRE_WEAPON`, `USE_SKILL`.
**Decisão:** usar `MOVE_SHIP{shipId, path[]}` em `BOARD_TURN` e em `ARENA_TURNS` (custo em PA validado pela fase); manter `BOARD_SETUP` e `ARENA_HARVEST` explícitos conforme máquina de estados do Plano; `DECLARE_ENGAGEMENT` válido ao final do movimento no tabuleiro.
**Consequências:** menos tipos de comando; regras de custo diferem por fase dentro de `BoardMovementRules` vs `ArenaMovementRules`; testar ambos os contextos.

## ADR-0011 — Reparo de Emergência: "batalha" = arena

**Contexto:** GDD v1.1 §5.5 dizia "1 uso por navio por batalha"; §6 dizia "Reseta ao entrar numa nova arena". O **GDD v1.2 §K** resolve a ambiguidade recomendando **1 uso por navio por arena (batalha = arena), redefinido ao entrar em nova arena**, com custo 5 pts, 2 PA e cura 15 inalterados, uso somente em arena, não acumulável e não recuperado por rodadas/Posto de Vigia/Farol (AC-K1..K5); decisão editorial do GD ainda **sujeita à validação do Produtor**.
**Decisão:** adotar a recomendação do GDD v1.2 §K: **1 uso por navio por arena**, resetando ao entrar em nova arena (`usedThisBattle` zerado no início de `ARENA_DEPLOY`/entrada do navio na arena; `used` não é restaurado no tabuleiro; o navio afundado não retorna).
**Consequências:** testes `reparo_duas_arenas` cobrem AC-K1..K5; Mesa Aberta mostra “0/1” ou “1/1 nesta arena”; **pendente apenas de confirmação do Produtor** (`12`); se o Produtor decidir "1 uso por partida", muda apenas o ponto de reset (regra/flag) e o teste.

## ADR-0012 — RNG contrafactual por stream/counter

**Contexto:** determinismo/replay e necessidade de consultas (preview/threat map/visão) não consumirem RNG; streams independentes (`board_init`, `mission_spawn`, `bot`).
**Decisão:** cada stream tem `counter` persistido no `MatchState` (ou estrutura `RngCounters` no estado/hash); `next(stream)` deriva o valor de `splitmix64(streamSeed, counter++)`, com `streamSeed = SHA-256(seed + "|" + streamName)` (8 primeiros bytes). Implementação explícita em Java puro, com vetores de teste próprios.
**Consequências:** reprodução robusta; o hash cobre o consumo de RNG; adicionar uma chamada de RNG no meio de uma regra muda golden hashes (esperado, revisar cenários); consultas não consomem RNG por construção.

## ADR-0013 — Áudio via `javax.sound.sampled`

**Contexto:** libGDX traz backend de áudio (OpenAL/JOrbis/JLayer) e nativos extras; o host é Java/Swing; queremos menos nativos e um único motor de áudio nas duas apresentações.
**Decisão:** desabilitar áudio do libGDX; usar `javax.sound.sampled` em thread dedicada via `AudioPort`; formato **WAV PCM** (16-bit, 44.1 kHz) no MVP; músicas/ambiências longas podem ser OGG se adicionarmos decodificador (avaliar tamanho do WAV em F3).
**Consequências:** sem dependência OpenAL; WAV ocupa mais espaço (monitorar tamanho do JAR/zip; se proibitivo, adicionar JOrbis/JLayer no desktop e decodificação no plugin); volumes/mudo persistidos; `stop()` fecha linhas de áudio.

## ADR-0014 — Farol e Leitura Tática como escopo aprovado separado

**Contexto:** o usuário aprovou as Ideias 3 (Pacote Leitura Tática) e 5 (Farol do Arquipélago); as demais 24 ideias do relatório do Pesquisador não foram aprovadas. O **GDD v1.2 §§I/J/K** incorporou e operacionalizou as duas ideias, resolveu a colisão de nomes (missão **Posto de Vigia**, marco **Farol do Arquipélago**, efeito **Vigia do Farol**) e o Guia de Arte v1.2.1 foi harmonizado; o Plano tinha D19–D21 com detalhes diferentes (Mapa de Ameaça prevendo movimento; ordem do pipeline) — prevalece o GDD v1.2.
**Decisão:**
- Leitura Tática (GDD §I) = apresentação/consultas puras (`EngagementRules.preview`/F3, `ShipStatePanel`/F2, `ThreatRules`/F1), sem comando/evento de domínio, com F1/F2/F3 opcionais e desligáveis individualmente nas Opções (preferência local). Prévia de Engajamento (F3) e Mesa Aberta (F2, subconjunto) desde a F1; Mesa Aberta completa e Mapa de Ameaça (F1) na F2, na ordem sugerida F3 → F2 → F1. F1 só Arena, desligado por padrão (`V`), apenas inimigos que ainda não ativaram na rodada, PA previsto sem gasto, armas individuais, sem previsão de movimento/rota; F2 só navio visível; F3 não revela ocultos em Neblina Densa (aviso) e mostra distância por candidato.
- Farol (GDD §J) = regra de tabuleiro (`BoardState.lighthouse`, `LighthouseRules`, pipeline Tempestade → spawn → Farol → revelações → turno, `VisibilityRules`), **não** carta de missão; exatamente 1 por mapa no **centro `(4,4)`** (linha 5, coluna 5), navegável, sem spawn de missão; efeito `Vigia do Farol` revela posições e movimentos executados; se o setor está em Tempestade, ninguém recebe; **módulo MVP opcional/desligável por flag** (GDD §J.8) — `lighthouseSector` reservado na F1, regra ativa na F2 se o Produtor mantiver no MVP, arte final na F3.
**Consequências:** nomes e assets distintos; `lighthouse.enabled` e toggles de F1/F2/F3 nas Opções; demais ideias só pós-MVP; se o Farol for cortado para pós-MVP, nenhum retrabalho no loop (regra fica atrás da flag).

## ADR-0015 — Sem online no MVP

**Contexto:** GDD §D.4 coloca online 1v1 como pós-MVP; o MVP é hotseat + Duelo vs Bot.
**Decisão:** não abrir sockets, não criar salas, não implementar rede/lobby no MVP. A arquitetura já isola `InputSource`/comandos/estado imutável/hash/replay, base para host autoritativo no pós-MVP.
**Consequências:** nenhuma dependência de rede no JAR; qualquer trabalho de rede futura deve seguir a skill `rede-socket` do host e aprovação do Produtor.

---

## Decisões D1–D21 (adotadas do Plano §1.9)

Todas aceitas como norma operacional, sujeitas a assinatura do Game Designer/Produtor em `DECISOES_TECNICAS.md` (documento de projeto do GD) e a teste vetorial próprio. Resumo do mapeamento:

| D | Tema | Implementação |
| :-: | :--- | :--- |
| D1 | Ângulo em 8 direções (delta wrap8; ≤1 frontal, 2–3 lateral, 4 popa; Morteiro frontal) | `AngleRules` |
| D2 | LoS supercover; qualquer célula atravessada bloqueia; empate em quina bloqueia | `LineOfSight` |
| D3 | Alcance Chebyshev; neblina limita a 4; sem PA/alcance não atira | `RangeRules` |
| D4 | Giro 90° grátis/ativação; extra 1 PA; 8 direções | `ArenaMovementRules` |
| D5 | PA total × PA movimento; Náufrago +1 PA não aumenta teto | `ArenaMovementRules` |
| D6 | Movimento no tabuleiro: caminho, recife 2/−1 Velame, vento ≥1 passo, teto Velame, Velame 0 | `BoardMovementRules` |
| D7 | Visão 3/1 + revelações (missão Posto de Vigia e Vigia do Farol); união; contadores independentes; movimentos executados | `VisibilityRules` |
| D8 | Missões: spawn/coleta/acúmulo/consumo/**Posto de Vigia** 2 rodadas; setor do Farol excluído do spawn | `MissionRules` |
| D9 | Fim de ativação no tabuleiro: Tempestade 10 ignorando defesas | `StormRules`/`TurnScheduler` |
| D10 | Tempestade anel = min(x,y,8−x,8−y); r8..r12 | `StormRules` |
| D11 | Engajamento ≤1; participantes ≤2; contato; bordas; 3 fileiras; proa; atacante age primeiro | `EngagementRules`, `PlacementRules` |
| D12 | Retorno: sobreviventes, consumo de bônus, resets, Reparo reset em nova arena | `MatchFlow`, `StatusRules` |
| D13 | Fogo de piche: poça ≤3, 1/navio, ignição Morteiro, 3×3, 2 rodadas, 8 dano, 1×/rodada, aliados, sem Armadura, Defesa/Brace sim | `FireRules` |
| D14 | Fumaça 3×3 ≤4, 2 turnos, só bloqueia Canhão Longo | `SmokeRules` |
| D15 | Empurrão Caronada 1 célula; bloqueio = não move; nunca fora da grade | `WeaponRules` |
| D16 | Morteiro alvo célula; 3×3 recortado; aliados inclusive | `WeaponRules` |
| D17 | LoS: Longo bloqueia por ilha e fumaça; demais diretos só ilha; Morteiro ignora | `LineOfSight` |
| D18 | Armas 1×/turno; skills com limites; PA não estoca | `TurnScheduler`, `SkillRules`, `StatusRules` |
| D19 | Farol do Arquipélago/Vigia do Farol (retrato do início da rodada; pipeline Tempestade → spawn → Farol → revelações → turno; centro `(4,4)`; bloqueado por Tempestade; não missão; módulo opcional/flag) — **prevalece GDD §J** | `LighthouseRules`, `TurnScheduler.startOfRound`, `VisibilityRules` |
| D20 | Prévia de Engajamento (F3) = mesma regra de participantes; somente leitura; indicador de distância por candidato; sem revelar ocultos em Neblina Densa (aviso) — **prevalece GDD §I.4** | `EngagementRules.preview` |
| D21 | Mapa de Ameaça (F1, só Arena, só inimigos que ainda não ativaram, PA previsto sem gasto, armas individuais, sem previsão de movimento) e Mesa Aberta (F2, só navio visível, campos §I.3); desligáveis individualmente; somente leitura — **prevalece GDD §I.2/I.3** | `ThreatRules`, `ShipStatePanel` |

## Decisões em aberto (não bloqueiam o início da F1)

- Confirmar com o Produtor a recomendação do GDD v1.2 §K para Reparo: **1 uso por arena** × 1 uso por partida (ADR-0011).
- Confirmar com o Produtor se o **Farol do Arquipélago** entra no MVP como módulo opcional/flag (recomendação do GD: habilitado por padrão nos 3 layouts se implementado) ou vai para pós-MVP (GDD §J.8).
- Confirmar se "2 turnos" (briefing) da missão Posto de Vigia equivalem a "2 rodadas completas a partir da seguinte" (GDD §4.3/§J.1) — prevalece GDD.
- Definir *online* (pós-MVP), se/como usar `SettingsContributor`/telemetria do host.
- Escolher entre ativar já o front-end GDX jogável na F1 ou mantê-lo como esqueleto até F2/F3 (recomendação: esqueleto jogável na F1).
- Confirmar formato de áudio (WAV PCM vs adicionar OGG) após medir tamanho do pacote na F3.
- Fixar em teste vetorial (F2-S1) o gatilho exato de Neblina Densa na arena e a semântica de custo do recife (ver `12`).

## ADR-0016 — Fronteira de pacotes e configuração após validação F1-S1

**Contexto:** a entrega F1-S1 do Programador colocou `CorsariosScreenController` em `com.dsg.corsarios.java2d` (PLANO v2 §1.3), com `corsarios-presentation-java2d` dependendo de `nexusmod-api` (`provided`) para `ControllerContent<JPanel>`/anotações de ciclo de vida; e `ConfigLoader`/`LayoutLoader`/`ConfigValidator` em `corsarios-core/config` (PLANO v2 §1.3/§1.7), lendo recursos do classpath via `InputStream`. A arquitetura anterior previa `com.dsg.corsarios.present.j2d` e “somente o plugin importa a API do host”, e `ConfigLoader` em `app`.
**Decisão:**
- Prevalece o **PLANO v2 §1.3**: pacote `com.dsg.corsarios.java2d`; `corsarios-presentation-java2d` pode depender de `nexusmod-api` (`provided`) apenas na fronteira do controller de tela; `corsarios-core`/`corsarios-app` continuam sem host/Swing/libGDX.
- Prevalece o **PLANO v2 §1.3/§1.7**: `GameConfig`/`ConfigLoader`/`LayoutLoader`/`ConfigValidator`/`GameConfigCodec` em `corsarios-core/config`; leitura de recursos versionados via classpath/`InputStream` é exceção de fronteira de configuração (sem arquivos do sistema, rede ou escrita). `corsarios-app` usa via `GameSession`.
- `corsarios-bot` existe como esqueleto vazio na F1-S1 (estrutura do Plano §1.3; implementação na F2).
- `readingAids.threatMapDefaultOn=false`, `threatMapOnlyNotActivatedEnemies=true` e `threatMapPredictsMovement=false` são **invariantes bloqueantes** do GDD v1.2 §I (não defaults de tuning); `mesaAberta`/`engagementPreview` são padrões/preferências e podem ser desligados pelo jogador.
- Recursos em `corsarios-core/src/main/resources` na raiz do JAR via shade (`game_config.json`, `maps/layout_01.json`) são aceitos (fixados por teste/JarContentTest); não colidir com nomes do host/outros plugins.
**Consequências:** docs `01`, `02`, `05`, `10` e `13` atualizados; a Bíblia de arquitetura passa a refletir o PLANO v2 e a implementação aprovada; JAR do plugin empacota `core`+`app`+`presentation-java2d`+`gson` relocado, sem `bot`/`gdx`/LWJGL.
