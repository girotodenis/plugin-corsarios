# 02 — Contrato do Plugin com o NexusMod

> Baseado na inspeção do repositório `https://github.com/girotodenis/NexusMod` (clone local em `/tmp/opencode/NexusMod`, branch `main`, commit `de6103979d395d578dbdb21f184fa1742ad1c794`), na API `nexusmod-api` e nas skills oficiais do host (`docs/skills/criar-plugin`, `tela-central`, `swing-jogo`). O repositório remoto não foi alterado.

## 1. Identidade e descritor

Arquivo `src/main/resources/plugin.properties` (com filtering de `${project.version}`):

```properties
plugin.id=corsarios
plugin.name=Corsários vs Bucaneiros
plugin.version=${project.version}
plugin.provider=Estúdio DSG
plugin.description=Estratégia tática naval em turnos (Java2D + libGDX)
plugin.class=com.dsg.corsarios.plugin.CorsariosPlugin
plugin.homepage=https://github.com/girotodenis/NexusMod
plugin.minAppVersion=0.0.1
```

Regras do host/PF4J:

- `plugin.id` único, apenas `[a-z0-9._-]`; prefixa todos os ids de tela (`corsarios.*`).
- `plugin.version` SemVer igual à tag (`v0.1.0` → `0.1.0`).
- `plugin.class` estende `org.pf4j.Plugin` com construtor `(PluginWrapper)`.
- `plugin.minAppVersion` bloqueia bases antigas.
- `plugin.dependencies` só se necessário (não há dependência de outros plugins nesta frente).

## 2. Classe principal e recursos nativos

```java
package com.dsg.corsarios.plugin;

import org.pf4j.Plugin;
import org.pf4j.PluginWrapper;

public class CorsariosPlugin extends Plugin {
    public CorsariosPlugin(PluginWrapper wrapper) { super(wrapper); }

    @Override public void start() {
        // inicialização leve e opcional; nada de bloquear/abrir janela
    }

    @Override public void stop() {
        // chamar PluginRuntime.shutdown(): liberar sessão, timers, áudio e (se usado) libGDX
    }
}
```

Regras:

- O construtor `(PluginWrapper)` é obrigatório.
- Funcionalidades entram nas classes `@Extension` (não na classe `Plugin`).
- `start()` deve ser rápido; carregar config/layout **sob demanda** na abertura da tela ou em `PluginRuntime` com try/catch e mensagem clara.
- `stop()` (desativação/remoção/atualização/hot unload) deve liberar tudo: `javax.swing.Timer`, executors, streams de áudio, `BufferedImage` cacheadas e eventuais recursos GL. O host pode recarregar o plugin em outro classloader; **estado em memória não sobrevive a unload** — persistir em disco se quiser retomada (ver §6).
- Recursos nativos libGDX (para o desktop opcional): carregar apenas quando o front-end GDX for usado; no plugin embutido, a apresentação Java2D não depende de GL/Nativo (mitiga falha de driver/OpenGL em PCs do usuário). Se o desktop GDX for empacotado no mesmo JAR do plugin, os nativos ficam em `libgdx64.so`/`gdx64.dll` na raiz (ver `01`), mas só são tocados no launcher GDX.

## 3. Ponto de extensão: tela central

O NexusMod injeta `PluginServices` em extensões via `@Inject` e descobre extensões pelo `META-INF/extensions.idx` gerado pelo `ExtensionAnnotationProcessor`.

```java
@Extension
public class CorsariosScreenProvider implements ScreenProvider {
    @Inject private PluginServices services;

    @Override public List<ScreenDefinition> screens() {
        return List.of(ScreenDefinition.builder()
            .id("corsarios.tela")
            .title("Corsários vs Bucaneiros")
            .group("Jogos")
            .order(10)
            .iconDescription("FileChooser.detailsViewIcon")
            .factory(() -> new CorsariosScreenController(HostAdapter.of(services)))
            .build());
    }
}
```

Comportamento confirmado no host:

