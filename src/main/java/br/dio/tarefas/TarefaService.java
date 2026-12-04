package br.dio.tarefas;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class TarefaService {

    private final Map<Long, Tarefa> tarefas = new ConcurrentHashMap<>();
    private final AtomicLong sequencia = new AtomicLong();
    private final Clock clock;

    public TarefaService() {
        this(Clock.systemDefaultZone());
    }

    TarefaService(Clock clock) {
        this.clock = clock;
    }

    public Tarefa criar(Tarefa nova) {
        var tarefa = nova.comId(sequencia.incrementAndGet());
        tarefas.put(tarefa.id(), tarefa);
        return tarefa;
    }

    public List<Tarefa> listar() {
        return ordenar(new ArrayList<>(tarefas.values()));
    }

    public Tarefa concluir(Long id) {
        var tarefa = tarefas.get(id);
        if (tarefa == null) {
            throw new NoSuchElementException("Tarefa " + id + " não encontrada");
        }
        var concluida = tarefa.concluir();
        tarefas.put(id, concluida);
        return concluida;
    }

    // ---------- Nova feature desenvolvida com o copiloto ----------

    /** Filtra as tarefas pela prioridade informada. */
    public List<Tarefa> listarPorPrioridade(Tarefa.Prioridade prioridade) {
        return ordenar(tarefas.values().stream()
                .filter(t -> t.prioridade() == prioridade)
                .toList());
    }

    /** Lista as tarefas pendentes com prazo vencido, das mais urgentes para as menos urgentes. */
    public List<Tarefa> listarAtrasadas() {
        var hoje = LocalDate.now(clock);
        return ordenar(tarefas.values().stream()
                .filter(t -> t.atrasadaEm(hoje))
                .toList());
    }

    /** Resumo da lista: total, concluídas, atrasadas e pendentes por prioridade. */
    public Resumo resumo() {
        var hoje = LocalDate.now(clock);
        Map<Tarefa.Prioridade, Long> pendentes = new EnumMap<>(Tarefa.Prioridade.class);
        for (var p : Tarefa.Prioridade.values()) {
            pendentes.put(p, 0L);
        }
        long concluidas = 0;
        long atrasadas = 0;
        for (var t : tarefas.values()) {
            if (t.concluida()) {
                concluidas++;
            } else {
                pendentes.merge(t.prioridade(), 1L, Long::sum);
            }
            if (t.atrasadaEm(hoje)) {
                atrasadas++;
            }
        }
        return new Resumo(tarefas.size(), concluidas, atrasadas, pendentes);
    }

    public record Resumo(long total, long concluidas, long atrasadas, Map<Tarefa.Prioridade, Long> pendentesPorPrioridade) {
    }

    /** Ordena por prioridade (ALTA primeiro) e depois pelo prazo mais próximo. */
    private List<Tarefa> ordenar(List<Tarefa> lista) {
        return lista.stream()
                .sorted(Comparator.comparing(Tarefa::prioridade, Comparator.reverseOrder())
                        .thenComparing(Tarefa::prazo, Comparator.nullsLast(Comparator.naturalOrder()))
                        .thenComparing(Tarefa::id))
                .toList();
    }
}
