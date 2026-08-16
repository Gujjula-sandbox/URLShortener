package com.agentic.orchestrator.metrics;

import com.agentic.orchestrator.audit.AuditEvent;
import com.agentic.orchestrator.persistence.WorkflowStateRepository;
import com.agentic.orchestrator.state.WorkflowState;
import com.agentic.orchestrator.workflow.TaskStatus;
import com.agentic.orchestrator.workflow.WorkflowStatus;
import java.time.Duration;
import org.springframework.stereotype.Service;

@Service
public class WorkflowMetricsService {
    private final WorkflowStateRepository repository;

    public WorkflowMetricsService(WorkflowStateRepository repository) {
        this.repository = repository;
    }

    public WorkflowMetrics metricsFor(String workflowId) {
        WorkflowState state = repository.findById(workflowId).orElseThrow();
        long retryCount = count(state, "TASK_RETRIED");
        long rollbackCount = count(state, "ROLLBACK_COMPLETED");
        long replanCount = count(state, "REPLAN_COMPLETED");
        long safeStopCount = count(state, "WORKFLOW_SAFE_STOPPED");
        int completed = (int) state.getTasks().values().stream().filter(task -> task.getStatus() == TaskStatus.COMPLETED).count();
        int failed = (int) state.getTasks().values().stream().filter(task -> task.getStatus() == TaskStatus.FAILED).count();
        long duration = state.getCreatedAt() == null || state.getUpdatedAt() == null ? 0
                : Duration.between(state.getCreatedAt(), state.getUpdatedAt()).toMillis();
        long approvalWait = approvalWait(state);
        return new WorkflowMetrics(state.getWorkflowId(), state.getStatus() == WorkflowStatus.COMPLETED,
                state.getTasks().size(), completed, failed, retryCount, rollbackCount, replanCount, safeStopCount,
                duration, meanTaskDuration(state), 0, approvalWait);
    }

    private long count(WorkflowState state, String eventType) {
        return state.getAuditEvents().stream().filter(event -> eventType.equals(event.getEventType())).count();
    }

    private long meanTaskDuration(WorkflowState state) {
        return (long) state.getTasks().values().stream()
                .filter(task -> task.getStartedAt() != null && task.getCompletedAt() != null)
                .mapToLong(task -> Duration.between(task.getStartedAt(), task.getCompletedAt()).toMillis())
                .average()
                .orElse(0);
    }

    private long approvalWait(WorkflowState state) {
        return state.getApprovals().stream()
                .filter(approval -> approval.getRequestedAt() != null && approval.getResolvedAt() != null)
                .mapToLong(approval -> Duration.between(approval.getRequestedAt(), approval.getResolvedAt()).toMillis())
                .sum();
    }
}
