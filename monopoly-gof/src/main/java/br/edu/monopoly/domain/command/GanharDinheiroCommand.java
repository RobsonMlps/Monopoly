package br.edu.monopoly.domain.command;

import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;

import java.util.Objects;

public class GanharDinheiroCommand implements CartaCommand {

    private final String descricao;
    private final double valor;

    public GanharDinheiroCommand(String descricao, double valor) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("A descrição da carta não pode ser vazia.");
        }
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor da recompensa deve ser positivo.");
        }
        this.descricao = descricao;
        this.valor = valor;
    }

    @Override
    public void executar(Jogador jogador, Tabuleiro tabuleiro) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        jogador.creditar(valor);
    }

    @Override
    public String getDescricao() {
        return descricao;
    }

    public double getValor() {
        return valor;
    }
}