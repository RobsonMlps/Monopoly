package br.edu.monopoly.domain.factory;

import br.edu.monopoly.domain.board.Casa;
import br.edu.monopoly.domain.model.Tabuleiro;
import br.edu.monopoly.domain.command.BaralhoSorteReves;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class TabuleiroBuilder {

    private final CasaFactory casaFactory;
    private final List<Casa> casas;

    public TabuleiroBuilder() {
        this(new CasaFactory());
    }

    public TabuleiroBuilder(CasaFactory casaFactory) {
        this.casaFactory = Objects.requireNonNull(casaFactory, "CasaFactory não pode ser nula.");
        this.casas = new ArrayList<>();
    }

    public TabuleiroBuilder comCasaInicio(String nome, double valorBonus) {
        if (!casas.isEmpty()) {
            throw new IllegalStateException("A CasaInicio deve ser a primeira casa adicionada ao tabuleiro.");
        }
        casas.add(casaFactory.criarCasaInicio(nome, valorBonus));
        return this;
    }

    public TabuleiroBuilder adicionarCasaNeutra(String nome) {
        casas.add(casaFactory.criarCasaNeutra(nome));
        return this;
    }

    public TabuleiroBuilder adicionarCasa(Casa casa) {
        casas.add(Objects.requireNonNull(casa, "A casa não pode ser nula."));
        return this;
    }

    public TabuleiroBuilder adicionarTerreno(String nome,
        double aluguelBase,
        double valorCompra,
        double custoMelhoria,
        double bonusPorNivel) {
    casas.add(casaFactory.criarTerreno(nome, valorCompra, aluguelBase, custoMelhoria, bonusPorNivel));
    return this;
    }

    public TabuleiroBuilder adicionarEstabelecimentoComercial(
        String nome,
        double valorCompra,
        double custoMelhoria,
        double aluguelBase,
        double bonusPorNivel) {
    casas.add(casaFactory.criarEstabelecimentoComercial(
            nome, valorCompra, aluguelBase, custoMelhoria, bonusPorNivel));
    return this;
    }

    public TabuleiroBuilder adicionarEmpresa(String nome, double valorCompra, double fatorMultiplicador) {
    casas.add(casaFactory.criarEmpresa(nome, valorCompra, fatorMultiplicador));
    return this;
    
    }

    public TabuleiroBuilder adicionarCasaImposto(String nome, double valorImposto) {
        casas.add(casaFactory.criarCasaImposto(nome, valorImposto));
        return this;
    }

    public TabuleiroBuilder adicionarCasaDescanso(String nome) {
        casas.add(casaFactory.criarCasaDescanso(nome));
        return this;
    }

    public TabuleiroBuilder adicionarCasaPrisao(String nome) {
        casas.add(casaFactory.criarCasaPrisao(nome));
        return this;
    }

    public TabuleiroBuilder adicionarCasaVaParaPrisao(String nome) {
        casas.add(casaFactory.criarCasaVaParaPrisao(nome));
        return this;
    }

    public TabuleiroBuilder adicionarCasaVaParaPrisao(String nome, double valorFianca) {
        casas.add(casaFactory.criarCasaVaParaPrisao(nome, valorFianca));
        return this;
    }

    public TabuleiroBuilder adicionarCasaSorteReves(String nome, BaralhoSorteReves baralho) {
        casas.add(casaFactory.criarCasaSorteReves(nome, baralho));
        return this;
    }

    public Tabuleiro construir() {
        Tabuleiro tabuleiro = new Tabuleiro(casas);
        casas.clear();
        return tabuleiro;
    }
}