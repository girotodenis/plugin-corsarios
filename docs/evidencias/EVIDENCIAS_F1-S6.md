# Evidências — F1-S6 (apresentação greybox Java2D/Swing)

Pasta fora do repositório git, para o `RELATORIO_ACEITE_F1.md` (F1-S7).

- **Commit da F1-S6 na `main`:** `d1c312496f4be92fd68b5a95d413570e841a91af`
  (`feat(f1-s6): apresentacao greybox Java2D/Swing e ciclo de vida da partida na sessao`).
- **Geração:** capturas headless (`BufferedImage` + `Graphics2D`) produzidas pelo teste
  `corsarios-presentation-java2d` → `HeadlessPaintTest`, sem display e sem código de produção
  alternativo:

  ```bash
  cd /home/dsgiroto/Documentos/corsarios_vs_bucaneiros/plugin-corsarios
  mvn -s tools/settings.xml -B -q -pl corsarios-presentation-java2d -am \
    -Djava.awt.headless=true -Dsurefire.failIfNoSpecifiedTests=true \
    -Dtest=HeadlessPaintTest \
    -Dcorsarios.screenshots.dir=/home/dsgiroto/Documentos/corsarios_vs_bucaneiros/evidencias test
  ```

- **Arquivos (1280×800 e 1920×1080):**
  - `01_menu_{1280x800,1920x1080}.png` — Menu principal (Jogar; botão secundário "Sair do jogo (pelo NexusMod)").
  - `02_montagem_{1280x800,1920x1080}.png` — Montagem de frota (J1/J2, orçamento 100 pts, cascos/armas/skills F1).
  - `03_tabuleiro_previas_{1280x800,1920x1080}.png` — Tabuleiro 9×9 com prévia de engajamento (raio 2, contadores, candidatos) e Mesa Aberta.
  - `04_arena_implantacao_{1280x800,1920x1080}.png` — Arena 12×12 em implantação (borda do defensor, zona de 3 fileiras, proa).
  - `05_arena_previa_tiro_{1280x800,1920x1080}.png` — Arena em turnos com prévia de tiro (alcance, alvo, ângulo, dano estimado, PA).
  - `06_resultado_{1280x800,1920x1080}.png` — Resultado (vitória/derrota/empate 0×0, estatísticas, Revanche/Menu).

- **Observações (Arquiteto):**
  - Persistência da partida é **em memória** enquanto o plugin/carregamento durar (sessão do host,
    `GameSession`); snapshot em disco/save é **F2** (ADR-0009).
  - Estas capturas são **headless** (evidência de UI/regras/desenho Java2D). O **smoke visual no
    AppImage real do NexusMod** (carregar o JAR, abrir `corsarios.tela`, jogar as duas partidas
    hotseat e capturar a tela do host) continua **pendente** — CA-F1-10/F1-S7.
