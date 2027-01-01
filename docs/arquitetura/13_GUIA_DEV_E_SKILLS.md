# 13 — Guia para Desenvolvedores e Skills Operacionais do Time

## 1. Pré-requisitos de ambiente

- JDK 25 (mesmo do NexusMod), Maven 3.9+.
- Clone do NexusMod (para consultar API e instalar `nexusmod-api` no repositório Maven local): `mvn -pl nexusmod-api -am install -DskipTests`.
- Linux ou Windows x64 com display para smoke de UI; testes unitários rodam headless (`-Djava.awt.headless=true`).
- Acesso ao clone do projeto do jogo no Git (a ser criado/informado pelo Orquestrador) — os módulos e pastas estão definidos em `01`.

## 2. Fluxo de trabalho diário

```bash
# 1) testes de regras (rápido, headless)
mvn -q -pl corsarios-core,corsarios-app,corsarios-testing test

# 2) build completo + testes
mvn -q clean verify

# 3) plugin para o host (hot deploy)
cp corsarios-plugin/target/plugin-corsarios-*-SNAPSHOT.jar \
   <NexusMod>/dist/target/NexusMod-app/plugins/
# (ou use o JAR versionado gerado pelo shade)

# 4) desktop libGDX (quando ativo)
mvn -q -pl corsarios-presentation-gdx -am package
java -jar corsarios-presentation-gdx/target/corsarios-desktop-*-shaded.jar
```

- `main` sempre compilável; branches curtas (`feat/f1-damage-calculator`, `fix/f2-lighthouse-reveal`); merge só com build verde e testes da área verdes.
- Tags por fase: `v0.1.0` (F1), `v0.2.0` (F2), `v0.3.0` (F3), `v1.0.0` (F4).
- Commits pequenos e descritivos; referenciar ID da tarefa (F1-S2 etc.) e CA impactado.

## 3. Onde cada coisa vive (mapa mental)

| Quero mudar… | Vá para… | Nunca em… |
| :--- | :--- | :--- |
| Um número de regra (dano, custo, alcance, duração, grade) | `game_config.json` (+ teste/fixture se necessário) | classes Java, UI, assets |
| Regra/fórmula | `corsarios-core/.../rules/*` + teste unitário/cenário | apresentação, bot, host |
| Novo comando/evento | `core/command`, `core/event`, `ActionResolver`/regra + doc `03` + teste | listeners Swing/GDX |
| Texto de UI / motivo de rejeição | catálogo de textos em `presentation`/`app` (interpolar valores da config) | regra no core |
| Layout/mapa/blueprint | `maps/layout_XX.json` + `LayoutValidationTest` | código de geração procedural |
| Tela/HUD/interação | `presentation-java2d` (primária) e/ou `presentation-gdx` | `core`/`app` regras |
| Asset (sprite, ícone, VFX, som) | `assets/...` + atlas JSON + `AssetValidator` + `LICENCAS_AUDIO.md` | embutir número/texto em PNG |
| Config do host/persistência | `corsarios-plugin`/`HostAdapter` (via `PluginServices`) | acesso direto a banco/arquivo do host |
| Decisão de arquitetura | `docs/arquitetura/11_ADRS_DECISOES.md` (novo ADR) | discussão só no chat |

## 4. Skills operacionais do time (playbooks)

### Skill A — `corsarios-adicionar-regra-config`

**Quando:** adicionar/alterar uma regra ou valor de tuning.
**Passos:**
1. Atualizar `game_config.json` (e `05_CONTRATO_DADOS_CONFIG.md` se o schema mudar) mantendo os invariantes vinculantes.
2. Adicionar/ajustar campo em `GameConfig` + `ConfigValidator` (se novo campo) e fixture de teste.
3. Implementar a regra pura em `corsarios-core/rules` usando apenas config + estado (sem UI/tempo/IO/RNG fora de `RngService`).
4. Emitir evento(s) de domínio suficientes para UI/VFX/log (`03`); atualizar `ActionResolver`.
5. Escrever/estender teste vetorial (Anexo A) e cenário em `scenarios/`; rodar `mvn verify`.
6. Atualizar `ActionResolver` e pré-visualizações (que devem chamar a mesma regra) e verificar `preview = resultado`.
7. Atualizar matriz de rastreabilidade (`10`) e, se afetar escopo/observação do GD, registrar em `12`.

