package br.edu.monopoly.domain.board;

import br.edu.monopoly.domain.strategy.AluguelFixoStrategy;
import br.edu.monopoly.domain.strategy.CalculoAluguelStrategy;

public class EstabelecimentoComercial extends Propriedade {

    public EstabelecimentoComercial(String nome,
                                    double valorCompra,
                                    double aluguelBase,
                                    double custoMelhoria,
                                    double bonusPorNivel) {
        this(nome, valorCompra, aluguelBase, custoMelhoria, new AluguelFixoStrategy(bonusPorNivel));
    }

    public EstabelecimentoComercial(String nome,
                                    double valorCompra,
                                    double aluguelBase,
                                    double custoMelhoria,
                                    CalculoAluguelStrategy estrategiaAluguel) {
        super(nome, valorCompra, aluguelBase, custoMelhoria, estrategiaAluguel);
        if (aluguelBase <= 0) {
            throw new IllegalArgumentException("O aluguel base do estabelecimento deve ser positivo.");
        }
        if (custoMelhoria <= 0) {
            throw new IllegalArgumentException("O custo de melhoria do estabelecimento deve ser positivo.");
        }
    }

    @Override
    public boolean permiteMelhoria() {
        return true;
    }
}