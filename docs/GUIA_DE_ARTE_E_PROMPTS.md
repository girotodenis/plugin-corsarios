# [GUIA DE ARTE E PROMPTS] — Corsários vs Bucaneiros

Base: `BRIEFING_FONTE.md` (Estratégia Tática em Turnos, tabuleiro isométrico + arena naval, 1v1, até 5 navios por jogador, 100 pontos de frota).

---

## 1. Direção de Arte (Identidade Visual)

**Conceito:** *"Pólvora, Sal e Latão"* — um século de vela visto como gravura naval dramática: mar turquesa-escuro, velas iluminadas pelo sol baixo, fumaça de canhão e latão polido contra madeira envelhecida. Sem fantasia mágica: todo efeito vem de pólvora, vento, fogo e aço.

**Estilo recomendado:** **2.5D isométrico estilizado com acabamento pintado à mão** (silhuetas limpas, poucas facetas, texturas pintadas em vez de fotorrealismo). Justificativa: o combate depende de ler rápido alcance, linha de visão, ângulo de tiro e PA; silhuetas fortes e paleta controlada comunicam isso melhor que detalhe fino ou pixel art denso. Grade isométrica sutil, nunca dominante.

**Câmera / enquadramento:** isométrico ~30° (2:1), navios sempre legíveis de cima-diagonal, com mastro e vela recortados contra o mar.

**Regra de leitura tática (acima da identidade das facções):**
- Aliado = contorno/sinalizador **ciano** `#5FE3D6`
- Inimigo = contorno/sinalizador **vermelho-coral** `#FF5B4A`
- Ação disponível = **verde** `#7BE38E`; PA gasto/inválido = cinza `#69777E`
- Isso mantém o combate legível mesmo quando as duas frotas usam cores parecidas ou neblina.

---

## 2. Paleta de Cores

| Função | Cor | Hex | Uso |
| :--- | :--- | :---: | :--- |
| Mar profundo | Azul-petróleo | `#0E2A3A` | Fundo do tabuleiro e da arena |
| Mar raso / enseada | Azul-turquesa | `#16465A` | Área navegável, variação de profundidade |
| Espuma / reflexo | Turquesa-claro | `#2A7C8C` | Esteira, ondas, luz do sol na água |
| Madeira de casco | Castanho-escuro | `#6B4226` | Cascos, convés, estruturas portuárias |
| Madeira clara | Carvalho | `#8C5A34` | Mastros, detalhes de convés |
| **Corsários** (primário) | Azul-imperial | `#1E3A6D` | Uniforme, faixas, bandeiras oficiais |
| **Corsários** (metal) | Latão / ouro | `#D4A03C` | Filetes, canhões, brasões, UI de confirmação |
| **Corsários** (vela) | Marfim | `#EDE3C8` | Velas limpas, padronizadas |
| **Bucaneiros** (primário) | Vermelho-sangue | `#A63232` | Bandeiras, faixas, bandanas |
| **Bucaneiros** (secundário) | Ocre-oxidado | `#C97B36` | Remendos, cordagem, ferrugem |
| **Bucaneiros** (vela) | Linho sujo | `#C9B79A` | Velas remendadas, assimétricas |
| Carvão / sombra | Quase-preto quente | `#26201E` | Contornos, sombras, pólvora |
| Fogo / pólvora | Âmbar | `#F2A541` | Barris de piche, disparo, explosão |
| Fogo (núcleo) | Laranja | `#E85D2A` | Chama, dano de área |
| Neblina | Cinza-azulado | `#B8C9C6` | Neblina densa, cortina de fumaça |
| Pergaminho / UI | Creme | `#F4EBD9` | Texto principal, placas de informação |

**Contraste:** mar escuro + UI creme/latão + marcadores ciano/coral. Evite saturar o mar; deixe o brilho para velas, fogo e feedback de ação.

---

## 3. Tipografia e Linguagem Gráfica

