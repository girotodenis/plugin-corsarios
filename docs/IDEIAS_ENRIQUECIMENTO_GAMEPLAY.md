# [RELATÓRIO DE PESQUISA] Ideias de Enriquecimento de Gameplay — Corsários vs Bucaneiros

**Versão:** 1.0 (documento de propostas)  
**Data:** 31/12/2026  
**Para:** Orquestrador → Produtor/Game Designer  
**Insumos lidos:** `GDD_v1.1_Completo.md`, `Guia_de_Arte.md`, `BRIEFING_FONTE.md` (versões locais conferidas como idênticas às anexadas).  
**Natureza deste documento:** **PROPOSTA para decisão do usuário.** Nada aqui altera o GDD v1.1 nem o Guia de Arte; nenhum número é regra canônica. Valores citados são **ilustrativos** e dependem de aprovação e playtest.

> **Nota metodológica (para transparência):** é uma pesquisa de mesa baseada na leitura do GDD v1.1 e em conhecimento geral de design de jogos; **não foi feita pesquisa web quantitativa nem levantamento de mercado**. Os jogos citados como referência são títulos reais e as mecânicas mencionadas são de conhecimento público; não há números de mercado, taxas de retenção ou dados proprietários inventados. Onde a referência é apenas uma inspiração de design (não uma mecânica idêntica), o texto diz isso.

> **Achado de consistência no GDD (fora do escopo de ideias, apenas registro):** a §5.5 diz que o **Reparo de Emergência** tem "limite: 1 uso por navio por batalha", enquanto a tabela da §6 diz que esse uso "reseta ao entrar numa nova arena". As duas leituras mudam bastante o valor do item (1 uso por partida × 1 uso por arena); vale o Game Designer fixar uma delas antes de balancear qualquer coisa que interaja com cura.

---

## 1. Sumário executivo

O GDD v1.1 já tem um núcleo forte: orçamento fixo de 100 pontos, dois tabuleiros encadeados, PA finito com escolha "agir ou se proteger", terreno que muda a arena e um relógio de fechamento (Tempestade). As maiores oportunidades de enriquecimento **não estão em adicionar conteúdo novo**, e sim em:

1. **Dar dono à vantagem temporária:** hoje o tabuleiro oferece poucas decisões além de "pegar missão e escolher onde engajar"; falta um motivo para disputar espaço e um foco de identidade para a frota.
2. **Transformar combos existentes em decisões de mestre:** piche + Morteiro, Caronada + empurrão, enseada × armas Longas já existem no papel, mas parte do potencial (empurrar para recife/fogo, sair da enseada) não está explicitada nem pré-visualizada.
3. **Ensinar e tornar legível o que já existe:** boa parte da profundidade tática some quando o jogador não consegue prever o perigo inimigo ou o raio de engajamento; prévias baratas aumentam a sensação de maestria sem criar regras.
4. **Rejogabilidade barata contra o bot:** frotas prontas, modificadores opcionais e cenários rendem muito mais variedade por hora de desenvolvimento do que novas classes de navio ou novos biomas.

### 1.1 As 8 ideias mais promissoras

Ordenadas por retorno esperado (impacto ÷ esforço) e aderência aos pilares.

| # | Ideia | Categoria | O que muda na prática | Impacto | Esforço | Fase sugerida |
| :---: | :--- | :--- | :--- | :---: | :---: | :--- |
| 1 | **Capitânia (Navio-Almirante)** | Combate naval × identidade | Uma embarcação vira a Capitânia da frota; enquanto estiver em arena, libera 1 Ordem por arena (ex.: +1 PA a um aliado). Se afundar, o benefício some para sempre. | Alto | Baixo | **MVP candidata** |
| 2 | **Frotas Emblemáticas** | Modos e rejogabilidade | 3–5 listas prontas de 100 pts com identidade forte (ex.: "Bateria de Fogo", "Enxame de Escunas"), para partida rápida, tutorial e desafio. | Alto | Baixo | **MVP candidata** |
| 3 | **Pacote Leitura Tática** (Mapa de Ameaça + Mesa Aberta + Prévia de Engajamento) | Decisão e leitura tática | Prévia do perigo inimigo, do que cada navio já fez na rodada e de quem será puxado ao engajar. Só interface, nenhuma regra nova. | Alto | Baixo–Médio | **MVP candidata** |
| 4 | **Empurrão de Mestre** (Caronada × recife × fogo × enseada) | Combate naval e sinergias | Explicitar e pré-visualizar o que acontece ao empurrar um alvo para recife, para dentro/fora de fogo ou para fora da enseada. | Alto | Baixo | **MVP candidata** |
| 5 | **O Farol como Ponto de Controle** | Tabuleiro e exploração | Um setor do Farol no mapa; quem o mantém ocupado "enxerga" a frota inimiga enquanto o controlar. Disputa territorial, não mais uma carta de missão. | Alto | Médio | MVP opcional / pós-MVP |
| 6 | **Último Canhão (Salva de Despedida)** | Combate naval e sinergias | Quando afunda por ataque, o navio ainda dispara uma arma não usada no turno, sem custo de PA. Momentos memoráveis e quase-comebacks. | Médio–Alto | Baixo | MVP opcional / pós-MVP leve |
| 7 | **Pacto do Almirante** | Modos e rejogabilidade | Modificadores opcionais de duelo contra o bot (ex.: "Tempestade Implacável", "Sem Reparos"), acumuláveis, com recompensa só cosmética. | Alto | Baixo–Médio | **Pós-MVP (fácil)** |
| 8 | **Cenários de Batalha** | Missões, eventos e objetivos alternativos | 3–4 cenários com objetivos alternativos mantendo 100 pts (Assalto ao Farol, Caça à Capitânia, Combate ao Comboio). | Alto | Médio–Alto | **Pós-MVP prioritário** |

### 1.2 Leitura rápida para decisão

- **Se o usuário quiser o menor pacote de altíssimo retorno para o MVP:** ideias 1, 2, 3 e 4. As quatro somadas usam poucos números novos, reaproveitam arte/regras existentes e atacam onboarding, clareza, identidade e profundidade tática ao mesmo tempo.
- **Se couber mais uma regra leve no MVP:** Último Canhão (6) ou Carta de Vento (B3) — escolher **uma** para não aumentar a carga de regras do primeiro duelo.
- **Melhor retorno depois do MVP:** Pacto do Almirante (7), Cenários de Batalha (8), novas cartas de missão com risco (B4) e Diário de Bordo (E2).
- **Avaliar somente com playtest (não recomendadas para já):** Cobertura de Fumaça (A3), Fogo em Cadeia (A4), Abordagem (A6), Postura de Vigilância (A7), Ventos de Travessia (A8), Doutrinas de Facção (E1).

### 1.3 O que este documento NÃO propõe

Nenhuma ideia mexe em custo/PA/slots da fonte, no orçamento fixo de 100 pontos, na ausência de evolução de navios, na persistência de Casco/Velame ou na Tempestade como relógio. Toda vantagem proposta é **temporária** (por arena, rodada ou enquanto uma condição durar) e toda perda continua **permanente**. A seção 4 lista as armadilhas de escopo que recomendo deixar de fora agora.

---

## 2. Critérios de avaliação

- **Impacto esperado**
  - **Alto:** muda decisões em quase toda partida, ou melhora fortemente clareza/rejogabilidade/identidade.
  - **Médio:** enriquece situações específicas ou um subconjunto de frotas/mapas.
  - **Baixo:** polimento ou variedade pontual.
- **Esforço para estúdio indie pequeno (1–3 pessoas)**
  - **Baixo:** horas a poucos dias (dados, texto, UI simples, ajuste de regra já existente).
  - **Médio:** dias a poucas semanas (regra nova + UI + IA + testes de balanceamento).
  - **Alto:** semanas a meses (sistema novo, animação/VFX dedicados, IA específica, muitos casos de teste).
