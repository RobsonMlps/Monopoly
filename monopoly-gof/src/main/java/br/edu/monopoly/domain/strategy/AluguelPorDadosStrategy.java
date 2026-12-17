package br.edu.monopoly.domain.strategy;

import br.edu.monopoly.domain.board.Propriedade;

import java.util.Objects;

public class AluguelPorDadosStrategy implements CalculoAluguelStrategy {

    private final double fatorMultiplicador;

    public AluguelPorDadosStrategy(double fatorMultiplicador) {
        if (fatorMultiplicador <= 0) {
            throw new IllegalArgumentException("O fator multiplicador deve ser positivo.");
        }
        this.fatorMultiplicador = fatorMultiplicador;
    }

    @Override
    public double calcular(Propriedade propriedade, int valorDados) {
        Objects.requireNonNull(propriedade, "A propriedade não pode ser nula.");
        if (valorDados <= 0) {
            throw new IllegalArgumentException(
                    "O valor dos dados deve ser positivo para calcular o aluguel da empresa.");
        }
        return valorDados * fatorMultiplicador;
    }

    public double getFatorMultiplicador() {
        return fatorMultiplicador;
    }
}