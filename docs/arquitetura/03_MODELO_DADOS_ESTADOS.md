# 03 — Modelo de Dados, Comandos, Eventos e Máquina de Estados

## 1. Agregado raiz `MatchState`

`corsarios-core` usa **record imutável** como agregado raiz. Toda transição produz nova instância via `ActionResolver`; o estado é serializável (JSON) e possui `StateHash` canônico.

```java
public record MatchState(
    String schemaVersion,          // "1.0"
    long seed,
    String mapId,                  // "layout_01"
    MatchPhase phase,
    int round,                     // 1..N (0 em FLEET_BUILD)
    int initiativePlayer,          // quem inicia o tabuleiro (sorteado no BOARD_SETUP)
    int activePlayer,              // jogador do turno/ativação atual
    List<FleetEntry>[] fleets,     // por jogador (1..5 navios validados) — usar List<List<...>>
    List<ShipState> ships,         // todas as embarcações da partida (id estável)
    BoardState board,              // null antes de BOARD_SETUP / após RESULT? manter último
    ArenaState arena,              // null fora de arena
    MatchStats stats,
    Integer winner,                // 0/1/2(empate)? usar enum Result
    List<String> pendingReasons    // último motivo de rejeição? preferir evento CommandRejected
) { ... }
```

Representações auxiliares:

- `Phase`: `FLEET_BUILD, BOARD_SETUP, BOARD_TURN, ARENA_DEPLOY, ARENA_TURNS, ARENA_HARVEST, RESULT`.
- `ShipState`: `id` (ex.: `p0_escuna_1`), `owner`, `classId`, `name`, `hull`, `hullMax`, `sail`, `sailMax`, `weapons[]` (instância por slot: `weaponId`, `firedThisTurn`), `skills[]` (instância: `skillId`, `usedThisTurn`, `usedThisBattle`), `bowHeading` (0..7), `boardPos` (`Cell` ou null se afundado), `arenaPos` (`Cell` ou null se fora da arena), `inArena`, `apTurn`, `apMoveMax`, `freeRotationUsed`, `braceCharges`, `overloadTurns` (ou flag/duração), `evasionUntilTurn`, `armorBonus`, `defenseBonus`, `missionBonuses` (mapa tipo→bônus), `reveal`? não no navio, `sunk`, `modifiers`.
- `BoardState`: `size` (9), `sectors[]` (terreno efetivo), `sectorBlueprintId[]`, `wind` (`dx,dy`), `missions[]` (id, type, cell, spawnRound), `lighthouse` (`LighthouseState`: `sector`, `controller` (`null`/`0`/`1`), `contested`, `effectRound`), `stormRing` (derivado de round/regra), `sunkCells`? não.
- `ArenaState`: `size` (12), `blueprintId`, `sourceSector`, `defender`, `attacker`, `deploy` (`DeployState`: bordas escolhidas, fila de colocação, proas), `turnOrder` (por lado com flags de ativação), `cells[]` (terreno efetivo), `shipsInArena[]` (ids), `smokeClouds[]` (id, origin cell, cells[3×3], turnsRemaining), `firePools[]` (id, ownerShipId, cell, state `APAGADA|ACESA`, cells[3×3], roundsRemaining), `activeShipId`, `activationState` (PA gasto, giro grátis usado, armas disparadas, skill usada).
- `MissionBonus`: `NAUFRAGO(+1 AP 1º turno)`, `POLVORA(x1.25)`, `BLINDAGEM(+4 Defesa)`, `POSTO_VIGIA(revela 2 rodadas)`; por navio, máx. 1 de cada; `polar` substitui.
- `LighthouseState`: ver §5.
- `MatchStats`: arenas disputadas, navios perdidos, dano causado/recebido, rodadas, etc. (alimenta Resultado e CSV de tuning).

Todas as coleções são copiadas (`List.copyOf`/`Map.copyOf`) para garantir imutabilidade profunda. Células podem ser `record Cell(int x, int y)`; mapas de frota são `List<FleetEntry>`.

## 2. `Command` e `DomainEvent`

