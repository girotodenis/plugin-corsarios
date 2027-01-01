# Guia de Arte — Corsários vs Bucaneiros

**Responsável:** Diretor de Arte e Designer de Interface (UI/UX)  
**Fontes:** `BRIEFING_FONTE.md` (GDD enxuto do usuário, vinculante), `GDD_v1.0_Core_Loop.md`, `GDD_v1.1_Completo.md` (Game Designer; §H.3 define o Morteiro como ignição do piche) e `IDEIAS_ENRIQUECIMENTO_GAMEPLAY.md` (Pesquisador; seções F e B1, base das Ideias 3 e 5 aprovadas pelo usuário). Terminologia, navios, custos, PA, armas, skills, missões e biomas seguem o briefing; nomenclatura de tabuleiro/arena, estados e sinais visuais foram alinhados ao GDD v1.1. `GDD_v1.2_Completo.md` (Game Designer; §§I, J e L: Pacote Leitura Tática, Farol do Arquipélago e nomes canônicos) publicado e conferido — a terminologia e os comportamentos de arte foram harmonizados à v1.2 (ver §7 e §14). A revisão editorial v1.2.2 (31/12/2026) ajustou apenas a terminologia do uso do **Reparo de Emergência** para "1 uso por arena, redefinido ao entrar em nova arena", conforme decisão do Produtor registrada em `DECISOES_TECNICAS.md` (§9.2, D22) e no `GDD_v1.2_Completo.md` §K — sem mudança de regra. Valores numéricos do GDD marcados como proposta (Casco, Velame, movimentos, alcances, dano, Tempestade, fogo de piche) são sujeitos a tuning e não devem ser gravados em arte sem validação do Produtor.  
**Abrangência:** estratégia tática em turnos, 1v1, tabuleiro isométrico (9×9 **setores**, proposta) + arena naval isométrica (12×12 **células**, proposta), até 5 embarcações por jogador, orçamento fixo de 100 pontos. Fases: Montagem → Tabuleiro → Arena → Retorno → Fim.  
**Convenção:** tudo que é acréscimo criativo do Diretor de Arte (sem alterar regras) está marcado como **[Proposta de Arte]**; itens das aprovações do usuário são marcados como **[Aprovado pelo usuário — Ideia 3]** ou **[Aprovado pelo usuário — Ideia 5]**.

---

## 1. Conceito e direção visual

**Fantasia visual:** Era da Navegação (séculos XVII–XVIII), sem magia nem fantasia: pólvora, vento, madeira, latão e sal. Dois lados da mesma moeda marítima — **Corsários** (privateiros disciplinados, bandeira de Estado, latão limpo) contra **Bucaneiros** (fora-da-lei, velas remendadas, ferro oxidado e piche). O tom é aventura tática com peso histórico, legível e vibrante, nunca caricato nem sombrio em excesso.

**Tom e cenário:** pirata/tropical de águas do Caribe e Atlântico sul — mar turquesa-escuro, ilhas rochosas e calcárias, enseadas abrigadas, recifes, faróis e neblina de fim de tarde. Luz dourada baixa, sombras longas e quentes sobre água fria.

**Estilo proposto:** **2D isométrico pintado à mão** (sprites de alta resolução em perspectiva 2:1, pintura digital com formas limpas e textura pictorial leve, sem pixel art denso).  
**Justificativa (2–3 linhas):** o GDD exige leitura instantânea de alcance, linha de visão, ângulo de tiro e PA tanto no tabuleiro quanto na arena; silhuetas fortes e um número fechado de cores dão essa clareza melhor que detalhe fino. Pintar os sprites permite comunicar dano de casco e de velame diretamente no navio (rachaduras, velas rasgadas) e reaproveitar o mesmo tileset entre tabuleiro e arena sem custo de malha, rig ou iluminação dinâmica.  
**Alternativa para time solo:** **3D estilizado low-poly com iluminação pintada** (Blender + texturas hand-painted em atlas único): cria-se 1 malha por casco e trocam-se apenas velas/bandeiras/placas entre facções, eliminando a pintura de 4 direções × 6 estados por navio. Troca-se controle fino de silhueta por economia de frames; se o artista for solo e quiser entrega rápida, esta é a via mais barata.

**[Proposta de Arte]** Ambas as facções usam os **mesmos 4 chassis de casco** (Escuna, Caravela, Fragata, Galeão), diferenciados por um "kit de facção": velas, bandeiras, placas, latão/ferro e ornamentos. Isso dobra o conteúdo percebido com metade dos assets e mantém a leitura tática justa — o jogador reconhece o papel do navio pela silhueta antes de reconhecer a facção.

---

## 2. Paleta de cores (HEX)

### Base do mundo
| Função | Cor | HEX | Uso |
| :--- | :--- | :---: | :--- |
| Mar profundo | Azul-petróleo | `#0E2A3A` | Fundo do tabuleiro, arena, painéis escuros de HUD |
| Mar raso / enseada | Azul-turquesa | `#16465A` | Água rasa, variação de profundidade, abrigos |
| Espuma / reflexo | Turquesa-claro | `#2A7C8C` | Esteira, quebra de onda, luz do sol |
| Madeira escura | Castanho-escuro | `#6B4226` | Casco, convés, estruturas portuárias |
| Madeira clara | Carvalho | `#8C5A34` | Mastros, vergas, detalhes de convés |
| Contorno / sombra | Carvão quente | `#26201E` | Contornos de UI e ícones, pólvora, sombra |
| Pergaminho / UI | Creme | `#F4EBD9` | Texto principal, placas de informação |

### Identidade das facções
| Facção | Primário | Secundário / metal | Vela | Traço visual |
| :--- | :---: | :---: | :---: | :--- |
| **Corsários** | Azul-imperial `#1E3A6D` | Latão `#D4A03C` | Marfim `#EDE3C8` | Linhas retas, simetria, brasão gravado, latão polido |
| **Bucaneiros** | Vermelho-sangue `#A63232` | Ocre-oxidado `#C97B36` | Linho sujo `#C9B79A` | Assimetria, remendos, bandeiras rasgadas, ferro enferrujado |
| **Neutro / ambiente** | Pedra `#6E7A75` | Areia `#D6BE8E` | Neblina `#B8C9C6` | Ilhas, recifes, farol, clima |

### Feedback tático (prioritário sobre a cor da facção)
| Sinal | Cor | HEX | Forma / padrão associado |
| :--- | :--- | :---: | :--- |
| Aliado / seleção | Ciano | `#5FE3D6` | Anel sólido sob o navio + triângulo apontador |
| Inimigo | Coral | `#FF5B4A` | Anel tracejado + losango |
| PA disponível | Verde | `#7BE38E` | Pips de bala de canhão preenchidos |
| PA gasto / indisponível | Cinza-frio | `#69777E` | Pip vazado, sem preenchimento |
| Dano / perigo | Vermelho-vivo | `#FF5B4A` | Barra de casco com rachadura + ícone de impacto |
| Reparo de Casco | Verde-menta | `#7BE38E` | Ícone de martelo/remendo + seta para cima; na v1 recupera apenas Casco (Reparo de Emergência), não Velame |
| Alerta / bônus ativo | Âmbar | `#F2A541` | Etiqueta com borda dupla e ícone do bônus |
| Fogo / pólvora | Laranja | `#E85D2A` | Chama animada + halo quente |
| Ângulo de tiro favorável | Âmbar | `#F2A541` | Arco/seta no flanco ou popa do alvo |

