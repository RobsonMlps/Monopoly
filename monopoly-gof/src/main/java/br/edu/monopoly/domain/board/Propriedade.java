package br.edu.monopoly.domain.board;

import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.strategy.CalculoAluguelStrategy;

import java.util.Objects;

public abstract class Propriedade extends Casa {

    public static final int NIVEL_MAXIMO_MELHORIA = 4;

    private final double valorCompra;
    private final double aluguelBase;
    private final double custoMelhoria;
    private final CalculoAluguelStrategy estrategiaAluguel;

    private Jogador proprietario;
    private int nivelMelhoria;

    protected Propriedade(String nome,
                          double valorCompra,
                          double aluguelBase,
                          double custoMelhoria,
                          CalculoAluguelStrategy estrategiaAluguel) {
        super(nome);
        if (valorCompra <= 0) {
            throw new IllegalArgumentException("O valor de compra deve ser positivo.");
        }
        if (aluguelBase < 0) {
            throw new IllegalArgumentException("O aluguel base não pode ser negativo.");
        }
        if (custoMelhoria < 0) {
            throw new IllegalArgumentException("O custo de melhoria não pode ser negativo.");
        }
        this.valorCompra = valorCompra;
        this.aluguelBase = aluguelBase;
        this.custoMelhoria = custoMelhoria;
        this.estrategiaAluguel = Objects.requireNonNull(estrategiaAluguel, "A estratégia de aluguel não pode ser nula.");
        this.proprietario = null;
        this.nivelMelhoria = 0;
    }

    public void comprar(Jogador comprador) {
        Objects.requireNonNull(comprador, "O comprador não pode ser nulo.");
        if (!isDisponivelParaCompra()) {
            throw new IllegalStateException("A propriedade '" + getNome() + "' já possui proprietário.");
        }
        comprador.debitar(valorCompra);
        this.proprietario = comprador;
    }

    public void construirMelhoria() {
        if (!permiteMelhoria()) {
            throw new IllegalStateException("A propriedade '" + getNome() + "' não permite melhorias.");
        }
        if (isDisponivelParaCompra()) {
            throw new IllegalStateException("A propriedade precisa ter um proprietário para receber melhorias.");
        }
        if (nivelMelhoria >= NIVEL_MAXIMO_MELHORIA) {
            throw new IllegalStateException(
                    "A propriedade '" + getNome() + "' já atingiu o nível máximo de melhoria (" + NIVEL_MAXIMO_MELHORIA + ").");
        }
        proprietario.debitar(custoMelhoria);
        this.nivelMelhoria++;
    }

    public double calcularAluguel(int valorDados) {
        return estrategiaAluguel.calcular(this, valorDados);
    }

    @Override
    public void aoParar(Jogador jogador) {
        aoParar(jogador, 0);
    }

    @Override
    public void aoParar(Jogador jogador, int valorDados) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        if (isDisponivelParaCompra() || proprietario.equals(jogador)) {
            return;
        }
        double valorAluguel = calcularAluguel(valorDados);
        if (valorAluguel > 0) {
            // Debita antes de creditar para manter a operação atômica em caso de SaldoInsuficienteException.
            jogador.debitar(valorAluguel);
            proprietario.creditar(valorAluguel);
        }
    }

    public abstract boolean permiteMelhoria();

    public boolean isDisponivelParaCompra() {
        return proprietario == null;
    }

    public double getValorCompra() {
        return valorCompra;
    }

    public double getAluguelBase() {
        return aluguelBase;
    }

    public double getCustoMelhoria() {
        return custoMelhoria;
    }

    public Jogador getProprietario() {
        return proprietario;
    }

    public int getNivelMelhoria() {
        return nivelMelhoria;
    }

    public CalculoAluguelStrategy getEstrategiaAluguel() {
        return estrategiaAluguel;
    }
}