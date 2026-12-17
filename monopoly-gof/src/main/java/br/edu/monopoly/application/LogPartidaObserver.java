package br.edu.monopoly.application;

import br.edu.monopoly.domain.event.EventoJogo;
import br.edu.monopoly.domain.event.JogoObserver;
import br.edu.monopoly.domain.event.TipoEvento;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class LogPartidaObserver implements JogoObserver {

    public record ResumoPartida(
            String nomeVencedor,
            double patrimonioTotalVencedor,
            int turnosJogados,
            int rodadasJogadas,
            int totalEventos,
            int totalCompras,
            int totalMelhorias,
            int totalAlugueis,
            int totalCartasSorteReves,
            int totalPrisoes,
            int totalNegociacoes,
            int totalFalencias
    ) {
        public String formatar() {
            return String.format("""
                    === RESUMO DA PARTIDA ===
                    Vencedor: %s
                    Patrimônio total do vencedor: R$ %.2f
                    Turnos jogados: %d
                    Rodadas jogadas: %d
                    Total de eventos registrados: %d
                    Compras de propriedades: %d
                    Melhorias construídas: %d
                    Pagamentos de aluguel: %d
                    Cartas Sorte/Revés executadas: %d
                    Ocorrências de prisão: %d
                    Negociações realizadas: %d
                    Falências registradas: %d
                    =========================""",
                    nomeVencedor != null ? nomeVencedor : "Indefinido (partida em andamento)",
                    patrimonioTotalVencedor,
                    turnosJogados,
                    rodadasJogadas,
                    totalEventos,
                    totalCompras,
                    totalMelhorias,
                    totalAlugueis,
                    totalCartasSorteReves,
                    totalPrisoes,
                    totalNegociacoes,
                    totalFalencias
            );
        }
    }

    private final List<EventoJogo> historico = new ArrayList<>();
    private final Map<TipoEvento, Integer> contadores = new EnumMap<>(TipoEvento.class);

    private String nomeVencedor;
    private double patrimonioTotalVencedor;
    private int turnosJogados;
    private int rodadasJogadas;

    @Override
    public void onEvento(EventoJogo evento) {
        Objects.requireNonNull(evento, "O evento não pode ser nulo.");
        historico.add(evento);
        contadores.merge(evento.tipo(), 1, Integer::sum);

        if (evento.turno() > turnosJogados) {
            turnosJogados = evento.turno();
        }
        if (evento.rodada() > rodadasJogadas) {
            rodadasJogadas = evento.rodada();
        }
        if (evento.tipo() == TipoEvento.FIM_JOGO) {
            nomeVencedor = evento.jogador() != null ? evento.jogador().getNome() : null;
            patrimonioTotalVencedor = evento.valor();
        }
    }

    public List<EventoJogo> getHistorico() {
        return List.copyOf(historico);
    }

    public List<EventoJogo> getEventosPorTipo(TipoEvento tipo) {
        Objects.requireNonNull(tipo, "O tipo do evento não pode ser nulo.");
        return historico.stream()
                .filter(evento -> evento.tipo() == tipo)
                .toList();
    }

    public ResumoPartida gerarResumo() {
        return new ResumoPartida(
                nomeVencedor,
                patrimonioTotalVencedor,
                turnosJogados,
                rodadasJogadas,
                historico.size(),
                contadores.getOrDefault(TipoEvento.COMPRA_PROPRIEDADE, 0),
                contadores.getOrDefault(TipoEvento.MELHORIA_CONSTRUIDA, 0),
                contadores.getOrDefault(TipoEvento.PAGAMENTO_ALUGUEL, 0),
                contadores.getOrDefault(TipoEvento.CARTA_SORTE_REVES, 0),
                contadores.getOrDefault(TipoEvento.PRISAO, 0),
                contadores.getOrDefault(TipoEvento.NEGOCIACAO, 0),
                contadores.getOrDefault(TipoEvento.FALENCIA, 0)
        );
    }

    public void limpar() {
        historico.clear();
        contadores.clear();
        nomeVencedor = null;
        patrimonioTotalVencedor = 0.0;
        turnosJogados = 0;
        rodadasJogadas = 0;
    }
}