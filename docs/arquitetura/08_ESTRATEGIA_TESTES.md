# 08 — Estratégia de Testes

## 1. Pirâmide e ferramentas

| Nível | Ferramenta | Onde roda | O que cobre |
| :--- | :--- | :--- | :--- |
| Unitário de regras | JUnit 5 (Jupiter 5.13.4), headless | `mvn test` / CI | Fórmulas, validações, LoS, movimento, status, missões, tempestade, farol, visibilidade, ameaça |
| Cenários de partida | Runner JUnit próprio (`ScenarioRunner`) lendo JSON | `mvn test` / CI | Fluxo completo, transições, eventos, hashes, replay |
| Contrato de config | JUnit | CI | Schema, integridade, valores vinculantes, fixtures |
| Contrato de plugin | JUnit + smoke manual no host | CI (parcial) + release | `plugin.properties`, `extensions.idx`, provider, controller, JAR limpo |
| Apresentação (UI) | Testes de lógica de view model + smoke manual/roteiros + capturas | Local/release | Prévia = resultado, overlays somente leitura, HUD, a11y, 1080p/1280×800 |
| Performance | Perfil manual/script + asserts leves | Local/CI noturno | 60 fps 5×5 com VFX e Mapa de Ameaça, memória, carregamento |

- `maven-surefire-plugin` com `-Djava.awt.headless=true`; nenhum teste unitário abre janela ou acessa rede.
- Testes de regra não leem arquivos do disco diretamente: carregam fixtures do classpath via `InputStream`.
- `corsarios-testing` fornece builders (`MatchStateBuilder`, `FleetFixtures`, `LayoutFixtures`) e o `ScenarioRunner`.

## 2. Vetores normativos (Anexo A do Plano)

Obrigatórios e derivados do GDD v1.2 (§§I/J/K) + D1–D21:

- **A.1 Dano F1** (itens 1–12): Canhão Leve/Morteiro, ângulos ×1.0/1.25/1.50, pólvora, Evasão, Brace; Morteiro ignora ângulo/armadura/LoS.
- **A.2 Dano F2:** fórmula completa com Armadura (Blindagem Reforçada), enseada ×0.75 para armas longas, exemplo do GDD (Canhão Longo lateral 24 → `floor(24*1.25)=30 −4 −3 = 23`; com 2 Brace = 15), Pólvora + enseada, Morteiro ignora Armadura, fogo de piche (8, sem armadura, Defesa/Brace reduzem).
- **A.3 Movimento/PA/terreno/relógio:** tabuleiro com Velame/teto, recife custa 2 e −1 Velame, vento +1 se ≥1 passo a favor; arena `PA_turno` vs `PA_movimento_máx`, Náufrago +1 PA sem elevar teto de movimento, giro 90° grátis + 1 PA adicional, Sobrecarga −2 PA de movimento (não acumula, renova), Tempestade rodadas 8–12, dano 10 ignorando Armadura/Defesa/Brace.
- **A.4 Farol do Arquipélago e Leitura Tática (GDD v1.2 §§I, J):** Farol no centro fixo (linha 5, coluna 5), navegável, sem spawn de missão; controle no início da rodada só para um lado, ambos/nenhum → ninguém, Tempestade no centro → ninguém; revelação de posições e de cada movimento executado (origem → destino), inclusive em neblina; expira/renova no próximo início; efeito não consumido por arena; união com a missão **Posto de Vigia** (contadores independentes); `EngagementRules.preview` idêntico aos participantes reais (vetor 36), com contagem apenas de visíveis e aviso em Neblina Densa (sem revelar ocultos); Mesa Aberta idêntica ao estado público (inclui Reparo 0/1 ou 1/1 nesta arena); `ThreatRules` (F1) por inimigo vivo **que ainda não ativou na rodada**, PA previsto (`PA_Base` + bônus pendente; Sobrecarga não reduz PA de tiro), armas individuais com custo ≤ PA, alcance min(alcance, 4) em Neblina Densa, LoS pela rotina real, Morteiro 3×3, fogo ativo + contorno de poças apagadas, sem previsão de movimento, sem dano/alvo da IA, oculto/ilegível não conta.
- **AC-I1..AC-I10 (GDD v1.2 §I.6), AC-J1..AC-J10 (§J.7) e AC-K1..AC-K5 (§K.4):** cada critério vira teste vetorial/cenário rastreável (`I-01`.., `J-01`.., `K-01`..).

