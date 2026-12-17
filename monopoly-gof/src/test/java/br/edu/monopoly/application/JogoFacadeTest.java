package br.edu.monopoly.application;

import br.edu.monopoly.domain.board.Terreno;
import br.edu.monopoly.domain.command.BaralhoSorteReves;
import br.edu.monopoly.domain.command.GanharDinheiroCommand;
import br.edu.monopoly.domain.event.TipoEvento;
import br.edu.monopoly.domain.exception.SaldoInsuficienteException;
import br.edu.monopoly.domain.factory.ConfiguracaoTabuleiroPadrao;
import br.edu.monopoly.domain.factory.TabuleiroBuilder;
import br.edu.monopoly.domain.model.Dado;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.PropostaNegociacao;
import br.edu.monopoly.domain.model.Tabuleiro;
import org.junit.jupiter.api.Test;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JogoFacadeTest {

    private static Dado dadoSequencial(Integer... valores) {
        Deque<Integer> fila = new ArrayDeque<>(List.of(valores));
        return () -> {
            if (fila.isEmpty()) {
                throw new IllegalStateException("Acabaram as rolagens configuradas no dado de teste.");
            }
            return fila.removeFirst();
        };
    }

    @Test
    void deveConfigurarTabuleiroPadraoDe18CasasEEmitirInicioPartida() {
        JogoFacade facade = new JogoFacade();
        LogPartidaObserver log = new LogPartidaObserver();
        facade.registrarObserver(log);

        facade.configurarPartida(List.of("Alice", "Bob", "Carlos"));

        assertEquals(ConfiguracaoTabuleiroPadrao.TOTAL_CASAS_PADRAO, facade.getTabuleiro().getTotalCasas());
        assertEquals(18, facade.getTabuleiro().getTotalCasas());
        assertTrue(facade.getEstadoAtual().partidaConfigurada());
        assertFalse(facade.isJogoEncerrado());
        assertEquals(1, log.getEventosPorTipo(TipoEvento.INICIO_PARTIDA).size());
        assertEquals("Alice", facade.getEstadoAtual().jogadorAtual().getNome());
    }

    @Test
    void deveExecutarTurnosCompletosDisparandoMovimentacaoCompraMelhoriaAluguelEVolta() {
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                       // 0
                .adicionarTerreno("Rua A", 300.0, 60.0, 100.0, 40.0)  // 1
                .adicionarCasaDescanso("Descanso")                    // 2
                .construir();

        // Turno 1 (Alice): rola 1 -> compra Rua A -> constrói melhoria (aluguel = 100)
        // Turno 2 (Bob): rola 1 -> para em Rua A e paga R$ 100 para Alice
        // Turno 3 (Alice): rola 3 -> completa 1 volta (+200) e para em Rua A (própria)
        JogoFacade facade = new JogoFacade(dadoSequencial(1, 1, 3), tabuleiro);
        LogPartidaObserver log = new LogPartidaObserver();
        facade.registrarObserver(log);
        facade.configurarPartida(List.of("Alice", "Bob"));

        facade.executarTurnoAtual();
        assertTrue(facade.podeComprarPropriedadeAtual());
        facade.comprarPropriedadeAtual();
        Terreno ruaA = (Terreno) tabuleiro.getCasa(1);
        facade.construirMelhoria(ruaA);
        facade.encerrarTurno();

        // Bob joga
        facade.executarTurnoAtual();
        facade.encerrarTurno();

        // Alice joga e completa 1 volta
        facade.executarTurnoAtual();

        assertEquals(1, log.getEventosPorTipo(TipoEvento.COMPRA_PROPRIEDADE).size());
        assertEquals(1, log.getEventosPorTipo(TipoEvento.MELHORIA_CONSTRUIDA).size());
        assertEquals(1, log.getEventosPorTipo(TipoEvento.PAGAMENTO_ALUGUEL).size());
        assertEquals(1, log.getEventosPorTipo(TipoEvento.VOLTA_COMPLETA).size());
        assertEquals(3, log.getEventosPorTipo(TipoEvento.MOVIMENTACAO).size());
        assertEquals(1400.0, facade.getEstadoAtual().jogadores().get(0).getSaldo()); // 1500 - 300 - 100 + 100 + 200
        assertEquals(1400.0, facade.getEstadoAtual().jogadores().get(1).getSaldo()); // 1500 - 100
        assertEquals(2, facade.getEstadoAtual().rodadaAtual());
    }

    @Test
    void deveEmitirEventosDeSorteRevesEPrisao() {
        BaralhoSorteReves baralho = new BaralhoSorteReves(List.of(
                new GanharDinheiroCommand("Bônus surpresa", 150.0)
        ));
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                      // 0
                .adicionarCasaPrisao("Prisão")                       // 1
                .adicionarCasaSorteReves("Sorte ou Revés", baralho)  // 2
                .adicionarCasaVaParaPrisao("Vá para a Prisão", 50.0) // 3
                .construir();

        // Turno 1 (Alice): rola 2 -> Sorte/Revés (+150)
        // Turno 2 (Bob): rola 3 -> Vá para a Prisão
        // Turno 3 (Alice): rola 1 -> sem efeito
        // Turno 4 (Bob): tenta jogar preso (permanece 1/2)
        JogoFacade facade = new JogoFacade(dadoSequencial(2, 3, 1, 4), tabuleiro);
        LogPartidaObserver log = new LogPartidaObserver();
        facade.registrarObserver(log);
        facade.configurarPartida(List.of("Alice", "Bob"));

        facade.executarTurnoAtual();
        facade.executarTurnoAtual(); // avança automaticamente para Bob
        facade.executarTurnoAtual(); // avança automaticamente para Alice
        facade.executarTurnoAtual(); // Bob permanece preso

        assertEquals(1, log.getEventosPorTipo(TipoEvento.CARTA_SORTE_REVES).size());
        assertEquals(2, log.getEventosPorTipo(TipoEvento.PRISAO).size());
        assertEquals(1650.0, facade.getEstadoAtual().jogadores().get(0).getSaldo());
        assertTrue(facade.getEstadoAtual().jogadores().get(1).estaPreso());
    }

    @Test
    void deveEmitirEventoDeNegociacao() {
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                      // 0
                .adicionarTerreno("Rua A", 300.0, 50.0, 100.0, 25.0) // 1
                .adicionarCasaDescanso("Descanso")                   // 2
                .construir();

        JogoFacade facade = new JogoFacade(dadoSequencial(1), tabuleiro);
        LogPartidaObserver log = new LogPartidaObserver();
        facade.registrarObserver(log);
        facade.configurarPartida(List.of("Alice", "Bob"));

        facade.executarTurnoAtual();
        facade.comprarPropriedadeAtual();

        Jogador alice = facade.getEstadoAtual().jogadores().get(0);
        Jogador bob = facade.getEstadoAtual().jogadores().get(1);
        Terreno ruaA = (Terreno) tabuleiro.getCasa(1);

        facade.proporNegociacao(new PropostaNegociacao(
                alice, bob, 0.0, 400.0, List.of(ruaA), List.of()
        ));

        assertEquals(bob, ruaA.getProprietario());
        assertEquals(1600.0, alice.getSaldo());
        assertEquals(1100.0, bob.getSaldo());
        assertEquals(1, log.getEventosPorTipo(TipoEvento.NEGOCIACAO).size());
    }

    @Test
    void deveEmitirFalenciaFimDeJogoEGerarResumoFinal() {
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                       // 0
                .adicionarTerreno("Rua A", 300.0, 50.0, 100.0, 25.0)  // 1
                .adicionarCasaImposto("Super Imposto", 2000.0)        // 2
                .construir();

        // Alice compra Rua A (saldo 1200) -> Bob cai no Super Imposto (2000 > 1500) e fale
        JogoFacade facade = new JogoFacade(dadoSequencial(1, 2), tabuleiro);
        LogPartidaObserver log = new LogPartidaObserver();
        facade.registrarObserver(log);
        facade.configurarPartida(List.of("Alice", "Bob"));

        facade.executarTurnoAtual();
        facade.comprarPropriedadeAtual();
        facade.encerrarTurno();

        facade.executarTurnoAtual();

        assertTrue(facade.isJogoEncerrado());
        assertEquals(1, log.getEventosPorTipo(TipoEvento.FALENCIA).size());
        assertEquals(1, log.getEventosPorTipo(TipoEvento.FIM_JOGO).size());

        LogPartidaObserver.ResumoPartida resumo = log.gerarResumo();
        assertEquals("Alice", resumo.nomeVencedor());
        assertEquals(1500.0, resumo.patrimonioTotalVencedor()); // 1200 saldo + 300 Rua A
        assertEquals(2, resumo.turnosJogados());
        assertEquals(1, resumo.rodadasJogadas());
        assertEquals(1, resumo.totalCompras());
        assertEquals(1, resumo.totalFalencias());
    }

    @Test
    void deveLiquidarBensParaDividaPendenteEEmitirEventoLiquidacao() {
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                      // 0
                .adicionarTerreno("Rua A", 400.0, 50.0, 100.0, 25.0) // 1
                .adicionarCasaImposto("Imposto Alto", 1200.0)        // 2
                .construir();

        // Turno 1 (Alice): compra Rua A (saldo 1100, liquidação = 200 -> total 1300)
        // Turno 2 (Bob): cai na Rua A (aluguel 50 -> Alice fica com 1150, total = 1350)
        // Turno 3 (Alice): cai em Imposto Alto (1200 > 1150, mas 1150 + 200 >= 1200) -> liquida Rua A e paga!
        JogoFacade facade = new JogoFacade(dadoSequencial(1, 1, 1), tabuleiro);
        LogPartidaObserver log = new LogPartidaObserver();
        facade.registrarObserver(log);
        facade.configurarPartida(List.of("Alice", "Bob"));

        facade.executarTurnoAtual();
        facade.comprarPropriedadeAtual();
        facade.encerrarTurno();

        facade.executarTurnoAtual();
        facade.encerrarTurno();

        assertThrows(SaldoInsuficienteException.class, facade::executarTurnoAtual);
        assertTrue(facade.temDividaPendente());

        facade.liquidarBensParaDividaPendente();

        assertFalse(facade.temDividaPendente());
        assertFalse(facade.isJogoEncerrado());
        assertEquals(1, log.getEventosPorTipo(TipoEvento.LIQUIDACAO_BEM).size());
        assertEquals(1, log.getEventosPorTipo(TipoEvento.IMPOSTO_PAGO).size());
        assertEquals(150.0, facade.getEstadoAtual().jogadores().get(0).getSaldo()); // 1150 + 200 - 1200
    }
}