package br.edu.monopoly.domain.board;

import br.edu.monopoly.domain.model.Jogador;

public class CasaInicio extends Casa {

    private final double valorBonus;

    public CasaInicio(String nome, double valorBonus) {
        super(nome);
        if (valorBonus <= 0) {
            throw new IllegalArgumentException("O bônus da casa inicial deve ser positivo.");
        }
        this.valorBonus = valorBonus;
    }

    public void concederBonus(Jogador jogador) {
        jogador.creditar(valorBonus);
    }

    @Override
    public void aoParar(Jogador jogador) {
        concederBonus(jogador);
    }

    public double getValorBonus() {
        return valorBonus;
    }
}