**Regra de ouro:** aliado sempre ciano, inimigo sempre coral, **independentemente de quem jogue com Corsários ou Bucaneiros**. Assim um espelho de facções continua legível, e a identidade da facção fica nas velas, bandeiras e materiais. **[Proposta de Arte]**

**Legibilidade medida (WCAG, calculada sobre `#0E2A3A`):** `#F4EBD9` 12,57:1 · `#5FE3D6` 9,53:1 · `#7BE38E` 9,37:1 · `#F2A541` 7,25:1 · `#D4A03C` 6,30:1 · `#FF5B4A` 4,85:1. Sobre pergaminho `#F4EBD9`: `#26201E` 13,56:1 · `#1E3A6D` 9,43:1 · `#A63232` 5,68:1. Todos os pares de texto atendem AA (≥4,5:1); `#69777E` (3,22:1) serve apenas para elementos desabilitados/não textuais.

### Cores adicionais — [Aprovado pelo usuário — Ideias 3 e 5]
| Função | Cor | HEX | Contraste sobre `#0E2A3A` | Uso e redundância |
| :--- | :--- | :---: | :---: | :--- |
| Camada Mapa de Ameaça | Violeta-ameaça | `#C879E8` | 5,21:1 | Exclusiva da prévia opcional de perigo; nunca reutiliza ciano (aliado) nem coral (inimigo). Diferencia tipos por padrão: hachura diagonal = tiro direto, pontilhado = área 3×3 do Morteiro, halo âmbar/laranja + chama = piche/fogo |
| Luz do Farol / Vigia | Amarelo-lanterna | `#F6E2A0` | 11,56:1 | Feixe do Farol do Arquipélago, selo 'Vigia do Farol' e marcador de navio revelado; sempre acompanhado de ícone de farol/olho e texto de duração |

---

## 3. Referências visuais e "o que evitar"

**Referências (inspiração de linguagem, sem copiar IP, personagens, logos ou assets):**
- **Pintura naval dos séculos XVII–XVIII** (Willem van de Velde, Claude-Joseph Vernet, J. M. W. Turner): luz baixa sobre o mar, volume de nuvens e fumaça de canhão, dramática sem ser sombria.
- **Cartas náuticas e gravuras antigas**: rosa dos ventos, linhas de rumo, molduras de latão e pergaminho para a linguagem de UI.
- **XCOM: Enemy Unknown / XCOM 2**: hierarquia de HUD tático, feedback de ação por ponto e leitura de cobertura.
- **Divinity: Original Sin 2**: telegrafia de alcance/linha de visão, combinações de elementos (piche + fogo, fumaça) e terreno que muda o combate.
- **Into the Breach**: clareza de grade isométrica, silhuetas curtas e risco comunicado antes do turno.
- **Sea of Thieves**: proporção exagerada de velas e cascos, paleta marítima estilizada, sensação de madeira e sal.

**O que evitar:**
- Fotorrealismo de água, velas ou metal (quebra a coerência com silhuetas estilizadas e derruba a leitura).
- Mar muito saturado ou com reflexos espelhados: o fundo precisa ficar atrás das unidades.
- Navios pequenos demais para diferenciar casco de velame, ou mastros que se confundam com ilhas.
- UI translúcida sobre o mar sem fundo escuro; números pequenos; tipografia ornamental usada em dados de PA/custo.
- Partículas e fumaça em excesso cobrindo o tabuleiro ou a arena.
- Depender só de cor para aliado/inimigo, dano ou bônus; usar vermelho e verde como único par de distinção.
- Símbolos, brasões ou bandeiras reconhecíveis de IP real; violência gráfica ou sangue (o GDD resolve combate por casco/velame e afundamento).

---

## 4. Identidade visual das embarcações, armas e equipamentos

Todas as proporções abaixo são **[Proposta de Arte]** para manter hierarquia imediata de tamanho e papel tático: **Escuna < Caravela < Fragata < Galeão**. Nomes, custos, PA e slots são exatamente os do GDD.

| Embarcação | Custo / PA | Papel (GDD) | Silhueta e proporções | Materiais e acabamento | Detalhe que comunica o papel |
| :--- | :---: | :--- | :--- | :--- | :--- |
| **Escuna** | 12 pts / 6 PA | Batedora / captura rápida | Baixa, longa e fina; 1 mastro inclinado à proa, vela triangular/latina; proa afiada, popa rasa | Casco de madeira clara, pouca blindagem, cordagem exposta | Leveza: vela agressiva, leme grande, sem castelo de popa; parece capaz de virar rápido |
| **Caravela** | 18 pts / 5 PA | Versátil / suporte | Média, equilibrada; 2 mastros (verga quadrada + latina), convés limpo com popa moderada | Madeira de casco + reforço de latão/ferro, velas bem costuradas | Convés aberto e organizado, caixotes de reparo e equipamentos visíveis; postura estável |
| **Fragata** | 26 pts / 6 PA | Caçadora / alto dano | Longa e esguia; 3 mastros altos, muitas portas de canhão em fila, proa cortante e afiada | Casco escuro, ferro reforçado na linha d'água, velas grandes e tensas | Baterias laterais em evidência, canos longos apontando para fora, perfil ofensivo |
| **Galeão** | 34 pts / 4 PA | Tanque / artilharia pesada | Larga, alta e pesada; 3 mastros robustos, castelo de popa alto e proa maciça, bordas altas | Madeira escura espessa, placas de ferro rebitadas, latão pesado | Volume de casco e blindagem visíveis; convés superior com morteiros e torres; parece difícil de afundar |

**Variação por facção (kit aplicado sobre o mesmo chassis):** Corsários recebem faixas azul-imperial `#1E3A6D`, filetes de latão `#D4A03C`, velas marfim simétricas e brasão oficial; Bucaneiros recebem faixas vermelho-sangue `#A63232`, placas de ferro oxidado `#C97B36`, velas linho remendadas e trapos irregulares no mastro. **[Proposta de Arte]**

### Design das armas (visível no convés e nos ícones)
| Arma | Leitura visual | Material e detalhe |
| :--- | :--- | :--- |
| **Canhão Leve** | Cano curto-médio, calibre limpo, montagem compacta | Latão ou ferro limpo, carro de madeira leve; silhueta simples e confiável |
| **Caronada** | Tubo curto e gordo, boca larga, trilho curto de deslizamento | Ferro escuro reforçado, base de impacto; comunica dano pesado a curta distância e empurrão |
| **Canhão Longo** | Cano comprido e fino, montagem firme, mira frontal | Ferro polido com anéis de reforço; anunciar recuo longo e exigência de linha de visão limpa |
| **Morteiro** | Tubo curto inclinado para cima, base reforçada e travessa | Ferro fundido, anel de elevação, marcação de arco no ícone; lê-se "tiro em arco sobre cobertura" |
| **Tiro de Corrente** | Duas balas unidas por corrente visível | Corrente de ferro escuro com elos grossos; no impacto, vela enredada e ícone de redução de PA |

### Design de equipamentos e habilidades de convés
| Equipamento / Skill | Leitura visual no navio e no ícone |
| :--- | :--- |
| **Blindagem Reforçada** | Placas duplas de madeira/ferro com rebites ao longo do costado; ícone de escudo de placas |
| **Velas de Corrida** | Velas extras, estaios tensos e fitas de vento nas vergas; ícone de vela com rastro de ar |
| **Reparo de Emergência** | Caixotes de tábuas, martelos, remendos de lona e baldes no convés; ícone de martelo + remendo |
| **Manobra de Evasão** | Leme virado e esteira angular na água, velas infladas em curva; ícone de leme + arco de giro |
| **Barris de Piche (Fogo)** | Barris de madeira com piche negro e pavio aceso junto à borda; ícone de barril em chamas |
| **Cortina de Fumaça** | Potes de fumaça/queimadores de convés; ícone de nuvem densa sobre o convés |

