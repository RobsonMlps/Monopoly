package br.edu.monopoly.domain.model;

import br.edu.monopoly.domain.board.Casa;
import br.edu.monopoly.domain.exception.SaldoInsuficienteException;
import br.edu.monopoly.domain.state.EstadoAtivo;
import br.edu.monopoly.domain.state.EstadoFalido;
import br.edu.monopoly.domain.state.EstadoJogador;
import br.edu.monopoly.domain.state.EstadoPreso;

import java.util.Objects;
import java.util.Optional;

public class Jogador {

    private final String nome;
    private final String peao;
    private double saldo;
    private int posicaoAtual;
    private EstadoJogador estado;
    private int cartasSairLivrePrisao;

    public Jogador(String nome, String peao, double saldoInicial) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do jogador não pode ser vazio.");
        }
        if (peao == null || peao.isBlank()) {
            throw new IllegalArgumentException("O peão do jogador não pode ser vazio.");
        }
        if (saldoInicial < 0) {
            throw new IllegalArgumentException("O saldo inicial não pode ser negativo.");
        }
        this.nome = nome;
        this.peao = peao;
        this.saldo = saldoInicial;
        this.posicaoAtual = 0;
        this.estado = new EstadoAtivo();
        this.cartasSairLivrePrisao = 0;
    }

    public void creditar(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor a creditar deve ser positivo.");
        }
        this.saldo += valor;
    }

    public void debitar(double valor) {
        if (valor <= 0) {
            throw new IllegalArgumentException("O valor a debitar deve ser positivo.");
        }
        if (this.saldo < valor) {
            throw new SaldoInsuficienteException(this.saldo, valor);
        }
        this.saldo -= valor;
    }

    public int mover(int passos, int totalCasas) {
        if (passos <= 0) {
            throw new IllegalArgumentException("A quantidade de passos deve ser positiva.");
        }
        if (totalCasas <= 0) {
            throw new IllegalArgumentException("O total de casas do tabuleiro deve ser positivo.");
        }
        this.posicaoAtual = (this.posicaoAtual + passos) % totalCasas;
        return this.posicaoAtual;
    }

    public void definirPosicao(int novaPosicao) {
        if (novaPosicao < 0) {
            throw new IllegalArgumentException("A posição não pode ser negativa.");
        }
        this.posicaoAtual = novaPosicao;
    }

    public Optional<Casa> jogarTurno(Tabuleiro tabuleiro, int valorDados) {
        return estado.jogarTurno(this, tabuleiro, valorDados);
    }

    public void pagarFianca() {
        estado.pagarFianca(this);
    }

    public void usarCartaSairLivrePrisao() {
        estado.usarCartaSairLivrePrisao(this);
    }

    public void adicionarCartaSairLivrePrisao() {
        this.cartasSairLivrePrisao++;
    }

    public void consumirCartaSairLivrePrisao() {
        if (this.cartasSairLivrePrisao <= 0) {
            throw new IllegalStateException("O jogador não possui carta para sair livre da prisão.");
        }
        this.cartasSairLivrePrisao--;
    }

    public void definirEstado(EstadoJogador novoEstado) {
        this.estado = Objects.requireNonNull(novoEstado, "O estado do jogador não pode ser nulo.");
    }

    public boolean estaPreso() {
        return estado instanceof EstadoPreso;
    }

    public boolean estaFalido() {
        return estado instanceof EstadoFalido;
    }

    public String getNome() {
        return nome;
    }

    public String getPeao() {
        return peao;
    }

    public double getSaldo() {
        return saldo;
    }

    public int getPosicaoAtual() {
        return posicaoAtual;
    }

    public EstadoJogador getEstado() {
        return estado;
    }

    public int getQuantidadeCartasSairLivrePrisao() {
        return cartasSairLivrePrisao;
    }

    public boolean possuiCartaSairLivrePrisao() {
        return cartasSairLivrePrisao > 0;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Jogador jogador)) return false;
        return Objects.equals(nome, jogador.nome) && Objects.equals(peao, jogador.peao);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nome, peao);
    }
}