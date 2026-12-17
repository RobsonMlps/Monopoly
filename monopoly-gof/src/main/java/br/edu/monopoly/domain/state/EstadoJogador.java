package br.edu.monopoly.domain.state;

import br.edu.monopoly.domain.board.Casa;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;

import java.util.Optional;

public interface EstadoJogador {

    Optional<Casa> jogarTurno(Jogador jogador, Tabuleiro tabuleiro, int valorDados);

    void pagarFianca(Jogador jogador);

    void usarCartaSairLivrePrisao(Jogador jogador);

    String getNomeEstado();
}