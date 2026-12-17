package br.edu.monopoly.domain.board;

import br.edu.monopoly.domain.model.Jogador;

import java.util.Objects;

public class CasaPrisao extends Casa {

    public CasaPrisao(String nome) {
        super(nome);
    }

    @Override
    public void aoParar(Jogador jogador) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        // Parar aqui naturalmente significa "apenas visitando", sem penalidade.
    }
}