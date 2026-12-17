package br.edu.monopoly.domain.state;

import br.edu.monopoly.domain.board.Casa;
import br.edu.monopoly.domain.exception.SaldoInsuficienteException;
import br.edu.monopoly.domain.factory.TabuleiroBuilder;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class EstadoJogadorTest {

    private Tabuleiro tabuleiro;
    private Jogador jogador;

    @BeforeEach
    void setUp() {
        tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                      // 0
                .adicionarCasaPrisao("Prisão")                       // 1
                .adicionarCasaNeutra("Rua A")                        // 2
                .adicionarCasaDescanso("Descanso")                   // 3
                .adicionarCasaVaParaPrisao("Vá para a Prisão", 100.0) // 4
                .construir();

        jogador = new Jogador("Carlos", "Navio", 1000.0);
    }

    @Test
    void deveManterJogadorPresoPorDuasRodadasELiberarParaProximoTurno() {
        jogador.jogarTurno(tabuleiro, 4); // cai em Vá para a Prisão -> vai para 1 e fica PRESO
        assertTrue(jogador.estaPreso());
        assertEquals(1, jogador.getPosicaoAtual());

        // 1ª rodada preso: não se move
        Optional<Casa> rodada1 = jogador.jogarTurno(tabuleiro, 5);
        assertTrue(rodada1.isEmpty());
        assertEquals(1, jogador.getPosicaoAtual());
        assertTrue(jogador.estaPreso());

        // 2ª rodada preso: não se move, mas cumpre pena e retorna para ATIVO
        Optional<Casa> rodada2 = jogador.jogarTurno(tabuleiro, 6);
        assertTrue(rodada2.isEmpty());
        assertEquals(1, jogador.getPosicaoAtual());
        assertFalse(jogador.estaPreso());
        assertInstanceOf(EstadoAtivo.class, jogador.getEstado());

        // 3ª rodada: já está ATIVO e se move normalmente (1 + 2 = 3)
        Optional<Casa> rodada3 = jogador.jogarTurno(tabuleiro, 2);
        assertTrue(rodada3.isPresent());
        assertEquals(3, jogador.getPosicaoAtual());
        assertEquals("Descanso", rodada3.get().getNome());
    }

    @Test
    void deveSairDaPrisaoAoPagarFianca() {
        jogador.jogarTurno(tabuleiro, 4);
        assertTrue(jogador.estaPreso());

        jogador.pagarFianca();

        assertFalse(jogador.estaPreso());
        assertEquals(900.0, jogador.getSaldo());

        Optional<Casa> destino = jogador.jogarTurno(tabuleiro, 2); // 1 + 2 = 3
        assertTrue(destino.isPresent());
        assertEquals(3, jogador.getPosicaoAtual());
    }

    @Test
    void deveManterPresoQuandoNaoTiverSaldoParaFianca() {
        Jogador semDinheiro = new Jogador("Diana", "Cão", 50.0);
        semDinheiro.jogarTurno(tabuleiro, 4); // fiança = 100.0

        assertThrows(SaldoInsuficienteException.class, semDinheiro::pagarFianca);
        assertTrue(semDinheiro.estaPreso());
        assertEquals(50.0, semDinheiro.getSaldo());
    }

    @Test
    void deveImpedirAcoesDeEstadoFalido() {
        jogador.definirEstado(new EstadoFalido());

        assertTrue(jogador.estaFalido());
        assertThrows(IllegalStateException.class, () -> jogador.jogarTurno(tabuleiro, 4));
        assertThrows(IllegalStateException.class, jogador::pagarFianca);
        assertThrows(IllegalStateException.class, jogador::usarCartaSairLivrePrisao);
    }

    @Test
    void deveImpedirPagarFiancaQuandoAtivo() {
        assertThrows(IllegalStateException.class, jogador::pagarFianca);
    }
}