# Ata de Validação D1–D22 — F1-P9 (Game Designer / Produtor)

**Data:** 31/12/2026  
**Projeto:** Corsários vs Bucaneiros — gate da Fase 1 (vertical slice)  
**Base auditada:** `plugin-corsarios` em `5ca922f` (main), `GDD_v1.2_Completo.md`, `Guia_de_Arte.md` v1.2.1, `DECISOES_TECNICAS.md` §§2, 8.3–8.5 e 9.  
**Participantes:**  
- **Game Designer** — elaboração do parecer formal e validação de D1–D22, layout/blueprints e nomenclatura.  
- **Produtor / Orquestrador** — assinatura e ratificação em `DECISOES_TECNICAS.md` §9 (31/12/2026).  
- **Coordenador Técnico** — solicitante da F1-P9; ciência registrada por esta entrega.

**Status do parecer:** **APROVADO COM AJUSTES DOCUMENTAIS E PENDÊNCIAS DE AMBIENTE.**  
Não há bloqueio de regra ou de produto. As regras D1–D22 estão aprovadas/ratificadas; os ajustes são de redação (D20 e D21, ambos sem impacto na F1) e há uma erratum de GDD (D5) para a próxima revisão do documento. O aceite da Fase 1 permanece condicional às pendências de ambiente registradas pelo Produtor (§9.4).

> **Escopo desta ata:** somente documentação. Nenhum código, config, layout, blueprint, GDD ou Guia foi alterado nesta tarefa.

---

## 1. Resumo executivo

1. **D1–D22:** ratificadas pelo Produtor (§9.3). Este parecer **APROVA** D1–D19 e D22 como estão e registra **AJUSTE DE REDAÇÃO** em D20 e D21 (sem mudar a regra e sem impacto na F1). A matriz §8.3 está coerente com o GDD v1.2 §§4–6, I, J e K e com o Guia v1.2.1.
2. **D5 × GDD §5.2/§I.3:** prevalece D5 — `PA_movimento_máximo = mín(PA_Base, máx(0, Velame − Sobrecarga))`; bônus de PA (Náufrago) **não** aumenta o teto de movimento. A redação divergente do GDD fica registrada como **erratum para a próxima revisão do GDD** (§4.1); o GDD não foi reescrito agora.
3. **Reparo de Emergência:** confirmado **1 uso por navio por arena**, redefinido ao entrar em nova arena; “batalha” = arena, nunca 1 uso por partida. Custo 5 pts, PA 2, cura 15 inalterados. O Guia v1.2.1 §7 F2 ainda diz “1 uso por batalha”: correção editorial delegada ao Diretor de Arte (§9.2) e registrada como pendência documental (§4.2), sem alteração de regra.
4. **Farol do Arquipélago:** confirmado no MVP como **módulo opcional/desligável**, com `lighthouse.enabled = true` por padrão nos 3 layouts, conforme Produtor §9.1 e recomendação do GDD §J.8. Na F1 permanece como dado/config reservado (D19).
5. **Layout/blueprints/nomes:** `layout_01` (9×9, 10 blueprints 12×12, centro `(4,4)` 0-indexado com `bp_lighthouse` navegável), os 3 blueprints de teste e os nomes canônicos (**Posto de Vigia / Farol do Arquipélago / Vigia do Farol**) foram validados. Evidências na §3 e §5.
6. **Pendências:** erratum do GDD §5.2/§I.3; correção editorial do Guia §7 F2; ajuste de redação de D20/D21 na matriz `DECISOES_TECNICAS.md` §2 para a F2; pendências de ambiente da F1 (CA-F1-10, F1-S6, GDX como dívida F2) já registradas pelo Produtor §9.4.

---

## 2. Parecer formal por decisão (D1–D22)

Legenda: **APROVADA** = regra e redação vigentes aceitas; **AJUSTAR** = regra aceita, com ajuste de redação indicado, sem impacto na F1.

