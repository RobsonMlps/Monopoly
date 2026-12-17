# Arquitetura e Padrões de Projeto — Monopoly GoF

## Visão Geral Arquitetural

O projeto adota uma separação estrita em três camadas para garantir baixo acoplamento, alta coesão e facilidade de teste:

- **`br.edu.monopoly.domain`**: núcleo puro das regras de negócio (entidades, tabuleiro, propriedades, serviços, eventos, exceções e padrões GoF). Não possui nenhuma dependência de `Scanner`, `System.out` ou frameworks de interface.
- **`br.edu.monopoly.application`**: camada de coordenação que expõe uma API simplificada (`JogoFacade`) e mantém o histórico estatístico em memória (`LogPartidaObserver`).
- **`br.edu.monopoly.ui`**: camada de apresentação (`Main`), responsável apenas por consumir `JogoFacade` e `LogPartidaObserver` para exibir a simulação no console.

O fluxo de dependências é unidirecional: **`ui` → `application` → `domain`**.

---

## Padrões de Projeto GoF Aplicados

### 1. Builder *(Criacional)*
- **Problema enfrentado no domínio:** Montar um tabuleiro circular de 18 casas (ou de qualquer tamanho) passando listas extensas de objetos diretamente ao construtor de `Tabuleiro` produz código verboso, difícil de ler e propenso a erros de ordenação (como esquecer a casa inicial no índice `0`).
- **Solução aplicada:** A classe `TabuleiroBuilder` (`domain/factory`) encapsula a montagem incremental com interface fluente (`comCasaInicio`, `adicionarTerreno`, `adicionarEstabelecimentoComercial`, `adicionarEmpresa`, `adicionarCasaImposto`, `adicionarCasaDescanso`, `adicionarCasaPrisao`, `adicionarCasaVaParaPrisao`, `adicionarCasaSorteReves` e `construir`). A classe `ConfiguracaoTabuleiroPadrao` usa o builder para compor o tabuleiro oficial de 18 casas.
- **Benefício de extensibilidade/manutenção:** Permite alterar o tamanho do tabuleiro, reordenar casas ou criar modos de jogo alternativos (como um tabuleiro compacto para testes) sem modificar `Tabuleiro` nem as regras de movimentação modular.

### 2. Factory Method *(Criacional)*
- **Problema enfrentado no domínio:** Espalhar instruções `new CasaInicio(...)`, `new Terreno(...)`, `new CasaImposto(...)` ou `new CasaSorteReves(...)` pelo código cliente acopla quem monta o tabuleiro às implementações concretas de cada tipo de casa.
- **Solução aplicada:** A classe `CasaFactory` (`domain/factory`) centraliza a instanciação por meio do método `criarCasa(TipoCasa, String, double)` e dos métodos de criação especializados (`criarCasaInicio`, `criarCasaNeutra`, `criarTerreno`, `criarEstabelecimentoComercial`, `criarEmpresa`, `criarCasaImposto`, `criarCasaDescanso`, `criarCasaPrisao`, `criarCasaVaParaPrisao` e `criarCasaSorteReves`), sendo utilizada diretamente pelo `TabuleiroBuilder`.
- **Benefício de extensibilidade/manutenção:** Ao introduzir um novo tipo de casa, basta criar a subclasse de `Casa` e registrar a criação na `CasaFactory`, isolando o impacto de mudança em um único ponto e respeitando o princípio Aberto/Fechado (OCP).

### 3. Strategy *(Comportamental)*
- **Problema enfrentado no domínio:** Diferentes tipos de propriedade cobram aluguel com fórmulas distintas: terrenos e estabelecimentos somam o aluguel base ao bônus por nível de melhoria, enquanto empresas multiplicam o valor rolado nos dados por um fator. Resolver isso com `if/else` por tipo violaria o OCP e dificultaria novos tipos de cobrança.
- **Solução aplicada:** A interface funcional `CalculoAluguelStrategy` (`domain/strategy`) define o contrato `calcular(Propriedade, int valorDados)`. `Terreno` e `EstabelecimentoComercial` compõem `AluguelFixoStrategy`, enquanto `Empresa` compõe `AluguelPorDadosStrategy`. `Propriedade` delega o cálculo para `estrategiaAluguel.calcular(this, valorDados)`.
- **Benefício de extensibilidade/manutenção:** Novas regras econômicas (como aluguel exponencial, desconto por monopólio ou cobrança sazonal) podem ser adicionadas criando uma nova implementação de `CalculoAluguelStrategy` sem alterar `Propriedade`.

