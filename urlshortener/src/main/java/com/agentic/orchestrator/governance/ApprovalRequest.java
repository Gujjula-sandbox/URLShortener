package com.agentic.orchestrator.governance;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class ApprovalRequest {
    private String approvalId;
    private String workflowId;
    private String taskId;
    private ApprovalType type;
    private ApprovalStatus status = ApprovalStatus.PENDING;
    private String reason;
    private List<String> questions = new ArrayList<>();
    private List<String> proposedAssumptions = new ArrayList<>();
    private String requestedBy;
    private Instant requestedAt;
    private String resolvedBy;
    private Instant resolvedAt;
    private String resolutionComment;

    public String getApprovalId() { return approvalId; }
    public void setApprovalId(String approvalId) { this.approvalId = approvalId; }
    public String getWorkflowId() { return workflowId; }
    public void setWorkflowId(String workflowId) { this.workflowId = workflowId; }
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public ApprovalType getType() { return type; }
    public void setType(ApprovalType type) { this.type = type; }
    public ApprovalStatus getStatus() { return status; }
    public void setStatus(ApprovalStatus status) { this.status = status; }
    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }
    public List<String> getQuestions() { return questions; }
    public void setQuestions(List<String> questions) { this.questions = questions; }
    public List<String> getProposedAssumptions() { return proposedAssumptions; }
    public void setProposedAssumptions(List<String> proposedAssumptions) { this.proposedAssumptions = proposedAssumptions; }
    public String getRequestedBy() { return requestedBy; }
    public void setRequestedBy(String requestedBy) { this.requestedBy = requestedBy; }
    public Instant getRequestedAt() { return requestedAt; }
    public void setRequestedAt(Instant requestedAt) { this.requestedAt = requestedAt; }
    public String getResolvedBy() { return resolvedBy; }
    public void setResolvedBy(String resolvedBy) { this.resolvedBy = resolvedBy; }
    public Instant getResolvedAt() { return resolvedAt; }
    public void setResolvedAt(Instant resolvedAt) { this.resolvedAt = resolvedAt; }
    public String getResolutionComment() { return resolutionComment; }
    public void setResolutionComment(String resolutionComment) { this.resolutionComment = resolutionComment; }
}
