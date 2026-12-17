package br.edu.monopoly.domain.exception;

public class NegociacaoInvalidaException extends RuntimeException {

    public NegociacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}