# Sprites das embarcações — 8 direções (proa)

Pacote de sprites isométricos 2.5D das 4 embarcações do jogo, com a proa apontando para as 8 direções, em PNG RGBA transparente prontos para uso no Java.

## Conteúdo
- `1x/<embarcacao>/ship_<embarcacao>_corsarios_<DIR>.png` — tamanho alvo 1080p (Tabela da §11 do Guia de Arte)
- `2x/<embarcacao>/ship_<embarcacao>_corsarios_<DIR>.png` — versão dobrada para telas/zoom
- `folhas/` — folhas de contato rotuladas (`folha_<embarcacao>.png` e `folha_geral.png`)
- `sprites.json` — manifesto com tamanho, pivô, ângulo e caminho de cada arquivo

| Embarcação | Papel (GDD) | Custo / PA | Canvas 1x | Canvas 2x | Padding | Pivô (1x) |
| :--- | :--- | :---: | :---: | :---: | :---: | :---: |
| Escuna | Batedora | 12 pts / 6 PA | 192×192 | 384×384 | 16 px | (96, 176) |
| Caravela | Suporte | 18 pts / 5 PA | 224×224 | 448×448 | 16 px | (112, 208) |
| Fragata | Caçadora | 26 pts / 6 PA | 256×256 | 512×512 | 16 px | (128, 240) |
| Galeão | Tanque / Artilharia | 34 pts / 4 PA | 288×288 | 576×576 | 16 px | (144, 272) |

## Direções e ângulos
Ordem e ângulo usados no manifesto (0° = Norte/proa para cima na tela, sentido horário):

| Direção | N | NE | E | SE | S | SW | W | NW |
| :--- | :---: | :---: | :---: | :---: | :---: | :---: | :---: | :---: |
| Ângulo | 0° | 45° | 90° | 135° | 180° | 225° | 270° | 315° |

Para escolher o sprite no Java: converta o vetor de movimento (dx, dy) no ângulo e arredonde para o múltiplo de 45° mais próximo (ou use um `switch` pelos 8 setores). O pivô fica no centro da base do sprite (linha d'água), permitindo desenhar o navio ancorado no centro do tile/setor: `x = tileX - pivoX`, `y = tileY - pivoY` (ou `drawImage(img, tileX - w/2, tileY - pivotY, ...)`).

## Observações de produção
- Kits: sprites no kit **Corsários** (velas marfim, azul-imperial `#1E3A6D`, latão `#D4A03C`, bandeira azul). O kit Bucaneiros e os estados de animação (disparo, dano, *Brace*, Evasão, afundar) não estão neste pacote.
- Estado: navegação/idle, sem esteira, sem sombra projetada e sem fundo — a sombra/esteira devem ser desenhadas no jogo.
- Origem: arte gerada por IA (gpt-image-2.6) a partir do Guia de Arte, recortada e normalizada por script (transparência, canvas, pivô). As 8 vistas de cada navio foram compostas a partir de folhas de turnaround + direções geradas individualmente com o sprite como referência; pequenas variações de perspectiva/ornamentos entre direções são esperadas. Validar em movimento no jogo antes de considerar o pack fechado.
