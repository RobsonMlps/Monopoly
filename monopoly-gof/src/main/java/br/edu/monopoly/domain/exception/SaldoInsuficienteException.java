package br.edu.monopoly.domain.exception;

public class SaldoInsuficienteException extends IllegalStateException {

    private final double saldoAtual;
    private final double valorNecessario;

    public SaldoInsuficienteException(double saldoAtual, double valorNecessario) {
        super("Saldo insuficiente. Disponível: " + saldoAtual + ", necessário: " + valorNecessario + ".");
        this.saldoAtual = saldoAtual;
        this.valorNecessario = valorNecessario;
    }

    public double getSaldoAtual() {
        return saldoAtual;
    }

    public double getValorNecessario() {
        return valorNecessario;
    }
}