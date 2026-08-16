# Ambiguous Scenario

## Requirement

Shortened URLs should expire automatically.

## Expected Orchestration

1. Requirement analysis identifies blocking ambiguity.
2. The orchestrator creates a human approval request.
3. Automatic execution pauses in `WAITING_FOR_APPROVAL`.
4. A human can clarify expiration duration, expired-link behavior, configurability, and reuse policy.
5. The requirement task re-runs after clarification.

## Run

```powershell
mvn -Dtest=ApprovalWorkflowTest test
```
