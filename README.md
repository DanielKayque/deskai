# DeskAI

API de service desk que usa IA para sugerir a prioridade dos tickets de suporte.

O cliente abre um ticket, a API responde na hora e, em segundo plano, um modelo de linguagem classifica o chamado como `LOW`, `MEDIUM`, `HIGH` ou `CRITICAL` e justifica a escolha. A sugestão foi pensada para apoiar um analista humano, que terá a decisão final.

> **Status:** projeto de portfólio em desenvolvimento. O fluxo de criação e classificação está implementado; a consulta e a revisão humana ainda não. Veja [o que falta](#o-que-falta).

## Por que este projeto existe

Chamar um modelo de IA é a parte fácil. O objetivo aqui é estudar o que vem em volta:

- **E se a IA estiver lenta ou fora do ar?** O ticket é salvo mesmo assim, e a classificação acontece depois, com novas tentativas.
- **E se a mensageria cair logo após salvar o ticket?** O evento fica gravado no banco e é publicado quando ela voltar.
- **Como saber se a IA classifica bem?** Com avaliações (evals) que comparam as respostas dela com um gabarito revisado por uma pessoa.

## Como funciona

```mermaid
flowchart LR
    C[Cliente] -->|POST /tickets + JWT| API[API]
    API -->|mesma transação| DB[(PostgreSQL<br/>ticket + evento)]
    DB --> R[Relay do outbox]
    R -->|ticket.created| Q[[RabbitMQ]]
    Q --> L[Listener]
    L --> IA[Modelo de IA]
    L -->|CLASSIFIED| DB
    L -.->|tentativas esgotadas| DLQ[[Dead letter queue]]
```

1. A API salva o ticket e o evento `TICKET_CREATED` na mesma transação.
2. Um processo agendado publica os eventos pendentes no RabbitMQ e espera a confirmação do broker.
3. O listener consome a mensagem e pede a classificação à IA.
4. O resultado é gravado com a prioridade, a justificativa e o modelo usado.
5. Se todas as tentativas falharem, a avaliação é marcada como `FAILED` e a mensagem vai para a dead letter queue.

## Decisões técnicas

| Decisão | Motivo |
|---|---|
| **Portas e adaptadores** | Os casos de uso dependem de interfaces para IA, mensageria e persistência. Trocar o provedor de IA afeta só o adaptador. |
| **Transactional outbox** | Evita que um ticket seja salvo sem que seu evento seja publicado. |
| **`FOR UPDATE SKIP LOCKED`** | Permite mais de uma instância publicando eventos sem disputar as mesmas linhas. |
| **Chave de idempotência** | Repetir a mesma requisição devolve o ticket original em vez de criar outro. |
| **IA fora da transação** | A chamada leva segundos e não deve prender uma conexão do banco. |
| **Saída com JSON Schema** | O modelo só pode responder com uma prioridade válida e uma justificativa. |
| **Ticket tratado como dado** | O prompt instrui o modelo a ignorar ordens escritas dentro do ticket. |

## Tecnologias

Java 25 · Spring Boot 4 · PostgreSQL 17 · Flyway · RabbitMQ 4 · Keycloak 26 (OAuth2/JWT) · LangChain4j com OpenAI · JUnit · Mockito · Testcontainers · Docker Compose

## O que está pronto

- [x] Autenticação com JWT emitido pelo Keycloak
- [x] Sincronização do usuário autenticado
- [x] Criação de tickets com idempotência
- [x] Outbox com publicação confirmada no RabbitMQ
- [x] Classificação assíncrona de prioridade com IA
- [x] Novas tentativas, registro de falha e dead letter queue
- [x] Testes unitários e de integração com containers reais
- [x] Evals da classificação

## O que falta

- [ ] Consulta de tickets e do resultado da classificação
- [ ] Revisão humana: aceitar ou corrigir a prioridade sugerida
- [ ] Mudança de status do ticket (`IN_PROGRESS`, `RESOLVED`)
- [ ] Perfis de acesso para cliente e analista
- [ ] Reprocessamento de classificações que falharam
- [ ] Documentação da API com OpenAPI
- [ ] Métricas e rastreamento
- [ ] Pipeline de CI e configuração de produção
- [ ] Ampliação do dataset de evals
- [ ] Estudo de RAG com tickets já revisados, se as medições mostrarem ganho

## Endpoints

Todos exigem o cabeçalho `Authorization: Bearer <token>`.

| Método | Rota | Descrição |
|---|---|---|
| `GET` | `/me` | Cadastra o usuário no primeiro acesso e devolve seus dados |
| `POST` | `/tickets` | Cria um ticket. Exige `X-Idempotency-Key` com um UUID |

Chame `GET /me` uma vez antes de criar o primeiro ticket.

```bash
curl -X POST http://localhost:8080/tickets \
  -H "Authorization: Bearer $TOKEN" \
  -H "X-Idempotency-Key: 7f0c1c1e-3b0a-4c55-9d0e-0a4f3f1f2b11" \
  -H "Content-Type: application/json" \
  -d '{"title": "Erro ao emitir nota fiscal", "description": "Nenhuma nota é emitida desde hoje cedo."}'
```

Resposta `201 Created`:

```json
{
  "id": "0b8e7c52-5a55-4d0e-8a43-6d1c3a1f9e20",
  "title": "Erro ao emitir nota fiscal",
  "description": "Nenhuma nota é emitida desde hoje cedo.",
  "createdAt": "2026-01-15T12:00:00Z"
}
```

A mesma chave com um conteúdo diferente resulta em `409 Conflict`. Por enquanto, o resultado da classificação só pode ser visto no banco, na tabela `evaluated_tickets`.

## Como rodar

**Pré-requisitos:** JDK 25, Docker e uma chave de API da OpenAI.

1. Crie o arquivo de ambiente e preencha `OPENAI_API_KEY`:

   ```bash
   cp .env.example .env
   ```

2. Suba o PostgreSQL, o RabbitMQ e o Keycloak:

   ```bash
   docker compose up -d
   ```

3. No console do Keycloak, em `http://localhost:8088`, crie um realm chamado `deskai`, um client e um usuário com e-mail preenchido. É com eles que você obtém o token.

4. Inicie a aplicação:

   ```bash
   ./gradlew bootRun
   ```

O `compose.yaml` e os valores do `.env.example` são apenas para desenvolvimento local.

## Testes

```bash
./gradlew test
```

Os testes de integração usam Testcontainers, então o Docker precisa estar ativo. Nenhum deles chama a OpenAI.

## Evals

Os testes comuns verificam o código. Os evals verificam se **a IA classifica bem**: 20 tickets fictícios, com a prioridade esperada revisada por uma pessoa, são enviados ao modelo real, e as respostas são comparadas com o gabarito. Há casos com tom exagerado para problemas pequenos, problemas graves descritos com calma e tentativa de prompt injection.

```bash
./gradlew evalTest -PevalRuns=3
```

Este comando faz chamadas pagas à OpenAI, por isso é separado do `test`. O relatório traz a acurácia, a matriz de confusão, as divergências e os erros graves (um `CRITICAL` classificado como `LOW` ou `MEDIUM`).

**Primeira medição** (`gpt-4o-mini`, média de 3 execuções): **93% de acertos**. O mesmo erro grave apareceu nas três: uma perda de dados relatada em tom calmo foi classificada como `LOW`. O prompt foi ajustado por causa disso, e a nova versão ainda será medida. Como o dataset é pequeno e sintético, o número serve para comparar versões do prompt, não para prever o desempenho com tickets reais.

## Estrutura

```
src/main/java/com/ai/deskai
├── domain      modelos e contratos de repositório
├── features    casos de uso e portas de saída
└── adapters
    ├── in      controllers, listener e scheduler
    └── out     IA, mensageria e persistência
```
