# Smoke CA-F1-10 — plugin no host NexusMod real (AppImage)

**Resultado:** PASSOU (com ressalva: FPS não instrumentado — a UI greybox não tem contador de FPS; ver Estabilidade).
**Data:** 31/12/2026 · **Plugin:** Corsários vs Bucaneiros **0.1.0** (release `66decb9`)
**JAR usado:** `corsarios-plugin/target/plugin-corsarios-0.1.0.jar`, copiado para `data-f1s7d/plugins/plugin-corsarios-0.1.0.jar`
(749.101 bytes, `plugin.version=0.1.0`, sha256 `4a5735e3529f0fe5f511bce9cd25cdd5e828c6214a7672b31e6f06264a516ed5`;
o JAR do repositório foi recomitado às 13:24 com os mesmos 446 entries idênticos — o sha256 externo difere só por timestamps do zip).

## Ambiente do host (real, AppImage extraído)

- Host: NexusMod AppImage extraído em `/tmp/corsarios-host-smoke/squashfs-root` (`AppRun` + `nexusmod-bootstrap-0.0.1.jar`).
- `NEXUSMOD_HOME=/tmp/corsarios-host-smoke/data-f1s7d` (temporário; **não** usa `~/.local/share/nexusmod`).
- Execução isolada em **Xwayland dedicado `:2`** (2400×1320) para não disputar cliques com outro agente que usava o `:1`:
  `DISPLAY=:2 NEXUSMOD_HOME=... APPDIR=/tmp/corsarios-host-smoke/squashfs-root /tmp/corsarios-host-smoke/squashfs-root/AppRun`
  (o `APPDIR` do ambiente apontava para um mount AppImage antigo; foi sobrescrito).
- Janela do jogo: **1920×1080** (content window `0x20003a`, capturada em 1920×1080; top-level `0x200032`).
- Instalação: host carregou `plugin-corsarios-0.1.0.jar`; `corsarios.tela` registrado em Jogos; aberto em
  **Jogos → Corsários vs Bucaneiros**.
- Automação: `java.awt.Robot` (`/tmp/corsarios-host-smoke/Drive.java` + `win.py`, fora do repositório), com
  cliques/teclas nas coordenadas da janela; capturas em PNG via `ffmpeg -f x11grab` no Xwayland `:2` com recorte
  para o content window 1920×1080. Nenhum código de produção do jogo foi alterado.

## Partida 1 — vitória/derrota (FROTA_INIMIGA_ANULADA)

- **Montagem (hotseat):** seed padrão `20261231`.
  - Jogador 1 · Corsários: **Fragata** (26) + 2× **Canhão Leve** (4+4) = **34 pts**.
  - Jogador 2 · Bucaneiros: **Escuna** (12) + 1× **Canhão Leve** (4) = **16 pts**.
  - Evidências: `host_partida1_montagem_j1.png` (arma selecionada; 34 pts na confirmação), `host_partida1_montagem_j2.png`.
- **Tabuleiro 9×9 (Rodada 1–2):** P1 Escuna move (4,0)→(4,3) e encerra turno; P0 Fragata move (4,8)→(4,5) e encerra
  turno; P1 passa; P0 Fragata move (4,5)→**(4,4) Farol**, adjacente à Escuna em (4,3).
  - **Prévia de Engajamento (F3/F1)** abriu automaticamente: “Você leva 1 · Inimigo leva 1”, contato setor (5,5) /
    `bp_lighthouse`, distâncias 0 e 1, botões Cancelar/Confirmar; **Mesa Aberta** mostrando Fragata (C58/58 V5/5
    Proa N, 2× Canhão Leve disponíveis). Confirmado por clique em “Confirmar engajamento” → **Arena** `bp_lighthouse`.
  - Evidências: `host_partida1_tabuleiro.png`, `host_partida1_tabuleiro_previa_engajamento.png`.