- `Command(String type, Map<String,Object> payload)` — payload validado e convertido pela regra; `ActionResolver` rejeita comando desconhecido/malformado.
- `DomainEvent(String type, Map<String,Object> payload, long seq)` — `seq` monotônico na partida (armazenado em `MatchState` ou contador do log de replay) para ordenação/telemetria.
- `Resolution(MatchState state, List<DomainEvent> events, boolean stateChanged)`.
- **Comando inválido nunca muta o estado**; emite `CommandRejected{reasonCode, details}` e devolve o mesmo estado (`stateChanged=false`). Códigos de motivo estáveis (ex.: `FASE_INVALIDA`, `PA_INSUFICIENTE`, `ARMA_JA_DISPARADA`, `ALVO_FORA_DE_ALCANCE`, `LOS_BLOQUEADA`, `USO_ESGOTADO`, `SLOT_INVALIDO`, `FROTA_INVALIDA`, `MOVIMENTO_INVALIDO`, `COMANDO_DESCONHECIDO`) para a UI traduzir em texto.

### Comandos (contrato do Plano §1.6 adaptado)

| Tipo | Fase | Payload | Eventos típicos |
| :--- | :--- | :--- | :--- |
| `BUILD_FLEET` | FLEET_BUILD | `player, ships[{shipClassId, weapons[], skills[]}]` | `FleetValidated` / `CommandRejected` |
| `PLACE_SHIP` | ARENA_DEPLOY | `shipId, edge, cell, proa` | `ShipPlaced`, `DeployPhaseChanged` |
| `MOVE_SHIP` | BOARD_TURN | `shipId, path[]` | `ShipMoved`, `SailDamaged`, `MissionCollected`, `StormDamage` |
| `ROTATE_SHIP` | ARENA_TURNS | `shipId, delta90(+1/-1)` | `ShipRotated`, `APSpent` |
| `FIRE_WEAPON` | ARENA_TURNS | `shipId, weaponSlot, targetCell` | `WeaponFired`, `DamageApplied` (1..9), `PushesApplied`, `OverloadApplied`, `FireIgnited`, `SmokeBlocked`, `ShipSunk` |
| `USE_SKILL` | ARENA_TURNS | `shipId, skillSlot, targetCell?` | `SkillUsed`, `HullRepaired`, `EvasionApplied`, `SmokeCreated`, `FirePoolCreated`, `APSpent` |
| `DECLARE_ENGAGEMENT` | BOARD_TURN | `shipId` (após fim do movimento) | `EngagementDeclared`, `ArenaRosterBuilt`, `ArenaStarted` |
| `END_ACTIVATION` | BOARD_TURN / ARENA_TURNS | `shipId` | `ActivationEnded`, `BraceGained` (arena), `StormDamage` (tabuleiro), `ActivationStarted` |
| `END_TURN` | BOARD_TURN / ARENA_TURNS | `player` | `TurnEnded`, `TurnStarted`, `StormAdvanced` |
| `CONFIRM_RESULT` | RESULT | — | `MatchClosed` |

Observação: o Plano lista `MOVE_SHIP` na fase `BOARD_TURN` e movimento na arena por comandos de célula; a arena pode usar `MOVE_SHIP` com `path/cell` (fase `ARENA_TURNS`) ou reutilizar `MOVE_SHIP` em ambas as fases. Decisão: **um único `MOVE_SHIP`** com `{shipId, path[]}` válido em `BOARD_TURN` e `ARENA_TURNS` (ADR-0010). `DECLARE_ENGAGEMENT` deve ser precedido por `MOVE_SHIP` que termina em setor a ≤1 de inimigo; pode ser o mesmo turno/ativação.

### Eventos de domínio (enum estável)