- **Fase sugerida**
  - **MVP candidata:** baixo custo e alto retorno; não conflita com o corte de escopo do GDD §D.4.
  - **MVP opcional:** só entra se o playtest mostrar que vale ou se houver folga.
  - **Pós-MVP:** bom para depois de o loop base estar validado.

> **Lembrete de escopo (GDD §D.4):** o MVP recomendado é Duelo 1v1 vs Bot com 1 bioma, 3 layouts, 4 cascos, 5 armas, 6 habilidades, 4 missões, 5 telas. Toda ideia marcada como "MVP candidata" pressupõe que o loop base já esteja funcionando; nenhuma delas justifica atrasar o vertical slice.

---

## 3. Ideias por categoria

Legenda de cada ficha: **Fase** · **Impacto / Esforço** · **Proposta** (2–4 frases) · **Dor que resolve / fantasia** · **Referências reais** · **Riscos de escopo/balanceamento**.

---

### A. Combate naval e sinergias (arena)

#### A1. Capitânia (Navio-Almirante)

- **Fase:** MVP candidata · **Impacto / Esforço:** Alto / Baixo
- **Proposta:** Na montagem, cada jogador designa uma das suas embarcações como **Capitânia** (sem custo extra e sem mudar atributos). Enquanto a Capitânia estiver em arena e a flutuar, o jogador pode usar **1 vez por arena** uma Ordem da Capitânia: no início da ativação de um navio aliado, conceder **+1 PA** a esse navio naquela ativação. Se a Capitânia afundar, a Ordem deixa de existir para o resto da partida; se não estiver em arena, não há Ordem naquela arena.
- **Dor que resolve / fantasia:** dá rosto à frota ("o meu Galeão é o navio do almirante") e transforma uma escolha de montagem em alvo prioritário no tabuleiro e na arena. Também realiza o pilar "vantagem temporária, perda permanente": a Ordem é um recurso tático pontual, e perder a Capitânia é uma perda permanente com peso emocional.
- **Referências reais:** *Wargroove* (comandantes como unidades com habilidade própria e risco de perdê-los); *XCOM: Enemy Unknown / XCOM 2* (papéis claros por unidade dentro de um esquadrão montado); *Into the Breach* (cada esquadrão tem uma peça que define seu plano).
- **Riscos:** (1) +1 PA uma vez por arena é modesto, mas pode virar "gatilho de finalização" se usado para um tiro extra; medir em playtest se precisa ser limitado a "1 vez por arena, fora do turno da própria Capitânia" ou "não pode ser usado para disparar arma já usada". (2) A IA precisa de regra simples para gastar a Ordem (ex.: dar PA a um aliado com tiro válido ou em perigo). (3) É um bônus grátis e simétrico: não fere a igualdade dos 100 pts; não confundir com "classe" ou "upgrade".
- **Valor ilustrativo:** +1 PA, 1× por arena, apenas na ativação de um navio aliado em arena. Sujeito a tuning.

#### A2. Empurrão de Mestre (Caronada × recife × fogo × enseada)

- **Fase:** MVP candidata · **Impacto / Esforço:** Alto / Baixo
- **Proposta:** Transformar o empurrão da Caronada em uma interação de terreno explícita e pré-visualizada: (1) alvo empurrado para **recife/banco** entra na célula e sofre **1 de dano ao Velame** (a regra de entrada em recife já existe; só se explicita que empurrão conta como entrar); (2) alvo empurrado para uma **área de piche aceso** sofre o dano de fogo no início do próximo turno se ainda estiver lá; (3) alvo empurrado para **fora da enseada** perde a proteção contra armas Longas; (4) alvo empurrado para fora de uma poça acesa escapa do fogo daquele turno. A pré-visualização de dano deve mostrar a cadeia inteira antes da confirmação.
- **Dor que resolve / fantasia:** hoje a Caronada é lida apenas como "22 de dano curto". Com o empurrão tático explícito, ela vira uma ferramenta de mestre ("empurrei o Galeão para o piche", "tirei a Fragata do abrigo"), e a fantasia do almirante que vence com o terreno se realiza sem criar regra nova de verdade — apenas consequências lógicas de regras que já existem.
- **Referências reais:** *Divinity: Original Sin 2* (empurrar/teleportar inimigos para superfícies e perigos é uma das principais expressões de maestria); *Into the Breach* (o jogo mostra exatamente o que cada ação fará, inclusive empurrões); *Assassin's Creed IV: Black Flag* (posicionamento e navegação em relação ao vento/terreno no combate naval, como inspiração de fantasia).
- **Riscos:** (1) precisa de decisão de regra: "célula bloqueada" inclui outro navio? Sugestão: manter simples, célula bloqueada = ilha/rochedo; navio ocupando não bloqueia, ou bloquear como regra explícita em help. (2) Evitar que o empurrão entre em loop com piche/fogo: limitar a 1 deslocamento de 1 célula por ataque. (3) Não cria arte nova; exige clareza de UI e testes de LoS/adjacência.
- **Valor ilustrativo:** manter os números do GDD (Caronada 6 pts, 2 PA, alcance 2, 22 de dano, empurrão 1 célula).

#### A3. Cobertura de Fumaça (fumaça que protege de verdade)

- **Fase:** pós-MVP / alavanca de playtest · **Impacto / Esforço:** Médio / Baixo
- **Proposta:** Navio cuja célula esteja dentro de uma **Cortina de Fumaça** recebe **+2 de Defesa** contra tiros diretos (Canhão Leve, Caronada, Canhão Longo, Tiro de Corrente); o Morteiro ignora esse bônus, assim como o fogo de piche. A fumaça continua bloqueando LoS apenas do Canhão Longo, conforme o GDD.
- **Dor que resolve / fantasia:** hoje a fumaça só bloqueia o Canhão Longo, o que a torna situacional demais e faz o Morteiro parecer sempre superior quando o meta for de tiro longo. A cobertura numérica dá ao jogador uma resposta tática de defesa ativa ("entrei na fumaça") e reforça a identidade de contra-arma do Morteiro.
- **Referências reais:** *XCOM: Enemy Unknown / XCOM 2* (cobertura e penalidades de tiro como base do posicionamento); *Divinity: Original Sin 2* (nuvens de fumaça que bloqueiam visão e alteram o campo); *World of Warships* (cortinas de fumaça usadas defensivamente para quebrar linha de visão e desengajar de tiros à distância).
- **Riscos:** **(1) conflita com a recomendação H.6 do GDD**, que optou por manter cobertura baixa sem bônus numérico; só adotar se o playtest mostrar Morteiro/Canhão Longo dominantes. (2) Empilhar +2 de Defesa com Evasão (+3), Restos de Blindagem (+4), Blindagem (+4 Armadura) e Brace pode travar o combate em arenas longas; testar isoladamente. (3) Mexe na fórmula da §5.4 e na pré-visualização; qualquer número precisa de uma única tabela de tuning.

#### A4. Fogo em Cadeia (piche propagado)

- **Fase:** pós-MVP · **Impacto / Esforço:** Médio / Baixo–Médio
- **Proposta:** Quando uma poça de piche é acesa, qualquer **outra poça apagada** cuja área 3×3 toque a área em chamas é acesa também (no início da rodada seguinte ou no fim da rodada, para manter a leitura), respeitando o limite de **1 poça ativa por navio** e o dano máximo de uma vez por rodada mesmo com poças sobrepostas. Aliados continuam sendo afetados, como na regra atual.
- **Dor que resolve / fantasia:** transforma "colocar piche e acertar o Morteiro" em um plano de mestre com preparação de campo, e dá palco a um efeito visual climático sem nova arma. A fantasia é o almirante que preparou o mar antes de a briga começar.
- **Referências reais:** *Divinity: Original Sin 2* (superfícies inflamáveis que se encadeiam e interagem entre si); *The Legend of Zelda: Breath of the Wild* (fogo e fenômenos ambientais se propagam de forma emergente, como referência de sensação).
- **Riscos:** (1) A combinação Morteiro + Barris de Piche já é apontada como risco de domínio no GDD §H.3; a propagação aumenta o teto de dano em área e pode exigir custo/limite mais rígido. (2) Mais eventos em cadeia para a IA prever e para o jogador entender; o log curto e a animação são obrigatórios. (3) Não testar junto com outras mudanças de dano de área.

