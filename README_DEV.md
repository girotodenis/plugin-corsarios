# plugin-corsarios — Corsários vs Bucaneiros (Fase 1 · F1-S1)

Plugin JAR do NexusMod (PF4J) com núcleo de regras determinístico em Java 25 e apresentação
Java2D/Swing embutida no host. Build Maven multi-módulo alinhado ao `PLANO_EXECUCAO_TECNICA_v2.md`
(§1.3 módulos/pacotes, §1.7 config v2) e à pasta `arquitetura/` (docs 01, 02, 05, 08, 13).

## Estrutura

| Módulo | Papel |
| :--- | :--- |
| `corsarios-core` | Núcleo puro: config (`GameConfig`, `ConfigLoader`, `ConfigValidator`, `GameConfigCodec`), layout (`MapLayout`, `LayoutLoader`), modelo `Sector`. Guarda os dados versionados `src/main/resources/game_config.json` e `src/main/resources/maps/layout_01.json` (vão para a raiz do JAR do plugin). |
| `corsarios-app` | `GameSession` (bootstrap: carrega e valida config + `layout_01`; sessão viva do plugin). Sem Swing/host. |
| `corsarios-bot` | Esqueleto vazio do bot heurístico (F2). |
| `corsarios-presentation-java2d` | `com.dsg.corsarios.java2d.CorsariosScreenController` (`ControllerContent<JPanel>`) e painel placeholder `com.dsg.corsarios.java2d.screens.MainPanel`. |
| `corsarios-presentation-gdx` | Esqueleto libGDX/LWJGL3 compilando (`com.dsg.corsarios.gdx.GdxMatchApp`, `Lwjgl3Launcher`); sem renderização. |
| `corsarios-testing` | Apoio a fixtures/cenários (`TestSupport`). |
| `corsarios-plugin` | Adaptador NexusMod/PF4J: `CorsariosPlugin`, `CorsariosScreenProvider` (`@Extension`), `HostAdapter`, `PluginRuntime`; `plugin.properties`; shade final. **artifactId `plugin-corsarios`** → `target/plugin-corsarios-0.1.0-SNAPSHOT.jar`. |
| `tools/` | `test.sh`, `build.sh` e `settings.xml` do projeto. |

## Como rodar

```bash
./tools/test.sh      # suíte headless (JUnit 5) — mvn test
./tools/build.sh     # clean verify: testes + package + shade + JarContentTest (fase verify)
```

O JAR final sai em `corsarios-plugin/target/plugin-corsarios-0.1.0-SNAPSHOT.jar`.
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

## Verificação (F1-S1)

- `./tools/test.sh`: ConfigValidator/ConfigLoader/LayoutLoader (aceita config/layout reais e
  rejeita inválidos), GameSession, contrato do plugin (descritor, `extensions.idx`, provider,
  controller headless).
- `./tools/build.sh`: gera o JAR sombreado e roda `JarContentTest` na fase `verify` (relocations
  Gson→`com.dsg.corsarios.shaded.gson`, `META-INF/services`, ausência de classes do host/PF4J/
  SLF4J/FlatLaf/libGDX/LWJGL e de Gson sem relocação, recursos obrigatórios).

## Pendências declaradas

- **Smoke visual no host NexusMod real** (carregar o JAR, abrir `corsarios.tela` e ver a tela vazia)
  não foi executado neste ambiente: o app host não está buildado/instalado aqui. O contrato foi
  verificado por testes e inspeção do JAR.
- Módulo GDX apenas como esqueleto compilando; execução com display fica para F1-S6/F2.
- Regras de jogo (F1-S2 em diante) ainda não implementadas — aguardando validação do Arquiteto.
