package br.edu.monopoly.domain.factory;

import br.edu.monopoly.domain.board.Casa;
import br.edu.monopoly.domain.board.CasaInicio;
import br.edu.monopoly.domain.board.CasaNeutra;
import br.edu.monopoly.domain.board.Empresa;
import br.edu.monopoly.domain.board.EstabelecimentoComercial;
import br.edu.monopoly.domain.board.Terreno;

public class CasaFactory {

    public enum TipoCasa {
        INICIO,
        NEUTRA,
        TERRENO,
        ESTABELECIMENTO_COMERCIAL,
        EMPRESA
    }

    public Casa criarCasa(TipoCasa tipo, String nome, double valorAuxiliar) {
        if (tipo == null) {
            throw new IllegalArgumentException("O tipo da casa não pode ser nulo.");
        }
        return switch (tipo) {
            case INICIO -> new CasaInicio(nome, valorAuxiliar);
            case NEUTRA -> new CasaNeutra(nome);
            case TERRENO, ESTABELECIMENTO_COMERCIAL, EMPRESA -> throw new IllegalArgumentException(
                    "Use o método específico de CasaFactory para criar propriedades do tipo: " + tipo);
        };
    }

    public CasaInicio criarCasaInicio(String nome, double valorBonus) {
        return (CasaInicio) criarCasa(TipoCasa.INICIO, nome, valorBonus);
    }

    public CasaNeutra criarCasaNeutra(String nome) {
        return (CasaNeutra) criarCasa(TipoCasa.NEUTRA, nome, 0);
    }

    public Terreno criarTerreno(
        String nome,
        double valorCompra,
        double aluguelBase,
        double custoMelhoria,
        double bonusPorNivel) {
        return new Terreno(nome, valorCompra, aluguelBase, custoMelhoria, bonusPorNivel);
    }

    public EstabelecimentoComercial criarEstabelecimentoComercial(
        String nome,
        double valorCompra,
        double aluguelBase,
        double custoMelhoria,
        double bonusPorNivel) {
        return new EstabelecimentoComercial(nome, valorCompra, aluguelBase, custoMelhoria, bonusPorNivel);
    }

    public Empresa criarEmpresa(String nome, double valorCompra, double fatorMultiplicador) {
        return new Empresa(nome, valorCompra, fatorMultiplicador);
    }
}