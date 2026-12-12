package br.edu.monopoly.domain.board;

import br.edu.monopoly.domain.model.Jogador;

public class CasaNeutra extends Casa {

    public CasaNeutra(String nome) {
        super(nome);
    }

    @Override
    public void aoParar(Jogador jogador) {
        // Casa temporária da Etapa 1: não aplica efeitos financeiros.
    }
}