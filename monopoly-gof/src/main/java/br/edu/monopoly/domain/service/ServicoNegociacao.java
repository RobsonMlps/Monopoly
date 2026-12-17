package br.edu.monopoly.domain.service;

import br.edu.monopoly.domain.board.Propriedade;
import br.edu.monopoly.domain.exception.NegociacaoInvalidaException;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.PropostaNegociacao;

import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class ServicoNegociacao {

    public void validar(PropostaNegociacao proposta) {
        Objects.requireNonNull(proposta, "A proposta de negociação não pode ser nula.");

        Jogador proponente = proposta.getProponente();
        Jogador destinatario = proposta.getDestinatario();

        if (proponente.equals(destinatario)) {
            throw new NegociacaoInvalidaException("Um jogador não pode negociar consigo mesmo.");
        }
        if (proponente.estaFalido()) {
            throw new NegociacaoInvalidaException("O proponente está falido e não pode negociar.");
        }
        if (destinatario.estaFalido()) {
            throw new NegociacaoInvalidaException("O destinatário está falido e não pode negociar.");
        }

        boolean propostaVazia = proposta.getValorOferecido() == 0
                && proposta.getValorPedido() == 0
                && proposta.getPropriedadesOferecidas().isEmpty()
                && proposta.getPropriedadesPedidas().isEmpty();
        if (propostaVazia) {
            throw new NegociacaoInvalidaException("A proposta deve envolver ao menos um valor ou propriedade.");
        }

        if (proponente.getSaldo() < proposta.getValorOferecido()) {
            throw new NegociacaoInvalidaException("O proponente não possui saldo suficiente para a proposta.");
        }
        if (destinatario.getSaldo() < proposta.getValorPedido()) {
            throw new NegociacaoInvalidaException("O destinatário não possui saldo suficiente para a proposta.");
        }

        validarPropriedades(proposta.getPropriedadesOferecidas(), proponente, "proponente");
        validarPropriedades(proposta.getPropriedadesPedidas(), destinatario, "destinatário");
    }

    public void executar(PropostaNegociacao proposta) {
        // Valida todas as condições antes de alterar qualquer estado, garantindo atomicidade.
        validar(proposta);

        Jogador proponente = proposta.getProponente();
        Jogador destinatario = proposta.getDestinatario();

        if (proposta.getValorOferecido() > 0) {
            proponente.debitar(proposta.getValorOferecido());
            destinatario.creditar(proposta.getValorOferecido());
        }
        if (proposta.getValorPedido() > 0) {
            destinatario.debitar(proposta.getValorPedido());
            proponente.creditar(proposta.getValorPedido());
        }

        for (Propriedade propriedade : proposta.getPropriedadesOferecidas()) {
            propriedade.transferirProprietario(destinatario);
        }
        for (Propriedade propriedade : proposta.getPropriedadesPedidas()) {
            propriedade.transferirProprietario(proponente);
        }
    }

    private void validarPropriedades(List<Propriedade> propriedades, Jogador donoEsperado, String papel) {
        Set<Propriedade> vistas = new HashSet<>();
        for (Propriedade propriedade : propriedades) {
            if (!vistas.add(propriedade)) {
                throw new NegociacaoInvalidaException(
                        "A propriedade '" + propriedade.getNome() + "' está duplicada na proposta do " + papel + ".");
            }
            if (!donoEsperado.equals(propriedade.getProprietario())) {
                throw new NegociacaoInvalidaException(
                        "O " + papel + " não possui a propriedade '" + propriedade.getNome() + "'.");
            }
        }
    }
}