| D | Tema | Parecer | Texto / condição do parecer |
| :-: | :--- | :--- | :--- |
| D1 | Ângulo em 8 direções | **APROVADA** | Confere com GDD §5.4: frontal ×1,0, lateral ×1,25, popa ×1,5; Morteiro sempre FRONTAL ×1,0. Enseada (F2) só multiplica o dano, não altera o arco. |
| D2 | Linha de visão | **APROVADA** | Supercover com bloqueio por qualquer célula atravessada e empate em quina = bloqueado é operacionalização compatível com GDD §5.7. F1 só ilha; F2: fumaça bloqueia somente o Canhão Longo. |
| D3 | Alcance | **APROVADA** | Chebyshev; Neblina Densa limita qualquer arma a 4 células (hook `fogDense`); sem PA/alcance não atira. Confere com GDD §4.2, §5.3 e §I.2. |
| D4 | Giro na arena | **APROVADA** | 90° grátis por ativação antes do primeiro giro pago; cada 90° adicional custa 1 PA do total; proa em 8 direções. Confere com GDD §5.2. |
| D5 | PA e Náufrago | **APROVADA** | D5 prevalece: `PA_turno = PA_Base + bônus` e `PA_movimento_máx = min(PA_Base, máx(0, Velame − Sobrecarga))`; o bônus de PA do Náufrago não aumenta o teto de movimento. Registrar **erratum** no GDD §5.2/§I.3 (§4.1) para a próxima revisão; sem impacto na F1 (`apBonus=0`, `overload=0`). |
| D6 | Movimento no tabuleiro (vento/recife) | **APROVADA** | Fórmula do orçamento e regras de vento/recife conferem com GDD §4.1/§4.2. Esclarecer na F2: entrar em recife custa **2 de Movimento totais no passo de entrada** (não 1+2) e causa −1 Velame; vento +1 só se houver ≥1 passo no sentido do vento; Velame 0 = não move. |
| D7 | Visão tática e revelações | **APROVADA** | Inimigo visível se houver revelação ativa (Posto de Vigia ou Vigia do Farol) **ou** navio aliado a ≤3 setores; setor `fog` → ≤1. Revelação ativa ignora distância/neblina e revela posição e movimentos executados; fontes em união e contadores independentes. Confere com GDD §4.2 e §J.3–J.4. |
| D8 | Missões | **APROVADA** | 2 iniciais, máx. 3, +1/rodada; setor navegável, livre, fora da Tempestade, a ≥3 setores de qualquer navio e ≠ setor do Farol; coleta ao terminar ativação; bônus por navio, máx. 1/tipo, novo substitui; combate consumido no fim da próxima arena; Posto de Vigia por 2 rodadas completas a partir da rodada seguinte, não consumido em arena. Confere com GDD §4.3/§J.2. Migrar a constante `MIN_SPAWN_DISTANCE_FROM_SHIPS=3` para config na F2-S1 é sugestão aceita, não bloqueante. |
| D9 | Fim de ativação na Tempestade | **APROVADA** | 10 de dano ao Casco ao terminar ativação em setor de Tempestade, ignorando Armadura, Defesa e Brace; afundamento conta para a derrota. Confere com GDD §4.5. |
| D10 | Tempestade (anéis) | **APROVADA** | Anel = `min(x, y, 8−y, 8−x)`; rodada `r ≥ 8` → anéis `≤ r−8` (r8 externo; r12 todo o mapa). Confere com GDD §4.5. |
| D11 | Engajamento | **APROVADA** | Declaração a ≤1 setor ao fim do movimento; participantes a ≤2 setores do atacante, ambos os lados; contato = setor do atacante → `sectorBlueprint`; defensor escolhe borda, 3 fileiras, defensor posiciona primeiro alternando, atacante age primeiro. Confere com GDD §4.4/§5.1. `PlacementController`/captura são entrega de UI F1-S6, não pendência de regra. |
| D12 | Retorno da arena | **APROVADA** | Sobreviventes voltam aos setores de origem com Casco/Velame atuais; bônus de combate consumidos; Brace/Evasão/Sobrecarga resetam ao sair; afundados removidos; Reparo segue D22. Confere com GDD §5.6/§K. |
| D13 | Fogo de piche | **APROVADA** | Operacionalização [PROPOSTA GD] compatível com GDD §H.3: poça em célula livre a ≤3, máx. 1 ativa/navio (sugestão do GD sujeita a tuning); acende quando o Morteiro inclui a célula ou adjacente na área 3×3; área acesa 3×3 por 2 rodadas; início do turno de cada jogador, 8 de dano ao Casco (aliados inclusive), 1×/rodada/navio; Armadura não se aplica, Defesa/Brace sim. |
| D14 | Cortina de Fumaça | **APROVADA** | Nuvem 3×3 a ≤4 células (pode sobrepor unidade), 2 turnos completos; bloqueia LoS somente do Canhão Longo. Confere com GDD §5.5/§5.7. |
| D15 | Empurrão da Caronada | **APROVADA** | Alvo move 1 célula diretamente para longe do atirador se o destino estiver dentro do tabuleiro, fora de ilha e **livre de navio vivo (aliado ou inimigo)**; bloqueado = não move. “Livre” inclui ausência de navio vivo conforme parecer do GD à F1-S4. |
| D16 | Alvo do Morteiro | **APROVADA** | Célula-alvo a ≤8 (4 em Neblina Densa), 3×3 recortada pelas bordas; atinge todos os navios vivos na área, inclusive aliados e o próprio atirador se estiver na área; pode mirar célula vazia; ignora LoS, ângulo (FRONTAL ×1,0) e Armadura. **Não ignora Enseada (×0,75 por alcance Longo), Defesa nem Brace** na regra completa (F2); na F1 sem Enseada está correto. Confere com GDD §5.3/§5.4/§I.2. |
| D17 | LoS das armas | **APROVADA** | Canhão Longo bloqueado por ilha e fumaça; Canhão Leve, Caronada e Tiro de Corrente só por ilha; Morteiro ignora LoS. Confere com GDD §5.7/§I.2. |
| D18 | Uso por ativação | **APROVADA** | Cada arma instalada 1×/turno; skills ativas pagam PA e respeitam limites (Evasão 1/turno, +3 Defesa até o início do próximo turno do dono; Reparo 1/arena em D22); PA não estoca; sobra vira Brace. Confere com GDD §5.2/§5.5. |
| D19 | Farol do Arquipélago / Vigia do Farol | **APROVADA** | 1 Farol por mapa no centro fixo `(4,4)` 0-indexado = `(5,5)` 1-indexado; navegável, sem custo extra, sem bloquear LoS, sem dano próprio; não é missão, não ocupa vaga, não é coletado/descartado, não recebe spawn; verificação no início da rodada após spawn e Tempestade, antes do turno; só o único lado com ≥1 navio vivo controla, ambos/nenhum → ninguém; efeito até o início da próxima rodada, revela posição e movimentos executados, ignorando distância/neblina; Tempestade no setor → ninguém recebe; módulo opcional/desligável com `lighthouse.enabled=true` por padrão (Produtor §9.1). F1: dado/config reservado (`lighthouseSector`/`bp_lighthouse`); F2: regra/HUD/arte. Nomes canônicos confirmados (§9.3). |
| D20 | Prévia de Engajamento (F3) | **AJUSTAR (redação; regra aprovada)** | Regra e comportamento aprovados: no Tabuleiro, ao final do movimento/elegibilidade, `EngagementRules.preview` usa a mesma regra de `participants` (raio ≤2, ambos os lados, Chebyshev, inclui atacante); destaca todos os navios **visíveis** elegíveis, contador por lado, setor de contato, indicador de distância (0/1/2) por candidato; em Neblina Densa não revela nem conta ocultos e exibe o aviso; revelados por Posto de Vigia/Vigia do Farol entram na contagem. **Ajuste de redação:** substituir “Confirmar → participantes reais = prévia para os visíveis” por “Confirmar → a prévia destaca/conta apenas os participantes visíveis; os participantes reais podem incluir inimigos ocultos em Neblina Densa, que a prévia não revela (o aviso permanece)”. Sem impacto na F1 (`hiddenWarning=false`). |
| D21 | Mapa de Ameaça (camada F1 do §I) e Mesa Aberta (camada F2 do §I) | **AJUSTAR (redação; regra aprovada)** | Regra aprovada conforme GDD §I.2/I.3: Mapa de Ameaça só na Arena, desligado por padrão, `V`/botão, preferência persistente; usa só informação pública e inimigos visíveis que ainda não ativaram; `PA_disponivel = PA_Base + bônus pendente` (Sobrecarga não reduz PA de tiro); cada arma individual com `apCost ≤ PA_disponivel`; alcance efetivo `min(alcance, 4)` em Neblina Densa; Chebyshev; tiro direto com a mesma LoS real (ilha bloqueia; fumaça só bloqueia Canhão Longo); Morteiro cobre união 3×3 sem LoS; fogo ativo 3×3 e contorno de poças apagadas; sem previsão de movimento/rota, dano ou alvo da IA; filtro por inimigo/“Todos”; estado vazio “nenhuma ameaça pendente nesta rodada”; camada acima do terreno e abaixo dos navios; violeta `#C879E8`, padrões e legenda; recua sob a prévia da ação. Mesa Aberta com os campos do §I.3; no Tabuleiro só navio visível pela visão do jogador do turno; na Arena todos; não modal, não bloqueia ação; ambos somente leitura, sem comando/evento; cada componente e o pacote desligáveis. **Ajuste de redação:** retirar “por demanda para o aliado selecionado” e usar “por demanda, exibindo a união das ameaças dos inimigos visíveis que ainda não ativaram, com filtro por inimigo (clicar/passar o mouse em um navio inimigo isola a ameaça dele); a seleção de aliado na UI, se existir, não restringe o conjunto de inimigos considerados”. “F1/F2” em D21 são as camadas do §I, não as fases do plano. Mapa de Ameaça é F2 (não implementado na F1); Mesa Aberta F1 é subconjunto de apresentação. |
| D22 | Reparo de Emergência 1/arena | **APROVADA** | Custo 5 pts, 2 PA, cura 15 sem exceder o máximo; somente em arena; **1 uso por navio por arena**, redefinido ao entrar em nova arena (inclusive nova abertura da mesma arena); não acumula; não recupera por rodadas no tabuleiro, Posto de Vigia ou Farol; afundado não retorna; Mesa Aberta mostra “0/1 ou 1/1 nesta arena”. Confirmado pelo Produtor §9.2; texto “por batalha” do GDD §5.5 equivale a arena. Guia §7 F2 pendente de correção editorial (§4.2). |

