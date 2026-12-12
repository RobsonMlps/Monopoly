package br.edu.monopoly.domain.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class JogadorTest {

    @Test
    void deveIniciarNaPosicaoZeroComSaldoInformado() {
        Jogador jogador = new Jogador("Alice", "Cartola", 1500.0);

        assertEquals("Alice", jogador.getNome());
        assertEquals("Cartola", jogador.getPeao());
        assertEquals(1500.0, jogador.getSaldo());
        assertEquals(0, jogador.getPosicaoAtual());
    }

    @Test
    void deveCreditarEDebitarCorretamente() {
        Jogador jogador = new Jogador("Bob", "Carro", 1000.0);

        jogador.creditar(250.0);
        assertEquals(1250.0, jogador.getSaldo());

        jogador.debitar(400.0);
        assertEquals(850.0, jogador.getSaldo());
    }

    @Test
    void deveLancarExcecaoAoDebitarValorMaiorQueSaldo() {
        Jogador jogador = new Jogador("Carlos", "Navio", 100.0);

        assertThrows(IllegalStateException.class, () -> jogador.debitar(150.0));
    }

    @Test
    void deveCalcularPosicaoComAritmeticaModular() {
        Jogador jogador = new Jogador("Diana", "Cão", 1000.0);

        int novaPosicao = jogador.mover(10, 8);
        assertEquals(2, novaPosicao);
        assertEquals(2, jogador.getPosicaoAtual());
    }
}