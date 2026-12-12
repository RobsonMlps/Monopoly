package br.edu.monopoly.application;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class JogoFacadeTest {
    @Test
    void deveCriarFacade() {
        assertNotNull(new JogoFacade());
    }
}