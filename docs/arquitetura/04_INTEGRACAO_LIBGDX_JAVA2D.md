# 04 — Integração Java2D (host) × libGDX (desktop) × Núcleo

## 1. Problema e decisão

O remit exige **Java + Java2D + libGDX** e distribuição como **plugin do NexusMod**. O host é uma aplicação **Swing/FlatLaf**: o ponto de extensão de tela central devolve um objeto cujo painel é inserido na área central (`ControllerContent<JPanel>`). O libGDX (backend Lwjgl3) cria sua própria janela GLFW/OpenGL e **não oferece** um canvas embutível em `JPanel` de forma suportada e estável.

**Decisão (ADR-0004):**

- **Apresentação primária do plugin (dentro do NexusMod): Java2D + Swing.** Renderiza tabuleiro 9×9, arena 12×12, HUDs, telas e overlays dentro do `JPanel` da tela central. Sem dependência de OpenGL, funciona em qualquer PC que rode o host, sem janela extra.
- **Apresentação secundária desktop: libGDX/LWJGL3.** Aplicação desktop executável (própria janela) com o mesmo núcleo e a mesma lógica de apresentação (`corsarios-app`), para 60 fps, sprites/atlas, VFX e câmera. Pode ser o alvo do jogador fora do host e o laboratório de arte/VFX.
- **Terceira via futura (não MVP):** renderização offscreen em libGDX (FBO → `BufferedImage`) embutida no painel Swing, atrás da porta `RenderPort`, se o Produtor exigir GL dentro do host. Não entra no caminho crítico; riscos de driver/contexto e desempenho em Java2D readback.

Ambas as apresentações consomem o **mesmo contrato**: `MatchController` + `InputSource` → `Command`; estado + eventos → `RenderPort`/view models.

## 2. Portas de apresentação (`corsarios-app`)

```java
public interface InputSource {
    // chamado pela apresentação para enfileirar intenção; devolve Command ou null
    Optional<Command> poll();
}
public interface RenderPort {
    void onStateChanged(MatchState state, List<DomainEvent> events); // eventos já aplicados; para VFX/animação/log
    void onRejected(String reasonCode, Map<String,Object> details);
}
public interface AudioPort {
    void play(SoundId id, float volume);
    void playMusic(MusicId id);
}
public interface ClockPort { long nowNanos(); } // só para animação/VFX, nunca para regras
public interface StoragePort {
    Optional<String> loadSnapshot(); void saveSnapshot(String json);
    void appendMatchLog(String jsonLine);
}
```

- `HumanInputSource` (por apresentação): traduz mouse/tecla em comandos; não calcula regra. Para pré-visualizações, chama `core.rules` (ex.: `DamageCalculator`, `RangeRules`, `LineOfSight`, `EngagementRules.preview`, `ThreatRules`) — **as mesmas** funções usadas pelo `ActionResolver`.
- `BotInputSource` (F2) e `ReplayInputSource` implementam a mesma interface; o `MatchController` não sabe quem gera o comando.
- Apresentação **nunca** altera `MatchState` diretamente; guarda apenas estado efêmero de UI (seleção, câmera, hover, animação em andamento).
- Quando um comando é aceito, o controller emite `state` atualizado + lista de eventos; cada apresentação enfileira animações/VFX e, ao final da animação (ou imediatamente se "efeitos reduzidos"), mostra o novo estado. Regras nunca esperam animação terminar.

## 3. Apresentação Java2D (primária, no host)

### 3.1 Componente e ciclo de vida