**[Proposta de Arte]** Cada arma/skill equipada deve aparecer como um objeto pequeno e reconhecível no convés ou na borda do navio, além do ícone na carta de UI; isso permite ao jogador ler a carga do adversário antes de engajar, sem abrir menus.

---

## 5. Cenários e biomas

O GDD define que a arena tática **herda o bioma e os obstáculos do ponto de contato** (setor do atacante). A arte trata cada efeito de tabuleiro como um "módulo de terreno" com duas escalas: escala estratégica (**setor** do tabuleiro, 9×9) e escala de arena (**célula** de combate, 12×12; mesmo elemento ampliado com mais detalhe e espaço para manobra). **[Proposta de Arte]** A arena reusa a paleta de água, ilhas, recifes, enseadas e neblina da região do engajamento, preservando a continuidade visual entre as duas camadas.

| Elemento do GDD | Tratamento visual | Leitura de jogo |
| :--- | :--- | :--- |
| **Mar tropical** | Gradiente de `#0E2A3A` (profundo) a `#16465A` (raso), espuma `#2A7C8C` nas bordas, ondas suaves em direção ao vento | Profundidade e direção do vento sem poluir a grade |
| **Ilhas / Rochedos** | Massa de pedra e vegetação baixa com sombra projetada longa e contorno escuro | Bloqueio de linha de visão e tiros diretos óbvio; morteiros passam por cima (arco visível) |
| **Enseadas (proteção)** | Água mais escura e calma, menor ondulação, arco de pedra/terra ao redor | "Abrigo" reconhecível por contraste de agitação da água |
| **Recifes / Bancos de areia** | Manchas de areia `#D6BE8E` sob água rasa, corais e espuma quebrada | Risco de desacelerar e danificar o velame lido antes de entrar |
| **Farol do Arquipélago** | Torre de pedra e madeira com lampião aceso, haste e anel de base; marco fixo do mapa (não é carta de missão) | Ponto de controle que concede **Vigia do Farol** ao único lado presente no setor no início da rodada |
| **Posto de Vigia** | Sinalizador pequeno e flutuante com ícone de olho; some ao ser coletado | Missão secundária que revela posição/movimento inimigo por 2 rodadas |
| **Vigia do Farol** | Selo de farol + olho no HUD e losango vazado + olho sobre cada navio inimigo revelado | Efeito concedido pelo Farol do Arquipélago até o início da próxima rodada |
| **Neblina Densa** | Banco baixo `#B8C9C6` com borda suave, reduzindo contraste do fundo | Visão tática de 1 setor no tabuleiro e alcance máximo de 4 células na arena (propostas GDD); favorece emboscadas de Caronada |
| **Ventos Favoráveis / Correntes** | Faixas de espuma e linhas animadas direcionais, levemente mais claras que a água | Direção do bônus de movimento (+1 setor no tabuleiro, proposta GDD) lida em meio segundo |
| **Tempestade** (proposta GDD, a partir da rodada 8) | Anel de água escura `#0A1B26` com borda de espuma branca e nuvens girando, avançando 1 anel por rodada para o centro | Setores tomados são proibidos: usar contraste forte e animação de avanço para avisar antes do dano de Casco |

---

## 6. VFX e feedback de combate

| Efeito / estado | Tratamento visual |
| :--- | :--- |
| **Fogo / Barris de Piche** | Poça de piche negro desenhada apagada, independente da fonte de ignição; ao acender, borda âmbar `#F2A541`, chamas `#E85D2A` e coluna de fumaça escura, com dano em área lido pelo halo na célula. **VFX de ignição (GDD v1.1 §H.3):** explosão incandescente do Morteiro atingindo a célula da poça ou uma adjacente acende a poça e propaga o fogo em 3×3; regra de jogo (não especificação de arte): queima por 2 rodadas, 8 de dano ao Casco por rodada e atinge aliados |
| **Cortina de Fumaça** | Nuvem 3×3 em 2–3 camadas de `#B8C9C6` com borda irregular e leve deriva; bloqueia a LoS apenas do Canhão Longo (GDD v1.0) sem cobrir HUD nem ícones de unidade |
| **Tiro de Corrente** | Duas balas ligadas por corrente em arco curto; no alvo, rasgo no velame + ícone de PA de movimento reduzido no próximo turno |
| **Respingos e impactos** | Tiro direto: coluna d'água estreita + estilhaços de madeira no casco. Morteiro (arco): salto visível do projétil + respingo em área 3×3 (célula-alvo + 8 adjacentes, atinge aliados conforme GDD v1.0) por cima de cobertura baixa |
| **Afundamento** | Inclinação progressiva do casco, entrada d'água, bolhas, espuma e mastros quebrando; sem sangue nem corpos |
| **Ângulo de Tiro (frontal/lateral/popa)** | Ao mirar, destacar o arco da proa do alvo: frontal neutro, lateral e popa em âmbar `#F2A541` com selo "flanco"/"popa"; bônus de dano (×1,25 lateral, ×1,50 popa, propostas GDD) comunicado por forma e ícone, não só por cor. A proa do navio deve ser sempre legível em 8 direções |
| **Postura Defensiva (*Brace*)** | Anel de latão fechado ao redor da base do navio + leme travado e velas recolhidas; carga por PA guardado mostrada como pips/pontos no anel; distinto do anel ciano de seleção por cor **e** padrão (duplo vs. simples) |
| **Casco e Velame** | Casco: rachaduras e tábuas soltas progressivas (0 = afundamento definitivo). Velame: rasgos e perda de área de vela, sinalizando menos PA/teto de movimento; não há reparo de Velame na v1 (GDD) |
| **Marcadores de PA** | Pips de bala de canhão no HUD do navio ativo e, quando selecionado, uma fileira compacta de pips sobre a base; até 7 pips (6 de PA base + 1 do bônus de Náufrago no primeiro turno, valores GDD), separando visualmente **PA total** de **PA de movimento** (limitado pelo Velame e por Sobrecarga do Tiro de Corrente), sem números flutuantes em excesso |

**Regra de limpeza:** no máximo 3 camadas de VFX simultâneas por navio; fumaça e fogo nunca podem ocultar o anel de seleção, a barra de casco ou a pré-visualização de alcance. **[Proposta de Arte]**

---

## 7. Direção de UI/UX e layout das telas

**Hierarquia visual (do mais para o menos importante):** 1) navio ativo e seus PA; 2) o que é clicável (alcance, linha de visão, alvos válidos); 3) casco e velame; 4) bônus ativos e missões; 5) ornamentos e molduras.

**Hierarquia com Ideias 3 e 5 [Aprovado pelo usuário — Ideia 3/5]:** 1) navio ativo e PA; 2) prévia da ação ativa (alcance/LoS/área); 3) Mapa de Ameaça opcional e Prévia de Engajamento (camadas próprias, nunca sobrepostas à ação ativa); 4) Mesa Aberta e selo 'Vigia do Farol'; 5) casco/velame, bônus e ornamentos. Rótulos das novas camadas ≥16 px; contadores de engajamento e duração ≥20 px.

