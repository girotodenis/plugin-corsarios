# 07 — Pipeline de Assets

Base: Guia de Arte (§4, §6–§12) e Plano (F1-P2/P3/P7, F2-P1..P6, F3-S1). O pipeline deve alimentar **as duas apresentações** (Java2D e libGDX) e respeitar fases (greybox na F1; produção alfa→final na F2/F3).

## 1. Princípios

- Formato-diretor: **PNG RGBA sRGB, alpha limpo, sem texto embutido**; metadados em **JSON** (atlas, âncoras, pivôs) versionados junto.
- Nada de valores numéricos de regra (dano, PA, custo, alcance) desenhados em imagens; UI busca números da config.
- Nomenclatura estável em `snake_case` (Guia de Arte §11): `ship_{tipo}_{facao}_{dir}_{estado}`, `tile_{bioma}_{elemento}`, `icon_{arma_ou_skill}_{estado}`, `vfx_{efeito}_{fase}`.
- Assets finais entram no classpath do plugin e do desktop; o mesmo pacote serve ambos.
- Licenças/créditos registrados em `CREDENCIAMENTO_ASSETS.md`/`LICENCAS_AUDIO.md` desde a F1 (placeholder também precisa de licença).
- Git: PNGs grandes via Git LFS ou armazenamento de assets com versionamento; builds devem poder reproduzir a partir do repositório + LFS. Rodar validação de assets no build/CI.

## 2. Estrutura de diretórios (classpath)

```
assets/
├── atlas/
│   ├── ships_corsario.png|json
│   ├── ships_bucaneiro.png|json
│   ├── tiles_arquipelago.png|json
│   ├── icons.png|json
│   └── vfx.png|json
├── ui/            (key art, molduras, fundos, fontes)
├── audio/         sfx/, music/, ambient/
└── greybox/       (F1: formas geométricas, anéis, marcadores)
```

- Nomes de arquivos sem acento e minúsculos; o **id lógico** de cada frame é estável mesmo que o arquivo mude.

## 3. Especificações visuais (Guia de Arte §8 e §11)

| Item | Especificação |
| :--- | :--- |
| Resolução de referência | 1920×1080 (16:9); layout seguro em 1280×800 (16:10); zona segura 5% |
| Grade isométrica | Setor/célula 128×64 px (2:1), âncora no centro; tabuleiro 9×9; arena 12×12 |
| Tamanhos de sprite (1080p) | Escuna ~192×192, Caravela ~224×224, Fragata ~256×256, Galeão ~288×288; padding 16 px; pivô no centro da linha d'água |
| Direções | 8 orientações de proa (0..7, 0 = Norte, sentido horário), legíveis por silhueta; metade pode derivar por espelhamento quando a silhueta permitir (validar proa/canhão) |
| Estados de navio | `idle`/bob, `navegar`, `girar`, `disparar`, `receber_dano`, `brace`, `evasao`, `afundar`; variação de casco danificado e velame rasgado |
| Facções | Corsário: velas marfim `#EDE3C8`/`#C9B79A`, latão `#D4A03C`, linhas retas/simetria; Bucaneiro: velas remendadas, ferro oxidado, assimetria; **silhueta/facção nunca só por cor** (velas, bandeira, materiais) |
| Paleta de feedback | aliado `#5FE3D6` + anel sólido + triângulo; inimigo `#FF5B4A` + anel tracejado + losango; alcance `#7BE38E`; LoS `#F4EBD9`/coral; 3×3 `#F2A541`; Mapa de Ameaça `#C879E8`; selo Farol `#F6E2A0` sobre `#0E2A3A` |
| Ícones | 96×96 export (uso 48×48), flat-shaded, contorno `#26201E` 2 px, preenchimento creme, acento latão; estados normal/ativo/desabilitado/bloqueado; armas e skills como objeto no convés + ícone |
| VFX | Disparo direto, arco do Morteiro + respingo 3×3, impactos, fogo de piche (apagado/aceso), fumaça, Tiro de Corrente, afundamento, marcadores de ângulo, Brace, Evasão, Sobrecarga, Tempestade, feixe/varredura do Vigia do Farol e do Posto de Vigia; **máx. 3 camadas por célula**; opção "Efeitos reduzidos" |
| Fontes | Cinzel (títulos), Barlow Condensed 600/700 (UI), IBM Plex Mono 500 (números/log); fallbacks offline DejaVu/Liberation; carregar de `assets/ui/fonts/` (verificar licença OFL e embutir) ou do sistema se ausente |

## 4. Farol do Arquipélago × missão Posto de Vigia (nomes canônicos — GDD v1.2 §J.1)

Regra de arte obrigatória (Guia de Arte v1.2.1 §7):

