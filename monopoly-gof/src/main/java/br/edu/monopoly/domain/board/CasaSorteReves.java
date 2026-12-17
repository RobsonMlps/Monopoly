package br.edu.monopoly.domain.board;

import br.edu.monopoly.domain.command.BaralhoSorteReves;
import br.edu.monopoly.domain.command.CartaCommand;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;

import java.util.Objects;

public class CasaSorteReves extends Casa {

    private final BaralhoSorteReves baralho;
    private CartaCommand ultimaCartaSacada;

    public CasaSorteReves(String nome, BaralhoSorteReves baralho) {
        super(nome);
        this.baralho = Objects.requireNonNull(baralho, "O baralho não pode ser nulo.");
    }

    @Override
    public void aoParar(Jogador jogador) {
        throw new IllegalStateException("É necessário informar o tabuleiro para executar uma carta de Sorte ou Revés.");
    }

    @Override
    public void aoParar(Jogador jogador, int valorDados, Tabuleiro tabuleiro) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        Objects.requireNonNull(tabuleiro, "O tabuleiro não pode ser nulo.");

        CartaCommand carta = baralho.sacar();
        this.ultimaCartaSacada = carta;
        carta.executar(jogador, tabuleiro);
    }

    public BaralhoSorteReves getBaralho() {
        return baralho;
    }

    public CartaCommand getUltimaCartaSacada() {
    return ultimaCartaSacada;
    }
}