**Resultado da matriz:** 20 decisões **APROVADAS** e 2 **AJUSTAR apenas na redação** (D20 e D21), com regra aprovada e sem bloqueio para a F1. O Produtor ratificou D1–D22 em §9.3; o ajuste de D20/D21 deve ser incorporado à matriz `DECISOES_TECNICAS.md` §2 antes da implementação das camadas correspondentes na F2.

---

## 3. Respostas aos itens 2–5 da solicitação F1-P9

### 3.1 Item 2 — Divergência D5 × GDD §5.2/§I.3 (redação definitiva para a F2)

**Decisão:** prevalece **D5** (ratificada pelo Produtor §9.3). Redação definitiva para a F2:

```
PA_turno = PA_Base + bônus_de_PA
PA_movimento_máximo = mín(PA_Base, máx(0, Velame_atual − Sobrecarga))
```

**Regra:** o bônus de PA de missão (Náufrago, +1 PA no primeiro turno da arena do navio) aumenta o `PA_turno` disponível para tiro/habilidades, mas **não aumenta** o teto de movimento (`PA_movimento_máximo`). A Sobrecarga reduz o teto de movimento em 2 e não acumula. Nenhum outro bônus de PA altera o teto de movimento na v1.2; qualquer efeito futuro que altere o teto deverá dizê-lo explicitamente.

