# 06 — Determinismo, Seed, Replay e Portas de Entrada

## 1. Requisito

Mesma `seed` + mesmo `mapId` + mesma sequência de `Command` + mesma `game_config`/layouts ⇒ **mesmo `MatchState`** e **mesmo `StateHash`**, em qualquer máquina, execução e renderer (Java2D ou libGDX). O determinismo cobre regras e apresentação lógica; animação/relógio de parede não fazem parte do estado.

## 2. Proibições no núcleo

Em `corsarios-core` (e em tudo que deciding regras em `corsarios-app`):

- proibido `Math.random`, `new Random()`, `ThreadLocalRandom`, `UUID.randomUUID`;
- proibido `System.nanoTime`/`currentTimeMillis`/`LocalDate.now` para decisões (tempo só em animação/UI/log);
- proibido iterar `HashMap`/`HashSet` para gerar ordem de eventos/efeitos/empates; usar listas ordenadas ou `TreeMap`/`TreeSet`;
- proibido depender de identidade (`Object.hashCode`), `HashMap` de objetos mutáveis, ou ordem de `Class.getDeclaredMethods`;
- proibido acesso a rede/arquivo/thread dentro de `resolve`;
- proibido arredondamento dependente de `float`; usar `double` com operações determinísticas e `Math.floor` explícito na fórmula do GDD (como no Anexo A).
- IDs de entidades são determinísticos: navios `p{player}_{classId}_{index}` (ou contador sequencial na ordem da frota); missões `m{seq}`; nuvens/poças `s{seq}`/`f{seq}`; eventos com `seq` monotônico.

## 3. `RngService` determinístico

- Algoritmo explícito e implementado em Java puro (recomendado: **SplitMix64** de 64 bits, com as operações de máscara `0xFFFFFFFFFFFFFFFFL` documentadas; alternativa `java.util.Random` é estável pela especificação, mas SplitMix64 evita dúvida entre versões de JDK). A escolha entra em teste com vetores de referência próprios.
- **Streams nomeadas** derivadas da seed mestra: `streamSeed = hash64(seed, "corsarios:" + streamName)` usando SHA-256 do texto `seed + "|" + streamName` e tomando os primeiros 8 bytes (big-endian). Cada stream tem seu próprio estado, avançando independentemente; a ordem de consumo de uma stream é fixa.
- Streams previstas: `board_init` (iniciativa de tabuleiro, spawn inicial de missões, biomas/mapa se aplicável), `mission_spawn` (tipo e posição de novas missões), `bot` (escolhas com tie-break do bot — F2; usar stream própria para não alterar streams do jogo caso a heurística mude), `presentation` opcional só para efeitos visuais (nunca no core; pode usar outra seed local).
- Streams são (re)criadas ao iniciar a partida a partir de `MatchState.seed` e **não** são persistidas em `MatchState`; o determinismo depende de a sequência de consumo ser reproduzida a partir da seed + comandos (por isso cada consumo deve ocorrer em ponto fixo do fluxo; nunca consumir RNG em consultas/preview).
- **Consultas (preview, threat map, visão, Mesa Aberta) não consomem RNG** e não alteram estado.

## 4. `StateHash` canônico

- Canonicalização: JSON com campos em ordem fixa (definida pelo record/codec, não pela reflexão de campos), mapas ordenados, números normalizados (inteiros como inteiros; decimais com representação canônica — evitar hashear `double` cru quando possível; preferir derivar chaves/valores de config e calcular dano em inteiros).
- `StateHash = SHA-256(canonicalJson(state))` hexadecimal (64 chars).
- Hash exclui caches/transientes e dados de UI; inclui todo o estado que afeta regras (incluindo `Rng` lógico? ver abaixo).
- **RNG no hash:** como o estado dos streams não fica no `MatchState`, o mesmo comando pode gerar resultado diferente se os streams divergirem sem que o hash perceba até um spawn. Mitigação: incluir no estado/ hash um contador de consumo por stream (`Map<String, Long> rngCounters` ou `List<Long>`) ou derivar cada sorteio do par `(seed, stream, counter)` de forma contrafactual (stateless: `value = splitmix64(streamSeed + counter)`); recomendação: **sorteador contrafactual** — cada stream guarda `counter` (no `MatchState` ou derivado) e o valor é função determinística de `(seed, stream, counter)`. Isso torna consultas e replay robustos e o counter entra no hash. (ADR-0012)
- Testes: `StateHash` estável entre JVM/execuções; cenários golden em `scenarios/*.json`; qualquer bug de regra vira `regress_XXXX` com hash esperado.

## 5. Seed e início de partida

- `GameSessionFactory.newMatch(seed, mapId, config)`: `seed` pode ser digitada em modo debug (`DebugConsole`), fixada por linha de comando (`--seed=...`) ou sorteada pelo host (usando `SecureRandom`/hora apenas na escolha da seed inicial, fora do core).
- Seed exibida na tela de debug/Resultado (opcional) para reprodução de bugs.
- `mapId` e `seed` compõem o `MatchState`; revanche gera nova seed.

