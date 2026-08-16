# Orchestration Foundation

This phase adds the stateful, governed foundation for the Agentic SDLC Orchestration System. It is intentionally separate from the URL shortener application code under `com.agentic.orchestrator`.

## Foundation Flow

```text
Requirement
    |
    v
Requirement Agent
    |
    v
Normalized Requirement
    |
    v
Ambiguity Gate
   / \
 no   yes
 |     |
 |   Human Approval
 |     |
 |   clarification
 |     |
 |     +------+
 |            v
 |      Requirement Agent
 |            again
 |             |
 +-------------+
        |
        v
Requirement Complete
```

## Persisted Workflow State

Workflow execution state is persisted as JSON under `.orchestrator/workflows` by default. This is deliberately runtime storage, not source configuration.

Persistence matters because orchestration is about traceable SDLC execution, not just transient API requests. Pending approvals, artifacts, audit events, and decisions must survive restart so a human can resume governance from the last durable state.

Writes use a temporary file followed by a replace move to avoid leaving partially written workflow JSON as the final state.

## Explicit Dependency Graph

Task eligibility is determined by `DependencyGraph`, not list order or hardcoded method calls.

A task becomes ready only when:

- its current status is `PENDING`
- all dependencies are `COMPLETED`
- no governance state blocks the task

The graph validates missing dependencies and cycles before execution. This prepares later phases for branching, synchronization, and parallel execution without rewriting the orchestration core.

## Agent Boundaries

Agents execute tasks and return results. They do not schedule themselves, invoke downstream agents, approve their own assumptions, or mutate the workflow graph.

The orchestrator owns state transitions:

- task start
- artifact attachment
- approval request creation
- workflow status changes
- revision increments
- audit event generation

This preserves controlled autonomy: agents can reason, but the system governs execution.

## Requirement Ambiguity

The first concrete agent is `RequirementAnalysisAgent`. It uses deterministic rules for now and detects high-impact ambiguity around expiration behavior.

For:

```text
Shortened URLs should expire automatically.
```

the agent identifies blocking ambiguities:

- default expiration duration
- behavior after expiration
- whether expiration is user-configurable
- whether expired short codes can be reused

The agent does not invent a policy such as "30 days." It asks for human clarification.

## Human Approval As State

Human approval is modeled as persisted workflow state through `ApprovalRequest`.

When blocking ambiguity is found:

- normalized requirement artifact is preserved
- approval request is created
- requirement task becomes `WAITING_FOR_APPROVAL`
- workflow becomes `WAITING_FOR_APPROVAL`
- automatic execution stops

Supported actions:

- approve: records a decision and unblocks the task
- reject: marks the workflow `SAFE_STOPPED`
- submit clarification: records a decision and re-runs requirement analysis

The clarification path demonstrates non-linear execution:

```text
agent -> human -> agent again
```

## Lineage

Artifacts are appended, not overwritten. If requirement analysis runs twice, both normalized requirement artifacts remain in workflow state.

Decisions are also appended. Human clarification becomes a `DecisionRecord` linked to the workflow, task, revision, and related artifacts.

Audit events record domain-level traceability such as:

- `WORKFLOW_CREATED`
- `WORKFLOW_STARTED`
- `TASK_STARTED`
- `ARTIFACT_CREATED`
- `APPROVAL_REQUESTED`
- `CLARIFICATION_SUBMITTED`
- `TASK_COMPLETED`
- `WORKFLOW_SAFE_STOPPED`

## Current Capabilities

Later phases extended this foundation with deterministic planning, architecture, security, test-planning, implementation, validation, documentation, release-readiness, policy, reliability, and metrics components.

The workflow graph now covers:

- requirement analysis
- engineering planning
- architecture assessment
- security assessment
- test planning
- implementation planning
- validation
- documentation
- release readiness

Architecture, security, and test-planning tasks become ready after planning completes, which demonstrates branchable graph scheduling. The current executor runs ready tasks in-process and sequentially, while the state model and audit events keep the scheduling responsibility in the orchestrator.

## Remaining Limitations

- No external LLM provider integration.
- No real code generation, Git branch management, commit creation, or pull request automation.
- No true thread-pool based parallel execution yet.
- Retry and rollback are modeled as domain components, but no failing implementation agent currently exercises automatic rollback in the main workflow.
- There is no web or CLI approval interface yet; approvals are exercised through `ApprovalService` and tests.

## Future Phases

Later phases can add:

- planning and architecture agents
- security and test-planning agents
- implementation and documentation agents
- parallel graph scheduling
- bounded retries and fallback
- rollback and safe-stop policy engine
- dynamic replanning
- CLI or REST approval interface
- observability and reliability metrics