**Erratum registrado para a próxima revisão do GDD (não aplicar agora):**
- **GDD §5.2:** onde se lê `PA_movimento_máximo = mín(PA_turno, máx(0, Velame_atual − Sobrecarga))`, ler-se-á `PA_movimento_máximo = mín(PA_Base, máx(0, Velame_atual − Sobrecarga))`, mantendo `PA_turno = PA_Base + bônus de PA` e a observação de que o bônus de PA não aumenta o teto de movimento.
- **GDD §I.3 (tabela, bloco PA):** onde se lê `PA_movimento_máx = mín(PA_turno, máx(0, Velame_atual − Sobrecarga))`, ler-se-á `PA_movimento_máx = mín(PA_Base, máx(0, Velame_atual − Sobrecarga))`.

**Impacto na F1:** nenhum — na F1 `apBonus = 0` e `overload = 0`, as duas fórmulas coincidem. O GDD v1.2 não foi alterado nesta ata; a erratum fica registrada para a próxima revisão.

### 3.2 Item 3 — Divergência Guia v1.2.1 §7 F2 × GDD §K/§6/§5.5 e D22

**Confirmado:** **Reparo de Emergência = 1 uso por navio por arena**, redefinido ao entrar em nova arena (inclusive nova abertura da mesma arena); **não** é 1 uso por partida. O termo “batalha” no GDD §5.5 significa **arena** (GDD §K.2, D22 e Produtor §9.2). Custo 5 pts, PA 2 e cura 15 (sem exceder o máximo) permanecem inalterados; uso só em arena; não recupera por rodadas no tabuleiro, Posto de Vigia ou Farol; navio afundado não retorna.

