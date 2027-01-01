# 01 — Estrutura de Módulos, Pacotes e Build

## 1. Módulos Maven

Projeto multi-módulo em repositório próprio (ex.: `corsarios-vs-bucaneiros/`), consumindo `nexusmod-api` do repositório Maven local/interno.

```
corsarios-vs-bucaneiros/
├── pom.xml                          # parent (dependencyManagement, pluginManagement)
├── corsarios-core/                  # regras puras (sem UI, sem host, sem libGDX)
├── corsarios-app/                   # orquestração, portas, input sources, view models
├── corsarios-bot/                   # bot heurístico (F2)
├── corsarios-presentation-java2d/   # telas Swing/Java2D (primária)
├── corsarios-presentation-gdx/      # render libGDX desktop (secundária/opcional)
├── corsarios-plugin/                # adaptador NexusMod/PF4J + shade final + resources
├── corsarios-testing/               # fixtures e runner de cenários (test-jar)
├── docs/                            # esta documentação (ou referência à pasta oficial)
└── tools/                           # scripts de build/teste (sh, bat)
```

### Grafo de dependências (permitido)

```
corsarios-plugin ──▶ corsarios-plugin-adapter (mesmo módulo)
      ├──▶ corsarios-presentation-java2d ──▶ corsarios-app ──▶ corsarios-core
      ├──▶ corsarios-presentation-gdx    ──▶ corsarios-app ──▶ corsarios-core
      ├──▶ corsarios-bot                 ──▶ corsarios-core (e corsarios-app.InputSource)
      └──▶ nexusmod-api / pf4j / slf4j (provided)

corsarios-testing ──▶ corsarios-core, corsarios-app (test)
```

Regras de dependência (verificadas em revisão e, desejavelmente, por plugin de build):

- `corsarios-core` **não** depende de `corsarios-app`, apresentação, bot, host, libGDX, Swing/AWT, Gson em API pública (Gson apenas se necessário para codec em `core.config`/`core.replay`, ou colocado em `core` como dependência única permitida — ver decisão abaixo).
- `corsarios-app` não depende de Swing, AWT, libGDX nem NexusMod. Define portas (`InputSource`, `RenderPort`, `AudioPort`, `ClockPort` para animação, `StoragePort`).
- `corsarios-presentation-*` não acessa estado mutavelmente; recebe snapshots + eventos pelo `MatchController`/`RenderPort`.
- **Exceção de fronteira do host (decisão pós-F1-S1, alinhada ao PLANO v2 §1.3):** `corsarios-presentation-java2d` depende de `nexusmod-api` em escopo `provided` **somente** em `com.dsg.corsarios.java2d.CorsariosScreenController` (contrato `ControllerContent<JPanel>` e anotações `@OnInit/@OnChange/@OnHide/@OnDispose`/`UiHost`). `corsarios-core` e `corsarios-app` continuam sem qualquer import do host/Swing/libGDX. `corsarios-plugin` é o único que importa `org.pf4j.*`, `org.slf4j.*` e `PluginServices`, e o único cujos resources viram `plugin.properties` e `META-INF/extensions.idx`.
- `corsarios-bot` é esqueleto vazio na F1-S1 (presente no parent/estrutura do Plano v2 §1.3); implementação só na F2.
- `corsarios-bot` só produz `Command` pela mesma `Command` API; não importa apresentação.

**Decisão sobre JSON/config no core (pós-F1-S1, alinhada ao PLANO v2 §1.3/§1.7):** `corsarios-core/config` contém `GameConfig`, `ConfigLoader`, `LayoutLoader`, `ConfigValidator` e `GameConfigCodec` (Gson como única dependência). A leitura via classpath/`InputStream` é uma **exceção de fronteira de configuração** ao “sem IO”: o core não abre arquivos do sistema, rede, banco nem escrita; só desserializa recursos versionados do classpath/teste. `corsarios-app` permanece livre de IO de recurso (usa `GameSession`/`ConfigLoader`). Gson é relocado no shade do plugin para evitar conflito com o host.

## 2. Pacotes Java (proposta normativa)

Prefixo: `com.dsg.corsarios`.

### `corsarios-core`