#### A5. Último Canhão (Salva de Despedida)

- **Fase:** MVP opcional / pós-MVP leve · **Impacto / Esforço:** Médio–Alto / Baixo
- **Proposta:** Quando o Casco de um navio chega a 0 por dano de arma ou de fogo durante a arena, antes de ser removido ele pode fazer uma **Salva de Despedida**: escolher **1 arma instalada que ainda não tenha sido disparada naquele turno** e dispará-la contra um alvo válido, **sem custo de PA**, usando a fórmula de dano normal (ângulo, bônus, Armadura, Defesa, Brace). Se o navio afundar por Tempestade, recife ou outro efeito que não seja ataque/fogo, não há salva; a salva não dispara mais de uma vez por navio nem impede o afundamento definitivo.
- **Dor que resolve / fantasia:** é a concretização de "vender caro o próprio casco": navios feridos ainda são perigosos, abates precisam ser planejados e cada arena ganha um possível momento de virada. Reforça a fantasia do capitão que não abaixa a bandeira.
- **Referências reais:** *Hearthstone* (palavra-chave "Último Suspiro"/Deathrattle: efeito que dispara quando a criatura morre); *XCOM 2* (habilidades de reação/morte que punem abates descuidados, como inspiração para planejamento de abates); *Divinity: Original Sin 2* (planejar o abate considerando o que o alvo ainda pode fazer).
- **Riscos:** (1) Aumenta levemente a letalidade e a complexidade do cálculo de "matar ou não matar agora"; a pré-visualização deve indicar se o alvo ainda tem salva disponível. (2) Pode frustrar quem gastou 3 PA em um abate perfeito e leva um tiro de volta; é intencional, mas deve ser testado. (3) Se o navio morrer no próprio turno antes de atirar, a salva é justamente a única ação que ele fará; não permitir salva + ação normal depois.

#### A6. Abordagem (Gancho e Luta de Convés)

- **Fase:** pós-MVP · **Impacto / Esforço:** Alto / Médio–Alto
- **Proposta:** Nova ação universal (não ocupa slot): um navio adjacente a um inimigo gasta **2 PA** para abordar, causando dano fixo ao Casco que **ignora Armadura e ângulo** (ex.: 10), mas sofre Defesa e Brace normalmente; 1 uso por navio por turno. Alternativa mais temática: se o alvo afundar por essa ação, o abordador recupera uma pequena quantidade de Casco (ex.: 5), representando o saque — opção que precisa de teste por reforçar bola de neve.
- **Dor que resolve / fantasia:** hoje não existe forma de "lutar em pé de igualdade" no corpo a corpo; quem fecha a distância só tem a Caronada e acaba punido por canhões longos. A Abordagem dá aos Bucaneiros/Corsários agressivos uma fantasia pirata clássica e um vetor de pressão que não depende só de alcance.
- **Referências reais:** *Assassin's Creed IV: Black Flag* (abordagem após desgastar o navio, com recompensa de saque); *Sea of Thieves* (boardar o navio inimigo e disputar o convés como parte central do PvP naval).
- **Riscos:** (1) É um sistema novo, com animação/VFX, regra de adjacência, IA e balanceamento — **não colocar no MVP**. (2) Pode virar estratégia dominante e apagar o jogo de distância; limitar por turno e comparar com o custo de oportunidade da Caronada (22 de dano a 2 células). (3) A regra "se afundar recupera Casco" contraria o espírito de "toda perda é permanente" se for forte; preferir deixá-la como variante opcional ou descartá-la.

#### A7. Postura de Vigilância (Tiro de Reação)

- **Fase:** pós-MVP · **Impacto / Esforço:** Alto / Alto
- **Proposta:** No fim da ativação, em vez de converter o PA restante em Brace, um navio pode gastar **2 PA** para entrar em **Vigilância** até o início da sua próxima ativação: escolhe uma arma que ainda não tenha sido disparada nesse turno; o primeiro navio inimigo que, dentro do alcance e da LoS dessa arma, gastar PA para agir (mover, girar, atirar ou usar habilidade) é alvo de um tiro de reação ao fim dessa ação, com dano normal. Disparar a Vigilância consome a arma e encerra a postura.
- **Dor que resolve / fantasia:** dá conteúdo tático a "guardar PA" além do Brace passivo, pune aproximações descuidadas e cria o famoso dilema "atirar agora ou guardar o tiro para o inimigo que vai atravessar meu ângulo". Dá grande satisfação a quem lê o movimento do oponente.
- **Referências reais:** *XCOM: Enemy Unknown / XCOM 2* (Overwatch: tiro de reação contra inimigos que se movem; Suppression como penalidade de supressão); *Final Fantasy Tactics / Tactics Ogre* (reações e contra-ataques como camada de planejamento, sem ser a mesma regra de Vigilância).
- **Riscos:** (1) Interrupções fora do turno aumentam a duração das rodadas, a complexidade da IA e os casos de borda (LoS no momento do gatilho, fogo amigo, alvo que morre no meio da ação). (2) Pode tornar a aproximação frustrante e incentivar ainda mais o jogo estático; comparar com Brace em playtest. (3) Escopo alto: sistema de reação, animação e telemetria; não entra no MVP.

#### A8. Ventos de Travessia (vento dinâmico na arena)

- **Fase:** pós-MVP · **Impacto / Esforço:** Médio / Médio
- **Proposta:** A arena deixa de ser estática em relação ao vento: a cada rodada, uma direção de vento (revelada com uma rodada de antecedência) é mostrada na grade; um navio que gaste pelo menos 1 PA de movimento na direção do vento ganha **+1 PA de movimento** (ou outro bônus equivalente, sujeito a tuning) naquela ativação, respeitando o teto do PA total.
- **Dor que resolve / fantasia:** dá à arena o mesmo tipo de leitura de cenário que o tabuleiro já tem, incentiva movimento em vez de troca estática de tiros e cria decisões de posicionamento a cada rodada. A fantasia é o almirante que lê o vento e escolhe a borda de ataque certa.
- **Referências reais:** *Sea of Thieves* (direção do vento e ajuste de velas como base da navegação); *Sid Meier's Pirates!* (navegação dependente da direção do vento); *The Legend of Zelda: The Wind Waker* (vento como elemento central de navegação, inspiração de fantasia).
- **Riscos:** (1) Exige cálculo de movimento direcional na grade e leitura clara na UI; mal comunicado, vira "bônus aleatório". (2) Pode fugir do escopo do MVP por adicionar mais uma camada de regras; fica melhor como condição de arena pós-MVP. (3) A IA precisa usar o bônus de forma simples (valorizar a direção quando o movimento já ia naquele sentido).

---

### B. Tabuleiro e exploração

#### B1. O Farol como Ponto de Controle

