package com.agentic.orchestrator.exception;

public class WorkflowPersistenceException extends RuntimeException {
    public WorkflowPersistenceException(String message, Throwable cause) {
        super(message, cause);
    }
}
