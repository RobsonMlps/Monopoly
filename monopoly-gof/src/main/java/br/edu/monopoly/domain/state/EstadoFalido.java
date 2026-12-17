package br.edu.monopoly.domain.state;

import br.edu.monopoly.domain.board.Casa;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;

import java.util.Optional;

public class EstadoFalido implements EstadoJogador {

    @Override
    public Optional<Casa> jogarTurno(Jogador jogador, Tabuleiro tabuleiro, int valorDados) {
        throw new IllegalStateException("O jogador está falido e não pode mais realizar turnos.");
    }

    @Override
    public void pagarFianca(Jogador jogador) {
        throw new IllegalStateException("O jogador está falido e não pode pagar fiança.");
    }

    @Override
    public void usarCartaSairLivrePrisao(Jogador jogador) {
        throw new IllegalStateException("O jogador está falido e não pode usar carta para sair da prisão.");
    }

    @Override
    public String getNomeEstado() {
        return "FALIDO";
    }
}