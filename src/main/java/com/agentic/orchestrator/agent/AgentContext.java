package com.agentic.orchestrator.agent;

import com.agentic.orchestrator.artifact.Artifact;
import com.agentic.orchestrator.decision.DecisionRecord;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AgentContext {
    private String workflowId;
    private String taskId;
    private int workflowRevision;
    private String originalRequirement;
    private List<DecisionRecord> priorDecisions = new ArrayList<>();
    private List<Artifact> availableArtifacts = new ArrayList<>();
    private Map<String, Artifact> dependencyOutputs = new LinkedHashMap<>();
    private int attemptNumber;
    private Map<String, Object> policies = new LinkedHashMap<>();
    private Map<String, Object> metadata = new LinkedHashMap<>();

    public String getWorkflowId() { return workflowId; }
    public void setWorkflowId(String workflowId) { this.workflowId = workflowId; }
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public int getWorkflowRevision() { return workflowRevision; }
    public void setWorkflowRevision(int workflowRevision) { this.workflowRevision = workflowRevision; }
    public String getOriginalRequirement() { return originalRequirement; }
    public void setOriginalRequirement(String originalRequirement) { this.originalRequirement = originalRequirement; }
    public List<DecisionRecord> getPriorDecisions() { return priorDecisions; }
    public void setPriorDecisions(List<DecisionRecord> priorDecisions) { this.priorDecisions = priorDecisions; }
    public List<Artifact> getAvailableArtifacts() { return availableArtifacts; }
    public void setAvailableArtifacts(List<Artifact> availableArtifacts) { this.availableArtifacts = availableArtifacts; }
    public Map<String, Artifact> getDependencyOutputs() { return dependencyOutputs; }
    public void setDependencyOutputs(Map<String, Artifact> dependencyOutputs) { this.dependencyOutputs = dependencyOutputs; }
    public int getAttemptNumber() { return attemptNumber; }
    public void setAttemptNumber(int attemptNumber) { this.attemptNumber = attemptNumber; }
    public Map<String, Object> getPolicies() { return policies; }
    public void setPolicies(Map<String, Object> policies) { this.policies = policies; }
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
}
