package com.agentic.orchestrator.state;

import com.agentic.orchestrator.artifact.Artifact;
import com.agentic.orchestrator.audit.AuditEvent;
import com.agentic.orchestrator.decision.DecisionRecord;
import com.agentic.orchestrator.governance.ApprovalRequest;
import com.agentic.orchestrator.workflow.WorkflowStatus;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class WorkflowState {
    private String workflowId;
    private String workflowType;
    private int revision;
    private WorkflowStatus status = WorkflowStatus.CREATED;
    private String originalRequirement;
    private Map<String, TaskState> tasks = new LinkedHashMap<>();
    private List<DecisionRecord> decisions = new ArrayList<>();
    private List<Artifact> artifacts = new ArrayList<>();
    private List<AuditEvent> auditEvents = new ArrayList<>();
    private List<ApprovalRequest> approvals = new ArrayList<>();
    private Instant createdAt;
    private Instant updatedAt;

    public void incrementRevision(Instant updatedAt) {
        this.revision++;
        this.updatedAt = updatedAt;
    }

    public String getWorkflowId() { return workflowId; }
    public void setWorkflowId(String workflowId) { this.workflowId = workflowId; }
    public String getWorkflowType() { return workflowType; }
    public void setWorkflowType(String workflowType) { this.workflowType = workflowType; }
    public int getRevision() { return revision; }
    public void setRevision(int revision) { this.revision = revision; }
    public WorkflowStatus getStatus() { return status; }
    public void setStatus(WorkflowStatus status) { this.status = status; }
    public String getOriginalRequirement() { return originalRequirement; }
    public void setOriginalRequirement(String originalRequirement) { this.originalRequirement = originalRequirement; }
    public Map<String, TaskState> getTasks() { return tasks; }
    public void setTasks(Map<String, TaskState> tasks) { this.tasks = tasks; }
    public List<DecisionRecord> getDecisions() { return decisions; }
    public void setDecisions(List<DecisionRecord> decisions) { this.decisions = decisions; }
    public List<Artifact> getArtifacts() { return artifacts; }
    public void setArtifacts(List<Artifact> artifacts) { this.artifacts = artifacts; }
    public List<AuditEvent> getAuditEvents() { return auditEvents; }
    public void setAuditEvents(List<AuditEvent> auditEvents) { this.auditEvents = auditEvents; }
    public List<ApprovalRequest> getApprovals() { return approvals; }
    public void setApprovals(List<ApprovalRequest> approvals) { this.approvals = approvals; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