- **Fase:** MVP opcional / pós-MVP · **Impacto / Esforço:** Alto / Médio
- **Proposta:** Cada mapa tem um setor de **Farol** fixo (reaproveitando o módulo de arte já existente), que **não é uma carta de missão**. No início da rodada, se apenas um jogador tiver pelo menos um navio no setor do Farol, ele recebe o efeito **Vigia do Farol** até o início da próxima rodada: todas as embarcações inimigas e seus movimentos ficam visíveis (com a visão normal de 3 setores / 1 em neblina continuando válida). Com navios dos dois lados no setor, ou nenhum, ninguém recebe.
- **Dor que resolve / fantasia:** o tabuleiro hoje é uma corrida por cartas de missão; falta um ponto de disputa territorial que persista e crie "rei da colina". O Farol dá um motivo para desviar um navio, pressionar o centro e disputar informação — a fantasia de controlar o arquipélago, não só coletar itens.
- **Referências reais:** *World of Warships* (pontos de captura que precisam ser mantidos/contestados); *Advance Wars / Wargroove* (controle de edifícios como eixo estratégico do mapa); *Civilization* (controle de maravilhas/território como vantagem estratégica de longo prazo, como inspiração).
- **Riscos:** (1) Camping: um navio parado no Farol pode ficar intocável se o Farol estiver longe; posicionar em área central e garantir que a Tempestade ou a própria disputa pressione. (2) O nome "Farol" colide com a missão "Posto de Vigia/Farol" do GDD; renomear um dos dois (ex.: missão "Posto de Vigia"; marco do mapa "Farol do Arquipélago") para evitar confusão. (3) IA precisa entender que vale desviar/contestar; implementar heurística simples (valoriza o Farol se estiver a ≤2 setores e sem missão mais próxima). (4) O efeito de revelação pode ser forte em neblina; testar duração e alcance.

#### B2. Carta de Vento (previsão e virada)

- **Fase:** MVP opcional / pós-MVP · **Impacto / Esforço:** Médio / Baixo
- **Proposta:** A direção do vento vigente no tabuleiro e a da **próxima virada** ficam sempre visíveis no HUD. A cada **3 rodadas** (valor ilustrativo), o vento muda para a direção anunciada; o bônus de +1 setor continua exatamente igual (só se move pelo menos 1 setor no sentido do vento vigente). A virada é anunciada com uma rodada de antecedência, para todos se planejarem.
- **Dor que resolve / fantasia:** hoje o vento é um bônus passivo de "+1 setor" que o jogador descobre no tabuleiro; prever a virada transforma o vento em ferramenta de roteiro ("vou cortar por aqui antes que o vento vire"). Reforça a fantasia do almirante navegador e adiciona decisão sem regra complexa.
- **Referências reais:** *Sid Meier's Pirates!* (navegação e rumo em função do vento); *Sea of Thieves* (vento como informação de navegação sempre presente); *Civilization VI* (previsão/planejamento de eventos do mapa como inspiração de leitura antecipada).
- **Riscos:** (1) A IA precisa planejar rota com a virada; começar com heurística simples (usar vento vigente; ignorar virada) e validar se não fica injusto. (2) Se a virada for frequente demais, a rota planejada frustra; testar 3–4 rodadas. (3) UI pequena no HUD do tabuleiro, mas com o indicador de vento já existente no Guia de Arte.

#### B3. Carga a Entregar (missão de coleta e entrega)

- **Fase:** pós-MVP · **Impacto / Esforço:** Médio / Médio
- **Proposta:** Novo tipo de missão: o navio coleta a carga no setor marcado, mas o bônus só é ativado quando ele **entrega a carga** em um setor de ancoradouro/farol designado (ex.: navio termina a ativação nesse setor). Enquanto carrega, o navio não pode coletar outra missão; se afundar antes de entregar, a carga desaparece e o bônus se perde. Na entrega, o bônus de combate fica vinculado ao navio e é consumido ao fim da próxima arena como os demais.
- **Dor que resolve / fantasia:** as missões atuais são "pise e ganhe"; a entrega cria um trajeto de risco, uma decisão de quando arriscar o portador e uma narrativa de contrabando/tesouro que combina com a fantasia pirata.
- **Referências reais:** *Sea of Thieves* (entregar tesouro em postos avançados é o ciclo central de risco/recompensa); *Death Stranding* (entregas como objetivo que estrutura rotas e riscos); *Gloomhaven* (objetivos de cenário que exigem mais do que "chegar e pegar", como inspiração).
- **Riscos:** (1) Alonga a partida e pode frustrar quem pega a carga e morre no caminho; não colocar no MVP. (2) Precisa de IA para rotear até a entrega e decidir se vale. (3) Exige mais clareza visual (ícone de carga no navio, setor de entrega) e mais uma carta/marcador; escopo médio.

#### B4. Missões com Risco (Carga Valiosa e Despacho com Prazo)

- **Fase:** pós-MVP · **Impacto / Esforço:** Médio / Baixo–Médio
- **Proposta:** Duas novas cartas de missão para o baralho (o GDD §E já prevê "novas cartas de missão/eventos" pós-MVP): (1) **Carga Valiosa** — o coletor recebe **dois bônus de combate de tipos diferentes** à escolha (ex.: Pólvora + Blindagem), mas sua posição fica revelada ao inimigo enquanto carregar a carga (como se tivesse um farol aceso sobre o casco) até a próxima arena; (2) **Despacho com Prazo** — a missão expira em **2 rodadas**; quem a coletar a tempo recebe o mesmo bônus de Náufrago (+1 PA no primeiro turno da próxima arena) e **+1 setor de Movimento no tabuleiro** até a Tempestade/consumo? (alternativa mais simples: o bônus de combate é o do Náufrago, apenas a corrida contra o relógio é a novidade).
- **Dor que resolve / fantasia:** cria decisões de **risco × recompensa** no tabuleiro (vale me expor para levar vantagem forte? vale desviar para uma missão que vai expirar?) e aumenta a variedade de rotas e encontros sem inflar regras.
- **Referências reais:** *Sea of Thieves* (tesouro valioso que precisa ser transportado e defendido); *XCOM 2* (objetivos cronometrados que forçam movimento e escolhas de risco); *Gloomhaven* (cartas de evento/objetivo com trade-offs).
- **Riscos:** (1) Bônus duplo na Carga Valiosa pode criar bola de neve; a penalidade de revelação precisa ser sentida. Testar como "um bônus escolhido entre dois disponíveis" ou "dois bônus apenas se o portador chegar com Casco ≤ 50%". (2) Interage com a neblina/visão: o portador revelado anula a ocultação; deixar claro no HUD. (3) IA precisa decidir se persegue o portador revelado; heurística simples resolve.

#### B5. Comboio ou Mensageiro (missão móvel)

- **Fase:** pós-MVP · **Impacto / Esforço:** Médio / Alto
- **Proposta:** Em vez de um setor fixo, surge no tabuleiro uma **embarcação neutra** (comboio/mensageiro) que se move até 2 setores por rodada em uma rota pré-definida; terminar a ativação adjacente a ela (ou no mesmo setor, se o mapa permitir) coleta o bônus; se ela sair do mapa ou for interceptada pelo outro lado, a missão termina sem bônus. Pode ser uma única carta especial por partida.
- **Dor que resolve / fantasia:** missões fixas são passivas; uma presa em movimento cria perseguição, encontros fora do roteiro e a fantasia de interceptar um mensageiro ou escoltar um comboio.
- **Referências reais:** *XCOM 2* (objetivos com prazo e extração que forçam movimento); *Sea of Thieves* (eventos emergentes e encontros no mar); *Advance Wars / Wargroove* (unidades/objetivos móveis no mapa como inspiração).
- **Riscos:** (1) Escopo alto: nova peça visual (navio neutro), pathfinding, rota, IA e regras de coleta/interceptação. (2) Pode alongar partidas; só pós-MVP, talvez dentro de um cenário em vez do modo base. (3) Por ser neutra e móvel, exige muita clareza para não confundir com navio de jogador.

#### B6. Última Posição Avistada (memória de guerra)