- `CorsariosScreenController implements ControllerContent<JPanel>`: raiz `JPanel` com `CardLayout` para Menu / Montagem / Tabuleiro / Arena / Resultado e overlays (Opções, Pausa, Mesa Aberta, Prévia de Engajamento).
- `@OnInit`: carrega `game_config.json` e layouts do classpath via `ConfigLoader` (valida), obtém/cria `GameSession` em `PluginRuntime`, inicializa renderer e tokens de tema, inicia `javax.swing.Timer` (~33 ms → ~30 fps) para animações/re-render; não fazer IO pesado na EDT (se necessário, `SwingWorker` com loading).
- `@OnHide`: para o timer/workers e libera listeners temporários; sessão continua em `PluginRuntime`.
- `@OnDispose`: para timer, descarta `BufferedImage` caches, para áudio, remove listeners.
- Repintura sob demanda: `repaint()` apenas quando estado/animação muda; `Timer` só ativo em telas com animação (evitar queimar CPU no menu). Cachear camadas estáticas (fundo do tabuleiro/arena, tiles) em `BufferedImage` e redesenhar só camadas dinâmicas.

### 3.2 Renderização isométrica 2:1

- Geometria: célula/setor 128×64 px (2:1) na resolução de referência 1920×1080; câmera com pan (WASD/setas/arrastar botão do meio), zoom (roda), `Home` recentraliza no navio ativo; layout seguro em 1280×800.
- Projeção `IsoMath`:
  - mundo (x, y) → tela: `sx = (x - y) * tileW/2`, `sy = (x + y) * tileH/2` (com origem/offset da câmera);
  - tela → célula: inverter a matriz e arredondar/verificar `Path2D` do losango para hit-testing preciso (`Shape.contains`).
- Ordem de desenho: chão/tiles → anéis/alcance/LoS/área 3×3 (prévia) → camada de Mapa de Ameaça (violeta, quando ligada) → efeitos de terreno (fumaça/fogo) → navios ordenados por profundidade (y do mundo) → marcadores/selos → HUD/overlays.
- **Marcos visuais obrigatórios do Guia de Arte:** aliado = ciano `#5FE3D6` + anel sólido + triângulo; inimigo = coral `#FF5B4A` + anel tracejado + losango; alcance verde `#7BE38E`; LoS creme `#F4EBD9` / bloqueio coral; área 3×3 âmbar `#F2A541`; Mapa de Ameaça violeta `#C879E8` (hachura/pontilhado/halo de fogo); Farol selo `#F6E2A0` sobre `#0E2A3A`; nunca depender só de cor.
- Oclusão: tiles de ilha/rochedo altos entre câmera e navio selecionado recebem transparência (fade) — no Java2D, desenhar tile com `AlphaComposite` ou pré-renderizar variante; `OcclusionFader` no renderer.
- Sprites: `ship_{tipo}_{facao}_{dir}_{estado}` com 8 direções; pivô no centro da linha d'água; 16 px de padding; tamanhos-alvo 1080p: Escuna ~192×192, Caravela ~224×224, Fragata ~256×256, Galeão ~288×288. Em greybox (F1), formas geométricas inequívocas por porte. Cache de sprites orientados em `ShipSpriteCache` (carregar sob demanda com `ImageIO` do classpath).
- Animações (F3): idle/bob, navegar, girar, disparar, receber dano, Brace, Evasão, afundar; no Java2D podem ser dirigidas por eventos + interpolação simples no `Timer`; "Efeitos reduzidos" corta partículas/fumaça secundária mantendo marcadores.
- Tipografia/tema: tokens do Guia de Arte (`Cinzel`, `Barlow Condensed`, `IBM Plex Mono`; fallbacks DejaVu/Liberation disponíveis no host/SO) carregados de recursos ou fontes do sistema; contraste AA; escala UI 100%/125% via `Graphics2D.scale`/métricas e re-layout, não apenas zoom de imagem.

### 3.3 HUD e interação

