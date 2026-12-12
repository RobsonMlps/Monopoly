package br.edu.monopoly.domain.model;

import java.util.Objects;
import java.util.random.RandomGenerator;

public class ParDeDados implements Dado {

    private static final int LADOS_DADO = 6;
    private final RandomGenerator randomGenerator;

    public ParDeDados() {
        this(RandomGenerator.getDefault());
    }

    public ParDeDados(RandomGenerator randomGenerator) {
        this.randomGenerator = Objects.requireNonNull(randomGenerator, "RandomGenerator não pode ser nulo.");
    }

    @Override
    public int rolar() {
        int dado1 = randomGenerator.nextInt(1, LADOS_DADO + 1);
        int dado2 = randomGenerator.nextInt(1, LADOS_DADO + 1);
        return dado1 + dado2;
    }
}