**Guia de Arte v1.2.1 §7 F2 (Mesa Aberta — conteúdo):** o texto “Reparo de Emergência: 1 uso por batalha” deve ser corrigido para “Reparo de Emergência: 1 uso por arena (redefinido ao entrar em nova arena)”. A correção está delegada ao **Diretor de Arte** pelo Produtor §9.2. Até a correção, fica registrada a **exceção editorial**: “batalha” no Guia equivale a “arena”, sem alteração de regra e sem impacto no comportamento implementado. Não alterei o `Guia_de_Arte.md` nesta tarefa.

### 3.3 Item 4 — Confirmações de Reparo e Farol

- **Reparo de Emergência:** confirmado **1 uso por navio por arena**, conforme D22/GDD §K/ADR-0011 e Produtor §9.2; ver §3.2.
- **Farol do Arquipélago:** confirmado no **MVP como módulo opcional/desligável** por `lighthouse.enabled`; padrão **`lighthouse.enabled = true`** (habilitado por padrão nos 3 layouts do MVP, com opção de desligar nas Opções/UI; desligado, o setor volta ao terreno normal do layout), conforme Produtor §9.1 e recomendação do GDD §J.8. Na F1 fica apenas como dado/config reservado (`lighthouseSector`/`bp_lighthouse`); `LighthouseRules`, HUD e arte são F2/F3. A configuração `game_config.json` tem `lighthouse.enabled=true`, centro `(4,4)`, `effect="vigia_farol"`, `requiresSoleOccupant=true`, `blockedByStorm=true`, `revealsPositions=true`, `revealsExecutedMoves=true`, `duration="until_next_round_start"`, `isMissionCard=false`, `excludesMissionSpawn=true` — coerente com GDD §J e §9.1.

### 3.4 Item 5 — Layout, blueprints de teste e nomes canônicos

**`layout_01` — aprovado para a F1:**
- Tabuleiro **9×9** (`81` setores): `72 open` + `9 island`; `wind {dx:1, dy:0}`; `sectorBlueprint` com 81 entradas; **10 blueprints** 12×12 (faixa permitida: 8–12), todos referenciados e existentes: `bp_01`–`bp_08`, `bp_rochedos`, `bp_lighthouse`.
- `lighthouseSector` em `{x:4, y:4, blueprint:"bp_lighthouse"}` = centro **(5,5) 1-indexado**. O terreno do setor central é **`open`** (navegável), e `bp_lighthouse` tem **144 células `open`**, sem ilha/recife ou obstáculo.
- Todos os blueprints têm 144 células, apenas `open`/`island`, `fogDense=false` (subconjunto F1). Em cada blueprint, todas as 4 bordas possíveis têm ≥33 células `open` nas 3 fileiras de implantação (mínimo necessário: 5 navios), então a escolha de borda do defensor não deixa uma zona de implantação inviável.
- Missões: `MissionRules` exclui o setor do Farol do sorteio de spawn; testes específicos verdes.

