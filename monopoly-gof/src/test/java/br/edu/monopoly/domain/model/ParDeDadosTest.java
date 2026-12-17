package br.edu.monopoly.domain.model;

import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class ParDeDadosTest {

    @Test
    void deveRolarDoisDadosDentroDoIntervaloValido() {
        ParDeDados parDeDados = new ParDeDados();

        for (int i = 0; i < 200; i++) {
            int resultado = parDeDados.rolar();
            assertTrue(resultado >= 2 && resultado <= 12,
                    "A soma de 2d6 deve estar entre 2 e 12, mas foi: " + resultado);
        }
    }

    @Test
    void devePermitirRolagemDeterministicaComGeradorInjetado() {
        ParDeDados dadosComSeedFixa = new ParDeDados(new Random(42L));
        int primeiraRolagem = dadosComSeedFixa.rolar();

        ParDeDados dadosComMesmaSeed = new ParDeDados(new Random(42L));
        assertEquals(primeiraRolagem, dadosComMesmaSeed.rolar());
    }
}