**Princípios:** fundo escuro translúcido `#0E2A3A` a 88–92% atrás de todo texto; bordas de latão `#D4A03C` e rebites; placas de pergaminho `#F4EBD9` só para informação de leitura longa; botões primários em latão, secundários em contorno creme; ícones sempre acompanhados de rótulo curto ou tooltip.

### Tipografia
- **Títulos e logotipo:** `Cinzel` (Google Fonts, gratuita); alternativa offline `Liberation Serif` / `DejaVu Serif`.
- **Texto de UI, PA, custos e barras:** `Barlow Condensed` 600/700 (Google Fonts, gratuita); alternativa `DejaVu Sans Condensed`.
- **Dados técnicos (alcance, ângulo, turno):** `IBM Plex Mono` 500 (Google Fonts, gratuita); alternativa `DejaVu Sans Mono`.
- **Tamanhos mínimos [Proposta de Arte]:** 16 px para rótulos, 20 px para números de PA/custo, 28 px para contador de orçamento; nunca usar Cinzel em números pequenos.

### Ícones
Estilo **flat-shaded com contorno escuro `#26201E` de 2 px**, preenchimento creme `#F4EBD9` e acento de latão `#D4A03C`; grade quadrada exportada em 96×96 px para uso a 48×48 px. Estados: *normal* (contorno), *ativo/selecionado* (preenchido + moldura ciano), *desabilitado* (cinza `#69777E`, sem preenchimento), *bloqueado* (cadeado). Silhueta tem de ser reconhecível em 48 px sem ler texto. **[Proposta de Arte]**

### Menu Principal
Key art em tela cheia com o confronto das duas frotas; título em Cinzel com relevo de latão no terço superior; coluna de botões à esquerda sobre placa translúcida (`Jogar`, `Como Jogar`, `Opções`, `Créditos`); rodapé discreto com versão. Zona segura de 5% das bordas para 16:9 e 16:10.

### Montagem da Frota (100 pontos, 1–5 navios)
- **Topo:** barra larga de orçamento `Pontos restantes: XX / 100`, com contador grande e barra segmentada que diminui ao equipar; aviso âmbar quando restam poucos pontos e bloqueio visual quando a soma ultrapassa 100.
- **Esquerda:** cards dos 4 cascos (Escuna 12 / Caravela 18 / Fragata 26 / Galeão 34) com custo, PA base, slots de armas/skills e silhueta do navio.
- **Centro:** pré-visualização isométrica da frota montada, 1 a 5 navios em formação, com contador `X / 5 embarcações`.
- **Direita:** painel do navio selecionado mostrando seus slots (`1 Arma · 1 Skill`, `2 · 1`, `2 · 2`, `3 · 2`), lista de armas/skills compatíveis com custo em pontos e PA por uso, e equipamentos passivos.
- **Rodapé:** botão `Pronto` desabilitado com 0 navios, estouro de 100 pts ou navio sem pelo menos 1 arma (regras GDD v1.0); tooltip explica o motivo. Equipamentos/habilidades repetidos no mesmo navio recebem bloqueio visual.

### Tabuleiro Isométrico (camada estratégica)
- **Topo:** fase atual (`Tabuleiro`), rodada, turno do jogador, alerta de **Tempestade** quando o anel começa a fechar, e botão de encerrar turno à direita.
- **Inferior esquerdo:** HUD da frota (até 5 linhas) com nome/tipo do navio, barras de casco e velame, movimento disponível e ícone do bônus carregado; clique seleciona e centraliza a câmera.
- **Inferior direito:** cartões de missões secundárias ativas e **indicador de vigia**: missão **Posto de Vigia** (sinalizador com olho + contagem de 2 rodadas conforme GDD); o estado do **Farol do Arquipélago** e o selo **Vigia do Farol** ficam no topo.
- **No mapa:** marcadores distintos por forma para Náufrago/Sinalizador (`+1 PA` no 1º turno da próxima arena), Caixa de Pólvora (`+25% dano`), Restos de Blindagem (`+4 Defesa`) e o marcador da missão **Posto de Vigia** (`revela inimigos por 2 rodadas`), sem inventar outros bônus; o **Farol do Arquipélago** é marco fixo do setor central (5,5), não marcador de missão; navios inimigos fora da visão tática (3 setores, ou 1 em neblina) ficam ocultos, exceto sob vigia (Posto de Vigia ou Vigia do Farol).

### Arena Tática (combate estilo *Divinity*)
- **Topo:** barra de turno com a ordem dos navios e resultado da última ação (dano, ângulo, estado aplicado).
- **Esquerda:** ficha do navio ativo — silhueta/casco e **direção da proa**, barra de **casco**, barra de **velame**, **pips de PA total e PA de movimento**, indicador de **Sobrecarga**, botão de **Postura Defensiva (*Brace*)** para converter cada PA sobrando em carga de defesa, e selos de Armadura, Evasão e bônus de missão.
- **Direita:** cartas de **armas e habilidades** do navio selecionado (custo em PA, alcance em células, comportamento, uso por turno/batalha) com estado desabilitado quando PA, linha de visão ou limite de uso não bastam.
- **Sobre a arena (pré-visualização):** célula de alcance em verde `#7BE38E`, linha de visão em tracejado creme, bloqueio em coral `#FF5B4A`, área 3×3 do Morteiro e da Cortina de Fumaça em âmbar `#F2A541`, e seta de ângulo de tiro no alvo (frontal/lateral/popa). Na implantação, destacar a borda escolhida pelo defensor, as 3 fileiras e as 8 orientações de proa.
- **Rodapé:** log curto de uma linha e botão de encerrar turno; não sobrepor a grade de combate.

### Pacote Leitura Tática — [Aprovado pelo usuário — Ideia 3]

Base: `IDEIAS_ENRIQUECIMENTO_GAMEPLAY.md` §§F1–F3. Só interface: nenhuma regra nova, nenhuma informação oculta. Três módulos independentes e desligáveis quando fizer sentido.

#### F1. Mapa de Ameaça (camada opcional na Arena)
- **Controle e estados:** botão no topo da Arena (ícone de olho sobre alvo) + atalho de teclado; **ligado** = moldura violeta `#C879E8` e botão preenchido, **desligado** = contorno creme e nenhuma camada. Preferência persistente, também configurável em Opções.
- **Camada e transparência:** camada própria **acima da grade e abaixo dos navios**; preenchimento 35–45% e contorno 70% em violeta `#C879E8` (5,21:1 sobre `#0E2A3A`). Nunca reutiliza ciano `#5FE3D6` (aliado) nem coral `#FF5B4A` (inimigo), para não competir com a cor de facção nem com seleção.
- **Padrões por tipo de ameaça (forma, não só cor):** tiro direto = hachura diagonal fina na célula ameaçada; área 3×3 do Morteiro = pontilhado/grade nas 9 células; piche/fogo existentes = halo âmbar/laranja com ícone de chama já definido na §6 (sem nova cor). Máximo de 3 camadas por célula; se mais de 3 fontes coincidirem, exibir selo '+N' e detalhar no hover.
- **Sobreposição com alcance/LoS:** quando o jogador seleciona uma arma ou habilidade, a prévia da própria ação (verde `#7BE38E`, tracejado creme, bloqueio coral, 3×3 âmbar da §7) tem **prioridade máxima**; a camada de ameaça recua para 15–20% ou é ocultada na célula sob o cursor, para que nunca se confundam 'o que eu posso fazer' com 'o que o inimigo pode fazer'.
- **Hover por aliado selecionado:** com um navio aliado selecionado, a prévia filtra as células onde ele estaria exposto na próxima ativação inimiga; ao passar o mouse sobre uma célula, tooltip curto de uma linha nomeia a origem pública (ex.: 'Canhão Longo · Fragata', 'Morteiro 3×3', 'Piche aceso') e mostra apenas dados públicos (PA, armas instaladas, alcance, LoS, Sobrecarga).
- **Legenda:** faixa compacta no canto inferior da Arena, recolhível, com três amostras de padrão + rótulo ≥16 px; nunca cobre botões nem o log.

