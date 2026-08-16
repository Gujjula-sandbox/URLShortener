package com.agentic.orchestrator.decision;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

public class DecisionRecord {
    private String decisionId;
    private String workflowId;
    private int workflowRevision;
    private String decisionType;
    private String decision;
    private String rationale;
    private String madeBy;
    private Instant timestamp;
    private String relatedTaskId;
    private List<String> relatedArtifactIds = new ArrayList<>();

    public DecisionRecord() {
    }

    public DecisionRecord(String decisionId, String workflowId, int workflowRevision, String decisionType,
                          String decision, String rationale, String madeBy, Instant timestamp, String relatedTaskId,
                          List<String> relatedArtifactIds) {
        this.decisionId = decisionId;
        this.workflowId = workflowId;
        this.workflowRevision = workflowRevision;
        this.decisionType = decisionType;
        this.decision = decision;
        this.rationale = rationale;
        this.madeBy = madeBy;
        this.timestamp = timestamp;
        this.relatedTaskId = relatedTaskId;
        this.relatedArtifactIds = relatedArtifactIds == null ? new ArrayList<>() : new ArrayList<>(relatedArtifactIds);
    }

    public String getDecisionId() { return decisionId; }
    public void setDecisionId(String decisionId) { this.decisionId = decisionId; }
    public String getWorkflowId() { return workflowId; }
    public void setWorkflowId(String workflowId) { this.workflowId = workflowId; }
    public int getWorkflowRevision() { return workflowRevision; }
    public void setWorkflowRevision(int workflowRevision) { this.workflowRevision = workflowRevision; }
    public String getDecisionType() { return decisionType; }
    public void setDecisionType(String decisionType) { this.decisionType = decisionType; }
    public String getDecision() { return decision; }
    public void setDecision(String decision) { this.decision = decision; }
    public String getRationale() { return rationale; }
    public void setRationale(String rationale) { this.rationale = rationale; }
    public String getMadeBy() { return madeBy; }
    public void setMadeBy(String madeBy) { this.madeBy = madeBy; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public String getRelatedTaskId() { return relatedTaskId; }
    public void setRelatedTaskId(String relatedTaskId) { this.relatedTaskId = relatedTaskId; }
    public List<String> getRelatedArtifactIds() { return relatedArtifactIds; }
    public void setRelatedArtifactIds(List<String> relatedArtifactIds) { this.relatedArtifactIds = relatedArtifactIds; }
}
