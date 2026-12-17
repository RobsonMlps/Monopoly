# Monopoly GoF — Jogo de Tabuleiro em Java 21

Implementação acadêmica de um jogo de tabuleiro digital inspirado no clássico Monopoly, desenvolvida em **Java 21** com **Maven** e **JUnit 5**. O foco do projeto é demonstrar na prática a aplicação de **7 padrões de projeto GoF** (`Builder`, `Factory Method`, `Strategy`, `State`, `Command`, `Observer` e `Facade`) com o domínio 100% desacoplado da interface de usuário.

## Funcionalidades Principais

- Partidas com 2 ou mais jogadores em tabuleiro circular padrão de **18 casas** (Início, Terrenos, Estabelecimentos Comerciais, Empresas, Impostos, Sorte ou Revés, Descanso, Prisão e Vá para a Prisão).
- Rolagem de 2 dados de 6 lados (`ParDeDados`) com suporte a injeção de `Dado` determinístico para testes.
- Compra de propriedades, cobrança automática de aluguel (fixo com melhorias ou multiplicado pelos dados) e construção de melhorias até o nível 4.
- Sistema de Prisão com cumprimento de 2 rodadas, pagamento de fiança ou carta *Habeas Corpus*.
- Baralho cíclico de Sorte ou Revés (`GanharDinheiroCommand`, `PagarTaxaCommand`, `MoverParaCasaCommand` e `SairLivrePrisaoCommand`).
- Negociações atômicas entre jogadores envolvendo dinheiro e propriedades.
- Liquidação de melhorias e propriedades ao banco por 50% do valor, regra de falência e detecção automática do vencedor.
- Sistema de eventos em memória com relatório estatístico final da partida.

## Estrutura do Projeto

```text
monopoly-gof/
├── pom.xml
├── README.md
├── ARQUITETURA.md
└── src/
    ├── main/java/br/edu/monopoly/
    │   ├── domain/          # Regras puras (model, board, factory, strategy, state, command, service, event, exception)
    │   ├── application/     # JogoFacade, EstadoPartida e LogPartidaObserver
    │   └── ui/              # Main (demonstração via console)
    └── test/java/br/edu/monopoly/
        ├── domain/          # Testes unitários das entidades, estratégias, estados, cartas e serviços
        └── application/     # Testes de integração da JogoFacade
```

Para detalhes técnicos e o diagrama de classes completo, consulte [ARQUITETURA.md](ARQUITETURA.md).

## Pré-requisitos

- **Java JDK 21** (ou superior)
- **Apache Maven 3.8+**
- **Git**

Verifique as instalações no terminal:

```bash
java -version
mvn -version
git --version
```

## Passo a Passo: Clonar, Compilar, Testar e Executar

1. **Clonar o repositório e entrar na pasta do `pom.xml`:**

```bash
git clone <URL_DO_REPOSITORIO>
cd <PASTA_DO_REPOSITORIO>
```

*(Caso o `pom.xml` esteja dentro de uma subpasta como `monopoly-gof/`, entre nela antes de rodar os comandos `mvn`.)*

2. **Compilar o projeto:**

```bash
mvn clean compile
```

3. **Executar toda a suíte de testes automatizados (JUnit 5):**

```bash
mvn test
```

4. **Executar a demonstração da partida (`Main`):**

```bash
mvn compile exec:java -Dexec.mainClass="br.edu.monopoly.ui.Main"
```

A demonstração simula uma partida completa entre `Alice`, `Bob` e `Carlos` consumindo exclusivamente `JogoFacade` e `LogPartidaObserver`, exibindo o log turno a turno e o bloco `=== RESUMO DA PARTIDA ===` ao final.