# DECISÕES TÉCNICAS — Corsários vs Bucaneiros

> **Versão:** 1.0 (MVP) · **Data:** 31/12/2026
> **Status:** Decisões do Produtor/Orquestrador adotando as recomendações do Game Designer, do Coordenador Técnico e do Arquiteto. Servem de linha de base executável da Fase 1; qualquer alteração exige atualização deste arquivo, do GDD e dos vetores de teste correspondentes.
> **Fontes:** `GDD_v1.2_Completo.md` (§§H, I, J, K), `Guia_de_Arte.md` (v1.2.1), `plano/inicio/PLANO_EXECUCAO_TECNICA_v2.md`, `arquitetura/` (15 documentos), `BRIEFING_FONTE.md`.

## 1. Decisões de produto e escopo

| # | Decisão | Valor adotado |
| :-: | :--- | :--- |
| P1 | Stack e entrega | Godot rejeitado. Jogo como **plugin JAR do NexusMod** (PF4J): núcleo determinístico em Java puro + apresentação **Java2D/Swing embutida no host**; **libGDX/LWJGL3 desktop** como build secundária. Build Maven multi-módulo. |
| P2 | Linha de base documental | **GDD v1.2** (`gddVersion: "1.2"`) e **Guia de Arte v1.2.1** vigentes. Nomes canônicos: missão **Posto de Vigia**, marco **Farol do Arquipélago**, efeito **Vigia do Farol**. |
| P3 | Escopo do MVP | Duelo 1v1 (Bot 2 níveis + hotseat local), 4 cascos, 6 skills, 5 armas, 3 layouts no bioma tropical, 5 telas (Menu, Montagem, Tabuleiro, Arena, Resultado). Online, campanha, liga, tutoriais estruturados e biomas 2–5 ficam pós-MVP. As demais 24 ideias do Pesquisador ficam fora do MVP. |
| P4 | Reparo de Emergência (§K) | **1 uso por navio por arena**, redefinido ao entrar em nova arena. Custo 5, PA 2, cura 15 inalterados. |
| P5 | Farol do Arquipélago (§J) | Entra no MVP como **módulo opcional/desligável** por `lighthouse.enabled`, **habilitado por padrão** nos 3 layouts; centro fixo (5,5) 1-indexado = (4,4) 0-indexado; bloqueio por Tempestade; pipeline Tempestade → spawn de missões → encerra Vigia/verifica Farol → contadores de revelação → turno. |
| P6 | Recomendações do GDD §§H/K | Aceitas: Tempestade a partir da rodada 8 (10 de dano ignorando Armadura/Defesa/Brace); fogo de piche aceso pelo impacto do Morteiro (3×3, 2 rodadas, 8 de dano); Tiro de Corrente não fere Velame (rasgo de vela é feedback de Sobrecarga); Velame só cai por recifes; sem retirada; cobertura baixa sem bônus numérico; Casco/Velame persistem entre arenas e na arena. |
| P7 | Leitura Tática (§I) | Pacote opcional/desligável por componente: **F1 Mapa de Ameaça** (só Arena, desligado por padrão, inimigos visíveis que ainda não atiraram/ativaram, sem previsão de movimento), **F2 Mesa Aberta**, **F3 Prévia de Engajamento** (não revela ocultos em Neblina Densa; indicador de distância por candidato). Ordem de leitura F3 → F2 → F1. |
| P8 | Arte e apresentação | Rota 2D isométrico pintado para o host Java2D; libGDX desktop pode usar a mesma direção com paridade de regras; rota visual final (2D pintado × low-poly 3D) validada no POC F1-P1. Áudio em WAV PCM (fallback) ou OGG conforme tamanho do pacote. |
| P9 | Integração com o host | Uma única tela central do NexusMod com opções internas; persistência em `pluginSettings()`/ambiente; snapshots/retomada conforme arquitetura; sem telemetria de dados pessoais. |
| P10 | Autoria e governança | Este documento é mantido pelo Produtor com o Game Designer; alterações de regra exigem mudança no GDD, neste arquivo e nos vetores/goldens de teste. |

## 2. Decisões técnicas de regra (D1–D22)

Adotadas do `PLANO_EXECUCAO_TECNICA_v2.md` §1.9 e do `GDD_v1.2_Completo.md` (§§I/J/K prevalecem em caso de conflito).

| # | Tema | Regra | Módulo |
| :-: | :--- | :--- | :--- |
| D1 | Ângulo em 8 direções | `delta = wrap8(rumo(alvo→atacante) − proa_alvo)`; `|delta| ≤ 1` → FRONTAL; `2 ≤ |delta| ≤ 3` → LATERAL; `|delta| = 4` → POPA; Morteiro sempre FRONTAL (×1.0) | `AngleRules` |
| D2 | Linha de visão | Segmento por supercover; qualquer célula atravessada que bloqueie bloqueia; empate em quina = bloqueado | `LineOfSight` |
| D3 | Alcance | Chebyshev; neblina densa limita qualquer arma a 4; sem PA/alcance não atira | `RangeRules` |
| D4 | Giro na arena | 90° grátis por ativação antes do primeiro giro pago; extra custa 1 PA do total; proa em 8 direções | `ArenaMovementRules` |
| D5 | PA e Náufrago | `PA_turno = PA_Base + bônus` (1º turno da arena); `PA_movimento_máx = min(PA_Base, máx(0, Velame − Sobrecarga))`; Náufrago não aumenta o teto de movimento | `ArenaMovementRules` |
| D6 | Movimento no tabuleiro com vento | Entrar em recife custa 2 (e −1 Velame); +1 setor por vento a favor só se houver ≥1 passo no sentido do vento; orçamento = `min(Movimento_base + Velas + vento, Velame_atual)`; Velame 0 = não move | `BoardMovementRules` |
| D7 | Visão tática e revelações | Inimigo visível se houver revelação ativa (Posto de Vigia ou Vigia do Farol) **ou** navio aliado a ≤3 setores; setor `fog` → ≤1. Revelação ativa ignora distância/neblina e revela posição e movimentos executados; fontes em união, contadores independentes | `VisibilityRules` |
| D8 | Missões | 2 iniciais; máx. 3; +1/rodada se <3; setor navegável, livre, fora da Tempestade, a ≥3 setores de qualquer navio e **≠ setor do Farol**; coleta ao terminar ativação; bônus por navio, máx. 1/tipo, novo substitui; combate consumido no fim da próxima arena; **Posto de Vigia**: 2 rodadas completas a partir da rodada seguinte, não consumido em arena | `MissionRules` |
| D9 | Fim de ativação no tabuleiro | Na Tempestade: 10 de dano ao Casco ignorando Armadura, Defesa e Brace; afundamento conta para a derrota | `StormRules` |
| D10 | Tempestade | Anel = `min(x, y, 8−y, 8−x)`; rodada `r ≥ 8` → anéis `≤ r−8` (r8: 0; r9: 0–1; r10: 0–2; r11: 0–3; r12: todos) | `StormRules` |
| D11 | Engajamento | Declarado pelo navio ativo que termina o movimento a ≤1 setor de inimigo; participantes: todos os navios dos dois lados a ≤2 setores do atacante; contato = setor do atacante → `sectorBlueprint`; defensor escolhe borda; 3 fileiras; proa em 8 direções; defensor posiciona primeiro alternando; atacante age primeiro | `EngagementRules`, `PlacementController` |
| D12 | Retorno da arena | Sobreviventes voltam aos setores de origem com Casco/Velame atuais; bônus de combate consumidos; Brace/Evasão/Sobrecarga expiram/resetam; **Reparo: 1 uso por navio por arena, redefinido ao entrar em nova arena** (GDD §K) | `MatchFlow`, `StatusRules` |
| D13 | Fogo de piche | Poça em célula livre a ≤3 (máx. 1 ativa/navio); acende quando Morteiro inclui a célula ou adjacente na área 3×3; área acesa 3×3 por 2 rodadas; início do turno de cada jogador: 8 de dano ao Casco (aliados inclusive), 1×/rodada/navio; Armadura não se aplica, Defesa/Brace sim | `FireRules` |
| D14 | Cortina de Fumaça | Nuvem 3×3 a ≤4 células (pode sobrepor unidade), 2 turnos completos; bloqueia LoS só do Canhão Longo | `SmokeRules` |
| D15 | Empurrão da Caronada | Alvo move 1 célula para longe do atirador se livre e dentro do tabuleiro/fora de ilha; bloqueado = não move | `WeaponRules` |
| D16 | Alvo do Morteiro | Célula-alvo a ≤8 (4 em neblina densa); 3×3 recortada pelas bordas; atinge todos os navios ali, inclusive aliados | `WeaponRules` |
| D17 | LoS das armas | Canhão Longo bloqueado por ilha e fumaça; Canhão Leve, Caronada e Tiro de Corrente só por ilha; Morteiro ignora tudo | `LineOfSight` |
| D18 | Uso por ativação | Cada arma instalada 1×/turno; skills ativas pagam PA e respeitam limites; PA não estoca | `TurnScheduler`, `SkillRules` |
| D19 | **Farol do Arquipélago / Vigia do Farol** (GDD §J — prevalece sobre a v1.1) | Exatamente 1 Farol por mapa no **centro fixo (5,5) 1-indexado = (4,4) 0-indexado**, navegável, sem custo extra, sem bloquear LoS, sem dano próprio; **não é missão**, não ocupa vaga, não é coletado/descartado, **não recebe spawn de missão**; se o módulo está desligado, o setor volta ao terreno normal. No início da rodada (etapa 3 do pipeline): **após o spawn de missões**, se o setor **não está em Tempestade** e exatamente um jogador tem ≥1 navio vivo no setor → recebe **Vigia do Farol** até o início da próxima rodada; ambos ou nenhum → ninguém; múltiplos navios do mesmo lado não acumulam; verificação não roda durante arena. O efeito revela **posição atual de todas as embarcações inimigas** e **cada deslocamento efetivamente executado** (origem→destino) no tabuleiro, ignorando distância/Neblina Densa, sem revelar planos/alvos/bônus; visibilidade = união com a visão normal e com o Posto de Vigia, contadores independentes. Retrato do início da rodada: sair/afundar/entrar durante a rodada só vale na próxima verificação; manter-se sozinho renova. Se Tempestade no setor: ninguém recebe, efeito anterior termina, dano normal de Tempestade se aplica. Módulo **MVP opcional/desligável** (`lighthouse.enabled`; recomendação do GD: habilitado por padrão nos 3 layouts se implementado). HUD mostra neutro/controlado/contestado e o efeito ativo com expiração; ajuda explica os três nomes | `LighthouseRules`, `TurnScheduler.startOfRound`, `VisibilityRules` |
| D20 | **Prévia de Engajamento (F3)** (GDD §I.4 — prevalece) | No Tabuleiro, quando o navio ativo termina o movimento/está elegível (inimigo a ≤1 setor), `EngagementRules.preview(state, attackerId, viewerPlayer) -> {participantsByPlayer, attackerShipId, contactSector, blueprintId, hiddenWarning}` usa a mesma regra de `participants` (raio ≤2, ambos os lados, Chebyshev, inclui o atacante). A UI destaca todos os navios **visíveis** elegíveis (contador “Você leva N · Inimigo leva M”), o setor de contato e um **indicador de distância (0/1/2) por candidato** (não só do atacante). Em **Neblina Densa**, não revela nem conta inimigos ocultos e exibe o aviso “Pode haver navios inimigos ocultos no raio (Neblina Densa)”; inimigos revelados por Posto de Vigia/Vigia do Farol entram na contagem. Confirmar → a prévia destaca/conta apenas os participantes visíveis; os participantes reais podem incluir inimigos ocultos em Neblina Densa, que a prévia não revela (o aviso permanece); cancelar não altera estado; nenhuma alteração de regra de visão | `EngagementRules.preview`, `EngagementPreviewOverlay` |
| D21 | **Mapa de Ameaça (F1) e Mesa Aberta (F2)** (GDD §I.2/I.3 — prevalece) | **Mapa de Ameaça**: só na **Arena**, **desligado por padrão**, `V`/botão, preferência persistente; por demanda, exibindo a união das ameaças dos inimigos visíveis que ainda não ativaram, com filtro por inimigo (clicar/passar o mouse em um navio inimigo isola a ameaça dele); a seleção de aliado na UI, se existir, não restringe o conjunto de inimigos considerados — usando só informação pública e **apenas inimigos visíveis que ainda não ativaram na rodada**. `PA_disponivel = PA_Base + bônus de PA pendente` (Sobrecarga **não** reduz PA de tiro); cada arma individual cujo `apCost ≤ PA_disponivel` (arma 1×/turno, ainda disponível); `Alcance_efetivo = min(alcance, 4)` em Neblina Densa; Chebyshev; tiro direto exige mesma LoS do tiro real (ilha bloqueia; fumaça só bloqueia Canhão Longo); Morteiro cobre a união das áreas 3×3 sem LoS; fogo ativo 3×3 e contorno de poças apagadas (sem simular ignição); **sem previsão de movimento/rota, dano ou alvo da IA**; filtro por inimigo/“Todos”; estado vazio “nenhuma ameaça pendente nesta rodada”. Camada acima do terreno e abaixo dos navios; violeta `#C879E8`, hachura = tiro direto, pontilhado = 3×3 do Morteiro, halo âmbar + chama = fogo; legenda recolhível; recua quando a prévia da ação está visível. **Mesa Aberta**: painel compacto com os campos do §I.3 (identificação, Casco/Velame, PA, armas, skills/usos restantes com Reparo “0/1 ou 1/1 nesta arena” e Evasão 0/1 turno, bônus carregados, estados ativos e duração, efeitos globais Posto de Vigia/Vigia do Farol ativo); no Tabuleiro só navio visível pela visão do jogador do turno; na Arena todos; não modal, não bloqueia ação, fecha sem alterar estado. Ambos somente leitura, sem comando/evento de domínio; cada componente (F1/F2/F3) e o pacote podem ser desligados individualmente nas Opções | `ThreatRules`, `ShipStatePanel`, `EngagementRules.preview` |
| D22 | **Reparo de Emergência = 1 uso por arena** (GDD §K, `ADR-0011`) | Custo 5 pts, 2 PA, cura 15 sem exceder o máximo; só em arena; **1 uso por navio por arena**, redefinido ao entrar em nova arena (inclusive nova abertura da mesma arena); não acumula; não recupera por rodadas no tabuleiro, Posto de Vigia ou Farol; afundado não retorna; Mesa Aberta mostra “0/1 ou 1/1 nesta arena” | `SkillRules`, `StatusRules`, `MatchFlow` |