### 4. State *(Comportamental)*
- **Problema enfrentado no domínio:** O comportamento de um `Jogador` durante o turno varia conforme sua situação na partida (ativo, preso ou falido). Controlar isso com flags booleanas (`isPreso`, `isFalido`) e blocos condicionais aninhados espalharia validações frágeis por toda a aplicação.
- **Solução aplicada:** A interface `EstadoJogador` (`domain/state`) define `jogarTurno`, `pagarFianca`, `usarCartaSairLivrePrisao` e `getNomeEstado`. As implementações concretas `EstadoAtivo`, `EstadoPreso` (controlando `MAX_RODADAS_PRESO = 2` e fiança) e `EstadoFalido` encapsulam as transições e restrições, enquanto `Jogador` delega essas operações ao seu atributo `estado`.
- **Benefício de extensibilidade/manutenção:** Elimina condicionais de estado dentro de `Jogador`, evita transições inválidas em tempo de execução e facilita a adição de estados futuros (como imunidade temporária ou suspensão).

### 5. Command *(Comportamental)*
- **Problema enfrentado no domínio:** O baralho de Sorte ou Revés precisa executar ações heterogêneas (creditar dinheiro, cobrar taxa, mover para uma posição específica ou conceder um item de saída livre da prisão) e armazená-las em uma fila sem que `CasaSorteReves` ou `BaralhoSorteReves` conheçam os detalhes de cada efeito.
- **Solução aplicada:** A interface funcional `CartaCommand` (`domain/command`) encapsula cada efeito em `executar(Jogador, Tabuleiro)`. Os comandos concretos `GanharDinheiroCommand`, `PagarTaxaCommand`, `MoverParaCasaCommand` e `SairLivrePrisaoCommand` implementam esse contrato, sendo enfileirados e reciclados ciclicamente por `BaralhoSorteReves` e acionados por `CasaSorteReves`.
- **Benefício de extensibilidade/manutenção:** Novas cartas são adicionadas apenas criando classes que implementam `CartaCommand` (ou lambdas em testes) e registrando-as no baralho em `ConfiguracaoTabuleiroPadrao`, sem alterar `CasaSorteReves` nem `Tabuleiro`.

### 6. Observer *(Comportamental)*
- **Problema enfrentado no domínio:** A interface de usuário, os logs de auditoria e o relatório estatístico precisam reagir a acontecimentos do jogo (movimentação, compra, aluguel, carta sorte/revés, prisão, negociação, liquidação, falência e fim de jogo), mas acoplar o motor a `System.out` ou a uma tela impediria reutilizar e testar o domínio de forma isolada.
- **Solução aplicada:** A interface funcional `JogoObserver` (`domain/event`) recebe instâncias imutáveis do record `EventoJogo` (contendo `TipoEvento`, `mensagem`, `jogador`, `turno`, `rodada`, `timestamp` e `valor`). `JogoFacade` mantém uma lista de inscritos e notifica cada um nos pontos-chave; `LogPartidaObserver` (`application`) armazena o histórico em memória e gera o `ResumoPartida`, enquanto `Main` registra um observer adicional para impressão no console.
- **Benefício de extensibilidade/manutenção:** Permite plugar ou remover consumidores (console, arquivo de log, interface gráfica, métricas) em tempo de execução sem tocar em uma única linha do motor do jogo.

