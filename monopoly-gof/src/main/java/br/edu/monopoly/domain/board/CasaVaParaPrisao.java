package br.edu.monopoly.domain.board;

import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;
import br.edu.monopoly.domain.state.EstadoPreso;

import java.util.Objects;

public class CasaVaParaPrisao extends Casa {

    private final double valorFianca;

    public CasaVaParaPrisao(String nome) {
        this(nome, EstadoPreso.VALOR_FIANCA_PADRAO);
    }

    public CasaVaParaPrisao(String nome, double valorFianca) {
        super(nome);
        if (valorFianca <= 0) {
            throw new IllegalArgumentException("O valor da fiança deve ser positivo.");
        }
        this.valorFianca = valorFianca;
    }

    @Override
    public void aoParar(Jogador jogador) {
        throw new IllegalStateException("É necessário informar o tabuleiro para enviar o jogador para a prisão.");
    }

    @Override
    public void aoParar(Jogador jogador, int valorDados, Tabuleiro tabuleiro) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        Objects.requireNonNull(tabuleiro, "O tabuleiro não pode ser nulo.");

        int posicaoPrisao = tabuleiro.getPosicaoPrisao();
        jogador.definirPosicao(posicaoPrisao);
        jogador.definirEstado(new EstadoPreso(valorFianca));
    }

    public double getValorFianca() {
        return valorFianca;
    }
}