# Testing

## Unit Tests

Unit tests focus on business behavior rather than trivial getters.

Covered areas:

- `Base62ShortCodeGenerator`: code length, Base62 alphabet, non-constant generation.
- `UrlValidator`: valid HTTP/HTTPS URLs and invalid schemes, syntax, and missing hosts.
- `InMemoryUrlRepository`: save, duplicate rejection, find, delete, and atomic concurrent `saveIfAbsent`.
- `UrlShorteningService`: valid creation, invalid URL handling, expiration validation, bounded collision retries, status, and timestamps with a fixed `Clock`.
- `RedirectService`: missing, expired, disabled, and active URL resolution.
- `AnalyticsService`: click event creation, existence validation, and analytics retrieval.
- `InMemoryAnalyticsRepository`: counts, UTC day aggregation, missing headers, and concurrent increments.

## Controller And Integration Tests

MockMvc tests validate HTTP contracts:

- `POST /api/v1/urls`
- `GET /{shortCode}`
- `GET /api/v1/urls/{shortCode}/analytics`
- `/v3/api-docs`

Assertions cover status codes, JSON payloads, standardized errors, and redirect `Location` headers.

The lifecycle integration test covers:

1. Create a short URL.
2. Redirect through it twice.
3. Retrieve analytics.
4. Verify `totalClicks == 2`.

## Concurrency Testing

Repository collision behavior is tested by concurrently calling `saveIfAbsent` with the same short code and verifying exactly one insert succeeds.

Analytics concurrency is tested by recording 1,000 clicks from multiple threads and verifying no increments are lost.

## Failure-Path Testing

Tests cover:

- invalid URL and invalid expiration
- missing short code
- expired short URL
- disabled short URL
- short-code generation exhaustion
- analytics failure during redirect

Analytics failure during redirect is intentionally contained because redirecting is the primary business function.

## Orchestrator Tests

The Agentic SDLC prototype is covered by deterministic workflow tests:

- `CompletedOrchestrationTest`: greenfield workflow, custom-alias replanning, policy decisions, and metrics.
- `ApprovalWorkflowTest`: ambiguity detection, human approval, clarification, rejection, and resumability.
- `DependencyGraphTest`: dependency validation, cycle detection, and ready-task selection.
- `FileWorkflowStateRepositoryTest`: JSON persistence and restart-safe state reload.
- `AgentRegistryTest`: agent registration and lookup boundaries.
- `RequirementAnalysisAgentTest`: normalized requirements and ambiguity detection.

Useful focused commands:

```powershell
mvn -Dtest=CompletedOrchestrationTest test
mvn -Dtest=ApprovalWorkflowTest test
mvn -Dtest=DependencyGraphTest test
```

## Intentionally Not Tested

The project currently does not test durable persistence, distributed concurrency, browser/device parsing, IP geolocation, authentication, or authorization because those features are outside the prototype scope.

In-memory storage makes tests fast and reproducible, but it does not validate database persistence, recovery after restart, or multi-node behavior.

The orchestrator tests do not execute real code modifications, external LLM calls, Git commits, production deployments, or true multithreaded agent execution. Parallelism is represented through graph scheduling and ready-task audit events.
