package br.dio.tarefas;

import br.dio.tarefas.Tarefa.Prioridade;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TarefaServiceTest {

    private static final LocalDate HOJE = LocalDate.of(2026, 12, 4);
    private TarefaService service;

    @BeforeEach
    void setUp() {
        var clock = Clock.fixed(HOJE.atStartOfDay(ZoneId.of("UTC")).toInstant(), ZoneId.of("UTC"));
        service = new TarefaService(clock);
    }

    private Tarefa nova(String titulo, Prioridade prioridade, LocalDate prazo) {
        return service.criar(new Tarefa(null, titulo, false, prioridade, prazo));
    }

    @Test
    @DisplayName("Lista ordenada por prioridade e depois pelo prazo")
    void listaOrdenada() {
        nova("Baixa", Prioridade.BAIXA, HOJE);
        nova("Alta depois", Prioridade.ALTA, HOJE.plusDays(5));
        nova("Alta antes", Prioridade.ALTA, HOJE.plusDays(1));

        var titulos = service.listar().stream().map(Tarefa::titulo).toList();

        assertEquals(java.util.List.of("Alta antes", "Alta depois", "Baixa"), titulos);
    }

    @Test
    @DisplayName("Filtra tarefas pela prioridade")
    void filtraPorPrioridade() {
        nova("A", Prioridade.ALTA, null);
        nova("B", Prioridade.BAIXA, null);
        nova("C", Prioridade.ALTA, null);

        assertEquals(2, service.listarPorPrioridade(Prioridade.ALTA).size());
        assertEquals(1, service.listarPorPrioridade(Prioridade.BAIXA).size());
        assertTrue(service.listarPorPrioridade(Prioridade.MEDIA).isEmpty());
    }

    @Test
    @DisplayName("Somente tarefas pendentes com prazo vencido são atrasadas")
    void atrasadas() {
        nova("Vencida", Prioridade.MEDIA, HOJE.minusDays(1));
        var vencidaConcluida = nova("Vencida mas feita", Prioridade.MEDIA, HOJE.minusDays(3));
        service.concluir(vencidaConcluida.id());
        nova("Vence hoje", Prioridade.MEDIA, HOJE);
        nova("Sem prazo", Prioridade.MEDIA, null);

        var atrasadas = service.listarAtrasadas();

        assertEquals(1, atrasadas.size());
        assertEquals("Vencida", atrasadas.get(0).titulo());
    }

    @Test
    @DisplayName("Resumo conta concluídas, atrasadas e pendentes por prioridade")
    void resumo() {
        nova("A1", Prioridade.ALTA, HOJE.minusDays(2));
        nova("A2", Prioridade.ALTA, null);
        var feita = nova("B1", Prioridade.BAIXA, null);
        service.concluir(feita.id());

        var resumo = service.resumo();

        assertEquals(3, resumo.total());
        assertEquals(1, resumo.concluidas());
        assertEquals(1, resumo.atrasadas());
        assertEquals(2L, resumo.pendentesPorPrioridade().get(Prioridade.ALTA));
        assertEquals(0L, resumo.pendentesPorPrioridade().get(Prioridade.BAIXA));
        assertEquals(0L, resumo.pendentesPorPrioridade().get(Prioridade.MEDIA));
    }

    @Test
    @DisplayName("Prioridade padrão é MEDIA e título é obrigatório")
    void validacoes() {
        var t = service.criar(new Tarefa(null, "Sem prioridade", false, null, null));
        assertEquals(Prioridade.MEDIA, t.prioridade());
        assertThrows(IllegalArgumentException.class, () -> new Tarefa(null, " ", false, Prioridade.ALTA, null));
    }

    @Test
    @DisplayName("Concluir tarefa inexistente lança exceção")
    void concluirInexistente() {
        assertThrows(NoSuchElementException.class, () -> service.concluir(99L));
    }
}
