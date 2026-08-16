package com.agentic.orchestrator.metrics;

public record WorkflowMetrics(
        String workflowId,
        boolean success,
        int totalTasks,
        int completedTasks,
        int failedTasks,
        long retryCount,
        long rollbackCount,
        long replanCount,
        long safeStopCount,
        long durationMs,
        long meanTaskDurationMs,
        long mttrMs,
        long approvalWaitMs
) {
}
