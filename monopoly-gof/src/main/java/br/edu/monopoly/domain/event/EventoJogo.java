package br.edu.monopoly.domain.event;

import br.edu.monopoly.domain.model.Jogador;

import java.time.Instant;
import java.util.Objects;

public record EventoJogo(
        TipoEvento tipo,
        String mensagem,
        Jogador jogador,
        int turno,
        int rodada,
        Instant timestamp,
        double valor
) {
    public EventoJogo {
        Objects.requireNonNull(tipo, "O tipo do evento não pode ser nulo.");
        if (mensagem == null || mensagem.isBlank()) {
            throw new IllegalArgumentException("A mensagem do evento não pode ser vazia.");
        }
        if (turno < 0) {
            throw new IllegalArgumentException("O número do turno não pode ser negativo.");
        }
        if (rodada < 0) {
            throw new IllegalArgumentException("O número da rodada não pode ser negativo.");
        }
        Objects.requireNonNull(timestamp, "O timestamp do evento não pode ser nulo.");
    }

    public EventoJogo(TipoEvento tipo, String mensagem, Jogador jogador, int turno, int rodada) {
        this(tipo, mensagem, jogador, turno, rodada, Instant.now(), 0.0);
    }

    public EventoJogo(TipoEvento tipo, String mensagem, Jogador jogador, int turno, int rodada, double valor) {
        this(tipo, mensagem, jogador, turno, rodada, Instant.now(), valor);
    }
}