- `ScreenDefinition.factory` devolve um objeto; o host aceita `ControllerContent<JPanel>` (extrai `getPanel()`) e cuida da inserção na área central. O controller deve implementar `ControllerContent<JPanel>` e retornar um `JPanel` (Raiz do jogo).
- **Criação sob demanda** na primeira abertura e **descarte** ao navegar para outra tela: reabrir cria nova instância. Consequência arquitetural: o estado da partida **não pode viver só no controller/painel**. `PluginRuntime` (sesão viva do plugin) mantém a `GameSession` e o `CorsariosScreenController` apenas se vincula a ela; ao navegar para fora, a sessão é opcionalmente salva em snapshot. Hot deploy/unload perde a memória → retomada depende de snapshot persistido.
- Hooks de ciclo de vida do controller: `@OnInit`, `@OnChange` (toda exibição), `@OnHide` (parar timers/workers), `@OnDispose` (liberação definitiva), com parâmetro opcional `UiHost` ou sem parâmetros.
- O controller é uma tela única ("Corsários vs Bucaneiros") com estados internos (Menu, Montagem, Tabuleiro, Arena, Resultado, Opções) por `CardLayout`/troca de painel, em vez de cinco telas separadas no menu do host. Isso preserva a máquina de estados e evita perda de contexto; telas auxiliares (Opções) podem ser painéis/overlays internos. Alternativa (registrar 5 `ScreenDefinition`s) foi descartada (ADR-0008).

## 4. Capacidades e serviços do host (`PluginServices`)

Interface real (todos os getters não-nulos; host injeta implementações neutras se ausente):

| Método | Uso nesta frente | Restrições |
| :--- | :--- | :--- |
| `pluginSettings()` → `PluginSettingsRepository` | Persistir preferências do jogo (escala UI, efeitos reduzidos, overlay de ameaça, volume) e, opcionalmente, snapshot de partida/log. | Isolado por plugin; não usar para segredos; formato JSON simples. |
| `appSettings()` / `settings()` | Ler contribuições globais se necessário; evitar acoplamento. | Não alterar configurações globais do usuário sem ação explícita. |
| `unitOfWork()` | Não usado no MVP (sem banco). | O jogo mantém estado próprio em memória/snapshot; se no futuro houver ranking/estatísticas, acessar via `UnitOfWork`. |
| `environment()` → `HostEnvironment` | Resolver diretório de dados/logs do plugin para logs de partida/CSV. | Usar apenas caminhos fornecidos pelo host; nunca escrever fora. |
| `events()` → `EventBus` | Opcional: publicar eventos de aplicação (ex.: partida iniciada) se o host consumir. | O barramento do host não substitui os eventos de domínio do jogo. |
| `updates()` | Deixar o host gerenciar atualização; não implementar auto-update paralelo. | Serviço pode ser `DisabledPluginUpdateService`. |
| `scope()` → `PluginScope` | Escopo de vida do plugin; armazenar executores/sessão e liberar em `stop()`. | Sessão isolada por carregamento. |
| `telemetry()` → `TelemetryPort` | Opcional: contadores/duração de partida (sem dados pessoais) se o host tiver hub configurado. | Porta no-op por padrão; não bloquear o jogo. |
| `install()` | Não usado pelo jogo. | — |

### Fronteira de pacotes (decisão pós-F1-S1)

- O controller fica em `com.dsg.corsarios.java2d.CorsariosScreenController` (PLANO v2 §1.3), no módulo `corsarios-presentation-java2d`, que declara `nexusmod-api` como `provided` apenas para `ControllerContent<JPanel>`/`UiHost`/anotações de ciclo de vida. `corsarios-core` e `corsarios-app` continuam sem import do host.
- `ConfigLoader`/`LayoutLoader`/`ConfigValidator` ficam em `corsarios-core/config` (PLANO v2 §1.3/§1.7); a leitura de recursos versionados via classpath/`InputStream` é exceção de fronteira de configuração, sem acesso a arquivos do sistema/rede.

### Permissões e limites

- Não há acesso direto a `java.sql.Session` pelo host; o plugin não abre conexão de banco.
- O plugin roda no mesmo JVM do host (PF4J, classloader isolado por plugin). Cuidados:
  - não chamar APIs do host fora da thread/contrato permitidos (extensões e UI na EDT);
  - não sobrescrever classes ou recursos do host (relocar dependências conflitantes como Gson no shade);
  - usar `slf4j` fornecido pelo host;
  - não bloquear a EDT (cálculos do Mapa de Ameaça/bot fora da EDT);
  - não abrir janelas top-level no modo embutido (tudo dentro do `JPanel` da tela central).
- **Rede:** não há rede no MVP. Online 1v1 é pós-MVP; socket/porta devem seguir a skill `rede-socket` do host e autorização explícita.
- **Segurança:** config e mapas são recursos internos do JAR (não requisição de usuário); carregar do classpath, não de diretório gravável. Save/snapshot do usuário deve ser desserializado com validação de schema e limites (não confiar em campos).

