# Prompts usados com o copiloto

Estes são os prompts que usei, um para cada modo do copiloto, para criar a feature de **prioridade, prazo, tarefas atrasadas e resumo** na API de tarefas.

---

## ❓ Ask: entender o código sem alterar nada

```
Modo ASK. Não altere nenhum arquivo.
Estou num projeto Spring Boot 3 (Java 21) com uma API de tarefas em memória
(TarefaController, TarefaService e o record Tarefa).
1. Explique o fluxo de uma requisição POST /tarefas até a tarefa ser guardada no Map.
2. Por que o serviço usa ConcurrentHashMap e AtomicLong?
3. Quais pontos do código eu teria que mudar para adicionar prioridade e prazo às tarefas?
Responda em português e cite o nome dos arquivos e métodos.
```

## 🧭 Plan: planejar a feature antes de codar

```
Modo PLAN. Ainda não gere código.
Quero adicionar à API de tarefas:
- prioridade (BAIXA, MEDIA, ALTA), com MEDIA como padrão;
- prazo (LocalDate, opcional);
- GET /tarefas?prioridade=ALTA para filtrar;
- GET /tarefas/atrasadas (pendentes com prazo vencido);
- GET /tarefas/resumo (total, concluídas, atrasadas e pendentes por prioridade).
Monte um plano em etapas, com os arquivos afetados, os critérios de aceite
e os casos de borda (tarefa sem prazo, tarefa que vence hoje, tarefa concluída e vencida).
Diga também como deixar a data de "hoje" testável.
```

## 🤖 Agent: implementar o plano

```
Modo AGENT. Implemente o plano aprovado acima.
Regras:
- Java 21, Spring Boot 3, sem banco (continua em memória);
- injete um java.time.Clock no TarefaService para os testes controlarem a data;
- ordene as listagens por prioridade (ALTA primeiro) e depois pelo prazo mais próximo;
- retorne 404 para tarefa inexistente e 400 para título vazio;
- crie testes JUnit 5 cobrindo filtro, atrasadas, resumo e validações.
Ao final, liste os arquivos alterados e como rodar os testes.
```

## 📚 Study: aprender com o que foi feito

```
Modo STUDY. Seja meu tutor, não me dê a resposta pronta.
Com base na feature de tarefas atrasadas que acabamos de criar:
1. Me faça 3 perguntas sobre por que injetar Clock é melhor que chamar LocalDate.now() direto.
2. Explique a diferença entre Comparator.nullsLast e nullsFirst com um exemplo.
3. Proponha um pequeno exercício para eu mesmo adicionar o endpoint DELETE /tarefas/{id}.
Vá aumentando a dificuldade aos poucos e corrija minhas respostas.
```
