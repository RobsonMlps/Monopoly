package br.edu.monopoly.domain.factory;

import br.edu.monopoly.domain.board.Casa;
import br.edu.monopoly.domain.board.CasaDescanso;
import br.edu.monopoly.domain.board.CasaImposto;
import br.edu.monopoly.domain.board.CasaInicio;
import br.edu.monopoly.domain.board.CasaNeutra;
import br.edu.monopoly.domain.board.CasaPrisao;
import br.edu.monopoly.domain.board.CasaSorteReves;
import br.edu.monopoly.domain.board.CasaVaParaPrisao;
import br.edu.monopoly.domain.board.Empresa;
import br.edu.monopoly.domain.board.EstabelecimentoComercial;
import br.edu.monopoly.domain.board.Terreno;
import br.edu.monopoly.domain.command.BaralhoSorteReves;

public class CasaFactory {

    public enum TipoCasa {
        INICIO,
        NEUTRA,
        TERRENO,
        ESTABELECIMENTO_COMERCIAL,
        EMPRESA,
        IMPOSTO,
        DESCANSO,
        PRISAO,
        VA_PARA_PRISAO,
        SORTE_REVES
    }

    public Casa criarCasa(TipoCasa tipo, String nome, double valorAuxiliar) {
        if (tipo == null) {
            throw new IllegalArgumentException("O tipo da casa não pode ser nulo.");
        }
        return switch (tipo) {
            case INICIO -> new CasaInicio(nome, valorAuxiliar);
            case NEUTRA -> new CasaNeutra(nome);
            case IMPOSTO -> new CasaImposto(nome, valorAuxiliar);
            case DESCANSO -> new CasaDescanso(nome);
            case PRISAO -> new CasaPrisao(nome);
            case VA_PARA_PRISAO -> new CasaVaParaPrisao(nome, valorAuxiliar);
            case TERRENO, ESTABELECIMENTO_COMERCIAL, EMPRESA, SORTE_REVES -> throw new IllegalArgumentException(
                    "Use o método específico de CasaFactory para criar casas do tipo: " + tipo);
        };
    }

    public CasaInicio criarCasaInicio(String nome, double valorBonus) {
        return (CasaInicio) criarCasa(TipoCasa.INICIO, nome, valorBonus);
    }

    public CasaNeutra criarCasaNeutra(String nome) {
        return (CasaNeutra) criarCasa(TipoCasa.NEUTRA, nome, 0);
    }

    public Terreno criarTerreno(String nome,
                                double valorCompra,
                                double aluguelBase,
                                double custoMelhoria,
                                double bonusPorNivel) {
        return new Terreno(nome, valorCompra, aluguelBase, custoMelhoria, bonusPorNivel);
    }

    public EstabelecimentoComercial criarEstabelecimentoComercial(String nome,
                                                                double valorCompra,
                                                                double aluguelBase,
                                                                double custoMelhoria,
                                                                double bonusPorNivel) {
        return new EstabelecimentoComercial(nome, valorCompra, aluguelBase, custoMelhoria, bonusPorNivel);
    }

    public Empresa criarEmpresa(String nome, double valorCompra, double fatorMultiplicador) {
        return new Empresa(nome, valorCompra, fatorMultiplicador);
    }

    public CasaImposto criarCasaImposto(String nome, double valorImposto) {
        return (CasaImposto) criarCasa(TipoCasa.IMPOSTO, nome, valorImposto);
    }

    public CasaDescanso criarCasaDescanso(String nome) {
        return (CasaDescanso) criarCasa(TipoCasa.DESCANSO, nome, 0);
    }

    public CasaPrisao criarCasaPrisao(String nome) {
        return (CasaPrisao) criarCasa(TipoCasa.PRISAO, nome, 0);
    }

    public CasaVaParaPrisao criarCasaVaParaPrisao(String nome) {
        return new CasaVaParaPrisao(nome);
    }

    public CasaVaParaPrisao criarCasaVaParaPrisao(String nome, double valorFianca) {
        return (CasaVaParaPrisao) criarCasa(TipoCasa.VA_PARA_PRISAO, nome, valorFianca);
    }

    public CasaSorteReves criarCasaSorteReves(String nome, BaralhoSorteReves baralho) {
        return new CasaSorteReves(nome, baralho);
    }
}