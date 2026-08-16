package com.agentic.orchestrator.workflow;

public enum WorkflowStatus {
    CREATED,
    RUNNING,
    WAITING_FOR_APPROVAL,
    PAUSED,
    COMPLETED,
    FAILED,
    SAFE_STOPPED,
    CANCELLED
}
