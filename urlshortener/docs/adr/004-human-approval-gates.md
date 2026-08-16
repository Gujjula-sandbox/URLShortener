# ADR 004: Human Approval Gates

## Status

Accepted.

## Decision

Represent ambiguity and sensitive decisions as persisted `ApprovalRequest` and `DecisionRecord` objects.

## Consequences

The orchestrator can pause, resume, reject, clarify, and safe-stop workflows without losing context across restarts.
