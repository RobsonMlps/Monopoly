package br.edu.monopoly.domain.board;

import br.edu.monopoly.domain.strategy.AluguelPorDadosStrategy;
import br.edu.monopoly.domain.strategy.CalculoAluguelStrategy;

public class Empresa extends Propriedade {

    public Empresa(String nome, double valorCompra, double fatorMultiplicador) {
        this(nome, valorCompra, new AluguelPorDadosStrategy(fatorMultiplicador));
    }

    public Empresa(String nome, double valorCompra, CalculoAluguelStrategy estrategiaAluguel) {
        super(nome, valorCompra, 0.0, 0.0, estrategiaAluguel);
    }

    @Override
    public boolean permiteMelhoria() {
        return false;
    }
}