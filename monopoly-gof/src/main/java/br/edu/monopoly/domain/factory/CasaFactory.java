package br.edu.monopoly.domain.factory;

import br.edu.monopoly.domain.board.Casa;
import br.edu.monopoly.domain.board.CasaInicio;
import br.edu.monopoly.domain.board.CasaNeutra;

public class CasaFactory {

    public enum TipoCasa {
        INICIO,
        NEUTRA
    }

    public Casa criarCasa(TipoCasa tipo, String nome, double valorAuxiliar) {
        if (tipo == null) {
            throw new IllegalArgumentException("O tipo da casa não pode ser nulo.");
        }
        return switch (tipo) {
            case INICIO -> new CasaInicio(nome, valorAuxiliar);
            case NEUTRA -> new CasaNeutra(nome);
        };
    }

    public CasaInicio criarCasaInicio(String nome, double valorBonus) {
        return (CasaInicio) criarCasa(TipoCasa.INICIO, nome, valorBonus);
    }

    public CasaNeutra criarCasaNeutra(String nome) {
        return (CasaNeutra) criarCasa(TipoCasa.NEUTRA, nome, 0);
    }
}