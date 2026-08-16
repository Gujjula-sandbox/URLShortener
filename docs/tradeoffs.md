# Tradeoffs

## Deterministic Agents

Agents use deterministic logic instead of an external LLM provider. This makes tests stable and the orchestration behavior easy to inspect. The tradeoff is that agent reasoning is narrow and scenario-driven.

## In-memory URL Storage

The URL shortener uses in-memory repositories. This keeps the prototype lightweight and fast, but mappings and analytics disappear on restart.

## File-based Workflow State

Workflow state is persisted as JSON files. This is simple and transparent for a prototype. A production system would likely move to a transactional store with locking, history tables, and stronger concurrency guarantees.

## Sequential Executor With Parallel-ready DAG

The graph exposes multiple ready tasks after planning, and audit events prove the orchestrator is scheduling from dependencies. The current implementation executes in-process sequentially. A worker pool can be added behind the same graph/state boundary.

## Modeled Reliability

Retry, fallback, rollback, safe-stop, and metrics are modeled explicitly. The current happy-path agents do not perform destructive work, so rollback is represented as a domain concept and metric rather than a real file-system restore operation.

## No Git Automation

The prototype does not create branches, commits, or pull requests. This avoids unsafe automation while the orchestrator contract is still being shaped.
