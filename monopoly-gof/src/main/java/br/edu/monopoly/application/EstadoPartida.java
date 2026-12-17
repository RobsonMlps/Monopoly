package br.edu.monopoly.application;

import br.edu.monopoly.domain.board.Casa;
import br.edu.monopoly.domain.model.Jogador;

import java.util.List;

public record EstadoPartida(
        boolean partidaConfigurada,
        boolean jogoEncerrado,
        int turnoAtual,
        int rodadaAtual,
        Jogador jogadorAtual,
        Casa casaAtual,
        Jogador vencedor,
        List<Jogador> jogadores,
        List<Jogador> jogadoresAtivos
) {
}