# Entrega F1 — artes para integração visual (Artista → Programador)

**Pasta:** `/home/dsgiroto/OpenBot/Shared/Producao/CorsariosVsBucaneiros/artes/entrega_f1/`
**Espelho idêntico:** `/home/dsgiroto/Documentos/corsarios_vs_bucaneiros/artes/entrega_f1/`
**Índice para a engine:** `manifest_f1.json` (337 itens; cada item tem `papel`, `arquivo` relativo a esta pasta, `dimensoes`, `pivo` em px a partir do canto superior esquerdo, `ancora`, e campos extras como `facing_deg`, `frames`, `nine_slice_px`).

## O que veio (pronto para runtime, sem texto)
| Papel | Onde | Conteúdo |
| :--- | :--- | :--- |
| Menu / Resultado | `ilustracoes/` | key art 1920×1080 e 1280×720; resultado vitória e derrota 1920×1080 e 1280×720 |
| Tabuleiro / Arena | `cenario/` | tiles HD 256×128 (e base 128×64) de mar profundo, mar raso, mar espuma, ilha/rochedo, rochedo isolado; `farol_arquipelago_estado_neutro.png`; `marcador_caixa_polvora.png` (128) e `_64x64.png` |
| Navios Corsários | `sprites/1x|2x/<casco>/` | 32 sprites por escala (4 cascos × 8 direções), estado idle/navegação; `sprites/sprites.json` |
| Navios Bucaneiros | `sprites_bucaneiros/1x|2x/<casco>/` | **64 sprites novos**: 4 cascos × 8 direções × 1x/2x, variação recolorida coral-ocre/linho sujo do kit Corsários; mesmos pivôs, padding, canvas e ângulos; `sprites_bucaneiros/sprites_bucaneiros.json` |
| UI (textless) | `ui/` | painéis (7), botões (12), cartas de arma/skill (6), barras de casco/velame 160×12 e 320×24 (16), pips de PA (8), anéis/overlays (10: seleção aliado, inimigo, brace, evasão, alcance, bloqueio, contato, ameaça F1 hachura/morteiro/fogo), selos de ângulo frontal/flanco/popa e `ui_selo_vigia_farol` |
| Ícones 96×96 | `ui/icones/` | 41 bases × 3 estados (normal/ativo/desabilitado) = 123 PNGs: 5 armas, 7 skills, 8 status, 4 missões, 5 farol, 4 PA, 4 casco, 4 velame. Inclui pólvora/bônus (`icon_missao_caixa_polvora`, `icon_missao_naufrago_sinalizador`, `icon_missao_restos_blindagem`) |
| VFX (opcional) | `vfx/` | `vfx_disparo_direto_sheet.png`, `vfx_disparo_arco_sheet.png`, `vfx_dano_casco_sheet.png`, `vfx_afundamento_sheet.png` — 6 quadros horizontais de 256×256, RGBA, blend normal |

## Convenções de desenho
- **Pivô:** desenhar em `x = ancoraX - pivo[0]`, `y = ancoraY - pivo[1]` (Java2D: `g.drawImage(img, tileX - pivo[0], tileY - pivo[1], null)`).
- **Navios:** pivô no centro da base/linha d'água (`escuna [96,176]` em 192² · `caravela [112,208]` em 224² · `fragata [128,240]` em 256² · `galeão [144,272]` em 288²; 2x = dobro). `facing_deg`: 0=Norte (proa para cima), horário (45°=NE … 315°=NW). Padding 16 px no 1x (32 no 2x).
- **Tiles:** losango 2:1 com centro do tile no pivô `[128,64]` (HD) / `[64,32]` (base). Transparência fora do losango; ilha/rochedo usam recorte transparente apoiado na célula. Desenhar em ordem `(linha + coluna)` crescente.
- **Farol neutro:** canvas 512×640, pivô `[256,628]` (base da torre). Estados controlado/disputado/apagado em `../cenario/` (F2).
- **Ícones:** 96×96, pivô no centro; usar a 48×48 (escala 0.5). `normal` = base; `ativo` = moldura ciano + cunha + brilho; `desabilitado` = cinza `#69777E` sem preenchimento.
- **Cartas:** molduras 220×300 sem texto; compor ícone na janela superior, custo no badge inferior esquerdo e nome/dados no painel inferior.
- **Barras:** 160×12 e 320×24 (`_2x`); os estados `cheia/danificada/critica/rasgada/reparando` são exemplos visuais — a engine deve mascarar a fração real.
- **Anéis:** elipses 256×128 (base do navio) e losangos 128×64 (célula). `ui_anel_selecao_aliado` = ciano sólido + triângulo; `ui_anel_inimigo` = coral tracejado + losango; `ui_anel_brace` = latão duplo; `ui_anel_evasao` = creme/ciano tracejado com setas.
- **VFX:** grade horizontal 6×1; quadro `i` em `(i*256, 0, 256, 256)`; fps sugerido no manifesto (10–12); `disparo_arco` é one-shot, os demais também (loop só para fogo/fumaça/feixe, que estão em `../vfx/`).

## Avisos e lacunas
1. **Estados animados dos cascos:** só há o estado idle/navegação (8 direções). Não há folhas de bob, navegar, girar, disparar, dano, brace, evasão, afundar. Usar `ui/aneis/ui_anel_brace.png`, `ui_anel_evasao.png`, ícones de estado e as VFX para feedback.
2. **Kit Bucaneiros:** é uma variação recolorida programaticamente (zero créditos): vermelho-sangue `#A63232`, ocre oxidado `#C97B36`, velas linho sujo `#C9B79A`. Não tem patchwork nem bandeiras rasgadas desenhadas; silhueta/chassi iguais aos Corsários. Se quiser uma versão bespoke por IA depois, é só pedir.
3. **Farol:** só o estado neutro entrou em F1; os outros 4 estados já existem em `../cenario/`.
4. **Telas de referência** (`../ui/ui_tela_*.png`) não foram incluídas na entrega: contêm texto de exemplo e servem só como layout de referência; os componentes de runtime em `ui/` não têm texto.
5. **Demais VFX** (fogo de piche, ignição pelo Morteiro, fumaça, tiro de corrente, dano ao velame, feixe do farol aditivo, ângulo, brace, evasão, sobrecarga, anel tempestade) estão em `../vfx/` e o índice completo em `../atlas_artes_f1p7.json`.