- **Títulos e logos:** `Cinzel` (serif gravada, peso 700) — evoca latão e inscrições de proa.
- **Texto de UI e números (PA, custo, casco):** `Barlow Condensed` (600/700) — compacta e legível em HUD pequeno.
- **Dados técnicos / coordenadas:** `IBM Plex Mono` (500) — alcance, ângulo, bônus.
- **Motivos recorrentes:** rosa dos ventos, anéis de astrolábio, bordas de corda, rebites de latão, pergaminho rasgado, pips de bala de canhão para representar PA, marcas de tinta para bônus de missão.
- **Iluminação:** fim de tarde dourado, sombras longas e cálidas sobre água fria; contraste quente (vela/fogo) × frio (mar/neblina).

### Distinção entre facções (sem depender só de cor)
| Corsários | Bucaneiros |
| :--- | :--- |
| Velas simétricas, limpas, brasão estampado | Velas assimétricas, remendadas, trapos |
| Linhas retas, latão brilhante, popa alta | Linhas assimétricas, ferrugem, patchwork improvisado |
| Bandeira retangular com emblema | Bandeira rasgada com cauda irregular |
| Silhueta disciplinada e rígida | Silhueta agressiva, mastros inclinados, prolongamentos improvisados |
| Som visual: ordem, metal | Som visual: improvismo, pólvora |

---

## 4. Prompt-mestre de Estilo (anexar ao final dos prompts)

```
stylized hand-painted 2.5D isometric naval tactical game art, clean readable silhouettes,
painterly textures, golden-hour lighting, deep petrol-blue ocean, warm brass and aged wood,
high contrast for gameplay readability, no photorealism, no text, no UI, no watermark --ar 16:9
```

Para Midjourney: `--ar 16:9 --style raw --v 6 --no text, ui, watermark`.
Para Stable Diffusion: usar o bloco acima como prompt positivo e `photorealistic, blurry, lowres, text, watermark, oversaturated` como negativo.
Para DALL-E: remover parâmetros `--` e descrever o enquadramento em linguagem natural.

---

## 5. Prompts Otimizados em Inglês (Conceitos-Chave)

### 5.1 Key Art / Fundo do Menu
```
Epic 1v1 naval standoff between two sailing fleets on a dark turquoise isometric sea at golden hour:
on the left a disciplined imperial privateer frigate with crisp ivory sails, navy-blue pennants and
polished brass trim; on the right a ragged outlaw brig with patched linen sails, torn crimson flags
and rusty iron fittings; cannon smoke drifting between them, low islands and a distant lighthouse,
dramatic warm sunlight cutting through sea spray, painterly stylized 2.5D isometric game key art,
clean readable silhouettes, deep petrol-blue water, no text, no UI, no watermark --ar 16:9
```

### 5.2 Frota — Corsários (referência de design dos 4 cascos)
```
Naval ship design sheet, four stylized 2.5D isometric sailing warships of the same disciplined
imperial privateer faction, side-by-side on a neutral dark blue background: small agile schooner
(1 mast, 1 light cannon), versatile caravel (2 masts, 2 cannons), aggressive hunter frigate
(3 masts, long guns), massive galleon (3 tall masts, 3 gun decks); all with clean ivory sails,
navy-blue hull stripes, polished brass fittings, straight rigid proportions and imperial crest,
hand-painted game art, consistent scale and lighting, no text, no labels --ar 16:9
```

### 5.3 Frota — Bucaneiros (referência de design dos 4 cascos)
```
Naval ship design sheet, four stylized 2.5D isometric outlaw pirate warships of the same faction,
side-by-side on a neutral dark blue background: small fast schooner (1 mast, swivel gun),
improvised caravel (2 masts, carronades), hunter frigate (3 masts, heavy broadside),
massive galleon (3 masts, mortar deck); all with asymmetric patched linen sails, torn crimson
pennants, charred weathered wood, rusty iron plates, rigging and hanging lanterns, aggressive
crooked silhouettes, hand-painted game art, consistent scale and lighting, no text, no labels --ar 16:9
```

