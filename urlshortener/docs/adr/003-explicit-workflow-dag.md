# ADR 003: Explicit Workflow DAG

## Status

Accepted.

## Decision

Represent orchestration as explicit task state plus dependency graph evaluation owned by `WorkflowOrchestrator`.

## Consequences

Agents cannot secretly drive the workflow by calling each other. The system can audit ready tasks, validate cycles, and later add parallel execution behind the same graph model.
