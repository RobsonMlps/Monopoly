# Arquitetura

## Camadas e responsabilidades

- **Domínio (`domain`)**: concentra entidades, regras e eventos do jogo. Não
  depende de console, interface gráfica ou entrada e saída.
- **Aplicação (`application`)**: coordena os casos de uso e oferece a fachada
  `JogoFacade` para as interfaces.
- **Interface (`ui`)**: contém a demonstração de console e depende da camada de
  aplicação, não dos detalhes internos do domínio.
- **Testes (`src/test`)**: validam as regras do domínio e os fluxos de
  aplicação usando JUnit 5.

## Padrões GoF planejados

- **Factory Method**: `CasaFactory` centraliza a criação das diferentes casas
  do tabuleiro.
- **Builder**: `TabuleiroBuilder` monta o tabuleiro em etapas e mantém sua
  configuração fora da lógica de jogo.
- **Strategy**: `CalculoAluguelStrategy` permite variar o cálculo do aluguel,
  por exemplo, fixo ou baseado no resultado dos dados.
- **State**: `EstadoJogador` representa comportamentos distintos para estados
  ativo, preso e falido, evitando condicionais espalhadas pelo jogador.
- **Command**: `CartaCommand` encapsula o efeito de cada carta de Sorte/Revés;
  o baralho pode executar os comandos sem conhecer suas regras concretas.
- **Observer**: `JogoObserver` recebe eventos do jogo; observadores podem
  manter histórico ou atualizar outras interfaces sem acoplar essas ações ao
  domínio.
- **Facade**: `JogoFacade` oferece à interface uma entrada única para controlar
  a partida e os turnos.

## Diagrama

```mermaid
flowchart TD
    UI[ui: Main] --> APP[application: JogoFacade]
    APP --> MODEL[domain: model]
    APP --> BOARD[domain: board]
    APP --> SERVICE[domain: service]
    MODEL --> STATE[domain: state]
    BOARD --> STRATEGY[domain: strategy]
    BOARD --> FACTORY[domain: factory]
    APP --> EVENTS[domain: event]
    EVENTS --> OBSERVER[LogPartidaObserver]
    BOARD --> COMMAND[domain: command]
    TESTS[JUnit 5] -. valida .-> MODEL
    TESTS -. valida .-> BOARD
    TESTS -. valida .-> APP
```

O diagrama representa as dependências pretendidas. As classes concretas e as
regras ainda serão desenvolvidas.