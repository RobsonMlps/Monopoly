package br.edu.monopoly.domain.service;

import br.edu.monopoly.domain.board.EstabelecimentoComercial;
import br.edu.monopoly.domain.board.Terreno;
import br.edu.monopoly.domain.exception.NegociacaoInvalidaException;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.PropostaNegociacao;
import br.edu.monopoly.domain.state.EstadoFalido;
import br.edu.monopoly.domain.state.EstadoPreso;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ServicoNegociacaoTest {

    private ServicoNegociacao servico;
    private Jogador alice;
    private Jogador bob;
    private Terreno terrenoA;
    private Terreno terrenoB;
    private EstabelecimentoComercial cafe;

    @BeforeEach
    void setUp() {
        servico = new ServicoNegociacao();
        alice = new Jogador("Alice", "Cartola", 1000.0);
        bob = new Jogador("Bob", "Carro", 1000.0);

        terrenoA = new Terreno("Rua A", 300.0, 60.0, 100.0, 40.0);
        cafe = new EstabelecimentoComercial("Café Central", 200.0, 50.0, 100.0, 30.0);
        terrenoB = new Terreno("Rua B", 400.0, 80.0, 120.0, 50.0);

        terrenoA.comprar(alice); // saldo Alice: 700
        cafe.comprar(alice);     // saldo Alice: 500
        terrenoB.comprar(bob);   // saldo Bob: 600
    }

    @Test
    void deveExecutarNegociacaoValidaTransferindoDinheiroEPropriedadesAtomicamente() {
        PropostaNegociacao proposta = new PropostaNegociacao(
                alice,
                bob,
                150.0,
                50.0,
                List.of(terrenoA),
                List.of(terrenoB)
        );

        servico.executar(proposta);

        assertEquals(400.0, alice.getSaldo()); // 500 - 150 + 50
        assertEquals(700.0, bob.getSaldo());   // 600 + 150 - 50
        assertEquals(bob, terrenoA.getProprietario());
        assertEquals(alice, terrenoB.getProprietario());
        assertEquals(alice, cafe.getProprietario());
    }

    @Test
    void devePermitirNegociacaoQuandoJogadorEstaPreso() {
        alice.definirEstado(new EstadoPreso());

        PropostaNegociacao proposta = new PropostaNegociacao(
                alice, bob, 0.0, 200.0, List.of(cafe), List.of()
        );

        servico.executar(proposta);

        assertEquals(700.0, alice.getSaldo());
        assertEquals(400.0, bob.getSaldo());
        assertEquals(bob, cafe.getProprietario());
    }

    @Test
    void deveRejeitarNegociacaoSemAlterarEstadoQuandoSaldoForInsuficiente() {
        PropostaNegociacao propostaProponenteSemSaldo = new PropostaNegociacao(
                alice, bob, 600.0, 0.0, List.of(terrenoA), List.of(terrenoB)
        );

        assertThrows(NegociacaoInvalidaException.class, () -> servico.executar(propostaProponenteSemSaldo));
        assertEquals(500.0, alice.getSaldo());
        assertEquals(600.0, bob.getSaldo());
        assertEquals(alice, terrenoA.getProprietario());
        assertEquals(bob, terrenoB.getProprietario());

        PropostaNegociacao propostaDestinatarioSemSaldo = new PropostaNegociacao(
                alice, bob, 0.0, 700.0, List.of(terrenoA), List.of(terrenoB)
        );

        assertThrows(NegociacaoInvalidaException.class, () -> servico.executar(propostaDestinatarioSemSaldo));
        assertEquals(500.0, alice.getSaldo());
        assertEquals(600.0, bob.getSaldo());
        assertEquals(alice, terrenoA.getProprietario());
        assertEquals(bob, terrenoB.getProprietario());
    }

    @Test
    void deveRejeitarNegociacaoQuandoJogadorNaoPossuiPropriedadePrometida() {
        Terreno terrenoSemDono = new Terreno("Rua Sem Dono", 250.0, 50.0, 80.0, 20.0);

        PropostaNegociacao proponenteNaoEhDono = new PropostaNegociacao(
                alice, bob, 0.0, 100.0, List.of(terrenoSemDono), List.of()
        );
        assertThrows(NegociacaoInvalidaException.class, () -> servico.executar(proponenteNaoEhDono));
        assertEquals(500.0, alice.getSaldo());
        assertEquals(600.0, bob.getSaldo());

        PropostaNegociacao destinatarioNaoEhDono = new PropostaNegociacao(
                alice, bob, 100.0, 0.0, List.of(), List.of(cafe)
        );
        assertThrows(NegociacaoInvalidaException.class, () -> servico.executar(destinatarioNaoEhDono));
        assertEquals(500.0, alice.getSaldo());
        assertEquals(600.0, bob.getSaldo());
    }

    @Test
    void deveRejeitarNegociacaoComJogadorFalidoDuplicataOuVazia() {
        PropostaNegociacao duplicada = new PropostaNegociacao(
                alice, bob, 0.0, 100.0, List.of(terrenoA, terrenoA), List.of()
        );
        assertThrows(NegociacaoInvalidaException.class, () -> servico.executar(duplicada));

        PropostaNegociacao vazia = new PropostaNegociacao(
                alice, bob, 0.0, 0.0, List.of(), List.of()
        );
        assertThrows(NegociacaoInvalidaException.class, () -> servico.executar(vazia));

        PropostaNegociacao consigoMesmo = new PropostaNegociacao(
                alice, alice, 50.0, 0.0, List.of(), List.of()
        );
        assertThrows(NegociacaoInvalidaException.class, () -> servico.executar(consigoMesmo));

        bob.definirEstado(new EstadoFalido());
        PropostaNegociacao comFalido = new PropostaNegociacao(
                alice, bob, 0.0, 0.0, List.of(terrenoA), List.of()
        );
        assertThrows(NegociacaoInvalidaException.class, () -> servico.executar(comFalido));
    }
}