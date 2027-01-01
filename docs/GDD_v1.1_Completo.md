# [GDD v1.1] Corsários vs Bucaneiros — Game Design Document Completo

**Versão:** 1.1 (documento completo)  
**Base preservada:** `GDD_v1.0_Core_Loop.md` — todas as regras, tabelas e propostas da v1.0 foram mantidas; esta versão acrescenta as seções A–H e o fluxo completo da partida.  
**Fonte vinculante:** `BRIEFING_FONTE.md` (texto do usuário).  
**Uso:** documento de produção completo (Game Design, Arte, Engenharia, QA e Produtor).

> **Legenda de origem**
> - **[FONTE]** Dado do briefing do usuário: custos, PA, slots, papéis, nomes, comportamentos e temas abaixo são mantidos sem alteração.
> - **[PROPOSTA GD]** Operacionalização, número, texto ou conteúdo criado pelo Game Designer para tornar o jogo executável; depende de validação do Produtor e de playtest. Nada aqui deve ser atribuído ao usuário como decisão tomada.
> - **v1.0** = regras já publicadas no Core Loop; **v1.1** = acréscimos e decisões recomendadas desta versão.

**Convenções:** tabuleiro em **setores** (9×9, proposta); arena em **células** (12×12, proposta); adjacência em 8 direções; `distância = máx(|Δx|, |Δy|)`; arredondamentos para baixo (`piso`).

