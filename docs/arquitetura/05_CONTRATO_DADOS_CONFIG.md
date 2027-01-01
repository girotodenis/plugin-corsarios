# 05 — Contrato de Dados e Configuração

## 1. Arquivos e finalidade

| Arquivo | Local | Conteúdo | Consumido por |
| :--- | :--- | :--- | :--- |
| `game_config.json` | classpath (`corsarios-plugin` / GDX) | **Fonte única de tuning**: tabuleiro, arena, tempestade, combate, cascos, armas, skills, missões, farol, terreno, fogo, fumaça, metadados de versão. | `core.config.GameConfig` + `ConfigValidator`; UI e prévias leem do mesmo objeto. |
| `maps/layout_01.json` … `layout_03.json` | classpath | Tabuleiro 9×9 (terreno por setor, vento, `sectorBlueprint`, `lighthouseSector`) + `arenaBlueprints` 12×12 (8–12 por layout). | `ConfigLoader`, `MatchFlow`/`BoardState`/`ArenaState`. |
| `snapshot_*.json` | diretório do plugin (`environment()`/`pluginSettings()`) | `MatchState` + versões + hash (F2). | `StoragePort`. |
| `match_*.json` / `*.csv` | diretório do plugin | ReplayLog + estatísticas de tuning (F2). | Ferramentas de QA/análise. |
| `settings.json` | diretório do plugin | Preferências: escala UI, efeitos reduzidos, overlay de ameaça, volumes, tela cheia. | `GameSettings`/`StoragePort`. |

## 2. `game_config.json` — schema (contrato de forma)

O conteúdo detalhado segue o Plano §1.7, ajustado ao **GDD v1.2** (publicado em 31/12/2026): nome oficial da missão `posto_de_vigia`, flag do módulo do Farol (MVP opcional/desligável) e `gddVersion: "1.2"`. Estrutura:

```json
{
  "schemaVersion": "1.0",
  "gddVersion": "1.2",
  "board":   { "size": 9, "visionRadius": 3, "fogVisionRadius": 1, "missionInitial": 2, "missionMax": 3,
               "engagementDeclareRadius": 1, "engagementPullRadius": 2 },
  "arena":   { "size": 12, "deployRows": 3, "fogMaxWeaponRange": 4 },
  "storm":   { "startRound": 8, "ringsPerRound": 1, "damage": 10, "ignoresArmorDefenseBrace": true },
  "combat":  { "bracePerCharge": 4, "powderFactor": 1.25, "coveFactor": 0.75,
               "angleFrontal": 1.0, "angleLateral": 1.25, "angleRear": 1.5 },
  "ships":   { "escuna": {...}, "caravela": {...}, "fragata": {...}, "galeao": {...} },
  "weapons": { "canhao_leve": {...}, "caronada": {...}, "canhao_longo": {...}, "morteiro": {...}, "tiro_corrente": {...} },
  "skills":  { "blindagem_reforcada": {...}, "velas_de_corrida": {...}, "reparo_emergencia": {...},
               "manobra_evasao": {...}, "cortina_fumaca": {...}, "barris_piche": {...} },
  "missions":{ "naufrago": {...}, "polvora": {...}, "blindagem": {...}, "posto_de_vigia": {...} },
  "lighthouse": { "enabled": true, "sector": { "x": 4, "y": 4 }, "effect": "vigia_farol",
                  "evaluateAt": "start_of_round", "requiresSoleOccupant": true,
                  "revealsAllEnemies": true, "revealsEnemyMovement": true, "overridesDistanceAndFog": true,
                  "blockedByStorm": true, "forbidsMissionSpawn": true, "navigable": true,
                  "duration": "until_next_round_start", "isMissionCard": false },
  "terrain": { "open": {}, "island": {...}, "cove": {...}, "reef": {...}, "fog": {...}, "wind": {...}, "storm": {} },
  "fire":    { "damage": 8, "durationRounds": 2, "aoe": 3, "triggers": ["morteiro"], "maxOncePerRoundPerShip": true },
  "smoke":   { "aoe": 3, "durationTurns": 2, "blocksOnly": "canhao_longo" }
}
```

### 2.1 Valores vinculantes do briefing (não podem divergir)

| Embarcação | Custo | PA Base | Slots Arma/Skill |
| :--- | :---: | :---: | :---: |
| Escuna | 12 | 6 | 1 / 1 |
| Caravela | 18 | 5 | 2 / 1 |
| Fragata | 26 | 6 | 2 / 2 |
| Galeão | 34 | 4 | 3 / 2 |

| Arma | Custo | PA/uso |
| :--- | :---: | :---: |
| Canhão Leve | 4 | 2 |
| Caronada | 6 | 2 |
| Canhão Longo | 8 | 3 |
| Morteiro | 10 | 3 |
| Tiro de Corrente | 5 | 2 |

