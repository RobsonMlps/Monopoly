package br.edu.monopoly.domain.factory;

import br.edu.monopoly.domain.command.BaralhoSorteReves;
import br.edu.monopoly.domain.command.CartaCommand;
import br.edu.monopoly.domain.command.GanharDinheiroCommand;
import br.edu.monopoly.domain.command.MoverParaCasaCommand;
import br.edu.monopoly.domain.command.PagarTaxaCommand;
import br.edu.monopoly.domain.command.SairLivrePrisaoCommand;
import br.edu.monopoly.domain.model.Tabuleiro;

import java.util.List;

public final class ConfiguracaoTabuleiroPadrao {

    public static final int TOTAL_CASAS_PADRAO = 18;
    public static final double BONUS_INICIO_PADRAO = 200.0;
    public static final double FIANCA_PADRAO = 50.0;

    private ConfiguracaoTabuleiroPadrao() {
    }

    public static BaralhoSorteReves criarBaralhoPadrao() {
        List<CartaCommand> cartas = List.of(
                new GanharDinheiroCommand("Restituição do imposto de renda", 200.0),
                new PagarTaxaCommand("Multa por atraso na obra", 100.0),
                new MoverParaCasaCommand("Avance para a Avenida Beira-Mar", 8, true),
                new SairLivrePrisaoCommand("Habeas corpus: saia livre da prisão"),
                new GanharDinheiroCommand("Prêmio de inovação comercial", 150.0),
                new PagarTaxaCommand("Taxa de manutenção urbana", 120.0),
                new MoverParaCasaCommand("Avance até o Ponto de Partida", 0, true),
                new PagarTaxaCommand("Despesas emergenciais", 80.0)
        );
        return new BaralhoSorteReves(cartas);
    }

    public static Tabuleiro criarTabuleiroPadrao() {
        return criarTabuleiroPadrao(criarBaralhoPadrao());
    }

    public static Tabuleiro criarTabuleiroPadrao(BaralhoSorteReves baralho) {
        return new TabuleiroBuilder()
                .comCasaInicio("Ponto de Partida", BONUS_INICIO_PADRAO)                  // 0
                .adicionarTerreno("Jardim Atlântico", 160.0, 30.0, 80.0, 25.0)           // 1
                .adicionarCasaSorteReves("Sorte ou Revés I", baralho)                    // 2
                .adicionarTerreno("Vila Aurora", 180.0, 35.0, 90.0, 30.0)                // 3
                .adicionarCasaImposto("Imposto de Renda", 150.0)                         // 4
                .adicionarCasaPrisao("Prisão (Visita)")                                  // 5
                .adicionarEstabelecimentoComercial("Café Central", 220.0, 45.0, 100.0, 35.0) // 6
                .adicionarEmpresa("Companhia Elétrica", 250.0, 20.0)                     // 7
                .adicionarTerreno("Avenida Beira-Mar", 260.0, 55.0, 120.0, 45.0)         // 8
                .adicionarCasaDescanso("Férias")                                         // 9
                .adicionarTerreno("Parque das Águas", 280.0, 60.0, 130.0, 50.0)          // 10
                .adicionarCasaSorteReves("Sorte ou Revés II", baralho)                   // 11
                .adicionarEstabelecimentoComercial("Livraria Horizonte", 300.0, 65.0, 140.0, 55.0) // 12
                .adicionarEmpresa("Companhia de Água", 250.0, 20.0)                      // 13
                .adicionarCasaVaParaPrisao("Vá para a Prisão", FIANCA_PADRAO)            // 14
                .adicionarTerreno("Avenida Paulista", 360.0, 80.0, 160.0, 65.0)          // 15
                .adicionarCasaImposto("Taxa de Fortuna", 200.0)                          // 16
                .adicionarEstabelecimentoComercial("Shopping Metrópole", 420.0, 95.0, 180.0, 75.0) // 17
                .construir();
    }
}