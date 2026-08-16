package com.agentic.orchestrator.agent;

import com.agentic.orchestrator.artifact.Artifact;
import com.agentic.orchestrator.decision.DecisionRecord;
import java.util.ArrayList;
import java.util.List;

public class AgentResult {
    private AgentExecutionStatus status;
    private List<Artifact> artifacts = new ArrayList<>();
    private List<DecisionRecord> decisions = new ArrayList<>();
    private List<String> findings = new ArrayList<>();
    private List<String> risks = new ArrayList<>();
    private boolean humanReviewRequired;
    private String summary;
    private String replanReason;
    private List<String> affectedTasks = new ArrayList<>();
    private List<String> newConstraints = new ArrayList<>();
    private List<String> invalidatedAssumptions = new ArrayList<>();

    public AgentResult() {
    }

    public AgentResult(AgentExecutionStatus status, List<Artifact> artifacts, List<DecisionRecord> decisions,
                       List<String> findings, List<String> risks, boolean humanReviewRequired, String summary) {
        this.status = status;
        this.artifacts = artifacts == null ? new ArrayList<>() : new ArrayList<>(artifacts);
        this.decisions = decisions == null ? new ArrayList<>() : new ArrayList<>(decisions);
        this.findings = findings == null ? new ArrayList<>() : new ArrayList<>(findings);
        this.risks = risks == null ? new ArrayList<>() : new ArrayList<>(risks);
        this.humanReviewRequired = humanReviewRequired;
        this.summary = summary;
    }

    public static AgentResult success(List<Artifact> artifacts, String summary) {
        return new AgentResult(AgentExecutionStatus.SUCCESS, artifacts, List.of(), List.of(), List.of(), false, summary);
    }

    public static AgentResult needsHumanInput(List<Artifact> artifacts, List<String> findings, List<String> risks,
                                              String summary) {
        return new AgentResult(AgentExecutionStatus.NEEDS_HUMAN_INPUT, artifacts, List.of(), findings, risks, true, summary);
    }

    public static AgentResult replanRequired(List<Artifact> artifacts, String summary, String reason,
                                             List<String> affectedTasks, List<String> newConstraints) {
        AgentResult result = new AgentResult(AgentExecutionStatus.REPLAN_REQUIRED, artifacts, List.of(), List.of(),
                List.of("Replanning required."), false, summary);
        result.setReplanReason(reason);
        result.setAffectedTasks(affectedTasks);
        result.setNewConstraints(newConstraints);
        return result;
    }

    public AgentExecutionStatus getStatus() { return status; }
    public void setStatus(AgentExecutionStatus status) { this.status = status; }
    public List<Artifact> getArtifacts() { return artifacts; }
    public void setArtifacts(List<Artifact> artifacts) { this.artifacts = artifacts; }
    public List<DecisionRecord> getDecisions() { return decisions; }
    public void setDecisions(List<DecisionRecord> decisions) { this.decisions = decisions; }
    public List<String> getFindings() { return findings; }
    public void setFindings(List<String> findings) { this.findings = findings; }
    public List<String> getRisks() { return risks; }
    public void setRisks(List<String> risks) { this.risks = risks; }
    public boolean isHumanReviewRequired() { return humanReviewRequired; }
    public void setHumanReviewRequired(boolean humanReviewRequired) { this.humanReviewRequired = humanReviewRequired; }
    public String getSummary() { return summary; }
    public void setSummary(String summary) { this.summary = summary; }
    public String getReplanReason() { return replanReason; }
    public void setReplanReason(String replanReason) { this.replanReason = replanReason; }
    public List<String> getAffectedTasks() { return affectedTasks; }
    public void setAffectedTasks(List<String> affectedTasks) { this.affectedTasks = affectedTasks; }
    public List<String> getNewConstraints() { return newConstraints; }
    public void setNewConstraints(List<String> newConstraints) { this.newConstraints = newConstraints; }
    public List<String> getInvalidatedAssumptions() { return invalidatedAssumptions; }
    public void setInvalidatedAssumptions(List<String> invalidatedAssumptions) { this.invalidatedAssumptions = invalidatedAssumptions; }
}
