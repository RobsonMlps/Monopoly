package br.edu.monopoly.domain.strategy;

import br.edu.monopoly.domain.board.Propriedade;

@FunctionalInterface
public interface CalculoAluguelStrategy {
    double calcular(Propriedade propriedade, int valorDados);
}