## 6. Replay

`ReplayLog` (JSON, versionado):

```json
{
  "schemaVersion": "1.0",
  "gddVersion": "1.1",
  "configHash": "<sha256 da config>",
  "mapId": "layout_01",
  "seed": 123456789,
  "frotas": [ ... ],            // opcional (redundante com BUILD_FLEET)
  "comandos": [
    { "seq": 1, "player": 0, "type": "BUILD_FLEET", "payload": { ... } },
    { "seq": 2, "player": 0, "type": "PLACE_SHIP", "payload": { ... } }
  ],
  "finalHash": "<StateHash>",
  "result": "VICTORY_P0"
}
```

- Reprodução: criar `MatchState.initial(seed, mapId)`, aplicar comandos em ordem via `ActionResolver`, opcionalmente com `ReplayInputSource`; comparar `finalHash` com `expectedHash`/`finalHash`.
- Replays são também a base dos testes de cenário e de regressão (não confundir com gravação de vídeo).
- Reprodução deve ser independente de renderer; o modo replay pode ser executado headless (teste) ou com apresentação (re-assistir).

## 7. Portas de entrada (humano, bot, replay, testes)

```
interface InputSource { Optional<Command> poll(); }
```

- `HumanInputSource` (por apresentação): converte gestos em comandos; a apresentação só habilita/realça ações válidas usando consultas puras, mas o `ActionResolver` é a autoridade final (comando inválido → `CommandRejected`).
- `ReplayInputSource`: devolve o próximo comando do `ReplayLog`.
- `ScriptedInputSource` (testes): lista fixa de comandos; roda headless.
- `BotInputSource` (F2): recebe **apenas a observação pública** do jogador bot (`BotObservation`), nunca o `MatchState` completo com estado oculto.

### 7.1 Filtro de visão para o Bot

`VisibilityRules.canSee(state, viewerPlayer, targetShipOrCell)` e `VisibilityRules.visibleShips(state, viewerPlayer)` retornam o que o jogador pode ver: revelação ativa (missão **Posto de Vigia** — vinculada ao navio coletor — ou **Vigia do Farol** — vinculado ao jogador controlador) **ou** navio aliado a ≤3 setores (≤1 se o setor do inimigo é `fog`); revelação ignora distância/neblina e, no caso do Vigia do Farol, expõe todos os inimigos e cada movimento efetivamente executado no tabuleiro (origem → destino), nunca plano futuro. O `BotInputSource` monta uma `BotObservation` contendo apenas:

- seu próprio estado completo;
- inimigos visíveis (posição atual, casco/velame públicos, proa, armas/skills instaladas, status públicos, bônus carregados — a Mesa Aberta expõe isso);
- terreno/missões/farol/tempestade/revelações visíveis;
- histórico de movimentos inimigos executados (origem → destino) apenas quando revelados por Posto de Vigia ou Vigia do Farol.

Nunca incluir inimigos ocultos, seed futura, conteúdo do RNG ou mãos ocultas. Teste de legalidade: bot não pode emitir comando que dependa de informação oculta; cenários `bot_full_layout_01..03` garantem 0 comandos rejeitados e info apenas visível.

## 8. Debug e ferramentas

- `DebugConsole`/overlay (somente build debug/dev): mostra fase, rodada, jogador ativo, `seed`, `mapId`, `StateHash`, PA/status do navio selecionado, contadores de RNG, eventos recentes; permite fixar seed e avançar/forçar transições controladas (respeitando a máquina de estados).
- Log estruturado por partida: `match_started`, `command`, `events`, `state_hash` em pontos-chave; export CSV de métricas (F2) com duração, rodadas, arenas, vencedor, atacante, dano etc.

## 9. Concorrência e determinismo

- `MatchController.resolve(command)` síncrono na thread de UI do renderer (EDT no Java2D; thread de render no GDX). Nenhum comando é processado concorrentemente.
- Cálculos de consulta (Mapa de Ameaça, heurística do bot) podem rodar em worker desde que recebam um **snapshot imutável** do estado e do config; o resultado é descartado se o estado mudou (`stateHash` diferente) antes de aplicar.
- Timers/animações nunca disparam mutação de regra por conta própria; só apresentam eventos já aplicados.

## 10. Critérios de verificação

- [ ] 3 execuções repetidas dos cenários F1/F2 produzem o mesmo `StateHash`.
- [ ] Replay exportado reproduz `finalHash` e resultado.
- [ ] Nenhuma chamada de RNG em consultas/previews (teste que compara hash antes/depois de `preview`, `visibleShips`, `ThreatRules`).
- [ ] Mudar apenas um número de tuning na config reflete no jogo e nos testes sem tocar em código (CA-F2-09).
- [ ] Bot em cenários de teste nunca acessa estado oculto (teste com `BotObservation` sem campos ocultos / revisão de API).