**Sumário:** [A. Visão Geral](#a-visão-geral) · [B. Premissa de História e Tom](#b-premissa-de-história-e-tom) · [1. Fantasia Central](#1-fantasia-central-do-jogador) · [2. Core Loop](#2-o-core-loop) · [3. Montagem da Frota](#3-montagem-da-frota) · [4. Tabuleiro](#4-tabuleiro--ciclo-de-oportunidade) · [5. Arena](#5-arena--ciclo-de-decisão) · [6. Progressão na Partida](#6-sistema-de-progressão-dentro-da-partida) · [C. Controles e Interface](#c-controles-e-interface-pc--proposta-gd) · [D. Modos e Conteúdo](#d-modos-de-jogo-e-estrutura-de-conteúdo--proposta-gd) · [E. Progressão Fora da Partida](#e-progressão-fora-da-partida--proposta-gd) · [F. Glossário](#f-glossário) · [G. Checklist e Métricas](#g-checklist-de-tuning-playtest-e-métricas-de-sucesso--proposta-gd) · [H. Decisões e Lacunas](#h-decisões-recomendadas-sobre-as-lacunas-da-v10) · [Apêndice v1.0](#apêndice--notas-de-produção-da-v10-preservadas)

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
6. **Colheita e retorno:** afundados saem em definitivo; sobreviventes voltam aos seus setores mantendo Casco e Velame atuais; bônus de combate usados são consumidos; PA, Brace, Evasão, Sobrecarga e usos de Reparo resetam/expuram conforme §6.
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
- **Posto de Vigia/Farol** ignora distância e neblina (ver missões).

### 4.3 Missões secundárias

- **Spawn:** começam 2 missões ativas. No início de cada rodada seguinte, se houver menos de 3 ativas, surge **1 nova** missão sorteada uniformemente entre os tipos, num setor navegável, livre, fora da Tempestade e a ≥ 3 setores de qualquer navio (proposta).
- **Coleta:** o primeiro navio que **terminar sua ativação** no setor da missão a coleta; a missão sai do mapa e o bônus fica vinculado àquele navio.
- **Acúmulo:** cada navio carrega no máximo **1 bônus de cada tipo**; um novo bônus do mesmo tipo substitui o anterior. Bônus de combate (Náufrago, Pólvora, Blindagem) são consumidos ao fim da próxima arena em que o navio participar, mesmo que não tenham sido usados.

| Missão | Tipo | Bônus operacional (proposta) |
| :--- | :--- | :--- |
| **Resgate de Náufrago (Sinalizador)** | Combate | **+1 PA** no primeiro turno da próxima arena em que o navio participar (não aumenta o limite de movimento). |
| **Caixa de Suprimentos de Pólvora** | Combate | **+25%** no dano-base das armas durante toda a próxima arena do navio (`Fator_bônus = 1,25`). |
| **Restos de Blindagem Flutuantes** | Combate | **+4 de Defesa** durante toda a próxima arena do navio. |
| **Posto de Vigia / Farol** | Informação | Revela a posição de todas as embarcações inimigas e seus movimentos por **2 rodadas completas** a partir da rodada seguinte à coleta. Não é consumido em arena. |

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
| **Reparo de Emergência** | 5 | 2 | Recupera **15 de Casco** (sem exceder o máximo). Limite: 1 uso por navio por batalha. |
| **Manobra de Evasão** | 4 | 1 | +3 Defesa até o início do próximo turno do navio. Limite: 1 uso por turno. |
| **Cortina de Fumaça** | 5 | 2 | Cria fumaça 3×3 em célula a até 4 células de distância por 2 turnos; bloqueia LoS apenas para o Canhão Longo. |
| **Barris de Piche (Fogo)** | 6 | 2 | Cria uma poça inflamável em célula a até 3 células de distância. *Gatilho de fogo em aberto — ver §7.* |

> **Nota v1.1:** o texto acima foi preservado da v1.0. A lacuna do gatilho de fogo está endereçada como recomendação do GD em §H.3 (proposta: o Morteiro acende a poça; ver também §5.7). A referência “§7” corresponde ao Apêndice desta versão.

### 5.6 Fim da arena e retorno

- A arena termina assim que um dos lados tiver **0 navios em arena** (todos afundados). Não há retirada/desengajamento na v1 (proposta).
- Sobreviventes voltam ao tabuleiro nos setores onde estavam, mantendo Casco e Velame atuais. Bônus de combate usados são consumidos; usos de Reparo e cargas de Brace são zerados.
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
| **Reparo de Emergência** | 1 uso por batalha | Reseta ao entrar numa nova arena. |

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
| **Tabuleiro** | Conduzir a camada estratégica: ver frota, rodada, iniciativa, missões ativas e visão; mover navios, coletar missões e declarar engajamento; acompanhar a Tempestade. | → Arena, quando houver engajamento; → Resultado, quando a partida terminar |
| **Arena** | Conduzir o combate: implantação (quando aplicável), ativação de cada navio, PA total e de movimento, movimento/rotação, seleção de arma/habilidade e alvo, pré-visualização de alcance/LoS/ângulo/dano, estados e Brace, fim do turno. | → Tabuleiro, com sobreviventes e consequências; → Resultado, quando a partida terminar |
| **Resultado** | Informar vitória, derrota ou empate e o motivo (frota inimiga a 0, própria frota a 0, ambos a 0 no mesmo evento); exibir resumo da partida (navios perdidos, arenas disputadas, dano relevante) e oferecer jogar novamente ou voltar ao menu. | → Montagem da Frota (nova partida, tudo zerado); → Menu Principal |

**Fluxo entre telas:** `Menu Principal → Montagem da Frota → Tabuleiro ⇄ Arena → Resultado → Montagem da Frota (revanche) ou Menu Principal`.

### C.3 Regras de interface (alto nível)

- A tela do Tabuleiro deve deixar visíveis rodada, iniciativa, missões ativas, bônus carregados por navio e proximidade da Tempestade; a tela da Arena deve deixar visíveis PA total, PA de movimento, Casco, Velame, armas/habilidades disponíveis, estados e o alvo em pré-visualização.
- A pré-visualização de dano deve refletir a fórmula da §5.4 (ângulo, bônus, enseada, Armadura, Defesa, Brace) antes da confirmação; o jogador nunca deve descobrir o custo de PA só depois de confirmar.
- A interface não cria regras novas: apenas apresenta as regras da v1.0 e as decisões recomendadas em §H. Quando um número for proposta sujeita a tuning, o texto de ajuda deve ser fácil de atualizar a partir de uma tabela única de valores.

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
| **Missões** | 4 tipos: Resgate de Náufrago, Caixa de Pólvora, Restos de Blindagem, Posto de Vigia/Farol | [FONTE] |
| **Terreno/clima** | 1 bioma tropical (nome de trabalho: **Arquipélago do Farol**) com ilhas/rochedos, enseadas, recifes/bancos de areia, ventos/correntes, neblina densa e o anel de Tempestade | [FONTE] + [PROPOSTA GD] para 1 bioma |
| **Mapas** | 3 layouts diferentes no mesmo bioma, mudando a distribuição de ilhas, recifes, enseadas e neblina; mesmo kit de terreno, sem regras novas | [PROPOSTA GD] |
| **Modos** | Duelo 1v1 vs Bot; hotseat local opcional | [PROPOSTA GD] |
| **Telas** | Menu Principal, Montagem de Frota, Tabuleiro, Arena, Resultado + pausa/opções básicas | [PROPOSTA GD] |
| **Narrativa** | Texto curto de premissa e identidade das facções no menu/montagem; sem campanha no MVP | [PROPOSTA GD] |

### D.3 Proposta de 3–5 mapas/biomas (MVP + pós-MVP)

Todos os mapas usam o mesmo conjunto de regras e os mesmos 5 elementos de terreno da fonte; o que muda é a **ênfase** de cada elemento e o layout. A Tempestade continua começando na rodada 8 em todos [PROPOSTA GD].

| # | Mapa/bioma (nome de trabalho) | Fase | Ênfase de terreno e efeito no loop |
| :---: | :--- | :--- | :--- |
| 1 | **Arquipélago do Farol** (tropical) | **MVP** | Ilhas, enseadas, recifes, farol e ventos; vitrine de todas as regras. Recebe os 3 layouts do MVP. |
| 2 | **Névoa dos Alísios** | Pós-MVP | Neblina densa + ventos/correntes: visão tática curta no tabuleiro (1 setor) e alcance máximo de 4 células na arena, favorecendo emboscadas com Caronada. |
| 3 | **Atol dos Recifes** | Pós-MVP | Muitos recifes/bancos e enseadas estreitas: custo de movimento e dano ao Velame obrigam a escolher rota; enseadas protegem contra armas Longas. |
| 4 | **Estreito dos Vendavais** | Pós-MVP | Rochedos altos e corredores de vento: LoS muito quebrada e aproximação rápida; Tempestade com a mesma regra (rodada 8). |
| 5 | **Mar das Especiarias** | Pós-MVP | Mar mais aberto, poucas ilhas e correntes longas: duelos diretos, alcance Longo e disputa por coberturas isoladas. |

O Guia de Arte já cobre os módulos de terreno do bioma tropical do MVP (mar, ilhas/rochedos, enseada, recifes, farol, neblina, ventos e Tempestade); os mapas 2–5 são propostas de conteúdo pós-MVP, a validar com a Arte.

### D.4 Escopo mínimo viável e cortes recomendados

**MVP (recomendado):** 1 modo jogável — Duelo 1v1 vs Bot (hotseat local se barato) — com 1 bioma, 3 layouts, 4 embarcações, 5 armas, 6 equipamentos/habilidades, 4 missões, as regras da v1.0 (incluindo Tempestade e a decisão do piche em §H.3) e as 5 telas principais. Entrega o loop completo e permite testar balanceamento, clareza e duração.

**Cortes recomendados para o MVP (fica de fora):**

- Multiplayer online, matchmaking, ranking, temporadas e ligas.
- Campanha, cutscenes, dublagem e narrativa ramificada.
- Evolução/upgrade de navios, ouro, loja de vantagens, passe de batalha com poder e qualquer progressão de atributos.
- Novas embarcações, armas, habilidades, missões ou biomas além do listado no MVP.
- Cosméticos e loja (podem ser pós-MVP); editor de mapas, replay, espectador, mobile e console.
- Telas dedicadas de “Como Jogar”/lições estruturadas: no MVP, apenas ajuda contextual e tooltips; as lições completas entram depois.

**Ordem sugerida de expansão pós-MVP:** (1) Duelo online 1v1 e convites; (2) tutoriais estruturados e tela “Como Jogar”; (3) cosméticos e novas cartas de missão/eventos; (4) campanha curta e liga; (5) biomas 2–5. Essa ordem protege o orçamento: primeiro valida-se o loop contra bot/hotseat, depois se paga o custo de rede e conteúdo.

### D.5 Riscos de escopo para um estúdio indie pequeno

| Risco | Impacto | Recomendação de escopo |
| :--- | :--- | :--- |
| **Custo de IA tática** | Um bot que jogue tabuleiro (missões, visão, Tempestade, engajamento) + arena (PA, LoS, terreno, ângulos, combos, Brace) pode custar mais que todo o resto somado. | MVP com IA heurística de prioridades simples (não aprendida): manter frota coesa, coletar missão próxima, engajar em vantagem local, focar alvos frágeis, usar Brace quando sobrar PA. 1–2 níveis de dificuldade no máximo; aceitar que o bot não jogue “como humano” no início. |
| **Custo de online** | Sincronização de estado, reconexão, anti-trapaça, matchmaking e testes multiplicam o esforço; um bug de rede pode inviabilizar a partida. | Não incluir o online no MVP. Validar primeiro vs bot/hotseat; só iniciar online com o loop e as regras congelados. Preferir partidas 1v1 com convite/partida rápida a ranked no primeiro lançamento online. |
| **Explosão de conteúdo** | 4 cascos × 2 facções visuais, 5 armas, 6 habilidades, 4 missões, 5 terrenos e 5 telas já são muita arte e muitos estados para um time de 1–3 pessoas. | Congelar a lista da fonte no MVP; não adicionar classes/armas/biomas antes de validar retenção e balanceamento. Biomas 2–5 só depois. |
| **Balanceamento demorado** | Muitas combinações de frota (100 pts, 1–5 navios) e combos de terreno aumentam o número de casos; um número mal calibrado pode dominar o meta. | Começar com os valores propostos da v1.0 e ajustar 2–3 números por rodada de teste; usar o checklist e as métricas da §G; priorizar viabilidade das 4 embarcações e das 5 armas. |
| **Tempo de desenvolvimento** | Tentar campanha, liga, cosméticos e online no MVP provavelmente atrasa a entrega do loop jogável. | Tratar campanha/liga/cosméticos/online como pós-MVP; vertical slice primeiro (1 bioma, 3 layouts, 4 embarcações, 5 armas, 6 habilidades, 4 missões). |
| **Arte acoplada a regras em aberto** | Ilustrar valores ou mecânicas que ainda podem mudar gera retrabalho. | Manter o Guia de Arte alinhado à versão final do GDD (v1.1) antes de produzir assets finais; validar primeiro §H.3 (fogo de piche) e a Tempestade (§H.2); a arte deve tratar valores propostos como provisórios. |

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
| **Posto de Vigia / Farol** | Missão que revela posição e movimentos da frota inimiga por 2 rodadas completas. |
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
- [ ] **Persistência:** Casco e Velame persistem entre arenas; afundados não retornam; Reparo de Emergência recupera 15 e é 1 uso por navio por batalha; Velame não tem reparo; nova partida zera tudo e recomeça com 100 pts.
- [ ] **Legibilidade:** o jogador identifica proa, PA total e de movimento, alvos válidos, LoS bloqueada, ângulo e motivo de cada ação inválida; a pré-visualização de dano bate com o resultado.
- [ ] **Fogo de piche e Morteiro:** testar ignição de poça pelo Morteiro, fogo amigo, alvo aliado no Morteiro, interação com Defesa/Brace e duração do fogo; verificar se a combinação não domina as arenas.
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

*Os alvos são hipóteses iniciais de tuning; ajustar depois de pelo menos 10–15 partidas de teste por layout. Amostras pequenas servem para sinalizar direção, não para provar balanceamento.*

### G.3 Alavancas de tuning (ordem recomendada)

1. **Primeiro ajustar os valores propostos** — Casco, Velame, dano, alcance em células, valores dos bônus de missão, duração de efeitos e dano/duração do fogo de piche. Custo, PA e slots da fonte não devem ser alterados.
2. **Depois o ritmo** — rodada de início da Tempestade, dano da Tempestade, frequência de missões e duração das arenas. Reduzir a Tempestade primeiro se as partidas estiverem curtas demais; antecipá-la se estiverem longas ou passivas.
3. **Depois a variedade** — viabilidade de cada classe/arma, combos Morteiro + piche, defesa empilhada (Armadura + Defesa + Brace) e vantagem do atacante. Se necessário, testar pequenas variações (ex.: +1 PA de movimento ao defensor no primeiro turno, −2 de dano do fogo) como hipóteses, não como regras canônicas.
4. **Registrar cada mudança** com data, hipótese, valor antigo/novo e métrica observada; mudar 2–3 números por rodada de teste para não perder a causa do efeito.

---

## H. Decisões Recomendadas sobre as Lacunas da v1.0

> **Status:** as cinco lacunas listadas em §7.3 da v1.0 recebem abaixo uma **decisão recomendada do Game Designer**, com impacto e condição de validação. Nenhuma destas recomendações é decisão do usuário nem do Produtor; são propostas do GD para que a produção possa avançar, sujeitas a validação e playtest. O texto original da v1.0 permanece preservado no Apêndice.

### H.1 Dano persistente entre arenas

- **Decisão recomendada:** manter Casco e Velame persistentes entre arenas; **sem cura automática**. Apenas o Reparo de Emergência recupera Casco (15, 1 uso por navio por batalha); Velame não tem reparo na v1. Navio afundado é removido em definitivo. Não há retirada/desengajamento (reforça H.5).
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

## Apêndice — Notas de Produção da v1.0 (preservadas)

> Conteúdo original de §7 da v1.0, mantido para rastreabilidade. As lacunas de §7.3 foram respondidas em §H desta v1.1.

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