```
com.dsg.corsarios.core
├── model/          MatchState, BoardState, ArenaState, ShipState, FleetEntry, MissionState,
│                   SmokeCloud, FirePool, LighthouseState, StatusState, MatchPhase, Winner
├── command/        Command (record type + payload tipado ou mapa), CommandType, Payloads
├── event/          DomainEvent (type, seq, payload), EventType
├── rules/          FleetValidator, DamageCalculator, AngleRules, RangeRules, LineOfSight,
│                   ArenaMovementRules, BoardMovementRules, MissionRules, StormRules,
│                   EngagementRules, VictoryChecker, StatusRules, WeaponRules, SkillRules,
│                   FireRules, SmokeRules, LighthouseRules, VisibilityRules, PlacementRules
├── flow/           ActionResolver, MatchFlow, TurnScheduler, StateHash
├── config/         GameConfig, MapLayout, ConfigValidator, GameConfigCodec
├── rng/            RngService, RngStreams
├── replay/         ReplayLog, ReplayCodec
└── threat/         ThreatRules (componente F1 do GDD §I — consulta pura para Mapa de Ameaça)
```

### `corsarios-app`

```
com.dsg.corsarios.app
├── MatchController          # recebe InputSource, resolve comando, emite eventos p/ apresentação
├── ports/                   InputSource, RenderPort, AudioPort, SchedulerPort, StoragePort
├── input/                   HumanInputSource, BotInputSource (wrapper), ReplayInputSource
├── view/                    BoardViewModel, ArenaViewModel, FleetBuilderViewModel, ResultViewModel
├── settings/                GameSettings (preferências locais: escala UI, efeitos, overlay, áudio)
├── assets/                  AssetCatalog, AssetId, AtlasMetadata
└── session/                 GameSessionFactory (cria MatchState com seed/mapId), ConfigProvider
```

### `corsarios-presentation-java2d`

```
com.dsg.corsarios.java2d              # pacote do PLANO v2 §1.3 (prevalece sobre present.j2d)
├── CorsariosScreenController      # ControllerContent<JPanel>; @OnInit/@OnDispose
├── screens/                       MenuPanel, FleetBuilderPanel, BoardPanel, ArenaPanel, ResultPanel,
│                                  OptionsPanel, PauseOverlay
├── widgets/                       BudgetBar, ShipCard, ApPips, HullSailBars, WeaponCard, MissionCard,
│                                  ShipStatePanel (Mesa Aberta), EngagementPreviewOverlay,
│                                  ThreatMapOverlay (componente F1 do GDD §I), Tooltip, ConfirmDialog
├── render/                        IsoMath, IsoPicker, Camera2D, BoardRenderer, ArenaRenderer,
│                                  ShipSpriteCache, TileCache, PreviewRenderer, VfxLayer
├── theme/                         ThemeTokens (cores/tipografia), IconFactory, SwingStyles
├── input/                         MouseKeyboardAdapter (gera intenção/Command)
└── audio/                         JavaSoundAudioAdapter
```

### `corsarios-presentation-gdx`

```
com.dsg.corsarios.present.gdx
├── CorsariosGdxGame               # ApplicationAdapter: telas, assets, câmera
├── screens/                       MenuGdxScreen, FleetBuilderGdxScreen, BoardGdxScreen,
│                                  ArenaGdxScreen, ResultGdxScreen
├── render/                        IsoProjection, BoardStage, ArenaStage, ShipActor, TileActor,
│                                  PreviewLayer, ThreatLayer
├── assets/                        GdxAssetManager, AtlasLoader
└── DesktopLauncher                # Lwjgl3ApplicationConfiguration (janela própria)
```

### `corsarios-plugin`

```
com.dsg.corsarios.plugin
├── CorsariosPlugin                # extends org.pf4j.Plugin (start/stop)
├── CorsariosScreenProvider        # @Extension implements ScreenProvider
├── CorsariosSettingsContributor   # @Extension implements SettingsContributor (opcional)
├── CorsariosTelemetryProvider     # @Extension implements TelemetryExporterProvider (opcional)
├── HostAdapter                    # encapsula PluginServices (config, storage, environment)
└── PluginRuntime                  # recursos compartilhados, shutdown limpo
```

Resources do plugin (`corsarios-plugin/src/main/resources`):

```
plugin.properties
game_config.json
maps/layout_01.json, layout_02.json, layout_03.json
assets/atlas/*.png, *.json
assets/ui/...
assets/audio/...
```

### `corsarios-bot` (F2)

```
com.dsg.corsarios.bot
├── BotFleetBuilder
├── BoardHeuristic
├── ArenaHeuristic
└── BotInputSource
```

## 3. Convenções