#### F2. Mesa Aberta (estado público de qualquer navio)
- **Acesso:** clique ou hover sobre qualquer embarcação (aliada ou inimiga), no Tabuleiro ou na Arena. Em hover, abre com atraso curto e fecha ao sair; em clique, permanece fixa até ser fechada ou até selecionar outro navio. Painel lateral sobre `#0E2A3A` a 90% com borda de latão `#D4A03C`, fora da grade central (largura ~260–300 px em 1080p). **[Proposta de Arte]**
- **Conteúdo (somente informação pública):** nome/tipo e facção, casco e velame, PA atual (Arena) ou movimento (Tabuleiro), **armas já disparadas neste turno**, **habilidades usadas e usos restantes** (ex.: Reparo de Emergência: 1 uso por arena, redefinido ao entrar em nova arena), **bônus de missão carregados** (+1 PA, Pólvora, Blindagem), **selos de Blindagem / Evasão / Sobrecarga / Brace** com duração, e duração de fogo/fumaça quando aplicável.
- **Estados de ícone (48 px, grade da §7):** *disponível* = pip preenchido + contorno creme; *já disparada / usado* = cinza `#69777E` + barra diagonal sobre o ícone; *ativo* = latão `#D4A03C` + borda dupla; *expirando* = âmbar `#F2A541` + contador numérico. Toda duração aparece com número e unidade ('até o próximo turno', '2 rodadas'), nunca só por cor.
- **Sobre a base do navio:** apenas o essencial (ícone de arma já disparada e selo de bônus), em miniatura, para não transformar o campo em painel; o detalhe fica no painel lateral. No hotseat, não ocultar nada além do que as regras já ocultam.

#### F3. Prévia de Engajamento (antes de confirmar)
- **Gatilho:** ao acionar 'Engajar' no Tabuleiro, entra em modo de prévia antes da confirmação; Escape cancela.
- **Destaques no mapa:** raio de **2 setores do navio atacante** em borda tracejada latão/creme com preenchimento neutro `#F6E2A0` a 12–18%; **setor de contato** (setor do atacante, origem da arena heredada) com anel sólido `#F6E2A0` e rótulo curto 'Contato'; todos os navios participantes de ambos os lados com halo de aliado (ciano + triângulo) ou inimigo (coral + losango); o **navio que declarou** recebe anel duplo + seta 'Atacante'. Conforme o GDD v1.2 §I.4, **cada navio candidato** (não só o selecionado/atacante) exibe seu próprio indicador de distância/raio até o contato — ex.: selo numérico '1' ou '2' setores + marca de raio — com redundância forma + rótulo; a marcação é ancorada em setores e acompanha a câmera.
- **Placa de confirmação (topo):** contadores 'Você leva X navios · Inimigo leva Y navios' (ícone de casco + forma de aliado/inimigo), 'Setor de contato' e botões **Confirmar engajamento** (latão, primário) e **Cancelar** (contorno creme), sem cobrir o mapa nem o botão 'Engajar'. Nunca revelar inimigos fora da visão tática vigente (3 setores / 1 em neblina, exceto sob Posto de Vigia ou Vigia do Farol).
- **Neblina Densa (GDD v1.2 §I.4):** a prévia **não revela navios inimigos ocultos** (visão tática de 1 setor). Ela destaca e conta apenas os navios visíveis; inimigos ocultos a 2 setores do atacante não aparecem e não entram em Y. Quando houver risco de ocultos no raio, exibir na placa de confirmação a faixa de aviso âmbar `#F2A541` sobre placa escura `#0E2A3A`: ícone de triângulo com ponto de exclamação + texto 'Pode haver navios inimigos ocultos no raio (Neblina Densa)' — sem posição, setor nem quantidade de ocultos. Se o jogador tiver Posto de Vigia ou Vigia do Farol ativo, os inimigos revelados por esse efeito entram normalmente no destaque e na contagem. Cancelar o destino remove a prévia imediatamente.
- **Densidade validada contra o GDD v1.2 §I.5–I.6:** F1 começa desligado, liga/desliga por `V`/botão e tem filtro por inimigo; máximo 3 camadas por célula e selo '+N'; recua sob a prévia da ação ativa. F2 é painel compacto e recolhível, não fecha ao interagir, rola se necessário e usa o mesmo componente em Tabuleiro e Arena, ocultando blocos irrelevantes à fase. F3 fica próximo do raio/atacante, não cobre botões, mostra distância por candidato e some ao cancelar; nenhuma das três camadas bloqueia cartões, ações ou LoS/dano, nem altera PA, dano, turno ou visão.
- **Transição:** ao confirmar, o destaque do setor de contato permanece como último elemento antes da abertura da Arena, reforçando a herança de bioma da §5.

#### Wireframes textuais — Tabuleiro e Arena (com Ideia 3 e Ideia 5)
```
[TABULEIRO]
 Topo:    Fase Tabuleiro | Rodada N | alerta Tempestade | Farol do Arquipélago (dono/neutro/disputado) + selo 'Vigia do Farol' | Encerrar turno
 Centro:  Mar 9×9 setores: marco fixo do Farol, missões, neblina, ventos, anel de Tempestade
          Ao acionar Engajar -> prévia F3: raio 2 setores, 'Você leva X; Inimigo leva Y', setor de contato, Confirmar/Cancelar
 Esq.inf: HUD da frota (casco/velame/movimento/bônus por navio, inclui 'Vigia do Farol' quando ativo)
 Dir.inf: Missões ativas | painel Mesa Aberta (F2) ao selecionar ou passar o mouse num navio
```
```
[ARENA]
 Topo:    Fase Arena | ordem de turnos | [Mapa de Ameaça: ligado/desligado] | resultado da última ação
 Esq.:    Ficha do navio ativo (proa, casco/velame, PA total × PA de movimento, Brace, status)
 Dir.:    Cartas de armas/skills | painel Mesa Aberta (F2: já disparada, usos restantes, bônus, duração)
 Centro:  Grade 12×12 células: prévia da ação ativa (verde/creme/coral/âmbar 3×3) + camada opcional F1
          em violeta #C879E8 (hachura = direto, pontilhado = Morteiro 3×3, halo = piche/fogo)
          legenda compacta recolhível no canto
 Rodapé:  Log de uma linha | Encerrar turno
```

### Farol do Arquipélago — [Aprovado pelo usuário — Ideia 5]

Base: `IDEIAS_ENRIQUECIMENTO_GAMEPLAY.md` §B1. Marco **fixo** do mapa, **não** é carta de missão. Se apenas um lado tiver navio no setor no início da rodada, recebe **Vigia do Farol** até o início da próxima rodada (revela frota inimiga e movimentos); disputado ou vazio, ninguém recebe.

