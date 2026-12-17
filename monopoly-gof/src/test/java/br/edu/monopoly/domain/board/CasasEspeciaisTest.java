package br.edu.monopoly.domain.board;

import br.edu.monopoly.domain.exception.SaldoInsuficienteException;
import br.edu.monopoly.domain.factory.TabuleiroBuilder;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;
import br.edu.monopoly.domain.state.EstadoPreso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CasasEspeciaisTest {

    private Tabuleiro tabuleiro;
    private Jogador jogador;

    @BeforeEach
    void setUp() {
        tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                    // 0
                .adicionarCasaPrisao("Prisão")                     // 1
                .adicionarCasaImposto("Receita Federal", 150.0)    // 2
                .adicionarCasaDescanso("Férias")                   // 3
                .adicionarCasaVaParaPrisao("Vá para a Prisão", 100.0) // 4
                .construir();

        jogador = new Jogador("Alice", "Cartola", 1000.0);
    }

    @Test
    void deveDeduzirSaldoAoCairNaCasaImposto() {
        Casa destino = tabuleiro.moverJogador(jogador, 2);

        assertEquals("Receita Federal", destino.getNome());
        assertEquals(850.0, jogador.getSaldo());
    }

    @Test
    void deveLancarSaldoInsuficienteAoCairNoImpostoSemSaldo() {
        Jogador semSaldo = new Jogador("Bob", "Carro", 100.0);

        assertThrows(SaldoInsuficienteException.class, () -> tabuleiro.moverJogador(semSaldo, 2));
        assertEquals(100.0, semSaldo.getSaldo());
    }

    @Test
    void naoDeveAplicarPenalidadeNaCasaDescansoNemAoVisitarPrisao() {
        tabuleiro.moverJogador(jogador, 1); // Apenas visitando a prisão
        assertFalse(jogador.estaPreso());
        assertEquals(1000.0, jogador.getSaldo());

        tabuleiro.moverJogador(jogador, 2); // Vai para Férias (índice 3)
        assertEquals(3, jogador.getPosicaoAtual());
        assertEquals(1000.0, jogador.getSaldo());
    }

    @Test
    void deveEnviarParaPrisaoSemBonusDeVoltaEMudarEstadoParaPreso() {
        tabuleiro.moverJogador(jogador, 4); // CasaVaParaPrisao -> move para índice 1 sem bônus

        assertEquals(1, jogador.getPosicaoAtual());
        assertEquals(1000.0, jogador.getSaldo());
        assertTrue(jogador.estaPreso());
        assertInstanceOf(EstadoPreso.class, jogador.getEstado());
    }
}