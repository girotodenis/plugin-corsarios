# 00 — Visão Geral da Arquitetura

## 1. Objetivo

Construir **Corsários vs Bucaneiros** — estratégia tática naval em turnos, 1v1, com camada estratégica em tabuleiro 9×9 e arena naval 12×12 (combate por PA) — como **plugin do NexusMod**, em **Java**, combinando:

- **núcleo puro e determinístico** (regras, estado, config, RNG, replay);
- **apresentação Java2D/Swing embutida** no host NexusMod (primária);
- **apresentação libGDX/LWJGL3** desktop (secundária/standalone), compartilhando o mesmo núcleo.

Nenhuma regra de jogo vive no host, na UI ou no renderer. O host fornece ciclo de vida de plugin, navegação de telas, configurações, persistência isolada, eventos, telemetria e atualização; o plugin fornece o jogo.

## 2. Estilo arquitetural

**Arquitetura hexagonal (Ports & Adapters) + núcleo imutável com reducers.**

```
                    ┌──────────────────────────────────────────────┐
   NexusMod (host)  │  plugin-corsarios (JAR PF4J)                 │
   ┌───────────┐    │  ┌────────────────┐   ┌──────────────────┐   │
   │ Screen /  │◀───┼──│ adapter-nexus  │   │  adapter-java2d  │   │
   │ MenuHost  │    │  │ @Extension     │   │  (JPanel/paint)  │   │
   │ Services  │───▶│  │ Lifecycle      │   │  + adapter-gdx   │   │
   └───────────┘    │  └───────┬────────┘   │  (Lwjgl3 desktop)│   │
                    │          │            └────────┬─────────┘   │
                    │          ▼                     ▼             │
                    │  ┌────────────────────────────────────────┐  │
                    │  │           corsarios-app               │  │
                    │  │  MatchController, InputPort,          │  │
                    │  │  HumanInputSource, BotInputSource,    │  │
                    │  │  ReplayInputSource, ViewModel/Events  │  │
                    │  └───────────────────┬────────────────────┘  │
                    │                      ▼                       │
                    │  ┌────────────────────────────────────────┐  │
                    │  │           corsarios-core               │  │
                    │  │  MatchState (imutável), ActionResolver,│  │
                    │  │  regras, config, RNG, StateHash        │  │
                    │  │  (zero dep. libGDX/Swing/NexusMod)     │  │
                    │  └────────────────────────────────────────┘  │
                    └──────────────────────────────────────────────┘
```

### Princípios obrigatórios (herdados do Plano §1.2)

1. **Núcleo determinístico puro.** `corsarios-core` não referencia Swing, AWT, libGDX, NexusMod, relógio, threads, IO ou aleatoriedade fora de `Rng`. Toda entrada é estado + comando.
2. **Comando → Evento.** A única porta de mutação é `ActionResolver.resolve(MatchState, Command) -> Resolution{state, events, stateChanged}`. Humano, bot, replay e testes usam a mesma porta.
3. **Dados dirigidos por configuração.** Todos os números de regra (custos, PA, dano, alcance, duração, grades, Tempestade, Farol, bônus) vêm de `game_config.json` e dos layouts JSON; proibido número de regra hard-coded. A UI lê os mesmos dados.
4. **Aleatoriedade controlada.** `RngService` determinístico por stream nomeada (`board_init`, `mission_spawn`, `lighthouse` se necessário), semeado a partir da seed da partida; a seed compõe o `MatchState`.
5. **Fonte única da verdade.** `MatchState` é o agregado raiz serializável (`toJson`/`fromJson`) com `StateHash` canônico.
6. **Sem regra na UI.** Pré-visualização de dano/alcance/LoS, Mapa de Ameaça, Mesa Aberta e Prévia de Engajamento chamam os mesmos `core/rules` e a mesma config; nunca reimplementam fórmula.
7. **Teste primeiro nas regras.** Vetores normativos (Anexo A do Plano) e cenários headless são gates de fase.
8. **Ideias 3 e 5 aprovadas como escopo (GDD v1.2 §§I e J):** Pacote Leitura Tática é somente leitura (sem comando/evento de domínio), com componentes F1/F2/F3 ligáveis/desligáveis individualmente nas Opções; Farol do Arquipélago é regra de tabuleiro localizada no setor central (linha 5, coluna 5), não é carta de missão, e é um módulo de MVP opcional/desligável por flag. A missão chama-se oficialmente **Posto de Vigia**; o efeito do marco é **Vigia do Farol**. As demais ideias do relatório do Pesquisador são backlog pós-MVP não aprovado.

