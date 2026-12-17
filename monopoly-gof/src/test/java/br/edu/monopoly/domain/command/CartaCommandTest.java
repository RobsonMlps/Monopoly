package br.edu.monopoly.domain.command;

import br.edu.monopoly.domain.exception.SaldoInsuficienteException;
import br.edu.monopoly.domain.factory.TabuleiroBuilder;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CartaCommandTest {

    private Jogador jogador;
    private Tabuleiro tabuleiro;

    @BeforeEach
    void setUp() {
        jogador = new Jogador("Eva", "Bota", 1000.0);
        tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                      // 0
                .adicionarCasaPrisao("Prisão")                       // 1
                .adicionarCasaNeutra("Praça Central")                // 2
                .adicionarCasaNeutra("Av. Paulista")                 // 3
                .adicionarCasaVaParaPrisao("Vá para a Prisão", 100.0) // 4
                .adicionarCasaNeutra("Parque")                       // 5
                .construir();
    }

    @Test
    void deveExecutarGanharDinheiroCommand() {
        CartaCommand carta = new GanharDinheiroCommand("Restituição do imposto", 250.0);

        carta.executar(jogador, tabuleiro);

        assertEquals(1250.0, jogador.getSaldo());
    }

    @Test
    void deveExecutarPagarTaxaCommandEValidarSaldoInsuficiente() {
        CartaCommand carta = new PagarTaxaCommand("Multa de trânsito", 120.0);

        carta.executar(jogador, tabuleiro);
        assertEquals(880.0, jogador.getSaldo());

        Jogador semSaldo = new Jogador("Fábio", "Carro", 50.0);
        assertThrows(SaldoInsuficienteException.class, () -> carta.executar(semSaldo, tabuleiro));
        assertEquals(50.0, semSaldo.getSaldo());
    }

    @Test
    void deveExecutarMoverParaCasaCommandComESemBonusDeVolta() {
        // Jogador na posição 5 -> move para posição 2 passando pelo Início (bonus +200)
        jogador.definirPosicao(5);
        CartaCommand avancarComBonus = new MoverParaCasaCommand("Avance para a Praça Central", 2, true);
        avancarComBonus.executar(jogador, tabuleiro);

        assertEquals(2, jogador.getPosicaoAtual());
        assertEquals(1200.0, jogador.getSaldo());

        // Jogador na posição 5 -> move para posição 2 sem bônus
        jogador.definirPosicao(5);
        CartaCommand moverSemBonus = new MoverParaCasaCommand("Vá direto para a Praça Central", 2, false);
        moverSemBonus.executar(jogador, tabuleiro);

        assertEquals(2, jogador.getPosicaoAtual());
        assertEquals(1200.0, jogador.getSaldo());
    }

    @Test
    void deveExecutarSairLivrePrisaoCommandEUsarCartaQuandoPreso() {
        CartaCommand carta = new SairLivrePrisaoCommand();
        carta.executar(jogador, tabuleiro);

        assertTrue(jogador.possuiCartaSairLivrePrisao());
        assertEquals(1, jogador.getQuantidadeCartasSairLivrePrisao());

        jogador.jogarTurno(tabuleiro, 4); // vai para a prisão
        assertTrue(jogador.estaPreso());

        jogador.usarCartaSairLivrePrisao();

        assertFalse(jogador.estaPreso());
        assertFalse(jogador.possuiCartaSairLivrePrisao());
        assertEquals(1000.0, jogador.getSaldo());
        assertThrows(IllegalStateException.class, jogador::usarCartaSairLivrePrisao);
    }

    @Test
    void deveSacarCartasEmOrdemCiclicaAoPararNaCasaSorteReves() {
        BaralhoSorteReves baralho = new BaralhoSorteReves(List.of(
                new GanharDinheiroCommand("Bônus", 100.0),
                new PagarTaxaCommand("Taxa", 40.0)
        ));

        Tabuleiro tabuleiroComBaralho = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                  // 0
                .adicionarCasaSorteReves("Sorte/Revés", baralho) // 1
                .adicionarCasaNeutra("Espera")                   // 2
                .construir();

        // 1ª parada -> GanharDinheiro (+100)
        tabuleiroComBaralho.moverJogador(jogador, 1);
        assertEquals(1100.0, jogador.getSaldo());

        // Volta completa (+200) parando novamente na casa Sorte/Revés -> PagarTaxa (-40)
        tabuleiroComBaralho.moverJogador(jogador, 3);
        assertEquals(1260.0, jogador.getSaldo());

        // Volta completa (+200) -> baralho reinicia no topo: GanharDinheiro (+100)
        tabuleiroComBaralho.moverJogador(jogador, 3);
        assertEquals(1560.0, jogador.getSaldo());
    }
}