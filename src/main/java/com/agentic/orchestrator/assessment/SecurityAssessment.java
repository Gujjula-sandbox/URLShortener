package com.agentic.orchestrator.assessment;

import java.util.ArrayList;
import java.util.List;

public class SecurityAssessment {
    private List<String> findings = new ArrayList<>();
    private SecuritySeverity severity = SecuritySeverity.INFO;
    private List<String> requiredMitigations = new ArrayList<>();
    private List<String> blockingFindings = new ArrayList<>();
    private List<String> recommendations = new ArrayList<>();

    public List<String> getFindings() { return findings; }
    public void setFindings(List<String> findings) { this.findings = findings; }
    public SecuritySeverity getSeverity() { return severity; }
    public void setSeverity(SecuritySeverity severity) { this.severity = severity; }
    public List<String> getRequiredMitigations() { return requiredMitigations; }
    public void setRequiredMitigations(List<String> requiredMitigations) { this.requiredMitigations = requiredMitigations; }
    public List<String> getBlockingFindings() { return blockingFindings; }
    public void setBlockingFindings(List<String> blockingFindings) { this.blockingFindings = blockingFindings; }
    public List<String> getRecommendations() { return recommendations; }
    public void setRecommendations(List<String> recommendations) { this.recommendations = recommendations; }
}
