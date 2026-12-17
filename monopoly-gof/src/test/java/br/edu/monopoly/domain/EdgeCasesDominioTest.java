package br.edu.monopoly.domain;

import br.edu.monopoly.domain.board.CasaPrisao;
import br.edu.monopoly.domain.board.CasaVaParaPrisao;
import br.edu.monopoly.domain.board.Terreno;
import br.edu.monopoly.domain.command.BaralhoSorteReves;
import br.edu.monopoly.domain.command.MoverParaCasaCommand;
import br.edu.monopoly.domain.command.SairLivrePrisaoCommand;
import br.edu.monopoly.domain.exception.SaldoInsuficienteException;
import br.edu.monopoly.domain.factory.ConfiguracaoTabuleiroPadrao;
import br.edu.monopoly.domain.factory.TabuleiroBuilder;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.Partida;
import br.edu.monopoly.domain.model.PropostaNegociacao;
import br.edu.monopoly.domain.model.Tabuleiro;
import br.edu.monopoly.domain.service.ServicoFalencia;
import br.edu.monopoly.domain.service.ServicoNegociacao;
import br.edu.monopoly.domain.state.EstadoFalido;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class EdgeCasesDominioTest {

    @Test
    void deveValidarRegrasEstruturaisDeTabuleiroEPartida() {
        assertThrows(IllegalArgumentException.class, () -> new TabuleiroBuilder()
                .adicionarCasaNeutra("Casa 0")
                .adicionarCasaNeutra("Casa 1")
                .construir());

        assertThrows(IllegalArgumentException.class, () -> new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)
                .construir());

        Tabuleiro semPrisao = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)
                .adicionarCasaDescanso("Descanso")
                .construir();
        assertThrows(IllegalStateException.class, semPrisao::getPosicaoPrisao);

        Jogador alice = new Jogador("Alice", "Cartola", 1000.0);
        Jogador aliceDuplicada = new Jogador("Alice", "Cartola", 1000.0);
        assertThrows(IllegalArgumentException.class, () -> new Partida(semPrisao, List.of(alice)));
        assertThrows(IllegalArgumentException.class, () -> new Partida(semPrisao, List.of(alice, aliceDuplicada)));
    }

    @Test
    void naoDeveConcederBonusQuandoMoverParaMesmaPosicaoAtual() {
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)
                .adicionarCasaDescanso("Descanso")
                .construir();
        Jogador jogador = new Jogador("Alice", "Cartola", 1000.0);

        tabuleiro.moverJogadorPara(jogador, 0, true);

        assertEquals(0, jogador.getPosicaoAtual());
        assertEquals(1000.0, jogador.getSaldo());
    }

    @Test
    void deveIdentificarCredorCorretamenteQuandoCartaMoverParaPropriedadeSemSaldo() {
        BaralhoSorteReves baralho = new BaralhoSorteReves(List.of(
                new MoverParaCasaCommand("Vá para Rua Cara", 2, false)
        ));
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)                           // 0
                .adicionarCasaSorteReves("Sorte/Revés", baralho)          // 1
                .adicionarTerreno("Rua Cara", 300.0, 200.0, 100.0, 50.0)  // 2
                .construir();

        Terreno ruaCara = (Terreno) tabuleiro.getCasa(2);
        Jogador bob = new Jogador("Bob", "Carro", 100.0);
        Jogador alice = new Jogador("Alice", "Cartola", 1000.0);
        ruaCara.comprar(alice); // saldo Alice: 700

        Partida partida = new Partida(tabuleiro, List.of(bob, alice));
        partida.executarTurnoAtual(1); // cai em Sorte/Revés -> carta move para pos 2 -> Bob fale

        assertTrue(bob.estaFalido());
        assertEquals(0.0, bob.getSaldo());
        assertEquals(800.0, alice.getSaldo()); // recebeu os 100 restantes de Bob
    }

    @Test
    void naoDeveConsumirCartaSairLivrePrisaoQuandoJogadorEstaAtivo() {
        Tabuleiro tabuleiro = ConfiguracaoTabuleiroPadrao.criarTabuleiroPadrao();
        Jogador alice = new Jogador("Alice", "Cartola", 1000.0);

        new SairLivrePrisaoCommand().executar(alice, tabuleiro);
        assertThrows(IllegalStateException.class, alice::usarCartaSairLivrePrisao);
        assertEquals(1, alice.getQuantidadeCartasSairLivrePrisao());
    }

    @Test
    void deveBloquearVendaDeMelhoriaInexistenteOuPropriedadeSemDonoOuFalido() {
        Terreno terreno = new Terreno("Rua A", 300.0, 50.0, 100.0, 25.0);
        assertThrows(IllegalStateException.class, terreno::venderAoBanco);

        Jogador alice = new Jogador("Alice", "Cartola", 1000.0);
        terreno.comprar(alice);
        assertThrows(IllegalStateException.class, terreno::venderMelhoria);

        alice.definirEstado(new EstadoFalido());
        assertThrows(IllegalStateException.class, terreno::venderAoBanco);
    }

    @Test
    void naoDeveFalirQuandoSaldoMaisLiquidacaoForExatamenteIgualADivida() {
        Tabuleiro tabuleiro = new TabuleiroBuilder()
                .comCasaInicio("Início", 200.0)
                .adicionarTerreno("Rua A", 300.0, 50.0, 100.0, 25.0)
                .construir();
        Terreno ruaA = (Terreno) tabuleiro.getCasa(1);
        Jogador alice = new Jogador("Alice", "Cartola", 400.0);
        ruaA.comprar(alice); // saldo: 100, liquidação: 150 -> total exatamente 250

        ServicoFalencia servico = new ServicoFalencia();
        assertFalse(servico.deveFalir(alice, 250.0, tabuleiro));
        assertThrows(SaldoInsuficienteException.class,
                () -> servico.processarPagamentoOuFalencia(alice, null, 250.0, tabuleiro));
        assertFalse(alice.estaFalido());
    }

    @Test
    void devePermitirTrocaPuraDePropriedadesENegociacaoComTodoSaldo() {
        ServicoNegociacao servico = new ServicoNegociacao();
        Jogador alice = new Jogador("Alice", "Cartola", 800.0);
        Jogador bob = new Jogador("Bob", "Carro", 400.0);
        Terreno ruaA = new Terreno("Rua A", 300.0, 50.0, 100.0, 25.0);
        Terreno ruaB = new Terreno("Rua B", 400.0, 60.0, 100.0, 30.0);
        ruaA.comprar(alice); // Alice: 500
        ruaB.comprar(bob);   // Bob: 0

        // Troca pura de propriedades (R$ 0 de ambos os lados)
        servico.executar(new PropostaNegociacao(
                alice, bob, 0.0, 0.0, List.of(ruaA), List.of(ruaB)
        ));
        assertEquals(bob, ruaA.getProprietario());
        assertEquals(alice, ruaB.getProprietario());
        assertEquals(500.0, alice.getSaldo());
        assertEquals(0.0, bob.getSaldo());

        // Negociação usando 100% do saldo de Alice (500.0)
        servico.executar(new PropostaNegociacao(
                alice, bob, 500.0, 0.0, List.of(), List.of(ruaA)
        ));
        assertEquals(alice, ruaA.getProprietario());
        assertEquals(0.0, alice.getSaldo());
        assertEquals(500.0, bob.getSaldo());
    }

    @Test
    void deveValidarConfiguracaoDoTabuleiroEBaralhoPadrao() {
        Tabuleiro tabuleiro = ConfiguracaoTabuleiroPadrao.criarTabuleiroPadrao();
        BaralhoSorteReves baralho = ConfiguracaoTabuleiroPadrao.criarBaralhoPadrao();

        assertEquals(18, tabuleiro.getTotalCasas());
        assertInstanceOf(CasaPrisao.class, tabuleiro.getCasa(5));
        assertEquals(5, tabuleiro.getPosicaoPrisao());
        assertInstanceOf(CasaVaParaPrisao.class, tabuleiro.getCasa(14));
        assertEquals(8, baralho.getQuantidadeCartas());
    }
}