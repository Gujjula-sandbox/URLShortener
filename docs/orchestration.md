# Orchestration

## Responsibility Split

The orchestrator owns:

- workflow creation
- task state transitions
- dependency scheduling
- artifact attachment
- approval requests
- replan decisions
- safe-stop decisions
- audit events
- persistence

Agents own only task-local reasoning. They do not invoke each other and they do not mutate workflow state directly.

## Implemented Agents

- `RequirementAnalysisAgent`: normalizes user requirements and flags blocking ambiguity.
- `PlanningAgent`: creates an engineering plan, task list, affected components, risks, and revisioned plan id.
- `ArchitectureAgent`: assesses component boundaries and impact.
- `SecurityAgent`: flags reserved-route risks for custom aliases and can request replanning.
- `TestPlanningAgent`: creates focused unit, integration, security, and regression test guidance.
- `ImplementationAgent`: records intended implementation work.
- `ValidationAgent`: records validation outcome.
- `DocumentationAgent`: records documentation work.
- `ReleaseReadinessAgent`: creates a release-readiness artifact.

## Dynamic Replanning

Custom alias support demonstrates replanning:

1. Requirement and initial plan complete.
2. Security analysis detects reserved-route collision risk.
3. Security returns `REPLAN_REQUIRED`.
4. Orchestrator records a `REPLAN_REQUIRED` decision.
5. Affected tasks are marked stale or pending.
6. Planning runs again with a later revision.
7. The revised plan includes `ReservedAliasPolicy`.
8. Execution continues to release readiness.

## Human Approval

Ambiguous requirements stop automatic execution. The workflow moves to `WAITING_FOR_APPROVAL`, creates an `ApprovalRequest`, and persists state. A human can approve, reject, or submit clarification.

Rejected approvals safe-stop the workflow. Clarification records a decision and re-runs requirement analysis with the added information.

## Policy Guardrails

`PolicyEngine` evaluates sensitive actions before they are treated as acceptable:

- destructive file deletion
- writes outside workspace
- public API breaking changes
- dependency additions
- security-critical changes
- production deployment
- secret access
- retry limit modification
- release approval

Production deployment is denied in the prototype. Public API breaking changes require approval.

## Observability

Workflow state contains append-only audit events for creation, start, ready tasks, task start, artifact creation, approval, replanning, task completion, safe-stop, and workflow completion.

`WorkflowMetricsService` derives success, task counts, retry count, rollback count, replan count, safe-stop count, workflow duration, mean task duration, and approval wait from persisted state.
