package com.agentic.orchestrator.workflow;

public enum TaskStatus {
    PENDING,
    READY,
    RUNNING,
    WAITING_FOR_APPROVAL,
    COMPLETED,
    FAILED,
    BLOCKED,
    STALE,
    SKIPPED,
    CANCELLED
}
