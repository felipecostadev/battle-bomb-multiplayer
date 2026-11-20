# Reduzir lag na partida Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Manter a interface JavaFX responsiva ao entrar e jogar uma partida, removendo chamadas RMI síncronas da thread de UI.

**Architecture:** Executar matchmaking, envio de comandos e polling em um `ScheduledExecutorService` dedicado por tela de jogo e um executor de busca reutilizável/por chamada da PlayScreen; publicar snapshots imutáveis/localmente estáveis para renderização. Atualizar controles via `Platform.runLater`; parar workers e ignorar respostas após ocultar/trocar a tela.

**Tech Stack:** Java 21, JavaFX 21, Gradle multi-módulo, JUnit 5 se já disponível ou dependência de teste mínima compatível se necessário.

**Spec:** `docs/superpowers/specs/2026-11-20-reduzir-lag-partida-design.md`

## Global Constraints

- Preservar stack Java 21/JavaFX/Gradle e protocolo/contratos Java RMI existentes.
- Intervalo inicial de polling de 100 ms.
- Fazer atualizações de UI na thread JavaFX.
- Encerrar polling/workers ao ocultar/trocar de tela e ignorar respostas atrasadas.
- Não alterar regras de jogo, autenticação, protocolo RMI ou implementar chat.
- Preservar todas as alterações locais e arquivos não rastreados; não modificar `.claude/`.

## Review Focus

- Falha de rede no polling: manter a tela executável e tentar novamente sem bloquear nem encerrar o loop.
- Troca de tela enquanto chamada RMI está em andamento: descartar resultados atrasados e impedir atualização de UI obsoleta.
- Teclas pressionadas rapidamente: executar comandos em ordem e sem mutar o snapshot renderizado enquanto ele está sendo desenhado.
- Busca duplicada ou retorno tardio de matchmaking: impedir mais de um registro por tentativa e não trocar a tela após cancelamento/retorno ao menu.
- Estado ainda nulo ou partida vazia no primeiro polling: desenhar estado vazio e passar a exibir jogadores quando carregados.

---

## Arquivos e responsabilidades

- `client/src/main/java/edu/ucsal/bbm/screen/GameScreen.java`: manter snapshot local da partida/jogadores; poll e comandos remotos assíncronos; renderizar sem chamadas RMI; lifecycle do executor.
- `client/src/main/java/edu/ucsal/bbm/screen/PlayScreen.java`: executar `registerPlayer` fora da UI thread, controlar tentativa/cancelamento e atualizar label/tela com JavaFX.
- `client/src/test/java/edu/ucsal/bbm/screen/GameScreenTest.java`: testar descarte de estado após parada e que desenho usa snapshot sem serviço remoto, usando seam/injeção pequena para serviços/scheduler se requerida.
- `client/src/test/java/edu/ucsal/bbm/screen/PlayScreenTest.java`: testar submissão assíncrona, atualização de UI via dispatcher e ignorar retorno após cancelar/trocar tela.
- `client/build.gradle.kts`: adicionar apenas dependências de teste necessárias, depois de verificar dependências/transitives existentes.

## Interfaces

- Task 1 deve expor seams package-private de baixo custo para dependências: fornecedor de serviços RMI, executor agendado e executor/dispatcher FX; código público de tela continua com construtores existentes.
- Snapshot local deve conter um `BattleBombGame` e jogadores correspondentes obtidos no mesmo ciclo de polling; não é uma classe serializada nova nem contrato RMI.
- `GameScreen` mantém `ScheduledExecutorService` e estado de encerramento; período fixo de 100 ms. A thread worker executa `getGame(gameId)` e chamadas `getPlayer(UUID)` sequencialmente; publicação do snapshot ocorre via dispatcher FX ou estrutura thread-safe imutável.
- A tarefa de envio de comando recebe o código de tecla e, no worker, faz get, altera cópia do próprio jogador e chama update; chamadas de teclado são enfileiradas no mesmo worker para manter ordem.

### Task 1: Cobrir o fluxo JavaFX assíncrono com testes