- **Arena 12×12 — implantação:** defensor J2 (Escuna) escolheu borda **Sul** e proa **Sul**, célula **(6,10)**
  (1-indexada); atacante J1 (Fragata) na borda oposta **Norte**, proa **Norte**, célula **(6,3)**.
  `host_partida1_arena_implantacao.png`.
- **Arena — turnos:** atacante J1 age primeiro. Fragata move (5,2)→(5,4) (2 PA; restam 4). Seleciona Canhão Leve
  (slot 1), alvo Escuna em (5,9) (coluna 5): prévia mostra **POPA ×1,5 → 18 de dano (C28→10)**, alcance 5, LoS ok,
  2 PA. Tiro aplicado: status “Dano aplicado: 18 em p1_escuna_1 (C28→10)”, Escuna C10/28, arma 1 “já disparada”,
  PA 4→2 (`host_partida1_arena_previa_tiro.png`, `host_partida1_arena_tiro.png`). Canhão Leve (slot 2) no mesmo
  alvo → 18 de dano → C10→0, **afundada** → `ArenaEnded`/`ArenaHarvested`/`MatchEnded` → **Resultado**.
- **Resultado:** “**Vitória de Jogador 1 · Corsários**” — “A frota inimiga foi anulada — oponente sem navios.” —
  Rodada 2 · arenas 1 · missões coletadas 0 · navios afundados 1 · movimentos 4 · engajamentos 1 · seed 20261231 ·
  mapa layout_01 · motivo `FROTA_INIMIGA_ANULADA`. Botões **Revanche** e **Menu principal**.
  `host_partida1_resultado_vitoria.png`.
- **“Jogar novamente”:** o botão equivalente é **Revanche**; clicado após a Partida 1 → abriu **Montagem zerada**
  (Jogador 1 · Corsários, 0/100 pts, 0/5 navios) = início da Partida 2 (`host_revanche_montagem_zerada.png`).

## Partida 2 — EMPATE 0×0 no mesmo ataque de Morteiro (AMBAS_AS_FROTAS_ANULADAS)

- **Montagem (Revanche, mesma seed):**
  - Jogador 1 · Corsários: **Escuna** (12) + **Morteiro** (10) = **22 pts**.
  - Jogador 2 · Bucaneiros: **Escuna** (12) + **Morteiro** (10) = **22 pts**.
  - Evidências: `host_partida2_montagem_morteiro.png`; (J2 confirmado com mesmo padrão).
- **Tabuleiro 9×9:** mesma sequência de movimento/engajamento no Farol (4,4) → `bp_lighthouse`; prévia de engajamento
  “Você leva 1 · Inimigo leva 1” e confirmação (`host_partida2_tabuleiro.png`).
- **Arena — implantação:** J2 Escuna borda Sul/proa Sul em (5,9); J1 Escuna borda Norte/proa Norte em (5,2) →
  `ARENA_TURNS`, atacante J1 primeiro.
- **Arena — turnos:**
  1. Turno J1: Escuna move (5,2)→**(5,8)** (6 PA gastos; restam 0), encerra ativação (0 PA → 0 Brace), encerra turno.
  2. Turno J2 (Rodada 1): seleciona Escuna em (5,9), escolhe **Morteiro** (slot 1, 3 PA), alvo **(6,10)**
     (célula da própria Escuna; área 3×3 cobre (5,8) e (5,9)). Prévia: `Morteiro · 3 PA · alcance 8 · PA restante 6`;
     “Alvo (6,10) · área 9 células”; 2 alvos: Escuna 18 (C28→10) e Escuna 18 (C28→10); Total 36 · inimigo 18 · aliado 18;
     aviso âmbar “**Fogo amigo: atinge navio do seu lado!**” (`host_partida2_arena_previa_morteiro.png`).
     Tiro aplicado: **ambas as Escunas C10/28**; Morteiro “já disparada”; restam 3 PA → 4× `Q` (giros 90°: 0+1+1+1 = 3 PA)
     até PA 0; encerra ativação (0 PA → 0 Brace); encerra turno (`host_partida2_arena_fogo_amigo.png`).
  3. Turno J1 (Rodada 2): seleciona Escuna em (5,8), escolhe Morteiro, alvo **(5,8)** — área 3×3 cobre (5,8) e (5,9).
     Um único ataque de Morteiro aplica **18 de dano em cada Escuna (C10→0 nas duas)**; ambas afundam no mesmo evento
     → arena encerra com `AMBOS_ANULADOS` → `ArenaHarvested` → `VictoryChecker` DRAW → **RESULT**.