## 3. Stack e ferramentas

| Item | Escolha | Observação |
| :--- | :--- | :--- |
| Linguagem / JDK | **Java 25** (`release 25`) | Igual ao host NexusMod. |
| Build | **Maven** (multi-módulo) | O host e os plugins de exemplo usam Maven; alinhamento reduz atrito de classloader e publicação. Gradle não é adotado (ADR-0002). |
| Container de plugin | **PF4J 3.13.0** via `nexusmod-api:1.0.0` | `@Extension`, `ExtensionAnnotationProcessor`, `plugin.properties`. |
| API host | `com.dsg.nexusmod:nexusmod-api:1.0.0` (`provided`) | Fornecida em runtime pelo host. |
| UI embutida | **Java2D + Swing** | `JPanel` dentro de `ScreenDefinition`; sem dependências extras. |
| Render desktop | **libGDX 1.14.2 + LWJGL 3.3.3** | Backend Lwjgl3, nativos Linux x64 e Windows x64, áudio desabilitado (áudio por `javax.sound.sampled`). |
| JSON | **Gson 2.13.2** (relocado no shade) | Simples, sem nativos; config, layouts, save e replay. |
| Testes | **JUnit 5 (Jupiter 5.13.4)** | Testes de regras headless; runner próprio de cenários. |
| Log | SLF4J 2.0.17 (`provided`) | Log do host. |
| Versionamento | Git, tags `v0.1.0`, `v0.2.0`, `v0.3.0`, `v1.0.0` | `main` sempre compilável. |

### Alvos de build

- **Plugin NexusMod:** `plugin-corsarios-<versão>.jar` (shade: `corsarios-core` + `corsarios-app` + apresentação Java2D + dependências libGDX/LWJGL/Gson). Instalado em `dist/target/NexusMod-app/plugins/` ou via Configurações → Plugins.
- **Desktop libGDX opcional:** `corsarios-desktop-<versão>.jar` (ou distribuição com scripts Windows/Linux) para jogar fora do host. O critério de plataforma do GDD (PC, Windows 10/11 x86_64 primário, Linux x86_64 QA) é atendido pelo plugin no host e/ou pelo desktop.

## 4. Contexto (C4 — nível 1)

- **Ator:** jogador (mouse + teclado, hotseat local 2 jogadores no mesmo PC na F1; vs Bot na F2).
- **Sistema externo:** NexusMod (janela Swing/FlatLaf, menu, telas centrais, painel lateral, configurações, plugins, logs, atualização).
- **Fronteiras:** o plugin não acessa banco do host diretamente; persistência passa por `PluginSettingsRepository`/`SettingsService`/`UnitOfWork`/`environment()`; o jogo não abre rede no MVP (online é pós-MVP).

## 5. Contêineres (C4 — nível 2)

| Contêiner | Tecnologia | Responsabilidade |
| :--- | :--- | :--- |
| `corsarios-core` | Java puro | Modelo imutável, regras, config, RNG, hash, replay, validação de frota. |
| `corsarios-app` | Java puro | Orquestração de partida (`MatchController`), portas `InputSource`/`RenderPort`/`AudioPort`/`StoragePort`, view models e tradução de eventos em apresentação. |
| `corsarios-presentation-java2d` | Java2D/Swing | Telas e HUDs embutidos, isométrico 2:1, hit-testing, animação por `javax.swing.Timer`, tema FlatLaf/tokens, input mouse/teclado. |
| `corsarios-presentation-gdx` | libGDX/LWJGL3 | Render desktop opcional, sprites/atlas, câmera, VFX; consome os mesmos `corsarios-app`/`core`. |
| `corsarios-plugin` | PF4J adapter | `CorsariosPlugin extends org.pf4j.Plugin`, `@Extension` `ScreenProvider`, provedores de settings/telemetria/eventos, `plugin.properties`, resources. |
| `corsarios-bot` | Java puro | `BotFleetBuilder`, `BoardHeuristic`, `ArenaHeuristic`, `BotInputSource` (F2). |
| `corsarios-testing` (test-jar) | JUnit 5 | Fixtures, runner de cenários, builders de estado para testes. |

