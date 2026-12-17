package br.edu.monopoly.domain.state;

import br.edu.monopoly.domain.board.Casa;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;

import java.util.Objects;
import java.util.Optional;

public class EstadoPreso implements EstadoJogador {

    public static final int MAX_RODADAS_PRESO = 2;
    public static final double VALOR_FIANCA_PADRAO = 50.0;

    private final double valorFianca;
    private int rodadasCumpridas;

    public EstadoPreso() {
        this(VALOR_FIANCA_PADRAO);
    }

    public EstadoPreso(double valorFianca) {
        if (valorFianca <= 0) {
            throw new IllegalArgumentException("O valor da fiança deve ser positivo.");
        }
        this.valorFianca = valorFianca;
        this.rodadasCumpridas = 0;
    }

    @Override
    public Optional<Casa> jogarTurno(Jogador jogador, Tabuleiro tabuleiro, int valorDados) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        rodadasCumpridas++;
        if (rodadasCumpridas >= MAX_RODADAS_PRESO) {
            jogador.definirEstado(new EstadoAtivo());
        }
        return Optional.empty();
    }

    @Override
    public void pagarFianca(Jogador jogador) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        // Débito ocorre antes da troca de estado para manter a operação atômica.
        jogador.debitar(valorFianca);
        jogador.definirEstado(new EstadoAtivo());
    }

    @Override
    public void usarCartaSairLivrePrisao(Jogador jogador) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        jogador.consumirCartaSairLivrePrisao();
        jogador.definirEstado(new EstadoAtivo());
    }

    @Override
    public String getNomeEstado() {
        return "PRESO";
    }

    public double getValorFianca() {
        return valorFianca;
    }

    public int getRodadasCumpridas() {
        return rodadasCumpridas;
    }
}