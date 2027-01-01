# Smoke rápido v0.1.1 — JAR final com arte no host NexusMod real

**Resultado:** APROVADO. JAR `plugin-corsarios-0.1.1.jar` (17.676.686 bytes, `plugin.version=0.1.1`, sha256
`0732d2b7a00af93accae8a903fbcdbcd8bdc7830e9c17edf65880486f9d65aba`) carregado no host NexusMod real
(AppImage extraído em `/tmp/corsarios-host-smoke/squashfs-root`, `NEXUSMOD_HOME=/tmp/corsarios-host-smoke/data-f1s7e`
temporário, Xwayland isolado `:2`, janela 1920×1080).

- **Menu:** key art + painel 9-slice; título “Corsários vs Bucaneiros”, subtítulo “Estratégia tática naval em turnos ·
  hotseat local · **v0.1.1**”; botão **“Jogar”** com face única de latão e rótulo legível; “Sair do jogo (pelo NexusMod)”
  legível — `host_v011_01_menu.png`.
- **Montagem:** fundo suave, botões de adicionar casco com ícone, cartões com arte; botão **“Pronto”** com face de latão
  e rótulo legível; “Limpar” legível — `host_v011_02_montagem.png`.
- **Resultado (fluxo curto de vitória: Fragata + 2× Canhão Leve vs Escuna + Canhão Leve):** “Vitória de Jogador 1 ·
  Corsários” / `FROTA_INIMIGA_ANULADA`; botão **“Revanche”** com face de latão e rótulo legível; “Menu principal” legível
  — `host_v011_03_resultado.png`.
- **Prévias headless novas `01..06` revisadas:** todos os rótulos legíveis (Jogar, Pronto, Revanche, Encerrar ativação,
  Girar, Confirmar engajamento etc.), sem texto encoberto.
- **Diff `9cd3d2d` revisado:** `UiStyles.ArtButton` (face única de latão atrás do rótulo, moldura do PNG como borda,
  estados normal/ativo/pressionado/desabilitado), `MenuPanel` subtítulo 0.1.1, bump 0.1.0→0.1.1 nos 8 poms,
  `README_DEV.md`; sem alterações indevidas.
- **Log (`host_v011_log.txt`):** 32 linhas, sem ERROR/Exception do plugin; único WARN é do catálogo do host
  (`XmlSupport` ISO-8859-1 vs UTF-8), não relacionado ao jogo.
- Main não alterada por mim; JAR do repo conferido com sha256 `0732d2b7…d65aba`.