| Skill | Custo | PA |
| :--- | :---: | :---: |
| Blindagem Reforçada | 5 | passivo |
| Velas de Corrida | 5 | passivo |
| Reparo de Emergência | 5 | 2 |
| Manobra de Evasão | 4 | 1 |
| Cortina de Fumaça | 5 | 2 |
| Barris de Piche | 6 | 2 |

Orçamento total de frota: **100 pontos**; **1–5 navios**; ~pelo menos 1 arma por navio; slots respeitados; armas repetidas permitidas; skills sem duplicata no mesmo navio; slots podem ficar vazios sem reembolso.

Valores de Casco, Velame, Movimento de tabuleiro, dano, alcance, durações e bônus são **propostas do GDD** (tuning em `game_config.json`); o validador deve rejeitar tipos inválidos e referências quebradas, mas **não** deve travar valores de tuning que o GD altere via config (exceto os vinculantes acima e invariantes estruturais).

### 2.2 Invariantes de integridade (`ConfigValidator`)

- Campos obrigatórios presentes; tipos corretos; números finitos; sem `null` em chaves obrigatórias.
- Custos/PA/slots das tabelas vinculantes iguais ao briefing (se divergirem, falha com mensagem explícita; mudança exige decisão do Produtor + atualização do briefing).
- Referências cruzadas válidas:
  - `skills.*.blocksOnly` → id existente em `weapons` (ex.: `canhao_longo`);
  - `fire.triggers[]` → ids existentes em `weapons` (ex.: `morteiro`);
  - `missions.*.type` ∈ `{COMBAT, INFO}`; `lighthouse.effect` ∈ `{vigia_farol}`;
  - `terrain` contém todos os ids usados nos layouts;
  - `arenaBlueprints` referenciados existem; `ships`/`weapons`/`skills` usados em fixtures/validações existem.
- Faixas mínimas: `board.size == 9`, `arena.size == 12` (ou valores coerentes com os layouts); `visionRadius >= 1`; `engagementPullRadius >= engagementDeclareRadius`; `deployRows` ≥1 e ≤ `arena.size/2`; `storm.startRound >= 1`; `fire.aoe`/`smoke.aoe` ímpares (3×3) e ≥1; `bracePerCharge > 0`.
- `board.missionInitial <= board.missionMax`; `board.missionMax >= 1`.
- `lighthouse.isMissionCard == false` (a regra do Farol não é missão); `lighthouse.sector` = `{x:4, y:4}` (linha 5, coluna 5 do tabuleiro 9×9) quando o módulo está habilitado; `lighthouse.enabled` é a flag de escopo do módulo (MVP opcional/desligável — GDD v1.2 §J.8); `blockedByStorm`/`forbidsMissionSpawn`/`navigable` devem ser `true`.
- `schemaVersion` suportada pelo binário (hoje `1.0`); `gddVersion` apenas informativo/rastreabilidade.
- Regra do config: **Config inválida é bloqueante** — a tela mostra erro legível + log, não inicia partida.

### 2.3 Semântica de campos sensíveis

- `terrain.reef.boardExtraMoveCost=1` significa custo adicional: entrar em recife custa **2** de movimento (1 base + 1 extra) e causa `sailDamageOnEnter=1`; na arena `arenaMoveCost=2` (PA de movimento) + 1 de Velame. Implementar como `baseCost + extra` ou documentar explicitamente no teste para não gerar dúvida (ver `12`).
- `terrain.fog.boardVisionRadius=1` e `arenaMaxWeaponRange=4`; neblina no tabuleiro é propriedade do **setor do inimigo** (D7): se o setor do inimigo é `fog`, o limiar de visão cai para 1. Na arena, com **Neblina Densa ativa** (derivada do blueprint `fogDense`/células `fog` — fixar gatilho em teste vetorial na F2-S1), o alcance efetivo de **qualquer arma** é `min(alcance, 4)` (GDD v1.2 §I.2); o farol não remove a neblina para quem não controla.
- `ships.*.boardMove` = movimento base no tabuleiro (não confundir com PA de movimento na arena).
- `skills.reparo_emergencia.usesPerBattle=1` significa **1 uso por navio por arena**, redefinido ao entrar em nova arena (GDD v1.2 §K; “batalha” = arena; ver ADR-0011 e `12` — pendente de validação final do Produtor). Não acumula entre arenas e não é recuperado no tabuleiro.
- `lighthouse.evaluateAt=start_of_round`, `requiresSoleOccupant=true`, `duration=until_next_round_start`, `blockedByStorm=true`, `forbidsMissionSpawn=true`. O setor do Farol é fixo no centro; `lighthouse.enabled=false` restaura o terreno normal do layout e desativa arte/regra do marco.

## 3. Layouts (`maps/layout_XX.json`)

```json
{
  "id": "layout_01",
  "name": "Arquipélago do Farol — Enseada do Sino",
  "board": {
    "width": 9, "height": 9,
    "wind": { "dx": 1, "dy": 0 },
    "sectors": ["open", "... 81 entradas ..."],
    "sectorBlueprint": ["bp_01", "... 81 entradas ..."],
    "lighthouseSector": { "x": 4, "y": 4 }
  },
  "arenaBlueprints": {
    "bp_01": { "fogDense": false, "cells": ["open", "... 144 entradas ..."] }
  }
}
```