### 5.4 Tabuleiro Estratégico (biomas e terreno)
```
Top-down 2.5D isometric naval strategy map tileset, stylized hand-painted, seamless modular
water tiles in deep petrol blue and turquoise shallows: rocky islands blocking line of sight,
sheltered coves with calmer darker water, coral reefs and sandbars with visible foam, wind current
streams, dense fog bank on one tile, small wooden watchtower lighthouse on a cliff; subtle
isometric grid, golden-hour light, high gameplay readability, no ships, no text, no UI --ar 16:9
```

### 5.5 Arena Tática (combate estilo Divinity)
```
2.5D isometric tactical naval combat arena, stylized hand-painted, compact sea battlefield bounded
by rocky islets and a sandy cove, floating debris and floating tar barrels, clear unobstructed
firing lanes mixed with hard cover rocks and low reefs, faint tactical grid overlay, golden-hour
lighting with drifting cannon smoke, deep petrol-blue water, empty of ships so units can be placed,
no text, no UI --ar 16:9
```

### 5.6 Kit de UI (menu, HUD, inventário de frota)
```
Nautical tactical game UI kit, stylized hand-painted brass and aged parchment interface elements:
engraved brass frames with rivets, torn parchment panels, rope borders, compass rose emblem,
circular action-point pips shaped like cannonballs, hull and sail integrity bars, faction crests
(navy-blue imperial brass crest vs ragged crimson outlaw crest), muted dark petrol-blue translucent
backing, cream typography accents, flat clean layout, isolated elements on dark background,
no readable text, no watermark --ar 16:9
```

### 5.7 Ícones de Armas, Skills e Bônus
```
Clean stylized hand-painted icon sheet for a naval tactical game, 20 square icons on dark
petrol-blue background: light cannon, carronade, long cannon, mortar, chain shot, reinforced
armor, running sails, emergency repair, evasive maneuver, pitch barrels with flame, smoke screen,
action-point flare, powder crate, floating armor debris, lighthouse reveal; brass and cream
outline style, bold silhouettes readable at 48px, consistent lighting, no text, no labels --ar 1:1
```

### 5.8 Efeitos de Combate e Estado
```
Stylized hand-painted 2.5D isometric naval VFX reference sheet on deep petrol-blue water:
cannon muzzle flash and white smoke plume, carronade impact with wooden splinters and pushback,
mortar arcing shell and water splash, chain shot tangling a sail, burning pitch slick with
orange flames and dark smoke, dense grey smoke screen blocking sightlines, sail damage tearing,
ship sinking with foam and debris; bold graphic shapes, warm amber fire against cold water,
no text, no UI --ar 16:9
```

---

## 6. Base de Dimensões e Estados (para o Programador)

Valores-base sugeridos para 1280×720 (escala a confirmar com o Programador):

| Elemento | Dimensão de referência | Estados / animações esperados |
| :--- | :--- | :--- |
| Tile isométrico (tabuleiro e arena) | 128×64 px (2:1) | Normal, selecionado, alcance/PA, LoS bloqueada, neblina, vento/corrente, fogo, fumaça |
| Escuna | ~96×96 px | Navegar, atirar, receber dano, vela danificada, *brace*, afundar |
| Caravela | ~112×112 px | Idem + reparo, cortina de fumaça |
| Fragata | ~128×128 px | Idem + manobra de evasão, barril de piche |
| Galeão | ~144×144 px | Idem + morteiros, postura defensiva pesada |
| Ícones de UI / armas / skills | 48×48 px (export 96×96) | Normal, hover, ativo, desabilitado, custo em PA |
| Marcadores de missão + bônus | 64×64 px | Disponível, coletado, bônus ativo (+PA / +Dano / +Defesa / visão) |
| Barras de casco e velame | 160×12 px | Cheio, danificado, crítico, reparando |

**Nota:** estas são diretrizes de arte, não especificação técnica final; confirmar com o Programador ao receber o GDD de implementação.

---

## 7. Próximos passos deste guia
- Lista completa de assets por tela (Menu, Montagem de Frota, Tabuleiro, Arena, HUD, Inventário).
- Wireframes/layouts das telas e hierarquia de informação do HUD.
- Prompts específicos por variante de navio, bioma e marcador de missão.
