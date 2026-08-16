package com.agentic.orchestrator.planning;

import com.agentic.orchestrator.requirement.RiskLevel;
import java.util.ArrayList;
import java.util.List;

public class EngineeringPlan {
    private String planId;
    private String workflowId;
    private int planRevision;
    private List<EngineeringTaskPlan> tasks = new ArrayList<>();
    private List<String> affectedComponents = new ArrayList<>();
    private List<String> risks = new ArrayList<>();
    private List<String> assumptions = new ArrayList<>();
    private List<String> validationRequirements = new ArrayList<>();
    private List<String> expectedArtifacts = new ArrayList<>();
    private RiskLevel riskLevel = RiskLevel.LOW;

    public String getPlanId() { return planId; }
    public void setPlanId(String planId) { this.planId = planId; }
    public String getWorkflowId() { return workflowId; }
    public void setWorkflowId(String workflowId) { this.workflowId = workflowId; }
    public int getPlanRevision() { return planRevision; }
    public void setPlanRevision(int planRevision) { this.planRevision = planRevision; }
    public List<EngineeringTaskPlan> getTasks() { return tasks; }
    public void setTasks(List<EngineeringTaskPlan> tasks) { this.tasks = tasks; }
    public List<String> getAffectedComponents() { return affectedComponents; }
    public void setAffectedComponents(List<String> affectedComponents) { this.affectedComponents = affectedComponents; }
    public List<String> getRisks() { return risks; }
    public void setRisks(List<String> risks) { this.risks = risks; }
    public List<String> getAssumptions() { return assumptions; }
    public void setAssumptions(List<String> assumptions) { this.assumptions = assumptions; }
    public List<String> getValidationRequirements() { return validationRequirements; }
    public void setValidationRequirements(List<String> validationRequirements) { this.validationRequirements = validationRequirements; }
    public List<String> getExpectedArtifacts() { return expectedArtifacts; }
    public void setExpectedArtifacts(List<String> expectedArtifacts) { this.expectedArtifacts = expectedArtifacts; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
}
