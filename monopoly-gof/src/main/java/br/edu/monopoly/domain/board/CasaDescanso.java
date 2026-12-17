package br.edu.monopoly.domain.board;

import br.edu.monopoly.domain.model.Jogador;

import java.util.Objects;

public class CasaDescanso extends Casa {

    public CasaDescanso(String nome) {
        super(nome);
    }

    @Override
    public void aoParar(Jogador jogador) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        // Não produz efeitos financeiros.
    }
}