`FleetValidated`, `ShipPlaced`, `DeployPhaseChanged`, `ShipMoved`, `SailDamaged`, `MissionSpawned`, `MissionCollected`, `MissionDiscarded`, `EngagementDeclared`, `ArenaRosterBuilt`, `ArenaStarted`, `TurnStarted`, `TurnEnded`, `ActivationStarted`, `ActivationEnded`, `ShipRotated`, `APSpent`, `BraceGained`, `WeaponFired`, `DamageApplied{targetId, amount, breakdown, hpBefore, hpAfter, sourceId, isFire, cell}`, `PushesApplied`, `OverloadApplied`, `SkillUsed`, `HullRepaired`, `EvasionApplied`, `SmokeCreated`, `SmokeExpired`, `FirePoolCreated`, `FireIgnited`, `FireExpired`, `ShipSunk`, `StormAdvanced`, `StormDamage`, `LighthouseControlChanged{round, controller|null, contested, sector}`, `RevealChanged{player, source, active, roundsRemaining}`, `ArenaEnded`, `ArenaHarvested`, `MatchEnded`, `CommandRejected`.

Eventos são a **única** fonte para apresentação reativa (VFX, animações, áudio, log). `EngagementPreview`, `ShipStatePanel` e `ThreatMapOverlay` são consultas somente leitura e **não geram comando nem evento**.

## 3. Máquina de estados da partida

```mermaid
stateDiagram-v2
    [*] --> FLEET_BUILD: abrir tela / nova partida
    FLEET_BUILD --> FLEET_BUILD: BUILD_FLEET inválido (rejeitado, sem mutar)
    FLEET_BUILD --> BOARD_SETUP: ambos com frota válida
    BOARD_SETUP --> BOARD_TURN: sorteia iniciativa + 2 missões (round 1)
    BOARD_TURN --> ARENA_DEPLOY: DECLARE_ENGAGEMENT (navio ativo a <=1 setor)
    ARENA_DEPLOY --> ARENA_TURNS: posições/proas confirmadas (defensor escolhe borda; defensor posiciona primeiro; atacante age primeiro)
    ARENA_TURNS --> ARENA_HARVEST: um lado com 0 navios em arena
    ARENA_HARVEST --> BOARD_TURN: ambos still têm navios (continua ativação de onde parou)
    ARENA_HARVEST --> RESULT: frota de um lado = 0
    BOARD_TURN --> RESULT: VictoryChecker != NONE (inclui Tempestade)
    RESULT --> FLEET_BUILD: jogar novamente (novo MatchState, seed nova, nada herdado)
    RESULT --> [*]: menu principal
```

Notas:

- `BOARD_SETUP` é uma fase explícita curta (pode ser resolvida dentro de `BUILD_FLEET` se o Produtor preferir menos estados; mantida para refletir o Plano). Nela: `RngStreams.BOARD_INIT` sorteia iniciativa, spawn inicial de 2 missões, e monta o tabuleiro a partir do layout.
- `ARENA_HARVEST` aplica consumo de bônus de combate, resets (PA/Brace/Evasão/Sobrecarga/uso de Reparo), remove afundados do tabuleiro, devolve sobreviventes aos setores de origem e, se houver vencedor, vai a `RESULT`; senão volta ao `BOARD_TURN` **do mesmo jogador ativo**, que continua ativando os navios restantes (o turno do defensor não é pulado).
- `RESULT` congela o estado (sem novos comandos exceto `CONFIRM_RESULT`); "jogar novamente" cria novo `MatchState` com nova seed.

### Pipeline de início de rodada do tabuleiro (ordem fixa — GDD v1.2 §J.3, prevalecendo sobre a ordem do Plano D19)

Implementado em `TurnScheduler.startOfRound`/`iniciarRodada()` (função única, logada), chamado quando `round` incrementa:

1. Se `round >= storm.startRound` (8), avança/instala a Tempestade (anel = `round - 8`; `r12` toma todo o mapa) e descarta missões em setores de Tempestade (`MissionDiscarded`).
2. Se missões ativas < 3, sorteia 1 nova missão (`mission_spawn`) em setor navegável, livre, fora da Tempestade, **fora do setor do Farol** e a ≥3 setores (Chebyshev) de qualquer navio; sem candidato, não surge.
3. **Encerra o `Vigia do Farol` vigente e avalia o controle do Farol do Arquipélago** (se o módulo estiver habilitado): se o setor do Farol **não estiver em Tempestade** e exatamente um jogador tiver ≥1 navio vivo no `lighthouseSector`, ele recebe `Vigia do Farol` até o início da próxima rodada; se ambos, nenhum, ou o setor estiver em Tempestade, ninguém recebe; emite `LighthouseControlChanged{round, controller|null, contested, sector}`.
4. Avança/expira contadores das fontes de revelação (missão **Posto de Vigia**: 2 rodadas completas a partir da rodada seguinte à coleta; **Vigia do Farol**: até este início de rodada, conforme etapa 3) e emite `RevealChanged`.
5. Inicia o turno do primeiro jogador da rodada (`TurnStarted`).

