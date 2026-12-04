# Design: reduzir lag na partida

- **Intenção:** eliminar congelamentos da interface JavaFX quando jogadores entram e jogam, movendo chamadas RMI bloqueantes para tarefas assíncronas.
- **Abordagem escolhida:** preservar Java RMI e o protocolo atual. A busca/registro de partida e as atualizações remotas de comandos ocorrem fora da thread JavaFX. Um worker atualiza um snapshot local de partida/jogadores em intervalo configurável inicialmente em 100 ms; o `AnimationTimer` apenas renderiza o snapshot. Retornos para a UI são aplicados na thread JavaFX. Ao ocultar/trocar a tela, parar o polling e descartar respostas atrasadas.
- **Alternativas consideradas:** callbacks RMI (mais alterações e gestão de callbacks/conexões); manter chamadas por quadro (não elimina o bloqueio).
- **Objetivos:** manter UI responsiva no pareamento, desenho e comandos; reduzir chamadas de leitura de vários serviços por quadro; tratar falhas sem matar a UI.
- **Fora de escopo:** alteração do protocolo/serviços remotos, regras de jogo, autenticação, implementação do chat, otimização visual e corrigir concorrência de pareamento no servidor.
- **Restrições:** preservar stack Java 21/JavaFX/Gradle, alterações locais e arquivos não rastreados. Nenhum teste automatizado existente foi encontrado; adicionar testes para a lógica testável e validar build do projeto.
- **Critérios de aceite:** nenhuma chamada RMI de rede na thread FX para os fluxos abrangidos; rendering baseado apenas em snapshot local; workers encerrados ao sair da tela; busca e erro apresentados na UI via thread FX; Gradle compila módulos afetados.