**Files:**
- Modify: `client/build.gradle.kts` (dependência JUnit 5 se não houver equivalente)
- Create: `client/src/test/java/edu/ucsal/bbm/screen/GameScreenTest.java`
- Create: `client/src/test/java/edu/ucsal/bbm/screen/PlayScreenTest.java`

- [ ] **Step 1: Verificar configuração atual de testes Gradle e dependências existentes**
  - Ler `gradle/libs.versions.toml` se existir e arquivos de build de módulos; não baixar/instalar dependências antes de inspecionar.
- [ ] **Step 2: Escrever teste que demonstre que o polling e renderização não invocam RMI na thread FX**
  - Nome: `drawUsesOnlyCachedSnapshotWhileRemotePollingIsPending`.
  - Arrange um serviço remoto controlado por latch, executar ciclo de polling em worker e chamar `draw` antes da resposta; afirmar que draw completa antes de liberar latch e que os dados aparecem depois da publicação.
- [ ] **Step 3: Executar teste para confirmar falha esperada**
  - Run: `./gradlew :client:test --tests edu.ucsal.bbm.screen.GameScreenTest.drawUsesOnlyCachedSnapshotWhileRemotePollingIsPending` (Windows: `gradlew.bat ...`).
  - Expected: FAIL por falta do snapshot/worker ou bloqueio de teste, e não falha de compilação de setup.
- [ ] **Step 4: Escrever teste para o lifecycle da tela**
  - Nome: `stoppedScreenDoesNotPublishLatePollingResult`.
  - Assert que, após `hide()`, resposta de RMI já pendente não altera snapshot/UI e scheduler está cancelado/encerrado.
- [ ] **Step 5: Executar teste e confirmar falha pelo comportamento ausente**
  - Run: `./gradlew :client:test --tests edu.ucsal.bbm.screen.GameScreenTest.stoppedScreenDoesNotPublishLatePollingResult`.
- [ ] **Step 6: Escrever teste de busca assíncrona e cancelamento**
  - Nomes: `registerPlayerRunsOffFxThread` e `doesNotOpenGameAfterPlayScreenIsHidden`.
  - Assert `registerPlayer` ocorre no worker; alteração do status e navegação são despachadas no FX; hide/cancelamento impede navegação tardia.
- [ ] **Step 7: Executar teste e confirmar falha esperada**
  - Run: `./gradlew :client:test --tests edu.ucsal.bbm.screen.PlayScreenTest`.

### Task 2: Separar operações remotas e snapshot em GameScreen

**Files:**
- Modify: `client/src/main/java/edu/ucsal/bbm/screen/GameScreen.java`
- Test: `client/src/test/java/edu/ucsal/bbm/screen/GameScreenTest.java`

- [ ] **Step 1: Adicionar os seams mínimos necessários para testar**
  - Assinatura: construtor existente `GameScreen(ScreenService, UUID, UUID)` permanece e delega a um construtor package-private com `Supplier<BattleBombServerService>`, `Supplier<BattleBombPlayerService>`, `ScheduledExecutorService` e `Consumer<Runnable>` como dispatcher de FX.
  - Produzir seam substituível nos testes; não alterar interface pública de navegação.
- [ ] **Step 2: Executar testes lifecycle e render para confirmar que falham na implementação incompleta**
- [ ] **Step 3: Implementar `pollGameState()` em worker com período de 100 ms**
  - Buscar `BattleBombGame`; se null, publicar snapshot vazio. Iterar IDs e obter jogadores; ignorar IDs ausentes. Construir cópia local do conjunto de jogadores para que renderização não veja coleções parcialmente alteradas.
  - Capturar falhas remotas sem encerrar scheduler; manter snapshot anterior e permitir próxima tentativa. Publicar estado somente se a tela não foi ocultada.
- [ ] **Step 4: Alterar `draw(GraphicsContext)` para renderizar apenas o último snapshot**
  - Remover todas as chamadas a `BattleBombServices`, `getGame` e `getPlayer` de `draw`.
  - Manter desenho existente para campos/nome/vida/time. Desenhar tela sem jogadores antes do primeiro snapshot.
