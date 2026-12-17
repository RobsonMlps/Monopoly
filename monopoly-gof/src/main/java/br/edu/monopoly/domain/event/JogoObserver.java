package br.edu.monopoly.domain.event;

@FunctionalInterface
public interface JogoObserver {
    void onEvento(EventoJogo evento);
}