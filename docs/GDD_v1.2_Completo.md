# [GDD v1.2] Corsários vs Bucaneiros — Game Design Document Completo

**Versão:** 1.2 (documento completo; incorpora as Ideias 3 e 5 aprovadas pelo usuário)  
**Base preservada:** `GDD_v1.1_Completo.md` — o conteúdo da v1.1 foi mantido; esta versão acrescenta o Pacote Leitura Tática (§I), o Farol do Arquipélago (§J), a decisão de consistência do Reparo de Emergência (§K) e o histórico de mudanças (§L), com ajustes pontuais nas seções afetadas.  
**Fonte vinculante:** `BRIEFING_FONTE.md` (texto do usuário).  
**Uso:** documento de produção completo (Game Design, Arte, Engenharia, QA e Produtor).

> **Legenda de origem**
> - **[FONTE]** Dado do briefing do usuário: custos, PA, slots, papéis, nomes, comportamentos e temas abaixo são mantidos sem alteração.
> - **[PROPOSTA GD]** Operacionalização, número, texto ou conteúdo criado pelo Game Designer para tornar o jogo executável; depende de validação do Produtor e de playtest. Nada aqui deve ser atribuído ao usuário como decisão tomada.
> - **v1.0** = regras já publicadas no Core Loop; **v1.1** = acréscimos e decisões recomendadas daquela versão; **v1.2** = Ideias 3 e 5 aprovadas pelo usuário + detalhamento e decisões recomendadas do GD.
> - **[APROVADO PELO USUÁRIO]** Ideia do relatório de pesquisa aprovada pelo usuário para incorporação ao GDD; sua operacionalização continua sendo [PROPOSTA GD] sujeita a tuning/validação.

**Convenções:** tabuleiro em **setores** (9×9, proposta); arena em **células** (12×12, proposta); adjacência em 8 direções; `distância = máx(|Δx|, |Δy|)`; arredondamentos para baixo (`piso`).