- **Fase:** MVP opcional leve / pós-MVP · **Impacto / Esforço:** Médio / Baixo
- **Proposta:** Quando um navio inimigo sai da visão tática, ele deixa de desaparecer por completo: fica um marcador esmaecido no **último setor onde foi avistado**, com a identificação do tipo e a rodada do avistamento, válido por 2 rodadas ou até ser visto de novo (valores ilustrativos). O marcador não revela a posição atual; é apenas memória do que era público.
- **Dor que resolve / fantasia:** reduz a "adivinhação" no tabuleiro quando o inimigo some atrás de neblina ou distância, e cria blefe genuíno ("ele sumiu por ali, mas já pode ter virado"). Mantém o valor do Posto de Vigia (que revela a posição atual) e da neblina.
- **Referências reais:** *Civilization* (névoa de guerra com memória do último estado visto); *StarCraft / Warcraft* (fog of war com memória de mapa e unidades, como inspiração).
- **Riscos:** (1) Pode enfraquecer um pouco a neblina e o Posto de Vigia; o marcador deve ser esmaecido e expirar rápido. (2) É mais uma camada de UI no tabuleiro; simples de desenhar (ícone de casco vazado com "?"), mas exige teste de legibilidade. (3) Não é obrigatório no MVP.

---

### C. Missões, eventos e objetivos alternativos

#### C1. Eventos de Maré (baralho de eventos de rodada)

- **Fase:** pós-MVP · **Impacto / Esforço:** Alto / Médio–Alto
- **Proposta:** Um baralho pequeno (6–8 cartas) de eventos de mar, revelados **uma rodada antes** (telegrafados) e válidos por 1 rodada ou por uma arena. Exemplos ilustrativos: **Brisa Forte** (bônus de vento do tabuleiro aumenta na rodada), **Calmaria** (sem bônus de vento), **Névoa Rolante** (visão tática reduzida ou faixa de neblina se desloca), **Maré de Sargaço** (recifes intransponíveis por 1 rodada, ou custam +1), **Arena de Correnteza** (vento dinâmico na próxima arena, ver A8). Nenhum evento dá atributo permanente nem altera o orçamento de 100 pts.
- **Dor que resolve / fantasia:** o tabuleiro e a arena podem ficar repetitivos entre partidas; eventos telegrafados mudam o plano de todos sem parecer injustiça e dão ao arquipélago a sensação de lugar vivo, com marés e clima.
- **Referências reais:** *Gloomhaven* (eventos de estrada/cidade que alteram a situação entre cenários); *Into the Breach* (ameaças ambientais e inimigas são telegrafadas com antecedência exata, princípio central de justiça); *Frostpunk* (eventos de mundo que forçam decisão sob pressão, como inspiração).
- **Riscos:** (1) Aleatoriedade percebida como punitiva se não for telegrafada ou se um evento anular a estratégia montada; sempre revelar com antecedência mínima de 1 rodada e permitir adaptação. (2) Infla a superfície de regras e a IA (cada evento precisa ser entendido pelo bot). (3) Só depois de o loop base estar estável; começar com 3–4 cartas e eventos que só mexam em terreno/vento, não em dano.

#### C2. Cenários de Batalha (objetivos alternativos)

- **Fase:** pós-MVP prioritário · **Impacto / Esforço:** Alto / Médio–Alto
- **Proposta:** 3–4 cenários jogáveis contra o bot (e depois em hotseat/online) que mantêm o orçamento fixo de 100 pts e mudam apenas a condição de vitória/objetivo: (1) **Assalto ao Farol** — quem controlar o setor do Farol por 2 rodadas consecutivas vence; afundar toda a frota continua sendo vitória alternativa; (2) **Caça à Capitânia** — cada lado designa uma Capitânia (ver A1); afundar a Capitânia inimiga vence imediatamente; (3) **Combate ao Comboio** — 1–2 transportes neutros avançam por uma rota até a saída; o atacante vence se afundar todos, o defensor vence se pelo menos um transporte conseguir escapar ou se afundar a frota inimiga; (4) **Emboscada na Névoa** — o atacante começa oculto e o defensor tem visão reduzida até o primeiro contato (variante de informação, testar com cuidado).
- **Dor que resolve / fantasia:** o Duelo base é sempre "afunde tudo"; cenários mudam o ritmo, dão razão para composições diferentes da mesma frota e realizam fantasias específicas (defender o farol, caçar o almirante inimigo, escoltar contrabando). É a fonte mais barata de rejogabilidade depois de Frotas Emblemáticas.
- **Referências reais:** *XCOM 2* (missões com objetivos variados: hackear terminal, proteger dispositivo, extrair VIP); *Memoir '44* (cenários com objetivos históricos e condições de vitória assimétricas); *Gloomhaven* (cenários com regras e objetivos próprios, rejogáveis).
- **Riscos:** (1) Cada cenário exige IA e testes próprios; começar por 1–2 (Assalto ao Farol e Caça à Capitânia, que reaproveitam regras das ideias B1/A1). (2) Objetivos assimétricos precisam de auditoria de justiça (ex.: Comboio exige compensação de pontos ou regra clara). (3) Não fazer no MVP; colocar como primeiro pacote de conteúdo pós-MVP.

#### C3. Cartas de Patente (objetivos pessoais)

- **Fase:** pós-MVP · **Impacto / Esforço:** Médio / Baixo–Médio
- **Proposta:** No início da partida, cada jogador recebe uma **Carta de Patente** secreta com um objetivo pessoal (ex.: "afunde um navio com fogo de piche", "vença uma arena sem usar Brace", "colete 3 missões"). Ao cumpri-la, ganha uma **Comenda** ao final da partida — título, selo e destaque na tela de Resultado — sem qualquer bônus de atributo, orçamento ou regra. Em partidas contra bot, as Comendas podem desbloquear cosméticos leves (bandeira, moldura, título), conforme o GDD §E já permite.
- **Dor que resolve / fantasia:** dá objetivo de segunda camada à partida e motivo para testar estilos diferentes ("hoje vou jogar de Morteiro"); a fantasia é a do almirante que busca glória e patente, não só a vitória.
- **Referências reais:** *Gloomhaven* (Battle Goals: objetivos pessoais secretos por cenário, com recompensa de progressão leve); *Hades* (lista de profecias/objetivos secundários que orientam metas de curto prazo); *XCOM 2* (apelidos, conquistas e memorial de soldados como camada de identidade).
- **Riscos:** (1) Se a recompensa der vantagem de regra, cria bola de neve e desvia do duelo; manter **puramente cosmética** ou, no máximo, uma "Comenda" que só aparece no resultado. (2) Objetivo secreto é difícil de esconder em hotseat; contra bot ou online é trivial. (3) Pode distrair o jogador do objetivo principal; usar como opção, não como regra obrigatória do duelo.

---

### D. Modos de jogo e rejogabilidade

#### D1. Frotas Emblemáticas (listas prontas de 100 pts)

- **Fase:** MVP candidata · **Impacto / Esforço:** Alto / Baixo
- **Proposta:** Um conjunto de 3–5 frotas pré-montadas de exatamente 100 pts, cada uma com nome, identidade visual/faccional e estilo de jogo claro, selecionáveis com 1 clique na Montagem para partida rápida, tutorial e desafio contra o bot. O jogador continua livre para montar a própria frota; as Emblemáticas são ponto de partida e vitrine de arquétipos. Exemplos válidos (custos conferidos contra o GDD):
  - **Enxame de Escunas** — 5× Escuna (Canhão Leve + Manobra de Evasão) = 5 × 20 = **100 pts** (exemplo do próprio GDD §3). Estilo: mobilidade, muitos tiros leves, objetivos de tabuleiro.
  - **Bateria de Fogo** — Galeão (Morteiro, Canhão Longo, Canhão Leve, Barris de Piche, Cortina de Fumaça) = 34 + 10 + 8 + 4 + 6 + 5 = **67**; Caravela (Caronada, Canhão Leve, Blindagem Reforçada) = 18 + 6 + 4 + 5 = **33**; total **100 pts**. Slots: Galeão 3 armas/2 skills; Caravela 2 armas/1 skill. Estilo: combos de área e linha de fogo.
  - **Baterias Gêmeas** — Fragata A (Canhão Longo, Canhão Leve, Velas de Corrida, Blindagem Reforçada) = 26 + 8 + 4 + 5 + 5 = **48**; Fragata B (Morteiro, Tiro de Corrente, Barris de Piche, Reparo de Emergência) = 26 + 10 + 5 + 6 + 5 = **52**; total **100 pts**. Slots: 2 armas/2 skills em cada. Estilo: duas caçadoras versáteis, dano direto + controle.
