package com.agentic.orchestrator.governance;

import com.agentic.orchestrator.audit.AuditEvent;
import com.agentic.orchestrator.decision.DecisionRecord;
import com.agentic.orchestrator.exception.InvalidWorkflowTransitionException;
import com.agentic.orchestrator.persistence.WorkflowStateRepository;
import com.agentic.orchestrator.state.TaskState;
import com.agentic.orchestrator.state.WorkflowState;
import com.agentic.orchestrator.workflow.TaskStatus;
import com.agentic.orchestrator.workflow.WorkflowOrchestrator;
import com.agentic.orchestrator.workflow.WorkflowStatus;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class ApprovalService {
    private final WorkflowStateRepository repository;
    private final WorkflowOrchestrator orchestrator;
    private final Clock clock;

    public ApprovalService(WorkflowStateRepository repository, WorkflowOrchestrator orchestrator, Clock clock) {
        this.repository = repository;
        this.orchestrator = orchestrator;
        this.clock = clock;
    }

    public ApprovalRequest getPendingApproval(String workflowId) {
        return load(workflowId).getApprovals().stream()
                .filter(approval -> approval.getStatus() == ApprovalStatus.PENDING)
                .findFirst()
                .orElseThrow(() -> new InvalidWorkflowTransitionException("No pending approval for workflow " + workflowId));
    }

    public WorkflowState approve(String workflowId, String approvalId, String resolvedBy, String comment) {
        WorkflowState state = load(workflowId);
        ApprovalRequest approval = pending(state, approvalId);
        approval.setStatus(ApprovalStatus.APPROVED);
        approval.setResolvedBy(resolvedBy);
        approval.setResolvedAt(Instant.now(clock));
        approval.setResolutionComment(comment);
        TaskState task = state.getTasks().get(approval.getTaskId());
        task.setStatus(TaskStatus.COMPLETED);
        task.setCompletedAt(Instant.now(clock));
        task.setApprovalStatus(ApprovalStatus.APPROVED);
        state.setStatus(WorkflowStatus.RUNNING);
        state.incrementRevision(Instant.now(clock));
        addDecision(state, "REQUIREMENT_APPROVAL", comment, "Approved by human reviewer.", resolvedBy, approval.getTaskId());
        addAudit(state, "human", resolvedBy, "APPROVAL_GRANTED", approval.getTaskId(), Map.of("approvalId", approvalId));
        return repository.save(state);
    }

    public WorkflowState reject(String workflowId, String approvalId, String resolvedBy, String comment) {
        WorkflowState state = load(workflowId);
        ApprovalRequest approval = pending(state, approvalId);
        approval.setStatus(ApprovalStatus.REJECTED);
        approval.setResolvedBy(resolvedBy);
        approval.setResolvedAt(Instant.now(clock));
        approval.setResolutionComment(comment);
        state.getTasks().get(approval.getTaskId()).setApprovalStatus(ApprovalStatus.REJECTED);
        state.setStatus(WorkflowStatus.SAFE_STOPPED);
        state.incrementRevision(Instant.now(clock));
        addDecision(state, "REQUIREMENT_REJECTION", comment, "Human reviewer rejected the workflow interpretation.", resolvedBy, approval.getTaskId());
        addAudit(state, "human", resolvedBy, "APPROVAL_REJECTED", approval.getTaskId(), Map.of("approvalId", approvalId));
        addAudit(state, "system", "orchestrator", "WORKFLOW_SAFE_STOPPED", approval.getTaskId(), Map.of());
        return repository.save(state);
    }

    public WorkflowState submitClarification(String workflowId, String approvalId, String resolvedBy, String clarification) {
        WorkflowState state = load(workflowId);
        ApprovalRequest approval = pending(state, approvalId);
        approval.setStatus(ApprovalStatus.CHANGES_REQUESTED);
        approval.setResolvedBy(resolvedBy);
        approval.setResolvedAt(Instant.now(clock));
        approval.setResolutionComment(clarification);
        state.incrementRevision(Instant.now(clock));
        addDecision(state, "REQUIREMENT_CLARIFICATION", clarification, "Clarification supplied by human reviewer.", resolvedBy, approval.getTaskId());
        addAudit(state, "human", resolvedBy, "CLARIFICATION_SUBMITTED", approval.getTaskId(), Map.of("approvalId", approvalId));
        state.setStatus(WorkflowStatus.RUNNING);
        repository.save(state);
        return orchestrator.rerunRequirementAnalysis(state);
    }

    private WorkflowState load(String workflowId) {
        WorkflowState state = repository.findById(workflowId)
                .orElseThrow(() -> new InvalidWorkflowTransitionException("Workflow not found: " + workflowId));
        if (state.getStatus() != WorkflowStatus.WAITING_FOR_APPROVAL) {
            throw new InvalidWorkflowTransitionException("Workflow is not waiting for approval.");
        }
        return state;
    }

    private ApprovalRequest pending(WorkflowState state, String approvalId) {
        return state.getApprovals().stream()
                .filter(approval -> approval.getApprovalId().equals(approvalId))
                .findFirst()
                .filter(approval -> approval.getStatus() == ApprovalStatus.PENDING)
                .orElseThrow(() -> new InvalidWorkflowTransitionException("Approval is not pending."));
    }

    private void addDecision(WorkflowState state, String type, String decision, String rationale, String madeBy, String taskId) {
        List<String> artifactIds = state.getTasks().get(taskId).getOutputArtifactIds();
        state.getDecisions().add(new DecisionRecord("decision-" + UUID.randomUUID(), state.getWorkflowId(),
                state.getRevision(), type, decision, rationale, madeBy, Instant.now(clock), taskId, artifactIds));
    }

    private void addAudit(WorkflowState state, String actorType, String actor, String eventType,
                          String taskId, Map<String, Object> details) {
        state.getAuditEvents().add(new AuditEvent("evt-" + UUID.randomUUID(), state.getWorkflowId(),
                state.getRevision(), taskId, actorType, actor, eventType, Instant.now(clock), details));
    }
}
