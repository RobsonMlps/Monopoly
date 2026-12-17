package br.edu.monopoly.domain.command;

import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;

import java.util.Objects;

public class MoverParaCasaCommand implements CartaCommand {

    private final String descricao;
    private final int posicaoDestino;
    private final boolean pagarBonusAoPassarInicio;

    public MoverParaCasaCommand(String descricao, int posicaoDestino) {
        this(descricao, posicaoDestino, true);
    }

    public MoverParaCasaCommand(String descricao, int posicaoDestino, boolean pagarBonusAoPassarInicio) {
        if (descricao == null || descricao.isBlank()) {
            throw new IllegalArgumentException("A descrição da carta não pode ser vazia.");
        }
        if (posicaoDestino < 0) {
            throw new IllegalArgumentException("A posição de destino não pode ser negativa.");
        }
        this.descricao = descricao;
        this.posicaoDestino = posicaoDestino;
        this.pagarBonusAoPassarInicio = pagarBonusAoPassarInicio;
    }

    @Override
    public void executar(Jogador jogador, Tabuleiro tabuleiro) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        Objects.requireNonNull(tabuleiro, "O tabuleiro não pode ser nulo.");
        tabuleiro.moverJogadorPara(jogador, posicaoDestino, pagarBonusAoPassarInicio);
    }

    @Override
    public String getDescricao() {
        return descricao;
    }

    public int getPosicaoDestino() {
        return posicaoDestino;
    }

    public boolean isPagarBonusAoPassarInicio() {
        return pagarBonusAoPassarInicio;
    }
}