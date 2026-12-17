package br.edu.monopoly.domain.model;

import br.edu.monopoly.domain.board.Terreno;
import br.edu.monopoly.domain.exception.SaldoInsuficienteException;
import br.edu.monopoly.domain.factory.TabuleiroBuilder;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class PartidaTest {

    @Test
    void deveEncerrarPartidaEDetectarVencedorQuandoRestarApenasUmJogadorNaoFalido() {
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                       // 0
                .adicionarTerreno("Rua A", 300.0, 200.0, 100.0, 50.0) // 1
                .adicionarCasaImposto("Imposto", 500.0)               // 2
                .adicionarCasaDescanso("Descanso")                    // 3
                .construir();

        Terreno ruaA = (Terreno) tabuleiro.getCasa(1);
        Jogador bob = new Jogador("Bob", "Carro", 100.0);
        Jogador alice = new Jogador("Alice", "Cartola", 1000.0);
        ruaA.comprar(alice); // saldo Alice: 700

        Partida partida = new Partida(tabuleiro, List.of(bob, alice));
        assertFalse(partida.isJogoEncerrado());
        assertTrue(partida.getVencedor().isEmpty());

        // Bob cai na Rua A (aluguel 200 > saldo 100 sem propriedades) e fale
        partida.executarTurnoAtual(1);

        assertTrue(bob.estaFalido());
        assertEquals(0.0, bob.getSaldo());
        assertEquals(800.0, alice.getSaldo());
        assertTrue(partida.isJogoEncerrado());
        assertEquals(Optional.of(alice), partida.getVencedor());
        assertThrows(IllegalStateException.class, () -> partida.executarTurnoAtual(1));
    }

    @Test
    void deveAvancarTurnoPulandoJogadorFalido() {
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                       // 0
                .adicionarTerreno("Rua A", 300.0, 200.0, 100.0, 50.0) // 1
                .adicionarCasaDescanso("Descanso")                    // 2
                .construir();

        Terreno ruaA = (Terreno) tabuleiro.getCasa(1);
        Jogador bob = new Jogador("Bob", "Carro", 100.0);
        Jogador alice = new Jogador("Alice", "Cartola", 1000.0);
        Jogador carlos = new Jogador("Carlos", "Navio", 1000.0);
        ruaA.comprar(alice);

        Partida partida = new Partida(tabuleiro, List.of(bob, alice, carlos));

        partida.executarTurnoAtual(1); // Bob fale na Rua A
        assertTrue(bob.estaFalido());
        assertFalse(partida.isJogoEncerrado());
        assertTrue(partida.getVencedor().isEmpty());

        partida.avancarParaProximoJogador();
        assertEquals(alice, partida.getJogadorAtual());

        partida.avancarParaProximoJogador();
        assertEquals(carlos, partida.getJogadorAtual());

        partida.avancarParaProximoJogador();
        assertEquals(alice, partida.getJogadorAtual()); // pula Bob
    }

    @Test
    void deveFalirPorImpostoViaPartida() {
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)         // 0
                .adicionarCasaDescanso("Descanso")      // 1
                .adicionarCasaImposto("Imposto", 500.0) // 2
                .construir();

        Jogador bob = new Jogador("Bob", "Carro", 100.0);
        Jogador alice = new Jogador("Alice", "Cartola", 1000.0);

        Partida partida = new Partida(tabuleiro, List.of(bob, alice));
        partida.executarTurnoAtual(2);

        assertTrue(bob.estaFalido());
        assertEquals(1000.0, alice.getSaldo());
        assertTrue(partida.isJogoEncerrado());
        assertEquals(Optional.of(alice), partida.getVencedor());
    }

    @Test
    void devePropagarSaldoInsuficienteQuandoAindaPodeVenderPropriedadeEQuitarDivida() {
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                       // 0
                .adicionarTerreno("Rua A", 300.0, 50.0, 100.0, 25.0)  // 1
                .adicionarCasaImposto("Imposto", 200.0)               // 2
                .construir();

        Terreno ruaA = (Terreno) tabuleiro.getCasa(1);
        Jogador bob = new Jogador("Bob", "Carro", 400.0);
        Jogador alice = new Jogador("Alice", "Cartola", 1000.0);
        ruaA.comprar(bob); // saldo Bob: 100, liquidação: 150 -> total = 250 >= 200

        Partida partida = new Partida(tabuleiro, List.of(bob, alice));

        assertThrows(SaldoInsuficienteException.class, () -> partida.executarTurnoAtual(2));
        assertFalse(bob.estaFalido());
        assertFalse(partida.isJogoEncerrado());

        ruaA.venderAoBanco(); // saldo Bob: 250
        boolean faliu = partida.pagarObrigacao(bob, null, 200.0);

        assertFalse(faliu);
        assertEquals(50.0, bob.getSaldo());
        assertFalse(partida.isJogoEncerrado());
    }
}