- **Resultado:** “**Empate 0×0**” — “**Ambas as frotas foram anuladas no mesmo evento.**” — Rodada 2 · arenas 1 ·
  missões coletadas 0 · **navios afundados 2** · movimentos 4 · engajamentos 1 · seed 20261231 · mapa layout_01 ·
  motivo **`AMBAS_AS_FROTAS_ANULADAS`**. `host_partida2_empate_resultado.png`.
- **Revanche após empate:** clicada → **Montagem Jogador 1 zerada** (0/100, 0/5) (`host_revanche_pos_empate_montagem_zerada.png`).

## Navegação do host (persistência de sessão — ADR-0009)

Ainda na tela Resultado do Empate 0×0: clicado **Mermar → Sala em rede** (outra tela do host; o controller da tela
do jogo é descartado) e depois **Jogos → Corsários vs Bucaneiros**. A tela reabriu **diretamente no Resultado
“Empate 0×0”** com o mesmo estado/hash — persistência em memória na `GameSession` funcionando no host real.
Evidências: `host_navegacao_outra_tela_host.png`, `host_navegacao_volta_resultado.png`.

## Estabilidade / FPS / log

- **FPS:** a apresentação greybox Java2D/Swing é repintura sob demanda e **não possui contador de FPS**; não foi
  medida taxa de quadros. Observação: a sessão rodou ~7 min no host real, todas as ações (cliques/teclas) refletiram
  na UI sem travar ou atrasar perceptivelmente; processo Java do host com ~4% de CPU e ~300 MB RSS ao final.
- **Log do host/plugin (`NEXUSMOD_HOME/logs/sistema_2026_12_31.log`, cópia `host_log_smoke.txt`):** 32 linhas;
  plugin instalado e registrado (`corsarios.tela`), **sem nenhuma ERROR/Exception do plugin**. Único WARN é do
  próprio host (`com.dsg.nexusmod.updates.XmlSupport - Catálogo XML declara ISO-8859-1, mas contém UTF-8`), do
  catálogo de plugins, não relacionado ao jogo. O plugin não emite logs próprios na F1 (silencioso).
- **Ressalva:** o smoke foi executado em Xwayland dedicado `:2` com o AppImage extraído (não no AppImage montado
  em si nem em `~/.local/share/nexusmod`); a janela foi configurada em 1920×1080.

## Arquivos de evidência (`Documentos/corsarios_vs_bucaneiros/evidencias/`)

- `host_menu.png`
- `host_partida1_montagem_j1.png`, `host_partida1_montagem_j2.png`
- `host_partida1_tabuleiro.png`, `host_partida1_tabuleiro_previa_engajamento.png`
- `host_partida1_arena_implantacao.png`, `host_partida1_arena_previa_tiro.png`, `host_partida1_arena_tiro.png`
- `host_partida1_resultado_vitoria.png`
- `host_partida2_montagem_morteiro.png`, `host_partida2_tabuleiro.png`
- `host_partida2_arena_previa_morteiro.png`, `host_partida2_arena_fogo_amigo.png`
- `host_partida2_empate_resultado.png`
- `host_revanche_montagem_zerada.png`, `host_revanche_pos_empate_montagem_zerada.png`
- `host_navegacao_outra_tela_host.png`, `host_navegacao_volta_resultado.png`
- `host_log_smoke.txt` (log do host)
- (mais as 12 capturas headless 1280×800/1920×1080 e `EVIDENCIAS_F1-S6.md` da F1-S6)