**Aceite:** teste verde; nenhum número de regra fora da config; prévia e resultado idênticos; hash determinístico.

### Skill B — `corsarios-evento-ui`

**Quando:** uma nova ação/estado precisa aparecer na tela (VFX, HUD, log, overlay).
**Passos:**
1. Garantir que a regra já emite evento/estado necessário (não calcular na UI).
2. Estender `RenderPort`/view model em `corsarios-app`, sem importar Swing/libGDX.
3. Implementar em Java2D (obrigatório) e, quando aplicável, em GDX (paridade funcional; visual final na F3).
4. Respeitar tokens do Guia de Arte (paleta, forma+cor, contraste), limite de 3 camadas de VFX, "Efeitos reduzidos", acessibilidade.
5. Se for sobreposição (Mapa de Ameaça, Mesa Aberta, Prévia de Engajamento): somente leitura, sem comando/evento de domínio, recuo/prioridade da prévia da ação.
6. Testar view model + smoke visual/captura; atualizar checklist.

### Skill C — `corsarios-asset-atlas`

**Quando:** adicionar sprites, tiles, ícones, VFX.
**Passos:**
1. Exportar PNG RGBA sRGB sem texto/números embutidos; seguir tamanho/padding/pivô do Guia de Arte §11 e nomenclatura `ship_{tipo}_{facao}_{dir}_{estado}`, `tile_*`, `icon_*`, `vfx_*`.
2. Empacotar atlas PNG+JSON compatível com `TextureAtlas` + bloco `corsarios` (logicalId, anchor, facing, sizeClass) — `07`.
3. Atualizar o catálogo lógico e o `AssetValidator`; garantir mesmo `logicalId` para Java2D e GDX.
4. Não reutilizar sprite/ícone do marco do Farol para a missão "Posto de Vigia" (nomes canônicos do GDD v1.2 §J.1; id de config `posto_de_vigia`).
5. Conferir checklist §13 (daltonismo, contraste, silhueta 48 px, 8 direções, 1080p/1280×800) e registrar licença/crédito.

### Skill D — `corsarios-teste-cenario`

**Quando:** criar cenário headless/reprodução de bug.
**Passos:**
1. Montar JSON `{id, seed, mapId, config, commands[], expect{finalPhase, winner, finalHash}}` usando fixtures de `corsarios-testing`.
2. Rodar `ScenarioRunner`; se for novo golden, validar manualmente eventos/hash e então fixar `finalHash` (revisão consciente; nunca "atualizar golden para passar" sem entender).
3. Para bug: nome `regress_XXXX` com descrição no PR e referência ao CA/D.
4. Garantir determinismo: rodar 3× (mesmo hash); verificar que consultas (preview/threat/mesa/visão) não mudam o hash.
5. Adicionar o cenário à matriz/relatório da fase.

### Skill E — `corsarios-release-plugin`

**Quando:** fechar uma fase/entrega (v0.1.0 etc.).
**Passos:**
1. `mvn clean verify` verde; `JarContentTest` verde (sem classes do host/PF4J/SLF4J; `plugin.properties` e `extensions.idx` presentes; nativos GDX quando aplicável).
2. Smoke no NexusMod real: instalar JAR em `plugins/` (ou Configurações → Plugins), abrir tela, jogar o roteiro mínimo, navegar para outra tela e voltar, fechar; conferir logs sem exceções; desativar/remover sem vazamento.
3. Smoke do desktop GDX (se houver): executar em Linux/Windows x64, 1080p/1280×800, 60 fps no perfil de referência.
4. Coletar evidências: logs do runner, capturas, checklist de aceite da fase (CA-F1..F4), `TUNING_LOG.md` (F2+), `DECISOES_TECNICAS.md` assinado (F1+), known issues.
5. Tag Git `v...`; atualizar `CHANGELOG.md`/notas; arquivar artefatos/pacotes gerados.

### Skills do host NexusMod (referência obrigatória antes de mexer na integração)

