# Corsários vs Bucaneiros — Projeto de Jogo (GDD Enxuto)

**Gênero:** Estratégia Tática em Turnos (Tabuleiro Isométrico + Arena Naval)  
**Referências:** *XCOM Online* (montagem de esquadra por orçamento fixo) + *Divinity: Original Sin 2* (combate tático por PA, terreno e combos)  
**Jogadores:** 1v1 (até 5 embarcações por jogador)  
**Objetivo:** Derrotar todas as embarcações da frota inimiga.

---

## 1. Fluxo de Partida

1. **Montagem da Frota (100 Pontos):** cada jogador escolhe de **1 a 5 navios**, distribuindo o orçamento entre cascos, armas, equipamentos e habilidades.
2. **Tabuleiro Isométrico (Camada Estratégica):** jogadores se movem pelo mar, disputam **missões secundárias** para ganhar bônus temporários (**+PA**, **+Dano**, **+Defesa**) e escolhem onde engajar.
3. **Arena Tática (Combate estilo *Divinity*):** ao se enfrentarem, abre-se uma arena isométrica herdando o bioma e obstáculos do local. O combate é resolvido por **Pontos de Ação (PA)**, alcance, linha de visão e efeitos de estado.

---

## 2. Embarcações (Sem Evolução — Orçamento Fixo)

| Embarcação | Custo | PA Base | Papel Tático | Slots (Armas / Habilidades) |
| :--- | :---: | :---: | :--- | :--- |
| **Escuna** | 12 pts | 6 PA | Batedora / Captura rápida | 1 Arma · 1 Skill |
| **Caravela** | 18 pts | 5 PA | Versátil / Suporte | 2 Armas · 1 Skill |
| **Fragata** | 26 pts | 6 PA | Caçadora / Alto dano | 2 Armas · 2 Skills |
| **Galeão** | 34 pts | 4 PA | Tanque / Artilharia pesada | 3 Armas · 2 Skills |

*(Regra anti-fadiga: mesmo com 5 navios, cada um executa ações diretas usando seu PA; sobra de PA pode ser convertida em postura defensiva.)*

---

## 3. Lista de Equipamentos, Armas e Habilidades

### Armas (Alcance e Custo em PA)

| Equipamento | Custo (Frota) | PA por Uso | Alcance | Comportamento |
| :--- | :---: | :---: | :---: | :--- |
| **Canhão Leve** | 4 pts | 2 PA | Médio | Tiro direto confiável, bom para finalizar alvos. |
| **Caronada** | 6 pts | 2 PA | Curto | Alto dano no casco + leve empurrão. |
| **Canhão Longo** | 8 pts | 3 PA | Alto | Exige linha de visão limpa; forte em campo aberto. |
| **Morteiro** | 10 pts | 3 PA | Longo (Arco) | Ignora cobertura baixa; dano em área. |
| **Tiro de Corrente** | 5 pts | 2 PA | Médio | Baixo dano; reduz PA de movimento do alvo no próximo turno. |

### Equipamentos e Habilidades de Convés

| Equipamento / Skill | Custo (Frota) | PA por Uso | Comportamento |
| :--- | :---: | :---: | :--- |
| **Blindagem Reforçada** | 5 pts | Passivo | Reduz dano recebido de tiros diretos. |
| **Velas de Corrida** | 5 pts | Passivo | +1 de alcance de movimento por turno no tabuleiro. |
| **Reparo de Emergência** | 5 pts | 2 PA | Recupera parte do casco (uso limitado por batalha). |
| **Manobra de Evasão** | 4 pts | 1 PA | Aumenta defesa até o próximo turno. |
| **Barris de Piche (Fogo)** | 6 pts | 2 PA | Cria poça inflamável na arena (combo com tiros de fogo). |
| **Cortina de Fumaça** | 5 pts | 2 PA | Bloqueia linha de visão de canhões longos por 2 turnos. |

---

## 4. Camadas de Combate (Inspiração *Divinity*)

* **Casco:** vida principal do navio (chegar a 0 afunda a embarcação).
* **Velame:** controla mobilidade; se danificado, reduz o PA disponível para andar.
* **Postura Defensiva (*Brace*):** gastar PA sobrando para reduzir o próximo dano recebido.
* **Ângulo de Tiro:** ataques laterais ou pela popa recebem bônus de dano.

---

## 5. Lista de Missões Secundárias (Tabuleiro)

São objetivos curtos que surgem aleatoriamente no mapa para dar ritmo e incentivar o movimento:

* **Resgate de Náufrago (Sinalizador):** concede **+1 PA** no próximo turno ou combate para a embarcação que coletar.
* **Caixa de Suprimentos de Pólvora:** concede **bônus de dano** na próxima batalha na arena.
* **Restos de Blindagem Flutuantes:** concede **bônus de defesa/armadura** para o próximo combate.
* **Posto de Vigia / Farol:** revela a posição e o movimento da frota inimiga por 2 turnos.

*(Sem economia de ouro complexa: as missões entregam vantagens táticas imediatas, evitando efeito "bola de neve".)*

---

## 6. Efeitos de Tabuleiro e Terreno (Influenciam a Arena)

* **Ilhas / Rochedos:** bloqueiam linha de visão e tiros diretos (canhões), mas não impedem tiros em arco (morteiros).
* **Enseadas (Pontos de Proteção):** reduzem o dano sofrido por ataques de longo alcance.
* **Recifes / Bancos de Areia:** reduzem o deslocamento; atravessar sem cuidado pode danificar o velame.
* **Ventos Favoráveis / Correntes:** dão bônus de movimento em uma direção específica e alteram a dinâmica de aproximação.
* **Neblina Densa:** reduz alcance de visão e dificulta tiros à distância, favorecendo emboscadas com Caronadas.
