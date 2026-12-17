package br.edu.monopoly.domain.service;

import br.edu.monopoly.domain.board.Terreno;
import br.edu.monopoly.domain.exception.SaldoInsuficienteException;
import br.edu.monopoly.domain.factory.TabuleiroBuilder;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ServicoFalenciaTest {

    private ServicoFalencia servicoFalencia;
    private Tabuleiro tabuleiro;
    private Terreno ruaA;
    private Terreno ruaB;
    private Jogador alice;
    private Jogador bob;

    @BeforeEach
    void setUp() {
        servicoFalencia = new ServicoFalencia();
        tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                      // 0
                .adicionarTerreno("Rua A", 300.0, 60.0, 100.0, 40.0) // 1
                .adicionarTerreno("Rua B", 400.0, 150.0, 100.0, 50.0)// 2
                .adicionarCasaImposto("Imposto", 500.0)              // 3
                .construir();

        ruaA = (Terreno) tabuleiro.getCasa(1);
        ruaB = (Terreno) tabuleiro.getCasa(2);

        alice = new Jogador("Alice", "Cartola", 1000.0);
        bob = new Jogador("Bob", "Carro", 1000.0);
    }

    @Test
    void deveVenderMelhoriaEPropriedadeAoBancoPor50PorCento() {
        ruaA.comprar(alice);        // saldo: 700
        ruaA.construirMelhoria();   // saldo: 600
        ruaA.construirMelhoria();   // saldo: 500 (nível 2)

        assertEquals(50.0, ruaA.getValorVendaMelhoria());
        assertEquals(250.0, ruaA.getValorLiquidacao()); // 150 + (2 * 50)

        double valorMelhoria = ruaA.venderMelhoria();
        assertEquals(50.0, valorMelhoria);
        assertEquals(1, ruaA.getNivelMelhoria());
        assertEquals(550.0, alice.getSaldo());

        double valorPropriedade = ruaA.venderAoBanco();
        assertEquals(200.0, valorPropriedade); // 150 + 50
        assertEquals(0, ruaA.getNivelMelhoria());
        assertTrue(ruaA.isDisponivelParaCompra());
        assertEquals(750.0, alice.getSaldo());
    }

    @Test
    void deveVenderPropriedadeParaPagarAluguelSemFalir() {
        ruaA.comprar(alice);       // saldo Alice: 700
        alice.debitar(600.0);      // saldo Alice: 100 (liquidação ruaA = 150 -> total = 250)
        ruaB.comprar(bob);         // saldo Bob: 600, aluguel = 150

        // Não deve falir pois 100 + 150 >= 150; exige levantar recursos
        assertThrows(SaldoInsuficienteException.class,
                () -> servicoFalencia.processarPagamentoOuFalencia(alice, bob, 150.0, tabuleiro));
        assertFalse(alice.estaFalido());
        assertEquals(100.0, alice.getSaldo());
        assertEquals(600.0, bob.getSaldo());

        // Alice vende Rua A ao banco (+150 -> saldo 250) e quita o aluguel
        ruaA.venderAoBanco();
        assertEquals(250.0, alice.getSaldo());
        assertTrue(ruaA.isDisponivelParaCompra());

        boolean faliu = servicoFalencia.processarPagamentoOuFalencia(alice, bob, 150.0, tabuleiro);

        assertFalse(faliu);
        assertFalse(alice.estaFalido());
        assertEquals(100.0, alice.getSaldo());
        assertEquals(750.0, bob.getSaldo());
    }

    @Test
    void deveDeclararFalenciaLiberandoPropriedadesETransferindoSaldoRestanteAoCredor() {
        Jogador devedor = new Jogador("Carlos", "Navio", 350.0);
        ruaA.comprar(devedor); // saldo: 50, liquidação: 150 -> total = 200
        ruaB.comprar(bob);     // saldo Bob: 600

        boolean faliu = servicoFalencia.processarPagamentoOuFalencia(devedor, bob, 300.0, tabuleiro);

        assertTrue(faliu);
        assertTrue(devedor.estaFalido());
        assertEquals(0.0, devedor.getSaldo());
        assertEquals(650.0, bob.getSaldo()); // 600 + 50 restante de Carlos
        assertTrue(ruaA.isDisponivelParaCompra());
        assertEquals(0, ruaA.getNivelMelhoria());
        assertTrue(tabuleiro.getPropriedadesDoJogador(devedor).isEmpty());
    }

    @Test
    void deveDeclararFalenciaPorDividaComBancoZerandoMelhoriasELiberandoPropriedades() {
        Jogador devedor = new Jogador("Diana", "Cão", 450.0);
        ruaA.comprar(devedor);      // saldo: 150
        ruaA.construirMelhoria();   // saldo: 50, liquidação: 150 + 50 = 200 -> total = 250

        boolean faliu = servicoFalencia.processarPagamentoOuFalencia(devedor, null, 500.0, tabuleiro);

        assertTrue(faliu);
        assertTrue(devedor.estaFalido());
        assertEquals(0.0, devedor.getSaldo());
        assertTrue(ruaA.isDisponivelParaCompra());
        assertEquals(0, ruaA.getNivelMelhoria());
    }
}