> **Nota F1-P9 (31/12/2026):** D20 e D21 tiveram apenas ajuste de redação aprovado na `ATA_VALIDACAO_D1_D22.md` §2 (regra aprovada, sem impacto na F1); o texto acima já incorpora esses ajustes. D1–D19 e D22 aprovadas como estão; ratificação completa em §9.

## 3. Validação do usuário — CONFIRMADA em 31/12/2026

> **Confirmação do usuário (dono do projeto):** as decisões **P1–P10 e D1–D22 valem como estão** neste documento. O time já conta com os agentes **Programador** e **Programador2** (Java 25) e o **Artista**; não é necessário criar novo agente Programador.

| Item | Situação |
| :--- | :--- |
| P1 — stack/entrega (Java 2D no host NexusMod + libGDX desktop secundário) | Confirmada pelo usuário |
| P4 — Reparo 1 uso/arena · P5 — Farol opcional com `lighthouse.enabled=true` por padrão | Confirmadas pelo usuário |
| P6 — recomendações §§H/K · P8 — rota de arte (2D isométrico pintado; POC F1-P1) | Confirmadas pelo usuário |
| P2, P3, P7, P9, P10 e D1–D22 | Confirmadas pelo usuário (valem como estão; D5 prevalece sobre §5.2/§I.3 conforme §9.3) |
| Agentes Programador e Programador2 (e Artista) | Existentes e ativos no time |


## 4. Nota de implementação F1-S3 — posicionamento inicial no tabuleiro (aprovada pelo Arquiteto)

> Nota técnica de implementação (não altera regras de produto). Registrada a pedido do Arquiteto
> porque o posicionamento inicial dos navios no `BOARD_SETUP` não estava detalhado no GDD/Plano e
> afeta cenários/goldens.

- **Auto-deploy determinístico no `BOARD_SETUP`:** o jogador 0 posiciona seus navios na zona sul do
  tabuleiro 9×9, nas 3 fileiras `y = size-1, size-2, size-3` (`8, 7, 6`); o jogador 1 na zona norte,
  nas 3 fileiras `y = 0, 1, 2`. Dentro de cada zona, as colunas são percorridas "de centro para fora"
  (`[4, 3, 5, 2, 6, 1, 7, 0, 8]`), ocupando o primeiro setor livre e navegável (não ilha), na ordem da
  frota; proa inicial do jogador 0 = N e do jogador 1 = S. O resultado independe da ordem de
  `BUILD_FLEET` (os navios são normalizados na ordem P0 depois P1).
- **Coleta ao encerrar ativação com engajamento:** `DECLARE_ENGAGEMENT` na F1-S3 coleta a missão do
  setor de contato ANTES de declarar (`MissionCollected` → `EngagementDeclared` → `ActivationEnded`),
  remove a missão do tabuleiro e aplica o bônus ao navio (máx. 1 por tipo; novo substitui); a
  declaração encerra a ativação e permanece em `BOARD_TURN` (a transição a `ARENA_DEPLOY`/arena é F1-S4).
- **Constante de spawn:** `MissionRules.MIN_SPAWN_DISTANCE_FROM_SHIPS = 3` (GDD §4.3) permanece
  constante documentada na F1 porque o schema de config v2 não possui o campo; sugerido migrar para
  `game_config.json` na F2-S1.


## 5. Nota de implementação F1-S4 — decisões de arena (aprovada pelo Arquiteto; commit e08362b)

> Nota técnica de implementação do subconjunto F1 da arena (não altera regras de produto além do
> já previsto no GDD §5 / D11 / D16–D18). Registrada porque mudanças de estado/goldens e detalhes
> não explicitados no GDD afetam cenários e a apresentação.

- **Transição real de engajamento:** `DECLARE_ENGAGEMENT` coleta a missão do setor de contato antes
  de declarar e transita `BOARD_TURN → ARENA_DEPLOY`; o `ArenaState` herda as 144 células do
  `sectorBlueprint` do setor de contato; o roster são os navios vivos dos dois lados a ≤2 setores do
  atacante; o atacante (quem declarou) age primeiro e o defensor escolhe a borda e posiciona
  primeiro. Eventos: `(ActivationStarted)` → `MissionCollected?` → `EngagementDeclared` →
  `ArenaStarted` → `ArenaRosterBuilt` → `ActivationEnded`.
- **Modelo:** posição/proa/PA/Brace/Evasão/armas por turno ficam em `ArenaShipState` (referência por
  `shipId`); Casco/Velame/bônus de missão continuam em `ShipState` (fonte única). `MatchState.arena`
  é `null` fora da arena e participa do `StateHash` (null explícito); goldens das F1-S2/F1-S3 foram
  atualizados.
- **Ativação implícita:** não há comando `ACTIVATE_SHIP` no contrato §1.6; a ativação do navio começa
  no primeiro comando dele no turno (`MOVE_SHIP`, `ROTATE_SHIP`, `FIRE_WEAPON`, `USE_SKILL`,
  `END_ACTIVATION`), emitindo `ActivationStarted` uma única vez por ativação/turno.
- **Movimento na arena:** 1 célula adjacente (8 vizinhos) por 1 PA; vários `MOVE_SHIP` por ativação
  enquanto `gasto_movimento + passos ≤ PA_movimento_máx` e `passos ≤ PA restante`; ilha bloqueia;
  não é permitido entrar/atravessar célula ocupada por outro navio vivo (proposta de implementação —
  o GDD §5.2 não detalha; validar com o GD/Arquiteto).
- **Giro:** `ROTATE_SHIP` aceita `delta90 ∈ {+1, -1}`; 90° grátis por ativação antes do primeiro giro
  pago; cada 90° adicional custa 1 PA do total (D4).
- **Armas F1:** somente `canhao_leve` e `morteiro` são disparáveis na F1 (demais armas da config são
  rejeitadas com `ARMA_NAO_SUPORTADA`). Canhão Leve exige alvo navio inimigo vivo na célula, alcance
  e LoS (ilha bloqueia). Morteiro pode mirar célula vazia, sem LoS, com 3×3 recortado pelas bordas,
  e atinge todos os navios vivos na área — inclusive aliados e o próprio atirador se estiver nela
  (GDD §5.3: "todos os navios ali, inclusive aliados").
- **Brace:** ao `END_ACTIVATION`, cada PA não gasto vira 1 carga; não há teto separado além do
  próprio PA do turno (máximo = `PA_turno`); todas as cargas são consumidas no próximo ataque
  recebido, mesmo com dano final 0; expiram no início da próxima ativação do navio.
- **Evasão:** `USE_SKILL` F1 só aceita `manobra_evasao` (demais skills rejeitadas com
  `HABILIDADE_NAO_SUPORTADA`); +3 Defesa (config), 1 PA, 1 uso/turno; fica ativa durante o turno do
  oponente e expira no início do próximo turno do dono. `hiddenWarning` da prévia segue `false` na F1.
