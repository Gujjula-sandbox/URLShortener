# ADR 005: File-based Workflow State

## Status

Accepted for prototype.

## Decision

Persist workflow state as JSON files under `.orchestrator/workflows`.

## Consequences

State is inspectable and restartable without requiring a database. Production use would need stronger concurrency control, querying, backups, and migrations.
