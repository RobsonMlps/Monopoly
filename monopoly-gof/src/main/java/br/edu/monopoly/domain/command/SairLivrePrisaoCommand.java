package br.edu.monopoly.domain.command;

import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;

import java.util.Objects;

public class SairLivrePrisaoCommand implements CartaCommand {

    private final String descricao;

    public SairLivrePrisaoCommand() {
        this("Saia livre da prisão");
    }

    public SairLivrePrisaoCommand(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("A descrição da carta não pode ser vazia.");
        }
        this.descricao = descricao;
    }

    @Override
    public void executar(Jogador jogador, Tabuleiro tabuleiro) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        jogador.adicionarCartaSairLivrePrisao();
    }

    @Override
    public String getDescricao() {
        return descricao;
    }
}