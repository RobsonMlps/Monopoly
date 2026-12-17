package br.edu.monopoly.ui;

import br.edu.monopoly.application.JogoFacade;
import br.edu.monopoly.application.LogPartidaObserver;

import java.util.List;

public class Main {

    private static final int MAX_TURNOS_SIMULACAO = 1000;

    public static void main(String[] args) {
        JogoFacade facade = new JogoFacade();
        LogPartidaObserver logObserver = new LogPartidaObserver();

        facade.registrarObserver(logObserver);
        facade.registrarObserver(evento ->
                System.out.printf("[R%02d | T%03d | %-19s] %s%n",
                        evento.rodada(), evento.turno(), evento.tipo(), evento.mensagem())
        );

        facade.configurarPartida(List.of("Alice", "Bob", "Carlos"));

        while (!facade.isJogoEncerrado() && facade.getEstadoAtual().turnoAtual() < MAX_TURNOS_SIMULACAO) {
            if (facade.estaJogadorAtualPreso()) {
                if (facade.jogadorAtualPossuiCartaSairLivrePrisao()) {
                    facade.usarCartaSairLivrePrisaoAtual();
                } else if (facade.podePagarFiancaAtual()) {
                    facade.pagarFiancaAtual();
                }
            }

            try {
                facade.executarTurnoAtual();
            } catch (IllegalStateException ex) {
                if (facade.temDividaPendente()) {
                    facade.liquidarBensParaDividaPendente();
                } else {
                    throw ex;
                }
            }

            if (!facade.isJogoEncerrado() && facade.podeComprarPropriedadeAtual()) {
                facade.comprarPropriedadeAtual();
            }

            if (!facade.isJogoEncerrado()) {
                facade.tentarConstruirMelhoriaNaCasaAtual();
                facade.encerrarTurno();
            }
        }

        System.out.println();
        System.out.println(logObserver.gerarResumo().formatar());
    }
}