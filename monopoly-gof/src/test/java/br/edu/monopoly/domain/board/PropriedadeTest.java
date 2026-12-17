package br.edu.monopoly.domain.board;

import br.edu.monopoly.domain.exception.SaldoInsuficienteException;
import br.edu.monopoly.domain.factory.TabuleiroBuilder;
import br.edu.monopoly.domain.model.Dado;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Tabuleiro;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PropriedadeTest {

    private Jogador dono;
    private Jogador visitante;
    private Terreno terreno;
    private EstabelecimentoComercial estabelecimento;
    private Empresa empresa;

    @BeforeEach
    void setUp() {
        dono = new Jogador("Alice", "Cartola", 1000.0);
        visitante = new Jogador("Bob", "Carro", 1000.0);
        terreno = new Terreno("Rua das Flores", 300.0, 60.0, 100.0, 40.0);
        estabelecimento = new EstabelecimentoComercial("Café Central", 400.0, 80.0, 150.0, 50.0);
        empresa = new Empresa("Companhia de Energia", 350.0, 25.0);
    }

    @Test
    void deveComprarPropriedadeComSucesso() {
        assertTrue(terreno.isDisponivelParaCompra());

        terreno.comprar(dono);

        assertFalse(terreno.isDisponivelParaCompra());
        assertEquals(dono, terreno.getProprietario());
        assertEquals(700.0, dono.getSaldo());
    }

    @Test
    void deveImpedirCompraQuandoSaldoForInsuficiente() {
        Jogador semDinheiro = new Jogador("Carlos", "Navio", 200.0);

        SaldoInsuficienteException ex = assertThrows(
                SaldoInsuficienteException.class,
                () -> terreno.comprar(semDinheiro)
        );

        assertTrue(terreno.isDisponivelParaCompra());
        assertEquals(200.0, semDinheiro.getSaldo());
        assertEquals(200.0, ex.getSaldoAtual());
        assertEquals(300.0, ex.getValorNecessario());
    }

    @Test
    void deveImpedirCompraDePropriedadeJaAdquirida() {
        terreno.comprar(dono);

        assertThrows(IllegalStateException.class, () -> terreno.comprar(visitante));
        assertEquals(dono, terreno.getProprietario());
        assertEquals(1000.0, visitante.getSaldo());
    }

    @Test
    void devePagarAluguelDeTerrenoSemMelhoria() {
        terreno.comprar(dono); // saldo dono: 700

        terreno.aoParar(visitante);

        assertEquals(940.0, visitante.getSaldo());
        assertEquals(760.0, dono.getSaldo());
    }

    @Test
    void devePagarAluguelDeTerrenoComMelhoria() {
        terreno.comprar(dono);        // saldo dono: 700
        terreno.construirMelhoria();  // saldo dono: 600, nível 1 -> aluguel 60 + 40 = 100
        terreno.construirMelhoria();  // saldo dono: 500, nível 2 -> aluguel 60 + 80 = 140

        terreno.aoParar(visitante);

        assertEquals(2, terreno.getNivelMelhoria());
        assertEquals(860.0, visitante.getSaldo());
        assertEquals(640.0, dono.getSaldo());
    }

    @Test
    void devePagarAluguelDeEstabelecimentoComMelhoria() {
        estabelecimento.comprar(dono);       // saldo dono: 600
        estabelecimento.construirMelhoria(); // saldo dono: 450, nível 1 -> aluguel 80 + 50 = 130

        estabelecimento.aoParar(visitante);

        assertEquals(870.0, visitante.getSaldo());
        assertEquals(580.0, dono.getSaldo());
    }

    @Test
    void devePagarAluguelDeEmpresaBaseadoNosDadosViaTabuleiro() {
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                           // 0
                .adicionarCasaNeutra("Espera")                            // 1
                .adicionarCasaNeutra("Praça")                             // 2
                .adicionarEmpresa("Companhia de Energia", 350.0, 25.0)    // 3
                .construir();

        Empresa empresaDoTabuleiro = (Empresa) tabuleiro.getCasa(3);
        empresaDoTabuleiro.comprar(dono); // saldo dono: 650

        Dado dadoMock = () -> 3;
        tabuleiro.moverJogador(visitante, dadoMock.rolar()); // para na posição 3 -> 3 * 25 = 75

        assertEquals(3, visitante.getPosicaoAtual());
        assertEquals(925.0, visitante.getSaldo());
        assertEquals(725.0, dono.getSaldo());
    }

    @Test
    void deveLancarSaldoInsuficienteSemTransferirValoresQuandoNaoPuderPagarAluguel() {
        terreno.comprar(dono); // saldo dono: 700
        Jogador visitanteComPoucoSaldo = new Jogador("Diana", "Cão", 30.0);

        assertThrows(SaldoInsuficienteException.class, () -> terreno.aoParar(visitanteComPoucoSaldo));

        assertEquals(30.0, visitanteComPoucoSaldo.getSaldo());
        assertEquals(700.0, dono.getSaldo());
    }

    @Test
    void naoDeveCobrarAluguelQuandoProprietarioPararNaPropriaCasa() {
        terreno.comprar(dono); // saldo dono: 700

        terreno.aoParar(dono);

        assertEquals(700.0, dono.getSaldo());
    }

    @Test
    void deveRespeitarLimiteMaximoDeMelhoriasEValidarEmpresa() {
        terreno.comprar(dono);
        for (int i = 0; i < Propriedade.NIVEL_MAXIMO_MELHORIA; i++) {
            terreno.construirMelhoria();
        }
        assertEquals(Propriedade.NIVEL_MAXIMO_MELHORIA, terreno.getNivelMelhoria());
        assertThrows(IllegalStateException.class, () -> terreno.construirMelhoria());

        empresa.comprar(dono);
        assertFalse(empresa.permiteMelhoria());
        assertThrows(IllegalStateException.class, () -> empresa.construirMelhoria());
    }

    @Test
    void deveImpedirMelhoriaSemDonoOuSemSaldo() {
        assertThrows(IllegalStateException.class, () -> terreno.construirMelhoria());

        Jogador donoSemSaldoExtra = new Jogador("Eva", "Bota", 350.0);
        terreno.comprar(donoSemSaldoExtra); // sobra 50, melhoria custa 100

        assertThrows(SaldoInsuficienteException.class, () -> terreno.construirMelhoria());
        assertEquals(0, terreno.getNivelMelhoria());
        assertEquals(50.0, donoSemSaldoExtra.getSaldo());
    }
}