### 7. Facade *(Estrutural)*
- **Problema enfrentado no domínio:** Executar uma partida exige coordenar `Partida`, `Tabuleiro`, `Dado`, `Propriedade`, `ServicoNegociacao`, `ServicoFalencia`, `EstadoJogador` e `JogoObserver`. Expor todos esses subsistemas diretamente para a camada de UI geraria alto acoplamento e risco de uso fora de ordem.
- **Solução aplicada:** A classe `JogoFacade` (`application`) centraliza o ciclo de vida da partida em uma API única (`configurarPartida`, `executarTurnoAtual`, `encerrarTurno`, `comprarPropriedadeAtual`, `construirMelhoria`, `venderMelhoria`, `venderPropriedade`, `liquidarBensParaDividaPendente`, `pagarFiancaAtual`, `usarCartaSairLivrePrisaoAtual`, `proporNegociacao`, `getEstadoAtual`, `isJogoEncerrado` e `registrarObserver`).
- **Benefício de extensibilidade/manutenção:** A camada `ui/Main` não importa nenhuma classe de `domain`. Trocar o console por uma interface gráfica ou API REST exigiria apenas substituir `ui/`, preservando intactas as regras e os testes.

---

## Nota sobre Singleton e Integridade dos Testes

Optou-se intencionalmente por **não utilizar Singleton** para `Tabuleiro` ou `Partida`. Isso permite instanciar cenários independentes e determinísticos em paralelo nos testes unitários e de integração em JUnit 5, evitando estado global compartilhado entre execuções.

---

## Diagrama de Classes (Mermaid.js)