- [ ] **Step 5: Implementar comandos assíncronos no mesmo executor serial**
  - `handleKeyPressed(KeyCode)` enfileira as chamadas getPlayer/updatePlayer e mudanças de posição existentes; preservar mapeamento e deltas das teclas. Não fazer RMI no callback FX.
- [ ] **Step 6: Executar testes GameScreen e verificar que passam**
- [ ] **Step 7: Executar regressão de render e confirmar polling resiliente**
  - Incluir teste `pollRetriesAfterRemoteException` que faz a primeira chamada lançar `RemoteException`, segunda responder; afirmar que o scheduler continua e o snapshot posterior é publicado.

### Task 3: Implementar encerramento correto do polling

**Files:**
- Modify: `client/src/main/java/edu/ucsal/bbm/screen/GameScreen.java`
- Test: `client/src/test/java/edu/ucsal/bbm/screen/GameScreenTest.java`

- [ ] **Step 1: Adicionar teste de ocultar/trocar tela durante uma consulta pendente**
  - Confirmar que nenhuma publicação tardia ocorre e o loop seguinte não inicia após `hide()`.
- [ ] **Step 2: Executar teste para confirmar falha antes da implementação**
- [ ] **Step 3: Implementar `hide()` idempotente**
  - Parar `AnimationTimer`, marcar a tela inativa antes de cancelar tarefas, cancelar `ScheduledFuture`, e chamar `shutdownNow()` no scheduler. Guardar referência/capturar estado de atividade para descartar o resultado em voo.
- [ ] **Step 4: Executar testes lifecycle e garantir ausência de worker sobrevivente**
- [ ] **Step 5: Executar testes `:client:test`**

### Task 4: Tornar matchmaking assíncrono

**Files:**
- Modify: `client/src/main/java/edu/ucsal/bbm/screen/PlayScreen.java`
- Test: `client/src/test/java/edu/ucsal/bbm/screen/PlayScreenTest.java`

- [ ] **Step 1: Confirmar testes de submissão, prevenção de duplicidade e retorno tardio em RED**
  - Incluir `ignoresRepeatedSearchWhileRequestInFlight` e `doesNotNavigateAfterHide`.
- [ ] **Step 2: Adicionar worker de busca e estado da requisição**
  - Preservar construtor público. Executar `registerPlayer(name)` em executor de background; serializar submissões para uma única tentativa em voo.
- [ ] **Step 3: Despachar sucesso/erro para thread FX**
  - No sucesso, limpar status e chamar `screenService.showGame` apenas se a tela ainda está ativa e solicitação ainda corresponde à tentativa atual. Em erro, registrar e exibir mensagem existente na UI. Nunca acessar controles JavaFX pelo worker.
- [ ] **Step 4: Implementar `hide()` que invalida a solicitação e encerra worker**
  - Resposta tardia após voltar ao menu não deve navegar nem atualizar a tela escondida.
- [ ] **Step 5: Executar PlayScreenTest e verificar comportamento em GREEN**

### Task 5: Validar projeto e revisar mudanças

**Files:**
- Revisar todos os arquivos alterados em tarefas anteriores.

- [ ] **Step 1: Executar testes de módulo e build completo**
  - Run: `gradlew.bat :client:test`.
  - Run: `gradlew.bat build`.
  - Expected: ambos `BUILD SUCCESSFUL`; caso dependências externas impeçam execução, relatar exatamente o bloqueio, sem mascarar.
- [ ] **Step 2: Verificar chamadas RMI restantes em callbacks JavaFX**
  - Conferir que `draw`, handler de tecla e ação de busca não chamam diretamente stubs/serviços remotos.
- [ ] **Step 3: Verificar diff e estado local**
  - `git diff --check`, `git status --short`; manter `.claude/` intacto e não adicioná-lo ao staging.
- [ ] **Step 4: Revisar o código contra os critérios de aceite da spec**
  - Confirmar 100 ms, re-tentativa após falha, descarte de resposta tardia e thread FX para UI.
