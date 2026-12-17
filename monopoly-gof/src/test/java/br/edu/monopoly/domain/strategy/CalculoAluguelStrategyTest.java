package br.edu.monopoly.domain.strategy;

import br.edu.monopoly.domain.board.Empresa;
import br.edu.monopoly.domain.board.Terreno;
import br.edu.monopoly.domain.model.Jogador;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CalculoAluguelStrategyTest {

    @Test
    void deveCalcularAluguelFixoComESemMelhorias() {
        Terreno terreno = new Terreno("Av. Brasil", 300.0, 50.0, 100.0, 25.0);
        Jogador dono = new Jogador("Alice", "Cartola", 1000.0);
        terreno.comprar(dono);

        assertEquals(50.0, terreno.calcularAluguel(0));

        terreno.construirMelhoria();
        terreno.construirMelhoria();
        assertEquals(100.0, terreno.calcularAluguel(0));
    }

    @Test
    void deveCalcularAluguelPorDadosParaEmpresa() {
        Empresa empresa = new Empresa("Companhia de Água", 400.0, 20.0);

        assertEquals(140.0, empresa.calcularAluguel(7));
        assertEquals(240.0, empresa.calcularAluguel(12));
    }

    @Test
    void deveLancarExcecaoQuandoValorDosDadosForInvalidoParaEmpresa() {
        Empresa empresa = new Empresa("Companhia Elétrica", 400.0, 20.0);

        assertThrows(IllegalArgumentException.class, () -> empresa.calcularAluguel(0));
    }
}