Cada vetor vira um teste parametrizado (`@ParameterizedTest`/`@CsvSource` ou fixture JSON) com id rastreável (`A1-01`, etc.) e referência na matriz de rastreabilidade (`10`).

## 3. Testes unitários por módulo de regra

| Componente | Casos mínimos |
| :--- | :--- |
| `FleetValidator` | 1–5 navios; 0/6 navios; orçamento =100, =101; cada casco+armas+skills soma; sem arma; slots excedidos; skills duplicadas no navio; armas repetidas permitidas; slot vazio permitido; ids inexistentes; custo vinculante do briefing |
| `AngleRules` | 8 direções, delta wrap, fronteiras ±45° e ±135°, Morteiro força frontal; simetria |
| `DamageCalculator` | fórmula/ordem; `floor` antes das subtrações; nunca negativo; consumo de Brace (cargas necessárias, todas no próximo ataque); quebra `breakdown` consistente |
| `RangeRules` | Chebyshev; alcance 5/2/8; teto 4 em neblina; 3×3 recortado por bordas |
| `LineOfSight` | ilha bloqueia todos os diretos; fumaça bloqueia só Canhão Longo; Morteiro ignora; empate em quina = bloqueado; origem/destino não bloqueiam |
| `BoardMovementRules` | orçamento de passos; recife custo 2 + Velame; vento; Velame 0; ilha intransponível; não sair da grade |
| `ArenaMovementRules` | PA total × PA movimento; Náufrago; giro; Sobrecarga; recife arena (2 PA + 1 Velame) |
| `EngagementRules` | declaração a ≤1; participantes ≤2 (Chebyshev) dos dois lados; preview = participants; contato = setor do atacante |
| `MissionRules` | spawn inicial 2; máx 3; +1/rodada; ≥3 setores; fora de Tempestade; livre/navegável; **fora do setor do Farol**; sem candidato; coleta ao terminar ativação; máx 1 por tipo/substituição; consumo de combate no fim da arena; missão **Posto de Vigia** 2 rodadas |
| `LighthouseRules` | Farol no centro `(4,4)` 0-indexado; 1 por mapa; só um lado → dono + efeito; ambos → disputado/ninguém; nenhum → ninguém; setor em Tempestade → ninguém e efeito anterior termina; retrato do início da rodada; renovação; não é missão; não é consumido por arena; módulo desligado → nenhuma verificação e terreno normal; AC-J1..J10 |
| `VisibilityRules` | base 3 setores; neblina 1; revelação ativa ignora distância/neblina; união de fontes; contadores independentes; movimentos revelados |
| `StormRules` | anéis r8..r12; descarte de missões; dano 10 no fim da ativação; afundamento conta; ignora defesas |
| `WeaponRules`/`SkillRules` | 5 armas e 6 skills; custos/PA; limites por turno/batalha; empurrão Caronada (bloqueio/grade); Sobrecarga; fogo/fumaça; aliados no 3×3; Armadura só diretos/Corrente |
| `ThreatRules` | somente inimigos vivos que ainda não ativaram na rodada; PA previsto sem gasto (bônus Náufrago; Sobrecarga não reduz PA de tiro); arma com custo > PA não ameaça; armas individuais (não combinadas); alcance Chebyshev e teto 4 em Neblina Densa; LoS pela rotina real (fumaça só bloqueia Canhão Longo); Morteiro união 3×3 sem LoS; células ocupadas ou vazias, exceto célula do atirador; fogo ativo 3×3 + contorno de poças apagadas sem simular ignição; sem previsão de movimento/rota/dano/alvo de IA; oculto não conta; determinístico e sem RNG (AC-I1..I5) |
| `VictoryChecker` | frota 0; 0×0 no mesmo evento = empate; motivo |
| `StateHash` | estabilidade; sensível a cada campo de regra; ignora UI (inclusive preferências de F1/F2/F3) |
| `Skills/Reparo` | AC-K1..K5: 1 uso por navio por arena; não usa 2ª vez na mesma arena; nova arena redefine (usou ou não; não acumula); tabuleiro/Posto de Vigia/Farol não devolvem uso; custo 5/2 PA/cura 15 até o máximo; afundado não retorna; UI/Mesa Aberta mostra 0/1 ou 1/1 nesta arena |
| `RngService` | vetores próprios; streams independentes; contrafactual; sem consumo em consultas |
| `ConfigValidator` | config válida; campo ausente; tipo errado; referência quebrada; custo vinculante divergente; layout inconsistente |