**3 blueprints de teste — aprovados para a F1:**
| Fixture | Células | Terreno | `fogDense` | Faixa de implantação (mín. `open` por borda) |
| :--- | :---: | :--- | :---: | :---: |
| `bp_teste_aberto.json` | 144 | 144 `open` | `false` | 36 |
| `bp_teste_arquipelago.json` | 144 | 134 `open` + 10 `island` | `false` | 33 |
| `bp_teste_corredor.json` | 144 | 133 `open` + 11 `island` | `false` | 33 |

**Nomes canônicos — confirmados:** missão **Posto de Vigia** (`missions.posto_de_vigia.name = "Posto de Vigia"`); marco **Farol do Arquipélago** (`lighthouseSector`, blueprint `bp_lighthouse`, referências “Farol do Arquipélago” no layout/Guia); efeito **Vigia do Farol** (`lighthouse.effect = "vigia_farol"`). `DECISOES_TECNICAS.md` §8.4.4 e Guia v1.2.1 §§7/13 estão alinhados; sem divergência.

---

## 4. Errata e pendências

### 4.1 Erratum do GDD (próxima revisão — não reescrever agora)

| Documento/local | Texto atual (v1.2) | Texto corrigido proposto | Motivo / responsável |
| :--- | :--- | :--- | :--- |
| `GDD_v1.2_Completo.md` §5.2, linha do início da ativação | `PA_movimento_máximo = mín(PA_turno, máx(0, Velame_atual − Sobrecarga))` | `PA_movimento_máximo = mín(PA_Base, máx(0, Velame_atual − Sobrecarga))` | Alinhar a §4.3 (Náufrago não aumenta o teto de movimento) e D5; Produtor §9.3. Responsável: GD, na próxima revisão do GDD. |
| `GDD_v1.2_Completo.md` §I.3, tabela “PA”, coluna Observações | `PA_movimento_máx = mín(PA_turno, máx(0, Velame_atual − Sobrecarga))` | `PA_movimento_máx = mín(PA_Base, máx(0, Velame_atual − Sobrecarga))` | Mesma correção; `PA_disponivel = PA_Base + bônus de PA` permanece válido para tiro/habilidades. Responsável: GD. |

### 4.2 Pendências documentais / editoriais

1. **Guia de Arte v1.2.1 §7 F2:** corrigir “Reparo de Emergência: 1 uso por batalha” → “1 uso por batalha (arena), redefinido ao entrar em nova arena” ou “1 uso por arena”. Delegado ao Diretor de Arte (Produtor §9.2). Até a correção, vale a exceção editorial “batalha = arena”. Não bloqueia F1/F2.
2. **Matriz `DECISOES_TECNICAS.md` §2 (D20/D21):** incorporar os ajustes de redação aprovados na §2 desta ata antes da implementação das camadas correspondentes na F2 (D20 Neblina Densa; D21 filtro por inimigo, não por aliado selecionado). Responsável: Coordenador Técnico/GD. Não bloqueia F1.
3. **D8/F2:** sugestão aceita de migrar `MIN_SPAWN_DISTANCE_FROM_SHIPS = 3` para `game_config.json` na F2-S1; sem impacto na regra atual.
4. **D13/F2:** “máx. 1 poça ativa por navio” é proposta do GD sujeita a tuning/playtest; não é valor da fonte.

### 4.3 Pendências de ambiente e gate da Fase 1 (Produtor §9.4 — não são pendências de GD)

1. **CA-F1-10:** carregar o JAR no host NexusMod real, duas partidas hotseat a 60 fps/1920×1080, log limpo e captura/vídeo não executáveis neste ambiente; evidência deve ser anexada na máquina de desenvolvimento antes do relatório final/tag `v0.1.0`.
2. **F1-S6:** apresentação em validação final pelo Programador2 (Mesa Aberta, Prévia de Engajamento, PlacementController, capturas CA-F1-01/03/04/05/06/08/11/12, integração do debug); gate condicional conforme §9.4.
3. **libGDX desktop:** esqueleto compilando = dívida da Fase 2; não bloqueia o gate da Fase 1.
4. **Playtest de cura (GDD §K.5 item 4):** após a F2 implementar o Reparo, rodar playtest de cura/duração e bola de neve antes de alterar custo, PA ou valor de cura (5/2/15 permanecem congelados até lá).