```mermaid
classDiagram
    direction TB

    class JogoFacade {
        -Dado dado
        -Tabuleiro tabuleiro
        -Partida partida
        -List~JogoObserver~ observers
        +configurarPartida(List~String~ nomes) void
        +executarTurnoAtual() Optional~Casa~
        +encerrarTurno() void
        +comprarPropriedadeAtual() void
        +construirMelhoria(Propriedade p) void
        +proporNegociacao(PropostaNegociacao p) void
        +liquidarBensParaDividaPendente() void
        +getEstadoAtual() EstadoPartida
        +registrarObserver(JogoObserver obs) void
    }

    class Partida {
        -Tabuleiro tabuleiro
        -List~Jogador~ jogadores
        -ServicoFalencia servicoFalencia
        -ServicoNegociacao servicoNegociacao
        +executarTurnoAtual(int valorDados) Optional~Casa~
        +pagarObrigacao(Jogador d, Jogador c, double v) boolean
        +negociar(PropostaNegociacao p) void
        +isJogoEncerrado() boolean
        +getVencedor() Optional~Jogador~
    }

    class JogoObserver {
        <<interface>>
        +onEvento(EventoJogo evento) void
    }

    class LogPartidaObserver {
        -List~EventoJogo~ historico
        +onEvento(EventoJogo evento) void
        +gerarResumo() ResumoPartida
    }

    class Tabuleiro {
        -List~Casa~ casas
        +moverJogador(Jogador j, int passos) Casa
        +moverJogadorPara(Jogador j, int dest, boolean bonus) Casa
        +getCasa(int pos) Casa
        +getPosicaoPrisao() int
        +getPropriedadesDoJogador(Jogador j) List~Propriedade~
    }

    class CasaFactory {
        +criarCasa(TipoCasa tipo, String nome, double val) Casa
        +criarTerreno(...) Terreno
        +criarEstabelecimentoComercial(...) EstabelecimentoComercial
        +criarEmpresa(...) Empresa
        +criarCasaSorteReves(String nome, BaralhoSorteReves b) CasaSorteReves
    }

    class TabuleiroBuilder {
        -CasaFactory casaFactory
        -List~Casa~ casas
        +comCasaInicio(String nome, double bonus) TabuleiroBuilder
        +adicionarTerreno(...) TabuleiroBuilder
        +adicionarCasaSorteReves(...) TabuleiroBuilder
        +construir() Tabuleiro
    }

    class Casa {
        <<abstract>>
        -String nome
        +aoParar(Jogador j)* void
        +aoParar(Jogador j, int valorDados) void
        +aoParar(Jogador j, int valorDados, Tabuleiro t) void
    }

    class Propriedade {
        <<abstract>>
        -double valorCompra
        -double aluguelBase
        -double custoMelhoria
        -int nivelMelhoria
        -Jogador proprietario
        -CalculoAluguelStrategy estrategiaAluguel
        +comprar(Jogador comprador) void
        +construirMelhoria() void
        +calcularAluguel(int valorDados) double
        +venderMelhoria() double
        +venderAoBanco() double
        +liberarPropriedade() void
        +permiteMelhoria()* boolean
    }

    class Terreno
    class EstabelecimentoComercial
    class Empresa
    class CasaInicio
    class CasaImposto
    class CasaDescanso
    class CasaPrisao
    class CasaVaParaPrisao
    class CasaSorteReves {
        -BaralhoSorteReves baralho
        -CartaCommand ultimaCartaSacada
    }

    class CalculoAluguelStrategy {
        <<interface>>
        +calcular(Propriedade p, int valorDados) double
    }
    class AluguelFixoStrategy
    class AluguelPorDadosStrategy

    class Jogador {
        -String nome
        -String peao
        -double saldo
        -int posicaoAtual
        -EstadoJogador estado
        -int cartasSairLivrePrisao
        +creditar(double valor) void
        +debitar(double valor) void
        +mover(int passos, int totalCasas) int
        +jogarTurno(Tabuleiro t, int valorDados) Optional~Casa~
        +pagarFianca() void
        +usarCartaSairLivrePrisao() void
    }

    class EstadoJogador {
        <<interface>>
        +jogarTurno(Jogador j, Tabuleiro t, int valorDados) Optional~Casa~
        +pagarFianca(Jogador j) void
        +usarCartaSairLivrePrisao(Jogador j) void
        +getNomeEstado() String
    }
    class EstadoAtivo
    class EstadoPreso
    class EstadoFalido

    class BaralhoSorteReves {
        -Deque~CartaCommand~ cartas
        +sacar() CartaCommand
        +embaralhar() void
    }

    class CartaCommand {
        <<interface>>
        +executar(Jogador j, Tabuleiro t) void
        +getDescricao() String
    }
    class GanharDinheiroCommand
    class PagarTaxaCommand
    class MoverParaCasaCommand
    class SairLivrePrisaoCommand

    JogoFacade --> Partida
    JogoFacade --> Tabuleiro
    JogoFacade o-- JogoObserver
    LogPartidaObserver ..|> JogoObserver

    Partida --> Tabuleiro
    Partida o-- Jogador
    Tabuleiro *-- Casa
    TabuleiroBuilder --> CasaFactory
    TabuleiroBuilder ..> Tabuleiro : cria

    Casa <|-- Propriedade
    Casa <|-- CasaInicio
    Casa <|-- CasaImposto
    Casa <|-- CasaDescanso
    Casa <|-- CasaPrisao
    Casa <|-- CasaVaParaPrisao
    Casa <|-- CasaSorteReves

    Propriedade <|-- Terreno
    Propriedade <|-- EstabelecimentoComercial
    Propriedade <|-- Empresa
    Propriedade o-- CalculoAluguelStrategy
    Propriedade --> Jogador : proprietario
    AluguelFixoStrategy ..|> CalculoAluguelStrategy
    AluguelPorDadosStrategy ..|> CalculoAluguelStrategy

    Jogador *-- EstadoJogador
    EstadoAtivo ..|> EstadoJogador
    EstadoPreso ..|> EstadoJogador
    EstadoFalido ..|> EstadoJogador

    CasaSorteReves --> BaralhoSorteReves
    BaralhoSorteReves o-- CartaCommand
    GanharDinheiroCommand ..|> CartaCommand
    PagarTaxaCommand ..|> CartaCommand
    MoverParaCasaCommand ..|> CartaCommand
    SairLivrePrisaoCommand ..|> CartaCommand
```