- **Fim da arena:** quando um lado fica com 0 navios vivos em arena → `ARENA_HARVEST` + `ArenaEnded`
  (`winner` = lado sobrevivente; `-1`/empate se ambos zerarem no mesmo ataque; `reason` =
  `FROTA_ANULADA`/`AMBOS_ANULADOS`). O retorno ao tabuleiro, persistência, consumo de bônus, remoção
  de afundados, `VictoryChecker` e `Resultado` ficam para a F1-S5 (estado `ARENA_HARVEST` é o gancho).


### Confirmação do Game Designer (F1-S4) — 31/12/2026

O Game Designer confirmou os 6 pontos interpretados na F1-S4 (nenhuma alteração de código necessária):

1. **Movimento:** célula ocupada por navio vivo (aliado ou inimigo) bloqueia entrada e travessia; sem troca de células; afundado/removido não bloqueia.
2. **Morteiro:** pode mirar célula vazia; atinge todos os navios vivos no 3×3 recortado, inclusive aliados e o próprio atirador se estiver na área; ignora LoS, ângulo (FRONTAL ×1,0) e Armadura. **Atenção F2:** NÃO ignora Enseada (×0,75 por alcance Longo) nem Defesa/Brace na regra completa (na F1 não há Enseada).
3. **Brace:** sem teto separado — máximo natural = `PA_turno`; todas as cargas consumidas no próximo ataque recebido, mesmo com dano final 0; expiram no início da próxima ativação.
4. **Evasão:** dura até o início do próximo turno do jogador dono (não da próxima ativação), cobrindo o turno do oponente; 1 uso por turno.
5. **Ativação:** implícita no primeiro comando é aceitável (não há `ACTIVATE_SHIP` no §1.6), com `ActivationStarted` uma única vez; `END_ACTIVATION` como primeiro comando funciona e converte PA em Brace; `END_TURN` exige ativação fechada; encerrar turno com navio não ativado é permitido (perde a ativação e não ganha Brace — a UI deve avisar).
6. **Fim da arena:** um lado com 0 navios em arena → `ARENA_HARVEST` + `ArenaEnded`; ambos 0 no mesmo ataque → `winner=-1`/`reason=AMBOS_ANULADOS`; caso normal → `FROTA_ANULADA` com `winner` sobrevivente. Isso é fim/empate da **arena**; o empate da **partida** só ocorre se as duas frotas globais chegarem a 0 no mesmo evento (F1-S5/`VictoryChecker`).


## 6. Nota de implementação F1-S5 — colheita, retorno e fim de partida (aprovada pelo Arquiteto; commit 3262d88)

> Nota técnica de implementação (não altera o GDD; detalha o comportamento do subconjunto F1 e os
> motivos estáveis usados em estado/eventos/goldens).

- **Colheita automática e limpeza da arena:** na resolução do `FIRE_WEAPON` que zera um lado em
  `ARENA_TURNS`, a fase passa a `ARENA_HARVEST` e a colheita roda deterministicamente na mesma
  resolução: eventos `ArenaEnded → ArenaHarvested → MatchEnded?`; `MatchState.arena` fica `null`
  (ArenaState/ArenaShipState descartados). `ARENA_HARVEST` é transitório no fluxo normal; se um estado
  estiver em `ARENA_HARVEST`, qualquer comando de arena é rejeitado (`FASE_INVALIDA`; `CONFIRM_RESULT`
  com `RESULTADO_NAO_DISPONIVEL`).
- **Retorno ao tabuleiro:** se após a remoção dos afundados as duas frotas globais ainda têm navios,
  volta a `BOARD_TURN` com `activePlayer = arena.attackerPlayer` (o mesmo jogador cujo turno foi
  interrompido pelo engajamento), `activeShipId=null`, `arena=null`; o navio que declarou permanece
  `activatedThisTurn=true` e os demais seguem disponíveis. O turno do defensor não é pulado.
- **Remoção e persistência:** navios com `sunk=true` do roster da arena saem de `ships` e de `fleets`;
  sobreviventes mantêm `hull/sail` atuais no `ShipState` (fonte única), `boardPos` e `bowHeading` do
  tabuleiro. PA/Brace/Evasão/armas por turno vivem em `ArenaShipState` e são resetados ao descartar a
  arena (sem estado residual).
- **Consumo de bônus:** no fim da arena, para cada sobrevivente participante, bônus de missão cujo
  `type` na config é `COMBAT` (na F1, `polvora`) são removidos mesmo que não tenham sido usados;
  bônus de missões `INFO` e de navios que não participaram da arena são preservados. O evento
  `ArenaHarvested` informa `returnedShips`, `removedShips`, `consumedBonuses`, `arenaWinner`,
  `arenaReason` e `round`.
- **Fim de partida (`VictoryChecker`):** `evaluate(state)` retorna `{result, winner, reason}` com
  `result` do ponto de vista de P0 (`VICTORY`/`DEFEAT`/`DRAW`/`NONE`), `winner` 0/1 (`2` empate, `-1`
  em andamento) e motivo estável: `FROTA_INIMIGA_ANULADA` (P1 = 0, P0 > 0), `FROTA_PROPRIA_ANULADA`
  (P0 = 0, P1 > 0) ou `AMBAS_AS_FROTAS_ANULADAS` (0×0 no mesmo evento). Em `FLEET_BUILD`/`BOARD_SETUP`
  retorna `NONE` (frotas ainda não montadas). O fim/empate da arena (0 navios em arena) é distinto do
  empate da partida (frotas globais 0×0).
- **`RESULT`:** estado congelado com `winner` (0/1/2) e `endReason` persistidos; `activePlayer=-1`,
  `activeShipId=null`, `arena=null`. Apenas `CONFIRM_RESULT` é aceito: emite `MatchClosed` (adicionado
  ao enum `EventType`) e avança `eventSeq`, mantendo fase/resultado. Demais comandos são rejeitados
  (`FASE_INVALIDA` ou `RESULTADO_NAO_DISPONIVEL`).
- **`MatchStats` mínimo:** além de `missionsSpawned`, `missionsCollected`, `moves` (agora conta
  `MOVE_SHIP` aceitos no tabuleiro e na arena), `engagements`, passam a existir `arenasPlayed`
  (colheitas), `shipsSunk` (afundados removidos na colheita), `damageDealt` (dano efetivo ao Casco =
  Σ(hpBefore−hpAfter) em `DamageApplied`, ambos os lados; o golpe final é limitado ao Casco restante)
  e `rounds` (maior rodada de tabuleiro alcançada, atualizada na colheita).
- **`END_TURN` de arena com navios não ativados:** permanece permitido (confirmado pelo Arquiteto e GD;
  o cenário `arena_brace` depende disso): o navio não ativado perde a ativação e não ganha Brace; a UI
  deve avisar.
- **Goldens:** `MatchState` ganhou `winner`/`endReason` e `MatchStats` ganhou 4 campos; todos os
  cenários F1-S3/F1-S4 tiveram os hashes atualizados e os novos `slice_full_match` e
  `return_persistence` foram adicionados (determinísticos em 3 execuções).

### 6.1 Observações do Arquiteto (parecer F1-S5 — registradas, sem mudança de código)

- **(a) `VictoryChecker.result` e `MatchEnded.result` são visão P0** (`DEFEAT` quando P1 vence). A UI de
  resultado deve usar `MatchState.winner` (0/1/2) e `MatchState.endReason` para exibir vitória/derrota/
  empate; `result` serve como resumo canônico do ponto de vista de P0.
- **(b) `harvestArena` remove qualquer `ShipState` com `sunk=true` de `ships`/`fleets`**, mesmo fora do
  roster da arena, mas só contabiliza em `removedShips`/`shipsSunk` os afundados do roster. Na F1 não há
  afundamento fora da arena; na F2 guardar/contar por roster.
- **(c) `MatchStats.rounds` só é atualizado na colheita** (com `round` do estado), suficiente para a F1.
- **(d) Javadoc de `ShipState.withMissionBonuses`** unificado/corrigido no commit da F1-S5.


## 7. Nota de implementação F1-P6 — instrumentação de debug (aprovada pelo Arquiteto; commit 30755a1)

> Trilha paralela F1-P6 (Plano v2): log estruturado de eventos + modelo/snapshot de debug no core.
> Sem I/O no core (core puro), sem Swing, sem duplicar/editar os arquivos de apresentação do
> Programador2 (que já trazem `DebugOverlayPanel`, `DebugConsolePanel`, `ReplayLog` e `MatchController`
> na árvore de trabalho).

- **`core.debug.EventLogFormatter`:** formata um `DomainEvent` a partir do `MatchState` corrente e do
  `StateHash` em linha textual (`seq=.. phase=.. round=.. active=J1|J2|- type=.. payload={k=v,...}
  hash=..`) ou JSON de uma linha (`seq`, `type`, `phase`, `round`, `activePlayer`, `stateHash`,
  `payload`). Chaves de payload ordenadas (`TreeMap`, inclusive aninhadas); texto resumido truncado em
  `MAX_VALUE_CHARS=120` com `...`; `stateHash` nulo é calculado por `StateHash.of(state)`.
- **`core.debug.MatchEventLog`:** logger em memória determinístico (sem arquivo/console/relógio) nos
  formatos `TEXT` (padrão) e `JSON`; `record(state, events)` calcula o `StateHash` uma vez por lote e
  devolve as linhas adicionadas; valida a lista inteira antes de adicionar (atômico em erro);
  `lines()`/`text()`/`size()`/`clear()`.
- **`core.debug.DebugSnapshot`:** record imutável somente-leitura obtido por `DebugSnapshot.of(state)`:
  `seed`, `mapId`, `phase`, `round`, `activePlayer`, `activeShipId`, `eventSeq`, `stateHash`, `winner`,
  `endReason`, contagens de frota P0/P1, `MatchStats`, lista ordenada `ships` (dados do `ShipState` +
  `ArenaShipDebug` com posição/proa/PA/PA_move_max/movimento/bônus/Sobrecarga/giro grátis/Evasão/Brace/
  armas por turno/`activatedThisTurn`) e `arena` (blueprint, origem, tamanho, atacante/defensor, borda,
  implantação, jogador ativo, rodada, turnos). `toText()` determinístico em ASCII; auxiliares
  `shipLine`/`arenaShipInline`. Não expõe o `MatchState` original.
- **`core.debug.DebugOverlayModel`:** modelo somente-leitura do overlay (`of(state, selectedShipId)` ou
  `of(state)`) com `snapshot()`, `selectedShipId()`, `selectedShip()` e `text()` (texto do snapshot +
  linha do navio selecionado com Casco/Velame/posição/proa e, na arena, PA/movimento/Brace/Evasão/
  armas). IDs ausentes em branco viram `null`; navio desconhecido resulta em `(nao encontrado)`.
- **Integração:** `DebugOverlayPanel`/`DebugConsolePanel`/`ReplayLog`/`MatchController` do Programador2
  permanecem intactos; o modelo do core pode ser consumido por eles (ou por testes) sem Swing/I/O.
