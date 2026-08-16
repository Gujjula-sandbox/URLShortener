# Brownfield Scenario

## Requirement

Add support for user-defined custom aliases.

## Expected Orchestration

1. Initial planning identifies custom alias as a high-risk URL shortener change.
2. Security analysis detects reserved-route collision risk.
3. The security agent requests replanning.
4. The orchestrator records `REPLAN_REQUIRED`, marks affected work pending or stale, and re-runs planning.
5. The second plan revision includes `ReservedAliasPolicy`.
6. Workflow completes after validation, documentation, and release readiness.

## Run

```powershell
mvn -Dtest=CompletedOrchestrationTest#customAliasSecurityFindingTriggersReplanningAndPlanV2 test
```
