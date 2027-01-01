# Relatório de Aceite — Incremento pós-F1 `v0.1.1` (arte F1 sobre greybox)

> **Status:** RELEASE `v0.1.1` CONCLUÍDA — commit `076081a9185a253398d5421d11613847dd6f499b` na
> `main` (working tree limpo, sem push) e **tag anotada local `v0.1.1`** criada em `076081a`
> (objeto de tag `6cf5c49517178b0914b5b1ee64795d416faf97c0`; sem push), **ratificada pelo Arquiteto**
> (árvore idêntica a `9cd3d2d`, mesmo JAR/sha256 `0732d2b7…`). A tag `v0.1.0` permanece anotada em
> `66decb9` (release greybox validado) e não é reaproveitada. **Incremento encerrado:** smoke rápido
> do JAR `0.1.1` no host **aprovado pelo Programador2** (`HOST_SMOKE_V011.md`, `host_v011_01_menu.png`,
> `host_v011_02_montagem.png`, `host_v011_03_resultado.png`, `host_v011_log.txt`; log sem
> ERROR/Exception do plugin); nada mais pendente.
> **Data:** 31/12/2026 · **Tema:** arte F1 sobre greybox (pedido direto do usuário: "deixar o jogo
> bonito") · **Fonte:** `RELATORIO_ACEITE_F1.md`, `DECISOES_TECNICAS.md` §8.6/§8.7/§9.4,
> `HOST_SMOKE_CA-F1-10.md`, `evidencias/art_integration/HOST_SMOKE_ARTE_F1.md`, `README_DEV.md`.

## 1. Escopo e parecer do Arquiteto

- O Arquiteto aprovou a integração artística de `6e49b9e4fea41936dca14a801477789eaef12da3`
  (`feat/f1-art-integration`, 284 arquivos: 10 classes Java de apresentação, `ArtAssetsTest`,
  `README_DEV.md` e 273 PNGs em `corsarios-presentation-java2d/src/main/resources/assets/art/`) para
  entrar na `main` por fast-forward sobre `66decb9` (sem push), com as ressalvas obrigatórias abaixo.
- **FF executado:** `main` recebeu `6e49b9e` sobre `66decb9` (working tree limpo, sem push).
- **Ressalvas do Arquiteto (todas atendidas):**
  1. Legibilidade dos botões de latão ("Jogar", "Pronto", "Revanche" e "Nova partida com seed" em
     `UiStyles.ArtButton`): corrigida — a arte do kit passou a ser moldura externa e o miolo recebe
     uma face única de latão em gradiente por estado atrás do rótulo, sem a emenda/ornamento de duas
     faixas cruzar o texto. Botões de contorno ("Sair do jogo (pelo NexusMod)", "Menu principal",
     "Cancelar", "Limpar", "Remover" etc.) já estavam legíveis e mantêm o estilo `contorno`.
  2. Subtítulo fixo `v0.1.0` do `MenuPanel` atualizado para `v0.1.1` (conferido em prévia headless).
  3. Dívidas F2 registradas em `README_DEV.md`, neste relatório e em `DECISOES_TECNICAS.md`:
     migração dos PNGs diretos de `ArtAssets` para o pipeline atlas/catálogo da F1-P7
     (`J2dAtlasLoader`), sprites 2x e folhas de VFX, FPS mensurável/GDX jogável e snapshot em
     disco/save.
- **Versionamento:** `v0.1.0` (tag anotada local em `66decb9`, objeto
  `502fd9d868cc432eb54bfd7bd3e9731687fa1ee9`) preservada; `v0.1.1` criada em commit de bump no topo
  de `6e49b9e` (8 poms `0.1.1`, README/relatório, correções visuais e build limpo/JAR), sem push e
  sem reaproveitar `0.1.0`. Ratificação do Arquiteto: vale para
  `076081a9185a253398d5421d11613847dd6f499b` (árvore idêntica a `9cd3d2d`, mesmo JAR/sha256);
  autorizada a tag anotada local `v0.1.1`.

## 2. Commits e build

| Ordem | Marco | Commit |
| :---: | :--- | :--- |
| 1 | Release `v0.1.0` (Fase 1 greybox; tag anotada `v0.1.0`) | `66decb9cd676d666a342d8abae585f79ef8bb611` |
| 2 | Integração de arte F1 na apresentação Java2D (FF na `main`) | `6e49b9e4fea41936dca14a801477789eaef12da3` |
| 3 | Release `v0.1.1` — arte F1 na apresentação e legibilidade de botões (bump 8 poms `0.1.1`, correções de UI, README; árvore idêntica a `9cd3d2d`) | `076081a9185a253398d5421d11613847dd6f499b` |
| 4 | Tag anotada local `v0.1.1` em `076081a` (objeto de tag `6cf5c49517178b0914b5b1ee64795d416faf97c0`; sem push) | ref `refs/tags/v0.1.1` |

- **Build limpo (`./tools/build.sh`, 31/12/2026):** BUILD SUCCESS — **291 testes** (core 216, app 20,
  presentation-java2d 34 com `ArtAssetsTest` 4 e `HeadlessPaintTest`, testing 12, plugin 5,
  `JarContentTest` 4/4 na fase `verify`).
- **JAR:** `corsarios-plugin/target/plugin-corsarios-0.1.1.jar` — 17.676.686 bytes,
  `plugin.properties` `plugin.version=0.1.1`; sha256
  `0732d2b7a00af93accae8a903fbcdbcd8bdc7830e9c17edf65880486f9d65aba`.
- `original-plugin-corsarios-0.1.1.jar` = 6.982 bytes; `git status` limpo; nenhum push.

## 3. Correções de UI e prévias (antes/depois)

- `UiStyles.ArtButton`: para `kind="latao"` desenha o PNG do kit como moldura (9-slice) e pinta uma
  face única de latão (`GradientPaint` claro→escuro variando por normal/ativo/pressionado/
  desabilitado) atrás do rótulo, com contorno escuro fino e brilho superior; o texto Swing continua
  em `CHARCOAL` bold. Elimina a emenda de duas faixas (vidro translúcido/latão) que cruzava o texto.
- `MenuPanel`: subtítulo `"Estratégia tática naval em turnos · hotseat local · v0.1.1"`.
- **Prévias headless (1280×800, `HeadlessPaintTest`):**
  - **Antes** (`6e49b9e`): `evidencias/art_integration/v011/antes/01_menu_1280x800.png` …
    `06_resultado_1280x800.png` (mostram o botão de latão com o texto sobre a emenda).
  - **Depois** (`076081a`): `evidencias/art_integration/v011/depois/01_menu_1280x800.png` …
    `06_resultado_1280x800.png` (botões "Jogar", "Pronto" e "Revanche" legíveis; subtítulo v0.1.1).
  - As versões atualizadas também substituem `evidencias/art_integration/01..06_*_1280x800.png`.
- **Evidência do host com arte (JAR `6e49b9e`):**
  `evidencias/art_integration/HOST_SMOKE_ARTE_F1.md` + `host_art_log.txt` + 8 PNGs 1920×1080
  (`host_art_01_menu.png` … `host_art_08_resultado_vitoria.png`): smoke visual do Programador2
  **aprovado** — 1 partida hotseat completa até o Resultado com artes em Menu, Montagem, Tabuleiro,
  Arena e Resultado; log do host com 32 linhas sem ERROR/Exception do plugin (único WARN é do
  catálogo do host). Smoke do Arquiteto:
  `/tmp/corsarios-host-art-review/host_menu_art3.png` (menu com arte carregada pelo classloader do
  plugin, sem erros).
- **Smoke rápido do JAR final `0.1.1` — APROVADO pelo Programador2 sem ressalvas visuais**
  (`evidencias/HOST_SMOKE_V011.md` + `host_v011_log.txt` + 3 PNGs 1920×1080): JAR
  `plugin-corsarios-0.1.1.jar` (17.676.686 bytes, `plugin.version=0.1.1`, sha256
  `0732d2b7a00af93accae8a903fbcdbcd8bdc7830e9c17edf65880486f9d65aba`) no host NexusMod real
  (AppImage extraído `/tmp/corsarios-host-smoke/squashfs-root`, `NEXUSMOD_HOME=/tmp/corsarios-host-smoke/data-f1s7e`
  temporário, Xwayland `:2`, janela 1920×1080). Fluxo: **Menu** com subtítulo `v0.1.1` e botão
  "Jogar" legível (`host_v011_01_menu.png`) → **Montagem** com botão "Pronto" legível
  (`host_v011_02_montagem.png`) → **Resultado** "Vitória de Jogador 1 · Corsários /
  `FROTA_INIMIGA_ANULADA`" com botão "Revanche" legível (`host_v011_03_resultado.png`); botões de
  contorno ("Sair do jogo", "Limpar", "Menu principal") legíveis; log com 32 linhas, sem
  ERROR/Exception do plugin (único WARN é do catálogo do host, `XmlSupport` ISO-8859-1 vs UTF-8).
  O JAR `0.1.1` difere do JAR `6e49b9e` apenas no fix de UI, subtítulo, bump de versão e README.

## 4. Pendências e dívidas F2

- **Tag `v0.1.1`:** criada (anotada) em `076081a9185a253398d5421d11613847dd6f499b`; objeto
  `6cf5c49517178b0914b5b1ee64795d416faf97c0`; `git tag -l` = `v0.1.0`, `v0.1.1`; sem push.
- **Encerramento:** smoke rápido do JAR `plugin-corsarios-0.1.1.jar` no host **aprovado** pelo
  Programador2 (`HOST_SMOKE_V011.md`, `host_v011_01_menu.png`, `host_v011_02_montagem.png`,
  `host_v011_03_resultado.png`, `host_v011_log.txt`; Menu v0.1.1 → Montagem → Resultado /
  `FROTA_INIMIGA_ANULADA`, botões legíveis, log limpo). **Nada mais pendente para o incremento
  `v0.1.1`**; `main` limpa em `076081a`, tag anotada `v0.1.1` (objeto
  `6cf5c49517178b0914b5b1ee64795d416faf97c0`), sem push.
- **Dívidas F2 (apresentação/arte):** migrar os PNGs diretos de `ArtAssets` para o pipeline
  atlas/catálogo da F1-P7 (`J2dAtlasLoader`); ligar sprites 2x e folhas de VFX (disparo/fogo/fumaça
  etc.); FPS mensurável/GDX jogável; snapshot em disco/save. O fallback greybox permanece disponível
  via `-Dcorsarios.art.disabled=true` e é coberto por `ArtAssetsTest`/`HeadlessPaintTest`.
