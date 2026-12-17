package br.edu.monopoly.domain.model;

import br.edu.monopoly.domain.board.Casa;
import br.edu.monopoly.domain.board.CasaInicio;
import br.edu.monopoly.domain.board.CasaPrisao;
import br.edu.monopoly.domain.board.Propriedade;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class Tabuleiro {

    private final List<Casa> casas;

    public Tabuleiro(List<Casa> casas) {
        Objects.requireNonNull(casas, "A lista de casas não pode ser nula.");
        if (casas.size() < 2) {
            throw new IllegalArgumentException("O tabuleiro deve possuir pelo menos 2 casas.");
        }
        if (!(casas.getFirst() instanceof CasaInicio)) {
            throw new IllegalArgumentException("A primeira casa (índice 0) deve ser uma CasaInicio.");
        }
        this.casas = List.copyOf(casas);
    }

    public Casa moverJogador(Jogador jogador, int passos) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        if (passos <= 0) {
            throw new IllegalArgumentException("Os passos devem ser maiores que zero.");
        }

        int totalCasas = casas.size();
        int posicaoAnterior = jogador.getPosicaoAtual();
        int deslocamentoTotal = posicaoAnterior + passos;
        int voltasCompletas = deslocamentoTotal / totalCasas;

        int novaPosicao = jogador.mover(passos, totalCasas);
        Casa casaDestino = casas.get(novaPosicao);

        // Se parou exatamente na CasaInicio (índice 0), o método aoParar já concederá o bônus da última volta.
        // Caso contrário, todas as voltas completas representam passagens diretas pela CasaInicio.
        int bonusPorPassagem = (casaDestino instanceof CasaInicio)
                ? Math.max(0, voltasCompletas - 1)
                : voltasCompletas;

        CasaInicio casaInicio = (CasaInicio) casas.getFirst();
        for (int i = 0; i < bonusPorPassagem; i++) {
            casaInicio.concederBonus(jogador);
        }

        casaDestino.aoParar(jogador, passos, this);
        return casaDestino;
    }

    public Casa moverJogadorPara(Jogador jogador, int posicaoDestino, boolean pagarBonusSePassarInicio) {
    Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
    if (posicaoDestino < 0 || posicaoDestino >= casas.size()) {
        throw new IndexOutOfBoundsException("Posição inválida no tabuleiro: " + posicaoDestino);
    }

    if (pagarBonusSePassarInicio) {
        int totalCasas = casas.size();
        int passos = (posicaoDestino - jogador.getPosicaoAtual() + totalCasas) % totalCasas;
        if (passos == 0) {
            return casas.get(posicaoDestino);
        }
        return moverJogador(jogador, passos);
    }

    jogador.definirPosicao(posicaoDestino);
    Casa casaDestino = casas.get(posicaoDestino);
    casaDestino.aoParar(jogador, 0, this);
    return casaDestino;
    }

    public List<Propriedade> getPropriedadesDoJogador(Jogador jogador) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        List<Propriedade> propriedades = new ArrayList<>();
        for (Casa casa : casas) {
            if (casa instanceof Propriedade propriedade && jogador.equals(propriedade.getProprietario())) {
            propriedades.add(propriedade);
            }
        }
        return List.copyOf(propriedades);
    }

    public Casa getCasa(int posicao) {
        if (posicao < 0 || posicao >= casas.size()) {
            throw new IndexOutOfBoundsException("Posição inválida no tabuleiro: " + posicao);
        }
        return casas.get(posicao);
    }

    public int getPosicaoPrisao() {
    for (int i = 0; i < casas.size(); i++) {
        if (casas.get(i) instanceof CasaPrisao) {
            return i;
        }
    }
    throw new IllegalStateException("O tabuleiro não possui uma casa Prisão configurada.");
    }

    public int getTotalCasas() {
        return casas.size();
    }
}