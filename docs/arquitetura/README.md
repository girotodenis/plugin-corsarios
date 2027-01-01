# Arquitetura — Corsários vs Bucaneiros (plugin NexusMod · Java + Java2D + libGDX)

> **Status:** documentação de arquitetura para revisão do Produtor e do Game Designer.
> **Data-base dos insumos:** **GDD v1.2** (`GDD_v1.2_Completo.md`, 1.032 linhas — §§I Leitura Tática, J Farol do Arquipélago, K Reparo de Emergência), **Guia de Arte v1.2.1** harmonizado (395 linhas), Plano de Execução Técnica e Ordem de Serviço Fase 1 (o GDD v1.1 permanece como base histórica). Documentos ajustados pontualmente após a publicação do v1.2 em 31/12/2026.
> **Escopo:** definir arquitetura, contratos, skills e documentação de suporte ao desenvolvimento. Nenhum código de produção é entregue por esta frente.

## Decisão central

O jogo é entregue como **plugin JAR do NexusMod** (PF4J, API `com.dsg.nexusmod:nexusmod-api`), com **núcleo de regras determinístico em Java puro** e **duas apresentações** sobre o mesmo núcleo:

1. **Java2D/Swing (primária, embutida no host)** — telas centrais do NexusMod via `ScreenProvider` + `ScreenDefinition`; é o que roda "dentro da janela principal" do host.
2. **libGDX/LWJGL3 (secundária, executável desktop)** — front-end desktop opcional/standalone para 60 fps, VFX e arte final, reutilizando o mesmo núcleo, sem depender do host.

A proposta original do Coordenador Técnico (Godot 4.4+) foi **rejeitada** para esta frente porque conflita com o remit vinculante (Java + Java2D + libGDX + plugin NexusMod). As fases, critérios de aceite e rastreabilidade do plano foram preservados e traduzidos para a stack Java; ver `09_MILESTONES_FASES_RECONCILIADOS.md` e `11_ADRS_DECISOES.md`.

## Índice dos documentos

| # | Documento | Conteúdo |
| :-: | :--- | :--- |
| 00 | [00_VISAO_GERAL_ARQUITETURA.md](00_VISAO_GERAL_ARQUITETURA.md) | Visão C4, estilo arquitetural, princípios, stack, atributos de qualidade |
| 01 | [01_ESTRUTURA_MODULOS_PACOTES.md](01_ESTRUTURA_MODULOS_PACOTES.md) | Módulos Maven, árvore de pacotes, regras de dependência, build |
| 02 | [02_CONTRATO_PLUGIN_NEXUSMOD.md](02_CONTRATO_PLUGIN_NEXUSMOD.md) | Contrato PF4J/NexusMod, extensões, ciclo de vida, permissões, empacotamento |
| 03 | [03_MODELO_DADOS_ESTADOS.md](03_MODELO_DADOS_ESTADOS.md) | `MatchState`, subestados, comandos, eventos, máquina de estados, hash |
| 04 | [04_INTEGRACAO_LIBGDX_JAVA2D.md](04_INTEGRACAO_LIBGDX_JAVA2D.md) | Portas de apresentação, Java2D no Swing do host, libGDX desktop, render backend |
| 05 | [05_CONTRATO_DADOS_CONFIG.md](05_CONTRATO_DADOS_CONFIG.md) | `game_config.json`, layouts/blueprints, validação, versionamento |
| 06 | [06_DETERMINISMO_SEED_REPLAY.md](06_DETERMINISMO_SEED_REPLAY.md) | RNG por stream, seed, `StateHash`, replay, portas de teste/bot/replay |
| 07 | [07_PIPELINE_ASSETS.md](07_PIPELINE_ASSETS.md) | Nomenclatura, atlas+JSON, pivôs, importação, placeholders, áudio |
| 08 | [08_ESTRATEGIA_TESTES.md](08_ESTRATEGIA_TESTES.md) | JUnit 5, vetores normativos, cenários, golden hashes, testes de UI/config |
| 09 | [09_MILESTONES_FASES_RECONCILIADOS.md](09_MILESTONES_FASES_RECONCILIADOS.md) | Fases F1–F4 em Java, tarefas, critérios de aceite herdados do plano |
| 10 | [10_MATRIZ_RASTREABILIDADE.md](10_MATRIZ_RASTREABILIDADE.md) | GDD/Guia de Arte → módulos → testes → fase |
| 11 | [11_ADRS_DECISOES.md](11_ADRS_DECISOES.md) | ADRs e decisões técnicas registradas (inclui D1–D21) |
| 12 | [12_RISCOS_E_PENDENCIAS.md](12_RISCOS_E_PENDENCIAS.md) | Riscos, divergências encontradas e itens para validação do Produtor |
| 13 | [13_GUIA_DEV_E_SKILLS.md](13_GUIA_DEV_E_SKILLS.md) | Guia de contribuição, convenções, skills operacionais para o time |

## Leitura recomendada por papel

- **Produtor / Game Designer:** `README`, `00`, `09`, `10`, `12` (e `11` para decisões que exigem assinatura).
- **Programador:** `00`, `01`, `02`, `03`, `04`, `05`, `06`, `08`, `13`.
- **Artista / integração:** `04`, `07`, `09` (F3), `10`.
- **QA:** `03`, `06`, `08`, `10`, `12`.

## Premissas e limites desta entrega

- O repositório `https://github.com/girotodenis/NexusMod` foi clonado para inspeção local (`/tmp/opencode/NexusMod`, branch `main`, commit `de61039`); a API real do host foi lida para documentar os contratos de `Plugin`, `PluginServices`, `ScreenProvider`, `ScreenDefinition` e anotações de ciclo de vida. O clone é uma cópia de trabalho; o repositório remoto não foi alterado.
- O **GDD v1.2** foi publicado na pasta de insumos (`/home/dsgiroto/Documentos/corsarios_vs_bucaneiros/GDD_v1.2_Completo.md`) e o **Guia de Arte** foi harmonizado à v1.2.1. Onde o Plano (D19–D21) diverge do GDD v1.2 (por exemplo, cálculo do Mapa de Ameaça e ordem do pipeline de início de rodada), **prevalece o GDD v1.2**; os documentos foram ajustados pontualmente (`03`, `05`, `07`, `08`, `09`, `10`, `11`, `12`). A missão passa a se chamar oficialmente **Posto de Vigia** (não mais “Posto de Vigia / Farol”), o marco fixo é **Farol do Arquipélago** e o efeito é **Vigia do Farol**.
- A edição de **2026-12-31** registra a retomada de uma tentativa anterior interrompida; os artefatos de spike em `/tmp/opencode/corsarios-poc` (POMs, `corsarios-core` mínimo, `game_config.json`, `plugin.properties`) foram usados apenas como referência de configuração e **não foram executados/validados como build** nesta entrega. Nenhum código foi adicionado ao repositório do NexusMod ou à pasta de documentos além destes arquivos Markdown.
