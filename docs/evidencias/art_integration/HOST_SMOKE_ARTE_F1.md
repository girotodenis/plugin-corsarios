# Smoke visual no host real — JAR com artes F1 (branch `feat/f1-art-integration`)

**Resultado:** PASSOU — o JAR com artes da branch (`6e49b9e`) carregou e jogou no host NexusMod real (AppImage extraído),
com Menu, Montagem, Tabuleiro (prévia de engajamento + Mesa Aberta), Arena (implantação, turnos, prévia de tiro) e
Resultado renderizando as artes do Artista; sem erros no log do plugin.

- **Data:** 31/12/2026 · **JAR testado:** `plugin-corsarios-0.1.0.jar` do worktree `plugin-corsarios-art`
  (branch `feat/f1-art-integration`, commit `6e49b9e4fea41936dca14a801477789eaef12da3`), 17.675.692 bytes,
  sha256 `e5e7941cf662a3136c4a88d0e1645e9128a18aaa01291478f7a08e9b24dec1c3`.
  (Durante o smoke a main avançou para `9cd3d2d` / tag `v0.1.1` com correções de UI — não testado nesta rodada.)
- **Ambiente:** host AppImage extraído em `/tmp/corsarios-host-smoke/squashfs-root`;
  `NEXUSMOD_HOME=/tmp/corsarios-host-smoke/data-f1s7d-art` (temporário, não toca `~/.local/share/nexusmod`);
  Xwayland dedicado `:2` (2400×1320), janela do jogo **1920×1080**; automação `java.awt.Robot` + capturas
  `ffmpeg x11grab` (`/tmp/corsarios-host-smoke`, fora do repositório). Main/tag não foram tocadas.
- **Fluxo executado (partida hotseat completa, vitória/derrota):**
  - **Menu** com key art + painel 9-slice e botão `Jogar` com arte (`host_art_01_menu.png`).
  - **Montagem** com fundo suave, cartões com arte dos cascos, botões com ícones e 9-slice
    (`host_art_02_montagem.png`): J1 Fragata + 2× Canhão Leve; J2 Escuna + Canhão Leve.
  - **Tabuleiro 9×9** com tiles de mar/ilha HD, Farol, marcadores de Pólvora, sprites dos dois kits
    (Corsários/Bucaneiros) nas 8 direções, anéis aliado/inimigo preservando forma+cor e rótulos
    (`host_art_03_tabuleiro.png`); prévia de Engajamento + Mesa Aberta com arte (`host_art_04_tabuleiro_previa.png`).
  - **Arena 12×12** `bp_lighthouse`: implantação com arte (`host_art_05_arena_implantacao.png`), turnos com sprites
    e cartas de arma com ícones (`host_art_06_arena_turnos.png`), prévia de tiro (POPA 18, C28→10) com arte
    (`host_art_07_arena_previa_tiro.png`).
  - **Resultado** com ilustração de vitória + painel 9-slice: “Vitória de Jogador 1 · Corsários”, motivo
    `FROTA_INIMIGA_ANULADA` (`host_art_08_resultado_vitoria.png`).
- **Log do host/plugin (`host_art_log.txt`):** 32 linhas, nenhuma ERROR/Exception do plugin; único WARN é do
  catálogo de plugins do host (`XmlSupport` ISO-8859-1 vs UTF-8), não relacionado ao jogo.
- **Observação:** smoke visual de UI/arte; a lógica de regras já havia sido coberta no smoke CA-F1-10 (greybox)
  e nos 291 testes. VFX animadas e sprites 2x não estão ligados nesta passada (conforme entrega).
