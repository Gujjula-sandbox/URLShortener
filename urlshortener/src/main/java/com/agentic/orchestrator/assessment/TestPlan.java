package com.agentic.orchestrator.assessment;

import java.util.ArrayList;
import java.util.List;

public class TestPlan {
    private List<String> unitTests = new ArrayList<>();
    private List<String> integrationTests = new ArrayList<>();
    private List<String> regressionTests = new ArrayList<>();
    private List<String> negativeTests = new ArrayList<>();
    private List<String> concurrencyTests = new ArrayList<>();
    private List<String> securityTests = new ArrayList<>();
    private List<String> releaseValidation = new ArrayList<>();

    public List<String> getUnitTests() { return unitTests; }
    public void setUnitTests(List<String> unitTests) { this.unitTests = unitTests; }
    public List<String> getIntegrationTests() { return integrationTests; }
    public void setIntegrationTests(List<String> integrationTests) { this.integrationTests = integrationTests; }
    public List<String> getRegressionTests() { return regressionTests; }
    public void setRegressionTests(List<String> regressionTests) { this.regressionTests = regressionTests; }
    public List<String> getNegativeTests() { return negativeTests; }
    public void setNegativeTests(List<String> negativeTests) { this.negativeTests = negativeTests; }
    public List<String> getConcurrencyTests() { return concurrencyTests; }
    public void setConcurrencyTests(List<String> concurrencyTests) { this.concurrencyTests = concurrencyTests; }
    public List<String> getSecurityTests() { return securityTests; }
    public void setSecurityTests(List<String> securityTests) { this.securityTests = securityTests; }
    public List<String> getReleaseValidation() { return releaseValidation; }
    public void setReleaseValidation(List<String> releaseValidation) { this.releaseValidation = releaseValidation; }
}