- Java 25; `record` para estado/comandos/eventos; `sealed` onde fecha variantes; `switch` pattern matching permitido.
- Pacotes em minúsculas; classes `PascalCase`; constantes `UPPER_SNAKE`; ids de config `snake_case` sem acento (`canhao_leve`, `manobra_evasao`, `posto_de_vigia` — nome oficial da missão no GDD v1.2 §J.1; o Plano §1.7 usava `posto_de_vigia_farol`, ajustar a config antes da F1).
- Imutabilidade no core: listas/mapas copiados na construção (`List.copyOf`, `Map.copyOf`), nenhum setter público.
- Eventos no passado (`ShipMoved`, `DamageApplied`, `ArenaEnded`).
- Sem `System.currentTimeMillis`, `Math.random`, `ThreadLocalRandom` ou `new Random()` em `core`; relógio/animacão apenas em apresentação.
- Logging via SLF4J no adaptador; core não loga (retorna eventos/erros).
- Textos de UI em pt-BR; centralizar strings de ajuda/erro em um catálogo (`Textos`) para futura localização, sem embutir números de regra em texto fixo (valores interpolados da config).

## 4. Build Maven

### Parent `pom.xml` (essência)

- `maven.compiler.release=25`, `project.build.sourceEncoding=UTF-8`.
- `dependencyManagement`: `nexusmod-api:1.0.0`, `pf4j:3.13.0`, `slf4j-api:2.0.17`, `gdx:1.14.2`, `gdx-backend-lwjgl3:1.14.2`, LWJGL `3.3.3` (core, glfw, jemalloc, opengl, stb) + nativos `natives-linux`/`natives-windows`, `gson:2.13.2`, `junit-bom:5.13.4`.
- Plugins gerenciados: compiler `3.14.0` (ou superior compatível com Java 25), surefire `3.5.3`, resources `3.3.1`, shade `3.6.0`, dependency `3.9.0`.

### `corsarios-plugin` (empacotamento)

1. `plugin.properties` com `${project.version}` filtrado; **somente** esse arquivo recebe filtering (não filtrar PNG/JSON).
2. `annotationProcessor` `org.pf4j.processor.ExtensionAnnotationProcessor` no `maven-compiler-plugin` para gerar `META-INF/extensions.idx`.
3. `maven-dependency-plugin:unpack` de `gdx-platform:natives-desktop` extraindo `libgdx64.so` e `gdx64.dll` para a raiz do output (libGDX 1.14.2 procura `libgdx64.so`/`gdx64.dll`).
4. `maven-shade-plugin`:
   - dependências incluídas no JAR do plugin (implementação F1-S1): `corsarios-core`, `corsarios-app`, `corsarios-presentation-java2d`, `gson` (relocado). `corsarios-bot`, `corsarios-presentation-gdx`, libGDX/LWJGL e seus nativos **não** entram no JAR do plugin (ficam no desktop GDX separado); `nexusmod-api`, PF4J, SLF4J, FlatLaf são `provided`;
   - `provided`: `nexusmod-api`, `pf4j`, `slf4j-api`, `flatlaf` (host fornece);
   - relocations: `com.google.gson` → `com.dsg.corsarios.shaded.gson` (evita conflito com o host);
   - filtros: remover `META-INF/MANIFEST.MF`, `maven/**`, assinaturas, `module-info.class`, `META-INF/versions/**`;
   - blindagem: nenhum artefato interno sobrescreve `plugin.properties` nem `META-INF/extensions.idx`;
   - **atenção:** o shade pode juntar recursos `META-INF/services` de libGDX/LWJGL; usar `ServicesResourceTransformer` se necessário e revisar o JAR final (risco R-07).
5. Sem `flatlaf-extras` obrigatório; tema com tokens próprios sobre Swing puro, herança visual do host quando fizer sentido.

### Comandos de referência

```bash
# Instalar a API do host no repositório local (a partir do clone do NexusMod)
mvn -f /caminho/NexusMod/pom.xml -pl nexusmod-api -am install -DskipTests

# Build completo e testes (headless)
mvn -q clean verify

# Instalar o plugin no host (hot deploy ~2 s)
cp corsarios-plugin/target/plugin-corsarios-<versao>.jar \
   <NexusMod>/dist/target/NexusMod-app/plugins/

# Desktop libGDX (F1+)
mvn -q -pl corsarios-presentation-gdx -am package
```

### Empacotamento de release

- Plugin: um JAR único por versão (SemVer alinhada à tag Git). `plugin.minAppVersion=0.0.1` (ajustar se o host exigir mais).
- Desktop: pasta `corsarios-desktop-<versão>/` com JAR + scripts `executar.sh`/`executar.bat` e nativos; optionalmente `jpackage` para instalador, mas o critério do plano aceita zip executável sem instalador obrigatório.

## 5. Definition of Done estrutural

- Nenhum módulo de apresentação importado por `core`/`app`/`bot`.
- Nenhum número de regra fora de `game_config.json`/layouts.
- Testes de `core` rodam com `-Djava.awt.headless=true` sem abrir janela e sem acesso a disco (usam `InputStream` de teste).
- JAR do plugin carrega no NexusMod: aparece em Configurações → Plugins, abre a tela central e descarrega sem vazar timers/threads.