- HUD do Tabuleiro: fase, rodada, turno, Tempestade, HUD da frota (até 5 navios: casco/velame/movimento/bônus), cartões de missões (a de informação é **Posto de Vigia**), indicador de vigia do Posto de Vigia, indicador do **Farol do Arquipélago** no topo (dono/neutro/disputado + selo "Vigia do Farol · até o início da próxima rodada"; para o não controlador, mostrar que o oponente controla sem revelar o que o efeito só mostra a ele).
- HUD da Arena: ordem de turno, ficha do navio ativo (proa, casco, velame, pips de PA total × PA de movimento, Sobrecarga, Brace, selos de Armadura/Evasão/bônus), cartas de armas/skills, log de uma linha, botão Encerrar ativação/turno, botão do Mapa de Ameaça.
- Interação mouse+teclado (GDD §C.1 + v1.2 §I): clique seleciona; clique em destino válido move; `Q`/`E` giram 90°; `1`–`5` armas, `6`–`9` skills; hover mostra prévia (alcance, LoS, ângulo, PA, dano estimado); clique esquerdo confirma; clique direito/`Esc` cancela; `Espaço` encerra ativação (PA restante vira Brace); `Tab` cicla navios não ativados; **`V` alterna o Mapa de Ameaça** (Arena, desligado por padrão; componente focalizável para acessibilidade); `F1` ajuda; `Esc` fecha Mesa Aberta/overlay quando aberto ou abre pausa/opções (hotseat/bot).
- Ações inválidas: mostrar motivo legível vindo de `CommandRejected.reasonCode` (mapear para textos pt-BR), nunca falhar em silêncio.
- Overlays do Pacote Leitura Tática (GDD v1.2 §I; somente leitura, ligáveis/desligáveis individualmente nas Opções, sem PA/turno/estado):
  - **F1 `ThreatMapOverlay` (Mapa de Ameaça — somente Arena):** desligado por padrão; `V`/botão alterna; clique/hover em inimigo isola a ameaça dele, clique fora/“Todos” volta à união; calculado sob demanda com `ThreatRules` (inimigos vivos que **ainda não ativaram na rodada**, PA previsto sem gasto, Sobrecarga não reduz PA de tiro, alcance 4 em Neblina Densa, tiros diretos com LoS pela rotina real, Morteiro união 3×3, fogo ativo e contorno de poças apagadas); estado vazio com texto “nenhuma ameaça pendente nesta rodada”; legenda por categoria/mais severa; camada violeta `#C879E8` (hachura direto, pontilhado Morteiro, halo+chama fogo), acima do terreno e abaixo dos navios, recuo/ocultação quando a prévia da ação está visível; até 3 camadas por célula + selo “+N” (Guia §7). Não mostra rota/dano/alvo da IA.
  - **F2 `ShipStatePanel` (Mesa Aberta — Tabuleiro e Arena):** mesmo componente nas duas fases, ocultando blocos irrelevantes; hover/clique em navio **visível** (no Tabuleiro, oculto não pode ser consultado; na Arena, todos); clique fixa, clique fora/`Esc`/botão fecha; painel ~260–300 px em 1080p fora da grade, rolável, não modal, não bloqueia seleção/movimento/tiro; campos da tabela GDD §I.3 (Casco/Velame, PA total/movimento, armas com “já disparada”, skills e usos restantes — Reparo “0/1 ou 1/1 nesta arena” —, bônus, estados/durações, Posto de Vigia/Vigia do Farol ativos); estados de ícone disponível/já usado/ativo/expirando; nunca histórico/intenção.
  - **F3 `EngagementPreviewOverlay` (Prévia de Engajamento — somente Tabuleiro):** aparece ao final do movimento do navio ativo quando elegível (inimigo a ≤1 setor) e permanece junto ao botão “Engajar” até Confirmar/Cancelar (ou no hover de destino que habilitaria o engajamento, sumindo ao sair); destaca setor de contato, raio 2 setores (5×5 recortado), todos os navios elegíveis (ambos os lados, inclusive atacante), contadores “Você leva N · Inimigo leva M” e **indicador de distância 0/1/2 em cada navio candidato** (não só no atacante); com o componente desligado, o botão Engajar funciona como na v1.1. Em Neblina Densa não revela ocultos: conta só visíveis e exibe a faixa âmbar com o texto “Pode haver navios inimigos ocultos no raio (Neblina Densa)”; inimigos revelados por Posto de Vigia/Vigia do Farol entram na contagem. Confirmar é a ação explícita; cancelar remove a prévia sem alterar estado.