- **Dor que resolve / fantasia:** o jogador novo encara 4 cascos, 5 armas e 6 habilidades e pode travar ou montar frotas inválidas; as Emblemáticas ensinam arquétipos e entregam identidade imediata ("minha frota é o Enxame de Escunas"). Acelera o tempo até a primeira partida e dá variação barata contra o bot.
- **Referências reais:** *Into the Breach* (esquadrões pré-definidos com identidade forte, que servem de ponto de partida e de desafio); *XCOM: Enemy Unknown / XCOM 2* (papéis de unidade legíveis que orientam a montagem do esquadrão); *Slay the Spire* (decks iniciais por personagem como base de leitura de arquétipo).
- **Riscos:** (1) Presets desbalanceados viram "a frota certa" e matam a exploração; rotular como "ponto de partida", variar estilos e revisar após playtest. (2) Custos conferem, mas qualquer ajuste de atributos propostos no GDD (Casco, Velame, dano) não muda o custo em pontos; se o GD alterar custos da fonte, as Emblemáticas precisam ser recalculadas. (3) A IA do bot pode reaproveitar as Emblemáticas como frotas válidas, reduzindo o esforço de validação.

#### D2. Pacto do Almirante (modificadores opcionais de duelo)

- **Fase:** pós-MVP (fácil) · **Impacto / Esforço:** Alto / Baixo–Médio
- **Proposta:** Antes de um duelo contra o bot (e depois em partidas casuais), o jogador pode ativar **modificadores opcionais acumuláveis**, cada um com um nome temático e uma linha de efeito. Exemplos ilustrativos: **Tempestade Implacável** (Tempestade começa na rodada 6 em vez da 8), **Névoa Cerrada** (o tabuleiro inteiro conta como neblina densa), **Sem Reparos** (Reparo de Emergência indisponível), **Pólvora Rara** (cartas de Pólvora não surgem no tabuleiro), **Maré de Fogo** (uma poça de piche inicial já nasce acesa em cada arena). A conclusão concede apenas Comenda/título cosmético, nunca atributo ou vantagem persistente.
- **Dor que resolve / fantasia:** um jogo 1v1 contra bot com regras fixas tem vida útil curta; modificadores multiplicam situações e desafios sem produzir novas armas, navios ou biomas. A fantasia é "o almirante que escolhe o quão traiçoeiro o mar vai ser".
- **Referências reais:** *Hades* (Pact of Punishment: modificadores opcionais acumuláveis que aumentam o desafio em troca de recompensas); *Slay the Spire* (Ascension: níveis de dificuldade empilháveis que mudam regras/desafios); *XCOM: Enemy Unknown* (Second Wave: opções avançadas que alteram regras do jogo para veteranos).
- **Riscos:** (1) A maioria dos modificadores é flag de configuração, mas cada um precisa de texto claro, teste de combinações e IA que não quebre; validar em pares. (2) Não usar para "esconder" um balanceamento ruim do modo base: o duelo padrão precisa estar bom antes. (3) Recompensa precisa ser cosmética, coerente com o GDD §E; se virar poder, destrói a igualdade de 100 pts. (4) Não é conteúdo novo de fato, é variação — ótimo retorno por esforço, mas não substitui cenários/missões.

#### D3. Duelo Relâmpago (formato curto)

- **Fase:** pós-MVP (fácil) · **Impacto / Esforço:** Médio / Baixo
- **Proposta:** Opção de formato que mantém os 100 pts e acelera o relógio: Tempestade começa na rodada 5 (em vez da 8), começa com 3 missões ativas e o limite de rodadas cai proporcionalmente, mirando partidas de 10–15 min. Ideal para sessões curtas contra o bot, treino e playtest rápido.
- **Dor que resolve / fantasia:** parte do público-alvo busca "partidas curtas" (GDD §A.1); o formato completo de 20–35 min pode ser longo para uma pausa de almoço. O Relâmpago oferece a mesma fantasia comprimida.
- **Referências reais:** *Civilization* (configuração de velocidade de jogo "Rápida"); *Into the Breach* (partidas curtas e rejogáveis como formato central); *XCOM 2* (opções de tempo limite em missões, como paralelo de pressão).
- **Riscos:** (1) A Tempestade mais cedo pune composições lentas (Galeão) e reduz o número de arenas; é um formato alternativo, não o padrão. (2) Precisa de telemetria de duração antes de calibrar o valor; idealmente testar com 5, 6 e 7 rodadas. (3) Custo quase zero se a configuração de rodada já for parametrizada (o GDD §7.2 já pede dados de tuning fora do código).

#### D4. Desafio do Dia (semente comparável)

- **Fase:** pós-MVP · **Impacto / Esforço:** Médio / Médio
- **Proposta:** Um duelo com **semente fixa** (layout do tabuleiro, posições iniciais e tipos/posições de missões, frota do bot) compartilhada por todos, gerando uma pontuação simples (ex.: rodadas até vencer, Casco total preservado, missões coletadas). A semente muda a cada dia; contra bot pode funcionar offline, e online com placar depois. Reaproveita o gerador com seed já pedido no GDD §7.2.
- **Dor que resolve / fantasia:** dá um motivo diário para voltar ao jogo e um assunto comum entre jogadores ("conseguiu vencer o desafio de hoje?"), aumentando rejogabilidade com custo baixo de conteúdo.
- **Referências reais:** *Slay the Spire* (Daily Climb com semente fixa e ranking); *Wordle* (desafio diário compartilhado como fenômeno social, inspiração); *Hades* (corridas com variação de desafio e comparação de desempenho, inspiração).
- **Riscos:** (1) Placar global exige online/backend; offline ainda funciona como desafio pessoal e compartilhamento de resultado. (2) Pontuação precisa ser simples e não incentivar exploração de bugs. (3) Depende de determinismo de semente em todo o jogo (missões, IA, iniciativa); já previsto no GDD, mas exige testes.

---

### E. Identidade, facções e narrativa

#### E1. Doutrinas de Facção (Escolas de Guerra)

- **Fase:** pós-MVP (só com aval do usuário) · **Impacto / Esforço:** Alto (identidade) / Médio; balanceamento Alto
- **Proposta:** Cada facção ganha **2 Doutrinas** escolhidas na montagem, cada uma alterando uma única regra da facção sem mudar custos, slots ou o orçamento de 100 pts. Exemplos **ilustrativos e não balanceados**: Corsários — *Linha de Batalha* (aliados a ≤2 células entre si recebem +1 de Defesa contra tiros diretos) e *Engenharia de Cerco* (Reparo de Emergência recupera +5 de Casco); Bucaneiros — *Ousadia* (Caronada empurra 2 células em vez de 1) e *Pólvora Suja* (a Cortina de Fumaça dura +1 rodada). Os números são apenas para dar concretude à ideia; cada doutrina precisaria de auditoria de poder.
- **Dor que resolve / fantasia:** hoje Corsários e Bucaneiros são só cosméticos; a fantasia de "marinheiro disciplinado × fora-da-lei" não aparece nas decisões de jogo. Doutrinas dão identidade mecânica sem novos assets grandes.
- **Referências reais:** *Root* (facções assimétricas com regras e estilos distintos, mas balanceadas por design); *StarCraft* (raças assimétricas com identidades claras de jogo); *Into the Breach* (esquadrões com regras próprias que mudam o jeito de jogar sem inflar o jogo).
- **Riscos:** **(1) Conflita frontalmente com o GDD §B.2**, que define facções cosméticas para garantir justiça competitiva e dobrar a leitura sem dobrar custo de arte. (2) Aumenta muito a superfície de balanceamento (8+ combinações de doutrina); exige playtest longo. (3) Pode criar "pay-to-win" percebido se uma doutrina for mais forte; nunca usar no MVP. **Recomendação:** deixar esta ideia como aposta pós-MVP de alto risco, só se o usuário quiser abrir mão da simetria de regras entre facções — caso contrário, descartar e investir em E2/D1 para identidade.

