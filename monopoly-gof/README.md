# Monopoly GoF

Projeto acadêmico de Monopoly organizado em camadas e preparado para Java 21,
Maven e JUnit 5. Esta etapa cria a estrutura inicial; as regras e os padrões
descritos em [ARQUITETURA.md](ARQUITETURA.md) serão implementados nas próximas
etapas.

## Requisitos

- JDK 21
- Maven 3.9 ou superior

Confira as instalações com:

```bash
java -version
mvn -version
```

## Compilar e testar

Na pasta `monopoly-gof`, execute:

```bash
mvn test
```

Para gerar o artefato:

```bash
mvn package
```

## Executar

```bash
mvn compile exec:java -Dexec.mainClass=br.edu.monopoly.ui.Main
```

O ponto de entrada de console é `br.edu.monopoly.ui.Main`. A interface deve
consumir a partida pela fachada `JogoFacade`, sem acessar diretamente os
detalhes internos do domínio.