- **Cobertura:** `EventLogFormatterTest` (6), `MatchEventLogTest` (5), `DebugSnapshotTest` (6) = 17
  testes novos no `corsarios-core`; build total verde com 259 testes (após F1-P5).


## 8. Fechamento F1-P5 — conferência D1–D22 × GDD v1.2 §§I/J/K × Guia de Arte v1.2.1 (aprovada pelo Arquiteto; commit 4180bce; status final da F1-S7 em §8.7)

> Trilha paralela F1-P5 (Plano v2): fixtures e cenários de regressão + conferência das decisões.
> Trabalho no working tree, sem commit até parecer do Arquiteto. Não foram tocados
> `corsarios-app`, `corsarios-presentation-java2d`, `README_DEV.md` nem arquivos do Programador2
> nesta etapa.

### 8.1 Fixtures e cenários de regressão entregues/revisados

| Artefato | Conteúdo | Consumo/teste |
| :--- | :--- | :--- |
| `fixtures/damage_vectors.json` (já existia) | 12 vetores do Anexo A.1 (A1-01..A1-12): ângulo, piso, Pólvora, Evasão, Brace múltiplo consumido mesmo com dano 0, Morteiro forçado FRONTAL | `DamageVectorsFixtureTest` + `DamageCalculatorTest`/`WeaponRulesTest` |
| `fixtures/movement_vectors.json` (novo) | Board A3-21/22 (7 vetores), arena PA/movimento A3-23/24 (6, incl. bônus de PA e Sobrecarga pela fórmula D5), rotação D4-01..06 (90° grátis + extras 1 PA), `f2Pending` documentando recife/vento/Velas/fontes Náufrago-Sobrecarga/Tempestade/Neblina | `MovementVectorsFixtureTest` + `BoardMovementRulesTest`/`ArenaMovementRulesTest` |
| `fixtures/fleet_vectors.json` (novo) | 10 vetores de frotas válidas/inválidas (CA-F1-01): 5 Escunas = 100 exato; alternativas 100/16; 101; 0 navios; 6 navios; sem arma; arma além do slot; skill duplicada no mesmo navio; skill além do slot | `FleetVectorsFixtureTest` + `FleetValidatorTest` |
| `fixtures/blueprints/bp_teste_{aberto,corredor,arquipelago}.json` (3 novos) | 3 blueprints 12×12 de teste (open/island, `fogDense=false`): aberto; corredor com parede de ilha x=6 e gap em (6,6); arquipélago com ilhas em bordas/aglomerado | `TestBlueprintsFixtureTest` (4 testes: grid/terreno, LoS livre, bloqueio por ilha/gap, recorte 3×3 do Morteiro nas bordas) |
| `fixtures/scenarios/` (13 cenários) | 12 anteriores + **`arena_mortar_mutual_draw.json`** (novo, CA-F1-08): 1v1, P0 com Morteiro e P1 com Canhão Leve; Morteiro final em (8,8) atinge P1 (8,8) e o próprio P0 (7,7) → 0×0 → `RESULT` winner=2/`AMBAS_AS_FROTAS_ANULADAS`; hash `1126306a3147e94897039b2568da5abc6f0668e6afc164279750e1fa5ed33021` | `ScenarioRunnerTest` (3 execuções por cenário, hash golden, `previewMatchesDeclaration`) |

Build/testes: na F1-P5 o build de referência tinha **259 testes** (core 216, app 5, presentation-java2d 17, testing 12, plugin 5, `JarContentTest` 4 na fase verify). Após a integração da F1-S6 (`d1c3124`) e F1-P7 (`5ca922f`): `./tools/test.sh` (sem `clean`, executado isoladamente) → **283 testes verdes** (core 216, app 20, presentation-java2d 30, testing 12, plugin 5); o build de verificação de referência totaliza **287 testes** somando `JarContentTest` 4/4 na fase `verify`, com o JAR `plugin-corsarios-0.1.0-SNAPSHOT.jar` gerado (≈749 KB). Registro: uma execução concorrente de `clean verify` na mesma árvore causou falha transitória (`NoClassDefFoundError`) em um `./tools/test.sh`; após aguardar o build paralelo, a reexecução isolada passou 100%. Antes da tag, rodar um `./tools/build.sh` (clean verify) final com a árvore estável.

### 8.2 Cobertura dos critérios de aceite CA-F1-01..12 (F1-P5)

| CA | Status na F1-P5 | Evidência em core/testing/fixtures | Lacuna/dependência |
| :--- | :--- | :--- | :--- |
| CA-F1-01 | Coberto (regra/fixture) | `fleet_vectors.json` (F1-01..F1-10) + `FleetVectorsFixtureTest` + `FleetValidatorTest` (100 pts, 101, 0, 6, sem arma, slot de arma/skill, skill duplicada) | Captura da tela de Montagem: Programador2/F1-S6 (código de apresentação no working tree) |
| CA-F1-02 | Coberto | `damage_vectors.json` (A1-01..A1-12) + `DamageVectorsFixtureTest` (piso, Pólvora, Evasão, Brace consumido mesmo com dano 0) + `DamageCalculatorTest` | — |
| CA-F1-03 | Coberto (regra/cenário) | `board_basic`, `missions_powder`, `engagement_contact_mission`; `BoardMovementRulesTest`, `MissionRulesTest`, `VisibilityRulesTest`, `ActionResolverTest`; `movement_vectors.json` board (A3-21/22) | Captura da UI: Programador2/F1-S6 |
| CA-F1-04 | Coberto (regra/cenário) | `engagement_basic`, `arena_deploy`; `EngagementRulesTest`, `ArenaFlowTest`; turno do atacante continua em `slice_full_match`/`return_persistence` (pós-arena) | `PlacementController`/captura: Programador2/F1-S6 |
| CA-F1-05 | Coberto (regra/cenário) | `arena_duel` (LoS/alcance), `arena_mortar_friendly_fire` (3×3 aliados), `arena_mortar_mutual_draw`; `WeaponRulesTest`, `LineOfSightTest`, `RangeRulesTest`; `TestBlueprintsFixtureTest` (LoS ilha + recorte 3×3 bordas); `DamageCalculatorTest`/`WeaponRulesTest` (prévia `computeHit` = fórmula aplicada) | Comparação visual prévia = resultado aplicado (`TargetPreview`/`ArenaPanelTest`): Programador2/F1-S6; captura |
| CA-F1-06 | Coberto (regra/cenário) | `ArenaMovementRulesTest`, `ArenaFlowTest`, `arena_brace`, `arena_evasion`; `movement_vectors.json` A3-23/24 + rotação D4-01..06; sobra → Brace e expiração em `ArenaFlowTest`/`arena_brace` | Captura da UI Arena: Programador2/F1-S6 |
| CA-F1-07 | Coberto | `HarvestFlowTest` + `return_persistence` + `slice_full_match` | — |
| CA-F1-08 | Coberto (regra/cenário) | `VictoryCheckerTest`, `HarvestFlowTest` (vitória/derrota/empate), **`arena_mortar_mutual_draw`** (0×0 no mesmo Morteiro → `RESULT` winner 2/`AMBAS_AS_FROTAS_ANULADAS`) | Três telas de Resultado + "Jogar novamente" (`ResultPanel`/`PresentationFlowTest`): Programador2/F1-S6; capturas finais F1-S7 |
| CA-F1-09 | Coberto | `slice_full_match.json` + `ScenarioRunnerTest` (`RUNS=3`, mesmo hash; 13 cenários verdes determinísticos) | — |
| CA-F1-10 | Parcial (ambiente) | `JarContentTest` verde; JAR do plugin gerado/verificado no build local | Carregar no host NexusMod real, duas partidas hotseat a 60 fps/1920×1080, log sem erros e captura/vídeo **não executáveis neste ambiente** (gate F1-S7); GDX apenas esqueleto compilando (F2) |
| CA-F1-11 | Coberto (core/cenário) | `EngagementRulesTest.preview*` (contadores, contato, blueprint, distância 0/1/2 por candidato, filtro por visão, consulta pura), `engagement_preview_matches` (`previewMatchesDeclaration`, 3 execuções) | `EngagementPreviewOverlay`/captura: Programador2/F1-S6; Neblina Densa/aviso: F2 |
| CA-F1-12 | Depende da apresentação | Estado completo em `MatchState`/`ArenaShipState` (Casco/Velame/proa/armas/Evasão/Brace/Pólvora); testes de `ShipStatePanel`/`BoardPanelTest`/`ArenaPanelTest` estão no código F1-S6 do Programador2 (não editados/auditados nesta tarefa) | Evidência de UI/captura e conferência do painel Mesa Aberta: Programador2/F1-S6; F2 completa depois |

### 8.3 D1–D22 — status na Fase 1 e conferência com GDD v1.2 §§I/J/K e Guia de Arte v1.2.1

Legenda de status: **F1** = implementado/testado no subconjunto da Fase 1; **F1 parcial** = subconjunto F1 implementado, o restante é F2; **Reserva F1** = apenas dado/config reservado na F1, regra em F2; **F2** = fora do escopo da F1 (não implementado, config quando aplicável).