Ler em `docs/skills/` do clone do NexusMod:

- `criar-plugin` (estrutura Maven/PF4J, `plugin.properties`, annotation processor, instalação);
- `tela-central` (`ScreenProvider` + `ScreenDefinition` + `ControllerContent<JPanel>` + lifecycle);
- `swing-jogo` (Java2D em `JPanel`, `paintComponent`, `javax.swing.Timer`, hit-testing, threading);
- `configuracoes-temas`, `painel-lateral`, `rodape-cabecalho`, `dados-eventos-ciclo-de-vida`, `telemetria-auditoria`, `publicacao-atualizacao`, `rede-socket` — consultar apenas se a extensão correspondente for usada.

## 5. Convenções de código

- Java 25, records imutáveis no core, sealed/switch pattern matching quando fechar variantes; sem dependências novas sem ADR.
- Nomes: classes `PascalCase`; pacotes minúsculos; IDs de domínio/config `snake_case` sem acento; constantes `UPPER_SNAKE`; eventos no passado.
- Core: nada de tempo/IO/threads/random/UI/host; tudo entra por parâmetro; saída por retorno/eventos.
- App: portas pequenas; nenhuma dependência de apresentação; view models testáveis headless.
- Apresentação: não recalcular regra; desenhar em `paintComponent`/render loop; não fazer IO/CPU pesado na EDT; limpar recursos em `@OnDispose`/`stop()`.
- Fronteira do host: `core`/`app` não importam `com.dsg.nexusmod.*`/Swing/libGDX; `presentation-java2d` pode importar `nexusmod-api` (`provided`) somente no controller `com.dsg.corsarios.java2d.CorsariosScreenController` (`ControllerContent`/ciclo de vida); `plugin` é o único que importa `org.pf4j.*`/`org.slf4j.*`/`PluginServices`. `PluginServices` nunca `null` em produção; não bloquear `start()`.
- Config/fixtures: JSON com `schemaVersion`; sem números de regra em código; `configHash` onde couber.
- Erros: `CommandRejected{reasonCode}` estável + tradução pt-BR na UI; exceções inesperadas logadas no adaptador sem derrubar o host.
- Comentários/Javadoc: focar em "por quê" e contratos; explicar invariantes de regra/entrada.

## 6. Checklist de Pull Request (DoD de tarefa)

- [ ] Escopo da tarefa/CA rastreado; sem adiantar itens proibidos da fase (ver `09` §7).
- [ ] Nenhum número de regra hard-coded; config/layout atualizados e validados.
- [ ] Testes unitários/cenários da área verdes + `mvn verify` local (headless).
- [ ] Determinismo preservado (hash estável; consultas não mutam estado nem consomem RNG).
- [ ] Pré-visualização = resultado (quando aplicável); motivos de rejeição legíveis.
- [ ] UI Java2D (e GDX, se aplicável) respeita Guia de Arte/acessibilidade; captura anexada quando visual.
- [ ] Sem regressão de fases anteriores; doc/ADR/matriz atualizados quando a decisão muda.
- [ ] Revisado por par (ou Orquestrador em time solo); sem S1/S2 abertos.

## 7. Onboarding rápido (primeiro dia)

1. Ler `README`, `00`, `02`, `03`, `05`, `11`, o **GDD v1.2** (especialmente §§I Leitura Tática, J Farol do Arquipélago e K Reparo de Emergência) e o Guia de Arte v1.2.1 §7/§10/§11.
2. Instalar `nexusmod-api` no Maven local e rodar `mvn verify` no projeto (quando o esqueleto F1 existir).
3. Abrir o NexusMod, confirmar o plugin carregando e a tela "Corsários vs Bucaneiros" abrindo com o greybox.
4. Pegar uma tarefa F1-S1/F1-S2 não bloqueada, criar branch curta e seguir as skills A/D conforme o caso.
5. Dúvidas de regra: consultar o GDD v1.2, `11_ADRS_DECISOES.md`/`12_RISCOS_E_PENDENCIAS.md`; se ainda ambíguo, perguntar ao Game Designer/Produtor e registrar a decisão (não improvisar regra na UI).