- **Design do marco no setor isométrico:** torre de pedra `#6E7A75` sobre base rochosa circular, lanterna de latão `#D4A03C` com luz `#F6E2A0` e haste de bandeira no topo. Altura ~1,5–2× a de um navio para leitura em 1080p, aplicando **fade de oclusão** (§8) quando um navio ficar atrás da torre. Posição central **[Proposta de Arte]**.
- **Distinção do marcador da missão 'Posto de Vigia':** o **Farol do Arquipélago** é estrutura permanente, pesada e com lanterna/haste; o marcador da missão **Posto de Vigia** é um sinalizador pequeno e flutuante (ícone de olho) que desaparece ao ser coletado. Nunca usar o mesmo sprite ou o mesmo ícone para os dois.
- **Estados visuais (sem depender só de cor):**
  1. **Neutro:** lanterna acesa `#F6E2A0` sem faixa de facção, bandeira creme enrolada `#F4EBD9`, anel de base tracejado pedra-clara `#B8C9C6`.
  2. **Controlado por Corsários:** faixa azul-imperial `#1E3A6D` + filete de latão `#D4A03C`, bandeira retangular estendida com brasão, anel de base sólido azul com borda latão.
  3. **Controlado por Bucaneiros:** faixa vermelho-sangue `#A63232` + ocre `#C97B36`, bandeira com cauda rasgada, anel de base sólido vermelho com borda ocre.
  4. **Disputado** (navios dos dois lados no setor): lanterna pulsa âmbar `#F2A541` em ciclo lento (~1 Hz, sem flashes >3 Hz), anel de base tracejado âmbar + ícone de X/duelo sobre a torre, duas bandeiras penduradas.
  5. **Apagado / na Tempestade:** lanterna apagada `#0A1B26`, luz removida, torre dessaturada sob névoa `#B8C9C6`, bandeira arriada e anel cinza `#69777E`; se dentro da Tempestade, borda de espuma branca do anel sobre o setor.
- **VFX de controle:** ao conquistar no início da rodada, feixe de luz `#F6E2A0` faz uma varredura única sobre o mar, bandeira sobe e o anel de base se fecha; em disputa, faíscas contidas e pulso âmbar; ao apagar, luz décres suavemente. Nenhum efeito cobre HUD nem unidades.
- **HUD e 'Vigia do Farol':** selo no topo do Tabuleiro com ícone de farol + olho, cor `#F6E2A0` sobre placa `#0E2A3A` (11,56:1), borda dupla e texto 'Vigia do Farol · até o início da próxima rodada'. Enquanto ativo, cada embarcação inimiga revelada recebe marcador de **visão revelada** (losango vazado `#F6E2A0` + ícone de olho ao lado do navio), distinto do anel coral de inimigo e do ciano de seleção; a visão normal de 3 setores / 1 em neblina continua válida. Ao expirar, o selo desaparece e o feixe se apaga sem piscar.
- **Ícone no mapa e no HUD:** farol de pedra com lanterna acesa e feixe em leque, 48×48 px (export 96×96 px, estilo da §7), com variantes neutro/controlado/disputado/apagado por cor **e** bandeira/anel; o ícone da missão 'Posto de Vigia' (sinalizador com olho) permanece separado.

---

## 8. Câmera isométrica e legibilidade tática

- **Ângulo:** isométrico clássico 2:1 (~30° de elevação, rotação de 45°), com leve inclinação de câmera para dar volume a mastros e castelos de popa sem esconder o casco. **[Proposta de Arte]**
- **Oclusão:** ilhas e rochedos altos recebem **fade/transparência** quando ficam entre a câmera e o navio selecionado; navios nunca devem desaparecer atrás de cenário. Sombra de contato + anel de base mantêm a posição exata no setor/célula legível.
- **Contraste de silhueta:** velas claras `#EDE3C8` / `#C9B79A` contra mar escuro `#0E2A3A`; contorno carvão `#26201E` de 1–2 px em todo navio e obstáculo. Ilhas usam pedra `#6E7A75` e vegetação baixa para não competir com as velas. A **proa** precisa ser legível nas 8 direções para ler o ângulo de tiro.
- **1080p (alvo principal):** setor/célula isométrico 128×64 px; navio ativo ocupa ~2–3 células de largura conforme o casco; HUD consome no máximo ~18% da altura da tela no topo e ~20% embaixo, deixando o centro livre.
- **Opcional Steam Deck / mobile:** manter a mesma hierarquia com UI escalada ×1,25, áreas de toque ≥44×44 px e texto ≥16 px; reduzir partículas e desativar tremor de câmera; testar o HUD da arena em 1280×800 (16:10) antes de considerar pronto.

---

## 9. Lista de assets priorizada (MVP vs. pós-MVP)

Esforço qualitativo: **baixo** (horas), **médio** (dias), **alto** (semanas) para um artista indie.

| Categoria | MVP (obrigatório) | Esforço | Pós-MVP (polimento) | Esforço |
| :--- | :--- | :---: | :--- | :--- |
| **Embarcações** | 4 chassis × 2 facções, 8 orientações de proa (GDD v1.0), estados idle/bob, navegar, girar, disparar, receber dano, *Brace*, afundar; distinção casco × velame | **Alto** | Variantes de bandeira/brasão, animações de reparo, *Brace* e evasão mais expressivas, afundamento detalhado | Médio |
| **Armas e equipamentos** | 5 armas + 6 equipamentos/skills: objeto no convés + ícone 48 px | **Médio** | Ícones animados, variações por facção, destaque de slot equipado | Baixo |
| **VFX** | Disparo direto/arco, respingo, fogo de piche, fumaça, tiro de corrente, dano de casco/velame, afundamento, marcadores de ângulo, *Brace*, Evasão, Sobrecarga e anel de Tempestade | **Alto** | Camadas extras de fumaça, clima (chuva/crepúsculo), impacto de ângulo mais teatral | Médio |
| **Cenários / obstáculos** | Setores/células de mar profundo/raso/espuma, ilhas/rochedos, enseada, recife/banco de areia, farol, neblina, ventos/correntes e anel de Tempestade | **Médio** | Biomas adicionais, quebra de onda animada, fauna marinha, ruínas | Médio |
| **UI / ícones** | Menu, Montagem da Frota, HUD do Tabuleiro, HUD da Arena, kit de molduras/botões/barras, ícones de PA, casco, velame, missões e bônus | **Médio** | Telas de Como Jogar/Opções/Créditos, tooltips ricos, temas claros/escuros, transições | Baixo |
| **Retratos / ilustrações** | 1 key art do confronto para o Menu (pode ser o mesmo prompt de concept art) | **Médio** | Ilustrações de comandantes, telas de resultado de partida, ilustrações de missão | Médio |

**Assets adicionais — [Aprovado pelo usuário — Ideias 3 e 5]**