| D | Tema | Status F1 | Implementação/evidência F1 | Conferência GDD v1.2 §I/J/K + Guia v1.2.1 | Pendência |
| :-: | :--- | :--- | :--- | :--- | :--- |
| D1 | Ângulo 8 direções | F1 | `AngleRules`, `AngleRulesTest`, `WeaponRules.computeHit`, `damage_vectors` A1-01..12, `arena_duel`/`arena_evasion` | GDD §5.4 (FRONTAL/LATERAL/POPA; Morteiro 1,0) OK; Guia arcos/ângulo | Nenhuma (F2 Enseada só multiplica dano) |
| D2 | LoS supercover | F1 (ilha) | `LineOfSight`, `LineOfSightTest`, `arena_duel` (LOS_BLOQUEADA), `TestBlueprintsFixtureTest` | GDD §5.7/§5.4 OK (F1 só ilha; fumaça F2) | F2: Cortina de Fumaça bloqueia só Canhão Longo |
| D3 | Alcance Chebyshev | F1 (limite 4 hook) | `RangeRules`, `RangeRulesTest`, `arena_duel`, `TestBlueprintsFixtureTest` (3×3 recortado) | GDD §5.3/§4.2 OK; `fogDense` hook pronto, `fogDense=false` na F1 | F2: Neblina Densa limita armas a 4 |
| D4 | Giro arena | F1 | `ArenaMovementRules.rotate`, `ArenaMovementRulesTest`, `movement_vectors` D4-01..06, `arena_duel`/`arena_brace` | GDD §5.2 OK | Nenhuma |
| D5 | PA e Náufrago | F1 (fórmula); fontes de bônus/overload F2 | `ArenaMovementRules.paTotal/paMoveMax`, `ArenaMovementRulesTest`, `movement_vectors` A3-23/24 (apBonus/overload pela fórmula) | GDD §5.2/§I.3 escrevem `PA_movimento_máximo = mín(PA_turno, ...)`, mas GDD §4.3 (Náufrago) diz que o bônus **não** aumenta o limite de movimento e D5 adota `min(PA_Base, ...)`; na F1 (bônus/overload=0) não há diferença prática | **Confirmar com GD/Produtor (F1-P9/F2-S1)** a redação de §5.2/§I.3 vs §4.3; implementação F1 segue D5 |
| D6 | Movimento tabuleiro (vento/recife) | F1 parcial | `BoardMovementRules.moveBudget/reachableSectors/passable`, `BoardMovementRulesTest`, `board_basic`, `movement_vectors` A3-21/22 | GDD §4.1/§4.2 OK (F1 sem recife/vento/Velas; `f2Pending`) | F2: recife (2 PA + −1 Velame), vento +1, Velas de Corrida |
| D7 | Visão tática e revelações | F1 parcial | `VisibilityRules`, `VisibilityRulesTest`, `board_basic`/`missions_powder`/`engagement_preview_matches` (inimigo só visível ≤3; preview filtra por visão) | GDD §4.2 OK (visão 3; F1 sem `fog`/revelações) | F2: setor fog→1, Posto de Vigia, Vigia do Farol, movimentos revelados |
| D8 | Missões | F1 parcial (Pólvora) | `MissionRules`, `MissionRulesTest`, `missions_powder`, `engagement_contact_mission`, `return_persistence`, `HarvestFlowTest`; spawn 2/máx 3/+1, ≥3 setores, navegável/livre, ≠ Farol (`lighthouseSector`), coleta ao encerrar ativação, novo substitui, combate consumido no fim da próxima arena | GDD §4.3/§J.2 OK (nomes: Pólvora na F1; Posto de Vigia só F2); `MIN_SPAWN_DISTANCE_FROM_SHIPS=3` constante documentada (nota §4) | F2: Náufrago, Blindagem, Posto de Vigia, descarte por Tempestade/expiração; sugerido mover distância mínima para `game_config.json` |
| D9 | Fim de ativação na Tempestade | F2 | Config `storm` presente/validada (`ConfigValidatorTest`) | GDD §4.5 OK | F2: StormRules (10 de dano ignora Armadura/Defesa/Brace; afundado conta derrota) |
| D10 | Tempestade (anéis) | F2 | Config `storm` presente/validada | GDD §4.5 OK | F2: StormRules |
| D11 | Engajamento | F1 (core); UI F1-S6 | `EngagementRules`, `ActionResolver`, `ArenaFlowTest`, `arena_deploy`, `engagement_basic`; defensor escolhe borda, 3 fileiras, alternância, proa 8 direções, atacante age primeiro, turno continua pós-arena | GDD §4.4/§5.1 OK; Guia §7 implantação/combate | `PlacementController`/captura: Programador2/F1-S6 |
| D12 | Retorno da arena | F1 (retorno/persistência); Reparo F2 | `MatchFlow.harvestArena`, `HarvestFlowTest`, `return_persistence`, `slice_full_match`; sobreviventes voltam às posições de origem com Casco/Velame atuais, bônus de combate consumidos, Brace/Evasão/PA resetados, afundados removidos | GDD §5.6/§K OK (retorno implementado; Reparo é F2 e está fora do escopo F1) | F2: StatusRules/SkillRules Reparo 1/arena (D22) |
| D13 | Fogo de piche | F2 | Config `fire` presente/validada; F1 sem Barris de Piche/ignição | GDD §H.3/§5.7 OK | F2: FireRules |
| D14 | Cortina de Fumaça | F2 | Config `smoke` presente/validada; skill fora do escopo F1 | GDD §5.7/§5.5 OK | F2: SmokeRules |
| D15 | Empurrão da Caronada | F2 | `WeaponRules` F1 só aceita `canhao_leve`/`morteiro`; `PushesApplied` existe no enum (reservado) | GDD §5.3 OK | F2: Caronada + empurrão |
| D16 | Alvo do Morteiro | F1 | `WeaponRules.areaTargets/computeHit/directTarget`, `WeaponRulesTest`, `arena_mortar_friendly_fire`, `arena_mortar_mutual_draw`, `TestBlueprintsFixtureTest` (recorte 3×3), `damage_vectors` A1-09..11 | GDD §5.3/§5.4 OK (3×3 inclui aliados/atirador, ignora LoS/ângulo; Pólvora/Evasão/Brace na F1); GD confirmou F2: NÃO ignora Enseada nem Defesa/Brace, Armadura ignorada | F2: Enseada ×0,75, Armadura (ignorada pelo Morteiro) e demais fontes |
| D17 | LoS das armas | F1 parcial | `LineOfSight` F1 (ilha bloqueia diretos; Morteiro ignora), `WeaponRules.requiresLineOfSight`, `LineOfSightTest`, `arena_duel`, `TestBlueprintsFixtureTest` | GDD §5.7 OK | F2: Canhão Longo/Caronada/Tiro de Corrente e fumaça (só Canhão Longo) |
| D18 | Uso por ativação | F1 parcial | `ArenaFlowTest`, `arena_brace`, `arena_evasion`, `ArenaMovementRulesTest`; arma 1×/turno, Evasão 1/turno (1 PA), PA não estoca, sobra vira Brace, expira próxima ativação/reset arena; demais skills rejeitadas `HABILIDADE_NAO_SUPORTADA` | GDD §5.2/§5.5 OK (F1 só Evasão); Guia v1.2.1 §7 F2 cita "Reparo de Emergência: 1 uso por batalha" — ver nota 8.4 | F2: SkillRules completo (Reparo/Sobrecarga/Fumaça/Piche) |
| D19 | Farol do Arquipélago / Vigia do Farol | Reserva F1 | `layout_01`: 1 `lighthouseSector` em (4,4) com `bp_lighthouse` 12×12 open; `game_config.json` seção `lighthouse` completa (`enabled=true`, center 4,4, flags); `MissionRules` exclui setor do Farol do spawn; `BoardState.lighthouseSector`; `LayoutLoaderTest`, `ConfigValidatorTest`, `MissionRulesTest` | GDD §J OK: centro fixo (4,4), não é missão, não recebe spawn, exclui do sorteio, nomes canônicos iguais aos da Guia v1.2.1 §7 (Farol do Arquipélago / Vigia do Farol / Posto de Vigia) | F2: `LighthouseRules`, pipeline de início de rodada, revelação/movimentos, HUD e 5 estados; **F1-P9**: confirmar Farol no MVP com flag habilitada por padrão (P5/§J.8) |
| D20 | Prévia de Engajamento (F3) | F1 (core/cenário); UI F1-S6 | `EngagementRules.preview` com `Candidate(shipId, owner, distance)` por candidato, `participantsByPlayer`, `contactSector`, `blueprintId`, `hiddenWarning=false` (F1; reservado F2), filtro `VisibilityRules`; `EngagementRulesTest`, `engagement_preview_matches` (`previewMatchesDeclaration`) | GDD §I.4/I.6 OK (contadores por lado, distância por candidato, contato, Confirmar/Cancelar; aviso em Neblina Densa reservado); Guia v1.2.1 §7 F3 OK (âmbar `#F2A541`, texto do aviso idêntico, marcadores) | UI `EngagementPreviewOverlay`/captura: Programador2/F1-S6; F2 Neblina Densa + `hiddenWarning` real |
| D21 | Mapa de Ameaça (camada F1) e Mesa Aberta (camada F2) | F1: Mesa Aberta somente subconjunto F1 na apresentação; Mapa de Ameaça F2 (fora do escopo F1) | Core fornece estado completo; `ShipStatePanel`/`BoardPanelTest`/`ArenaPanelTest` na apresentação F1-S6 do Programador2 (working tree, não auditado aqui). **Nenhuma implementação de ThreatRules/Mapa de Ameaça na F1** | GDD §I.2/I.3 OK; Guia v1.2.1 §7: F1 violeta `#C879E8`, hachura/pontilhado/halo+fogo, legenda, desligado por padrão; F2 Mesa Aberta; **obs.: "F1/F2" em D21 é a prioridade das camadas do §I, não Fase 1/Fase 2** | F2: `ThreatRules`, `ThreatMapOverlay`; completar Mesa Aberta (PA, usos, durações, efeitos globais); toggles/opções; captura CA-F1-12 via Programador2/F1-S6/F1-S7; nota editorial Guia 8.4 |
| D22 | Reparo de Emergência 1/arena | F2 | Config `skills.reparo_emergencia` presente/validada (`cost 5`, `apCost 2`, `heal 15`, `usesPerArena 1`, `resetOnNewArena true`); F1 rejeita uso (`HABILIDADE_NAO_SUPORTADA`) | GDD §K/§6/§5.5 OK (1 uso por navio por batalha = arena, redefinido ao entrar em nova arena; custo/PA/cura inalterados); Guia v1.2.1 §7 F2 descreve "1 uso por batalha" (ver 8.4) | F2: SkillRules/StatusRules/AC-K1..K5; **F1-P9/GD-Produtor**: confirmar 1 uso/arena vs por partida (K.5), terminologia batalha=arena e playtest |

### 8.4 Divergências/observações documentais encontradas na conferência (sem mudança de regra)

1. **GDD v1.2 §5.2 e §I.3 × §4.3/D5 (`PA_movimento_máximo`):** §5.2 e §I.3 escrevem
   `PA_movimento_máximo = mín(PA_turno, máx(0, Velame_atual − Sobrecarga))`, enquanto §4.3 (Náufrago)
   afirma que o bônus de PA **não aumenta o limite de movimento** e D5 usa
   `min(PA_Base, máx(0, Velame − Sobrecarga))`. Na F1 (`apBonus=0`, `overload=0`) as duas fórmulas
   coincidem e os testes passam; para a F2, confirmar com o GD/Produtor em F1-P9/F2-S1 qual redação
   prevalece (a implementação F1 segue D5). **Confirmado em §9 (F1-P9):** D5 prevalece; erratum
   registrado para a próxima revisão do GDD §5.2/§I.3 (sem reescrever o GDD agora).
2. **Guia de Arte v1.2.1 §7 F2 (Mesa Aberta):** a linha de conteúdo cita "Reparo de Emergência:
   1 uso por batalha"; o GDD §K/§6/§5.5 e D22 fixam "1 uso por navio por batalha (arena), redefinido
   ao entrar em nova arena" (GDD §K.2: "batalha = arena"). O Guia v1.2.1 já usa os nomes canônicos
   corretos; ajustar apenas o texto para "1 uso por arena" na próxima revisão da Guia/F2 (nota
   editorial ao Diretor de Arte/GD; não altera regra). **Atendido na Guia de Arte v1.2.2:**
   "Reparo de Emergência: 1 uso por arena, redefinido ao entrar em nova arena".
