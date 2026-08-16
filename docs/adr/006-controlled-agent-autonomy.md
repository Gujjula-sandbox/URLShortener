# ADR 006: Controlled Agent Autonomy

## Status

Accepted.

## Decision

Agents may analyze, propose artifacts, request approvals, or request replanning. The orchestrator alone mutates workflow state and advances execution.

## Consequences

The prototype demonstrates agentic behavior while keeping scheduling, policy, audit, and safety decisions centralized.
