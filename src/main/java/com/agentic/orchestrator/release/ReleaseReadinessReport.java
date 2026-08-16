package com.agentic.orchestrator.release;

import java.util.ArrayList;
import java.util.List;

public class ReleaseReadinessReport {
    private boolean ready;
    private List<String> checks = new ArrayList<>();
    private List<String> blockingIssues = new ArrayList<>();
    private List<String> warnings = new ArrayList<>();
    private String testSummary;
    private String securitySummary;
    private String documentationSummary;
    private String riskSummary;

    public boolean isReady() { return ready; }
    public void setReady(boolean ready) { this.ready = ready; }
    public List<String> getChecks() { return checks; }
    public void setChecks(List<String> checks) { this.checks = checks; }
    public List<String> getBlockingIssues() { return blockingIssues; }
    public void setBlockingIssues(List<String> blockingIssues) { this.blockingIssues = blockingIssues; }
    public List<String> getWarnings() { return warnings; }
    public void setWarnings(List<String> warnings) { this.warnings = warnings; }
    public String getTestSummary() { return testSummary; }
    public void setTestSummary(String testSummary) { this.testSummary = testSummary; }
    public String getSecuritySummary() { return securitySummary; }
    public void setSecuritySummary(String securitySummary) { this.securitySummary = securitySummary; }
    public String getDocumentationSummary() { return documentationSummary; }
    public void setDocumentationSummary(String documentationSummary) { this.documentationSummary = documentationSummary; }
    public String getRiskSummary() { return riskSummary; }
    public void setRiskSummary(String riskSummary) { this.riskSummary = riskSummary; }
}