3. **Nomenclatura F1/F2 em D21/D20:** "F1 Mapa de Ameaça / F2 Mesa Aberta / F3 Prévia de Engajamento"
   são as camadas do Pacote Leitura Tática (GDD §I), não as Fases 1/2 do plano. Na Fase 1, só a
   Prévia de Engajamento (F3) e o subconjunto F1 da Mesa Aberta (F2) entram; o Mapa de Ameaça (F1 do
   §I) é F2 e não foi antecipado.
4. **Nomes canônicos:** `game_config.json` (`posto_de_vigia`, `lighthouse.effect=vigia_farol`),
   `layout_01.json` (`lighthouseSector`/`bp_lighthouse`) e textos conferidos contra GDD §J.1 e Guia
   v1.2.1 §§7/13 (Posto de Vigia / Farol do Arquipélago / Vigia do Farol) — sem divergências.

### 8.5 Validação F1-P9 (GD/Produtor — concluída) e F1-P6 (instrumentação)

- **F1-P9 — GD/Produtor (CONCLUÍDA em 31/12/2026; ver §9 e `ATA_VALIDACAO_D1_D22.md`):** D1–D22
  ratificadas/assinadas pelo Produtor (20 aprovadas; D20/D21 apenas com ajuste de redação para a
  matriz §2 antes da F2, sem impacto na F1); D5 prevalece
  (`PA_movimento_máximo = min(PA_Base, máx(0, Velame − Sobrecarga))`), com erratum das redações do
  GDD §5.2/§I.3 para a próxima revisão do GDD; confirmados Reparo de Emergência (1 uso por navio por
  arena, redefinido ao entrar em nova arena; Guia de Arte v1.2.2 corrigiu o texto "1 uso por arena")
  e Farol no MVP como módulo opcional/desligável com `lighthouse.enabled=true` por padrão nos 3
  layouts; `layout_01` (9×9, 10 blueprints 12×12, `lighthouseSector` (4,4)/`bp_lighthouse`), os 3
  blueprints de teste e os nomes canônicos (Posto de Vigia / Farol do Arquipélago / Vigia do Farol)
  validados. Notas remanescentes para a F2 (não bloqueiam a F1): ajustes de redação D20/D21 no §2;
  erratum do GDD; migrar `MIN_SPAWN_DISTANCE_FROM_SHIPS=3` para config na F2-S1; tuning da poça de
  piche; playtest de cura após implementar o Reparo.
- **F1-P6 — instrumentação de debug:** entregue no core (log estruturado `EventLogFormatter` /
  `MatchEventLog`, snapshot/modelo read-only `DebugSnapshot` / `DebugOverlayModel`, 17 testes, commit
  `30755a1`) e **integrada na apresentação F1-S6** (commit `d1c3124`): `DebugOverlayPanel` consome
  `DebugOverlayModel.of(state, selectedId).text()` e `ReplayLog` delega ao `MatchEventLog(Format.JSON)`.
  Coberto por `PresentationLifecycleTest.debugOverlayConsomeDebugOverlayModelDoCore` (5 testes de
  ciclo de vida) e `HeadlessPaintTest`; validação visual da tecla F3 no host real segue junto ao
  smoke CA-F1-10. Sem pendência de regra para o GD.

### 8.6 Status pós-F1-S6/F1-P7 e pendências finais (atualizado na F1-S7)

- **F1-S6 — aprovada pelo Arquiteto e commitada (`d1c312496f4be92fd68b5a95d413570e841a91af`):**
  42 arquivos de `corsarios-app`, `corsarios-presentation-java2d` e `README_DEV.md`. **Ressalva de
  persistência da sessão na navegação do host (observação do Arquiteto) atendida:** `GameSession` é
  a dona do `MatchController`/`HumanInputSource`/`SwitchableRenderPort` da partida em andamento
  (sem Swing), sobrevive ao descarte do painel pelo host; `GameRootPanel` registra-se como `RenderPort`
  ativo (`attachRenderPort`) e remove listener/registro no `dispose()` (`detachRenderPort`, sem
  derrubar painel mais novo); ao ser recriado com a mesma sessão, re-vincula-se ao mesmo
  `MatchController` e retoma tela/fase/seed/hash (inclusive partida em andamento na Arena). A
  **persistência da partida é em memória** enquanto o plugin/carregamento durar; **snapshot em
  disco/save é F2** (ADR-0009). Coberto por `PresentationLifecycleTest` (5 testes: reabertura/
  re-vínculo no Tabuleiro e na Arena, remoção de listener/renderPort, DebugConsole só sai quando a
  fase muda, DebugOverlayPanel consumindo o modelo do core, botão secundário do Menu no modo
  embutido).
- **F1-P7 — integrada à `main` local (`5ca922f`):** pipeline de assets atlas JSON+PNG, âncoras/pivôs,
  validação e `J2dAtlasLoader` (testes `AtlasParserValidatorTest` 12, `AssetIdsTest` 3,
  `J2dAtlasLoaderTest` 8); a apresentação greybox continua desenhando formas geométricas da paleta
  (troca por atlas fica para F2). Sem pendência de merge.
- **F1-P5 — commitada (`4180bce04fec3fe055dd621e327a0ea87755d71d`):** fixtures/cenários/testes em
  `corsarios-testing`; `damage_vectors.json` revisado sem alteração (já completo desde a F1-S2).
- **Evidências de UI/capturas (F1-S6) — fora do repo:** `/home/dsgiroto/Documentos/corsarios_vs_bucaneiros/evidencias/`
  com 12 PNGs headless em 1280×800 e 1920×1080 (`01_menu`, `02_montagem`, `03_tabuleiro_previas`,
  `04_arena_implantacao`, `05_arena_previa_tiro`, `06_resultado`) + `EVIDENCIAS_F1-S6.md`,
  reproduzíveis por `HeadlessPaintTest` com `-Dcorsarios.screenshots.dir`. São evidência de UI/
  regras/desenho Java2D **headless**; **não** substituem o smoke no AppImage real do NexusMod.
- **Ambiente/F1-S7 — CA-F1-10 APROVADO COM RESSALVAS (funcional) — host NexusMod real:** smoke
  concluído pelo Programador2 no AppImage do NexusMod extraído em
  `/tmp/corsarios-host-smoke/squashfs-root`, Xwayland dedicado `:2` (2400×1320, janela 1920×1080),
  `NEXUSMOD_HOME=/tmp/corsarios-host-smoke/data-f1s7d` (temporário, preservou a instalação),
  automação `java.awt.Robot` + `ffmpeg -f x11grab`. Evidências em
  `Documentos/corsarios_vs_bucaneiros/evidencias/`: `HOST_SMOKE_CA-F1-10.md`, **18 PNGs
  `host_*.png`** e `host_log_smoke.txt`. JAR `plugin-corsarios-0.1.0.jar` (749.101 bytes, 446
  entries, `plugin.version=0.1.0`, sha256
  `4a5735e3529f0fe5f511bce9cd25cdd5e828c6214a7672b31e6f06264a516ed5`) instalado, `corsarios.tela`
  registrada em Jogos → Corsários vs Bucaneiros; **Partida 1** hotseat (Fragata+2×Canhão Leve vs
  Escuna+Canhão Leve → arena `bp_lighthouse`, 2 tiros POPA 18 → afundada → Resultado Vitória de
  Jogador 1/`FROTA_INIMIGA_ANULADA`; Revanche abriu Montagem zerada); **Partida 2** (Escuna+Morteiro
  22 pts cada → Morteiro 3×3 com fogo amigo → Empate 0×0/`AMBAS_AS_FROTAS_ANULADAS`; Revanche abriu
  Montagem zerada); navegação Mermar→Sala em rede→volta reabriu no Resultado Empate (persistência
  da sessão em memória); log do host com 32 linhas, sem ERROR/Exception do plugin (único WARN é do
  catálogo de plugins do host, `XmlSupport` ISO-8859-1 vs UTF-8). **Ressalvas formais:** (i) **FPS
  não instrumentado/N-A no greybox Swing** — a apresentação Java2D/Swing é repintura sob demanda
  (sem loop contínuo e sem contador de FPS); a evidência funcional é a sessão ~7 min estável
  (~4% CPU/~300 MB RSS, ações sem travar) e a **meta de 60 fps medida fica como requisito/dívida
  da apresentação F2/libGDX**; (ii) **AppImage extraído** com `APPDIR`/runtime próprio sob
  Xwayland `:2` = **equivalente funcional ao AppImage montado** (mesmo `AppRun`/JARs), com
  `NEXUSMOD_HOME` temporário que preservou a instalação do usuário; (iii) único WARN do log é do
  catálogo do host, não do jogo. `JarContentTest` 4/4 verde + build limpo 287/JAR
  `plugin-corsarios-0.1.0.jar` (749.101 bytes); GDX apenas esqueleto = dívida F2. **Gate F1
  encerrado e Fase 2 liberada com dívidas F2** (GDX jogável/FPS mensurável, snapshot em disco/save,
  Neblina/F3, `LighthouseRules`, Reparo, demais armas/skills/missões e notas editoriais).
- **F1-P9 — GD/Produtor (CONCLUÍDA; ata `ATA_VALIDACAO_D1_D22.md` + §9):** D1–D22 ratificadas;
  D5 prevalece com erratum do GDD §5.2/§I.3; Reparo 1 uso/arena confirmado (Guia v1.2.2 corrigida);
  Farol no MVP com `lighthouse.enabled=true` por padrão confirmado; `layout_01`, 3 blueprints de
  teste e nomes canônicos validados. Restam apenas as notas de redação para a F2 (D20/D21 §2,
  erratum do GDD) — sem pendência de regra para a F1.
- **F1-S7 — fechamento (commit de release e tag `v0.1.0` executados; gate F1 encerrado):** (1) `README_DEV.md`:
  passe editorial autorizado aplicado na árvore de trabalho (títulos/hashes F1-S1..F1-P7, seção
  F1-P5, pendências com F1-P9 concluída/Guia v1.2.2, persistência em memória/CA-F1-10/GDX/snapshot
  em disco F2); (2) versão `0.1.0` aplicada nos 8 poms na árvore de trabalho (JAR esperado
  `plugin-corsarios-0.1.0.jar`; `plugin.properties` via `${project.version}`); (3) build limpo
  (`./tools/build.sh`) executado com árvore estável em 31/12/2026 → BUILD SUCCESS, **287 testes**
  (core 216, app 20, presentation-java2d 30, testing 12, plugin 5, `JarContentTest` 4 na fase
  verify), JAR **`plugin-corsarios-0.1.0.jar`** (749.101 bytes) e `plugin.properties` com
  `plugin.version=0.1.0`; (4) **commit local de release aprovado e executado em 31/12/2026:**
  `66decb9cd676d666a342d8abae585f79ef8bb611` na `main` (`README_DEV.md` + 8 poms, mensagem
  "release: v0.1.0 — Fase 1 vertical slice greybox", sem push); **tag anotada local `v0.1.0`
  criada em 31/12/2026 sobre `66decb9`** (objeto de tag
  `502fd9d868cc432eb54bfd7bd3e9731687fa1ee9`, sem push); (5) CA-F1-10 aprovado com ressalvas
  (`HOST_SMOKE_CA-F1-10.md` + 18 PNGs `host_*.png` + `host_log_smoke.txt`), `RELATORIO_ACEITE_F1.md`
  atualizado e **gate F1 encerrado e Fase 2 liberada com dívidas F2**, com as ressalvas formais
  registradas: (i) FPS não instrumentado/N-A no greybox Swing (repintura sob demanda, sem loop
  contínuo → meta de 60 fps medida como requisito/dívida F2/libGDX); (ii) AppImage extraído com
  `APPDIR`/runtime próprio sob Xwayland `:2` = equivalente funcional ao AppImage montado (mesmo
  `AppRun`/JARs), `NEXUSMOD_HOME` temporário preservou a instalação; (iii) único WARN do host.