---

## 5. Evidências de verificação

- **Git:** `plugin-corsarios` HEAD `5ca922f`, `git status --short` vazio no início da auditoria.
- **Validação automatizada do layout/fixtures (script Python, leitura):** `layout_01` com 9×9 = 81 setores, 10 blueprints 12×12, centro `(4,4)` com terreno `open` e `bp_lighthouse` 144×`open`; 3 fixtures com 144 células, `fogDense=false`; faixas de implantação com mínimo 33 células `open` (≥5 navios).
- **Testes direcionados (Maven, exit 0):**
  `mvn -q -pl corsarios-core -Dtest=LayoutLoaderTest,ConfigValidatorTest,MissionRulesTest test`
  `mvn -q -pl corsarios-testing -am -Dtest=TestBlueprintsFixtureTest -Dsurefire.failIfNoSpecifiedTests=false test`
- **Conferência de config (leitura):** `game_config.json` `gddVersion = 1.2`; navios (custos 12/18/26/34, PA 6/5/6/4, slots 1/1, 2/1, 2/2, 3/2), armas (custos 4/6/8/10/5; PA 2/2/3/3/2), skills (custos 5/5/5/4/5/6; PA 0/0/2/1/2/2; Reparo 15/1 uso por arena; Evasão +3/1 por turno; Fumaça 3×3/4 alcance/2 turnos/só Canhão Longo) e seção `lighthouse` coerentes com GDD/fonte.
- **Evidência do Produtor (§9.4):** 287 testes verdes, 13 cenários determinísticos, `JarContentTest` verde e JAR do plugin gerado (registro do Produtor; não re-executado por inteiro nesta auditoria).

---

## Anexo A — Transcrição da assinatura do Produtor (`DECISOES_TECNICAS.md` §9)

