package br.edu.monopoly.domain.strategy;

import br.edu.monopoly.domain.board.Propriedade;

import java.util.Objects;

public class AluguelFixoStrategy implements CalculoAluguelStrategy {

    private final double bonusPorNivel;

    public AluguelFixoStrategy(double bonusPorNivel) {
        if (bonusPorNivel < 0) {
            throw new IllegalArgumentException("O bônus por nível não pode ser negativo.");
        }
        this.bonusPorNivel = bonusPorNivel;
    }

    @Override
    public double calcular(Propriedade propriedade, int valorDados) {
        Objects.requireNonNull(propriedade, "A propriedade não pode ser nula.");
        return propriedade.getAluguelBase() + (propriedade.getNivelMelhoria() * bonusPorNivel);
    }

    public double getBonusPorNivel() {
        return bonusPorNivel;
    }
}