O controle do Farol é um retrato do início da rodada: sair/afundar durante a rodada não revoga antes do próximo início; manter-se sozinho renova. O efeito não é consumido por arena; não é reavaliado durante a arena. Se o módulo do Farol estiver desligado (flag de partida/mapa — GDD v1.2 §J.8), o setor do Farol volta ao terreno normal do layout e nenhuma verificação ocorre.

## 4. Regras operacionais de arena (estado de ativação)

`ShipState` na arena carrega/derriva:

- `apTurn = PA_Base + bônusNaufrago(se 1º turno na arena)`; comando `ACTIVATION` calcula no início e guarda `apRemaining`.
- `apMoveMax = min(PA_turno, max(0, Velame_atual - Sobrecarga));` o +1 PA do Náufrago **não** aumenta o teto de movimento (D5).
- `freeRotationUsed`: até 90° grátis por ativação; cada 90° adicional custa 1 PA do total.
- `weaponsFiredThisTurn[slot]`; `skillsUsed` (`usesPerTurn`, `usesPerBattle`). **Reparo de Emergência (GDD v1.2 §K):** 1 uso por navio **por arena** (`usedThisBattle` zerado ao entrar em nova arena, inclusive se o navio não usou; não acumula; não é recuperado por rodadas no tabuleiro, Posto de Vigia ou Farol); custo 5 pts, 2 PA, cura 15 de Casco até o máximo; a Mesa Aberta mostra “1/1” ou “0/1 nesta arena”.
- `braceCharges`: ao `END_ACTIVATION`, cada PA não gasto vira 1 carga; cada carga reduz 4 do **próximo** ataque; todas consumidas nesse ataque; expiram no início da próxima ativação do navio.
- `evasion`: +3 Defesa até o início do próximo turno do navio; 1 uso/turno; não persiste entre arenas.
- `overload`: −2 PA de movimento no próximo turno do alvo; não acumula (renova duração).
- `armorBonus`: +4 Armadura (Blindagem Reforçada) contra tiros diretos e Tiro de Corrente; Morteiro e fogo ignoram.
- `smokeClouds` / `firePools`: efeitos de estado da arena; fumaça 3×3 dura 2 turnos completos e bloqueia LoS só do Canhão Longo; fogo 3×3 queima a rodada da ignição e a seguinte.

Ordem do cálculo de dano (`DamageCalculator`, GDD §5.4):

```
fator = 1.00 frontal | 1.25 lateral | 1.50 popa (Morteiro força 1.00)
Dano = max(0, floor(base * fator * fatorBonusPolvora * fatorEnseada)
              - armaduraEfetiva - defesa - 4*braceCargas)
```

`breakdown` acompanha o `DamageApplied` para a UI/Mesa Aberta/log. A pré-visualização usa exatamente a mesma função.

## 5. Estruturas específicas das Ideias 3 e 5

### 5.1 Farol do Arquipélago (`LighthouseState`) — GDD v1.2 §J