- **Farol do Arquipélago:** marco fixo no **setor central (linha 5, coluna 5)** do tabuleiro 9×9; estrutura permanente (torre de pedra `#6E7A75`, base rochosa, lanterna de latão `#D4A03C`, luz `#F6E2A0`, haste de bandeira; altura ~1,5–2× navio; fade de oclusão quando navio atrás). 5 estados visuais: neutro, Corsários, Bucaneiros, disputado, apagado/Tempestade — diferenciados por bandeira/lanterna/anel **e** texto no HUD, não só cor. No MVP: marco base + estados de controle essenciais; polimento dos 5 estados completos é pós-MVP; módulo é **opcional/desligável** (se desligado, o setor mostra o terreno normal do layout).
- **Missão "Posto de Vigia":** sinalizador pequeno e flutuante com olho, some ao ser coletado. **Nunca usar o mesmo sprite/ícone** do marco nem rotular a missão como “Farol”.
- **Ajuda/legenda:** explicar em uma linha “Posto de Vigia é uma missão temporária; o Farol do Arquipélago é um setor do mapa que dá visão enquanto controlado.”
- Ícones 48 px (export 96×96): farol em 4 variantes (neutro/controlado/disputado/apagado); marcador de visão revelada (losango vazado `#F6E2A0` + olho) separado do anel coral de inimigo e do ciano de seleção; ícone da missão separado.
- Em arena, o blueprint do setor do Farol contém o farol em escala de arena (módulo/tile próprio).

## 5. Pacote Leitura Tática — assets (GDD v1.2 §I; Guia de Arte v1.2.1 §7)

Componentes ligáveis/desligáveis individualmente nas Opções; arte e textos seguem os nomes canônicos e o comportamento da v1.2.

- **F1 — Mapa de Ameaça (Arena):** desligado por padrão (`V`/botão; estados ligado = moldura violeta/preenchido, desligado = contorno creme); camada em violeta `#C879E8` (nunca ciano/coral), preenchimento 35–45%, contorno 70%; tiro direto = hachura diagonal fina; 3×3 Morteiro = pontilhado/grade nas 9 células; fogo ativo = halo âmbar/laranja + ícone de chama e poças apagadas apenas como contorno/marcador (sem simular ignição); selo "+N" se >3 fontes na célula; legenda recolhível com rótulo ≥16 px indicando a categoria mais severa e permitindo ler as demais; estado vazio com texto “nenhuma ameaça pendente nesta rodada”; legenda “ameaça da união dos inimigos que ainda não ativaram nesta rodada” ou nome do inimigo isolado.
- **F2 — Mesa Aberta (Tabuleiro e Arena):** painel lateral ~260–300 px em 1080p sobre `#0E2A3A` 90%, borda latão, rolável, não modal; estados de ícone: disponível (pip preenchido + contorno creme), já usado (cinza `#69777E` + barra diagonal), ativo (latão + borda dupla), expirando (âmbar + contador numérico); duração sempre em texto + número ("até o próximo turno", "2 rodadas", "1 uso nesta arena" — Reparo 0/1 ou 1/1 nesta arena); blocos recolhíveis; distinguir visualmente bônus de missão × estado aplicado.
- **F3 — Prévia de Engajamento (Tabuleiro):** raio 2 setores (5×5 recortado) tracejado latão/creme com preenchimento `#F6E2A0` 12–18%; setor de contato com anel sólido e rótulo "Contato"; halos de participante (ciano+triângulo / coral+losango); atacante com anel duplo + seta "Atacante"; **cada navio candidato** recebe seu próprio indicador de distância ao contato (0/1/2 setores, por forma + rótulo); placa com contadores “Você leva N · Inimigo leva M” e botões Confirmar (latão) / Cancelar (creme); em Neblina Densa, faixa de aviso âmbar `#F2A541` sobre `#0E2A3A` com triângulo de exclamação + texto “Pode haver navios inimigos ocultos no raio (Neblina Densa)”. Não cobre o botão "Engajar" nem revela ocultos.

## 6. Contrato de atlas + JSON

Cada atlas: `*.png` (potência de dois quando possível) + `*.json` no formato **compatível com libGDX TextureAtlas** (`frames` com `x,y,w,h,rotate?`, `pivot?`, `bounds?`) **estendido** com um bloco `corsarios` para âncoras lógicas (ou arquivo `atlas_index.json` paralelo). Exemplo:

```json
{
  "frames": {
    "ship_escuna_corsario_0_idle": {
      "x": 0, "y": 0, "w": 192, "h": 192,
      "pivot": { "x": 96, "y": 118 }
    }
  },
  "corsarios": {
    "schemaVersion": "1.0",
    "frames": {
      "ship_escuna_corsario_0_idle": {
        "logicalId": "ship/escuna/corsario/0/idle",
        "anchor": { "x": 0.5, "y": 0.61 },
        "facing": 0,
        "padding": 16,
        "sizeClass": "escuna"
      }
    }
  }
}
```