## 4. Cenários de partida (headless)

Formato `scenarios/*.json`:

```json
{
  "id": "slice_full_match",
  "seed": 42,
  "mapId": "layout_01",
  "config": "game_config.json",
  "commands": [ { "type": "BUILD_FLEET", "payload": { ... } }, ... ],
  "expect": { "finalPhase": "RESULT", "winner": 0, "finalHash": "<sha256>" }
}
```

- `ScenarioRunner` executa pelo `ActionResolver`, coleta eventos/estado e compara hash/resultado. `expectedHash` pode ser atualizado conscientemente via modo `-DupdateGolden=true` após revisão; mudanças de regra exigem justificativa no PR.
- Cenários mínimos por fase:
  - **F1:** `board_basic`, `missions_powder`, `engagement_basic`, `engagement_preview_matches`, `arena_duel`, `arena_mortar_friendly_fire`, `arena_brace`, `slice_full_match`, `determinism_x3`.
  - **F2:** `weapons_all`, `skills_all`, `fire_piche`, `smoke`, `status_*`, `terrain_all`, `storm_clock`, `missions_all`, `inherit_all_layouts`, `lighthouse_control`, `lighthouse_reveal_fog`, `lighthouse_with_posto_de_vigia`, `lighthouse_storm_block`, `lighthouse_disabled`, `lighthouse_movements_log`, `reparo_duas_arenas` (AC-K1..K5), `arena_full_*`, `threat_map_cells` (AC-I1..I5), `ship_state_panel` (AC-I6/I7), `engagement_preview_matches` (AC-I8/I9), `engagement_preview_fog_hidden`, `threat_map_visibility`, `bot_full_layout_01..03`, `config_tuning_reflects`.
- Cada bug de regra reportado vira `regress_XXXX.json` (Regra do Plano §1.10).

## 5. Testes de apresentação e "prévia = resultado"

- **Regra de ouro:** pré-visualização (alcance, LoS, ângulo, área 3×3, custo PA, dano estimado) e resultado do comando usam as mesmas funções do core. Teste de propriedade: para estados/comandos gerados (fixos ou aleatórios com seed de teste), `Preview.compute(state, cmd)` deve bater campo a campo com o `DamageApplied`/estado resultante de `ActionResolver.resolve(state, cmd)` (cenário `preview_matches_result`, CA-F3-04).
- **Somente leitura e opcionalidade:** teste que chama `EngagementRules.preview`, `VisibilityRules` (consultas), `ThreatRules` e o view model da Mesa Aberta e verifica `stateHash` antes/depois idêntico, sem eventos de domínio e sem consumo de RNG; ligar/desligar F1/F2/F3 nas Opções não altera estado, PA, turno nem resultado (AC-I10), com preferência persistida. F1 desligado por padrão; clique/hover em inimigo isola no F1; estado vazio exibe a mensagem; F2 não abre navio oculto no Tabuleiro; F3 mostra aviso em Neblina Densa e indicador de distância por candidato.
- **Testes de view model (sem GUI):** lógica de seleção, habilitação de cartas (PA/alcance/LoS/uso), contadores da prévia de engajamento, estados do Farol/HUD e do painel Mesa Aberta em JUnit headless (view models em `corsarios-app`).
- **Smoke/Swing:** componentes podem ser instanciados em ambiente com display (ou headless para layout sem `JFrame`); roteiros manuais/automatizados com `Robot`/captura de painel offscreen (`BufferedImage` de `JPanel.printAll`) para checar renderização e tamanho 1920×1080/1280×800. Testes de GUI automatizados completos não são gate de CI; são gate de release (evidências de captura).
- **Acessibilidade:** simulação de daltonismo (matrizes de cor aplicadas a capturas) e verificação de contraste dos tokens; checklist do Guia de Arte §13.
- **Testes manuais de aceite:** dois jogadores hotseat em partida completa (F1) e partidas vs Bot nos 3 layouts (F2); 10 partidas consecutivas sem crash (F4).

## 6. Testes de contrato do plugin