| Categoria | Item | Origem / fase (relatório) | Esforço | Nota |
| :--- | :--- | :--- | :---: | :--- |
| **Arte do Farol** | Marco fixo do Farol do Arquipélago (torre, lanterna, haste) em 5 estados: neutro, Corsários, Bucaneiros, disputado, apagado/Tempestade | Ideia 5 · MVP (marco base) / pós-MVP (5 estados completos) | **Médio** | Reaproveita o farol já listado em Cenários; acrescentar bandeiras, anéis de base e fade de oclusão |
| **VFX do Farol** | Varredura de feixe ao conquistar, pulso lento em disputa, apagamento e feixe de 'Vigia do Farol' | Ideia 5 · MVP / pós-MVP (polimento) | **Baixo** | Sem flashes >3 Hz; nunca cobre HUD nem navios |
| **UI / ícones do Farol** | Ícone 48 px do marco Farol do Arquipélago (4 variantes), bandeiras de facção, selo 'Vigia do Farol' e marcador de visão revelada | Ideia 5 · MVP | **Baixo** | Separado do ícone da missão 'Posto de Vigia' |
| **UI — Mapa de Ameaça** | Camada violeta com 3 padrões (hachura, pontilhado, halo de fogo), botão ligado/desligado, legenda recolhível e tooltips de origem | Ideia 3 · MVP candidata | **Médio** | Camada própria; recua quando a prévia da ação ativa está visível |
| **UI — Mesa Aberta** | Painel lateral de estado público, ícones de arma já disparada, pips de usos restantes, selos de status e duração | Ideia 3 · MVP candidata | **Baixo** | Reutiliza a grade de ícones 48 px da §7 |
| **UI — Prévia de Engajamento** | Raio de 2 setores, setor de contato, destaque do atacante e dos participantes, contadores por lado, botões Confirmar/Cancelar | Ideia 3 · MVP candidata | **Baixo** | Só exposição da regra existente; sem revelar inimigos ocultos |

**Ordem sugerida de produção [Proposta de Arte]:** 1) setores de mar + 1 navio (Escuna) + anel de seleção/alcance para validar legibilidade; 2) os outros 3 chassis e o kit de facção; 3) ícones de armas/skills e HUD da Arena; 4) Montagem da Frota e HUD do Tabuleiro; 5) VFX e key art.

---

## 10. Diretrizes de acessibilidade visual

- **Daltonismo:** nunca depender só de cor. Aliado = ciano + anel sólido + triângulo; inimigo = coral + anel tracejado + losango; alcance = preenchimento verde; bloqueio = tracejado coral + X discreto; *Brace* = anel duplo de latão; bônus = ícone próprio (bala de pólvora, escudo, vela, olho). Testar a tela em simulação de protanopia, deuteranopia e tritanopia.
- **Contraste:** texto e números ≥4,5:1 (AA) sobre o fundo; elementos gráficos e bordas de estado ≥3:1. Pares medidos na seção 2. Nunca colocar texto creme diretamente sobre espuma ou areia clara sem placa escura.
- **Tipografia e escala:** rótulos ≥16 px em 1080p, números de PA/custo ≥20 px, sem texto justificado ou em caixa alta longa; opção de escala de UI 100%/125% na tela de Opções.
- **Movimento:** sem flashes acima de 3 Hz, sem tremor de câmera obrigatório, opção "Efeitos reduzidos" que corta partículas e fumaça secundária mantendo os marcadores táticos.
- **Redundância:** dano, bônus e mudança de estado aparecem sempre em dois canais (visual + texto curto/log), nunca apenas por som ou cor.
- **Overlays do Pacote Leitura Tática [Aprovado pelo usuário — Ideia 3]:** violeta `#C879E8` (5,21:1 sobre `#0E2A3A`) é exclusivo da camada de ameaça e nunca substitui ciano/coral; tiro direto, Morteiro 3×3 e piche/fogo distinguem-se por **hachura, pontilhado e halo+chama**, respectivamente, testados em protanopia, deuteranopia e tritanopia com os demais overlays ligados. Preenchimento ≤45%, máximo 3 camadas por célula, legenda com texto ≥16 px; 'Efeitos reduzidos' mantém os padrões e remove animações.
- **Farol e Vigia do Farol [Aprovado pelo usuário — Ideia 5]:** os 5 estados do marco distinguem-se por bandeira, lanterna, anel de base e texto do HUD, não só por cor; feixe `#F6E2A0` tem 11,56:1 sobre `#0E2A3A`; pulsação de disputa ≤1 Hz (sem flashes >3 Hz); navio revelado usa losango vazado + olho, distinto do anel coral de inimigo; o selo 'Vigia do Farol' traz duração em texto e nunca se confunde com o marcador da missão 'Posto de Vigia'.

---

## 11. Pipeline e especificações técnicas sugeridas

Valores abaixo são **[Proposta de Arte]** para o time validar com o Programador; não são código nem spec de engine.

| Item | Recomendação |
| :--- | :--- |
| Resolução de referência | 1920×1080 (16:9); layout seguro também em 1280×800 (Steam Deck) |
| Grade isométrica | Setor/célula 128×64 px (2:1), âncora no centro; tabuleiro 9×9 setores e arena 12×12 células (propostas GDD v1.0); sobreposição de alcance/LoS em camada própria acima do terreno e abaixo dos navios |
| Tamanho dos sprites (1080p) | Escuna ~192×192 · Caravela ~224×224 · Fragata ~256×256 · Galeão ~288×288 px, com 16 px de padding e pivot no centro da linha d'água |
| Direções e frames | 8 orientações de proa (exigência de leitura de ângulo no GDD v1.0), podendo derivar metade por espelhamento quando a silhueta permitir; estados: *idle/bob*, *navegar*, *girar*, *disparar*, *receber dano*, *Brace*, *Evasão*, *afundar* |
| Orçamento (alternativa 3D low-poly) | Navios 1,5k–4k triângulos; arena 10k–20k triângulos; 1 atlas de texturas 2048×2048 por bioma + 512×512 para ícones; sem mapas de iluminação pesados (luz pintada) |
| Formatos de exportação | PNG RGBA (sRGB, alpha limpo) para sprites e UI; atlas + JSON da posição dos frames; WebP para key art/fundos; SVG opcional para ícones vetoriais |
| Nomenclatura sugerida | `ship_{tipo}_{facao}_{dir}_{estado}`, `tile_{bioma}_{elemento}`, `icon_{arma_ou_skill}_{estado}`, `vfx_{efeito}_{fase}` |
| Controle de qualidade | Folha de contato por categoria, revisão de contraste e daltonismo antes da entrega; nada de texto embutido nos PNG de sprites |

---

## 12. Concept art / prompts por embarcação e bioma (opcional)

Prompt-mestre para anexar a todos: `stylized hand-painted 2.5D isometric naval tactical game art, clean readable silhouettes, golden-hour lighting, deep petrol-blue ocean, warm brass and aged wood, high contrast for gameplay readability, no photorealism, no text, no UI, no watermark --ar 16:9`. Coleção completa (key art, frotas, tabuleiro, arena, UI, ícones, VFX) em `GUIA_DE_ARTE_E_PROMPTS.md`.

- **Escuna:** `small agile 2.5D isometric privateer schooner, single raked mast with triangular lateen sail, narrow sharp hull, light wood, cream sail with navy-blue trim and brass fittings, fast scout silhouette, hand-painted, deep petrol-blue sea, golden hour, no text, no UI --ar 16:9`
- **Caravela:** `medium balanced 2.5D isometric caravel warship, two masts with square and lateen sails, open tidy deck with repair crates and support gear, navy-blue stripes and brass trim, clean ivory sails, hand-painted, deep petrol-blue sea, golden hour, no text, no UI --ar 16:9`
- **Fragata:** `long aggressive 2.5D isometric frigate, three tall masts, rows of gunports along a sleek dark hull, long cannons run out, crisp ivory sails and navy-blue pennants, hunter silhouette, hand-painted, deep petrol-blue sea, golden hour, no text, no UI --ar 16:9`
- **Galeão:** `massive imposing 2.5D isometric galleon, three heavy masts, high sterncastle and broad armored hull, iron-reinforced sides, mortar deck on the upper level, ivory sails and brass fittings, tank silhouette, hand-painted, deep petrol-blue sea, golden hour, no text, no UI --ar 16:9`
- **Bioma ilhas / enseada / recifes / farol:** `2.5D isometric tropical naval strategy tileset, deep petrol-blue water with turquoise shallows, rocky islands with long shadows, sheltered calm cove, coral reef and sandbar with white foam, stone lighthouse with warm beam, subtle isometric grid, hand-painted, golden hour, no ships, no text, no UI --ar 16:9`
- **Bioma neblina / ventos:** `2.5D isometric naval battlefield in dense pale blue-grey fog, directional wind streaks and foam currents across dark turquoise water, half-hidden rocky islets, dramatic ambush atmosphere, hand-painted, golden hour light breaking through mist, no ships, no text, no UI --ar 16:9`

