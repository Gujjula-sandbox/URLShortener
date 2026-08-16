# Agentic URL Shortener

Production-quality prototype of a URL shortener built with Java 21, Spring Boot, Maven, Spring Web, and Spring Validation.

The application currently uses in-memory storage. URL mappings and analytics are lost when the application restarts. Repository abstractions keep the application layer independent from the in-memory implementation so durable persistence can be added later.

## Run

```powershell
mvn spring-boot:run
```

The local user page is available at:

```text
http://localhost:8080/
```

## Test

```powershell
mvn test
```

Run the orchestrator scenarios:

```powershell
mvn -Dtest=CompletedOrchestrationTest test
mvn -Dtest=ApprovalWorkflowTest test
```

## API Documentation

After starting the application, Swagger UI is available at:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI specification:

```text
http://localhost:8080/v3/api-docs
```

## API Examples

Create a short URL:

```powershell
curl.exe -i -X POST http://localhost:8080/api/v1/urls `
  -H "Content-Type: application/json" `
  -d "{\"url\":\"https://example.com/products/agentic-engineering\"}"
```

Create a short URL with expiration:

```powershell
curl.exe -i -X POST http://localhost:8080/api/v1/urls `
  -H "Content-Type: application/json" `
  -d "{\"url\":\"https://example.com/products/agentic-engineering\",\"expiresAt\":\"2026-12-31T23:59:59Z\"}"
```

Trigger a redirect:

```powershell
curl.exe -i http://localhost:8080/aB92Xk1
```

View analytics:

```powershell
curl.exe -i http://localhost:8080/api/v1/urls/aB92Xk1/analytics
```

## Error Format

Expected business failures return a standard JSON payload:

```json
{
  "code": "URL_NOT_FOUND",
  "message": "The requested short URL does not exist.",
  "timestamp": "2026-08-15T20:00:00Z",
  "path": "/abc1234"
}
```

## Analytics

Redirects record lightweight in-memory click analytics:

- total click count
- click timestamp
- referrer
- user agent
- clicks by UTC day

Analytics recording is non-critical. If analytics storage fails unexpectedly during a redirect, the failure is logged and the redirect still succeeds.

## Agentic Orchestration Prototype

The project also contains a stateful Agentic SDLC orchestration prototype under `com.agentic.orchestrator`.

It models a controlled engineering workflow:

- requirement analysis
- planning
- parallel-ready architecture, security, and test planning assessments
- implementation, validation, documentation, and release readiness gates
- human approval for blocking ambiguity
- policy evaluation for risky actions
- dynamic replanning when an agent discovers invalid assumptions
- audit events, persisted workflow state, and derived workflow metrics

The orchestrator owns scheduling and state. Agents return task results and artifacts, but they do not call downstream agents directly.

See:

- `docs/architecture.md`
- `docs/orchestration.md`
- `docs/security.md`
- `docs/testing.md`
- `docs/tradeoffs.md`
- `scenarios/`

## Known Limitations

- In-memory URL mappings and analytics are lost on restart.
- No database, Redis, Kafka, authentication, authorization, custom aliases, rate limiting, or geo analytics.
- No external URL health checks or DNS/network validation.
- Redirect analytics are aggregate-only; raw click history is not exposed by the public API.
- The orchestration agents are deterministic prototype agents, not connected to an external LLM or Git automation.
- Orchestrator scenarios are executable through tests rather than a dedicated CLI or web console.