#### E2. Diário de Bordo & Comendas (identidade narrativa)

- **Fase:** MVP candidata leve (resumo) / pós-MVP (expandido) · **Impacto / Esforço:** Médio / Baixo
- **Proposta:** Na tela de Resultado, gerar automaticamente um **Diário de Bordo** curto da partida, com 2–4 linhas narrativas e 1–2 títulos/Comendas conquistados conforme eventos reais do jogo (ex.: "Herói do Farol", "Carrasco do Morteiro", "Almirante sem Reparos", "Frota intacta"). Os títulos são puramente cosméticos; nomes de navios e frases curtas de sabor por facção (texto, sem dublagem) podem aparecer na Montagem e no tabuleiro.
- **Dor que resolve / fantasia:** o jogo tem tom e facções fortes no Guia de Arte, mas a experiência de fim de partida pode virar só "vitória/derrota + números". O Diário de Bordo transforma eventos mecânicos em memória ("essa partida foi a do Último Canhão") e dá personalidade Corsária/Bucaneira sem cutscenes.
- **Referências reais:** *Hades* (falas e crônicas que dão personalidade a cada corrida, com texto curto e reativo); *XCOM 2* (apelidos, memorial e resumo de campanha como camada de vínculo com as unidades); *Into the Breach* (resumo de resultados e carreira como leitura de desempenho, inspiração).
- **Riscos:** (1) Texto genérico ou repetitivo vira ruído; eventos devem ser disparados por condições reais e variar. (2) Localização/idioma: manter textos curtos e parametrizáveis. (3) Não pode virar bônus de regra; é só narrativa/cosmético. (4) Baixo custo no MVP se ficar restrito a um resumo de 3 linhas com 5–8 medalhas.

---

### F. Decisão e leitura tática (interface que aprofunda o jogo)

> Estas ideias não adicionam regras: mudam como o jogador lê as regras existentes. Por isso têm alto retorno e baixo risco de balanceamento — são as mais "baratas" da lista.

#### F1. Mapa de Ameaça (prévia de perigo inimiga)

- **Fase:** MVP candidata · **Impacto / Esforço:** Alto / Médio
- **Proposta:** Um botão (ou segurar uma tecla) exibe no campo a **ameaça potencial** de cada navio inimigo para a próxima ativação dele, considerando PA, armas instaladas, alcance, LoS e estados atuais (ex.: Sobrecarga): células que podem ser alvo de tiro direto, área 3×3 do Morteiro, zonas de piche/fogo existentes. A visualização é opcional e desligável, e não revela nada que não seja público.
- **Dor que resolve / fantasia:** o jogador novo descobre o custo de um posicionamento errado só depois de levar o tiro; prévias reduzem frustração e ensinam alcance/LoS/ângulo "na prática". Para o veterano, permite planejar "onde ficar seguro agora" e transforma informação em decisão tática de verdade.
- **Referências reais:** *Into the Breach* (telegrafia exata do que os inimigos farão na próxima rodada é a alma do jogo); *XCOM 2* (prévia de linha de tiro e resultado esperado antes de confirmar a ação); *Divinity: Original Sin 2* (destaque de áreas de efeito e alcance antes de conjurar).
- **Riscos:** (1) Calcular LoS/alcance para todos os inimigos pode custar desempenho; limitar à ativação selecionada ou calcular por demanda. (2) Pode haver sobreposição visual com a grade; usar camada própria e transparência, conforme o Guia de Arte §6/§10. (3) Se o jogador achar que "o jogo fica fácil", manter como opção (não obrigatória) e medir compreensão e vontade de repetir. (4) Com 5 navios inimigos, a poluição visual pode ser alta; mostrar por aliado selecionado.

#### F2. Mesa Aberta (estado público de cada navio)

- **Fase:** MVP candidata · **Impacto / Esforço:** Médio–Alto / Baixo
- **Proposta:** Ao clicar ou passar o mouse sobre qualquer navio (aliado ou inimigo), um painel compacto mostra **o que ele já fez nesta rodada/arena**: armas já disparadas, habilidades usadas e usos restantes, bônus de missão carregados, Blindagem/Evasão/Sobrecarga ativas e duração. Nada de informação oculta: é o que numa mesa de tabuleiro o jogador veria de relance pelas cartas viradas.
- **Dor que resolve / fantasia:** com até 5 navios por lado, acompanhar quem já atirou, quem tem Reparo disponível e quem carrega qual bônus exige muita memória ou anotações; a interface atual do Guia de Arte já mostra parte disso só do navio ativo. Expor o estado público reduz esquecimentos, acelera o turno e permite contra-jogadas inteligentes ("o Morteiro dele já atirou; posso avançar").
- **Referências reais:** *Hearthstone* (barra de histórico de ações dá transparência sobre o que já foi usado); *Into the Breach* (intenção e estado inimigos são explícitos, sem depender de memória); *World of Warships* (ícones de status e consumíveis visíveis sobre as unidades, como inspiração de leitura rápida).
- **Riscos:** (1) Excesso de painéis pode poluir; usar painel lateral ao selecionar, e ícones pequenos sobre a base só para o essencial. (2) A prévia de "usos restantes" precisa ser exata para não mentir; é a mesma tabela de tuning dos dados. (3) No hotseat, esconder nada além do que a regra já esconde.

#### F3. Prévia de Engajamento (quem entra na arena?)

- **Fase:** MVP candidata · **Impacto / Esforço:** Médio / Baixo
- **Proposta:** Antes de confirmar o Engajamento, destacar no tabuleiro todos os navios de ambos os lados dentro do raio de **2 setores do navio atacante** que serão puxados para a arena, com um contador (ex.: "você leva 2 navios; o inimigo leva 1") e um destaque diferente para o navio que declarou. A prévia também indica o setor de contato (origem da arena).
- **Dor que resolve / fantasia:** a regra do raio de 2 setores é simples no papel, mas fácil de esquecer no meio da partida; o jogador declara engajamento achando que vai pegar um navio e acaba puxando a frota inteira. A prévia transforma um "erro de interface" em decisão informada sobre onde e quando brigar — exatamente a pergunta central do ciclo de engajamento (GDD §2.2).
- **Referências reais:** *XCOM 2* (prévia de cobertura, alcance e alvos antes de confirmar movimento/tiro); *Divinity: Original Sin 2* (prévia de alcance e área de efeito antes de conjurar); *Into the Breach* (resultado das ações é mostrado antes da confirmação).
- **Riscos:** (1) Baixo risco de balanceamento (só expõe regra existente). (2) Pode reduzir a "surpresa" de engajamentos desastrosos, mas isso é desejável em um jogo que se propõe tático e legível. (3) A UI precisa indicar claramente o raio de 2 setores a partir de **cada** navio candidato, não só do selecionado.

---

## 4. O que NÃO recomendo agora e por quê (armadilhas de escopo)

