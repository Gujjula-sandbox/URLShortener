# Architecture

## Runtime Application

The URL shortener is a Spring Boot application split into controller, service, repository, generator, validation, and domain layers.

```text
HTTP API / Static UI
        |
        v
Controllers
        |
        v
Services
        |
        v
Repository Interfaces
        |
        v
In-memory Repository Implementations
```

The redirect path uses `RedirectService` to find the short code, check existence, status, and expiration, and return the destination URL. Analytics recording is attempted after destination resolution and is intentionally non-critical.

## Orchestrator

The Agentic SDLC prototype lives under `com.agentic.orchestrator` and is intentionally separate from the shortener business code.

```text
WorkflowOrchestrator
        |
        +-- DependencyGraph
        +-- AgentRegistry
        +-- WorkflowStateRepository
        +-- ApprovalService
        +-- PolicyEngine
        +-- WorkflowMetricsService
```

The orchestrator creates and owns the workflow DAG. Agents are stateless task executors: they receive `AgentContext`, return `AgentResult`, and produce artifacts or requests for human input/replanning.

## Workflow DAG

```text
requirement
    |
planning
    |
    +--> architecture
    +--> security
    +--> test-planning
              |
              v
        implementation
              |
        validation
              |
        documentation
              |
          release
```

The graph is not hardcoded as agent-to-agent calls. `WorkflowOrchestrator` asks `DependencyGraph` for ready tasks, starts them, records audit events, and persists state.

## Persistence

`FileWorkflowStateRepository` persists JSON workflow state under `.orchestrator/workflows` by default. This keeps approvals, artifacts, decisions, and audit events restartable.

## Tradeoff

The current prototype uses deterministic agents and in-memory URL storage to keep behavior inspectable and testable. The orchestration boundaries are designed so later phases can add external LLM calls, Git operations, durable database persistence, and parallel workers without changing the core domain model.
