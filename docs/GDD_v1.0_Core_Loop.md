# [GDD v1.0] Corsários vs Bucaneiros — Core Loop

> **Escopo desta entrega:** Fantasia Central do Jogador, Core Loop e as regras mínimas para jogá-lo (montagem, tabuleiro, arena, retorno e fim). Controles, história e o detalhamento fino de habilidades ficam para as próximas seções do GDD.
>
> **Fonte:** `BRIEFING_FONTE.md`. Custos, PA, slots, nomes e comportamentos qualitativos vêm do briefing. Todo número marcado como **proposta** foi criado aqui para tornar o loop executável e depende de tuning/validação do Produtor.
>
> **Notação:** tabuleiro usa **setores**; arena usa **células**. Adjacência inclui as 8 direções e `distância = máx(|Δx|, |Δy|)`.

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

### 5.6 Fim da arena e retorno

- A arena termina assim que um dos lados tiver **0 navios em arena** (todos afundados). Não há retirada/desengajamento na v1 (proposta).
- Sobreviventes voltam ao tabuleiro nos setores onde estavam, mantendo Casco e Velame atuais. Bônus de combate usados são consumidos; usos de Reparo e cargas de Brace são zerados.
- A partida continua no tabuleiro. Vence quem tiver a frota inimiga reduzida a 0 navios; 0 a 0 no mesmo evento é empate.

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

## 7. Sinais para o time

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