| Armadilha | Por que não agora | Se um dia fizer sentido |
| :--- | :--- | :--- |
| **Novas armas, habilidades ou embarcações no MVP** (ex.: arma incendiária dedicada, 5º casco) | O GDD §D.4 já corta conteúdo novo para o MVP; cada arma/habilidade adiciona ícone, objeto no convés, regra, prévia, IA e casos de teste. O combo de piche já está resolvido com o Morteiro (§H.3). | Só pós-MVP, quando o uso das 5 armas/6 habilidades atuais estiver dentro das metas de §G.2; uma arma incendiária dedicada é a primeira candidata natural. |
| **Tiro direcionado ao Velame** | O GDD §H.4 decidiu manter Velame ferido só por recifes; mirar no velame exige nova mira, nova prévia, novo balanceamento e enfraquece a identidade de controle do Tiro de Corrente. | Pós-MVP, se o playtest mostrar Velame irrelevante; mesmo assim, testar como opção, não regra base. |
| **Retirada/desengajamento na arena** | O GDD §H.5 mantém fora do MVP; permite "resetar" luta ruim, incentiva fuga e alonga partidas; a Tempestade já garante o fim. | Pós-MVP, se o playtest indicar frustração com engajamentos ruins; saída por borda com perda de bônus e/ou PA. |
| **Abordagem (A6) e Postura de Vigilância (A7) no MVP** | São sistemas novos (reação fora do turno, corpo a corpo, animação, IA, casos de borda) que multiplicam o custo de programação e o risco de bugs antes de o loop base estar validado. | Pós-MVP, como pacote de "combate avançado", depois de Frotas Emblemáticas, Capitânia e prévias. |
| **Doutrinas assimétricas de facção no MVP (E1)** | Derrubam a simetria de regras de B.2, que é a garantia de justiça competitiva com orçamento fixo; a superfície de balanceamento explode para um estúdio pequeno. | Pós-MVP, só se o usuário aceitar abrir mão da simetria; antes disso, investir em Capitânia e Diário de Bordo para identidade. |
| **Novos biomas, monstros marinhos ou magia** (kraken, sereias, ilhas flutuantes) | Estouram o orçamento de arte/IA e contrariam o tom "sem magia nem fantasia sobrenatural" (GDD §B.3). Os 5 biomas do §D.3 já são pós-MVP. | Não antes de os 3 layouts do Arquipélago do Farol estarem bem testados; monstro marinho só se o usuário quiser mudar o tom do jogo. |
| **Online, ranked, liga, passe de batalha e loja de vantagens** | Já cortados no GDD §D.4; rede, matchmaking, anti-trapaça e backend multiplicam o esforço e podem inviabilizar o vertical slice. | Seguir a ordem do GDD §D.4: primeiro loop validado localmente, depois online/convites e, só ao final, ranked com recompensa cosmética. |
| **Campanha, cutscenes, dublagem e narrativa ramificada** | Custo altíssimo de produção (arte, voz, escrita, localização) para um jogo cujo núcleo é o duelo fechado; o GDD §B.3 pede narrativa curta de menu. | Pós-MVP, no máximo uma campanha curta de 5–6 duelos com textos de abertura/fechamento, sem dublagem (já prevista em §D.1). |
| **Evolução de navios, upgrades, ouro, loja ou árvore de talentos** | Rompe o pilar "orçamento é destino" e a igualdade dos 100 pts (GDD §A.3/§E); qualquer vantagem paga ou acumulada destrói o equilíbrio competitivo. | Nunca como poder; no máximo cosméticos de maestria (GDD §E). |
| **Aleatoriedade pesada no combate** (dado de dano, acerto/erro, crítico aleatório) | O jogo se vende como "tática legível" com pré-visualização exata do dano (GDD §A.3/C.3); aleatoriedade no tiro contradiz a fórmula §5.4 e a promessa de justiça. | Nunca no combate base. Aleatoriedade só em conteúdo telegrafado (eventos de maré, posição de missões, composição do bot). |
| **Eventos/missões que punem sem aviso** (ex.: "o mar afunda um navio aleatório", bônus secretos que dão vantagem de atributo) | Contradizem os pilares de legibilidade e de vantagem temporária; criam frustração e sensação de injustiça, especialmente contra bot. Eventos só devem ser telegrafados (C1) e bônus de objetivo pessoal só cosméticos (C3). | Eventos sempre anunciados com 1 rodada de antecedência e efeitos que só mexam em terreno/vento, não em dano direto inesperado. |
| **Editor de mapas, replay/espectador e mobile/console** | Já cortados no GDD §D.4; consomem tempo de engine/UI sem validar a diversão central. | Pós-MVP, somente depois de online e conteúdo estarem estáveis; mobile/console nem estão na visão atual (§A.1). |
| **Coleta-e-entrega (B3) e missão móvel (B5) no MVP** | Alongam as partidas e exigem IA/pathfinding e arte novos (navio neutro, ancoradouro); a meta é 20–35 min no MVP. | Pós-MVP, começando por B3 como carta de missão; B5 de preferência dentro de um cenário (C2), não no modo base. |

---

## 5. Roteiro sugerido de experimentos e critérios de descarte

Como o GDD §G.3 pede mudanças controladas (2–3 números por rodada, registrar hipótese e métrica), uma sequência possível para as ideias aprovadas:

1. **Onda 1 — MVP, custo baixo (somente dados, UI e 1 regra leve):**
   - **Frotas Emblemáticas (D1)** + **Capitânia (A1)** + **Pacote Leitura Tática (F1–F3, começando por F3 e F2, com F1 simplificado)** + **Empurrão de Mestre (A2)**.
   - Hipótese: aumenta compreensão (≥80% explicam PA/Brace/ângulo após 1 partida), reduz erros de engajamento e aumenta "vontade de repetir" (≥60%), sem alterar duração-alvo (20–35 min) nem bola de neve (≤75%).
2. **Onda 2 — MVP opcional, uma regra por vez:**
   - **Último Canhão (A5)**, **Carta de Vento (B2)**, **Farol como Ponto de Controle (B1)** e **Última Posição Avistada (B6)** — testar isoladamente; manter no máximo uma ou duas no MVP se não alongarem partidas nem inflarem o help.
3. **Onda 3 — pós-MVP barato (maior retorno por esforço):**
   - **Pacto do Almirante (D2)**, **Duelo Relâmpago (D3)**, **Missões com Risco (B4)**, **Diário de Bordo & Comendas (E2)**, **Cartas de Patente (C3)**.
4. **Onda 4 — pós-MVP de maior escopo (validar depois do loop e do online):**
   - **Cenários de Batalha (C2)** com **Assalto ao Farol** e **Caça à Capitânia** primeiro; depois **Carga a Entregar (B3)**, **Eventos de Maré (C1)**, **Fogo em Cadeia (A4)** e **Desafio do Dia (D4)**.
5. **Onda 5 — apostas altas, só com aval explícito do usuário:**
   - **Cobertura de Fumaça (A3)** (se o meta de tiro longo dominar), **Abordagem (A6)**, **Postura de Vigilância (A7)**, **Ventos de Travessia (A8)**, **Comboio/Mensageiro (B5)** e **Doutrinas de Facção (E1)**.

**Critérios de descarte (para qualquer ideia que chegue ao protótipo):**

- A regra não cabe em **3 linhas de ajuda** ou exige mais de um parágrafo para o jogador entender — cortar ou simplificar.
- A IA do bot **não consegue usar** a mecânica sem heurística específica muito complexa — adiar para pós-MVP.
- A duração mediana passa de **35 min** ou o percentil 90 de **45 min** (GDD §G.2) — cortar ou transformar em formato opcional (D3).
- A métrica de **bola de neve** passa de **75%** — reduzir bônus/efeitos da ideia antes de mexer na persistência de Casco/Velame (GDD §H.1).
- A **compreensão** de PA, Brace e ângulo cai abaixo de 80% — a ideia adicionou ruído, não profundidade.

---

## 6. Fechamento

Este documento é um **menu de propostas**, não uma decisão. Nenhum arquivo do GDD ou do Guia de Arte foi alterado, e nenhum agente além do Orquestrador recebeu estas ideias. Sugestão de encaminhamento: o usuário escolhe 2–4 ideias (por exemplo, as da Onda 1), o Game Designer detalha as regras/números em proposta separada e o playtest valida com as métricas do GDD §G.2.

*Arquivo gerado como proposta de pesquisa — [RELATÓRIO DE PESQUISA] para o Orquestrador → Produtor/Game Designer.*
