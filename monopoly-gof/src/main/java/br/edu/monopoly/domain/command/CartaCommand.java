package br.edu.monopoly.domain.command;

import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;

@FunctionalInterface
public interface CartaCommand {

    void executar(Jogador jogador, Tabuleiro tabuleiro);

    default String getDescricao() {
        return "Carta de Sorte ou Revés";
    }
}