package br.edu.monopoly.domain.model;

import br.edu.monopoly.domain.board.Casa;
import br.edu.monopoly.domain.board.Propriedade;
import br.edu.monopoly.domain.exception.SaldoInsuficienteException;
import br.edu.monopoly.domain.service.ServicoFalencia;
import br.edu.monopoly.domain.service.ServicoNegociacao;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

public class Partida {

    private final Tabuleiro tabuleiro;
    private final List<Jogador> jogadores;
    private final ServicoFalencia servicoFalencia;
    private final ServicoNegociacao servicoNegociacao;
    private int indiceJogadorAtual;

    public Partida(Tabuleiro tabuleiro, List<Jogador> jogadores) {
        this(tabuleiro, jogadores, new ServicoFalencia(), new ServicoNegociacao());
    }

    public Partida(Tabuleiro tabuleiro,
                   List<Jogador> jogadores,
                   ServicoFalencia servicoFalencia,
                   ServicoNegociacao servicoNegociacao) {
        this.tabuleiro = Objects.requireNonNull(tabuleiro, "O tabuleiro não pode ser nulo.");
        Objects.requireNonNull(jogadores, "A lista de jogadores não pode ser nula.");
        if (jogadores.size() < 2) {
            throw new IllegalArgumentException("A partida deve possuir no mínimo 2 jogadores.");
        }
        Set<Jogador> unicos = new HashSet<>();
        for (Jogador jogador : jogadores) {
            Objects.requireNonNull(jogador, "A lista de jogadores não pode conter elementos nulos.");
            if (!unicos.add(jogador)) {
                throw new IllegalArgumentException("Não é permitido jogadores duplicados: " + jogador.getNome());
            }
        }
        this.jogadores = List.copyOf(jogadores);
        this.servicoFalencia = Objects.requireNonNull(servicoFalencia, "ServicoFalencia não pode ser nulo.");
        this.servicoNegociacao = Objects.requireNonNull(servicoNegociacao, "ServicoNegociacao não pode ser nulo.");
        this.indiceJogadorAtual = 0;
    }

    public Optional<Casa> executarTurnoAtual(int valorDados) {
        if (isJogoEncerrado()) {
            throw new IllegalStateException("A partida já foi encerrada.");
        }
        Jogador jogadorAtual = getJogadorAtual();
        try {
            return jogadorAtual.jogarTurno(tabuleiro, valorDados);
        } catch (SaldoInsuficienteException ex) {
            // Verifica a posição atual para identificar corretamente o credor
            // (inclusive caso uma carta Sorte/Revés tenha movido o jogador para uma propriedade).
            Casa casaAtual = tabuleiro.getCasa(jogadorAtual.getPosicaoAtual());
            Jogador credor = identificarCredor(casaAtual, jogadorAtual);
            servicoFalencia.processarPagamentoOuFalencia(
                    jogadorAtual, credor, ex.getValorNecessario(), tabuleiro);
            return Optional.of(casaAtual);
        }
    }

    public boolean pagarObrigacao(Jogador devedor, Jogador credor, double valorDivida) {
        return servicoFalencia.processarPagamentoOuFalencia(devedor, credor, valorDivida, tabuleiro);
    }

    public void negociar(PropostaNegociacao proposta) {
        servicoNegociacao.executar(proposta);
    }

    public void avancarParaProximoJogador() {
        if (isJogoEncerrado()) {
            throw new IllegalStateException("A partida já foi encerrada.");
        }
        int total = jogadores.size();
        for (int i = 1; i <= total; i++) {
            int proximoIndice = (indiceJogadorAtual + i) % total;
            if (!jogadores.get(proximoIndice).estaFalido()) {
                indiceJogadorAtual = proximoIndice;
                return;
            }
        }
    }

    public boolean isJogoEncerrado() {
        return getJogadoresAtivos().size() <= 1;
    }

    public Optional<Jogador> getVencedor() {
        List<Jogador> ativos = getJogadoresAtivos();
        if (ativos.size() == 1) {
            return Optional.of(ativos.getFirst());
        }
        return Optional.empty();
    }

    public List<Jogador> getJogadoresAtivos() {
        return jogadores.stream()
                .filter(jogador -> !jogador.estaFalido())
                .toList();
    }

    public Jogador getJogadorAtual() {
        return jogadores.get(indiceJogadorAtual);
    }

    public List<Jogador> getJogadores() {
        return jogadores;
    }

    public Tabuleiro getTabuleiro() {
        return tabuleiro;
    }

    private Jogador identificarCredor(Casa casaAtual, Jogador devedor) {
        if (casaAtual instanceof Propriedade propriedade
                && !propriedade.isDisponivelParaCompra()
                && !propriedade.getProprietario().equals(devedor)) {
            return propriedade.getProprietario();
        }
        return null;
    }
}