- `anchor` normalizada (0..1) no centro da linha d'água; `pivot` em pixels (para libGDX rotations).
- **Java2D loader** (`J2dAtlasLoader`): lê `frames` + `corsarios.frames`, recorta `BufferedImage` do atlas com cache; desenha em `(cx - pivotX, cy - pivotY)`; desenha seleção/anel na âncora.
- **libGDX loader** (`GdxAssetManager`): `TextureAtlas` lê `frames`; `AtlasRegion` expõe `pivotX/Y` do JSON; estender com parser do bloco `corsarios` (ou índice paralelo) para `logicalId`/`anchor`.
- **Validação de build** (`AssetValidator`, roda em teste/CI): ids duplicados; frames referenciados existem; direções 0..7 presentes para cada casco/facção/estado exigido no lote; estado de facção 8 direções; pivôs dentro do frame; tamanho/padding minimum; paleta de overlays/paleta proibida; nenhum texto embutido (heurística manual/revisão); nomes conforme convenção.

## 7. Pipeline de produção e integração por fase

| Fase | Entregáveis de asset | Integração |
| :--- | :--- | :--- |
| F1 (greybox) | Kit greybox legível (tiles geométricos 9×9/12×12 128×64, 4 silhuetas por porte, marcador Pólvora, footprint 3×3, alcance/LoS/ângulo, anéis aliado/inimigo, marcadores da prévia de engajamento, ícone de arma já disparada); **POC de legibilidade** (Escuna 8 direções + mar + seleção/alcance; relatório 2D pintado × 3D low-poly); tokens de tema; 8 ícones; áudio placeholder + licenças | `J2dAtlasLoader`/catálogo de IDs lê PNG+JSON mesmo em greybox; tela de inspeção simples; `GameConfig`->UI tokens |
| F2 (produção alfa) | Lote de cenário (mar, ilha/rochedo, enseada, recife, farol em estados, neblina, vento, Tempestade); 4 cascos × 2 facções (começar Escuna/Caravela) em 8 direções e estados; ícones 5 armas + 6 skills + 4 missões + bônus + status + farol + arma já disparada; VFX primeira leva; SFX/ambiente/músicas; mockups HUD 1920×1080 e 1280×800 | Apresentação Java2D (e GDX se ativa) troca greybox por atlas finais mantendo os mesmos `logicalId`s; testes visuais/capturas |
| F3 (final) | Lote final completo (Fragata/Galeão, variações de dano, key art, Resultado, créditos, HUD final, VFX final, música/SFX finais, Farol 5 estados, feixe do Vigia, camada do Mapa de Ameaça) | Tema/tokens finais; checklist Guia de Arte §13; capturas 1080p/1280×800; simulação de daltonismo |
| F4 | Asset freeze (sem novos assets após baseline), créditos/licenças, known issues | Build reproduzível; teste em máquina limpa |

## 8. Áudio

- Motor: `javax.sound.sampled` (Java2D e GDX, com áudio libGDX desabilitado) — decodificação de WAV/OGG? `javax.sound.sampled` suporta WAV/AIFF nativamente; OGG/MP3 exigiriam biblioteca extra (JOrbis/JLayer). **Decisão:** usar **WAV PCM** (16-bit, 44.1 kHz, estéreo/mono) para SFX/ambiência/música no MVP, ou adicionar `jlayer`/`jorbis` se o tamanho do WAV for proibitivo (roadmap/risco). Formatos e volumes documentados em `LICENCAS_AUDIO.md`.
- Barramentos: Master / Música / SFX / Ambiente; volumes persistidos; mudo; fade simples na troca de faixa.
- Tocar em thread dedicada; nunca bloquear a EDT/render; parar tudo em `@OnDispose`/`stop()`.

## 9. Checklist de revisão de assets (Guia de Arte §13)

- Silhueta reconhecível em 48 px; proa legível nas 8 direções em ambos os navios.
- Aliado/inimigo distinguíveis em protanopia/deuteranopia/tritanopia (cor + forma).
- Contraste AA para texto/números; bordas de estado ≥3:1.
- Sem texto embutido em sprites; sem valores de regra em imagens.
- Farol do Arquipélago e missão "Posto de Vigia" nunca compartilham sprite/ícone; textos distinguem os três nomes (Posto de Vigia / Farol do Arquipélago / Vigia do Farol).
- VFX não ocultam anel de seleção, barras, HUD ou pré-visualização; ≤3 camadas; sem flashes >3 Hz.
- Atlas sem frames órfãos; todos os ids exigidos pela UI presentes; licenças registradas.