---

## 13. Glossário visual e checklist de consistência

### Glossário visual
| Termo (GDD) | Representação visual obrigatória |
| :--- | :--- |
| **PA (Pontos de Ação)** | Pips de bala de canhão; preenchido = disponível, vazado = gasto; PA total distinto de PA de movimento |
| **Casco** | Barra principal e rachaduras/tábuas no costado; 0 = afundamento |
| **Velame** | Barra secundária e área intacta das velas; dano = menos PA/teto de movimento (sem reparo na v1) |
| **Postura Defensiva (*Brace*)** | Anel de latão duplo + velas recolhidas + leme travado |
| **Ângulo de Tiro** | Proa legível em 8 direções + seta/arco âmbar no flanco ou popa do alvo |
| **Linha de Visão (LoS)** | Tracejado creme (limpa) ou coral (bloqueada por ilha/rochedo/fumaça) |
| **Tiro em Arco (Morteiro)** | Trajetória curva âmbar por cima de cobertura baixa |
| **Bioma / herança de terreno** | Mesma paleta de água, ilhas, recifes e neblina entre o setor de contato no tabuleiro e a arena |
| **Tempestade** (proposta GDD) | Anel escuro de borda espumosa que avança para o centro a partir da rodada 8 |
| **Missões secundárias** | Marcadores por forma: sinalizador, pólvora, blindagem, farol |
| **Facção (Corsários / Bucaneiros)** | Kit de velas, bandeiras e metal sobre 4 chassis compartilhados |

### Checklist de revisão de assets
- [ ] A silhueta identifica o papel tático (Escuna leve → Galeão tanque) antes da cor ou do rótulo?
- [ ] Aliado (ciano/anel sólido/triângulo) e inimigo (coral/anel tracejado/losango) são distintos em protanopia, deuteranopia e tritanopia?
- [ ] A facção é lida por velas, bandeiras e materiais, sem depender da cor de seleção?
- [ ] Casco e velame danificados são visíveis no próprio navio, não só na barra do HUD?
- [ ] O navio continua legível sobre mar profundo, mar raso, areia e neblina?
- [ ] Obstáculos altos não escondem o navio selecionado (fade de oclusão testado)?
- [ ] Alcance, linha de visão, arco do Morteiro e ângulo de tiro são distinguíveis sem sobrepor o HUD?
- [ ] Nomes, custos, PA, slots e bônus conferem com `BRIEFING_FONTE.md` e `GDD_v1.0_Core_Loop.md` (ou versão mais recente do GDD)?
- [ ] Nenhum efeito de VFX tapa pips de PA, barras ou anel de seleção?
- [ ] Texto ≥16 px e contraste ≥4,5:1 sobre fundo escuro; ≥3:1 para bordas de estado?
- [ ] Ícones reconhecidos a 48 px sem rótulo e com estados normal/ativo/desabilitado?
- [ ] Layout verificado em 1920×1080 e no espaço seguro de 1280×800?
- [ ] **[Ideia 3]** Mapa de Ameaça usa camada própria em violeta `#C879E8` com padrões por tipo, botão ligado/desligado e legenda, sem cobrir a prévia da ação ativa nem competir com ciano/coral?
- [ ] **[Ideia 3]** Mesa Aberta mostra apenas informação pública (armas já disparadas, usos restantes, bônus, status e duração) com ícones distintos para disponível/usado/ativo/expirando?
- [ ] **[Ideia 3]** Prévia de Engajamento destaca raio de 2 setores, atacante, participantes de ambos os lados, setor de contato e contadores 'você leva X; inimigo leva Y', com Confirmar/Cancelar?
- [ ] **[Ideia 5]** Farol do Arquipélago tem silhueta e escala próprias, distinto do marcador da missão 'Posto de Vigia', com 5 estados legíveis sem depender só de cor e fade de oclusão?
- [ ] **[Ideia 5]** Selo 'Vigia do Farol' e marcador de visão revelada aparecem no HUD e no mapa com duração em texto e contraste ≥4,5:1?

---

**Próximos passos sugeridos:** conferir este guia contra versões futuras do GDD (os valores propostos de Casco/Velame, Tempestade e fogo de piche §H.3 seguem sujeitos a tuning/validação do Produtor), enviar a tabela de dimensões/estados da seção 11 ao Programador e produzir primeiro o protótipo visual "setor de mar + Escuna + seleção/alcance + proa" para validar legibilidade antes de pintar a frota inteira.

---

## 14. Histórico de mudanças

| Data | Versão | Mudança |
| :--- | :--- | :--- |
| 31/12/2026 | Base v1.0/v1.1 | Guia criado a partir de `BRIEFING_FONTE.md` e alinhado a `GDD_v1.0_Core_Loop.md` e `GDD_v1.1_Completo.md` (§H.3: Morteiro acende a poça de piche). |
| 31/12/2026 | v1.2 (arte) | **[Aprovado pelo usuário — Ideia 3]** acrescentado Pacote Leitura Tática (F1 Mapa de Ameaça, F2 Mesa Aberta, F3 Prévia de Engajamento) com wireframes textuais para Tabuleiro e Arena; **[Aprovado pelo usuário — Ideia 5]** acrescentado Farol do Arquipélago / Vigia do Farol (design do marco, 5 estados, VFX, HUD e ícone). Atualizados Fontes/versão, paleta (+2 cores com contraste medido), hierarquia/tipografia, assets priorizados, acessibilidade e checklist. Base: `IDEIAS_ENRIQUECIMENTO_GAMEPLAY.md` §§F e B1; conferência final contra `GDD_v1.2_Completo.md` concluída na linha seguinte. |
| 31/12/2026 | v1.2.1 (arte) | **Conferência final concluída contra `GDD_v1.2_Completo.md` (§§I, J, L).** Nomes canônicos harmonizados em todo o guia: missão = **Posto de Vigia**; marco fixo = **Farol do Arquipélago**; efeito = **Vigia do Farol** (glossário desmembrado em 3 verbetes, §7 e §8 atualizados). Validada a densidade de F1/F2/F3 e o comportamento de F3 sob Neblina Densa conforme §I.4–I.6 (prévia não revela ocultos; aviso 'Pode haver navios inimigos ocultos no raio (Neblina Densa)'; revelados por Posto de Vigia/Vigia do Farol entram na contagem; indicador de distância por candidato). Fontes atualizadas para a v1.2. |
| 31/12/2026 | v1.2.2 (arte) | **Correção editorial (F1-P9 / D22 / GDD §K):** em §7 F2 Mesa Aberta, "Reparo de Emergência: 1 uso por batalha" passou a "Reparo de Emergência: 1 uso por arena, redefinido ao entrar em nova arena". Fontes atualizadas com a referência a `DECISOES_TECNICAS.md` §9.2/D22. Nenhuma regra ou outro conteúdo alterado. |