> **Decisão do Produtor/Orquestrador:** APROVADO com pendências de ambiente registradas (ver 9.4). Assina a ratificação de D1–D22 e responde aos itens 1–5 da solicitação F1-P9 do Coordenador Técnico. Este adendo integra a ata de validação (`ATA_VALIDACAO_D1_D22.md`) e prevalece em caso de divergência de redação.
>
> **9.1 Farol do Arquipélago no MVP (item 1)**
> - **Aprovado:** entra no MVP como **módulo opcional/desligável** por `lighthouse.enabled`.
> - **Padrão da flag:** `lighthouse.enabled = true` (habilitado por padrão) nos 3 layouts do MVP, com opção de desligar nas Opções/UI; desligado, o setor volta ao terreno normal do layout.
> - Regra D19 confirmada: centro fixo (5,5) 1-indexado = (4,4) 0-indexado, não é missão, não recebe spawn, bloqueio por Tempestade, pipeline Tempestade → spawn → encerra Vigia/verifica Farol → revelações → turno.
> - Escopo: na F1 fica só como dado/config reservado (`lighthouseSector`/`bp_lighthouse`); `LighthouseRules`, HUD e arte são F2/F3, conforme plano v2.
>
> **9.2 Reparo de Emergência (item 2)**
> - **Confirmado:** **1 uso por navio por arena**, redefinido ao entrar em nova arena (D22 / GDD §K / ADR-0011). "Batalha" no texto do GDD §5.5 equivale a arena; não é 1 uso por partida.
> - Custo 5 pts, 2 PA, cura 15 sem exceder o máximo; só em arena; não recupera no tabuleiro/Posto de Vigia/Farol; afundado não retorna.
> - **Nota editorial (item 8.4.2):** o texto do Guia de Arte §7 que diz "Reparo de Emergência: 1 uso por batalha" deve ser corrigido para "1 uso por arena" — delegado ao Diretor de Arte; não altera regra.
>
> **9.3 Ratificação de D1–D22 (item 3)**
> - **Ratificadas D1–D22** conforme a matriz §2 e a conferência §8.3 (status F1/F2 por decisão), com as seguintes decisões de redação:
>   - **D5 prevalece sobre a redação de §5.2/§I.3:** `PA_movimento_máximo = min(PA_Base, máx(0, Velame − Sobrecarga))`; bônus de PA (ex.: Náufrago) **não** aumenta o teto de movimento. Redação de §5.2/§I.3 do GDD fica como erratum apontado ao Game Designer para a próxima revisão do GDD; a implementação segue D5 (sem impacto na F1, onde `apBonus=0`/`overload=0`).
>   - Nomes canônicos confirmados: missão **Posto de Vigia** (`posto_de_vigia`), marco **Farol do Arquipélago** (`lighthouseSector`), efeito **Vigia do Farol** (`vigia_farol`).
>   - `layout_01` (9×9, 10 blueprints 12×12, `lighthouseSector` em (4,4) com `bp_lighthouse`) e os 3 blueprints de teste: **validados** para a F1.
>   - As notas técnicas de implementação §4–§7 (auto-deploy, F1-S4, F1-S5, F1-P6) e a confirmação do GD em §5 permanecem **ratificadas**.
>   - Demais decisões (P1–P10, §1) seguem vigentes.
>
> **9.4 Escopo da Fase 1 e pendências de ambiente (item 4)**
> - **Escopo aprovado:** vertical slice F1 em hotseat local (greybox Java2D/Swing), com o loop completo em `corsarios-core`/`corsarios-testing` (287 testes verdes, 13 cenários determinísticos, `JarContentTest` verde, JAR do plugin gerado) e a apresentação F1-S6 em validação final pelo Programador2; `README_DEV.md` e relatório final a cargo do Arquiteto/Programador2.
> - **CA-F1-10 — pendência de ambiente registrada:** carregar o JAR no host NexusMod real, duas partidas hotseat a 60 fps/1920×1080, log limpo e captura/vídeo **não são executáveis neste ambiente**; devem ser executados na máquina de desenvolvimento com o host NexusMod e evidência anexada antes de aprovar o relatório final/tag `v0.1.0`. A evidência local (JarContentTest + JAR + pintura offscreen + 12 PNGs em `evidencias/`) é aceita como provisória.
> - **libGDX desktop:** apenas esqueleto compilando = **dívida da Fase 2**; não bloqueia o gate da Fase 1.
> - **Aprovado o aceite condicional da Fase 1:** o gate fica fechado quando cumprirem-se F1-S6 revalidada/commitada, build completo limpo, capturas de UI pendentes, relatório de aceite final e tag `v0.1.0`; os itens de natureza documental/formal desta F1-P9 (este adendo, ata do GD, correção editorial do Guia) estão atendidos com este registro.
>
> **9.5 Resposta ao Coordenador Técnico (item 5)**
> - **Status:** aprovado com pendências de ambiente (CA-F1-10 e GDX/F2), sem bloqueio de regra ou de produto.
> - As pendências devem entrar no relatório final como itens em aberto com responsável (máquina de dev / Arquiteto / Programador2) e não impedem o avanço do planejamento da Fase 2.
>
> **Assinatura:** Produtor / Orquestrador — 31/12/2026

---

## 6. Encerramento

- **Parecer do Game Designer:** **APROVADO COM AJUSTES DOCUMENTAIS E PENDÊNCIAS DE AMBIENTE.** Todas as regras D1–D22 estão aprovadas/ratificadas; os ajustes de D20/D21 são de redação e podem ser incorporados à matriz antes da F2. A erratum do GDD §5.2/§I.3 está registrada para a próxima revisão do GDD, sem reescrita nesta entrega. A correção editorial do Guia §7 F2 segue delegada ao Diretor de Arte.
- **Assinatura do Produtor/Orquestrador:** registrada em `DECISOES_TECNICAS.md` §9 e transcrita no Anexo A desta ata (31/12/2026).
- **Ciência do Coordenador Técnico:** solicitada por mensagem de entrega desta F1-P9.

**Game Designer — 31/12/2026**
