package com.agentic.orchestrator.state;

import com.agentic.orchestrator.agent.AgentType;
import com.agentic.orchestrator.governance.ApprovalStatus;
import com.agentic.orchestrator.requirement.RiskLevel;
import com.agentic.orchestrator.workflow.TaskStatus;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class TaskState {
    private String taskId;
    private TaskStatus status = TaskStatus.PENDING;
    private int attemptCount;
    private AgentType assignedAgent;
    private Instant startedAt;
    private Instant completedAt;
    private String failureReason;
    private List<String> outputArtifactIds = new ArrayList<>();
    private ApprovalStatus approvalStatus = ApprovalStatus.NOT_REQUIRED;
    private List<String> dependencies = new ArrayList<>();
    private int maxAttempts = 1;
    private RiskLevel riskLevel = RiskLevel.LOW;
    private boolean parallelizable;

    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public TaskStatus getStatus() { return status; }
    public void setStatus(TaskStatus status) { this.status = status; }
    public int getAttemptCount() { return attemptCount; }
    public void setAttemptCount(int attemptCount) { this.attemptCount = attemptCount; }
    public AgentType getAssignedAgent() { return assignedAgent; }
    public void setAssignedAgent(AgentType assignedAgent) { this.assignedAgent = assignedAgent; }
    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }
    public Instant getCompletedAt() { return completedAt; }
    public void setCompletedAt(Instant completedAt) { this.completedAt = completedAt; }
    public String getFailureReason() { return failureReason; }
    public void setFailureReason(String failureReason) { this.failureReason = failureReason; }
    public List<String> getOutputArtifactIds() { return outputArtifactIds; }
    public void setOutputArtifactIds(List<String> outputArtifactIds) { this.outputArtifactIds = outputArtifactIds; }
    public ApprovalStatus getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(ApprovalStatus approvalStatus) { this.approvalStatus = approvalStatus; }
    public List<String> getDependencies() { return dependencies; }
    public void setDependencies(List<String> dependencies) { this.dependencies = dependencies; }
    public int getMaxAttempts() { return maxAttempts; }
    public void setMaxAttempts(int maxAttempts) { this.maxAttempts = maxAttempts; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public boolean isParallelizable() { return parallelizable; }
    public void setParallelizable(boolean parallelizable) { this.parallelizable = parallelizable; }
}
