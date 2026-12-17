package br.edu.monopoly.domain.model;

import br.edu.monopoly.domain.board.Propriedade;

import java.util.List;
import java.util.Objects;

public class PropostaNegociacao {

    private final Jogador proponente;
    private final Jogador destinatario;
    private final double valorOferecido;
    private final double valorPedido;
    private final List<Propriedade> propriedadesOferecidas;
    private final List<Propriedade> propriedadesPedidas;

    public PropostaNegociacao(Jogador proponente,
                              Jogador destinatario,
                              double valorOferecido,
                              double valorPedido,
                              List<Propriedade> propriedadesOferecidas,
                              List<Propriedade> propriedadesPedidas) {
        this.proponente = Objects.requireNonNull(proponente, "O proponente não pode ser nulo.");
        this.destinatario = Objects.requireNonNull(destinatario, "O destinatário não pode ser nulo.");
        if (valorOferecido < 0) {
            throw new IllegalArgumentException("O valor oferecido não pode ser negativo.");
        }
        if (valorPedido < 0) {
            throw new IllegalArgumentException("O valor pedido não pode ser negativo.");
        }
        Objects.requireNonNull(propriedadesOferecidas, "A lista de propriedades oferecidas não pode ser nula.");
        Objects.requireNonNull(propriedadesPedidas, "A lista de propriedades pedidas não pode ser nula.");

        this.valorOferecido = valorOferecido;
        this.valorPedido = valorPedido;
        this.propriedadesOferecidas = List.copyOf(propriedadesOferecidas);
        this.propriedadesPedidas = List.copyOf(propriedadesPedidas);
    }

    public Jogador getProponente() {
        return proponente;
    }

    public Jogador getDestinatario() {
        return destinatario;
    }

    public double getValorOferecido() {
        return valorOferecido;
    }

    public double getValorPedido() {
        return valorPedido;
    }

    public List<Propriedade> getPropriedadesOferecidas() {
        return propriedadesOferecidas;
    }

    public List<Propriedade> getPropriedadesPedidas() {
        return propriedadesPedidas;
    }
}