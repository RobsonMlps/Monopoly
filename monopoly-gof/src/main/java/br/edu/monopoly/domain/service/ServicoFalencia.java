package br.edu.monopoly.domain.service;

import br.edu.monopoly.domain.board.Propriedade;
import br.edu.monopoly.domain.exception.SaldoInsuficienteException;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;
import br.edu.monopoly.domain.state.EstadoFalido;

import java.util.Objects;

public class ServicoFalencia {

    private static final double EPSILON = 1e-9;

    public double calcularValorLiquidacaoTotal(Jogador jogador, Tabuleiro tabuleiro) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        Objects.requireNonNull(tabuleiro, "O tabuleiro não pode ser nulo.");

        double total = 0.0;
        for (Propriedade propriedade : tabuleiro.getPropriedadesDoJogador(jogador)) {
            total += propriedade.getValorLiquidacao();
        }
        return total;
    }

    public boolean deveFalir(Jogador jogador, double valorDivida, Tabuleiro tabuleiro) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        Objects.requireNonNull(tabuleiro, "O tabuleiro não pode ser nulo.");
        if (valorDivida <= 0) {
            throw new IllegalArgumentException("O valor da dívida deve ser positivo.");
        }

        double recursosTotais = jogador.getSaldo() + calcularValorLiquidacaoTotal(jogador, tabuleiro);
        return (recursosTotais + EPSILON) < valorDivida;
    }

    /**
     * Processa uma obrigação financeira:
     * - Retorna {@code false} se o pagamento foi concluído com o saldo atual.
     * - Retorna {@code true} se o jogador faliu (saldo + bens líquidos não cobrem a dívida).
     * - Lança {@link SaldoInsuficienteException} se o jogador não tem saldo imediato,
     *   mas consegue cobrir a dívida vendendo melhorias ou propriedades.
     */
    public boolean processarPagamentoOuFalencia(Jogador devedor,
                                                Jogador credor,
                                                double valorDivida,
                                                Tabuleiro tabuleiro) {
        Objects.requireNonNull(devedor, "O devedor não pode ser nulo.");
        Objects.requireNonNull(tabuleiro, "O tabuleiro não pode ser nulo.");
        if (valorDivida <= 0) {
            throw new IllegalArgumentException("O valor da dívida deve ser positivo.");
        }
        if (devedor.estaFalido()) {
            throw new IllegalStateException("O jogador já está falido.");
        }
        if (devedor.equals(credor)) {
            throw new IllegalArgumentException("O devedor não pode ser credor de si mesmo.");
        }

        if (devedor.getSaldo() >= valorDivida) {
            devedor.debitar(valorDivida);
            if (credor != null && !credor.estaFalido()) {
                credor.creditar(valorDivida);
            }
            return false;
        }

        if (deveFalir(devedor, valorDivida, tabuleiro)) {
            declararFalencia(devedor, credor, tabuleiro);
            return true;
        }

        throw new SaldoInsuficienteException(devedor.getSaldo(), valorDivida);
    }

    public void declararFalencia(Jogador devedor, Jogador credor, Tabuleiro tabuleiro) {
        Objects.requireNonNull(devedor, "O devedor não pode ser nulo.");
        Objects.requireNonNull(tabuleiro, "O tabuleiro não pode ser nulo.");
        if (devedor.estaFalido()) {
            throw new IllegalStateException("O jogador já está falido.");
        }
        if (devedor.equals(credor)) {
            throw new IllegalArgumentException("O devedor não pode ser credor de si mesmo.");
        }

        double saldoRestante = devedor.getSaldo();
        if (saldoRestante > 0) {
            devedor.debitar(saldoRestante);
            if (credor != null && !credor.estaFalido()) {
                credor.creditar(saldoRestante);
            }
        }

        for (Propriedade propriedade : tabuleiro.getPropriedadesDoJogador(devedor)) {
            propriedade.liberarPropriedade();
        }

        devedor.definirEstado(new EstadoFalido());
    }
}