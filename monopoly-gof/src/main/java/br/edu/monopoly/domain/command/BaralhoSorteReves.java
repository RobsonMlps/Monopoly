package br.edu.monopoly.domain.command;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Random;
import java.util.random.RandomGenerator;

public class BaralhoSorteReves {

    private final Deque<CartaCommand> cartas;

    public BaralhoSorteReves(List<CartaCommand> cartasIniciais) {
        Objects.requireNonNull(cartasIniciais, "A lista de cartas não pode ser nula.");
        if (cartasIniciais.isEmpty()) {
            throw new IllegalArgumentException("O baralho deve conter pelo menos uma carta.");
        }
        for (CartaCommand carta : cartasIniciais) {
            Objects.requireNonNull(carta, "O baralho não pode conter cartas nulas.");
        }
        this.cartas = new ArrayDeque<>(cartasIniciais);
    }

    public CartaCommand sacar() {
        CartaCommand carta = cartas.pollFirst();
        cartas.addLast(carta);
        return carta;
    }

    public void embaralhar() {
        embaralhar(RandomGenerator.getDefault());
    }

    public void embaralhar(RandomGenerator randomGenerator) {
        Objects.requireNonNull(randomGenerator, "RandomGenerator não pode ser nulo.");
        List<CartaCommand> listaTemp = new ArrayList<>(cartas);
        Collections.shuffle(listaTemp, Random.from(randomGenerator));
        cartas.clear();
        cartas.addAll(listaTemp);
    }

    public int getQuantidadeCartas() {
        return cartas.size();
    }
}