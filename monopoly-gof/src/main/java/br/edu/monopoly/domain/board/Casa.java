package br.edu.monopoly.domain.board;

import br.edu.monopoly.domain.model.Jogador;

public abstract class Casa {

    private final String nome;

    protected Casa(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome da casa não pode ser vazio.");
        }
        this.nome = nome;
    }

   public abstract void aoParar(Jogador jogador);

    public void aoParar(Jogador jogador, int valorDados) {
    aoParar(jogador);
    }
    public String getNome() {
        return nome;
    }
}