- **Incremento pós-F1 — release `v0.1.1` (arte F1 sobre greybox; gate F1 permanece em `v0.1.0`):**
  a pedido direto do usuário, o Arquiteto aprovou com ressalvas a integração das artes do Artista
  (`6e49b9e4fea41936dca14a801477789eaef12da3`, 284 arquivos: 10 classes Java de apresentação +
  `ArtAssetsTest` + `README_DEV.md` + 273 PNGs em `resources/assets/art/`, fallback greybox via
  `-Dcorsarios.art.disabled=true`) para fast-forward na `main` sobre `66decb9` (FF executado, sem
  push). Antes de taguear, foram aplicadas as correções obrigatórias no commit de bump
  `076081a9185a253398d5421d11613847dd6f499b` (topo de `6e49b9e`): `UiStyles.ArtButton` usa a arte
  de latão como moldura e pinta uma face única de latão atrás do rótulo (corrige a legibilidade de
  "Jogar", "Pronto", "Revanche" e "Nova partida com seed", que cruzavam a emenda de duas faixas
  do PNG); `MenuPanel` com subtítulo `v0.1.1`; 8 poms em `0.1.1`; `README_DEV.md` atualizado.
  Build limpo (`./tools/build.sh`) em 31/12/2026 → BUILD SUCCESS, **291 testes** (core 216, app 20,
  presentation-java2d 34, testing 12, plugin 5, `JarContentTest` 4/4), JAR
  **`plugin-corsarios-0.1.1.jar`** (17.676.686 bytes; `plugin.version=0.1.1`). **Tag anotada local
  `v0.1.1` criada em `076081a`** (objeto de tag `6cf5c49517178b0914b5b1ee64795d416faf97c0`, sem
  push), ratificada pelo Arquiteto (árvore idêntica a `9cd3d2d`, mesmo JAR/sha256), mantendo
  `v0.1.0` em `66decb9`; adendo `RELATORIO_ACEITE_v0.1.1.md`. Evidências:
  prévias headless antes/depois em `evidencias/art_integration/v011/{antes,depois}/` (atualizadas em
  `art_integration/01..06`) e 8 PNGs do host `host_art_01..08_*.png`; smoke do Arquiteto
  com o JAR da arte (`/tmp/corsarios-host-art-review/host_menu_art3.png`) abriu o menu com arte sem
  erros; smoke visual do Programador2 aprovado (`HOST_SMOKE_ARTE_F1.md` + `host_art_log.txt`):
  1 partida hotseat completa até o Resultado com artes em todas as telas, log do host 32 linhas sem
  ERROR/Exception do plugin (só WARN do catálogo do host) — JAR testado de `6e49b9e` (17.675.692
  bytes, sha256 `e5e7941c…`); o JAR final `0.1.1` difere só no fix de UI/subtítulo/bump e foi
  **re-testado no host pelo smoke rápido aprovado** (`HOST_SMOKE_V011.md` + `host_v011_log.txt` +
  `host_v011_01_menu.png`/`host_v011_02_montagem.png`/`host_v011_03_resultado.png` 1920×1080: Menu
  v0.1.1 → Montagem → Resultado/`FROTA_INIMIGA_ANULADA`, botões legíveis, log sem ERROR/Exception do
  plugin). **Incremento v0.1.1 encerrado.** **Dívidas F2 registradas:** migração dos PNGs diretos de `ArtAssets` para o pipeline
  atlas/catálogo da F1-P7, sprites 2x/VFX, FPS mensurável/GDX jogável e snapshot em disco/save.
- **F2 (fora do escopo F1, não antecipar):** D6 recife/vento/Velas, D7 neblina/revelações, D8 demais
  missões, D9/D10 Tempestade, D12/D22 Reparo, D13 fogo, D14 fumaça, D15 Caronada/empurrão, D17
  Canhão Longo/Fumaça, D18 skills restantes, D19 LighthouseRules/Vigia do Farol, D20 Neblina na
  prévia, D21 ThreatRules/Mapa de Ameaça e Mesa Aberta completa; GDX jogável; snapshot em disco/save;
  troca do greybox por atlas PNG+JSON.

### 8.7 Status final dos CA-F1-01..12 (F1-S7, pós-F1-S6/F1-P7)

| CA | Status final | Evidência principal |
| :---: | :--- | :--- |
| CA-F1-01 | Verde (regra + UI headless/captura) | `FleetValidatorTest` + `fleet_vectors.json`/`FleetVectorsFixtureTest`; `02_montagem_{1280x800,1920x1080}.png`; `PresentationFlowTest`/`FleetBuilderPanel` |
| CA-F1-02 | Verde | `DamageVectorsFixtureTest` (A1-01..A1-12) + `DamageCalculatorTest`/`WeaponRulesTest` |
| CA-F1-03 | Verde (regra + UI headless/captura) | `board_basic`/`missions_powder`/`engagement_contact_mission`; `BoardPanelTest`; `03_tabuleiro_previas_*.png` |
| CA-F1-04 | Verde (regra + UI headless/captura) | `EngagementRulesTest`/`ArenaFlowTest` + `engagement_basic`/`arena_deploy`; `ArenaPanelTest`; `04_arena_implantacao_*.png`; turno continua em `return_persistence`/`slice_full_match` |
| CA-F1-05 | Verde (regra + UI headless/captura) | `WeaponRulesTest`/`LineOfSightTest`/`RangeRulesTest`/`TestBlueprintsFixtureTest`; `arena_duel`/`arena_mortar_friendly_fire`/`arena_mortar_mutual_draw`; `ArenaPanelTest` (prévia = dano aplicado); `05_arena_previa_tiro_*.png` |
| CA-F1-06 | Verde (regra + UI headless/captura) | `ArenaMovementRulesTest`/`ArenaFlowTest` + `arena_brace`/`arena_evasion` + `movement_vectors.json`; `ArenaPanelTest`; `04_arena_implantacao_*.png`/`05_arena_previa_tiro_*.png` |
| CA-F1-07 | Verde | `HarvestFlowTest` + `return_persistence` + `slice_full_match` |
| CA-F1-08 | Verde (regra + UI headless/captura) | `VictoryCheckerTest`/`HarvestFlowTest` + `arena_mortar_mutual_draw`/`slice_full_match`; `HeadlessPaintTest` (`ResultPanel`) + `PresentationFlowTest` (Revanche limpa e volta à Montagem J1); `06_resultado_*.png` |
| CA-F1-09 | Verde | `ScenarioRunnerTest` (13 cenários × 3 execuções; `slice_full_match` = `e3bd17c6…`) |
| CA-F1-10 | **Verde com ressalvas (funcional)** — aprovado com ressalvas (host NexusMod real, 2 partidas hotseat completas; FPS não instrumentado no greybox Swing; AppImage extraído/Xwayland `:2`) | Evidências `HOST_SMOKE_CA-F1-10.md` + 18 PNGs `host_*.png` + `host_log_smoke.txt` (AppImage extraído `/tmp/corsarios-host-smoke/squashfs-root`, Xwayland `:2`, 1920×1080, `NEXUSMOD_HOME=/tmp/corsarios-host-smoke/data-f1s7d`): JAR `plugin-corsarios-0.1.0.jar` (749.101 bytes, 446 entries, sha256 `4a5735e3529f0fe5f511bce9cd25cdd5e828c6214a7672b31e6f06264a516ed5`) instalado, `corsarios.tela` registrada; Partida 1 vitória J1/`FROTA_INIMIGA_ANULADA`; Partida 2 empate 0×0/`AMBAS_AS_FROTAS_ANULADAS`; Revanche → Montagem zerada; navegação do host preservou o Resultado (persistência em memória); log 32 linhas sem ERROR/Exception do plugin (único WARN é do catálogo do host). **Ressalvas formais:** (i) FPS não instrumentado/N-A no greybox Swing (repintura sob demanda, sem loop contínuo; ~7 min estável, ~4% CPU/~300 MB RSS, ações sem travar = evidência funcional; meta de 60 fps medida = requisito/dívida F2/libGDX); (ii) AppImage extraído com `APPDIR`/runtime próprio sob Xwayland `:2` = equivalente funcional ao AppImage montado (mesmo `AppRun`/JARs), `NEXUSMOD_HOME` temporário preservou a instalação; (iii) único WARN é do catálogo do host (`XmlSupport` ISO-8859-1 vs UTF-8). `JarContentTest` 4/4 + build limpo 287 testes; GDX esqueleto = dívida F2 |
| CA-F1-11 | Verde (regra + UI headless/captura) | `EngagementRulesTest` + `engagement_preview_matches`; `BoardPanelTest.previaDeEngajamentoIgualAosParticipantesReaisECancelarNaoMudaEstado`; `03_tabuleiro_previas_*.png`; Neblina Densa = F2 |
| CA-F1-12 | Verde (UI headless/captura) | `BoardPanelTest.mesaAbertaNaoMostraInimigoOcultoNoTabuleiro` + `ArenaPanelTest` + `ShipStatePanel`; `03_tabuleiro_previas_*.png`; campos completos = F2 |

