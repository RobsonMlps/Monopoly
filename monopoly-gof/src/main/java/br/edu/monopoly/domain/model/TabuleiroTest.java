package br.edu.monopoly.domain.model;

import br.edu.monopoly.domain.board.Casa;
import br.edu.monopoly.domain.factory.TabuleiroBuilder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class TabuleiroTest {

    private static final double BONUS_INICIO = 200.0;
    private static final double SALDO_INICIAL = 1000.0;

    private Tabuleiro tabuleiro8Casas;
    private Jogador jogador;

    @BeforeEach
    void setUp() {
        tabuleiro8Casas = new TabuleiroBuilder()
                .comCasaInicio("Ponto de Partida", BONUS_INICIO) // 0
                .adicionarCasaNeutra("Casa 1")                     // 1
                .adicionarCasaNeutra("Casa 2")                     // 2
                .adicionarCasaNeutra("Casa 3")                     // 3
                .adicionarCasaNeutra("Casa 4")                     // 4
                .adicionarCasaNeutra("Casa 5")                     // 5
                .adicionarCasaNeutra("Casa 6")                     // 6
                .adicionarCasaNeutra("Casa 7")                     // 7
                .construir();

        jogador = new Jogador("Robson", "Peão Azul", SALDO_INICIAL);
    }

    @Test
    void deveAvancarSemConcederBonusQuandoNaoCompletaVolta() {
        Dado dadoMock = () -> 5;

        Casa casaDestino = tabuleiro8Casas.moverJogador(jogador, dadoMock.rolar());

        assertEquals(5, jogador.getPosicaoAtual());
        assertEquals("Casa 5", casaDestino.getNome());
        assertEquals(SALDO_INICIAL, jogador.getSaldo());
    }

    @Test
    void deveConcederBonusUmaUnicaVezAoPararExatamenteNaCasaInicio() {
        tabuleiro8Casas.moverJogador(jogador, 5); // vai para posição 5
        assertEquals(SALDO_INICIAL, jogador.getSaldo());

        Casa casaDestino = tabuleiro8Casas.moverJogador(jogador, 3); // 5 + 3 = 8 -> índice 0

        assertEquals(0, jogador.getPosicaoAtual());
        assertEquals("Ponto de Partida", casaDestino.getNome());
        assertEquals(SALDO_INICIAL + BONUS_INICIO, jogador.getSaldo());
    }

    @Test
    void deveConcederBonusAoPassarDiretoPelaCasaInicio() {
        tabuleiro8Casas.moverJogador(jogador, 6); // vai para posição 6

        Casa casaDestino = tabuleiro8Casas.moverJogador(jogador, 4); // 6 + 4 = 10 -> índice 2 (1 volta)

        assertEquals(2, jogador.getPosicaoAtual());
        assertEquals("Casa 2", casaDestino.getNome());
        assertEquals(SALDO_INICIAL + BONUS_INICIO, jogador.getSaldo());
    }

    @Test
    void deveConcederMultiplosBonusAoCompletarMultiplasVoltas() {
        // 18 passos em tabuleiro de 8 casas = 2 voltas completas e parada no índice 2
        Casa casaDestino = tabuleiro8Casas.moverJogador(jogador, 18);

        assertEquals(2, jogador.getPosicaoAtual());
        assertEquals("Casa 2", casaDestino.getNome());
        assertEquals(SALDO_INICIAL + (2 * BONUS_INICIO), jogador.getSaldo());
    }

    @Test
    void deveConcederMultiplosBonusAoCompletarMultiplasVoltasEPararNoInicio() {
        // 16 passos em tabuleiro de 8 casas = 2 voltas completas parando exatamente no índice 0
        Casa casaDestino = tabuleiro8Casas.moverJogador(jogador, 16);

        assertEquals(0, jogador.getPosicaoAtual());
        assertEquals("Ponto de Partida", casaDestino.getNome());
        assertEquals(SALDO_INICIAL + (2 * BONUS_INICIO), jogador.getSaldo());
    }
}