## 6. Fluxo em tempo de execução

```
[Host] abre tela (ScreenProvider)
  └─ factory() instancia CorsariosTelaController (JPanel com Java2D)
       ├─ @OnInit -> carrega game_config.json + layouts (classpath) e valida
       ├─ Menu -> Montagem -> Tabuleiro <-> Arena -> Resultado
       ├─ clique/tecla -> InputSource gera Command
       ├─ MatchController -> ActionResolver.resolve(state, cmd)
       ├─ eventos -> RenderPort (Java2D ou GDX) / AudioPort / log
       └─ @OnDispose / Plugin.stop() -> para Timer, libera buffers e nativos
```

Threading: toda mutação de estado e pintura Swing ocorre na **EDT**. Cálculo pesado (Mapa de Ameaça, heurística do bot) roda fora da EDT com `SwingWorker`/executor e publica resultado via `invokeLater`; o `ActionResolver` é síncrono e puro. No libGDX, o loop fica na thread de render e a UI/ estado é confinado a ela via adaptador.

## 7. Atributos de qualidade

| Atributo | Meta | Mecanismo |
| :--- | :--- | :--- |
| Determinismo | Mesma seed + comandos ⇒ mesmo `StateHash` | Estado imutável, RNG por stream, proibição de tempo/aleatoriedade no core; cenários golden. |
| Testabilidade | Regras testáveis sem janela/headless | `corsarios-core` zero dependências de UI; JUnit 5. |
| Desempenho | 60 fps em 1080p com 5×5 navios, VFX e Mapa de Ameaça (PC de referência) | Cache de camadas estáticas, cálculo sob demanda, pools, limite de 3 camadas. |
| Isolamento do host | Plugin não derruba o NexusMod | Tratar erros na fronteira; não bloquear EDT; `stop()` limpa recursos; sem alterar classes do host. |
| Portabilidade | Linux x64 + Windows x64 | Java 25 + nativos LWJGL restritos; testes headless no CI. |
| Manutenibilidade | Regra nova = config + regra + teste + evento | Estrutura por camadas; ADRs; nomenclatura estável. |
| Acessibilidade | Contraste AA, não depender só de cor, escala 100/125% | Tokens do Guia de Arte; overlays com forma+texto; opção "Efeitos reduzidos". |

## 8. Decisões que mais impactam o desenvolvimento

0. **GDD v1.2 é a base normativa vigente** (publicado em 31/12/2026; §§I/J/K e Guia de Arte v1.2.1 harmonizado). Onde o Plano D19–D21 divergir do GDD v1.2, prevalece o GDD v1.2 (ver `11` §Revisão GDD v1.2 e `12`).

1. **Java2D é a renderização dentro do host** (ADR-0004): `ScreenDefinition` devolve controller cujo `getPanel()` é um `JPanel`; libGDX não é embutido no Swing do host nesta frente (embed de GL em Swing é frágil e não é requisito para o jogo ser jogável no NexusMod). libGDX fica como front-end desktop com o mesmo núcleo.
2. **Núcleo separado de UI** desde a F1, mesmo que a F1 use apenas Java2D.
3. **Config única e versionada** + layouts com `lighthouseSector`.
4. **Leitura Tática como camada de apresentação pura** (não gera comando/evento); **Farol** modelado em `BoardState.lighthouse` e `VisibilityRules`.
5. **Reparo de Emergência** interpretado como 1 uso por navio **por arena/batalha**, resetando ao entrar em nova arena — alinhado ao GDD v1.2 §K (recomendação do GD), ainda sujeito à validação final do Produtor (`12`).