- **Exatamente 1 Farol por mapa**, no **setor central fixo** do tabuleiro 9×9: **linha 5, coluna 5 (1-indexado) = `(x=4, y=4)` 0-indexado**. O setor é navegável, sem custo extra de movimento, sem dano de recife, não bloqueia LoS e não é ilha/rochedo; se o layout previa obstáculo no centro, o setor do Farol o substitui. **Não recebe spawn de missão.** Módulo **MVP opcional/desligável** por flag de partida/mapa (`lighthouse.enabled`); se desligado, o setor volta ao terreno normal do layout (GDD §J.8) e a arte/regra do marco fica inativa.
- `BoardState.lighthouse = { sector, enabled, controller (null/0/1), contested, effectActiveForPlayer, effectSource }`.
- Efeito `Vigia do Farol`: `VisibilityRules` trata como fonte de revelação independente; revela **todas** as embarcações inimigas (posição atual) e **cada movimento efetivamente executado** no tabuleiro (origem → destino, incluindo entrada/saída do Farol), inclusive além de 3 setores e em neblina (GDD §J.3). Não revela plano futuro, caminho pretendido, alcance potencial, alvo ou intenção.
- Não é missão: não ocupa vaga, não é sorteado/coletado/descartado como missão; ao final do efeito, inimigos fora da visão tática normal voltam a ficar ocultos e seus movimentos deixam de ser exibidos. O blueprint da arena do setor contém o farol em escala de arena.
- **Tempestade:** se o setor do Farol estiver sob Tempestade na verificação (GDD §J.4/J.5), **ninguém recebe** `Vigia do Farol` naquela rodada e o efeito anterior termina; o setor continua aplicando 10 de dano a quem termina ativação ali. O efeito não é consumido por arena.
- Fontes de revelação (`VisibilityRules.RevealSource`): `POSTO_VIGIA` (missão **Posto de Vigia** — nome oficial da missão na v1.2; 2 rodadas completas a partir da rodada seguinte à coleta, não consumido em arena, vinculado ao navio coletor) e `VIGIA_DO_FAROL` (até o próximo início de rodada). Acumulam por **união**; cada uma tem contador próprio no `MatchState`; nunca somam duração/bônus.
- Visão normal continua valendo para todos: inimigo visível se revelação ativa **ou** navio aliado a ≤3 setores (≤1 se o setor do inimigo for `fog`). Em Neblina Densa, o controlador do Farol vê todos os inimigos/movimentos; a Neblina continua valendo para visão de quem não controla e para o teto de alcance 4 na arena.
- **Nomes canônicos (GDD §J.1):** missão = **Posto de Vigia**; marco fixo = **Farol do Arquipélago**; efeito = **Vigia do Farol**. Nunca chamar a missão de “Farol” na UI/ajuda.

### 5.2 Pacote Leitura Tática (consulta pura) — GDD v1.2 §I

Os três componentes (F1/F2/F3) são **opcionais e ligáveis/desligáveis individualmente nas Opções**, com preferência local sem efeito nas regras; nenhum consome PA/turno/tempo ou altera `MatchState`; não geram comando nem evento de domínio.

