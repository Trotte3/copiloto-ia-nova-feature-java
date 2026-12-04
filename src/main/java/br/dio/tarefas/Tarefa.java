package br.dio.tarefas;

import java.time.LocalDate;

/**
 * Representa uma tarefa da lista.
 *
 * Nova feature (criada com o copiloto): campos "prioridade" e "prazo",
 * usados para filtrar tarefas e identificar as que estão atrasadas.
 */
public record Tarefa(Long id, String titulo, boolean concluida, Prioridade prioridade, LocalDate prazo) {

    public enum Prioridade { BAIXA, MEDIA, ALTA }

    public Tarefa {
        if (titulo == null || titulo.isBlank()) {
            throw new IllegalArgumentException("O título da tarefa é obrigatório");
        }
        if (prioridade == null) {
            prioridade = Prioridade.MEDIA;
        }
    }

    public Tarefa comId(Long novoId) {
        return new Tarefa(novoId, titulo, concluida, prioridade, prazo);
    }

    public Tarefa concluir() {
        return new Tarefa(id, titulo, true, prioridade, prazo);
    }

    /** Uma tarefa está atrasada quando não foi concluída e o prazo já passou. */
    public boolean atrasadaEm(LocalDate hoje) {
        return !concluida && prazo != null && prazo.isBefore(hoje);
    }
}