- `javax.sound.sampled` para áudio (SFX/loop/ambiente/música) em thread própria; respeitar volumes/mudo persistidos; não bloquear a EDT.

## 4. Apresentação libGDX (secundária, desktop)

### 4.1 Launcher e configuração

- Módulo `corsarios-presentation-gdx` com `DesktopLauncher` usando `Lwjgl3Application` + `Lwjgl3ApplicationConfiguration`: janela 1920×1080 (redimensionável; testar 1280×800), vsync, título "Corsários vs Bucaneiros", ícone; **desabilitar áudio do libGDX** (áudio via `javax.sound.sampled`/porta comum) para não exigir OpenAL e reduzir nativos.
- Nativos LWJGL 3.3.3 limitados a **Linux x64 e Windows x64** (classifiers `natives-linux`/`natives-windows`); extrair `libgdx64.so`/`gdx64.dll` de `gdx-platform:natives-desktop` na raiz do classpath (ver `01`).
- O desktop reutiliza `corsarios-core`, `corsarios-app` e `corsarios-bot`; **não** depende de Swing/NexusMod. Config/layouts vêm do classpath do JAR (mesmos JSONs).
- Assets: `GdxAssetManager`/`TextureAtlas` (PNG + JSON de atlas) para sprites/tiles/ícones/VFX; UI do GDX pode ser desenhada com `SpriteBatch`/`ShapeRenderer`/`BitmapFont` (ou Scene2D, decisão de implementação) usando os mesmos tokens de tema; não é obrigatório paridade pixel a pixel com Java2D na F1/F2 — paridade funcional e de regras, e paridade visual na F3 (mesmos assets/paleta/hierarquia).

### 4.2 Loop e sincronização

- `ApplicationAdapter`/`Screen` do GDX chama `MatchController` com `InputSource` e traduz eventos em animações/VFX; estado do jogo muta na thread de render (single-threaded), sem concorrência com Swing (modos não rodam juntos no mesmo processo).
- Cálculo de Mapa de Ameaça (componente F1 do GDD §I) no GDX: sob demanda, no máximo 1 recálculo por mudança de seleção/estado; se custar mais que o frame, postergar/cachear por (estado, aliado selecionado).
- Pools de VFX e limite de 3 camadas por célula; opção "Efeitos reduzidos" compartilhada com Java2D.
- Recursos: `dispose()` de texturas/atlas/fontes no `dispose()` da aplicação; ao alternar telas, descarregar atlas não usados se memória apertada.

### 4.3 Paridade entre as duas apresentações

| Aspecto | Java2D | libGDX |
| :--- | :--- | :--- |
| Regras | `corsarios-core` | `corsarios-core` |
| Config/layouts | classpath JSON | classpath JSON |
| Comandos/eventos | iguais | iguais |
| Telas/fluxo | Menu→Montagem→Tabuleiro⇄Arena→Resultado | idem |
| Leitura Tática | overlays Java2D | overlays GDX com mesmos dados/regras |
| Visual (F3) | assets/texto do Guia de Arte (fallback) | assets/atlas do Guia de Arte |
| Plataforma | dentro do NexusMod | execução direta no desktop |

Critério de aceite: cenários de regra são testados no core (independentes de renderer); testes manuais de aceite de UI são executados na apresentação Java2D (host) e, quando o Produtor exigir release desktop, também na GDX.

## 5. Estratégia de evolução (o que NÃO fazer)

- Não colocar lógica de jogo em listeners Swing, `paintComponent`, Actors/Screens GDX ou adaptadores do host.
- Não abrir `JFrame`/janela top-level no modo embutido do host (viola a UX do NexusMod e pode ser bloqueado por ambientes).
- Não depender de `Gdx.app`/`Gdx.graphics` em `corsarios-core` ou `corsarios-app`.
- Não duplicar fórmulas de pré-visualização na UI; extrair para `core.rules` e cobrir com teste de "prévia = resultado".
- Não acoplar assets ao formato de uma única apresentação: o catálogo define IDs e metadados (atlas JSON, pivô, âncoras) consumidos por ambos os loaders.