- **F1 — Mapa de Ameaça (somente Arena):** `ThreatRules` recebe `state`, `enemyShipId` (ou união de todos) e devolve células ameaçadas **por inimigos vivos em arena que ainda não ativaram nesta rodada**. Cálculo por inimigo elegível (GDD §I.2): `PA_disponivel = PA_Base + bônus de PA pendente` (ex.: Náufrago no 1º turno; Sobrecarga **não** reduz o PA total de tiro, só PA de movimento); para cada arma instalada cujo custo de PA ≤ `PA_disponivel` (cada arma disponível; armas não somam como ataque combinado): `alcance_efetivo = min(alcance, 4)` se Neblina Densa ativa na arena; tiros diretos marcam células com distância Chebyshev ≤ alcance e LoS válida pela mesma rotina (`LineOfSight`); Morteiro (sem LoS) marca a união das áreas 3×3 das células-alvo dentro do alcance (recorte 12×12); células-alvo podem ser ocupadas ou vazias, exceto a própria célula do atirador; habilidades/estados de dano (Evasão, Brace, Blindagem, Pólvora, Restos, Velame) não alteram alcance. Riscos existentes: áreas 3×3 de fogo ativo + contorno das poças apagadas, sem simular ignição futura. Não exibe caminho/destino provável, dano estimado, alvo da IA ou dado oculto; inimigo que já ativou não entra (volta na próxima rodada). Desligado por padrão; `V`/botão alterna; clique/hover em inimigo isola; estado vazio mostra “nenhuma ameaça pendente nesta rodada”.
- **F2 — Mesa Aberta (Tabuleiro e Arena):** `ShipStatePanel` expõe somente estado público de navio **visível** (no Tabuleiro, oculto não pode ser hover/clicado/listado; na Arena, todos são visíveis). Campos (GDD §I.3): identificação/facção/dono/setor ou célula/proa/fase; Casco/Velame atual/máx.; PA Base, PA disponível/restante e PA de movimento; armas por slot (nome, custo PA, alcance, dano-base, LoS, já disparada; no Tabuleiro só nomes); skills por slot com usos restantes (Reparo 0/1 ou 1/1 **nesta arena**, Evasão 0/1 por turno; demais sem limite próprio); bônus de missão carregados e condição de consumo/expiração; estados ativos (Blindagem, Evasão, Brace, Sobrecarga, fogo/fumaça relevante) e duração; efeitos globais (Posto de Vigia ativo/rodadas restantes; Vigia do Farol ativo); em Tabuleiro, custo/resumo de movimento do navio ativo. Somente leitura, não modal, não pausa, fecha por clique fora/`Esc`.
- **F3 — Prévia de Engajamento (somente Tabuleiro):** `EngagementRules.preview(state, attackerShipId)` usa a mesma regra de `participants` (Chebyshev ≤2 a partir do setor de contato = setor do atacante; ambos os lados, inclusive o atacante). Aparece ao final do movimento do navio ativo quando ele se torna elegível (inimigo a ≤1 setor), permanece junto ao botão Engajar até Confirmar/Cancelar, e pode ser mostrada no hover de destino que tornaria o engajamento possível; com o componente desligado, o engajamento funciona como na v1.1. Destaca contato, raio 2 setores (5×5 recortado em 9×9), todos os navios elegíveis, contadores “Você leva N · Inimigo leva M” (atacante incluído em N) e **indicador de distância (0, 1 ou 2) por navio candidato**, não só no atacante. Em **Neblina Densa**, não revela inimigos ocultos: conta apenas visíveis e exibe o aviso “Pode haver navios inimigos ocultos no raio (Neblina Densa)” (sem posição/quantidade de ocultos); inimigos revelados por Posto de Vigia/Vigia do Farol entram na contagem. Cancelar remove a prévia sem alterar estado; confirmar é ação explícita que emite `DECLARE_ENGAGEMENT`.
- `ThreatRules`, `EngagementPreview` e `ShipStatePanel` são consultas puras: não mutam `MatchState`, não consomem RNG e não emitem eventos de domínio.

## 6. `StateHash` canônico

- Serialização determinística: campos em ordem fixa, mapas ordenados por chave (ex.: `TreeMap`), listas na ordem canônica (frota na ordem de montagem; navios por id; missões por ordem de criação; efeitos por id de criação).
- `StateHash = SHA-256(canonicalJson)` (hex completo ou 32 chars truncados — usar 64 hex completos para reduzir colisão e manter simplicidade).
- Inclui seed, mapId, fase, round, jogadores, frotas, ships (todos os campos de estado), board (terreno, missões, farol, revelações), arena (se houver), stats, vencedor.
- Exclui dados puramente de apresentação (câmera, seleção, animação, preferências).
- Testes: mesma seed + mesmos comandos ⇒ mesmo hash em 3 execuções; replay produz hash idêntico ao original.

## 7. Serialização e versionamento

- Todo JSON externo (`game_config.json`, layouts, snapshot, replay) tem `schemaVersion`; `gddVersion` aparece na config para rastreabilidade — **atualizar para `"1.2"`** (GDD v1.2 publicado e conferido em 31/12/2026).
- `ConfigValidator` valida schema + integridade + tipos + referências cruzadas + valores mínimos/máximos; falha bloqueante com mensagem clara (não iniciar partida com config inválida).
- Snapshots de partida guardam `schemaVersion`, `gddVersion`, `configHash` (hash do JSON de config) e `stateHash`; incompatibilidade → informar e voltar ao menu, sem tentar migrar silenciosamente.
- IDs de config em `snake_case` sem acento; nunca renomear id publicado sem alias/migração (layouts e replays referenciam ids).
