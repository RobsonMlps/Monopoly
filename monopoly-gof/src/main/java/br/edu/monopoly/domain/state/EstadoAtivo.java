package br.edu.monopoly.domain.state;

import br.edu.monopoly.domain.board.Casa;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;

import java.util.Objects;
import java.util.Optional;

public class EstadoAtivo implements EstadoJogador {

    @Override
    public Optional<Casa> jogarTurno(Jogador jogador, Tabuleiro tabuleiro, int valorDados) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        Objects.requireNonNull(tabuleiro, "O tabuleiro não pode ser nulo.");
        Casa casaDestino = tabuleiro.moverJogador(jogador, valorDados);
        return Optional.of(casaDestino);
    }

    @Override
    public void pagarFianca(Jogador jogador) {
        throw new IllegalStateException("O jogador não está preso para pagar fiança.");
    }

    @Override
    public void usarCartaSairLivrePrisao(Jogador jogador) {
        throw new IllegalStateException("O jogador não está preso para usar a carta de saída livre.");
    }

    @Override
    public String getNomeEstado() {
        return "ATIVO";
    }
}