**Sumário:** [A. Visão Geral](#a-visão-geral) · [B. Premissa de História e Tom](#b-premissa-de-história-e-tom) · [1. Fantasia Central](#1-fantasia-central-do-jogador) · [2. Core Loop](#2-o-core-loop) · [3. Montagem da Frota](#3-montagem-da-frota) · [4. Tabuleiro](#4-tabuleiro--ciclo-de-oportunidade) · [5. Arena](#5-arena--ciclo-de-decisão) · [6. Progressão na Partida](#6-sistema-de-progressão-dentro-da-partida) · [C. Controles e Interface](#c-controles-e-interface-pc--proposta-gd) · [D. Modos e Conteúdo](#d-modos-de-jogo-e-estrutura-de-conteúdo--proposta-gd) · [E. Progressão Fora da Partida](#e-progressão-fora-da-partida--proposta-gd) · [F. Glossário](#f-glossário) · [G. Checklist e Métricas](#g-checklist-de-tuning-playtest-e-métricas-de-sucesso--proposta-gd) · [H. Decisões e Lacunas](#h-decisões-recomendadas-sobre-as-lacunas-da-v10) · [I. Leitura Tática](#i-pacote-leitura-tática--f1-f2-e-f3) · [J. Farol do Arquipélago](#j-farol-do-arquipélago--ponto-de-controle) · [K. Reparo de Emergência](#k-reparo-de-emergência--consistência-recomendada) · [L. Histórico v1.1 → v1.2](#l-histórico-de-mudanças-v11--v12) · [Apêndice v1.0](#apêndice--notas-de-produção-da-v10-preservadas)

---

## A. Visão Geral

### A.1 Ficha do projeto

| Campo | Definição |
| :--- | :--- |
| **Título** | Corsários vs Bucaneiros [FONTE] |
| **Gênero** | Estratégia tática em turnos: tabuleiro isométrico + arena naval [FONTE] |
| **Jogadores** | 1v1; até 5 embarcações por jogador [FONTE] |
| **Objetivo** | Derrotar todas as embarcações da frota inimiga [FONTE] |
| **Estrutura** | 100 pontos fixos, 1–5 navios, sem evolução; tabuleiro estratégico → arena tática → retorno [FONTE] |
| **Referências** | *XCOM Online* e *Divinity: Original Sin 2* [FONTE] |
| **Público-alvo** | Jovens adultos e adultos, fãs de estratégia tática por turnos e duelos competitivos casuais, que buscam partidas curtas com decisões legíveis [PROPOSTA GD] |
| **Plataforma sugerida** | PC primeiro (mouse + teclado; janela 16:9/16:10); online 1v1 no pós-MVP; sem mobile/console no MVP [PROPOSTA GD] |
| **Duração-alvo** | 20–35 minutos por partida completa, incluindo a montagem da frota [PROPOSTA GD] |
| **Tom** | Aventura pirata e tropical, competitiva e leve, sem violência gráfica [PROPOSTA GD] |

**High concept [PROPOSTA GD]:** um duelo tático de frotas em que 100 pontos definem a identidade da sua força, o arquipélago decide onde a briga acontece e cada PA gasto na arena transforma terreno e ângulo em vantagem imediata.

### A.2 O que cada referência empresta [PROPOSTA GD]

| Referência [FONTE] | O que o projeto adota | O que não copiar |
| :--- | :--- | :--- |
| **XCOM Online** | Montagem de esquadra sob **orçamento fixo** (100 pts), escolha de classes/papéis com trade-offs claros, valor da cobertura e leitura de linha de visão. | Campanha com evolução de soldados, permadeath narrativa, economia de base e gestão burocrática. |
| **Divinity: Original Sin 2** | Combate tático por **PA**, turnos claros, terreno que importa, **combos** (piche + fogo, fumaça), posicionamento e ângulo de ataque. | Magia, inventário extenso, diálogos ramificados, crafting e combate em tempo real. |

### A.3 Pilares de design [PROPOSTA GD, derivados da fonte]

1. **Orçamento é destino:** 100 pontos, 1–5 navios, sem upgrade; toda vantagem vem da composição e da decisão do jogador.
2. **Dois tabuleiros, uma campanha:** o tabuleiro cria contexto (posição, terreno, missões) que a arena herda e cobra.
3. **Agir ou se proteger:** o PA finito divide movimento, tiro/habilidade e Postura Defensiva; não existe turno sem escolha.
4. **Vantagem temporária, perda permanente:** missões dão bônus que expiram; casco, velame e navios afundados não voltam durante a partida.
5. **Tática legível:** alcance, linha de visão, ângulo, terreno e estados têm regras curtas e feedback previsível; o jogador entende por que venceu ou perdeu.

### A.4 Fantasia central

**"Sou o almirante que venceu com o que escolheu levar — e com a posição que conquistou."** O detalhamento está na §1; em resumo, o jogador sente que sua frota é autoral, que o mar é um tabuleiro de oportunidades e que cada batalha é uma aposta calculada.

### A.5 Escopo aprovado na v1.2

- **Pacote Leitura Tática (Ideia 3 — F1 Mapa de Ameaça, F2 Mesa Aberta, F3 Prévia de Engajamento):** aprovado pelo usuário; é melhoria de interface/leitura tática, sem regra nova de combate; entra no MVP como camada opcional/desligável (§I).
- **Farol do Arquipélago (Ideia 5):** aprovado pelo usuário; marco fixo do tabuleiro, com o efeito temporário **Vigia do Farol**; classificado como **MVP opcional / pós-MVP** e detalhado em §J.
- **Demais 24 ideias do relatório de pesquisa:** não foram aprovadas; não fazem parte do escopo nem deste GDD. Permanecem, no máximo, como backlog pós-MVP já existente, sem status de regra.

---

## B. Premissa de História e Tom [PROPOSTA GD]

### B.1 Premissa curta

Em um arquipélago tropical da Era da Navegação (séculos XVII–XVIII), **Corsários** e **Bucaneiros** disputam o controle das rotas de navegação. Um almirante corsário recebe uma carta de corso e um almirante bucaneiro reúne uma irmandade livre: cada um tem exatamente **100 pontos** para armar de 1 a 5 navios e enfrentar a frota rival em igualdade de condições. Quem afundar a frota inimiga controla a travessia.

Não há campanha épica nem dilema moral: a história é o pano de fundo do duelo. Cada partida é um confronto fechado, com montagem, aproximação, combate e um vencedor — e a próxima partida recomeça do zero.

### B.2 Identidade das duas facções

| Facção | Quem são | Código de tom (alinhado ao Guia de Arte) |
| :--- | :--- | :--- |
| **Corsários** | Marinheiros disciplinados a serviço de uma carta de corso/Estado; agem por dever, patente e legitimidade. | Bandeira de Estado, latão limpo, velas íntegras, marcialidade e hierarquia visíveis. |
| **Bucaneiros** | Fora-da-lei do mar; vivem do saque e da liberdade de rota; agem por ousadia e oportunismo. | Velas remendadas, ferro oxidado, piche, madeira desgastada e ousadia. |

As facções são **cosméticas e narrativas**: não há diferença de regras, atributos, custos ou acesso a itens entre elas [PROPOSTA GD]. Ambas usam os mesmos 4 cascos, 5 armas e 6 equipamentos/habilidades; isso garante justiça competitiva e dobra a leitura de mundo sem dobrar o custo de arte.

### B.3 Tom e escopo narrativo

Aventura pirata e tropical: sol dourado, espuma, pólvora, madeira e rivalidade esportiva entre dois códigos de mar. O humor é de taverna e orgulho de capitão; não há sangue explícito, crueldade gratuita, magia ou fantasia sobrenatural. A narrativa aparece em textos curtos de menu, nomes de facção e apresentação de partida — nunca em cutscenes longas ou campanha obrigatória no MVP.

---

## 1. Fantasia Central do Jogador

**"Sou o almirante que venceu com o que escolheu levar — e com a posição que conquistou."**

O jogador sente que:
- **Sua frota é autoral:** cada um dos 100 pontos abre mão de algo; não existe upgrade no meio da partida.
- **O mar é um tabuleiro de oportunidades:** vento, enseadas, neblina, recifes e missões mudam onde e quando vale brigar.
- **A batalha é uma aposta calculada:** cada PA gasto em mover, atirar ou guardar em Postura Defensiva é uma escolha; ângulo e terreno valem mais que o navio mais caro.

**Regra de ouro do loop:** *toda vantagem é temporária; toda perda é permanente.*

---

## 2. O Core Loop

```
MONTAR ──▶ NAVEGAR & DISPUTAR ──▶ ENGAJAR ──▶ COLHER
                 ▲                                  │
                 └──── ainda há frotas em jogo ─────┘
```

- **MONTAR:** cada jogador gasta 100 pontos em 1–5 navios (casco + armas + equipamentos/habilidades).
- **NAVEGAR & DISPUTAR:** no tabuleiro isométrico, mover a frota, coletar missões secundárias e escolher onde encostar no inimigo.
- **ENGAJAR:** quando um navio declara engajamento, abre-se imediatamente a arena isométrica, que herda bioma e obstáculos do ponto de contato.
- **COLHER:** a arena termina; navios afundados somem para sempre, casco e velame danificados persistem, bônus de combate usados são consumidos. Sobreviventes voltam ao tabuleiro.
- **FIM:** vence quem primeiro reduzir a frota inimiga a 0 navios. Se as duas frotas chegarem a 0 simultaneamente (mesmo evento), empate.

### 2.1 Os três ciclos aninhados

| Escala | Ciclo | Pergunta que o jogador responde |
| :--- | :--- | :--- |
| **Partida** | Montar → Navegar → Engajar → Colher → repetir | "Que frota de 100 pts eu levo e quais lutas eu aceito?" |
| **Engajamento** | Aproximar → escolher o setor/borda → arena → retorno | "Vale brigar agora, aqui, com estes navios?" |
| **Turno de navio (arena)** | Ler → Mover/Girar → Atirar/Habilidade → Guardar PA em Brace → Passar | "Onde eu fico, o que eu atiro e quanto guardo para me defender?" |

### 2.2 Decisões centrais (o que impede o loop de ser trivial)

- **Largura × profundidade:** 5 Escunas baratas agem muito, mas têm casco frágil e poucos slots; um Galeão completo consome mais da metade dos 100 pontos.
- **Caçar bônus × manter coesão:** espalhar navios para coletar missões rende vantagens temporárias, mas o engajamento puxa para a arena todos os navios a até 2 setores do atacante — um navio isolado pode virar combate desigual.
- **Agir × proteger:** o mesmo PA paga movimento, tiro ou habilidade; o que sobra vira Postura Defensiva. Atacar mais significa defender menos.
- **Vantagem temporária × perda permanente:** um bônus de missão dura até o próximo combate daquele navio; casco, velame e navios perdidos não voltam.

### 2.3 Fluxo completo da partida (v1.1)

Esta subseção consolida o fluxo de ponta a ponta usando as regras da v1.0; não cria recompensas persistentes.

1. **Montagem (100 pts):** cada jogador escolhe 1–5 navios e distribui o orçamento entre casco, armas, equipamentos e habilidades. A frota só é válida se `Custo_total ≤ 100` (§3).
2. **Preparação do tabuleiro:** inicia-se o tabuleiro 9×9 com 2 missões ativas; sorteia-se a iniciativa de tabuleiro; começa a rodada 1.
3. **Rodada no tabuleiro:** jogadores alternam turnos completos. Em seu turno, cada navio é ativado uma vez, na ordem escolhida: move até o limite de Movimento, pode coletar a missão do setor em que terminar e pode declarar engajamento se houver inimigo a ≤ 1 setor.
4. **Engajamento → arena:** ao declarar, todas as embarcações de ambos os lados a ≤ 2 setores do atacante entram na arena (bioma e obstáculos herdados do ponto de contato; o defensor escolhe a borda e implanta primeiro; o atacante age primeiro). A arena resolve-se imediatamente e depois o turno de tabuleiro continua de onde parou.
5. **Arena:** turnos alternados de jogador; cada navio em arena é ativado uma vez por turno e gasta PA em mover, girar, atirar, usar habilidade ou converter a sobra em Brace. A arena termina quando um dos lados fica com 0 navios em arena.
6. **Colheita e retorno:** afundados saem em definitivo; sobreviventes voltam aos seus setores mantendo Casco e Velame atuais; bônus de combate usados são consumidos; PA, Brace, Evasão e Sobrecarga resetam/expuram conforme §6; o uso de Reparo de Emergência é redefinido ao entrar em uma nova arena (§6, §K).
7. **Próxima rodada:** se ambas as frotas ainda têm navios, o tabuleiro continua; a partir da rodada 8 a Tempestade fecha o mapa (§4.5).
8. **Fim:** vence quem primeiro reduzir a frota inimiga a 0 navios; derrota é ter a própria frota reduzida a 0; se ambas chegarem a 0 no mesmo evento, empate. A próxima partida recomeça no passo 1, com nova montagem de 100 pts e sem herdar nada [PROPOSTA GD].

**Recompensas imediatas do loop:** as únicas recompensas são os bônus táticos das missões secundárias coletadas no tabuleiro, aplicados ao próximo combate do navio que as coletou (§4.3). Não há ouro, XP, loot ou recompensa persistente entre partidas — o que existe é vantagem temporária dentro da partida e maestria do jogador fora dela.

---

## 3. Montagem da Frota

**Condição de validade:**

```
N navios, 1 ≤ N ≤ 5
Custo_total = Σ (custo_casco + Σ custo_armas + Σ custo_equip/habilidades) ≤ 100
```

- Pontos não gastos são perdidos; não há troco, ouro ou compra durante a partida.
- Cada navio deve ter **pelo menos 1 arma** instalada (proposta) e pode deixar slots vazios (sem reembolso).
- Armas iguais podem ocupar slots diferentes no mesmo navio (ex.: 2× Canhão Leve). Um mesmo equipamento/habilidade não pode ser duplicado no mesmo navio (proposta).
- Armas ocupam slots de **Arma**; equipamentos e habilidades ocupam slots de **Skill**.

| Embarcação | Custo | PA Base | Casco | Velame | Movimento no tabuleiro | Slots (Armas/Skills) |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: |
| **Escuna** | 12 | 6 | 28 | 6 | 4 | 1 / 1 |
| **Caravela** | 18 | 5 | 42 | 6 | 3 | 2 / 1 |
| **Fragata** | 26 | 6 | 58 | 5 | 3 | 2 / 2 |
| **Galeão** | 34 | 4 | 86 | 4 | 2 | 3 / 2 |

*Custo, PA Base e Slots vêm do briefing. Casco, Velame e Movimento-base são **propostas**.*

**Exemplo válido:** 5 Escunas × (12 + Canhão Leve 4 + Manobra de Evasão 4) = **100 pts**.

---

## 4. Tabuleiro — Ciclo de Oportunidade

### 4.1 Rodada e ativação

- Tabuleiro de **9×9 setores** (proposta).
- No início da partida, sorteia-se a iniciativa de tabuleiro. Em cada rodada, os jogadores alternam turnos completos; em seu turno, cada navio é ativado **uma vez**, em qualquer ordem.
- **Ativação de navio no tabuleiro:**
  1. Mover até `Movimento_tabuleiro` setores: `máx(0, mín(Movimento_base + Velas de Corrida + Vento a favor, Velame atual))` (proposta).
  2. Ao final do movimento, se o navio estiver num setor com missão, coleta o bônus.
  3. Ao final do movimento, se houver navio inimigo a ≤ 1 setor, o jogador pode declarar **Engajamento** (detalhes em 4.4).
- Se a arena for aberta durante o turno de um jogador, ela se resolve imediatamente; depois o jogador continua ativando os navios restantes. O turno de tabuleiro do defensor não é pulado.
- Um navio com **Velame 0** não se move (nem no tabuleiro nem na arena), mas ainda pode atirar e usar habilidades.

### 4.2 Terreno e visão

| Elemento | Efeito operacional no loop |
| :--- | :--- |
| **Ilhas / Rochedos** | Intransponíveis. Bloqueiam linha de visão (LoS) e tiros diretos (Canhão Leve, Caronada, Canhão Longo, Tiro de Corrente). Não impedem o Morteiro. |
| **Enseadas** | Navio em enseada sofre **×0,75** de dano de armas de alcance Longo (Canhão Longo e Morteiro), arredondado para baixo. |
| **Recifes / Bancos de Areia** | Entrar no setor custa **2 de Movimento** e causa **1 de dano ao Velame** (proposta). Na arena, entrar custa **2 PA de movimento** e causa 1 de dano ao Velame. |
| **Ventos / Correntes** | No tabuleiro, se o navio mover pelo menos 1 setor no sentido do vento, ganha **+1 setor de Movimento** neste turno (proposta). Não atua na arena. |
| **Neblina Densa** | Visão tática no tabuleiro = **1 setor** (base = 3). Na arena, o alcance máximo de qualquer arma cai para **4 células** (proposta). |

- **Visão tática:** navio inimigo só é exibido se estiver a ≤ **3 setores** de algum navio seu (≤ 1 em Neblina Densa). Fora disso, a posição é oculta.
- **Posto de Vigia** (missão) ignora distância e neblina (ver missões). O **Farol do Arquipélago** é um marco fixo do setor central, não uma missão (ver §J).

### 4.3 Missões secundárias

- **Spawn:** começam 2 missões ativas. No início de cada rodada seguinte, se houver menos de 3 ativas, surge **1 nova** missão sorteada uniformemente entre os tipos, num setor navegável, livre, fora da Tempestade e a ≥ 3 setores de qualquer navio (proposta).
- **Coleta:** o primeiro navio que **terminar sua ativação** no setor da missão a coleta; a missão sai do mapa e o bônus fica vinculado àquele navio.
- **Acúmulo:** cada navio carrega no máximo **1 bônus de cada tipo**; um novo bônus do mesmo tipo substitui o anterior. Bônus de combate (Náufrago, Pólvora, Blindagem) são consumidos ao fim da próxima arena em que o navio participar, mesmo que não tenham sido usados.

| Missão | Tipo | Bônus operacional (proposta) |
| :--- | :--- | :--- |
| **Resgate de Náufrago (Sinalizador)** | Combate | **+1 PA** no primeiro turno da próxima arena em que o navio participar (não aumenta o limite de movimento). |
| **Caixa de Suprimentos de Pólvora** | Combate | **+25%** no dano-base das armas durante toda a próxima arena do navio (`Fator_bônus = 1,25`). |
| **Restos de Blindagem Flutuantes** | Combate | **+4 de Defesa** durante toda a próxima arena do navio. |
| **Posto de Vigia** | Informação | Revela a posição de todas as embarcações inimigas e seus movimentos por **2 rodadas completas** a partir da rodada seguinte à coleta. Não é consumido em arena. |

> **v1.2 — nomes:** a missão passa a se chamar somente **Posto de Vigia**; o marco fixo do mapa é o **Farol do Arquipélago** e seu efeito é **Vigia do Farol** (§J). O Apêndice mantém o texto histórico da v1.0. O setor do Farol não é missão, não conta no limite de 2–3 missões e não entra no sorteio de spawn (§J.2).

### 4.4 Engajamento

- Declarado ao final do movimento de um navio ativo que esteja a ≤ 1 setor de ao menos um navio inimigo. O defensor não pode recusar.
- **Participantes da arena:** todas as embarcações de ambos os lados a ≤ **2 setores** do navio que declarou o engajamento (proposta). Navios fora do raio permanecem no tabuleiro.
- O ponto de contato é o setor do navio atacante; a arena herda o bioma e os obstáculos dessa região.

### 4.5 Relógio de fechamento — Tempestade (proposta)

O briefing não fixa um relógio; sem ele, o loop permite fuga indefinida. Regra proposta:

- A partir da **rodada 8**, o anel mais externo do tabuleiro 9×9 vira **Tempestade**. No início de cada rodada seguinte, a Tempestade avança **1 anel** para o centro (na rodada 12 todo o tabuleiro está tomado).
- Navio que **termina a ativação** em setor de Tempestade sofre **10 de dano ao Casco**, ignorando Armadura, Defesa e Brace.
- Missões em setores de Tempestade são descartadas; novas missões não surgem nelas.
- Navios afundados pela Tempestade contam normalmente para a derrota.

---

## 5. Arena — Ciclo de Decisão

### 5.1 Abertura e implantação

- Campo de **12×12 células** (proposta), com o bioma/obstáculos herdados do ponto de contato.
- **Defensor** escolhe em qual borda implanta sua frota; o **atacante** fica com a borda oposta. O defensor posiciona primeiro, depois alternam-se as colocações.
- Cada navio é colocado em uma célula livre entre as **3 fileiras** de sua borda (proposta), com a proa (8 direções) escolhida na implantação.
- **Ordem de turnos:** o atacante age primeiro. Depois, alternam-se turnos completos de jogador; em seu turno, cada navio em arena é ativado uma vez, na ordem escolhida.

### 5.2 Ativação de um navio na arena

No início da ativação: `PA_turno = PA_Base + bônus de PA`; `PA_movimento_máximo = mín(PA_turno, máx(0, Velame_atual − Sobrecarga))`.

Durante a ativação, o navio pode, em qualquer ordem:
- **Mover:** 1 célula adjacente por **1 PA**, gastando no máximo `PA_movimento_máximo` em movimento. O total gasto no turno nunca excede `PA_turno`.
- **Girar:** até 90° grátis no início da ativação; cada 90° adicional custa **1 PA**.
- **Atirar:** usar uma arma instalada, pagando o PA dela. Cada arma instalada pode ser disparada **1× por turno**.
- **Usar habilidade ativa:** pagar o PA indicado, respeitando o limite de uso.
- **Brace:** ao final da ativação, **cada PA não gasto** vira 1 carga de Postura Defensiva. Cada carga reduz **4** o dano do próximo ataque recebido; todas as cargas são consumidas nesse ataque e expiram no início da próxima ativação do navio.

> PA não é estocado entre turnos e não pode ser gasto duas vezes. `PA_movimento_máximo` limita apenas movimento; tiro/habilidade usam o PA total restante.

### 5.3 Armas

Alcance em células (Chebyshev) e dano-base são **propostas**; custo e PA vêm do briefing.

| Arma | Custo | PA/uso | Alcance | Dano-base | Regra |
| :--- | :---: | :---: | :---: | :---: | :--- |
| **Canhão Leve** | 4 | 2 | Médio (5) | 12 | Tiro direto; exige LoS; sofre Armadura. |
| **Caronada** | 6 | 2 | Curto (2) | 22 | Tiro direto; exige LoS; sofre Armadura. Empurra o alvo **1 célula** diretamente para longe do atirador; se a célula estiver bloqueada, não há deslocamento. |
| **Canhão Longo** | 8 | 3 | Longo (8) | 24 | Tiro direto; exige LoS limpa (bloqueada por ilhas/rochedos e Cortina de Fumaça); sofre Armadura. |
| **Morteiro** | 10 | 3 | Longo (8) | 18 | Arco: não exige LoS; ignora cobertura baixa e Armadura. Atinge a célula-alvo e as **8 adjacentes** (3×3), incluindo embarcações aliadas; não recebe fator de ângulo. |
| **Tiro de Corrente** | 5 | 2 | Médio (5) | 6 | Tiro direto; exige LoS; sofre Armadura. Aplica **Sobrecarga**: −2 PA de movimento no próximo turno do alvo. Não acumula; múltiplos acertos apenas renovam a duração. |

### 5.4 Cálculo de dano

```
Fator_ângulo = 1,00  se o atirador está no arco frontal da proa do alvo (±45°)
             = 1,25  se está no arco lateral (±45° a ±135°)
             = 1,50  se está no arco de popa (> ±135°)
             = 1,00  para Morteiro

Fator_bônus   = 1,25 com Pólvora ativa (apenas dano de arma); caso contrário 1,00
Fator_enseada = 0,75 se o alvo está em enseada e a arma é de alcance Longo; caso contrário 1,00

Dano = máx(0, piso(Dano_base × Fator_ângulo × Fator_bônus × Fator_enseada)
              − Armadura − Defesa − (4 × Cargas_de_Brace))
```

- **Armadura** (proposta): `Blindagem Reforçada` = +4, aplicada apenas a tiros diretos e ao Tiro de Corrente; Morteiro ignora.
- **Defesa** (proposta): `Manobra de Evasão` = +3 até o início do próximo turno do navio (1 uso por turno); `Restos de Blindagem` = +4 durante o combate. Reduz cada instância de dano recebida.
- **Brace:** reduz apenas o próximo ataque recebido e é consumido nele.
- Dano é aplicado ao **Casco**. `Casco ≤ 0` afunda o navio imediatamente: ele sai da arena e do tabuleiro em definitivo.
- **Velame** (proposta): só é perdido por recifes/bancos (1 por entrada), tanto no tabuleiro quanto na arena; não há reparo de Velame na v1. `Sobrecarga` é temporária e não altera o Velame permanente.

**Exemplo:** Canhão Longo (24) acertando de través (×1,25) uma Fragata com Blindagem Reforçada (+4) e Manobra de Evasão (+3): `piso(24 × 1,25) = 30 → 30 − 4 − 3 = 23` de dano ao Casco. Se a Fragata tinha 2 cargas de Brace, o dano cai para `23 − 8 = 15`.

### 5.5 Equipamentos e habilidades (efeitos operacionais propostos)

| Item | Custo | PA | Efeito |
| :--- | :---: | :---: | :--- |
| **Blindagem Reforçada** | 5 | Passivo | +4 Armadura contra tiros diretos. |
| **Velas de Corrida** | 5 | Passivo | +1 Movimento no tabuleiro (respeitando o teto do Velame). |
| **Reparo de Emergência** | 5 | 2 | Recupera **15 de Casco** (sem exceder o máximo). Limite: **1 uso por navio por batalha (arena)**, redefinido ao entrar em uma nova arena — ver §K. |
| **Manobra de Evasão** | 4 | 1 | +3 Defesa até o início do próximo turno do navio. Limite: 1 uso por turno. |
| **Cortina de Fumaça** | 5 | 2 | Cria fumaça 3×3 em célula a até 4 células de distância por 2 turnos; bloqueia LoS apenas para o Canhão Longo. |
| **Barris de Piche (Fogo)** | 6 | 2 | Cria uma poça inflamável em célula a até 3 células de distância. *Gatilho de fogo em aberto — ver §7.* |

> **Nota v1.1:** o texto acima foi preservado da v1.0. A lacuna do gatilho de fogo está endereçada como recomendação do GD em §H.3 (proposta: o Morteiro acende a poça; ver também §5.7). A referência “§7” corresponde ao Apêndice desta versão.
>
> **Nota v1.2:** a linha do **Reparo de Emergência** foi ajustada apenas para eliminar a ambiguidade “por batalha × por arena”; custo (5 pts), PA (2) e efeito (15 de Casco) não mudaram. A interpretação recomendada está em §K.

### 5.6 Fim da arena e retorno

- A arena termina assim que um dos lados tiver **0 navios em arena** (todos afundados). Não há retirada/desengajamento na v1 (proposta).
- Sobreviventes voltam ao tabuleiro nos setores onde estavam, mantendo Casco e Velame atuais. Bônus de combate usados são consumidos; cargas de Brace são zeradas; o uso de Reparo de Emergência é redefinido ao entrar em uma nova arena (§K).
- A partida continua no tabuleiro. Vence quem tiver a frota inimiga reduzida a 0 navios; 0 a 0 no mesmo evento é empate.

### 5.7 Cobertura, linha de visão e efeitos de estado — compilação v1.1

Esta subseção reúne regras já fixadas na v1.0 e a decisão recomendada para o fogo de piche (§H.3). Não altera a fórmula da §5.4.

- **Ilhas / rochedos:** bloqueiam linha de visão e todos os tiros diretos; não bloqueiam o Morteiro, que não exige LoS e vai por cima em arco.
- **Cobertura baixa:** o briefing determina que o Morteiro a ignora. Na v1.0 não existe bônus numérico próprio de cobertura: a proteção concreta é bloquear a LoS (Cortina de Fumaça bloqueia apenas o Canhão Longo) e a regra do Morteiro, que não exige LoS, o torna indiferente a cobertura. Ver §H.6.
- **Linha de visão (LoS):** ilhas/rochedos bloqueiam todos os tiros diretos; Cortina de Fumaça bloqueia a LoS apenas do Canhão Longo; Morteiro não exige LoS. Armas diretas exigem LoS contra o alvo; Canhão Longo exige LoS limpa.
- **Sobrecarga (Tiro de Corrente):** −2 de PA de movimento no próximo turno do alvo; não acumula (múltiplos acertos renovam a duração); não altera o Velame permanente.
- **Manobra de Evasão:** +3 Defesa até o início do próximo turno do navio; 1 uso por turno; não persiste entre arenas.
- **Postura Defensiva (Brace):** cada PA não gasto ao final da ativação vira 1 carga; cada carga reduz 4 do próximo dano recebido; todas as cargas são consumidas nesse ataque e expiram no início da próxima ativação do navio.
- **Cortina de Fumaça:** nuvem 3×3 criada em célula a até 4 células; dura 2 turnos completos; bloqueia LoS somente do Canhão Longo; não reduz dano por si só.
- **Fogo de piche (recomendação §H.3):** o Morteiro é a fonte de ignição; a área de fogo 3×3 queima por 2 rodadas; cada embarcação na área sofre 8 de dano ao Casco no início do turno de seu controlador, uma vez por rodada, sem dano ao Velame; Defesa e Brace reduzem o dano ao Casco; Armadura não se aplica (não é tiro direto); aliados também são afetados.

---

## 6. Sistema de Progressão (dentro da partida)

Não há ouro, XP, loja ou evolução de navios: a composição montada com 100 pontos é a mesma do início ao fim (menos os navios afundados). A progressão é **conversão de vantagem tática**:

| Recurso | Persiste entre arenas? | Consumido/resetado quando? |
| :--- | :--- | :--- |
| **Casco** | Sim (só Reparo de Emergência recupera) | Ao chegar a 0, o navio afunda em definitivo. |
| **Velame** | Sim (não há reparo na v1) | Reduz `PA_movimento_máximo` e o teto de Movimento no tabuleiro. |
| **Bônus de combate** | Sim, até o próximo combate do navio | Ao fim da próxima arena em que o navio participar. |
| **Posto de Vigia** | Não é recurso de combate | Expira após 2 rodadas de tabuleiro. |
| **PA, Brace, Evasão, Sobrecarga** | Não | Resetam/expuram nos inícios de ativação/turno indicados. |
| **Reparo de Emergência** | Não (recurso de arena; ver §K) | 1 uso por navio por batalha (arena); o uso é redefinido ao entrar em uma nova arena. |

**Curva de tensão desejada:** rodadas iniciais = exploração e disputa de missões; com a Tempestade, o mapa fecha e os encontros passam a ser forçados; cada arena cobra um preço permanente até restar uma frota.

---

## C. Controles e Interface (PC) — proposta GD

Esta seção define **controle, responsabilidade funcional e fluxo** apenas. Layout visual, paleta, tipografia, ícones, posições e dimensões de tela pertencem ao Guia de Arte.

### C.1 Esquema de controle (mouse + teclado)

| Ação | Controle sugerido |
| :--- | :--- |
| Selecionar navio / item | Clique esquerdo |
| Mover | Selecionar o navio → clicar em setor (tabuleiro) ou célula (arena) de destino válido |
| Rotacionar a proa | `Q` / `E` giram 90°; no início da ativação, até 90° é grátis; cada 90° adicional custa 1 PA (clique nas setas do indicador de proa é alternativa equivalente) |
| Mirar / escolher arma ou habilidade | Clique no cartão da arma/habilidade ou atalhos `1`–`5` (armas) e `6`–`9` (habilidades) |
| Pré-visualizar ação | Passar o mouse sobre destino/alvo após escolher a ação: mostrar alcance, LoS, ângulo, custo em PA e dano estimado |
| Confirmar ação | Clique esquerdo no alvo ou célula válida |
| Cancelar seleção | Clique direito ou `Esc` antes de confirmar |
| Encerrar ativação | `Espaço` ou botão “Encerrar ativação”; o PA restante vira cargas de Brace automaticamente |
| Alternar entre navios do jogador | `Tab` (cicla os navios ainda não ativados) |
| Câmera | `WASD` / setas ou arrastar com botão do meio; roda do mouse = zoom; `Home` recentraliza no navio ativo |
| Pausa / ajuda | `Esc` abre menu de pausa/opções em treino ou contra bot; `F1` mostra ajuda contextual. Em partida online, `Esc` só abre opções locais e não pausa o oponente |

- O jogo é por turnos e **não tem tempo real**: nenhuma ação é confirmada sem clique/tecla explícita; o jogador pode cancelar enquanto a ação não foi confirmada.
- Atalhos devem ter alternativa por mouse; a interface deve informar o motivo quando uma ação for inválida (PA insuficiente, arma já disparada no turno, alvo fora de alcance, LoS bloqueada, uso esgotado).
- Em partidas online, pode-se oferecer um relógio de ativação opcional como formato de sala; ele não faz parte das regras base [PROPOSTA GD].

### C.2 Telas: responsabilidade e fluxo

| Tela | Responsabilidade (o que o jogador resolve aqui) | Saída / fluxo |
| :--- | :--- | :--- |
| **Menu Principal** | Iniciar o modo disponível (Duelo vs Bot; hotseat/online quando existirem), abrir Ajuda/Opções/Créditos e sair. Tela auxiliar de opções: áudio, controles, acessibilidade e tela cheia. | → Montagem da Frota; → Opções; → sair |
| **Montagem da Frota** | Escolher facção, montar 1–5 navios com cascos, armas e habilidades; conferir custo total ≤ 100 pontos, slots, PA Base, Casco/Velame e papéis; validar a frota. | → Tabuleiro, somente com frota válida; ← Menu Principal |
| **Tabuleiro** | Conduzir a camada estratégica: ver frota, rodada, iniciativa, missões ativas e visão; mover navios, coletar missões e declarar engajamento; acompanhar a Tempestade. Exibir a **Prévia de Engajamento** antes de confirmar (§I.4) e o estado do **Farol do Arquipélago** / **Vigia do Farol** (§J). | → Arena, quando houver engajamento; → Resultado, quando a partida terminar |
| **Arena** | Conduzir o combate: implantação (quando aplicável), ativação de cada navio, PA total e de movimento, movimento/rotação, seleção de arma/habilidade e alvo, pré-visualização de alcance/LoS/ângulo/dano, estados e Brace, fim do turno. Oferecer o **Mapa de Ameaça** (§I.2) e a **Mesa Aberta** (§I.3). | → Tabuleiro, com sobreviventes e consequências; → Resultado, quando a partida terminar |
| **Resultado** | Informar vitória, derrota ou empate e o motivo (frota inimiga a 0, própria frota a 0, ambos a 0 no mesmo evento); exibir resumo da partida (navios perdidos, arenas disputadas, dano relevante) e oferecer jogar novamente ou voltar ao menu. | → Montagem da Frota (nova partida, tudo zerado); → Menu Principal |

**Fluxo entre telas:** `Menu Principal → Montagem da Frota → Tabuleiro ⇄ Arena → Resultado → Montagem da Frota (revanche) ou Menu Principal`.

### C.3 Regras de interface (alto nível)

- A tela do Tabuleiro deve deixar visíveis rodada, iniciativa, missões ativas, bônus carregados por navio e proximidade da Tempestade; a tela da Arena deve deixar visíveis PA total, PA de movimento, Casco, Velame, armas/habilidades disponíveis, estados e o alvo em pré-visualização.
- A pré-visualização de dano deve refletir a fórmula da §5.4 (ângulo, bônus, enseada, Armadura, Defesa, Brace) antes da confirmação; o jogador nunca deve descobrir o custo de PA só depois de confirmar.
- A interface não cria regras novas: apenas apresenta as regras da v1.0 e as decisões recomendadas em §H. Quando um número for proposta sujeita a tuning, o texto de ajuda deve ser fácil de atualizar a partir de uma tabela única de valores.

### C.4 Complementos de controles e telas — v1.2 [PROPOSTA GD]

| Recurso | Controle / gatilho (proposta) | Escopo |
| :--- | :--- | :--- |
| **Mapa de Ameaça (F1)** | `V` alterna a camada na Arena; botão equivalente no HUD. Clicar/passar o mouse em um navio inimigo isola a ameaça dele; clicar de novo ou em “todos” mostra a união. | Arena, opcional e desligável; off por padrão (§I.2). |
| **Mesa Aberta (F2)** | Passar o mouse ou clicar em qualquer navio **visível** (aliado ou inimigo) abre o painel compacto; clicar fixa o painel; clicar fora ou fechar recolhe. | Tabuleiro e Arena; em Tabuleiro respeita a visão tática (§I.3). |
| **Prévia de Engajamento (F3)** | Sem tecla nova: aparece automaticamente antes de confirmar o Engajamento, quando o navio ativo termina o movimento a ≤ 1 setor de um inimigo (e também ao pairar sobre um destino de movimento que tornaria o engajamento possível). | Tabuleiro, integrada ao botão “Engajar”; não declara nada sozinha (§I.4). |
| **Farol do Arquipélago (v1.2)** | Sem ação de controle: é passivo. O estado (neutro / controlado por um lado / contestado) e o efeito Vigia do Farol aparecem no HUD do Tabuleiro. | Tabuleiro; MVP opcional (§J). |

- Nenhum desses recursos consome PA, encerra ativação ou altera o tempo de turno; todos podem ser desativados nas Opções (itens individuais ou pacote), com a preferência salva localmente. Em hotseat/online, a preferência é local e não altera as regras da partida nem revela informação oculta.
- A camada visual (cores, ícones, posições exatas, dimensões) é do Diretor de Arte/UI; aqui se definem apenas função, gatilho e dados.

---

## D. Modos de Jogo e Estrutura de Conteúdo — proposta GD

### D.1 Modos

| Modo | Fase | Descrição |
| :--- | :--- | :--- |
| **Duelo 1v1 vs Bot** | **MVP recomendado** | Partida completa contra IA, com as mesmas regras e o mesmo orçamento de 100 pontos; o bot monta frota válida e joga no mesmo tabuleiro/arena. É o caminho mais barato para validar o loop e a clareza das regras. |
| **Duelo 1v1 local (hotseat)** | **MVP opcional de baixo custo** | Dois jogadores no mesmo PC alternando turnos, sem rede. Útil para playtest e para validar o loop; só entra no MVP se o fluxo de turnos já estiver estável. |
| **Tutorial contextual** | **MVP mínimo + pós-MVP** | No MVP: dicas contextuais na primeira partida e um primeiro duelo contra bot com foco em PA/Brace/LoS. Pós-MVP: lições estruturadas (montagem; movimento/PA/LoS/Brace; engajamento, terreno e missões) e a tela “Como Jogar”. |
| **Duelo 1v1 online** | **Pós-MVP prioritário** | Mesmas regras em dois clientes, com convites/partida rápida; só depois de o loop estar validado localmente. É o modo que mais se aproxima da referência XCOM Online. |
| **Campanha curta** | **Pós-MVP** | 5–6 duelos encadeados contra bots, cada um em um mapa diferente, com 100 pontos em todos: sem upgrade de navios. Cada encontro pode introduzir um conceito (missões, recifes, neblina, Tempestade) e render apenas cosméticos/texto narrativo. |
| **Liga / ranqueada** | **Pós-MVP** | Filas 1v1 por temporada com rating e recompensas cosméticas. Nunca concede atributos, cartas de poder ou vantagens de orçamento; a igualdade dos 100 pontos é o teto competitivo. |

### D.2 Conteúdo do MVP

| Categoria | Conteúdo mínimo viável | Origem |
| :--- | :--- | :--- |
| **Embarcações** | 4 cascos: Escuna, Caravela, Fragata e Galeão; duas facções visuais com os mesmos atributos | [FONTE] + Guia de Arte |
| **Armas** | 5: Canhão Leve, Caronada, Canhão Longo, Morteiro, Tiro de Corrente | [FONTE] |
| **Equipamentos/habilidades** | 6: Blindagem Reforçada, Velas de Corrida, Reparo de Emergência, Manobra de Evasão, Barris de Piche, Cortina de Fumaça | [FONTE] |
| **Missões** | 4 tipos: Resgate de Náufrago, Caixa de Pólvora, Restos de Blindagem, Posto de Vigia | [FONTE] (nome da missão ajustado na v1.2; ver §J) |
| **Terreno/clima** | 1 bioma tropical (nome de trabalho: **Arquipélago do Farol**) com ilhas/rochedos, enseadas, recifes/bancos de areia, ventos/correntes, neblina densa e o anel de Tempestade | [FONTE] + [PROPOSTA GD] para 1 bioma |
| **Mapas** | 3 layouts diferentes no mesmo bioma, mudando a distribuição de ilhas, recifes, enseadas e neblina; mesmo kit de terreno, sem regras novas | [PROPOSTA GD] |
| **Modos** | Duelo 1v1 vs Bot; hotseat local opcional | [PROPOSTA GD] |
| **Telas** | Menu Principal, Montagem de Frota, Tabuleiro, Arena, Resultado + pausa/opções básicas | [PROPOSTA GD] |
| **Narrativa** | Texto curto de premissa e identidade das facções no menu/montagem; sem campanha no MVP | [PROPOSTA GD] |
| **Leitura tática (UI) — v1.2** | Pacote aprovado: F1 Mapa de Ameaça (Arena), F2 Mesa Aberta (Tabuleiro e Arena), F3 Prévia de Engajamento (Tabuleiro); todos opcionais/desligáveis; sem regra nova de combate | [APROVADO PELO USUÁRIO — Ideia 3] + [PROPOSTA GD] de detalhamento em §I |
| **Marco de mapa — Farol do Arquipélago — v1.2** | 1 setor de Farol fixo no centro do tabuleiro 9×9; não é missão; efeito Vigia do Farol; **MVP opcional / pós-MVP** | [APROVADO PELO USUÁRIO — Ideia 5] + [PROPOSTA GD] de detalhamento em §J |

### D.3 Proposta de 3–5 mapas/biomas (MVP + pós-MVP)

Todos os mapas usam o mesmo conjunto de regras e os mesmos 5 elementos de terreno da fonte; o que muda é a **ênfase** de cada elemento e o layout. A Tempestade continua começando na rodada 8 em todos [PROPOSTA GD].

| # | Mapa/bioma (nome de trabalho) | Fase | Ênfase de terreno e efeito no loop |
| :---: | :--- | :--- | :--- |
| 1 | **Arquipélago do Farol** (tropical) | **MVP** | Ilhas, enseadas, recifes, Farol do Arquipélago no setor central (5,5) e ventos; vitrine de todas as regras. Recebe os 3 layouts do MVP. |
| 2 | **Névoa dos Alísios** | Pós-MVP | Neblina densa + ventos/correntes: visão tática curta no tabuleiro (1 setor) e alcance máximo de 4 células na arena, favorecendo emboscadas com Caronada. |
| 3 | **Atol dos Recifes** | Pós-MVP | Muitos recifes/bancos e enseadas estreitas: custo de movimento e dano ao Velame obrigam a escolher rota; enseadas protegem contra armas Longas. |
| 4 | **Estreito dos Vendavais** | Pós-MVP | Rochedos altos e corredores de vento: LoS muito quebrada e aproximação rápida; Tempestade com a mesma regra (rodada 8). |
| 5 | **Mar das Especiarias** | Pós-MVP | Mar mais aberto, poucas ilhas e correntes longas: duelos diretos, alcance Longo e disputa por coberturas isoladas. |

O Guia de Arte já cobre os módulos de terreno do bioma tropical do MVP (mar, ilhas/rochedos, enseada, recifes, farol, neblina, ventos e Tempestade); os mapas 2–5 são propostas de conteúdo pós-MVP, a validar com a Arte. Quando o módulo opcional do Farol do Arquipélago estiver ativo, ele ocupa o setor central (5,5) em qualquer um dos cinco mapas; ver §J.

### D.4 Escopo mínimo viável e cortes recomendados

**MVP (recomendado):** 1 modo jogável — Duelo 1v1 vs Bot (hotseat local se barato) — com 1 bioma, 3 layouts, 4 embarcações, 5 armas, 6 equipamentos/habilidades, 4 missões, as regras da v1.0 (incluindo Tempestade e a decisão do piche em §H.3), as 5 telas principais e o **Pacote Leitura Tática** aprovado (§I). O **Farol do Arquipélago** (§J) é **MVP opcional**: entra nos 3 layouts apenas se o loop base e a leitura tática estiverem estáveis; não é pré-requisito do vertical slice e pode ser cortado para pós-MVP sem retrabalho do loop. Entrega o loop completo e permite testar balanceamento, clareza e duração.

**Cortes recomendados para o MVP (fica de fora):**

- Multiplayer online, matchmaking, ranking, temporadas e ligas.
- Campanha, cutscenes, dublagem e narrativa ramificada.
- Evolução/upgrade de navios, ouro, loja de vantagens, passe de batalha com poder e qualquer progressão de atributos.
- Novas embarcações, armas, habilidades, missões ou biomas além do listado no MVP.
- Cosméticos e loja (podem ser pós-MVP); editor de mapas, replay, espectador, mobile e console.
- Telas dedicadas de “Como Jogar”/lições estruturadas: no MVP, apenas ajuda contextual e tooltips; as lições completas entram depois.
- **Farol do Arquipélago** (MVP opcional): se o cronograma de 1–3 pessoas apertar, é o primeiro corte de escopo desta versão, passando para pós-MVP; o GDD já deixa a regra pronta e desligável.
- **Demais 24 ideias do relatório de pesquisa:** não aprovadas pelo usuário; ficam fora do MVP e não são incorporadas a este GDD (no máximo, backlog pós-MVP já existente do relatório).

**Ordem sugerida de expansão pós-MVP:** (1) Duelo online 1v1 e convites; (2) tutoriais estruturados e tela “Como Jogar”; (3) cosméticos e novas cartas de missão/eventos; (4) campanha curta e liga; (5) biomas 2–5; (6) demais ideias do relatório de pesquisa, apenas como backlog pós-MVP não aprovado. Essa ordem protege o orçamento: primeiro valida-se o loop contra bot/hotseat, depois se paga o custo de rede e conteúdo.

### D.5 Riscos de escopo para um estúdio indie pequeno

| Risco | Impacto | Recomendação de escopo |
| :--- | :--- | :--- |
| **Custo de IA tática** | Um bot que jogue tabuleiro (missões, visão, Tempestade, engajamento) + arena (PA, LoS, terreno, ângulos, combos, Brace) pode custar mais que todo o resto somado. | MVP com IA heurística de prioridades simples (não aprendida): manter frota coesa, coletar missão próxima, engajar em vantagem local, focar alvos frágeis, usar Brace quando sobrar PA. 1–2 níveis de dificuldade no máximo; aceitar que o bot não jogue “como humano” no início. |
| **Custo de online** | Sincronização de estado, reconexão, anti-trapaça, matchmaking e testes multiplicam o esforço; um bug de rede pode inviabilizar a partida. | Não incluir o online no MVP. Validar primeiro vs bot/hotseat; só iniciar online com o loop e as regras congelados. Preferir partidas 1v1 com convite/partida rápida a ranked no primeiro lançamento online. |
| **Explosão de conteúdo** | 4 cascos × 2 facções visuais, 5 armas, 6 habilidades, 4 missões, 5 terrenos e 5 telas já são muita arte e muitos estados para um time de 1–3 pessoas. | Congelar a lista da fonte no MVP; não adicionar classes/armas/biomas antes de validar retenção e balanceamento. Biomas 2–5 só depois. |
| **Balanceamento demorado** | Muitas combinações de frota (100 pts, 1–5 navios) e combos de terreno aumentam o número de casos; um número mal calibrado pode dominar o meta. | Começar com os valores propostos da v1.0 e ajustar 2–3 números por rodada de teste; usar o checklist e as métricas da §G; priorizar viabilidade das 4 embarcações e das 5 armas. |
| **Tempo de desenvolvimento** | Tentar campanha, liga, cosméticos e online no MVP provavelmente atrasa a entrega do loop jogável. | Tratar campanha/liga/cosméticos/online como pós-MVP; vertical slice primeiro (1 bioma, 3 layouts, 4 embarcações, 5 armas, 6 habilidades, 4 missões). |
| **Arte acoplada a regras em aberto** | Ilustrar valores ou mecânicas que ainda podem mudar gera retrabalho. | Manter o Guia de Arte alinhado à versão final do GDD (v1.2) antes de produzir assets finais; validar primeiro §H.3 (fogo de piche), a Tempestade (§H.2), o Pacote Leitura Tática (§I) e o Farol do Arquipélago (§J); a arte deve tratar valores propostos como provisórios. |
| **Excesso de camadas de interface (v1.2)** | Mapa de Ameaça + Mesa Aberta + Prévia de Engajamento + indicadores do Farol podem poluir a tela ou custar desempenho, e a Prévia de Engajamento pode parecer revelar informação oculta em Neblina Densa. | Camadas opcionais/desligáveis e por demanda (§I.1); F1 calculado sob demanda e isolável por inimigo; F3 respeita a visão tática e avisa sem revelar ocultos (§I.4); validar legibilidade com o Diretor de Arte antes de ampliar a camada. |
| **Camping e custo de IA no Farol (v1.2)** | Um navio parado no centro pode dominar informação; a IA precisa entender quando disputar/controlar o setor, o que aumenta o custo do bot. | Farol no centro (disputável), efeito só de informação, simétrico, negado por contestação e suspenso quando o setor estiver em Tempestade (§J); IA heurística simples de alcance/prioridade (§J.9); medir controle/camping em playtest (§G.2). |

---

## E. Progressão Fora da Partida — proposta GD

- **Regra fixa [FONTE + v1.0]:** **não há evolução, upgrade, XP, nível, ouro, loja de vantagens ou herança de atributos entre partidas.** Cada partida começa exatamente com os mesmos 100 pontos, 1–5 navios, 4 cascos, 5 armas e 6 equipamentos/habilidades. Casco, Velame, navios e bônus de missão não atravessam partidas; só o aprendizado do jogador permanece.
- **A progressão real é maestria:** ler terreno e visão, montar frotas eficientes, escolher quando e onde engajar, administrar PA, ângulo e Brace. O jogo é um duelo de habilidade, não um RPG de poder crescente.
- **Desbloqueios opcionais pós-MVP [PROPOSTA GD]:**
  - **Cosméticos:** skins/kit de facção, velas e bandeiras, título de almirante, molduras de perfil. Nunca alteram custo, PA, Casco, dano ou regras; podem ser ganhos por maestria, desafios ou conquistas, ou vendidos apenas como cosmético, se houver loja.
  - **Novas cartas de missão/eventos:** variações de objetivos do tabuleiro (ex.: comboio escoltado, farol apagado, resgate com prazo) disponíveis para todos os jogadores e sempre com bônus temporário e orçamento fixo. Opcional, pós-MVP, sem criar poder persistente.
  - **Modos de desafio/liga:** ranking e temporadas com as mesmas regras e recompensas apenas cosméticas; nunca cartas ou itens que mudem atributos de navios.
- **Fora de escopo [PROPOSTA GD]:** upgrades de casco/armas, níveis de navio, árvore de talentos, ouro, loot com atributos, passe que aumente poder ou qualquer vantagem paga. Qualquer um desses romperia a igualdade de 100 pontos da fonte e o pilar “vantagem temporária, perda permanente”.

---

## F. Glossário

| Termo | Definição no GDD |
| :--- | :--- |
| **PA (Pontos de Ação)** | Recurso numérico gasto pela embarcação em sua ativação para mover, girar, atirar ou usar habilidades; sobra vira Brace. Resetam a cada ativação. |
| **PA de movimento** | Parte do PA total que pode ser gasta em deslocamento na arena: `mín(PA_turno, máx(0, Velame_atual − Sobrecarga))`. |
| **Casco** | “Vida” principal da embarcação (28/42/58/86 por classe, proposta GD). Chegar a 0 afunda o navio em definitivo. |
| **Velame** | Reserva de mobilidade (6/6/5/4 por classe, proposta GD). Danificado, reduz o teto de Movimento no tabuleiro e o PA de movimento na arena. Não há reparo de Velame na v1. |
| **Brace (Postura Defensiva)** | Conversão de 1 PA não gasto ao final da ativação em 1 carga que reduz em 4 o próximo dano recebido (todas as cargas são consumidas nesse ataque). |
| **Sobrecarga** | Estado aplicado pelo Tiro de Corrente: −2 de PA de movimento no próximo turno do alvo; não acumula; renova duração. Não altera Velame. |
| **Ângulo de tiro** | Bônus de dano conforme a posição do atacante em relação à proa do alvo: frontal ×1,0; lateral ×1,25; popa ×1,5 (Morteiro ignora). |
| **Proa** | Frente da embarcação; direção escolhida na implantação e ajustável por rotação (8 orientações possíveis). |
| **LoS (Linha de Visão)** | Verificação de obstáculos entre atacante e alvo; ilhas/rochedos bloqueiam tiros diretos; fumaça bloqueia apenas Canhão Longo; Morteiro não exige LoS. |
| **Cobertura baixa** | Categoria citada na fonte que o Morteiro ignora; na v1.0 não tem bônus numérico próprio (ver §H.6). |
| **Morteiro (arco)** | Arma de longo alcance que dispara por cima de obstáculos, sem exigir LoS, em área 3×3, sem bônus de ângulo e sem sofrer Armadura. |
| **Armadura** | Redução fixa de 4 no dano recebido de tiros diretos (inclui o Tiro de Corrente), concedida por Blindagem Reforçada; Morteiro e fogo não a sofrem. |
| **Defesa** | Redução temporária por instância de dano recebida: Manobra de Evasão (+3 até o início do próximo turno do navio) e Restos de Blindagem (+4 durante toda a próxima arena do navio). |
| **Evasão** | Manobra de 1 PA, 1 uso por turno: +3 de Defesa até o início do próximo turno do navio. |
| **Pólvora** | Bônus de missão: +25% no dano-base das armas durante a próxima arena do navio. |
| **Náufrago/Sinalizador** | Bônus de missão: +1 PA no primeiro turno da próxima arena do navio. |
| **Posto de Vigia** | Missão que revela posição e movimentos da frota inimiga por 2 rodadas completas, a partir da rodada seguinte à coleta; não é o Farol do Arquipélago e não é consumida em arena. |
| **Enseada** | Terreno de proteção: reduz em 25% o dano de armas de alcance Longo (Canhão Longo e Morteiro) contra embarcação na enseada. |
| **Recife / Banco de areia** | Terreno que custa 2 de Movimento/PA para entrar e causa 1 de dano ao Velame. |
| **Neblina Densa** | Clima que reduz a visão tática no tabuleiro para 1 setor e o alcance máximo de armas na arena para 4 células. |
| **Ventos / Correntes** | Terreno que concede +1 setor de Movimento no tabuleiro se o navio se mover ao menos 1 setor no sentido do vento. |
| **Setor** | Unidade de posição do tabuleiro estratégico (grade 9×9, proposta GD). |
| **Célula** | Unidade de posição da arena tática (grade 12×12, proposta GD). |
| **Tabuleiro** | Camada estratégica isométrica: movimento, missões, visão, Tempestade e escolha do engajamento. |
| **Arena** | Camada tática isométrica disparada pelo engajamento; combate por PA, LoS, terreno, ângulos e estados. |
| **Engajamento** | Declaração, ao final do movimento, de um navio a ≤ 1 setor de um inimigo; puxa para a arena todos os navios a ≤ 2 setores do atacante. |
| **Rodada** | Ciclo com um turno de cada jogador (no tabuleiro, cada navio é ativado uma vez por rodada; na arena, idem para os navios em combate). |
| **Turno / Ativação** | Turno é a vez de um jogador; ativação é a vez de uma embarcação dentro do turno. |
| **Tempestade** | Relógio de fechamento proposto: a partir da rodada 8, anel externo em Tempestade; avança 1 anel por rodada; 10 de dano ao Casco ao terminar a ativação em setor tomado. |
| **Fogo de piche** | Área em chamas criada por Barris de Piche acesa pelo Morteiro (recomendação §H.3); 3×3 por 2 rodadas, 8 de dano ao Casco por rodada. |
| **Reparo de Emergência** | Item de 5 pts, 2 PA: recupera 15 de Casco, 1 uso por navio por batalha (arena), redefinido ao entrar em nova arena (recomendação §K; custo/PA/efeito inalterados). |
| **Pacote Leitura Tática (v1.2)** | Conjunto opcional de três camadas de interface aprovado pelo usuário: F1 Mapa de Ameaça, F2 Mesa Aberta e F3 Prévia de Engajamento; não cria regras de combate (§I). |
| **Mapa de Ameaça (F1)** | Camada opcional da Arena que mostra, por demanda, as células que cada inimigo ainda não ativado pode ameaçar na rodada com suas armas e PA atuais, além de áreas de Morteiro e fogo ativo; não simula movimento nem prevê a jogada da IA (§I.2). |
| **Mesa Aberta (F2)** | Painel compacto, sob demanda, com o estado público de um navio visível: Casco, Velame, PA, armas/habilidades e usos, bônus carregados e estados ativos; respeita a visão tática (§I.3). |
| **Prévia de Engajamento (F3)** | Prévia no Tabuleiro, antes de confirmar o Engajamento, que destaca e conta os navios dentro do raio de 2 setores do setor de contato e identifica esse setor; não declara o engajamento nem revela inimigos ocultos em Neblina Densa (§I.4). |
| **Farol do Arquipélago (v1.2)** | Marco fixo de mapa no setor central (5,5) do tabuleiro 9×9, navegável, que não é missão e não bloqueia LoS; controlado exclusivamente por quem tiver ao menos um navio nele no início da rodada (§J). |
| **Vigia do Farol (v1.2)** | Efeito recebido pelo único jogador com navio(s) no Farol do Arquipélago no início da rodada: revela todas as embarcações inimigas e seus movimentos no tabuleiro até o início da próxima rodada; com ambos ou nenhum, ninguém recebe (§J). |
| **Bola de neve** | Cenário em que uma vantagem inicial (ou dano persistente) se acumula e torna a partida decidida cedo; combatido com bônus temporários, ausência de economia, Reparo limitado e Tempestade. |

---

## G. Checklist de Tuning, Playtest e Métricas de Sucesso — proposta GD

### G.1 Checklist de playtest

- [ ] **Montagem:** validar 1–5 navios, custo total ≤ 100, mínimo 1 arma por navio, slots por classe, armas repetidas permitidas e equipamentos/habilidades não duplicados no mesmo navio.
- [ ] **Loop completo:** montar → tabuleiro → coletar missão → engajar → arena → retornar → próxima rodada → vitória/derrota/empate; buscar que a maioria das partidas termine até a rodada 12, quando a Tempestade já cobre o mapa.
- [ ] **Anti-fadiga:** com 5 navios, cada ativação continua curta e compreensível; o jogador sempre tem uma decisão útil com o PA que sobra (Brace); nenhum navio é “posto de lado” por falta de PA.
- [ ] **PA:** PA total × PA de movimento; Sobrecarga (−2, não acumula); giro de 90° grátis e giros adicionais a 1 PA; sobra vira Brace ao final da ativação; nada persiste para o próximo turno.
- [ ] **Fórmulas:** ângulo ×1,0/×1,25/×1,5; Morteiro sem ângulo, sem Armadura e sem cobertura; enseada ×0,75 em armas de alcance Longo; Pólvora ×1,25; ordem `piso → subtrações → mínimo 0`.
- [ ] **Estados:** Evasão (+3) até o início do próximo turno do navio; Brace consome no próximo ataque recebido; Sobrecarga; Fumaça dura 2 turnos e bloqueia apenas Canhão Longo; fogo de piche conforme §H.3 (aliados também são atingidos).
- [ ] **Missões:** 2 iniciais; máximo 3; 1 nova por rodada se houver vaga; bônus vinculado ao navio coletor; máximo 1 bônus por tipo; novo substitui o anterior; bônus de combate consumido ao fim da próxima arena do navio; Posto de Vigia dura 2 rodadas.
- [ ] **Herança de terreno:** a arena copia bioma e obstáculos do setor de contato; setor × célula coerentes; visão tática 3 setores (1 em neblina); Tempestade avança da rodada 8 à 12.
- [ ] **Persistência:** Casco e Velame persistem entre arenas; afundados não retornam; Reparo de Emergência recupera 15 e é 1 uso por navio por batalha (arena), redefinido ao entrar em nova arena (§K); Velame não tem reparo; nova partida zera tudo e recomeça com 100 pts.
- [ ] **Legibilidade:** o jogador identifica proa, PA total e de movimento, alvos válidos, LoS bloqueada, ângulo e motivo de cada ação inválida; a pré-visualização de dano bate com o resultado.
- [ ] **Fogo de piche e Morteiro:** testar ignição de poça pelo Morteiro, fogo amigo, alvo aliado no Morteiro, interação com Defesa/Brace e duração do fogo; verificar se a combinação não domina as arenas.
- [ ] **Pacote Leitura Tática (v1.2):** F1 só na Arena, off por padrão, liga/desliga por `V`/botão, isola por inimigo; F2 mostra estado público exato de qualquer navio visível e não vaza ocultos no Tabuleiro; F3 destaca o raio de 2 setores, conta por lado (incluindo o atacante) e identifica o setor de contato; nenhuma das camadas altera PA, dano, LoS, visão ou turno (§I).
- [ ] **Farol do Arquipélago (v1.2, se ativo):** 1 Farol por mapa no setor central (5,5), navegável, fora do sorteio de missões; verificação no início da rodada; só o único lado presente recebe Vigia do Farol até o início da próxima; ambos ou nenhum → ninguém; revelação vale para posição e movimentos, inclusive em Neblina Densa; sair/afundar durante a rodada não cancela antes do próximo início; efeito suspenso se o setor estiver em Tempestade; independente do Posto de Vigia (§J).
- [ ] **Online (quando existir):** sincronizar estado de tabuleiro/arena, reconexão, relógio opcional e condições de vitória/empate; nunca deixar uma ação confirmada divergir entre clientes.

### G.2 Métricas de sucesso sugeridas (alvos iniciais, sujeitos a playtest)

| Métrica | Alvo inicial sugerido | Como medir |
| :--- | :--- | :--- |
| **Duração de partida completa** | 20–35 min (mediana); < 45 min no percentil 90 | Tempo da confirmação da frota até a tela Resultado |
| **Rodadas de tabuleiro** | 5–10 típicas; ≥ 90% das partidas terminam até a rodada 12 (Tempestade cobre o mapa) | Contador de rodadas por partida |
| **Taxa de uso das embarcações** | Cada classe entre 15% e 35% dos navios escolhidos; nenhuma abaixo de 10% nem acima de 45% | Composição das frotas em partidas de teste |
| **Taxa de uso de armas/habilidades** | Cada item entre 10% e 40% das frotas em que caberia | Escolhas de montagem nas partidas de teste |
| **Arenas por partida** | Média de 2–3 arenas; 60–80% das partidas com pelo menos 2 antes do fim | Contador de arenas por partida |
| **Vantagem de primeiro golpe na arena** | Atacante vence 45–55% das arenas | Resultado de cada arena registrado por papel (atacante/defensor) |
| **Bola de neve** | Quem vence a 1ª arena vence a partida em 55–70% dos casos (não mais que 75%) | Resultado da partida × vencedor da primeira arena |
| **Aderência às regras** | ≥ 95% das ações resolvidas sem desvio de regra | Observação em playtest/QA; bugs de regra por sessão |
| **Compreensão** | ≥ 80% dos testadores explicam PA, Brace e ângulo corretamente após 1 partida | Entrevista curta pós-partida |
| **Vontade de repetir** | ≥ 60% dos testadores querem jogar outra partida imediatamente | Pergunta simples ao final da sessão |
| **Erros de engajamento (v1.2, com F3 ativo)** | ≤ 10% das declarações com participante inesperado pelo jogador | Comparar prévia exibida × participantes reais e registrar em entrevista curta pós-partida |
| **Farol do Arquipélago (v1.2, se ativo)** | Coletar % de rodadas com controlador, % de partidas com contestação no setor e duração; meta provisória: 40–70% das rodadas com controlador e ≥ 30% das partidas com disputa no setor | Log de controle por rodada (quem controla/contesta) e contador de rodadas |

*Os alvos são hipóteses iniciais de tuning; ajustar depois de pelo menos 10–15 partidas de teste por layout. Amostras pequenas servem para sinalizar direção, não para provar balanceamento.*

### G.3 Alavancas de tuning (ordem recomendada)

1. **Primeiro ajustar os valores propostos** — Casco, Velame, dano, alcance em células, valores dos bônus de missão, duração de efeitos e dano/duração do fogo de piche. Custo, PA e slots da fonte não devem ser alterados.
2. **Depois o ritmo** — rodada de início da Tempestade, dano da Tempestade, frequência de missões e duração das arenas. Reduzir a Tempestade primeiro se as partidas estiverem curtas demais; antecipá-la se estiverem longas ou passivas.
3. **Depois a variedade** — viabilidade de cada classe/arma, combos Morteiro + piche, defesa empilhada (Armadura + Defesa + Brace) e vantagem do atacante. Se necessário, testar pequenas variações (ex.: +1 PA de movimento ao defensor no primeiro turno, −2 de dano do fogo) como hipóteses, não como regras canônicas.
4. **Registrar cada mudança** com data, hipótese, valor antigo/novo e métrica observada; mudar 2–3 números por rodada de teste para não perder a causa do efeito.
5. **Leitura Tática e Farol (v1.2)** — Leitura Tática não altera números de combate; ajustar apenas padrões de exibição (ligado/desligado, filtros, densidade). Se o Farol entrar, monitorar camping/contestação e duração antes de qualquer ajuste; a regra central (centro, verificação no início da rodada, só um lado recebe, duração até o próximo início) só deve mudar com validação do Produtor e novo registro de decisão.

---

## H. Decisões Recomendadas sobre as Lacunas da v1.0

> **Status:** as cinco lacunas listadas em §7.3 da v1.0 recebem abaixo uma **decisão recomendada do Game Designer**, com impacto e condição de validação. Nenhuma destas recomendações é decisão do usuário nem do Produtor; são propostas do GD para que a produção possa avançar, sujeitas a validação e playtest. O texto original da v1.0 permanece preservado no Apêndice.

### H.1 Dano persistente entre arenas

- **Decisão recomendada:** manter Casco e Velame persistentes entre arenas; **sem cura automática**. Apenas o Reparo de Emergência recupera Casco (15, 1 uso por navio por batalha — arena —, redefinido ao entrar em nova arena; ver §K); Velame não tem reparo na v1. Navio afundado é removido em definitivo. Não há retirada/desengajamento (reforça H.5).
- **Impacto:** dá peso permanente a cada arena, evita que o jogador “reinicie” uma luta perdida e torna o Reparo relevante. Aumenta o risco de bola de neve; mitiga-se com bônus de missão temporários (máx. 1 por tipo), ausência de economia, Reparo limitado e Tempestade. Monitorar a métrica “bola de neve” da §G.2.
- **Status:** recomendação do GD; validar em playtest; se a bola de neve passar de 75%, testar primeiro bônus de missão mais fortes ou mais frequentes, não a remoção da persistência.

### H.2 Relógio de Tempestade

- **Decisão recomendada:** manter a Tempestade da v1.0: tabuleiro 9×9; a partir da **rodada 8** o anel mais externo vira Tempestade; avança **1 anel por rodada** (na rodada 12 todo o tabuleiro está tomado); navio que **termina a ativação** em setor de Tempestade sofre **10 de dano ao Casco**, ignorando Armadura, Defesa e Brace; missões nesses setores são descartadas e não surgem novas ali; afundamentos por Tempestade contam para a derrota.
- **Impacto:** garante fim de partida e força encontros, reduzindo partidas passivas. Pressiona composições lentas (Galeão) e torna o tabuleiro mais tenso nas rodadas finais. O Guia de Arte já tem o anel de Tempestade; se a regra for removida, o anel perde função de jogo.
- **Status:** recomendação do GD; validar. Se as partidas terminarem antes da rodada 8 com frequência, a Tempestade pode começar mais cedo; se forem punitivas, atrasar o início ou reduzir o dano — sempre mantendo algum relógio de fechamento.

### H.3 "Tiros de fogo" dos Barris de Piche

- **Lacuna:** o briefing diz que a poça inflamável é combo com “tiros de fogo”, mas não lista nenhuma arma de fogo.
- **Decisão recomendada:** para a v1.1, o **Morteiro** é a fonte de ignição (explosão incandescente): a poça de piche é acesa quando um ataque de Morteiro atinge a célula dela ou uma célula adjacente. **Não adicionar arma nova no MVP.** Se o Produtor quiser uma arma incendiária dedicada, tratá-la como conteúdo pós-MVP.
- **Operacionalização sugerida da poça (proposta GD):** Barris de Piche custam 6 pts e 2 PA (fonte); a poça é criada em célula livre a até 3 células do navio e persiste apagada até ser acesa ou até o fim da arena. Ao acender, a célula e as 8 adjacentes (3×3) queimam até o fim da rodada seguinte à ignição (duas rodadas, contando a da ignição). No início do turno de cada jogador, cada embarcação na área sofre **8 de dano ao Casco** (sem dano ao Velame; não é tiro direto, logo Armadura não se aplica; Defesa e Brace reduzem; aliados também são atingidos), no máximo uma vez por rodada, mesmo com poças sobrepostas.
- **Impacto:** fecha o combo usando as 5 armas existentes, sem alterar a lista da fonte; dá ao Morteiro e aos Barris uma sinergia de área e controle. Risco: Morteiro dominante. Alavancas de tuning: custo/duração do fogo, raio 3×3, dano 8 e número máximo de poças (sugestão: 1 poça ativa por navio). A alternativa de nova arma incendiária fica registrada para pós-MVP.
- **Status:** recomendação do GD; substitui o “em aberto” da v1.0 §5.5/§7.3. Validar em playtest.

### H.4 Dano ao Velame na arena

- **Decisão recomendada:** manter a v1.0 — Velame só é perdido ao entrar em recifes/bancos de areia (1 por entrada), tanto no tabuleiro quanto na arena. O **Tiro de Corrente não fere Velame permanente**: aplica Sobrecarga (−2 PA de movimento no próximo turno, não acumulativa). O fogo de piche também não fere Velame. **Não haverá tiro direcionado ao Velame na v1/MVP.**
- **Impacto:** Velame continua como indicador de mobilidade e o Tiro de Corrente mantém identidade de controle, não de dano; evita uma interface extra de “mirar no velame” e preserva a fórmula da §5.4. O rasgo de vela mostrado no VFX do Tiro de Corrente é feedback visual da Sobrecarga, não dano à barra de Velame. Se o playtest mostrar pouco uso do Velame, adicionar tiro ao Velame como opção pós-MVP.
- **Status:** recomendação do GD; validar.

### H.5 Sem retirada/desengajamento

- **Decisão recomendada:** manter fora da v1/MVP. A arena termina somente quando um dos lados fica com **0 navios em arena** (todos afundados); não há fuga ou retirada. O engajamento é um compromisso, e a Tempestade garante o fim da partida.
- **Impacto:** regras simples, sem estados de retirada nem possibilidade de explorar recuo para “resetar” uma luta ruim; em contrapartida, um engajamento mal escolhido custa caro e pode frustrar. Se o playtest indicar frustração, propor retirada pós-MVP (ex.: sair por borda com perda de bônus e/ou PA) — não no MVP.
- **Status:** recomendação do GD; validar.

### H.6 Cobertura baixa — observação de consolidação (não é uma das 5 lacunas de §7.3)

- **Lacuna:** a fonte cita que o Morteiro ignora cobertura baixa, mas não define o que é cobertura baixa nem seu efeito numérico; a v1.0 não criou um bônus de cobertura.
- **Decisão recomendada:** manter a v1.1 sem bônus numérico próprio de cobertura. A proteção existente é o bloqueio de LoS: ilhas/rochedos bloqueiam todos os tiros diretos; a Cortina de Fumaça bloqueia apenas o Canhão Longo; o Morteiro não exige LoS e, por isso, ignora cobertura baixa (inclusive fumaça e obstáculos baixos). Se o Produtor quiser cobertura com redução de dano, testar como ajuste futuro “+2 de Defesa contra tiros diretos para navio sobre recife/banco de areia, ignorado pelo Morteiro”, sem alterar a fórmula da v1.0 até validação.
- **Impacto:** evita mexer em fórmula já alinhada ao Guia de Arte e mantém a regra do Morteiro coerente com a fonte; o conceito de cobertura baixa fica documentado sem criar uma promessa de balanceamento que ainda não foi testada.

**Resumo das recomendações:** (1) manter persistência de Casco/Velame; (2) manter Tempestade da rodada 8; (3) Morteiro acende a poça de piche; (4) Velame só é perdido por recifes/bancos; (5) manter ausência de retirada; (6) manter cobertura baixa sem bônus numérico. Todas são recomendações do Game Designer, não decisões do usuário.

---

## I. Pacote Leitura Tática — F1, F2 e F3

> **Origem e status:** Ideia 3 do relatório `IDEIAS_ENRIQUECIMENTO_GAMEPLAY.md`, **aprovada pelo usuário** para incorporação ao GDD (via Orquestrador). A aprovação cobre o conceito e os três componentes (F1 Mapa de Ameaça, F2 Mesa Aberta, F3 Prévia de Engajamento). Tudo o que torna a ideia executável — gatilhos, cálculos, campos, tratamento de Neblina, critérios de aceite e prioridade de MVP — é **detalhamento [PROPOSTA GD]**, sujeito a validação do Produtor, do Diretor de Arte e do time técnico. **Não cria regra nova de combate**: apenas expõe, ao jogador, dados e regras já existentes na v1.1.

### I.1 Regras gerais de uso

- **Opcional e desligável:** cada componente (F1, F2, F3) pode ser ligado/desligado individualmente nas Opções; o pacote inteiro também pode ser desativado. Preferência local, salva por jogador, sem efeito nas regras ou no resultado da partida. Em hotseat/online, cada jogador vê conforme sua própria preferência.
- **Por demanda:** nenhum componente abre sozinho em tela cheia, pausa o turno ou bloqueia cliques. F1 e F2 só aparecem quando o jogador pede; F3 aparece apenas no contexto de prévia do Engajamento e enquanto a ação está sendo preparada.
- **Não custa recurso:** nenhum componente consome PA, encerra ativação, altera tempo/relógio ou modifica qualquer estado do jogo; abrir/fechar/alternar não conta como ação.
- **Fonte única da verdade:** todos os cálculos e textos vêm do mesmo estado e das mesmas tabelas de tuning usadas pelo motor (validador de alvos, fórmula, custos). Se um número mudar no playtest, a camada acompanha automaticamente.
- **Sem informação oculta:** nenhum componente revela posição, quantidade, atributo ou intenção de navio oculto pela visão tática, pela Neblina Densa ou por qualquer regra. O que é público na mesa pode ser mostrado; o que está oculto permanece oculto.
- **Acessibilidade:** informação nunca só por cor (usar também padrão/traço/ícone/rótulo, conforme Guia de Arte §10); textos e legendas legíveis; opção de reduzir efeitos visuais mantendo os marcadores táticos.
- **Atualização:** a camada visível é recalculada imediatamente após qualquer mudança de estado relevante (movimento, tiro, habilidade, morte, entrada/saída de fumaça, início/fim de turno, mudança de rodada), sem atraso perceptível no fluxo de turno.

### I.2 F1 — Mapa de Ameaça (Arena) [PROPOSTA GD]

**Função:** mostrar, por demanda, quais células podem ser atingidas pelas armas dos navios inimigos **que ainda não ativaram nesta rodada**, considerando a posição atual deles, PA, armas instaladas, alcance, LoS e estados/terreno que afetam tiro. É leitura do estado atual, não previsão de movimento nem da escolha da IA.

**Escopo e gatilho:**
- Existe apenas na **Arena**. No Tabuleiro não há Mapa de Ameaça (a leitura estratégica usa visão tática, F2 e F3).
- **Desligado por padrão.** `V` alterna (ou botão no HUD); com a camada ligada, clicar/passar o mouse em um navio inimigo isola a ameaça daquele navio; clicar em “Todos”/fora volta à união. Sempre é possível desligar e voltar ao estado normal.
- **Elegibilidade do inimigo:** entra no cálculo o navio inimigo vivo, em arena, que **ainda não foi ativado na rodada em curso**. Navio que já ativou não ameaça mais nesta rodada e não é incluído; ao começar a próxima rodada, o mapa é recalculado e ele volta a entrar. Exceção: se uma habilidade/regra futura permitir ação fora do turno, o cálculo deve segui-la; na v1.1 não existe tiro de reação.

**Como é calculado (por navio inimigo elegível):**
1. `PA_disponivel` do inimigo para a próxima ativação = `PA_Base` + bônus de PA pendente que valha para essa ativação (ex.: Náufrago, +1 PA no primeiro turno do navio na arena — público pela Mesa Aberta). Como o navio ainda não ativou, não há PA gasto nesta ativação. **Sobrecarga não reduz este valor**: ela limita apenas o PA de movimento, não o PA total para tiro/habilidades.
2. Para cada arma instalada, verificar: (a) é um tipo de arma que ameaça célula (todas as 5); (b) o custo em PA da arma é ≤ `PA_disponivel`; (c) cada arma pode ser usada 1× por turno; como o navio ainda não ativou, está disponível. A camada representa o alcance potencial de cada arma individualmente; se duas armas não cabem juntas no PA, as duas ainda são mostradas como ameaças alternativas (não somar como ataque combinado).
3. `Alcance_efetivo` = alcance da arma em células (Canhão Leve 5, Caronada 2, Canhão Longo 8, Morteiro 8, Tiro de Corrente 5); se **Neblina Densa** estiver ativa na arena, `Alcance_efetivo = mín(alcance, 4)` para qualquer arma. A distância é Chebyshev: `máx(|Δx|, |Δy|)`.
4. **Armas de tiro direto** (Canhão Leve, Caronada, Canhão Longo, Tiro de Corrente): marcar a célula se `distância ≤ Alcance_efetivo` e a LoS for válida conforme §5.7:
   - ilhas/rochedos bloqueiam LoS para todas as armas diretas;
   - Cortina de Fumaça bloqueia LoS **apenas** para o Canhão Longo; para as demais armas diretas a fumaça não bloqueia;
   - LoS é verificada entre a célula atual do atirador e a célula-alvo; alvos podem ser células ocupadas por qualquer navio ou células vazias, excluindo-se a própria célula do atirador (sem auto-ataque);
   - o Mapa de Ameaça não altera nem substitui a verificação de LoS do tiro real; deve usar a mesma rotina.
5. **Morteiro (arco):** não exige LoS, ignora cobertura baixa e ilhas/rochedos, e tem alcance 8 (ou 4 em Neblina Densa). Para cada célula-alvo dentro do alcance, marcar as **9 células** (a célula-alvo e as 8 adjacentes, recortadas para o tabuleiro 12×12). A camada representa a união de todas as áreas 3×3 possíveis; inclui aliados e o próprio atirador se estiverem na área (fogo amigo é regra real).
6. **Riscos de terreno já existentes:** destacar as células das áreas 3×3 de **fogo de piche ativo** (queimando) e, se houver, o contorno/ícone das poças apagadas — sem simular ignição futura (não prever onde a IA vai acertar o Morteiro). A área de fogo é perigo existente, não um ataque futuro; aliados e inimigos podem estar nela.
7. **Estados que não entram no alcance:** Manobra de Evasão, Brace, Blindagem, Pólvora, Restos de Blindagem e Velame não alteram o alcance de tiro. Pólvora altera dano, não é exibida no Mapa de Ameaça (pode aparecer via Mesa Aberta). Sobrecarga, como dito, só afeta movimento.

**O que exatamente é exibido:**
- Camada de células sobre o tabuleiro (acima do terreno, abaixo dos navios/HUD), com três categorias visualmente distinguíveis: (a) tiro direto; (b) área de Morteiro; (c) fogo ativo. Quando uma célula se sobrepõe a mais de uma categoria, a legenda/ícone deve indicar a mais severa e permitir ler as demais (não basta misturar cores sem legenda).
- Legenda com nome do inimigo quando isolado; no modo “todos”, legenda “ameaça da união dos inimigos que ainda não ativaram nesta rodada”.
- **Não exibe** caminho de movimento, destino provável, dano estimado, alvo escolhido pela IA, percentual de acerto nem qualquer dado oculto (não há acerto aleatório no jogo). Não altera o tabuleiro nem as regras de LoS/cobertura.
- Se não houver inimigo elegível, a camada mostra estado vazio com texto “nenhuma ameaça pendente nesta rodada” (não mostrar informação antiga).
- Em sobreposição com alvos de F2/F3, prevalece a camada de leitura tática e o painel não bloqueia o mapa.

**Critérios de aceite:** ver tabela em §I.6.

### I.3 F2 — Mesa Aberta (Tabuleiro e Arena) [PROPOSTA GD]

**Função:** painel compacto, sob demanda, com o estado público de um navio **visível** — o equivalente a “ler as cartas viradas na mesa”, sem revelar nada que a regra mantenha oculto. Não é modal e não pausa o turno.

**Gatilho e comportamento:**
- Passar o mouse ou clicar em qualquer navio visível (aliado ou inimigo) abre o painel; clicar fixa; clicar fora, no botão de fechar ou `Esc` quando aplicável recolhe. A seleção do navio continua funcionando normalmente; F2 não impede seleção, movimento, tiro ou prévia.
- No **Tabuleiro**, só podem ser consultados navios visíveis pela visão tática do jogador (≤ 3 setores de algum navio seu; ≤ 1 setor em Neblina Densa) ou revelados por Posto de Vigia/Vigia do Farol. Navio oculto não tem ícone, não pode ser hover/clicado e não aparece em lista.
- Na **Arena**, todos os navios em campo são visíveis e consultáveis; fumaça não torna navio oculto (só bloqueia LoS do Canhão Longo).
- O painel mostra apenas dados do estado atual; não mostra histórico de rodadas anteriores nem intenção.
- Em hotseat, o painel não deve servir de atalho para informação escondida: segue estritamente a visão de quem está com o controle do turno (visualização de espectador não é escopo do MVP).

**Dados exibidos (todos públicos):**

| Bloco | Dados | Observações |
| :--- | :--- | :--- |
| **Identificação** | Nome da embarcação/classe (Escuna, Caravela, Fragata, Galeão), facção, dono, setor (Tabuleiro) ou célula (Arena), proa/orientação atual (8 direções) e fase em que está. | Usar o rótulo/identificador que a UI já usa; não inventar nome próprio adicional. |
| **Casco e Velame** | Casco atual/máximo, Velame atual/máximo. | Valores persistem entre arenas; Velame só cai por recifes/bancos. |
| **PA** | PA Base; PA total disponível na ativação/restante; PA de movimento máximo e restante quando ativo; bônus de PA pendente (ex.: Náufrago). | Na Arena: `PA_movimento_máx = mín(PA_turno, máx(0, Velame_atual − Sobrecarga))`. Para navio que ainda vai ativar, mostrar PA previsto (Base + bônus pendente). |
| **Armas** | Por slot de Arma: nome, custo em PA, alcance (Médio/Curto/Longo), dano-base, requisito de LoS e se já foi disparada nesta ativação/turno; em Tabuleiro, apenas nomes. | Armas iguais em slots diferentes aparecem individualmente; cada arma dispara 1× por turno. |
| **Equipamentos/habilidades** | Por slot de Skill: nome, custo em PA (ou Passivo), efeito resumido e **usos restantes**: Reparo de Emergência (0/1 por arena), Manobra de Evasão (0/1 por turno quando aplicável); Barris de Piche, Cortina de Fumaça, Velas de Corrida e Blindagem sem limite próprio de uso (só PA/passivo). | Quando o limite é por arena/turno, mostrar “disponível/usado” e a que período se refere; nunca mostrar uso inventado. |
| **Bônus de missão carregados** | Náufrago (+1 PA no primeiro turno da próxima arena), Pólvora (+25% dano-base na próxima arena), Restos de Blindagem (+4 Defesa na próxima arena), Posto de Vigia (rodadas restantes) — só os que o navio/efeito possuir. | Mostrar condição de consumo/expiração (“até o fim da próxima arena”, “2 rodadas completas”, “1× por arena”); máximo 1 bônus de cada tipo por navio. |
| **Estados ativos** | Blindagem Reforçada (+4 Armadura), Evasão (+3 Defesa e validade), cargas de Brace (n), Sobrecarga (−2 PA de movimento no próximo turno e validade), Pólvora, Restos de Blindagem, efeito de fumaça/fogo relevante ao navio e duração. | Distinguir bônus de missão de estado aplicado por habilidade/terreno; indicar o que expira no início da próxima ativação/turno. |
| **Efeitos globais que afetam o navio** | Posto de Vigia ativo e rodadas restantes; Vigia do Farol ativo (se §J implementado). | Ver §J.4 para a convivência entre os dois efeitos. |

- Em **Tabuleiro**, mostrar o custo/resumo de movimento do navio (Movimento base + Velas de Corrida + vento a favor, limitado por Velame) quando o navio for o ativo; em **Arena**, priorizar PA total × PA de movimento.
- O painel é somente leitura: não tem botão que execute ação, não substitui cartões ou pré-visualização de alvo.

**Critérios de aceite:** ver tabela em §I.6.

### I.4 F3 — Prévia de Engajamento (Tabuleiro) [PROPOSTA GD]

**Função:** antes de confirmar o Engajamento, mostrar exatamente quem será puxado para a arena, contando por lado e indicando o setor de contato, para transformar um erro de interface em decisão informada. Não cria regra nova: apenas torna visível a regra do raio de 2 setores da §4.4.

**Gatilho e momento:**
- Só no **Tabuleiro**, durante a ativação do navio ativo (o único que pode declarar Engajamento naquele momento).
- A prévia aparece **quando o navio ativo termina o movimento em um setor que o torna elegível** (inimigo a ≤ 1 setor) e permanece visível junto ao botão “Engajar” até o jogador confirmar ou cancelar. Também pode ser mostrada ao pairar sobre uma célula/setor de destino **se** aquele destino tornaria o Engajamento possível; ao sair do destino, some.
- Com o pacote desligado nas Opções, o Engajamento continua funcionando como na v1.1 (sem prévia).
- A prévia **não declara** o Engajamento, não move nem altera estado; confirmar continua sendo a ação explícita da §4.4. Cancelar o movimento ou a declaração não dispara arena.

**O que exatamente é destacado:**
- **Setor de contato:** o setor onde está o navio ativo (atacante) ao final do movimento — origem da arena e de onde se mede o raio. Destacado com marcador próprio e rótulo “Contato”; se o engajamento for confirmado, a arena herda bioma/obstáculos desse setor (regra já existente).
- **Raio de participação:** todas as células/setores com `distância = máx(|Δx|, |Δy|) ≤ 2` a partir do setor de contato (quadrado 5×5 recortado nas bordas do tabuleiro 9×9), destacado como área elegível.
- **Navios destacados:** todos os navios de ambos os lados dentro desse raio de 2 setores, **inclusive o próprio atacante** (distância 0), aliados e inimigos. O navio declarante recebe destaque visual diferente dos demais (ex.: contorno/ícone de “atacante”); os demais recebem o mesmo destaque de “será puxado”, com distinção aliado/inimigo pelos critérios de acessibilidade já usados no jogo.
- **Raio indicado a partir de cada navio candidato (risco apontado no relatório):** a UI não pode mostrar o raio de 2 setores apenas a partir do navio selecionado/atacante. Para **cada navio candidato** destacado (o atacante, cada aliado e cada inimigo visível dentro do raio), exibir individualmente: (a) a distância em setores até o setor de contato (0, 1 ou 2); (b) um indicador visual ancorado no próprio candidato — por exemplo, halo/arco/linha de chamada ou etiqueta “a N setores do contato” — deixando claro que ele está dentro do raio. Se o Diretor de Arte optar por desenhar também o arco de 2 setores ao redor do candidato, esse arco é **ilustrativo da distância dele ao contato**, não um segundo raio de captura. O texto de ajuda deve dizer: “O raio que puxa navios é sempre o do setor de contato (onde está o atacante); os marcadores em cada navio candidato mostram a distância de cada um até esse contato.” [PROPOSTA GD de apresentação; a obrigação funcional é que cada candidato tenha seu próprio indicador verificável, e não só o selecionado.]
- **Contadores por lado:** “Você leva N navios” e “Inimigo leva M navios”, contando **todos** os navios elegíveis de cada lado no raio (o atacante entra em N). O contador é o número de embarcações que a arena receberia, não o número de tipos/slots.
- **Regra de visibilidade em Neblina Densa (decisão recomendada do GD):** a prévia **não revela navios inimigos ocultos**. Em visão normal (3 setores), todo o raio de 2 setores de um navio aliado está visível, então os contadores são exatos. Em **Neblina Densa** (visão tática 1 setor), podem existir inimigos a 2 setores do atacante que estão ocultos e ainda assim serão puxados: a prévia destaca e conta apenas os navios visíveis e exibe o aviso “Pode haver navios inimigos ocultos no raio (Neblina Densa)”; não mostra a posição nem a quantidade dos ocultos. Se o jogador possuir Posto de Vigia/Vigia do Farol ativo, os inimigos revelados por esse efeito são visíveis e entram normalmente na contagem. (A alternativa de revelar todos os participantes alteraria a regra de visão tática; não é recomendada para o MVP — validar com Produtor e Arte.)
- **Mensagem de elegibilidade:** quando não houver inimigo a ≤ 1 setor, a prévia não aparece (não há Engajamento a declarar). Quando houver, mostrar contato, raio e contadores, mesmo que o jogador desista.

**Critérios de aceite:** ver tabela em §I.6.

### I.5 Requisitos de UI em alto nível (sem layout visual)

- **Camadas separadas:** F1 é uma sobreposição de células na Arena; F3 é uma sobreposição de raio/setores e marcadores de navios no Tabuleiro; F2 é um painel de texto/ícones. Nenhuma delas deve se sobrepor de forma bloqueante a cartões, botões de ação ou à pré-visualização de dano/LoS já existente. Posições, cores, tipografia, formas e dimensões são definidas pelo Diretor de Arte/UI no Guia de Arte.
- **Legibilidade:** cada camada deve ter legenda curta e possibilidade de ligar/desligar; usar redundância visual (padrão + cor + ícone/rótulo) para tipos de ameaça (tiro direto, Morteiro, fogo), para aliado/inimigo/atacante e para o contador; nunca depender só de cor (Guia de Arte §10).
- **F1 — desempenho e controle:** calcular por demanda, aproveitando cache do estado atual e invalidando a cada evento relevante; com até 5 inimigos × 12×12 células, o custo é baixo, mas o cálculo de LoS deve ser restrito a células dentro do alcance da arma correspondente. Se necessário, mostrar primeiro a união e calcular o isolamento por inimigo no clique/hover.
- **F2 — densidade:** painel compacto, rolável se necessário, com blocos recolhíveis quando houver muitos itens; não fechar ao interagir com o painel; não reproduzir texto longo além de resumo e tooltips; o mesmo componente deve servir a Tabuleiro e Arena, ocultando blocos irrelevantes à fase.
- **F3 — clareza:** contadores e rótulo do setor de contato devem ficar próximos do raio/do navio ativo, sem cobrir o botão “Engajar”; cada navio candidato precisa de seu próprio indicador de distância/raio em relação ao contato (não só o navio selecionado), com redundância visual (forma + rótulo, não só cor); quando o jogador cancelar/sair do destino, a camada some imediatamente; se a câmera mover, a marcação acompanha o tabuleiro (é ancorada em setores, não em pixels da tela).
- **Acessibilidade:** respeitar opções de escala de UI e “efeitos reduzidos” do Guia de Arte; manter contraste adequado; oferecer alternativa por teclado para F1 (botão focalizável) e para fechar F2 (`Esc`/botão); textos em pt-BR revisáveis.
- **Sem efeitos de jogo:** nenhum som/atraso/bloqueio pode ser disparado por abrir/fechar as camadas; não alterar o relógio de turno (quando existir em online) nem o tempo de decisão.

### I.6 Critérios de aceite

| ID | Componente | Dado / quando | Critério de aceite |
| :---: | :--- | :--- | :--- |
| **AC-I1** | F1 | Células de tiro direto | Para cada inimigo que ainda não ativou, toda célula com `distância ≤ alcance` e LoS válida (§5.7) está marcada; célula fora do alcance ou com LoS bloqueada por ilha/rochedo não está marcada para armas diretas; a fumaça bloqueia somente o Canhão Longo. |
| **AC-I2** | F1 | Morteiro | Células alcançáveis pelo Morteiro (alcance 8, ou 4 em Neblina Densa) aparecem cobertas pela união das áreas 3×3, sem exigir LoS; ilhas/rochedos e fumaça não removem a cobertura do Morteiro. |
| **AC-I3** | F1 | PA, armas e estados | Arma com custo > PA disponível do inimigo não gera ameaça; cada arma é considerada disponível para a próxima ativação; Sobrecarga não reduz o alcance de tiro; inimigo que já ativou nesta rodada não é incluído; ao iniciar nova rodada ele é recalculado. |
| **AC-I4** | F1 | Fogo e poças | Áreas 3×3 de fogo ativo existentes aparecem como perigo; poças apagadas aparecem como marcador, sem simular ignição futura; a camada não altera o estado do fogo nem a fórmula de dano. |
| **AC-I5** | F1 | Uso e legibilidade | Camada começa desligada; `V`/botão liga e desliga; filtro por inimigo mostra só a ameaça dele; estado vazio exibe mensagem; nenhuma célula marcada contradiz o validador real de alvo; funciona em 12×12 com 5 inimigos e em Neblina Densa (corte de alcance em 4). |
| **AC-I6** | F2 | Dados do painel | Para qualquer navio visível, todos os campos da tabela §I.3 refletem o estado real (Casco, Velame, PA, armas usadas/disponíveis, usos restantes, bônus, estados e durações); nenhum campo mostra valor estimado como se fosse definitivo; “usos restantes” de Reparo/Evasão coincidem com o motor de regras. |
| **AC-I7** | F2 | Visão e foco | No Tabuleiro, navio inimigo oculto pela visão tática não pode ser consultado nem aparece em lista; após revelação por Posto de Vigia/Vigia do Farol ou aproximação, o painel passa a funcionar; o painel não bloqueia seleção/movimento/tiro e fecha sem alterar estado. |
| **AC-I8** | F3 | Destaque e contadores | Com atacante no setor de contato, são destacados todos os navios (de ambos os lados) a ≤ 2 setores (Chebyshev), inclusive o atacante e aliados; navio a 3 setores não é destacado; contadores por lado batem com os navios elegíveis; setor de contato exibido é o do atacante; **cada navio candidato (não só o selecionado/atacante) tem seu próprio indicador de distância/raio até o contato**; nada é declarado sem confirmação explícita. |
| **AC-I9** | F3 | Neblina Densa e visão | Em visão normal, contadores são exatos (todo o raio de 2 está visível); em Neblina Densa, inimigos ocultos a 2 setores não são revelados nem contados, e o aviso aparece; com Posto de Vigia/Vigia do Farol ativo, os revelados entram na contagem. Cancelar o movimento remove a prévia sem alterar o estado. |
| **AC-I10** | Pacote | Opcionalidade e acessibilidade | Cada componente pode ser desligado individualmente nas Opções; preferência persiste na sessão/conta local; nenhum componente altera PA, dano, LoS, visão, turno, relógio ou condição de vitória; todas as camadas têm legenda/alternativa não dependente só de cor. |

### I.7 Impacto em escopo e MVP

- **Classificação:** aprovado pelo usuário para entrar no **MVP** como camada de interface; **não é regra nova** e não deve alterar o balanceamento, a duração-alvo nem a fórmula da §5.4. O risco de escopo é de UI/engenharia, não de design de combate.
- **Ordem recomendada de implementação:** (1) **F3** (menor custo, maior impacto em erro de engajamento; usa o grid e a visão já existentes); (2) **F2** (painel de leitura, reutiliza dados do motor; depende de definir quais campos são públicos por fase); (3) **F1** (maior custo de cálculo/visual; começar pela união de tiro direto + Morteiro + fogo ativo, com filtro por inimigo; se o cronograma apertar, simplificar a apresentação sem remover a função).
- **Custo qualitativo (alinhado ao relatório):** F3 baixo–médio; F2 médio–baixo; F1 médio. Sem novos assets de embarcação/cenário; o Diretor de Arte define tratamento visual de sobreposições, ícones e painel; o Programador implementa consultas ao mesmo estado/tabelas de regras.
- **Fora de escopo do MVP (não aprovado):** prever movimento/rota inimiga, prever a jogada da IA, recomendar alvo, automatizar ações, histórico de rodadas, exportação de dados, overlays em 3D ou em tabuleiro; qualquer outra ideia do relatório que não F1–F3 permanece fora (backlog pós-MVP).
- **Métricas de acompanhamento:** ver §G.2 (erros de engajamento com F3; compreensão; vontade de repetir). Se as camadas aumentarem a duração ou reduzirem compreensão, primeiro ajustar padrões de exibição antes de remover funcionalidade aprovada.

---

## J. Farol do Arquipélago — Ponto de Controle

> **Origem e status:** Ideia 5 do relatório `IDEIAS_ENRIQUECIMENTO_GAMEPLAY.md`, **aprovada pelo usuário** para incorporação ao GDD (via Orquestrador). A regra-núcleo aprovada é: setor fixo do Farol no mapa, que não é carta de missão; no início da rodada, se apenas um jogador tiver pelo menos um navio no setor do Farol, ele recebe o efeito **Vigia do Farol** até o início da próxima rodada (todas as embarcações inimigas e seus movimentos ficam visíveis); com navios dos dois lados ou nenhum, ninguém recebe. Classificação de origem: **MVP opcional / pós-MVP**. Quantidade/localização, ordem de verificação, interações, casos de borda, critérios de aceite e notas de produção são **detalhamento [PROPOSTA GD]**, sujeitos a validação e playtest.

### J.1 Nomes e resolução da colisão de terminologia

| Conceito | Nome oficial a partir da v1.2 | O que é |
| :--- | :--- | :--- |
| Missão secundária (carta) | **Posto de Vigia** | Uma das 4 missões do tabuleiro; ao ser coletada, revela a posição e os movimentos da frota inimiga por 2 rodadas completas a partir da rodada seguinte à coleta; não é consumida em arena. Continua existindo como antes. |
| Marco fixo do mapa | **Farol do Arquipélago** | Setor fixo (não é missão, não é carta) que pode ser ocupado e disputado; fonte do efeito Vigia do Farol. Substitui, na v1.2, qualquer leitura de “Farol” como nome da missão. |
| Efeito do marco | **Vigia do Farol** | Efeito temporário recebido pelo único jogador com navio(s) no setor do Farol no início da rodada; revela embarcações inimigas e seus movimentos até o início da próxima rodada. |

- **Regra de escrita:** a missão é sempre chamada “Posto de Vigia” (sem “/Farol”); o marco é sempre “Farol do Arquipélago”; o efeito é sempre “Vigia do Farol”. Onde a v1.1 dizia “Posto de Vigia/Farol” para a missão, leia-se “Posto de Vigia”. O Apêndice mantém o texto histórico da v1.0 e a nota de que os nomes ativos são os desta tabela.
- **Interface:** o rótulo “Farol” sozinho deve ser evitado para a missão; usar o ícone/nome “Posto de Vigia” para a missão e “Farol do Arquipélago” para o setor. A ajuda contextual explica a diferença em uma linha: “Posto de Vigia é uma missão temporária; o Farol do Arquipélago é um setor do mapa que dá visão enquanto controlado.”

### J.2 O que é o Farol do Arquipélago

- **Quantidade:** exatamente **1 Farol por mapa/partida** (não por jogador).
- **Localização:** **setor central do tabuleiro 9×9 — linha 5, coluna 5** (1-indexado a partir do canto superior esquerdo do grid estratégico). Vale para os 3 layouts do MVP e, se o módulo for levado aos mapas pós-MVP, também para os mapas 2–5. O centro é fixo; os layouts continuam variando ilhas, recifes, enseadas e neblina ao redor.
- **Características do setor:** é **navegável**, sem custo extra de movimento, sem dano de recife/banco por si só, **não bloqueia LoS** e não conta como ilha/rochedo. O Farol é um marco costeiro/rochoso baixo dentro do setor (torre em atol/rocha), e não uma peça que torne o setor intransponível. Se o layout original previa ilha, recife ou outro obstáculo no centro, o centro é substituído pelo setor do Farol (mar navegável com o marco); os demais setores não mudam.
- **Não é missão:** não é sorteado, não ocupa vaga entre as 2–3 missões ativas, não é coletado ao terminar ativação e não é descartado como missão. **O setor do Farol não recebe spawn de missão** na v1.2 [PROPOSTA GD] (reserva de leitura; se um mapa customizado futuro colocar missão ali, os dois coexistem e a coleta não interfere no controle).
- **Posicionamento inicial:** o Farol é um local do mapa, não um navio; não conta como embarcação para nenhum efeito. Navios podem começar, passar, parar ou terminar a ativação no setor, respeitando as regras normais de movimento e terreno.
- **Não altera o grid:** continua um tabuleiro 9×9 setores; o Farol não cria uma nova unidade/peça jogável nem muda a arena 12×12 herdada do setor de contato.

### J.3 Regra de controle — Vigia do Farol [PROPOSTA GD]

**Ordem no início da rodada (proposta de operacionalização):** no início de cada rodada, antes do primeiro turno de jogador, na sequência:
1. a Tempestade avança/instala-se conforme §4.5 (na rodada 8, o anel externo vira Tempestade; nas seguintes, avança 1 anel);
2. missões são geradas, se houver vaga (§4.3);
3. o efeito Vigia do Farol vigente é encerrado; o controle do Farol do Arquipélago é verificado e o novo efeito é concedido ao jogador elegível;
4. começa o turno do primeiro jogador da rodada.

**Verificação de controle (uma vez por rodada):**
- Contar os navios vivos de cada jogador no setor do Farol no momento da verificação (navios em arena não existem nesse instante, pois a arena se resolve dentro do turno e os sobreviventes retornam ao tabuleiro antes do fim do turno).
- Se **exatamente um jogador** tem ≥ 1 navio no setor → esse jogador recebe **Vigia do Farol**. Ter 2 ou mais navios no setor não dá efeito múltiplo nem duração extra.
- Se **os dois jogadores** têm ≥ 1 navio no setor → ninguém recebe (contestado).
- Se **nenhum** jogador tem navio no setor → ninguém recebe.
- **Sem memória de posse:** não existe “dono anterior” nem bônus por tempo de permanência; a verificação é refeita do zero a cada rodada.

**Duração e momento de aplicação:**
- O efeito vale do momento da concessão **até o início da próxima rodada** (verificação seguinte), cobrindo todos os turnos da rodada em curso.
- No início da próxima rodada, o efeito anterior termina (o antigo controlador perde a visão) e o controle é reavaliado; se a mesma condição persistir, o mesmo jogador recebe novamente.
- O efeito **não é consumido por arena**; se uma arena ocorrer durante a rodada, o controle não é reavaliado e o efeito continua valendo para o restante da rodada no tabuleiro.
- O efeito é de **informação**; não concede PA, dano, defesa, movimento, pontos de vitória nem qualquer modificador numérico de combate.

**O que “Vigia do Farol” revela exatamente:**
- **Posição atual** de todas as embarcações inimigas no tabuleiro, em qualquer setor, ignorando distância e **Neblina Densa**.
- **Movimentos realizados** pelas embarcações inimigas no tabuleiro durante a rodada, conforme acontecem (origem → destino de cada deslocamento, incluindo entrada/saída do Farol). “Movimento” significa deslocamento efetivamente executado; não revela plano futuro, caminho pretendido, alcance de movimento potencial, escolha de arma, alvo, bônus ocultos ou conteúdo de mãos/planos.
- O efeito não revela nada além do que a própria Mesa Aberta (§I.3) mostraria para um navio visível; a diferença é que ele **torna visível** o que a visão tática normal ocultaria.
- O efeito é do **jogador** (não de um navio específico): o controlador vê todos os inimigos e seus movimentos na interface enquanto durar o efeito. Em partida online, cada cliente renderiza apenas a própria visão.

### J.4 Interações com regras existentes

| Regra / elemento | Como interage com o Farol do Arquipélago e Vigia do Farol |
| :--- | :--- |
| **Visão tática normal (3 setores; 1 em Neblina Densa)** | Continua válida e inalterada para o que o jogador vê. Durante o efeito, a visibilidade é a **união** da visão tática normal com a revelação global do Farol: um navio inimigo é exibido se estiver na visão normal **ou** se o jogador controlar o efeito. Ao terminar o efeito, inimigos fora da visão tática normal voltam a ficar ocultos e seus movimentos deixam de ser exibidos. |
| **Neblina Densa** | Enquanto o jogador tem Vigia do Farol, ele vê todos os navios e movimentos inimigos mesmo em Neblina Densa (o efeito prevalece sobre a visão de 1 setor). O Farol **não remove** a Neblina Densa para outros efeitos: ela continua valendo para a visão tática de quem não controla, para o alcance máximo de armas na arena (4 células) e para a prévia de engajamento de quem não vê os ocultos. Se o efeito terminar, a visão volta a 1 setor. |
| **Tempestade (§4.5)** | Se o setor do Farol estiver sob Tempestade no momento da verificação, o Farol está **apagado/submerso** e **ninguém recebe Vigia do Farol** naquela rodada (o efeito anterior termina normalmente no início da rodada). O setor continua sendo Tempestade para todos os fins: navio que termina ativação ali sofre 10 de dano ao Casco ignorando Armadura/Defesa/Brace; missões não surgem ali. No tabuleiro 9×9, o centro só é atingido na rodada 12, quando todo o mapa já está em Tempestade; a regra existe para mapas futuros com Tempestade que atinja o centro antes e para clareza de interação. |
| **Missão Posto de Vigia** | Efeitos **independentes e não excludentes**. A missão continua com sua regra própria: ao ser coletada, o bônus fica vinculado ao navio coletor e revela posição e movimentos da frota inimiga por 2 rodadas completas a partir da rodada seguinte à coleta; não é consumido em arena. Se o mesmo jogador tiver Posto de Vigia e Vigia do Farol ao mesmo tempo, a visibilidade é a **união** dos dois — não há bônus numérico, duplicação de contadores nem extensão de duração por “somar” efeitos. Cada efeito expira pelo seu próprio relógio. Controlar o Farol não coleta, substitui, consome nem acelera a missão Posto de Vigia; coletar a missão não dá controle do Farol. |
| **Missões em geral / spawn** | O Farol não conta como missão ativa; o setor do Farol não entra no sorteio de spawn de missões (v1.2, proposta GD). Missões em setores de Tempestade continuam descartadas pela regra normal; o Farol não é missão e não é “descartado”. |
| **Engajamento / Arena** | O Farol é um setor do tabuleiro como outro qualquer para movimento e para declarar/sofrer Engajamento (inclusive o setor de contato pode ser o do Farol, se houver inimigo a ≤ 1 setor). A arena herda o bioma e os obstáculos do setor de contato; o Farol não altera o campo 12×12 nem a LoS dentro da arena. Vigia do Farol não mostra intenções dentro da arena e não é consumido por ela. |
| **Prévia de Engajamento (F3, §I.4)** | Para o jogador que controla o Farol, todos os inimigos estão visíveis, então a prévia destaca e conta todos os inimigos no raio de 2 setores (inclusive os que estariam ocultos pela Neblina Densa). Para o jogador que não controla, a prévia segue a regra de visão dele (com o aviso de possíveis ocultos em Neblina Densa). O Farol não revela ocultos para quem não o controla. |
| **Mapa de Ameaça (F1) e Mesa Aberta (F2)** | F1 é da Arena e não é afetado pelo Farol. F2 mostra “Vigia do Farol: ativo” e permite consultar os navios que o efeito revela; em Tabuleiro, continua sem mostrar navios ocultos para quem não tem o efeito. |
| **Reparo de Emergência e persistência** | O Farol não cura, não repara e não interfere em Casco, Velame, bônus de missão ou usos de Reparo. |

### J.5 Casos de borda — sair, afundar, contestar

- **Navio controlador sai do setor durante a rodada (por movimento ou empurrão futuro):** o efeito **não é cancelado** antes do início da próxima rodada; o jogador continua vendo os inimigos e movimentos até a próxima verificação. No início da próxima rodada, se não tiver navio no setor, perde o efeito (salvo se voltar antes da verificação).
- **Navio controlador afunda durante a rodada (por Tempestade, arena ou outro efeito):** o efeito permanece até o início da próxima rodada, quando então é reavaliado sem aquele navio. Se outro navio do mesmo jogador estiver no setor na verificação seguinte, o jogador mantém o efeito; se não, perde.
- **Oponente entra no setor durante a rodada:** a contestação só produz efeito na **próxima verificação**. Até lá, o controlador anterior mantém Vigia do Farol; no início da próxima rodada, com navios dos dois lados, ninguém recebe.
- **Os dois lados têm navios no momento da verificação:** ninguém recebe naquela rodada; o efeito do controlador anterior termina no início da rodada. Se um lado retirar seus navios durante a rodada, isso só será considerado na verificação seguinte.
- **Navios aliados múltiplos no setor:** sem efeito extra; o lado é tratado como “presente” uma única vez.
- **Navio com Velame 0 no setor:** continua sendo navio vivo no setor e conta para o controle (não se move, mas pode ser contestado/afundado).
- **Farol em rodada 12 / sob Tempestade:** na verificação, ninguém recebe (J.4); o efeito do controlador anterior termina; permanecer no setor sofre o dano normal de Tempestade ao terminar a ativação.
- **Fim de partida no meio da rodada:** se a partida terminar, o efeito e o Farol deixam de importar; não há pontuação de controle no resultado do MVP.

### J.6 Interface e feedback (alto nível, sem layout visual)

- No **Tabuleiro**, o setor do Farol deve exibir seu estado de forma legível: **neutro** (nenhum lado ou empate momentâneo), **controlado por jogador A** ou **controlado por jogador B** (com indicação de qual lado é o jogador local), e **contestado** (navios dos dois lados no setor). O HUD deve mostrar o efeito ativo para o controlador e “até o início da próxima rodada”; para o não controlador, mostrar que o oponente controla (o controle é público), sem revelar o que só o efeito do oponente mostra.
- **Revelação:** os inimigos revelados por Vigia do Farol devem ser exibidos como navios plenamente interativos para consulta (F2). O Guia de Arte pode distinguir visualmente “visto pela visão normal” × “visto pelo Vigia do Farol” (ex.: marca sutil), mas a ausência de distinção não pode causar leitura errada de regra. Quando o efeito expira, os ocultos somem da tela e seus movimentos deixam de ser mostrados.
- **Movimentos:** durante o turno inimigo, o deslocamento de cada navio inimigo visível pelo efeito deve ser perceptível no tabuleiro (animação/rastro/registro breve já existente), sem exigir abrir log para acompanhar. Em partidas com efeito ativo, o log pode registrar “Vigia do Farol: navio X moveu de A para B” [PROPOSTA GD].
- **Acessibilidade:** estado do Farol e controle não podem depender só de cor (usar também símbolo/rótulo, ex.: “controlado por você”, “contestado”); o brilho/feixe do Farol deve respeitar “efeitos reduzidos”; não cobrir grid, HUD de PA nem seleção.
- **Ajuda contextual:** explicar a diferença Posto de Vigia × Farol do Arquipélago × Vigia do Farol em tooltip curto; quando o efeito for concedido/perdido, registrar no log.

### J.7 Critérios de aceite

| ID | Critério de aceite |
| :---: | :--- |
| **AC-J1** | Existe exatamente 1 Farol por mapa, no setor central (linha 5, coluna 5) do tabuleiro 9×9, navegável, sem custo extra, sem bloquear LoS e sem dano por si só; o layout não coloca ilha/recife intransponível nesse setor. |
| **AC-J2** | O Farol não é missão: não entra na contagem de 2–3 missões ativas, não é sorteado como missão, não é coletado ao terminar ativação e não é descartado por Tempestade; o setor do Farol não recebe spawn de missão. |
| **AC-J3** | No início da rodada, se exatamente um jogador tem ≥ 1 navio no setor do Farol (e o setor não está em Tempestade), só ele recebe Vigia do Farol; se ambos têm, nenhum recebe; se nenhum tem, nenhum recebe; múltiplos navios do mesmo lado não acumulam. |
| **AC-J4** | Vigia do Farol revela a posição atual de todas as embarcações inimigas no tabuleiro e cada movimento por elas executado no tabuleiro durante a rodada, inclusive em Neblina Densa, sem revelar planos, alcance futuro, alvos ou bônus ocultos. |
| **AC-J5** | O efeito dura até o início da próxima rodada, é reavaliado nessa verificação e não é cancelado antes disso se o navio controlador sair ou afundar durante a rodada; o antigo controlador perde o efeito no início da rodada seguinte quando não há novo controle. |
| **AC-J6** | O efeito não é consumido por arena; a arena não é alterada; ao fim do efeito, inimigos fora da visão tática normal voltam a ficar ocultos. |
| **AC-J7** | Em Neblina Densa, o controlador do Farol vê todos os inimigos/movimentos; quem não controla continua com visão de 1 setor, alcance máximo de arma 4 na arena e aviso de F3 sobre possíveis ocultos; a Neblina não é removida para outros fins. |
| **AC-J8** | Se o setor do Farol está em Tempestade na verificação, ninguém recebe Vigia do Farol; o setor continua aplicando o dano de Tempestade a quem termina ativação ali; o efeito anterior termina no início da rodada. |
| **AC-J9** | Posto de Vigia e Vigia do Farol são independentes: cada um dura seu próprio prazo; se ambos estão ativos para o mesmo jogador, a visibilidade é a união, sem bônus numérico nem extensão de duração; controlar o Farol não coleta nem consome a missão. |
| **AC-J10** | A interface mostra o estado do Farol (neutro/controlado/contestado), o efeito ativo e sua expiração; a ajuda contextual distingue os três nomes; em hotseat/online, cada jogador só recebe a revelação a que tem direito; a IA demonstra controle/contestação quando o módulo está ativo. |

### J.8 Classificação de MVP e justificativa de escopo

**Decisão recomendada do GD: MVP opcional.** O Farol do Arquipélago é uma funcionalidade **opcional e desligável**, implementada como flag de mapa/partida, e só deve entrar nos 3 layouts do Arquipélago do Farol **depois** de o loop base e o Pacote Leitura Tática (§I) estarem estáveis. Se o orçamento de um estúdio de 1–3 pessoas apertar, ele é o primeiro corte de escopo desta versão e passa para pós-MVP sem retrabalho do loop (a regra fica pronta em §J).

- **Por que não é obrigatório no MVP:** o loop base fecha sem ele (missões + Tempestade + engajamento); o Farol adiciona um ponto de controle territorial e informação, mas não é necessário para validar montagem, tabuleiro, arena, PA/Brace/LoS ou o combate. O relatório o classifica como “MVP opcional / pós-MVP”, com esforço médio.
- **Custo/escopo se aprovado para o MVP:** baixo em regras (1 verificação por rodada, 1 setor fixo, 1 efeito de visão), reusa o módulo de arte de farol já existente; porém exige: integração com a função de visão/ocultação (incluindo movimentos), estado e indicador no HUD, exclusão do spawn de missões, heurística de IA para controlar/contestar, testes de borda com Tempestade/Neblina/Posto de Vigia/F3 e atualização do Guia de Arte (ícone/estado do marco × missão). Sem novos custos/PA/slots/armas.
- **Condição de entrada:** o módulo só é considerado pronto para o MVP se todos os critérios AC-J1 a AC-J10 passarem e o playtest não mostrar aumento da duração mediana além da meta de 20–35 min nem queda de compreensão; caso contrário, cortar para pós-MVP.
- **Se aprovado para entrar no MVP e implementado:** recomendação do GD é que venha habilitado por padrão nos 3 layouts do Arquipélago do Farol (com opção de desligar em Opções/partida), e explicado no tutorial contextual/ajuda. “Opcional” qualifica a decisão de escopo (pode ser cortado para pós-MVP sem afetar o loop), não o estado dentro de uma partida em que o módulo foi implementado; ainda assim, a flag de desligar deve existir para testes A/B e para jogadores que prefiram o tabuleiro sem o marco. Validar com Produtor e Diretor de Arte.

### J.9 Riscos e mitigações

| Risco | Impacto | Mitigação / sinal de alerta |
| :--- | :--- | :--- |
| **Camping no Farol** | Um navio parado no centro poderia controlar a informação por muitas rodadas sem risco, tornando a partida previsível e desincentivando a disputa. | Localização central (disputável por ambos); efeito apenas informativo (sem PA/dano/defesa); contestação por qualquer navio inimigo nega o efeito a ambos; Tempestade atinge o centro na rodada 12 (e pode atingir antes em mapas futuros); controlar consome um navio que deixa de coletar missão/engajar. Monitorar % de rodadas controladas e contestações (§G.2); se o camping dominar, validar primeiro ajustes de posição/relógio com o Produtor, sem alterar a regra-núcleo às escondidas. |
| **Custo de IA** | O bot precisa perceber que vale desviar um navio para o centro e quando contestar; heurística complexa aumentaria o custo. | Heurística simples em §J.10 (não aprender; sem lookahead): valorizar o Farol se estiver a ≤ 2 setores e se não houver missão/engajamento mais prioritário; manter um navio no setor quando já controla; contestar se conseguir chegar com um navio e o custo de oportunidade for baixo. Aceitar que o bot não joga “como humano” no início. |
| **Força da informação em Neblina Densa** | Ver toda a frota inimiga em mapa de neblina pode ser muito forte e mudar o equilíbrio do mapa. | Efeito temporário (1 rodada), simétrico, exige ocupar o centro e pode ser negado por contestação; a Neblina continua valendo para alcance na arena e para quem não controla; medir a taxa de controle e a duração das partidas em playtest; se necessário, o módulo permanece opcional/desligado. |
| **Colisão de nomes e confusão visual** | “Posto de Vigia / Farol” × “Farol do Arquipélago” × “Vigia do Farol” pode confundir o jogador e a arte. | Renomeação oficial em §J.1; ajuda contextual de uma linha; ícones distintos (marco de mapa × missão); textos da UI e do Guia de Arte revisados pelo Diretor de Arte; testes de compreensão em playtest. |
| **Vazamento de informação em hotseat/online** | Renderizar a revelação do Farol para o jogador errado (hotseat) ou duplicar estado entre clientes (online) pode vazar informação ou divergir. | Cada visualização aplica a visão do jogador dono do efeito; em hotseat, seguir a mesma regra de visão do jogador do turno/efeito já usada para a visão tática; online, estado do controle é público e sincronizado, renderização da revelação é local; testes de aceite específicos. |
| **Escopo e retrabalho de arte** | Adicionar estado de controle, feixe e ícones pode gerar retrabalho se o Guia de Arte não for atualizado. | Tratar o Farol como módulo opcional; reusar o módulo de farol existente; arte só finaliza depois da validação do Produtor e do Diretor de Arte; se cortado para pós-MVP, nenhum asset novo obrigatório no MVP. |

### J.10 Notas para o Programador [PROPOSTA GD]

- **Dados do mapa:** `farol_setor = (5,5)` (1-indexado) fixo para o tabuleiro 9×9; incluir em dados de mapa/layout, não hard-coded em regra; ao carregar layout, garantir que o centro é navegável (sobrescrever obstáculo/recife/ilha) e que o sorteio de missões exclui esse setor. Se o módulo estiver desligado, o setor volta ao terreno normal do layout.
- **Ordem do início de rodada:** executar Tempestade → spawn de missões → verificação do Farol → primeiro turno. Expor uma função única `iniciar_rodada()` que faça a ordem e registre no log.
- **Estado:** `controle_farol = {nenhum | jogador_0 | jogador_1}` recalculado a cada início de rodada: contar navios vivos por lado no setor; se apenas um lado tem ≥ 1 e o setor não está em Tempestade → esse lado; caso contrário → nenhum. `vigia_farol_ativo` = `controle_farol`; zerar/renovar antes de conceder. Não persistir entre partidas.
- **Visibilidade:** função de visão por jogador (para renderização e para F2/F3) = `visao_tatica_normal(jogador) ∪ (se controle_farol == jogador então todos os navios inimigos)`. Para movimentos, enquanto `controle_farol == jogador`, todo deslocamento de navio inimigo no tabuleiro entra no log/efeito de movimento visível; ao término do efeito, não reexibir movimentos antigos de navios fora da visão normal. Em hotseat/online, calcular por jogador; nunca enviar/renderizar para o cliente errado a lista de navios ocultos (online: estado do Farol público, lista de posições ocultas só para o controlador; ou enviar tudo e filtrar no cliente apenas se o modelo de segurança do jogo permitir — decisão do Arquiteto).
- **Persistência e arena:** a verificação não roda durante a arena; sobreviventes voltam ao mesmo setor; se um navio controlador afundar/sair na rodada, `controle_farol` permanece até a próxima chamada de `iniciar_rodada()`. O efeito não é consumido por arena.
- **Interação com Posto de Vigia:** manter dois flags independentes (`posto_vigia_*` com expiração própria por 2 rodadas; `vigia_farol_ativo` por 1 rodada). A visão é a união; não somar bônus nem alterar contadores; não consumir um ao ativar o outro. A coleta da missão continua igual.
- **Tempestade:** consultar o mesmo conjunto de setores em Tempestade usado para dano/descartes; se contém `(5,5)`, o controle não é concedido. Não criar exceção de dano no Farol: se o setor é Tempestade, navio que termina ativação ali sofre 10 de dano normalmente.
- **IA:** adicionar ao avaliador de objetivos do bot no tabuleiro um item “Farol” com prioridade menor que missão imediatamente coletável e engajamento vantajoso: se o bot não controla e pode terminar o movimento no setor com um navio (respeitando Velame/terreno/custo), considerar; se já controla, manter ao menos um navio no setor até o próximo início de rodada, salvo ameaça clara de perda; se o oponente controla e o bot pode chegar ao setor com custo baixo, contestar (empate nega o efeito). Heurística sem busca profunda; validar que o bot não ignora o Farol nem sacrifica a frota por ele.
- **Testes unitários/de integração:** cobrir AC-J1 a AC-J9 com cenários determinísticos: só A; só B; ambos; nenhum; múltiplos do mesmo lado; sair; afundar; entrar durante a rodada; Tempestade no centro; Posto de Vigia coexistente; Neblina Densa; F3 com/sem controle; início de rodada/ordem; hotseat com visões diferentes. Testar com seed fixa.
- **Log:** registrar concessão/perda (“Vigia do Farol: jogador X controla o Farol até o início da rodada N+1”; “Farol contestado: ninguém recebe”) e movimentos de inimigos sob efeito, para depuração e transparência.

### J.11 Notas para o Artista [PROPOSTA GD]

- **Reaproveitar** o módulo de farol existente (torre/lampião) no setor central, legível de cima na projeção isométrica; o setor deve parecer **navegável** (água ao redor, rocha/atol baixo), sem parecer ilha intransponível nem bloquear a leitura da grade.
- **Estados visuais:** neutro, controlado pelo lado A (Corsários), controlado pelo lado B (Bucaneiros) e contestado (navios dos dois lados). Usar cor + forma/símbolo + rótulo (acessibilidade §10 do Guia de Arte); o feixe/luz do farol pode comunicar “Vigia do Farol ativo” e deve respeitar a opção de efeitos reduzidos. Posição, cores, tipografia e tamanho são decisão do Diretor de Arte.
- **Distinção da missão:** o marcador da missão **Posto de Vigia** não deve usar um farol idêntico ao marco do mapa; sugerir ícone próprio de posto de vigia/sinalização (ex.: mirante, semáforo, bandeira) e nome “Posto de Vigia” na UI. O Apêndice e o Guia de Arte precisam ser alinhados pelo Diretor de Arte (o Guia de Arte não é editado por este GDD).
- **Movimento revelado:** se o Guia de Arte previr, um rastro/realce sutil nos navios inimigos vistos pelo Vigia do Farol e animação de deslocamento já existente; não é necessário VFX novo obrigatório para o MVP opcional. Nada de layout visual prescrito aqui.
- **Prioridade de arte:** como o Farol é MVP opcional, os assets de estado/feixe entram depois dos assets obrigatórios do MVP e do Pacote Leitura Tática; se o módulo for cortado para pós-MVP, não bloquear a arte do MVP.

---

## K. Reparo de Emergência — consistência recomendada

> **Natureza desta seção:** decisão de **consistência editorial e de regra recomendada pelo GD**, motivada pelo achado registrado no relatório `IDEIAS_ENRIQUECIMENTO_GAMEPLAY.md` (nota metodológica) e pela necessidade de o texto não dizer duas coisas diferentes. **Não é uma decisão do usuário** nem uma nova regra aprovada; é uma **[PROPOSTA GD] sujeita à validação do Produtor** antes de qualquer balanceamento de cura. Custo (5 pts), PA (2) e efeito (15 de Casco) permanecem exatamente como na v1.0/v1.1.

### K.1 O problema encontrado na v1.1

A v1.1 dizia, em dois lugares, coisas que podiam ser lidas como regras diferentes:

| Local na v1.1 | Texto original | Leitura possível |
| :--- | :--- | :--- |
| §5.5 — tabela de equipamentos | “Limite: 1 uso por navio por batalha.” | 1 uso por navio na **partida inteira** (se “batalha” = partida) ou 1 uso por **encontro/arena**. |
| §6 — tabela de progressão | “Reparo de Emergência \| 1 uso por batalha \| Reseta ao entrar numa nova arena.” | 1 uso por **arena**, redefinido a cada nova arena. |
| §5.6 — fim da arena | “usos de Reparo e cargas de Brace são zerados.” | Os usos são zerados ao sair da arena, sem dizer quando voltam. |
| §2.3 — fluxo completo | “usos de Reparo resetam/expuram conforme §6.” | Remetia à tabela da §6, que fala em resetar ao entrar em nova arena. |

A ambiguidade muda o valor do item: **1 uso por partida** torna o Reparo de Emergência uma cura única e frágil, enquanto **1 uso por arena** o torna um recurso recorrente de vários combates, mais alinhado à fantasia de navio avariado que sobrevive de arena em arena. O relatório pede que o GD fixe uma leitura antes de balancear cura.

### K.2 Interpretação recomendada [PROPOSTA GD]

**Recomendação do GD:** adotar **1 uso por navio por arena (por “batalha” = encontro na arena), redefinido ao entrar em uma nova arena**. Em outras palavras:

- Cada navio pode usar **Reparo de Emergência no máximo 1 vez em cada arena** em que participar.
- O uso é **redefinido quando o navio entra em uma nova arena** (inclusive se for a mesma arena em outro momento da partida, pois cada abertura de arena é um novo encontro).
- Se o navio não usar o Reparo naquela arena, o uso não “acumula” para arenas futuras: continua valendo no máximo 1 por arena.
- O uso **não é recuperado por passar rodadas no tabuleiro, coletar Posto de Vigia ou controlar o Farol do Arquipélago**. Só uma nova entrada em arena redefine o limite.
- Se o navio usar o Reparo e sobreviver à arena, ele **não poderá usar novamente na mesma arena**; na arena seguinte, sim. Se afundar, o item sai de jogo com o navio.
- O Reparo continua sendo **ação de arena**: custa 2 PA, recupera 15 de Casco sem exceder o máximo e não pode ser usado fora da arena (não há uso no tabuleiro).
- **Terminologia:** nesta seção, “batalha” deixa de ser sinônimo de “partida”; “partida” = do início ao fim do duelo; “arena”/“batalha” = cada encontro tático aberto por Engajamento; “rodada” = rodada do tabuleiro ou do ciclo de arena conforme o contexto.

**Por que esta leitura (e não 1 uso por partida):**

1. **Coerência interna:** a §6 sempre foi explícita (“Reseta ao entrar numa nova arena”); a §5.5 usava “batalha” de forma coloquial. A leitura por arena preserva o texto e a intenção mais específica da tabela de progressão.
2. **Valor compatível com o custo:** 5 pts e 2 PA por 15 de Casco, uma vez por arena, é um seguro tático recorrente, mas não gratuito: consome PA que poderia ser Brace, tiro ou movimento em cada arena.
3. **Não cria cura infinita:** o limite continua sendo 1 uso por arena; não há regeneração entre arenas dentro da mesma arena, e o Casco máximo continua sendo o teto. A persistência de Casco entre arenas continua fazendo sentido (§H.1).
4. **Não altera o loop:** em nada muda PA, custo, efeito, persistência de Casco/Velame, Brace ou a regra de fim de arena.

**Se o Produtor preferir 1 uso por partida:** será necessário alterar a §6 (coluna “Resetado quando”) para “não reseta entre arenas; 1 uso por navio por partida” e revisar §H.1, G.1 e os textos derivados. Esta seção registraria a decisão contrária e o GDD deixaria de recomendar o reset por arena. **Até validação em contrário, o GDD adota a redação coerente com a recomendação acima.**

### K.3 Redação ajustada nos pontos afetados

| Ponto | Redação v1.2 | Observação |
| :--- | :--- | :--- |
| §2.3, passo 6 | “PA, Brace, Evasão e Sobrecarga resetam/expuram conforme §6; o uso de Reparo de Emergência é redefinido ao entrar em uma nova arena (§6, §K).” | O uso não é “zerado para sempre” ao sair da arena; é redefinido na próxima entrada. |
| §5.5, linha do item | “Recupera 15 de Casco (sem exceder o máximo). Limite: 1 uso por navio por batalha (arena), redefinido ao entrar em uma nova arena — ver §K.” | Custo 5, PA 2 e efeito 15 inalterados. |
| §5.6, fim da arena | “Bônus de combate usados são consumidos; cargas de Brace são zeradas; o uso de Reparo de Emergência é redefinido ao entrar em uma nova arena (§K).” | Substitui “usos de Reparo e cargas de Brace são zerados”. |
| §6, linha do Reparo | “Não (recurso de arena; ver §K) \| 1 uso por navio por batalha (arena); o uso é redefinido ao entrar em uma nova arena.” | Mantém a coluna “Persiste entre arenas?” como “Não”. |
| §H.1 | “Apenas o Reparo de Emergência recupera Casco (15, 1 uso por navio por batalha — arena —, redefinido ao entrar em nova arena; ver §K).” | Recomendação de dano persistente alinhada. |
| §G.1 | “Reparo de Emergência recupera 15 e é 1 uso por navio por batalha (arena), redefinido ao entrar em nova arena (§K).” | Critério de aceite de persistência. |
| §F (glossário) | Verbete “Reparo de Emergência” com a mesma redação. | Evita leitura divergente no glossário. |

### K.4 Critérios de aceite (recomendação, sujeitos a validação)

- **AC-K1:** Um navio que usa Reparo de Emergência em uma arena não consegue usá-lo uma segunda vez na mesma arena, mesmo com PA sobrando e Casco abaixo do máximo.
- **AC-K2:** Ao entrar em uma nova arena, um navio sobrevivente que já usara o Reparo na arena anterior volta a ter 1 uso disponível; um navio que não usara também tem 1 uso (não acumula 2).
- **AC-K3:** Passar rodadas no tabuleiro, coletar Posto de Vigia ou controlar o Farol não devolve uso de Reparo; somente nova entrada em arena redefine o limite.
- **AC-K4:** Custo 5 pts, 2 PA e recuperação de 15 de Casco (sem exceder o máximo) são idênticos aos da v1.1; a UI (Mesa Aberta) mostra “Reparo de Emergência 0/1 ou 1/1 nesta arena”, coerente com o motor.
- **AC-K5:** Um navio afundado não retorna nem recupera uso; a nova partida recomeça com a montagem de 100 pts e o item, se comprado, com 1 uso por arena.

### K.5 Pontos para validação do Produtor

1. Confirmar a interpretação **1 uso por arena** (recomendada) ou **1 uso por partida**; esta é a única decisão de regra desta seção e está pendente.
2. Confirmar a terminologia “batalha = arena” nos textos de ajuda e na UI; se preferir, substituir “batalha” por “arena” em todas as ocorrências da §5.5 e do glossário.
3. Confirmar que o uso só é permitido dentro da arena (não no tabuleiro) — leitura já implícita na v1.1 por ser equipamento/habilidade de arena.
4. Após a decisão, rodar playtest de cura com a métrica de duração e de “bola de neve” (§G.2) antes de alterar custo, PA ou valor de cura.

---

## L. Histórico de mudanças v1.1 → v1.2

### L.1 Origem de cada mudança

| Origem | O que entrou na v1.2 | Onde |
| :--- | :--- | :--- |
| **Aprovado pelo usuário** | **Ideia 3 — Pacote Leitura Tática:** F1 Mapa de Ameaça, F2 Mesa Aberta, F3 Prévia de Engajamento. Aprovada para incorporação ao GDD; a operacionalização é detalhamento do GD. | §A.5; §C.4; §D.2; §D.4; §D.5; §F; §G.1–G.3; §I; §L |
| **Aprovado pelo usuário** | **Ideia 5 — Farol como Ponto de Controle (B1):** setor fixo do Farol no centro; controle verificado no início da rodada; só o único lado com ≥ 1 navio no setor recebe **Vigia do Farol** até o início da próxima rodada; ambos ou nenhum → ninguém; detalhamento operacional é do GD. Classificação: **MVP opcional / pós-MVP**. | §A.5; §4.2; §4.3; §C.2; §C.4; §D.2–D.5; §F; §G.1–G.3; §J; §L |
| **Solicitado no escopo do pedido / consolidado como [PROPOSTA GD]** | **Resolução da colisão de nomes:** missão = **Posto de Vigia**; marco de mapa = **Farol do Arquipélago**; efeito = **Vigia do Farol**. O Apêndice mantém o texto histórico da v1.0 com nota de leitura. | §4.2; §4.3; §C.4; §D.2; §F; §J.1; Apêndice; §L |
| **Decisão recomendada do GD (não é decisão do usuário; sujeita a validação)** | **Consistência do Reparo de Emergência:** “1 uso por navio por arena (batalha), redefinido ao entrar em nova arena”. Custo/PA/efeito inalterados. | §2.3; §5.5; §5.6; §6; §F; §G.1; §H.1; §K; §L |
| **Não aprovado — fora do escopo** | As **demais 24 ideias** do relatório de pesquisa não foram incorporadas ao GDD; permanecem, no máximo, como backlog pós-MVP já existente, sem status de regra. | §A.5; §D.4; §L.3 |

### L.2 Detalhamento [PROPOSTA GD] dentro das ideias aprovadas (não é conteúdo do relatório)

Tudo abaixo foi criado pelo Game Designer para tornar as ideias aprovadas executáveis; **não deve ser atribuído ao usuário** e está sujeito a tuning, validação do Produtor, do Diretor de Arte e do time técnico:

- **Pacote Leitura Tática (§I):** teclas/gatilhos (`V`, hover/clique, automático antes de confirmar), estado inicial desligado, isolamento por inimigo, cálculo de PA/alcance/LoS/armas/Morteiro/fogo, tratamento de Neblina Densa em F1 e F3, campos e fontes de F2, decisão de não revelar ocultos em F3 (com aviso), requisitos de UI em alto nível, critérios AC-I1 a AC-I10, ordem de implementação F3 → F2 → F1, custo qualitativo e corte de escopo sem remover a função aprovada.
- **Farol do Arquipélago (§J):** setor central fixo (5,5), navegável, não bloqueia LoS, sem spawn de missão; ordem Tempestade → spawn de missões → verificação do Farol → primeiro turno; efeito do jogador (não de um navio); definição de “movimento” como deslocamento executado; interações com visão normal, Neblina Densa, Tempestade, Posto de Vigia, Engajamento, arena, F1/F2/F3 e Reparo; casos de sair, afundar, contestar, múltiplos navios e Velame 0; estado/feedback no HUD; AC-J1 a AC-J10; classificação **MVP opcional** com justificativa, custo/escopo e condição de entrada; mitigação de camping e de custo de IA; heurística de IA; notas para Programador (dados, estado, visão por jogador, testes, log) e para Artista (reuso do módulo, estados, distinção do marcador de missão).
- **Reparo de Emergência (§K):** escolha da interpretação 1 uso por arena, justificativa, redação ajustada, AC-K1 a AC-K5 e pontos de validação. É recomendação do GD, não aprovação do usuário.
- **Métricas e critérios de aceite novos:** §G.2 (erros de engajamento; controle/contestação do Farol), §G.3 item 5, §G.1 (critérios de Leitura Tática, Farol e Reparo), §D.5 (riscos de excesso de camadas e de camping/IA). Valores e metas são propostas iniciais.

### L.3 O que foi preservado e o que foi ajustado

- **Preservação:** `GDD_v1.0_Core_Loop.md` e `GDD_v1.1_Completo.md` não foram alterados. A v1.2 mantém o texto da v1.1 integralmente, exceto os pontos explicitamente ajustados para: (a) incorporar as Ideias 3 e 5; (b) resolver a nomenclatura Posto de Vigia × Farol do Arquipélago; (c) alinhar a inconsistência do Reparo de Emergência; (d) atualizar escopo, riscos, checklist, glossário, sumário e metadados de versão.
- **Ajustes pontuais na v1.1 (além das seções novas):** front matter/legenda/sumário; inserção de §A.5; §2.3 passo 6; §4.2; §4.3 (nome e nota); §5.5 (linha do Reparo e nota v1.2); §5.6 (redação do reset); §6 (linha do Reparo); §C.2 (Tabuleiro/Arena); §C.4 (novo); §D.2 (tabela de conteúdo, nome da missão e novas linhas); §D.3 (nota do Farol); §D.4 (MVP, cortes e ordem pós-MVP); §D.5 (2 riscos novos); §F (verbete Posto de Vigia, acréscimos e Reparo); §G.1 (persistência e 2 itens novos); §G.2 (2 métricas novas); §G.3 (item 5); §H.1 (Reparo). O Apêndice recebe apenas nota de leitura histórica.
- **O que NÃO entrou:** as 24 ideias não aprovadas (vento em arena, cartas, campanha, novas facções, novas armas, sistemas de progressão etc.); nenhuma alteração no Guia de Arte; nenhum layout visual detalhado; nenhuma nova regra de combate para F1–F3; nenhum número canônico novo além de propostas sujeitas a tuning.

### L.4 Pendências abertas para validação

1. **Reparo de Emergência:** confirmar 1 uso por arena (recomendado) ou 1 uso por partida (§K.5).
2. **Farol do Arquipélago:** confirmar se entra no MVP como módulo opcional ou fica para pós-MVP; se entrar, validar posição central (5,5), regra de Tempestade, heurística de IA e custo de arte/UI (§J.8–J.11).
3. **Leitura Tática:** validar com o Diretor de Arte a camada visual de F1/F2/F3, o tratamento de Neblina Densa em F3 e a densidade de informação; validar com o Programador o custo de cálculo de LoS de F1 (§I.5–I.7).
4. **Nomes:** alinhar Guia de Arte, ajuda contextual e textos de UI à nomenclatura Posto de Vigia × Farol do Arquipélago × Vigia do Farol (§J.1, §J.11).
5. **Valores e metas novas:** revisar em playtest os números propostos para F1/F2/F3 (nenhum número de combate novo), as metas de §G.2 e a classificação de MVP (§D.4, §J.8).
---

## Apêndice — Notas de Produção da v1.0 (preservadas)

> Conteúdo original de §7 da v1.0, mantido para rastreabilidade. As lacunas de §7.3 foram respondidas em §H desta v1.1.
>
> **Nota de leitura v1.2 (histórico):** este Apêndice preserva o texto da v1.0 para rastreabilidade. Onde ele cita “Posto de Vigia/Farol”, o nome ativo da missão é **Posto de Vigia**; o marco de mapa é o **Farol do Arquipélago** e seu efeito é o **Vigia do Farol** (§J.1). O item “Reparo de Emergência” segue a interpretação recomendada em §K (1 uso por navio por arena, redefinido ao entrar em nova arena); custo 5, PA 2 e cura 15 permanecem inalterados.

### 7.1 Para o Artista (o que precisa ser desenhado)

- **Tabuleiro isométrico modular:** tiles de mar/bioma com leitura imediata de ilhas/rochedos, enseadas, recifes/bancos, correntes de vento, neblina densa e **anel de Tempestade**.
- **Missões:** 4 marcadores distintos no tabuleiro — Náufrago/Sinalizador, Caixa de Pólvora, Restos de Blindagem, Posto de Vigia/Farol — e ícone do bônus carregado por cada navio.
- **Embarcações:** 4 silhuetas inequívocas (Escuna, Caravela, Fragata, Galeão) em 8 orientações de proa; leitura de **Casco** e **Velame** danificados e estado de afundamento.
- **Arena:** reuso do tile set + obstáculos; feedback visual para proa/arcos frontal, lateral e popa; cobertura de fumaça e poça de piche; áreas de efeito do Morteiro (3×3) e da Cortina de Fumaça; marcadores de **Brace**, **Evasão** e **Sobrecarga**.
- **UI/HUD:** PA total e PA de movimento, Casco/Velame, slots de armas/habilidades, lista de missões ativas com bônus, duração do Posto de Vigia e fase atual (Montagem/Tabuleiro/Arena/Retorno).

### 7.2 Para o Programador (o que precisa ser codificado)

- **Máquina de estados da partida:** MONTAGEM → TABULEIRO → ARENA → COLHEITA/RETORNO → TABULEIRO… → FIM (vitória/empate).
- **Validador de frota:** 1–5 navios, orçamento ≤ 100, slots por classe, mínimo 1 arma, sem duplicar equipamentos/habilidades no mesmo navio.
- **Tabuleiro:** grid, movimento por setores com teto de Velame, terreno (custo de recife, vento, visão/neblina), spawn/coleta de missões, bônus por navio, Tempestade e declaração de engajamento com raio de participantes (≤ 2 setores).
- **Arena:** instanciação herdando bioma/obstáculos; implantação (borda, 3 fileiras, proa); turnos; PA total × PA de movimento; Sobrecarga; rotação e cálculo de arcos; LoS e alcance; as 5 armas; dano em área do Morteiro com fogo amigo; habilidades; pipeline de dano da §5.4; afundamento.
- **Dados de tuning:** todas as tabelas de navios, armas, habilidades, terreno e bônus em um único arquivo de configuração (não hard-coded), com testes unitários para as fórmulas de dano e de movimento.
- **Persistência entre arenas:** Casco e Velame por navio; remoção definitiva de afundados; consumo de bônus; resets de PA/Brace/Evasão/Reparo nos momentos definidos.
- **Aleatoriedade:** gerador com seed para iniciativa, tipos/posições de missões e bioma da arena — necessário para depuração e replay.

### 7.3 Lacunas do briefing que o Produtor precisa validar

1. **Dano persistente entre arenas** (proposto: sim para Casco e Velame; sem fuga da arena) — é o que dá peso permanente ao loop; confirmar.
2. **Relógio de Tempestade** (proposto: começa na rodada 8, 9×9 setores, 10 de dano) — sem ele não há garantia de fim contra fuga; confirmar ou ajustar.
3. **"Tiros de fogo" dos Barris de Piche:** o briefing cita o combo, mas não lista nenhuma arma de fogo. Decidir: adicionar arma de fogo, considerar o Morteiro como fonte de fogo ou mudar o gatilho da poça.
4. **Dano ao Velame na arena:** o briefing só cita recifes; na v1 apenas recifes/bancos ferem Velame. Confirmar se deve existir tiro direcionado ao Velame.
5. **Sem retirada:** arena só termina com um lado eliminado; confirmar se desengajamento fica fora da v1.

*Valores de Casco, Velame, Movimento, dano, alcance em células, Duração de bônus, bônus de Armadura/Defesa/Brace e efeitos de habilidades são propostas iniciais de design, sujeitas a playtest.*
