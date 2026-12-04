# 🤖 Usando IA como Copiloto para Criar Novas Features: API de Tarefas

![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.3-green)
![IA](https://img.shields.io/badge/IA-Copiloto-blue)
![dio.me](https://img.shields.io/badge/dio-me-ff2d55)

Projeto do desafio **"Usando IA Como Copiloto para Criar Novas Features no Seu Projeto"**, da formação **Globant: Java & Spring Boot AI Developer** da [DIO](https://www.dio.me/).

A ideia foi partir de uma API simples de tarefas (criar, listar e concluir) e usar um **copiloto de IA** em seus diferentes modos (**Ask, Plan, Agent e Study**) para planejar, implementar, testar e entender uma nova feature.

---

## ✨ Feature criada com o copiloto

**Prioridade, prazo e acompanhamento de tarefas atrasadas**

| Antes | Depois |
|-------|--------|
| Tarefa tinha só `titulo` e `concluida` | Tarefa ganhou `prioridade` (BAIXA, MEDIA, ALTA) e `prazo` (data) |
| Listagem sem ordem definida | Listagem ordenada por prioridade e depois pelo prazo mais próximo |
| Sem filtros | `GET /tarefas?prioridade=ALTA` |
| Não havia como saber o que estava atrasado | `GET /tarefas/atrasadas` |
| Sem visão geral | `GET /tarefas/resumo` com total, concluídas, atrasadas e pendentes por prioridade |

Também foram adicionadas validações (título obrigatório, prioridade padrão `MEDIA`), respostas **404** e **400** e **testes unitários** com JUnit 5.

---

## 🧩 Como usei cada modo do copiloto

| Modo | Para que usei | Resultado |
|------|---------------|-----------|
| ❓ **Ask** | Entender o fluxo atual da API sem alterar nada | Mapa de onde mexer: `Tarefa`, `TarefaService` e `TarefaController` |
| 🧭 **Plan** | Planejar a feature antes de codar | Plano em etapas, critérios de aceite e casos de borda (sem prazo, vence hoje, concluída e vencida) |
| 🤖 **Agent** | Implementar o plano em vários arquivos | Código da feature, tratamento de erros e testes |
| 📚 **Study** | Fixar o aprendizado | Exercícios sobre `Clock`, `Comparator.nullsLast` e um novo endpoint para eu mesmo implementar |

📄 Os prompts completos estão em [`prompts/prompts-copiloto.md`](prompts/prompts-copiloto.md).

### Pontos que revisei no código gerado
- **Data testável:** em vez de `LocalDate.now()` direto no serviço, um `Clock` injetado, para que o teste de "tarefas atrasadas" não dependa do dia em que roda.
- **Regra de atraso:** uma tarefa que **vence hoje** não está atrasada; só é atrasada se o prazo **já passou** e ela não foi concluída.
- **Resumo completo:** todas as prioridades aparecem no resumo, mesmo com `0` tarefas.

---

## 📁 Estrutura

```
├── pom.xml
├── prompts/
│   └── prompts-copiloto.md        # prompts usados em cada modo
└── src/
    ├── main/java/br/dio/tarefas/
    │   ├── TarefasApplication.java
    │   ├── Tarefa.java            # record + enum Prioridade
    │   ├── TarefaService.java     # regras, filtro, atrasadas e resumo
    │   └── TarefaController.java  # endpoints REST
    └── test/java/br/dio/tarefas/
        └── TarefaServiceTest.java # testes JUnit 5
```

---

## ▶️ Como executar

Pré-requisitos: **Java 21** e **Maven**.

```bash
mvn spring-boot:run   # sobe a API em http://localhost:8080
mvn test              # roda os testes
```

### Exemplos de requisições

```bash
# criar tarefas
curl -X POST localhost:8080/tarefas -H "Content-Type: application/json" \
  -d '{"titulo":"Estudar Spring AI","prioridade":"ALTA","prazo":"2026-12-10"}'

curl -X POST localhost:8080/tarefas -H "Content-Type: application/json" \
  -d '{"titulo":"Pagar conta de luz","prioridade":"MEDIA","prazo":"2026-12-01"}'

# listar (ordenado por prioridade e prazo)
curl localhost:8080/tarefas

# filtrar por prioridade
curl "localhost:8080/tarefas?prioridade=ALTA"

# concluir
curl -X PATCH localhost:8080/tarefas/1/concluir

# tarefas atrasadas
curl localhost:8080/tarefas/atrasadas

# resumo
curl localhost:8080/tarefas/resumo
```

Exemplo de resposta do resumo:

```json
{
  "total": 2,
  "concluidas": 1,
  "atrasadas": 1,
  "pendentesPorPrioridade": { "BAIXA": 0, "MEDIA": 1, "ALTA": 0 }
}
```

---

## 🧠 O que aprendi

- **Ask → Plan → Agent → Study** funciona como um fluxo: primeiro entender, depois planejar, então executar e, por fim, consolidar o aprendizado.
- O copiloto acelera muito, mas **revisar o que ele gera é obrigatório**: os pontos acima saíram dessa revisão.
- Pedir **critérios de aceite e casos de borda no modo Plan** deixa o código gerado no modo Agent muito melhor.
- Injetar `Clock` é um jeito simples de deixar regras que dependem de data fáceis de testar.
