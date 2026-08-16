package com.agentic.orchestrator.requirement;

import java.util.ArrayList;
import java.util.List;

public class NormalizedRequirement {
    private String originalRequirement;
    private String normalizedProblemStatement;
    private List<String> functionalRequirements = new ArrayList<>();
    private List<String> nonFunctionalRequirements = new ArrayList<>();
    private List<String> constraints = new ArrayList<>();
    private List<String> assumptions = new ArrayList<>();
    private List<Ambiguity> ambiguities = new ArrayList<>();
    private List<String> acceptanceCriteria = new ArrayList<>();
    private RiskLevel riskLevel = RiskLevel.LOW;

    public String getOriginalRequirement() { return originalRequirement; }
    public void setOriginalRequirement(String originalRequirement) { this.originalRequirement = originalRequirement; }
    public String getNormalizedProblemStatement() { return normalizedProblemStatement; }
    public void setNormalizedProblemStatement(String normalizedProblemStatement) { this.normalizedProblemStatement = normalizedProblemStatement; }
    public List<String> getFunctionalRequirements() { return functionalRequirements; }
    public void setFunctionalRequirements(List<String> functionalRequirements) { this.functionalRequirements = functionalRequirements; }
    public List<String> getNonFunctionalRequirements() { return nonFunctionalRequirements; }
    public void setNonFunctionalRequirements(List<String> nonFunctionalRequirements) { this.nonFunctionalRequirements = nonFunctionalRequirements; }
    public List<String> getConstraints() { return constraints; }
    public void setConstraints(List<String> constraints) { this.constraints = constraints; }
    public List<String> getAssumptions() { return assumptions; }
    public void setAssumptions(List<String> assumptions) { this.assumptions = assumptions; }
    public List<Ambiguity> getAmbiguities() { return ambiguities; }
    public void setAmbiguities(List<Ambiguity> ambiguities) { this.ambiguities = ambiguities; }
    public List<String> getAcceptanceCriteria() { return acceptanceCriteria; }
    public void setAcceptanceCriteria(List<String> acceptanceCriteria) { this.acceptanceCriteria = acceptanceCriteria; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
}
