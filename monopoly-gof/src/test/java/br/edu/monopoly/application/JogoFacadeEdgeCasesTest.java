package br.edu.monopoly.application;

import br.edu.monopoly.domain.board.Terreno;
import br.edu.monopoly.domain.command.BaralhoSorteReves;
import br.edu.monopoly.domain.command.SairLivrePrisaoCommand;
import br.edu.monopoly.domain.event.TipoEvento;
import br.edu.monopoly.domain.exception.SaldoInsuficienteException;
import br.edu.monopoly.domain.factory.TabuleiroBuilder;
import br.edu.monopoly.domain.model.Dado;
import br.edu.monopoly.domain.model.Tabuleiro;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JogoFacadeEdgeCasesTest {

    private static Dado dadoSequencial(Integer... valores) {
        Deque<Integer> fila = new ArrayDeque<>(List.of(valores));
        return () -> fila.removeFirst();
    }

    @Test
    void deveRejeitarAcoesAntesDaConfiguracaoDaPartida() {
        JogoFacade facade = new JogoFacade();

        assertFalse(facade.getEstadoAtual().partidaConfigurada());
        assertThrows(IllegalStateException.class, facade::executarTurnoAtual);
        assertThrows(IllegalStateException.class, facade::comprarPropriedadeAtual);
        assertThrows(IllegalStateException.class, facade::encerrarTurno);
    }

    @Test
    void deveRejeitarCompraEmCasaNaoPropriedadeEAcoesSobreBensDeTerceiros() {
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                       // 0
                .adicionarTerreno("Rua A", 300.0, 50.0, 100.0, 25.0)  // 1
                .adicionarCasaDescanso("Descanso")                    // 2
                .construir();

        JogoFacade facade = new JogoFacade(dadoSequencial(1, 2), tabuleiro);
        facade.configurarPartida(List.of("Alice", "Bob"));

        facade.executarTurnoAtual();
        facade.comprarPropriedadeAtual(); // Alice compra Rua A
        facade.encerrarTurno();

        facade.executarTurnoAtual(); // Bob para em Descanso
        Terreno ruaDeAlice = (Terreno) tabuleiro.getCasa(1);

        assertFalse(facade.podeComprarPropriedadeAtual());
        assertThrows(IllegalStateException.class, facade::comprarPropriedadeAtual);
        assertThrows(IllegalStateException.class, () -> facade.construirMelhoria(ruaDeAlice));
        assertThrows(IllegalStateException.class, () -> facade.venderPropriedade(ruaDeAlice));
    }

    @Test
    void deveBloquearAvancoDeTurnoEnquantoHouverDividaPendente() {
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                       // 0
                .adicionarTerreno("Rua A", 400.0, 50.0, 100.0, 25.0)  // 1
                .adicionarCasaImposto("Imposto Alto", 1200.0)         // 2
                .construir();

        JogoFacade facade = new JogoFacade(dadoSequencial(1, 1, 1), tabuleiro);
        facade.configurarPartida(List.of("Alice", "Bob"));

        facade.executarTurnoAtual();
        facade.comprarPropriedadeAtual(); // Alice: 1100
        facade.encerrarTurno();

        facade.executarTurnoAtual();      // Bob paga 50 -> Alice: 1150
        facade.encerrarTurno();

        assertThrows(SaldoInsuficienteException.class, facade::executarTurnoAtual);
        assertTrue(facade.temDividaPendente());
        assertThrows(IllegalStateException.class, facade::executarTurnoAtual);
        assertThrows(IllegalStateException.class, facade::encerrarTurno);
    }

    @Test
    void deveLiberarPropriedadesEReiniciarEstadoAoReconfigurarPartida() {
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)
                .adicionarTerreno("Rua A", 300.0, 50.0, 100.0, 25.0)
                .construir();

        JogoFacade facade = new JogoFacade(() -> 1, tabuleiro);
        facade.configurarPartida(List.of("Alice", "Bob"));
        facade.executarTurnoAtual();
        facade.comprarPropriedadeAtual();

        Terreno ruaA = (Terreno) tabuleiro.getCasa(1);
        assertFalse(ruaA.isDisponivelParaCompra());

        facade.configurarPartida(List.of("Carlos", "Diana"));

        assertTrue(ruaA.isDisponivelParaCompra());
        assertEquals(0, facade.getEstadoAtual().turnoAtual());
        assertEquals(1, facade.getEstadoAtual().rodadaAtual());
        assertEquals("Carlos", facade.getEstadoAtual().jogadorAtual().getNome());
    }

    @Test
    void deveEmitirEventoPrisaoAoSairPorFiancaOuPorCartaViaFacade() {
        BaralhoSorteReves baralho = new BaralhoSorteReves(List.of(new SairLivrePrisaoCommand()));
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                      // 0
                .adicionarCasaPrisao("Prisão")                       // 1
                .adicionarCasaSorteReves("Sorte/Revés", baralho)     // 2
                .adicionarCasaVaParaPrisao("Vá para a Prisão", 50.0) // 3
                .construir();

        JogoFacade facade = new JogoFacade(dadoSequencial(2, 3, 1), tabuleiro);
        LogPartidaObserver log = new LogPartidaObserver();
        facade.registrarObserver(log);
        facade.configurarPartida(List.of("Alice", "Bob"));

        facade.executarTurnoAtual(); // Alice pega carta Habeas Corpus (pos 2)
        facade.encerrarTurno();

        facade.executarTurnoAtual(); // Bob cai em Vá para a Prisão (pos 1, preso)
        facade.encerrarTurno();

        facade.executarTurnoAtual(); // Alice cai em Vá para a Prisão (pos 1, presa)
        facade.encerrarTurno();

        // Bob sai pagando fiança
        assertTrue(facade.podePagarFiancaAtual());
        facade.pagarFiancaAtual();
        assertFalse(facade.estaJogadorAtualPreso());
        assertEquals(1450.0, facade.getEstadoAtual().jogadorAtual().getSaldo());
        facade.encerrarTurno();

        // Alice sai usando a carta
        assertTrue(facade.jogadorAtualPossuiCartaSairLivrePrisao());
        facade.usarCartaSairLivrePrisaoAtual();
        assertFalse(facade.estaJogadorAtualPreso());
        assertFalse(facade.jogadorAtualPossuiCartaSairLivrePrisao());
        assertEquals(1500.0, facade.getEstadoAtual().jogadorAtual().getSaldo());

        assertEquals(4, log.getEventosPorTipo(TipoEvento.PRISAO).size());
    }
}