package br.edu.monopoly.domain.board;

import br.edu.monopoly.domain.model.Jogador;

import java.util.Objects;

public class CasaImposto extends Casa {

    private final double valorImposto;

    public CasaImposto(String nome, double valorImposto) {
        super(nome);
        if (valorImposto <= 0) {
            throw new IllegalArgumentException("O valor do imposto deve ser positivo.");
        }
        this.valorImposto = valorImposto;
    }

    @Override
    public void aoParar(Jogador jogador) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        jogador.debitar(valorImposto);
    }

    public double getValorImposto() {
        return valorImposto;
    }
}