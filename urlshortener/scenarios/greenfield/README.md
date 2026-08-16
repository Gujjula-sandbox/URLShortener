# Greenfield Scenario

## Requirement

Build a URL shortener service that accepts HTTP/HTTPS URLs, generates seven-character Base62 short codes, redirects users, and tracks click analytics.

## Expected Orchestration

1. Requirement analysis completes without blocking ambiguity.
2. Planning creates an engineering plan.
3. Architecture, security, and test-planning tasks become ready after planning.
4. Implementation, validation, documentation, and release readiness complete.
5. Workflow status is `COMPLETED`.

## Run

```powershell
mvn -Dtest=CompletedOrchestrationTest#greenfieldWorkflowProducesPlanParallelAnalysisAndReleaseReadiness test
```
