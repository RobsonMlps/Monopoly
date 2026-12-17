package br.edu.monopoly.application;

import br.edu.monopoly.domain.board.Casa;
import br.edu.monopoly.domain.board.CasaImposto;
import br.edu.monopoly.domain.board.CasaInicio;
import br.edu.monopoly.domain.board.CasaSorteReves;
import br.edu.monopoly.domain.board.CasaVaParaPrisao;
import br.edu.monopoly.domain.board.Propriedade;
import br.edu.monopoly.domain.command.CartaCommand;
import br.edu.monopoly.domain.command.GanharDinheiroCommand;
import br.edu.monopoly.domain.command.MoverParaCasaCommand;
import br.edu.monopoly.domain.command.PagarTaxaCommand;
import br.edu.monopoly.domain.event.EventoJogo;
import br.edu.monopoly.domain.event.JogoObserver;
import br.edu.monopoly.domain.event.TipoEvento;
import br.edu.monopoly.domain.exception.SaldoInsuficienteException;
import br.edu.monopoly.domain.factory.ConfiguracaoTabuleiroPadrao;
import br.edu.monopoly.domain.model.Dado;
import br.edu.monopoly.domain.model.Jogador;
import br.edu.monopoly.domain.model.ParDeDados;
import br.edu.monopoly.domain.model.Partida;
import br.edu.monopoly.domain.model.PropostaNegociacao;
import br.edu.monopoly.domain.model.Tabuleiro;
import br.edu.monopoly.domain.state.EstadoPreso;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public class JogoFacade {

    public static final double SALDO_INICIAL_PADRAO = 1500.0;

    private static final List<String> PEOES_PADRAO = List.of(
            "Cartola", "Carro", "Navio", "Cão", "Bota", "Chapéu", "Ferro", "Pinguim"
    );

    private final Dado dado;
    private final Tabuleiro tabuleiro;
    private final List<JogoObserver> observers = new ArrayList<>();

    private Partida partida;
    private int turnoAtual;
    private int rodadaAtual;
    private int ultimoIndiceJogador;
    private boolean turnoExecutadoNaVez;
    private Double dividaPendente;
    private Jogador credorDividaPendente;
    private boolean eventoFimJogoEmitido;

    public JogoFacade() {
        this(new ParDeDados(), ConfiguracaoTabuleiroPadrao.criarTabuleiroPadrao());
    }

    public JogoFacade(Dado dado, Tabuleiro tabuleiro) {
        this.dado = Objects.requireNonNull(dado, "O dado não pode ser nulo.");
        this.tabuleiro = Objects.requireNonNull(tabuleiro, "O tabuleiro não pode ser nulo.");
    }

    public void registrarObserver(JogoObserver obs) {
        Objects.requireNonNull(obs, "O observer não pode ser nulo.");
        if (!observers.contains(obs)) {
            observers.add(obs);
        }
    }

    public void removerObserver(JogoObserver obs) {
        observers.remove(obs);
    }

    public void configurarPartida(List<String> nomesJogadores) {
        Objects.requireNonNull(nomesJogadores, "A lista de nomes não pode ser nula.");
        if (nomesJogadores.size() < 2) {
            throw new IllegalArgumentException("A partida exige no mínimo 2 jogadores.");
        }

        liberarPropriedadesDoTabuleiro();

        List<Jogador> jogadores = new ArrayList<>();
        for (int i = 0; i < nomesJogadores.size(); i++) {
            String peao = i < PEOES_PADRAO.size() ? PEOES_PADRAO.get(i) : "Peão " + (i + 1);
            jogadores.add(new Jogador(nomesJogadores.get(i), peao, SALDO_INICIAL_PADRAO));
        }

        this.partida = new Partida(tabuleiro, jogadores);
        this.turnoAtual = 0;
        this.rodadaAtual = 1;
        this.ultimoIndiceJogador = 0;
        this.turnoExecutadoNaVez = false;
        this.dividaPendente = null;
        this.credorDividaPendente = null;
        this.eventoFimJogoEmitido = false;

        notificar(new EventoJogo(
                TipoEvento.INICIO_PARTIDA,
                String.format("Partida iniciada com %d jogadores: %s (saldo inicial: R$ %.2f).",
                        jogadores.size(), String.join(", ", nomesJogadores), SALDO_INICIAL_PADRAO),
                jogadores.getFirst(),
                0,
                1,
                SALDO_INICIAL_PADRAO
        ));
    }

    public Optional<Casa> executarTurnoAtual() {
        validarPartidaEmAndamento();
        if (dividaPendente != null) {
            throw new IllegalStateException("Existe uma dívida pendente que precisa ser liquidada antes de continuar.");
        }
        if (turnoExecutadoNaVez) {
            encerrarTurno();
        }

        Jogador jogador = partida.getJogadorAtual();
        int posicaoAntes = jogador.getPosicaoAtual();
        double saldoAntes = jogador.getSaldo();
        boolean estavaPreso = jogador.estaPreso();
        int valorDados = dado.rolar();

        turnoAtual++;
        turnoExecutadoNaVez = true;

        int totalCasas = tabuleiro.getTotalCasas();
        int posAposDados = (posicaoAntes + valorDados) % totalCasas;
        int voltasCompletas = estavaPreso ? 0 : (posicaoAntes + valorDados) / totalCasas;
        Casa casaAlvoDados = tabuleiro.getCasa(posAposDados);

        Optional<Casa> resultado;
        try {
            resultado = partida.executarTurnoAtual(valorDados);
        } catch (SaldoInsuficienteException ex) {
            registrarEventosDeMovimento(jogador, valorDados, casaAlvoDados, posAposDados, voltasCompletas);
            Casa casaFinal = tabuleiro.getCasa(jogador.getPosicaoAtual());
            registrarEventoCartaSeAplicavel(jogador, casaAlvoDados, casaFinal);
            this.dividaPendente = ex.getValorNecessario();
            this.credorDividaPendente = identificarCredor(casaFinal, jogador);
            throw ex;
        }

        if (estavaPreso) {
            registrarEventoTurnoPreso(jogador);
            return resultado;
        }

        registrarEventosDeMovimento(jogador, valorDados, casaAlvoDados, posAposDados, voltasCompletas);
        Casa casaFinal = tabuleiro.getCasa(jogador.getPosicaoAtual());
        registrarEventoCartaSeAplicavel(jogador, casaAlvoDados, casaFinal);
        registrarEventosDeEfeito(jogador, casaFinal, valorDados, saldoAntes, voltasCompletas);

        if (jogador.estaFalido()) {
            notificar(new EventoJogo(
                    TipoEvento.FALENCIA,
                    jogador.getNome() + " declarou falência e suas propriedades foram liberadas.",
                    jogador,
                    turnoAtual,
                    rodadaAtual
            ));
        }

        verificarEEmitirFimDeJogo();
        return resultado;
    }

    public void encerrarTurno() {
        validarPartidaEmAndamento();
        if (dividaPendente != null) {
            throw new IllegalStateException("Resolva a dívida pendente antes de encerrar o turno.");
        }
        partida.avancarParaProximoJogador();
        int novoIndice = partida.getJogadores().indexOf(partida.getJogadorAtual());
        if (novoIndice <= ultimoIndiceJogador) {
            rodadaAtual++;
        }
        ultimoIndiceJogador = novoIndice;
        turnoExecutadoNaVez = false;
    }

    public void comprarPropriedadeAtual() {
        validarPartidaEmAndamento();
        Jogador jogador = partida.getJogadorAtual();
        Casa casaAtual = tabuleiro.getCasa(jogador.getPosicaoAtual());
        if (!(casaAtual instanceof Propriedade propriedade)) {
            throw new IllegalStateException("A casa atual '" + casaAtual.getNome() + "' não é uma propriedade.");
        }
        propriedade.comprar(jogador);
        notificar(new EventoJogo(
                TipoEvento.COMPRA_PROPRIEDADE,
                String.format("%s comprou %s por R$ %.2f.",
                        jogador.getNome(), propriedade.getNome(), propriedade.getValorCompra()),
                jogador,
                turnoAtual,
                rodadaAtual,
                propriedade.getValorCompra()
        ));
    }

    public boolean podeComprarPropriedadeAtual() {
        if (partida == null || partida.isJogoEncerrado()) {
            return false;
        }
        Jogador jogador = partida.getJogadorAtual();
        Casa casaAtual = tabuleiro.getCasa(jogador.getPosicaoAtual());
        return casaAtual instanceof Propriedade propriedade
                && propriedade.isDisponivelParaCompra()
                && jogador.getSaldo() >= propriedade.getValorCompra();
    }

    public void construirMelhoria(Propriedade propriedade) {
        validarPartidaEmAndamento();
        Objects.requireNonNull(propriedade, "A propriedade não pode ser nula.");
        Jogador jogador = partida.getJogadorAtual();
        if (!jogador.equals(propriedade.getProprietario())) {
            throw new IllegalStateException(
                    jogador.getNome() + " não é o proprietário de '" + propriedade.getNome() + "'.");
        }
        propriedade.construirMelhoria();
        notificar(new EventoJogo(
                TipoEvento.MELHORIA_CONSTRUIDA,
                String.format("%s construiu melhoria (nível %d) em %s por R$ %.2f.",
                        jogador.getNome(), propriedade.getNivelMelhoria(),
                        propriedade.getNome(), propriedade.getCustoMelhoria()),
                jogador,
                turnoAtual,
                rodadaAtual,
                propriedade.getCustoMelhoria()
        ));
    }

    public boolean tentarConstruirMelhoriaNaCasaAtual() {
        if (partida == null || partida.isJogoEncerrado()) {
            return false;
        }
        Jogador jogador = partida.getJogadorAtual();
        Casa casaAtual = tabuleiro.getCasa(jogador.getPosicaoAtual());
        if (casaAtual instanceof Propriedade propriedade
                && propriedade.permiteMelhoria()
                && jogador.equals(propriedade.getProprietario())
                && propriedade.getNivelMelhoria() < Propriedade.NIVEL_MAXIMO_MELHORIA
                && jogador.getSaldo() >= propriedade.getCustoMelhoria()) {
            construirMelhoria(propriedade);
            return true;
        }
        return false;
    }

    public double venderMelhoria(Propriedade propriedade) {
        validarPartidaEmAndamento();
        Objects.requireNonNull(propriedade, "A propriedade não pode ser nula.");
        Jogador jogador = partida.getJogadorAtual();
        if (!jogador.equals(propriedade.getProprietario())) {
            throw new IllegalStateException(
                    jogador.getNome() + " não é o proprietário de '" + propriedade.getNome() + "'.");
        }
        double valorRecebido = propriedade.venderMelhoria();
        notificar(new EventoJogo(
                TipoEvento.LIQUIDACAO_BEM,
                String.format("%s vendeu uma melhoria de %s ao banco por R$ %.2f.",
                        jogador.getNome(), propriedade.getNome(), valorRecebido),
                jogador,
                turnoAtual,
                rodadaAtual,
                valorRecebido
        ));
        return valorRecebido;
    }

    public double venderPropriedade(Propriedade propriedade) {
        validarPartidaEmAndamento();
        Objects.requireNonNull(propriedade, "A propriedade não pode ser nula.");
        Jogador jogador = partida.getJogadorAtual();
        if (!jogador.equals(propriedade.getProprietario())) {
            throw new IllegalStateException(
                    jogador.getNome() + " não é o proprietário de '" + propriedade.getNome() + "'.");
        }
        double valorRecebido = propriedade.venderAoBanco();
        notificar(new EventoJogo(
                TipoEvento.LIQUIDACAO_BEM,
                String.format("%s vendeu %s ao banco por R$ %.2f.",
                        jogador.getNome(), propriedade.getNome(), valorRecebido),
                jogador,
                turnoAtual,
                rodadaAtual,
                valorRecebido
        ));
        return valorRecebido;
    }

    public void liquidarBensParaDividaPendente() {
        validarPartidaEmAndamento();
        if (dividaPendente == null) {
            throw new IllegalStateException("Não há dívida pendente para o jogador atual.");
        }

        Jogador devedor = partida.getJogadorAtual();
        double divida = dividaPendente;
        Jogador credor = credorDividaPendente;

        while (devedor.getSaldo() < divida) {
            List<Propriedade> bens = tabuleiro.getPropriedadesDoJogador(devedor);
            if (bens.isEmpty()) {
                break;
            }
            Optional<Propriedade> comMelhoria = bens.stream()
                    .filter(p -> p.getNivelMelhoria() > 0)
                    .findFirst();
            if (comMelhoria.isPresent()) {
                venderMelhoria(comMelhoria.get());
            } else {
                Propriedade maisBarata = bens.stream()
                        .min(Comparator.comparingDouble(Propriedade::getValorCompra))
                        .orElseThrow();
                venderPropriedade(maisBarata);
            }
        }

        dividaPendente = null;
        credorDividaPendente = null;

        boolean faliu = partida.pagarObrigacao(devedor, credor, divida);
        Casa casaAtual = tabuleiro.getCasa(devedor.getPosicaoAtual());
        if (credor != null) {
            notificar(new EventoJogo(
                    TipoEvento.PAGAMENTO_ALUGUEL,
                    String.format("%s pagou R$ %.2f de aluguel para %s em %s.",
                            devedor.getNome(), divida, credor.getNome(), casaAtual.getNome()),
                    devedor,
                    turnoAtual,
                    rodadaAtual,
                    divida
            ));
        } else if (casaAtual instanceof CasaImposto) {
            notificar(new EventoJogo(
                    TipoEvento.IMPOSTO_PAGO,
                    String.format("%s pagou R$ %.2f de imposto em %s.",
                            devedor.getNome(), divida, casaAtual.getNome()),
                    devedor,
                    turnoAtual,
                    rodadaAtual,
                    divida
            ));
        }

        if (faliu) {
            notificar(new EventoJogo(
                    TipoEvento.FALENCIA,
                    devedor.getNome() + " declarou falência após tentativa de liquidação.",
                    devedor,
                    turnoAtual,
                    rodadaAtual
            ));
        }
        verificarEEmitirFimDeJogo();
    }

    public boolean temDividaPendente() {
        return dividaPendente != null;
    }

    public boolean estaJogadorAtualPreso() {
        return partida != null && !partida.isJogoEncerrado() && partida.getJogadorAtual().estaPreso();
    }

    public boolean jogadorAtualPossuiCartaSairLivrePrisao() {
        return partida != null && !partida.isJogoEncerrado() && partida.getJogadorAtual().possuiCartaSairLivrePrisao();
    }

    public boolean podePagarFiancaAtual() {
        if (partida == null || partida.isJogoEncerrado()) {
            return false;
        }
        Jogador jogador = partida.getJogadorAtual();
        return jogador.getEstado() instanceof EstadoPreso preso
                && jogador.getSaldo() >= preso.getValorFianca();
    }

    public void pagarFiancaAtual() {
        validarPartidaEmAndamento();
        Jogador jogador = partida.getJogadorAtual();
        double valorFianca = (jogador.getEstado() instanceof EstadoPreso preso) ? preso.getValorFianca() : 0.0;
        jogador.pagarFianca();
        notificar(new EventoJogo(
                TipoEvento.PRISAO,
                String.format("%s pagou fiança de R$ %.2f e saiu da Prisão.", jogador.getNome(), valorFianca),
                jogador,
                turnoAtual,
                rodadaAtual,
                valorFianca
        ));
    }

    public void usarCartaSairLivrePrisaoAtual() {
        validarPartidaEmAndamento();
        Jogador jogador = partida.getJogadorAtual();
        jogador.usarCartaSairLivrePrisao();
        notificar(new EventoJogo(
                TipoEvento.PRISAO,
                jogador.getNome() + " usou a carta Habeas Corpus e saiu da Prisão.",
                jogador,
                turnoAtual,
                rodadaAtual
        ));
    }

    public void proporNegociacao(PropostaNegociacao proposta) {
        validarPartidaEmAndamento();
        partida.negociar(proposta);
        notificar(new EventoJogo(
                TipoEvento.NEGOCIACAO,
                String.format("%s negociou com %s (ofereceu R$ %.2f e %d propriedade(s); pediu R$ %.2f e %d propriedade(s)).",
                        proposta.getProponente().getNome(),
                        proposta.getDestinatario().getNome(),
                        proposta.getValorOferecido(),
                        proposta.getPropriedadesOferecidas().size(),
                        proposta.getValorPedido(),
                        proposta.getPropriedadesPedidas().size()),
                proposta.getProponente(),
                turnoAtual,
                rodadaAtual,
                proposta.getValorOferecido() + proposta.getValorPedido()
        ));
    }

    public EstadoPartida getEstadoAtual() {
        if (partida == null) {
            return new EstadoPartida(false, false, 0, 0, null, null, null, List.of(), List.of());
        }
        Jogador atual = partida.getJogadorAtual();
        Casa casaAtual = tabuleiro.getCasa(atual.getPosicaoAtual());
        return new EstadoPartida(
                true,
                partida.isJogoEncerrado(),
                turnoAtual,
                rodadaAtual,
                atual,
                casaAtual,
                partida.getVencedor().orElse(null),
                partida.getJogadores(),
                partida.getJogadoresAtivos()
        );
    }

    public boolean isJogoEncerrado() {
        return partida != null && partida.isJogoEncerrado();
    }

    public double calcularPatrimonioTotal(Jogador jogador) {
        Objects.requireNonNull(jogador, "O jogador não pode ser nulo.");
        double total = jogador.getSaldo();
        for (Propriedade propriedade : tabuleiro.getPropriedadesDoJogador(jogador)) {
            total += propriedade.getValorCompra() + (propriedade.getNivelMelhoria() * propriedade.getCustoMelhoria());
        }
        return total;
    }

    public Tabuleiro getTabuleiro() {
        return tabuleiro;
    }

    private void registrarEventoTurnoPreso(Jogador jogador) {
        if (jogador.estaPreso()) {
            EstadoPreso preso = (EstadoPreso) jogador.getEstado();
            notificar(new EventoJogo(
                    TipoEvento.PRISAO,
                    String.format("%s permanece preso (%d/%d rodadas).",
                            jogador.getNome(), preso.getRodadasCumpridas(), EstadoPreso.MAX_RODADAS_PRESO),
                    jogador,
                    turnoAtual,
                    rodadaAtual
            ));
        } else {
            notificar(new EventoJogo(
                    TipoEvento.PRISAO,
                    jogador.getNome() + " cumpriu o tempo na Prisão e está livre para o próximo turno.",
                    jogador,
                    turnoAtual,
                    rodadaAtual
            ));
        }
    }

    private void registrarEventosDeMovimento(Jogador jogador,
                                             int valorDados,
                                             Casa casaAlvoDados,
                                             int posAposDados,
                                             int voltasCompletas) {
        notificar(new EventoJogo(
                TipoEvento.MOVIMENTACAO,
                String.format("%s rolou %d e parou em %s (posição %d).",
                        jogador.getNome(), valorDados, casaAlvoDados.getNome(), posAposDados),
                jogador,
                turnoAtual,
                rodadaAtual
        ));
        if (voltasCompletas > 0 && tabuleiro.getCasa(0) instanceof CasaInicio inicio) {
            double bonusTotal = voltasCompletas * inicio.getValorBonus();
            notificar(new EventoJogo(
                    TipoEvento.VOLTA_COMPLETA,
                    String.format("%s completou %d volta(s) e recebeu R$ %.2f de bônus.",
                            jogador.getNome(), voltasCompletas, bonusTotal),
                    jogador,
                    turnoAtual,
                    rodadaAtual,
                    bonusTotal
            ));
        }
    }

    private void registrarEventoCartaSeAplicavel(Jogador jogador, Casa casaAlvoDados, Casa casaFinal) {
        if (!(casaAlvoDados instanceof CasaSorteReves casaSorteReves)) {
            return;
        }
        CartaCommand carta = casaSorteReves.getUltimaCartaSacada();
        if (carta == null) {
            return;
        }
        double valorCarta = 0.0;
        if (carta instanceof GanharDinheiroCommand ganhar) {
            valorCarta = ganhar.getValor();
        } else if (carta instanceof PagarTaxaCommand pagar) {
            valorCarta = pagar.getValor();
        }

        notificar(new EventoJogo(
                TipoEvento.CARTA_SORTE_REVES,
                jogador.getNome() + " retirou a carta: " + carta.getDescricao() + ".",
                jogador,
                turnoAtual,
                rodadaAtual,
                valorCarta
        ));

        if (carta instanceof MoverParaCasaCommand) {
            notificar(new EventoJogo(
                    TipoEvento.MOVIMENTACAO,
                    String.format("%s foi movido pela carta para %s (posição %d).",
                            jogador.getNome(), casaFinal.getNome(), jogador.getPosicaoAtual()),
                    jogador,
                    turnoAtual,
                    rodadaAtual
            ));
        }
    }

    private void registrarEventosDeEfeito(Jogador jogador,
                                          Casa casaFinal,
                                          int valorDados,
                                          double saldoAntes,
                                          int voltasCompletas) {
        if (casaFinal instanceof Propriedade propriedade
                && !propriedade.isDisponivelParaCompra()
                && !propriedade.getProprietario().equals(jogador)) {
            double valorAluguel = propriedade.calcularAluguel(valorDados);
            double valorRegistrado = valorAluguel;
            if (jogador.estaFalido()) {
                double bonusVolta = (voltasCompletas > 0 && tabuleiro.getCasa(0) instanceof CasaInicio inicio)
                        ? voltasCompletas * inicio.getValorBonus()
                        : 0.0;
                valorRegistrado = Math.min(valorAluguel, saldoAntes + bonusVolta);
            }
            notificar(new EventoJogo(
                    TipoEvento.PAGAMENTO_ALUGUEL,
                    String.format("%s pagou R$ %.2f de aluguel para %s em %s.",
                            jogador.getNome(), valorRegistrado,
                            propriedade.getProprietario().getNome(), propriedade.getNome()),
                    jogador,
                    turnoAtual,
                    rodadaAtual,
                    valorRegistrado
            ));
        } else if (casaFinal instanceof CasaImposto imposto && !jogador.estaFalido()) {
            notificar(new EventoJogo(
                    TipoEvento.IMPOSTO_PAGO,
                    String.format("%s pagou R$ %.2f de imposto em %s.",
                            jogador.getNome(), imposto.getValorImposto(), imposto.getNome()),
                    jogador,
                    turnoAtual,
                    rodadaAtual,
                    imposto.getValorImposto()
            ));
        } else if (casaFinal instanceof CasaVaParaPrisao || jogador.estaPreso()) {
            notificar(new EventoJogo(
                    TipoEvento.PRISAO,
                    jogador.getNome() + " foi enviado para a Prisão.",
                    jogador,
                    turnoAtual,
                    rodadaAtual
            ));
        }
    }

    private void verificarEEmitirFimDeJogo() {
        if (!partida.isJogoEncerrado() || eventoFimJogoEmitido) {
            return;
        }
        Jogador vencedor = partida.getVencedor().orElseThrow();
        double patrimonio = calcularPatrimonioTotal(vencedor);
        eventoFimJogoEmitido = true;

        notificar(new EventoJogo(
                TipoEvento.FIM_JOGO,
                String.format("Partida encerrada! Vencedor: %s (Patrimônio total: R$ %.2f, Turnos: %d, Rodadas: %d).",
                        vencedor.getNome(), patrimonio, turnoAtual, rodadaAtual),
                vencedor,
                turnoAtual,
                rodadaAtual,
                patrimonio
        ));
    }

    private Jogador identificarCredor(Casa casaAtual, Jogador devedor) {
        if (casaAtual instanceof Propriedade propriedade
                && !propriedade.isDisponivelParaCompra()
                && !propriedade.getProprietario().equals(devedor)) {
            return propriedade.getProprietario();
        }
        return null;
    }

    private void liberarPropriedadesDoTabuleiro() {
        for (int i = 0; i < tabuleiro.getTotalCasas(); i++) {
            if (tabuleiro.getCasa(i) instanceof Propriedade propriedade) {
                propriedade.liberarPropriedade();
            }
        }
    }

    private void validarPartidaEmAndamento() {
        if (partida == null) {
            throw new IllegalStateException("A partida ainda não foi configurada.");
        }
        if (partida.isJogoEncerrado()) {
            throw new IllegalStateException("A partida já foi encerrada.");
        }
    }

    private void notificar(EventoJogo evento) {
        for (JogoObserver observer : List.copyOf(observers)) {
            observer.onEvento(evento);
        }
    }
}