Validação do layout:

- `sectors` e `sectorBlueprint` com exatamente `width*height` entradas; ids de terreno e blueprint existentes.
- `lighthouseSector` = **centro fixo `{x:4, y:4}`** (linha 5, coluna 5, 1-indexado) quando `lighthouse.enabled=true`; o setor é **navegável**, sem custo extra de movimento, sem dano de recife, **não bloqueia LoS** e não é ilha/rochedo (GDD v1.2 §J.2/AC-J1). Se o layout previa obstáculo no centro, o setor do Farol o substitui (mar navegável com o marco). Erro se ausente quando habilitado, se não estiver no centro ou se não for navegável; com o módulo desligado, o setor volta ao terreno normal do layout. **O setor do Farol não recebe spawn de missão** (`MissionRules` exclui a célula do Farol). Na F1 o campo já existe em `layout_01` (reservado, sem regra ativa).
- Cada blueprint de arena tem `arena.size^2` células (144) com terrenos válidos; o blueprint do setor do Farol deve conter a representação do farol em escala de arena (campo/marcador de célula ou metadado visual — ver `07`); `fogDense` coerente com células `fog`.
- Terreno do tabuleiro e blueprint devem ser coerentes (ex.: setor `island` não precisa de blueprint jogável; setor `cove`/`reef`/`fog` deve ter blueprint correspondente). O Plano exige "herança de bioma e obstáculos" determinística via `sectorBlueprint`; **não** gerar arena proceduralmente no MVP.
- `layout_01` na F1: 8–12 blueprints, **apenas terrenos/obstáculos de mar aberto e ilha/rochedo** (recife, enseada, neblina e Tempestade são conteúdo da F2 e não devem ser adiantados no `layout_01` da F1); `layout_02`/`layout_03` na F2, cada um com 1 `lighthouseSector` central; 3 layouts do bioma Arquipélago do Farol no MVP. O módulo do Farol é **MVP opcional/desligável** (flag por partida/mapa; GDD §J.8) — decisão de escopo do Produtor registrada em `12`.

## 4. Carregamento e versionamento

- `ConfigLoader`/`LayoutLoader`/`ConfigValidator` (em **`corsarios-core/config`**, conforme PLANO v2 §1.3/§1.7 — decisão pós-F1-S1): leem `game_config.json` e os layouts do classpath via `InputStream` (exceção de fronteira de configuração; sem arquivo de sistema/rede); `ConfigValidator` retorna `ValidationResult{ok, errors, warnings, configHash}`; `GameConfigCodec` desserializa para records tipados. `corsarios-app` usa `ConfigLoader` via `GameSession`.
- `GameConfig` é **imutável** e injetado nas regras; nenhuma classe de regra lê arquivo diretamente.
- `configHash = SHA-256 do JSON canônico` armazenado em snapshots/replays/logs para diagnosticar divergências de tuning.
- Mudança de config (tuning) **não** exige mudança de código; cenários com números esperados devem derivar da config ou fixar a config da fixture (goldens usam a config versionada no repositório).
- `gddVersion` na config passa a `"1.2"` (GDD v1.2 publicado e conferido em 31/12/2026; §§I/J/K). O Guia de Arte v1.2.1 está harmonizado a essa versão.

## 5. Configurações de aplicação (não-regra)

Preferências do jogador (`GameSettings`), persistidas via `pluginSettings()`/arquivo `settings.json`:

- `uiScale` ∈ `{1.0, 1.25}`; `reducedEffects` booleano; `threatMapEnabled` booleano (**desligado por padrão** — GDD v1.2 §I.2/AC-I5); `openShipPanelEnabled` booleano (F2 Mesa Aberta, ligado por padrão); `engagementPreviewEnabled` booleano (F3 Prévia de Engajamento, ligado por padrão; desligado ⇒ engajamento como na v1.1); opção de desligar o pacote inteiro; `lighthouseModuleEnabled` (padrão conforme decisão do Produtor/flag de partida); `masterVolume`, `musicVolume`, `sfxVolume`, `muted`; `fullscreen`; `showHints`. Preferências locais por jogador; não alteram regras nem resultado.
- Não guardar dados pessoais; não guardar segredos.
- Escrita atômica (arquivo temporário + rename) para evitar corrupção em queda; leitura tolerante a falha (cai para defaults e avisa no log).

## 6. Fixtures de teste

`corsarios-testing/src/main/resources/fixtures/`:

- `game_config_test.json` (subconjunto reduzido para testes unitários rápidos; nunca substitui a config real nos testes de integração);
- `damage_vectors.json` (Anexo A), `movement_vectors.json`, `fleet_valid.json`/`fleet_invalid.json`;
- `layout_01.json` real ou fixture equivalente com 3 blueprints determinísticos;
- roteiros `scenarios/*.json`: `{seed, mapId, frotas, comandos[], expectedHash, expectedResult}`.