- `PluginDescriptorTest`: lê `plugin.properties` do classpath, valida `plugin.id`, versão SemVer, `plugin.class` existente e `minAppVersion`.
- `ExtensionIndexTest`: verifica que `META-INF/extensions.idx` (gerado no build) contém `CorsariosScreenProvider` (teste pós-compile no módulo plugin ou verificação pelo shade).
- `ScreenProviderTest`: instancia o provider com `PluginServices` fake/mocks ou real se disponível; `screens()` retorna `corsarios.tela`; `factory()` cria controller cujo `getPanel()` não é nulo.
- `JarContentTest`: inspeção do JAR sombreado — não contém `com/dsg/nexusmod/**`, `org/pf4j/**`, `org/slf4j/**`; contém `plugin.properties`, `META-INF/extensions.idx`, `game_config.json`, layouts, nativos GDX; `gson` relocado.
- `LifecycleTest`: `@OnInit`/`@OnDispose` param timers/executors; `PluginRuntime.shutdown()` libera recursos; abrir/fechar tela repetidas vezes sem vazamento.
- **Smoke no host real** (roteiro manual obrigatório por fase): instalar JAR em `plugins/`, abrir tela, jogar, navegar para fora e voltar, fechar, ver logs.

## 7. Testes de config e tuning

- `ConfigValidatorTest` (ver `05` §2).
- `TuningReflectsTest` (CA-F2-09): alterar uma cópia da config (ex.: dano do Morteiro 18→20), resolver um tiro com a config alterada e verificar que dano e pré-visualização refletem 20 sem mudança de código.
- `BriefingInvariantsTest`: custos/PA/slots vinculantes iguais ao `BRIEFING_FONTE.md`.
- `LayoutValidationTest`: grid 81/144 entradas; blueprint existente; `lighthouseSector` central `(4,4)`, navegável, sem obstáculo/custo extra, sem spawn de missão; quando `lighthouse.enabled=false`, setor usa terreno normal; cobertura dos 3 layouts.

## 8. Testes de bot (F2)

- `BotFleetBuilder`: toda frota gerada é válida (1–5 navios, ≤100, ≥1 arma, slots, sem skill duplicada) para N seeds.
- `BotLegality`: 3 partidas completas (uma por layout) sem `CommandRejected`; bot só age sobre `BotObservation` (teste de campos: observação não contém ids/posições de inimigos ocultos; revisão de API).
- `BotDistinctLevels`: `easy` vs `normal` geram decisões/logs diferentes em cenário fixo.
- `BotFarol`: valoriza Farol a ≤2 setores sem missão mais próxima; contesta quando inimigo controla (cenário dedicado).

## 9. Desempenho e estabilidade

- Perf: 5×5 navios na arena, VFX, Tempestade e Mapa de Ameaça ligado; alvo 60 fps em 1080p na máquina de referência; menu carrega ≤5 s e partida ≤10 s (F4).
- Mapa de Ameaça: perfil com 5×5 e 5 armas; decisão de cache/limite se necessário; toggle instantâneo; não recalcular fora de seleção/estado.
- Memória: 5–10 partidas consecutivas sem crescimento descontrolado; timers/streams de áudio fechados.
- `Timer` Swing só ativo quando necessário; sem `repaint()` contínuo em telas paradas.

## 10. Matriz de evidências por fase (resumo)

| Fase | Gates de teste |
| :--- | :--- |
| F1 | Unitários A.1 + FleetValidator + LoS/PA/movimento; cenários F1 (incl. `engagement_preview_matches`, `slice_full_match`); `preview=result` no subconjunto F1; determinismo ×3; plugin carrega no host; manual: 2 partidas hotseat |
| F2 | Todos os unitários A.2–A.4; cenários F2 (armas, skills, fogo, terreno, tempestade, missões, farol, threat map, mesa aberta, engajamento); bot legal/válido; tuning reflete; logs/CSV; manual: partidas vs Bot nos 3 layouts |
| F3 | Regressão F1/F2 verde; `preview_matches_result` completo; assets validados; a11y/daltonismo; 60 fps; checklist Guia de Arte §13; manual: capturas 1080p/1280×800 |
| F4 | GDD §G.1 100%; 10 partidas consecutivas sem crash; 0 S1/S2; performance; smoke em máquina limpa; build reproduzível |

## 11. Convenções de falha e relatório

- Nenhum teste comentado/desabilitado sem issue e prazo; `@Disabled` requer justificativa no código.
- CI (quando houver) roda `mvn -q verify` headless e publica relatório JUnit; gates de fase exigem build verde.
- Evidência de aceite: log do runner + capturas/vídeo (quando possível) + checklist assinado; salvar em `docs/entrega/faseX/`.