## 5. Empacotamento e instalação

- Saída: `corsarios-plugin/target/plugin-corsarios-<versão>.jar` (shade completo; `nexusmod-api`, PF4J, SLF4J e FlatLaf `provided`).
- Instalação: copiar para `<NexusMod>/dist/target/NexusMod-app/plugins/` (hot deploy em até ~2 s) ou Configurações → Plugins → instalar por upload.
- Verificação mínima de entrega:
  1. plugin aparece carregado/ativo em Configurações → Plugins;
  2. item "Corsários vs Bucaneiros" no grupo "Jogos" abre a tela central;
  3. navegar para outra tela e voltar mantém/comporta-se conforme a política de sessão;
  4. não há exceções no log `logs/`;
  5. desativar/remover o plugin libera timers/threads (sem `Timer` órfão).

## 6. Sessão, ciclo de vida e retomada

```
Host inicia plugin
  └─ @Extension screens() registrado
Abrir tela
  └─ factory() -> controller(PluginRuntime.session)
       @OnInit: carrega config+layouts (valida), inicia render, Timer 30fps
       @OnChange: retoma exibição
       @OnHide: para Timer/render; session permanece em PluginRuntime (memória)
       @OnDispose: desvincula painel; session permanece se o plugin ativo
Navegar p/ outra tela: controller descartado; PluginRuntime guarda session
Voltar à tela: novo controller re-vincula à session
Plugin.stop()/unload: PluginRuntime.shutdown() (e opcionalmente salva snapshot)
Reabrir plugin: snapshot carregado se existir e config/versão compatíveis
```

- O snapshot de partida em andamento é **desejável na F2** (não obrigatório na F1). Deve incluir `MatchState` serializado + `seed` + `mapId` + `configVersion` + `schemaVersion`; carregamento valida hashes/versões e cai para menu com aviso se incompatível.
- **Logs de partida/estatísticas (F2):** `ReplayLog` + CSV em diretório do plugin via `environment()`; escrita em background e flush no fim da partida.

## 7. Extensões opcionais do host (fora do caminho crítico)

| Extensão | Quando adotar | Observação |
| :--- | :--- | :--- |
| `SettingsContributor` | Se o Produtor quiser opções do jogo dentro de Configurações do host, além do painel interno. | Duplicar fonte de verdade de settings é risco; usar `SettingsService` ou manter só no jogo. Recomendação: manter Opções internas + `pluginSettings()`. |
| `TelemetryExporterProvider` | Se houver hub de telemetria e o Produtor pedir métricas (duração de partida, arenas, vencedor). | Sem dados pessoais; opcional. |
| `HeaderContributionProvider` / `FooterActionProvider` / `SidePanelProvider` | Não necessário. | Evitar poluir chrome do host. |
| `ThemeContributor` | Só se quiser registrar tema; o jogo usa tema próprio dentro do painel. | Opcional. |

## 8. Teste de contrato (checklist de integração)

- [ ] `plugin.properties` presente no JAR final com versão substituída.
- [ ] `META-INF/extensions.idx` contém `CorsariosScreenProvider`.
- [ ] `@Inject PluginServices` preenchido (nunca `null`); `HostAdapter` não referencia métodos inexistentes.
- [ ] `corsarios.tela` aparece no menu lateral e abre sem travar a EDT.
- [ ] `factory()` pode ser chamado múltiplas vezes (reabertura) sem erro.
- [ ] `@OnDispose`/`stop()` param o `Timer` e liberam áudio/nativos.
- [ ] Nenhuma classe do host foi sombreada no JAR do plugin (`com.dsg.nexusmod` ausente).
- [ ] JAR do plugin não contém classes de `org.pf4j` nem `org.slf4j` (provided).
- [ ] Execução em host recém-iniciado e após navegação entre telas.

## 9. Divergências/limitações do contrato observadas

- O host **não oferece** um ponto de extensão de "canvas GL/libGDX embutido"; a tela central é Swing/FlatLaf. Por isso a apresentação embutida é Java2D e o libGDX é o front-end desktop (ADR-0004).
- O host descarta o controller ao trocar de tela; sem `PluginRuntime`, sair da tela perderia a partida. Mitigação descrita em §6.
- Não foi encontrado contrato de persistência binária de estado de jogo no host; usar `pluginSettings()`/diretório do ambiente com JSON próprio.
