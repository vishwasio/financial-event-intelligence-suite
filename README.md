# Financial Event Intelligence Suite

[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1-brightgreen.svg)](https://spring.io/projects/spring-boot)

_by [Vishwas Karode](https://github.com/vishwasio)_

An AI-assisted engineering investigation platform for distributed
financial systems. Deterministic evidence analysis comes first, AI
explanation comes second, never the other way around.

This is a backend engineering portfolio project demonstrating
distributed systems design, event-driven architecture, hexagonal
architecture, AI integration, and production-grade engineering
discipline, built end-to-end as a realistic system rather than
another CRUD demo.

---

## Table of Contents

- [What This Is](#what-this-is)
- [Why It's Built This Way](#why-its-built-this-way)
- [Architecture](#architecture)
- [The Investigation Pipeline](#the-investigation-pipeline)
- [Domain Model](#domain-model)
- [Tech Stack](#tech-stack)
- [Module Layout](#module-layout)
- [Running It Locally](#running-it-locally)
- [API Reference](#api-reference)
- [Usage Walkthrough](#usage-walkthrough)
- [Testing Strategy](#testing-strategy)
- [Project Status](#project-status)
- [Known Limitations](#known-limitations)
- [License](#license)

---

## What This Is

Two independent Spring Boot applications sharing nothing but a
database.

### `traffic-generator`

A production simulator. Not a payment gateway, not a real banking
system. Its only job is to generate realistic, deterministic
historical data for the other application to investigate. It
simulates:

- Customers and bank accounts
- Payments moving through a pipeline: API Gateway, then Payment
  Processor, then Payment Gateway, then Bank Adapter, then
  Settlement
- Injected, realistic failures (gateway timeouts, bank rejections,
  validation errors, network latency, duplicate messages) at a
  configurable rate
- Retries (up to 3 per pipeline hop) with eventual dead-lettering if
  a payment never recovers

It is completely inactive until triggered via `POST /generate`. No
schedulers, no background jobs, no continuous traffic. Every
significant event it produces is recorded as evidence across four
independent sinks: PostgreSQL, Kafka, structured JSON logs, and
OpenTelemetry traces.

### `financial-event-intelligence`

An engineering investigation platform. Not a payment processor, not
a monitoring dashboard, not a chatbot. It lets an engineer ask
questions like "why did transaction TXN-123 fail?" and get a
grounded, evidence-backed answer.

It reads `traffic-generator`'s evidence in read-only mode,
deterministically reconstructs a payment's timeline, computes
findings, facts, and a verdict, packages that into an AI-facing
`KnowledgeModel`, and only then asks an LLM to explain the result in
plain language and answer follow-up engineering questions, still
grounded in the same evidence.

### The boundary between them

The two applications never call each other directly. No REST, no
RPC, no shared code, no shared domain types. `traffic-generator`
produces history by writing to PostgreSQL, Kafka, logs, and traces.
`financial-event-intelligence` reads that history entirely
independently, days or months later if needed. This mirrors how a
real production system and a real observability or investigation
platform relate to each other, decoupled by design, not by accident.

---

## Why It's Built This Way

A few architectural choices are worth calling out explicitly, since
they were deliberate engineering decisions rather than defaults.

**Deterministic before AI.** The entire investigation pipeline
(evidence collection, analysis, findings, facts, verdict) runs and
completes before any AI call happens. AI never computes facts, never
changes a verdict, never sees raw evidence, only the finished
`KnowledgeModel`. This means every investigation's factual
conclusions are fully reproducible and testable without any AI
involvement at all; AI is purely an explanation layer on top.

**Hexagonal architecture, feature-first packages.** Each feature
(for example `investigation`, `evidence`, `analysis`) owns its own
`domain`, `port.in`, `port.out`, and `adapter` sub-packages, rather
than one global `domain`/`service`/`repository` split across the
whole app. This keeps related code physically co-located as the
system grows.

**Evidence is immutable.** Nothing in `financial-event-intelligence`
ever writes to the evidence tables it reads. Read-only JPA entities
have no setters or mutation methods at all. This is enforced at the
type level, not just by convention.

**Sealed types for exhaustive event and evidence handling.**
`GenerationEvent` and `Evidence` are both sealed interfaces. Adding a
new event or evidence type is a compile error at every consumer
until it's explicitly handled. This caught a real bug during
development (a missing `PaymentRequestStatusChanged` handler) at
compile time rather than as a silent runtime gap.

**Best-effort, not all-or-nothing, evidence recording.** If one
evidence sink, say Kafka, is temporarily down, that shouldn't block
a payment from being simulated. `CompositeEvidenceRecorder` fans out
to all four sinks independently, logging failures per sink rather
than failing the whole operation.

---

## Architecture

```mermaid
flowchart TB
    subgraph TG["traffic-generator (port 8081)"]
        direction TB
        REST_TG["REST API<br/>POST /generate, POST /clear"]
        UC_TG["GenerateTrafficUseCase<br/>TrafficGenerationService"]
        DOM_TG["Domain<br/>Customer, BankAccount, PaymentRequest"]
        ER["EvidenceRecorder (composite)"]
        REST_TG --> UC_TG --> DOM_TG --> ER
    end

    ER --> PG[("PostgreSQL<br/>customers, bank_accounts,<br/>payment_requests, processing_attempts")]
    ER --> KF[("Kafka<br/>generation-events topic")]
    ER --> LG[["Structured JSON Logs<br/>logs/evidence.log"]]
    ER --> OT[["OpenTelemetry Traces<br/>one span per event"]]

    subgraph FEI["financial-event-intelligence (port 8082)"]
        direction TB
        REST_FEI["REST API<br/>POST/GET /investigations,<br/>POST /investigations/{id}/messages"]
        UC_FEI["ConductInvestigationUseCase<br/>InvestigationService"]
        EC["EvidenceCollector<br/>(PostgreSQL, read only)"]
        AN["TransactionAnalyzer<br/>(deterministic)"]
        KM["KnowledgeModel"]
        AI["AI Report + Follow-up Q&A<br/>(Groq via Spring AI)"]
        REST_FEI --> UC_FEI --> EC --> AN --> KM --> AI
    end

    PG -.read only.-> EC

    style ER fill:#4a7c59,color:#fff
    style AI fill:#5b7fbd,color:#fff
```

Each application internally follows hexagonal architecture: domain
logic has zero framework dependencies, ports define what the domain
needs or offers, and adapters are the only code that knows about
Spring, JPA, Kafka clients, or the AI SDK.

---

## The Investigation Pipeline

Every investigation follows the same deterministic sequence,
end to end:
Request
-> Resolve Subject
-> Collect Evidence
-> Build Evidence Graph
-> Analyze Evidence
-> Generate Findings
-> Compute Facts
-> Generate Verdict
-> Build Knowledge Model
-> Create Investigation Snapshot
-> Generate AI Explanation
-> Conversation Ready

The deterministic portion (through "Create Investigation Snapshot")
always completes, and is fully reproducible, before AI ever runs.
Every AI response is required to be grounded only in the
`KnowledgeModel`; the AI adapter (`SpringAiReportGenerator`) has no
Java reference to raw `Evidence` types at all, so it's structurally
incapable of leaking infrastructure details into a prompt, even by
accident.

---

## Domain Model

### `traffic-generator`

| Type | Kind | Role |
|---|---|---|
| `Customer`, `BankAccount` | Value objects | The actors a payment references |
| `PaymentRequest` | Aggregate root | Owns its own lifecycle state machine (`CREATED` to `PROCESSING` to `SETTLED`, `FAILED`, or `DEAD_LETTERED`), with per-hop retry logic (max 3 retries per hop) |
| `ProcessingAttempt` | Value object | One attempt at one pipeline hop, the evidence trail |
| `GenerationEvent` | Sealed interface | `CustomerCreated`, `BankAccountCreated`, `PaymentRequestCreated`, `ProcessingAttemptRecorded`, `PaymentRequestStatusChanged` |

### `financial-event-intelligence`

| Type | Kind | Role |
|---|---|---|
| `Investigation`, `Subject` | Aggregate root / value object | What's being investigated |
| `Evidence` | Sealed interface | `CustomerEvidence`, `BankAccountEvidence`, `PaymentRequestEvidence`, `ProcessingAttemptEvidence`, read-only facts |
| `EvidenceGraph` | Value object | Immutable, complete evidence set for one subject |
| `Timeline`, `Finding`, `Fact`, `Verdict` | Value objects | Deterministic analysis output |
| `KnowledgeModel` | Value object | The AI-facing structure: summary, timeline, findings, facts, verdict, evidence references, never raw evidence |
| `InvestigationSnapshot` | Value object | Immutable, completed investigation result; future conversations always reference this |
| `Conversation`, `Message`, `Citation` | Aggregate root / value objects | One conversation per investigation; every AI message carries citations back to evidence references |

---

## Tech Stack

| | |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1 |
| Build | Maven (multi-module) |
| Architecture | Hexagonal, feature-first packages |
| Datastore | PostgreSQL 17 (Flyway-migrated by `traffic-generator`, read only for `financial-event-intelligence`) |
| Messaging | Apache Kafka 4.3, KRaft mode (no ZooKeeper) |
| Observability | OpenTelemetry (manual spans), structured JSON logs (Logstash encoder) |
| AI | Spring AI 2.0, [Groq](https://groq.com) (free tier, OpenAI-compatible API) |
| Testing | JUnit 5, Testcontainers, AssertJ, Mockito |
| Local infra | Docker Compose |

---

## Module Layout

    financial-event-intelligence-suite/
    ├── docker-compose.yml (PostgreSQL + Kafka for local dev)
    ├── pom.xml (Parent aggregator, BOM imports)
    ├── traffic-generator/
    │ └── src/main/java/.../generation/
    │ ├── domain/ (PaymentRequest, Customer, etc., no framework deps)
    │ │ └── event/ (Sealed GenerationEvent hierarchy)
    │ ├── port/in/ (GenerateTrafficUseCase)
    │ ├── port/out/ (EvidenceRecorder, EvidenceStore)
    │ ├── application/ (TrafficGenerationService)    
    │ └── adapter/
    │ ├── in/web/ (REST controller)
    │ └── out/
    │ ├── logging/ (writes structured JSON logs)
    │ ├── postgres/ (writes PostgreSQL via JPA)
    │ ├── kafka/ (writes Kafka)
    │ └── otel/ (writes OpenTelemetry spans)
    └── financial-event-intelligence/
    └── src/main/java/.../financialeventintelligence/
    ├── investigation/ (Investigation, Subject, pipeline orchestration)
    ├── evidence/ (Evidence, EvidenceGraph, Postgres read-only adapter)
    ├── analysis/ (Timeline, Finding, Fact, Verdict, TransactionAnalyzer)
    ├── knowledgemodel/ (KnowledgeModel, InvestigationSnapshot)
    └── conversation/ (Conversation, Message, Citation, AI adapter)

---

## Running It Locally

### Prerequisites

- Java 21
- Maven
- Docker (for PostgreSQL and Kafka)
- A free [Groq API key](https://console.groq.com). Sign up, no
  credit card required, generate a key under API Keys.

### 1. Start local infrastructure

```bash
docker compose up -d
docker compose ps   # confirm both feis-postgres and feis-kafka show "healthy"
```

Port conflict note: if `feis-postgres` fails to start with a
port-binding error, something else on your machine (for example a
native PostgreSQL install) is already using port 5432. Stop it
first with `sudo systemctl stop postgresql` (or `sudo service
postgresql stop` on systems without systemd).

### 2. Set your Groq API key

```bash
export GROQ_API_KEY="your-key-here"
```

Add this to your `~/.bashrc` (or equivalent) so it persists across
terminal sessions.

### 3. Build everything

```bash
mvn clean install
```

The first run will download dependencies and, for the integration
tests, pull the `postgres:17-alpine` and `confluentinc/cp-kafka:7.4.0`
Docker images via Testcontainers. Expect this to take a few minutes
the first time.

### 4. Run both applications

In separate terminals:

```bash
cd traffic-generator && mvn spring-boot:run
```

```bash
cd financial-event-intelligence && mvn spring-boot:run
```

`traffic-generator` runs on port 8081, `financial-event-intelligence`
on port 8082. Both can run simultaneously.

---

## API Reference

### `traffic-generator`

#### `POST /generate`

Generates simulated payment traffic.

Request body:
```json
{
  "transactionCount": 20,
  "failureRate": 0.3,
  "randomSeed": 42,
  "clearExistingData": true
}
```

| Field | Type | Description |
|---|---|---|
| `transactionCount` | int | Number of payment requests to simulate |
| `failureRate` | double (0.0 to 1.0) | Probability a given payment is a failure candidate |
| `randomSeed` | long, optional | Seed for reproducible generation |
| `clearExistingData` | boolean | Clear PostgreSQL before generating |

Response:
```json
{
  "transactionsGenerated": 20,
  "transactionsFailed": 0,
  "transactionsDeadLettered": 3
}
```

#### `POST /clear`

Clears generated evidence (PostgreSQL only, see Known Limitations
below). Returns `204 No Content`.

---

### `financial-event-intelligence`

#### `POST /api/v1/investigations`

Runs a full investigation on a subject and generates an AI report.

Request body:
```json
{
  "subjectType": "TRANSACTION",
  "subjectReference": "<payment-request-uuid>"
}
```

Response:
```json
{
  "investigationId": "...",
  "summary": "FAILED_PERMANENTLY: Payment exhausted retries and was dead-lettered. (2 finding(s), 5 fact(s))",
  "verdict": "FAILED_PERMANENTLY",
  "report": "Investigation Report. A failed payment occurred due to exhausting retries..."
}
```

#### `GET /api/v1/investigations/{id}`

Retrieves a previously created investigation's snapshot and report.

- `400 Bad Request` if `{id}` isn't a valid UUID
- `404 Not Found` if no investigation exists with that ID

#### `POST /api/v1/investigations/{id}/messages`

Asks a follow-up question about an existing investigation, answered
by AI grounded strictly in that investigation's `KnowledgeModel` and
conversation history.

Request body:
```json
{ "question": "Why did this payment fail?" }
```

Response:
```json
{ "answer": "The final status of this payment was DEAD_LETTERED, as indicated by..." }
```

---

## Usage Walkthrough

1. Generate traffic:
```bash
curl -X POST http://localhost:8081/generate \
  -H "Content-Type: application/json" \
  -d '{"transactionCount": 20, "failureRate": 0.3, "randomSeed": 42, "clearExistingData": true}'
```

2. Find a payment request to investigate:
```bash
docker exec -it feis-postgres psql -U feis -d feis -c "SELECT id, status FROM payment_requests;"
```

3. Investigate it:
```bash
curl -X POST http://localhost:8082/api/v1/investigations \
  -H "Content-Type: application/json" \
  -d '{"subjectType": "TRANSACTION", "subjectReference": "<paste-an-id>"}'
```

4. Ask a follow-up question:
```bash
curl -X POST http://localhost:8082/api/v1/investigations/<investigationId>/messages \
  -H "Content-Type: application/json" \
  -d '{"question": "Why did this payment fail?"}'
```

5. Inspect other evidence sinks directly:
```bash
# Structured logs
tail -20 traffic-generator/logs/evidence.log

# Kafka
docker exec -it feis-kafka /opt/kafka/bin/kafka-console-consumer.sh \
  --bootstrap-server localhost:9092 --topic generation-events --from-beginning --max-messages 10
```

6. Reset:
```bash
curl -X POST http://localhost:8081/clear
```

---

## Testing Strategy

Following the spec's testing philosophy: unit tests for domain logic
first, integration tests for adapters, manual verification for
cross-service flows.

Domain logic (`PaymentRequest`'s state machine, `TransactionAnalyzer`'s
deterministic analysis, and so on) is unit tested with plain JUnit.
No Spring context, no mocks needed, since these types have zero
framework dependencies.

Adapters (`PostgresEvidenceRecorder`, `KafkaEvidenceRecorder`,
`PostgresEvidenceCollector`) are integration tested against real
Testcontainers-managed PostgreSQL and Kafka instances, not mocks, so
these tests genuinely verify the SQL, the Kafka wiring, and the
Flyway migrations work correctly.

Web layers (`TrafficGeneratorController`, `InvestigationController`)
are tested with `@WebMvcTest` and a mocked use case, verifying
routing, status codes, and JSON shape independently of business
logic.

The AI adapter (`SpringAiReportGenerator`) is unit tested with a
mocked `ChatClient`, verifying prompt construction and citation
logic without making real API calls in the test suite. Its actual
behavior against the real Groq API has been verified through
repeated manual testing (see the walkthrough above).

Cross-service behavior, the full generate, investigate, AI-explain
flow, is verified manually rather than through an automated end to
end suite. See Known Limitations below.

Run the full suite:
```bash
mvn clean install
```

---

## Project Status

All 11 milestones from the original implementation roadmap are
complete.

| # | Milestone | Status |
|---|---|---|
| 1 | Repository Bootstrap | Done |
| 2 | Parent Maven | Done |
| 3 | Package Structure | Done |
| 4 | Domain | Done |
| 5 | Ports | Done |
| 6 | Adapters | Done |
| 7 | Traffic Generator | Done |
| 8 | Investigation Engine | Done |
| 9 | AI Integration | Done |
| 10 | Testing | Done |
| 11 | Documentation | Done |

Both applications are fully functional, independently runnable, and
have been verified end to end multiple times, including realistic
failure and dead-letter scenarios and live AI-generated investigation
reports and follow-up answers.

---

## Known Limitations

These are deliberate scope decisions made along the way, not
oversights, noted here for transparency.

`financial-event-intelligence`'s own state (investigations,
snapshots, conversations) is in-memory only and is lost on restart.
It reads `traffic-generator`'s evidence from PostgreSQL correctly
and durably; only its own bookkeeping tables were deferred, since
implementing them would mean owning and migrating a second schema in
the same database, a meaningful scope increase for marginal
demonstration value at this stage of the project.

`POST /clear` only resets PostgreSQL. Kafka topic data, log files,
and OpenTelemetry traces are not cleared. Since PostgreSQL is the
durable source of truth `financial-event-intelligence` reads from,
clearing it is sufficient to reset investigations between test runs.
Clearing the other three sinks would add real complexity (Kafka in
particular has no simple delete-by-criteria API, it's an append-only
log) for a purely cosmetic benefit.

No OpenTelemetry export collector is configured. Traces are
generated correctly, visible via `traceId` and `spanId` fields on
every structured log line, but have no external destination like
Jaeger or Grafana wired up. Adding one is a clean, well-isolated
follow-up whenever observability tooling becomes a priority.

No automated cross-application end to end test suite exists. Each
application has thorough unit and integration test coverage,
including real Testcontainers-backed adapter tests. The full
generate, investigate, AI-explain flow is verified through the
documented manual procedure above rather than an automated test. A
true cross-service end to end test would require orchestrating two
Spring Boot application contexts against shared Testcontainers
instances, a substantial piece of additional test infrastructure
whose complexity didn't seem justified given the strength of
coverage already present at every other layer.

---

## License

MIT. See [LICENSE](LICENSE).