Build/testes finais (versão `0.1.0`): `./tools/build.sh` limpo → BUILD SUCCESS com **287 testes**
(core 216, app 20, presentation-java2d 30, testing 12, plugin 5, `JarContentTest` 4/4 na fase
verify) e JAR **`plugin-corsarios-0.1.0.jar`** (749.101 bytes; `plugin.version=0.1.0`);
`./tools/test.sh` (sem clean) = 283 testes. F1-P9 concluída (ata + §9 + Guia v1.2.2; D20/D21 com
redação ajustada no §2). **CA-F1-10 APROVADO COM RESSALVAS (funcional):** evidência final do host
NexusMod real em `Documentos/corsarios_vs_bucaneiros/evidencias/` — `HOST_SMOKE_CA-F1-10.md`,
18 PNGs `host_*.png` e `host_log_smoke.txt` (AppImage extraído
`/tmp/corsarios-host-smoke/squashfs-root`, Xwayland `:2`, janela 1920×1080,
`NEXUSMOD_HOME=/tmp/corsarios-host-smoke/data-f1s7d`): JAR `plugin-corsarios-0.1.0.jar` instalado,
`corsarios.tela` registrada, 2 partidas hotseat completas (vitória J1/`FROTA_INIMIGA_ANULADA` e
empate 0×0/`AMBAS_AS_FROTAS_ANULADAS`), Revanche → Montagem zerada, persistência da sessão em
memória na navegação do host, log do plugin sem ERROR/Exception (único WARN é do catálogo do host).
**Ressalvas:** FPS não instrumentado (UI greybox Swing sem contador; meta de 60 fps mensurável fica
como dívida/requisito F2/libGDX) e smoke no AppImage extraído/Xwayland `:2` (equivalente funcional
ao mount AppImage). **Commit local de release `66decb9cd676d666a342d8abae585f79ef8bb611`** na
`main` (`README_DEV.md` + 8 poms `0.1.0`, sem push) e **tag anotada local `v0.1.0` criada em
`66decb9`** (objeto de tag `502fd9d868cc432eb54bfd7bd3e9731687fa1ee9`, sem push) — **gate F1
encerrado**. Incremento pós-F1 **`v0.1.1` (arte F1 sobre greybox)** sobre `66decb9`: integração
`6e49b9e` (284 arquivos/273 PNGs; `ArtAssets` com fallback `-Dcorsarios.art.disabled=true`) +
commit `076081a` (correção de legibilidade dos botões de latão em `UiStyles.ArtButton`, subtítulo
`v0.1.1` no `MenuPanel`, 8 poms `0.1.1`, README) e **tag anotada local `v0.1.1`** criada em
`076081a` (objeto de tag `6cf5c49517178b0914b5b1ee64795d416faf97c0`, sem push), ratificada pelo
Arquiteto (árvore idêntica a `9cd3d2d`, mesmo JAR/sha256); build limpo **291 testes**, JAR
`plugin-corsarios-0.1.1.jar` (17.676.686 bytes, sha256 `0732d2b7…`), `JarContentTest` 4/4;
evidências `evidencias/art_integration/v011/{antes,depois}/`, `01..06` e `host_art_01..08_*.png`;
dívidas F2 de apresentação: pipeline
atlas/catálogo F1-P7 no lugar dos PNGs diretos, sprites 2x/VFX, FPS mensurável/GDX e snapshot em
`disco/save`. Relatório detalhado fora do repo: `RELATORIO_ACEITE_F1.md`.


## 9. Assinatura do Produtor — validação F1-P9 (31/12/2026)

> **Decisão do Produtor/Orquestrador:** APROVADO com pendências de ambiente registradas (ver 9.4).
> Assina a ratificação de D1–D22 e responde aos itens 1–5 da solicitação F1-P9 do Coordenador Técnico.
> Este adendo integra a ata de validação (`ATA_VALIDACAO_D1_D22.md`) e prevalece em caso de divergência de redação.

### 9.1 Farol do Arquipélago no MVP (item 1)
- **Aprovado:** entra no MVP como **módulo opcional/desligável** por `lighthouse.enabled`.
- **Padrão da flag:** `lighthouse.enabled = true` (habilitado por padrão) nos 3 layouts do MVP, com opção de desligar nas Opções/UI; desligado, o setor volta ao terreno normal do layout.
- Regra D19 confirmada: centro fixo (5,5) 1-indexado = (4,4) 0-indexado, não é missão, não recebe spawn, bloqueio por Tempestade, pipeline Tempestade → spawn → encerra Vigia/verifica Farol → revelações → turno.
- Escopo: na F1 fica só como dado/config reservado (`lighthouseSector`/`bp_lighthouse`); `LighthouseRules`, HUD e arte são F2/F3, conforme plano v2.

### 9.2 Reparo de Emergência (item 2)
- **Confirmado:** **1 uso por navio por arena**, redefinido ao entrar em nova arena (D22 / GDD §K / ADR-0011). "Batalha" no texto do GDD §5.5 equivale a arena; não é 1 uso por partida.
- Custo 5 pts, 2 PA, cura 15 sem exceder o máximo; só em arena; não recupera no tabuleiro/Posto de Vigia/Farol; afundado não retorna.
- **Nota editorial (item 8.4.2):** o texto do Guia de Arte §7 que diz "Reparo de Emergência: 1 uso por batalha" deve ser corrigido para "1 uso por arena" — delegado ao Diretor de Arte; não altera regra.

### 9.3 Ratificação de D1–D22 (item 3)
- **Ratificadas D1–D22** conforme a matriz §2 e a conferência §8.3 (status F1/F2 por decisão), com as seguintes decisões de redação:
  - **D5 prevalece sobre a redação de §5.2/§I.3:** `PA_movimento_máximo = min(PA_Base, máx(0, Velame − Sobrecarga))`; bônus de PA (ex.: Náufrago) **não** aumenta o teto de movimento. Redação de §5.2/§I.3 do GDD fica como erratum apontado ao Game Designer para a próxima revisão do GDD; a implementação segue D5 (sem impacto na F1, onde `apBonus=0`/`overload=0`).
  - Nomes canônicos confirmados: missão **Posto de Vigia** (`posto_de_vigia`), marco **Farol do Arquipélago** (`lighthouseSector`), efeito **Vigia do Farol** (`vigia_farol`).
  - `layout_01` (9×9, 10 blueprints 12×12, `lighthouseSector` em (4,4) com `bp_lighthouse`) e os 3 blueprints de teste: **validados** para a F1.
  - As notas técnicas de implementação §4–§7 (auto-deploy, F1-S4, F1-S5, F1-P6) e a confirmação do GD em §5 permanecem **ratificadas**.
  - Demais decisões (P1–P10, §1) seguem vigentes.

### 9.4 Escopo da Fase 1 e pendências de ambiente (item 4)
- **Escopo aprovado:** vertical slice F1 em hotseat local (greybox Java2D/Swing), com o loop completo em `corsarios-core`/`corsarios-testing` (287 testes verdes, 13 cenários determinísticos, `JarContentTest` verde, JAR do plugin gerado) e a apresentação F1-S6 em validação final pelo Programador2; `README_DEV.md` e relatório final a cargo do Arquiteto/Programador2.
- **CA-F1-10 — pendência de ambiente registrada:** carregar o JAR no host NexusMod real, duas partidas hotseat a 60 fps/1920×1080, log limpo e captura/vídeo **não são executáveis neste ambiente**; devem ser executados na máquina de desenvolvimento com o host NexusMod e evidência anexada antes de aprovar o relatório final/tag `v0.1.0`. A evidência local (JarContentTest + JAR + pintura offscreen + 12 PNGs em `evidencias/`) é aceita como provisória.
- **libGDX desktop:** apenas esqueleto compilando = **dívida da Fase 2**; não bloqueia o gate da Fase 1.
- *Nota pós-assinatura (31/12/2026):* a pendência de ambiente acima foi **endereçada e encerrada** — o smoke CA-F1-10 no host NexusMod real foi concluído com **2 partidas hotseat completas** (vitória/derrota e empate 0×0), persistência da sessão em memória e log do plugin sem ERROR/Exception, com evidências em `evidencias/HOST_SMOKE_CA-F1-10.md`, 18 PNGs `host_*.png` e `host_log_smoke.txt` (AppImage extraído em `/tmp/corsarios-host-smoke/squashfs-root`, Xwayland `:2`, janela 1920×1080, `NEXUSMOD_HOME` temporário; ver §8.6/§8.7). **Ressalvas formais:** (i) FPS não instrumentado/N-A no greybox Java2D/Swing (repintura sob demanda, sem loop contínuo; ~7 min estável, ~4% CPU/~300 MB RSS, ações sem travar; meta de 60 fps medida fica como requisito/dívida F2/libGDX); (ii) AppImage extraído com `APPDIR`/runtime próprio sob Xwayland `:2` = equivalente funcional ao AppImage montado (mesmo `AppRun`/JARs), `NEXUSMOD_HOME` temporário preservou a instalação; (iii) único WARN do log é do catálogo do host, não do jogo. Commit de release `66decb9` e **tag anotada `v0.1.0` local criada em `66decb9`** (sem push). **Gate F1 encerrado e Fase 2 liberada com dívidas F2** (GDX jogável/FPS mensurável, snapshot em disco/save etc.). Incremento pós-F1 **`v0.1.1` (arte F1 sobre greybox):** integração `6e49b9e` + correções de UI/bump `076081a` (8 poms `0.1.1`), build limpo 291 testes/JAR `plugin-corsarios-0.1.1.jar` (17.676.686 bytes, sha256 `0732d2b7…`); **tag anotada local `v0.1.1`** criada em `076081a` (objeto `6cf5c49517178b0914b5b1ee64795d416faf97c0`, sem push; ratificada pelo Arquiteto, árvore idêntica a `9cd3d2d`); **smoke rápido do JAR `0.1.1` no host APROVADO pelo Programador2** (`HOST_SMOKE_V011.md`, `host_v011_01_menu.png`, `host_v011_02_montagem.png`, `host_v011_03_resultado.png`, `host_v011_log.txt`; Menu v0.1.1 → Montagem → Resultado/`FROTA_INIMIGA_ANULADA`, botões legíveis, log sem ERROR/Exception do plugin) — **incremento v0.1.1 encerrado**; dívidas F2 de apresentação: migração dos PNGs diretos para o pipeline atlas F1-P7, sprites 2x/VFX, FPS mensurável/GDX.
- **Aprovado o aceite condicional da Fase 1:** o gate fica fechado quando cumprirem-se F1-S6 revalidada/commitada, build completo limpo, capturas de UI pendentes, relatório de aceite final e tag `v0.1.0`; os itens de natureza documental/formal desta F1-P9 (este adendo, ata do GD, correção editorial do Guia) estão atendidos com este registro. **Situação em 31/12/2026: todos os itens cumpridos — F1-S6 `d1c3124`, F1-P7 `5ca922f`, build limpo 287 testes/JAR `plugin-corsarios-0.1.0.jar`, relatório final, commit de release `66decb9`, tag anotada `v0.1.0` e CA-F1-10 aprovado com ressalvas — GATE F1 ENCERRADO; FASE 2 LIBERADA COM DÍVIDAS F2 (GDX jogável/FPS mensurável, snapshot em disco/save etc.).**

### 9.5 Resposta ao Coordenador Técnico (item 5)
- **Status:** aprovado com pendências de ambiente (CA-F1-10 e GDX/F2), sem bloqueio de regra ou de produto.
- As pendências devem entrar no relatório final como itens em aberto com responsável (máquina de dev / Arquiteto / Programador2) e não impedem o avanço do planejamento da Fase 2.

**Assinatura:** Produtor / Orquestrador — 31/12/2026
