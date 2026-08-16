package com.agentic.orchestrator.assessment;

import java.util.ArrayList;
import java.util.List;

public class ArchitectureAssessment {
    private List<String> impactedComponents = new ArrayList<>();
    private String currentFlow;
    private String proposedFlow;
    private List<String> interfacesAffected = new ArrayList<>();
    private List<String> dataModelChanges = new ArrayList<>();
    private String compatibilityImpact;
    private List<String> designDecisions = new ArrayList<>();
    private List<String> tradeOffs = new ArrayList<>();
    private List<String> risks = new ArrayList<>();

    public List<String> getImpactedComponents() { return impactedComponents; }
    public void setImpactedComponents(List<String> impactedComponents) { this.impactedComponents = impactedComponents; }
    public String getCurrentFlow() { return currentFlow; }
    public void setCurrentFlow(String currentFlow) { this.currentFlow = currentFlow; }
    public String getProposedFlow() { return proposedFlow; }
    public void setProposedFlow(String proposedFlow) { this.proposedFlow = proposedFlow; }
    public List<String> getInterfacesAffected() { return interfacesAffected; }
    public void setInterfacesAffected(List<String> interfacesAffected) { this.interfacesAffected = interfacesAffected; }
    public List<String> getDataModelChanges() { return dataModelChanges; }
    public void setDataModelChanges(List<String> dataModelChanges) { this.dataModelChanges = dataModelChanges; }
    public String getCompatibilityImpact() { return compatibilityImpact; }
    public void setCompatibilityImpact(String compatibilityImpact) { this.compatibilityImpact = compatibilityImpact; }
    public List<String> getDesignDecisions() { return designDecisions; }
    public void setDesignDecisions(List<String> designDecisions) { this.designDecisions = designDecisions; }
    public List<String> getTradeOffs() { return tradeOffs; }
    public void setTradeOffs(List<String> tradeOffs) { this.tradeOffs = tradeOffs; }
    public List<String> getRisks() { return risks; }
    public void setRisks(List<String> risks) { this.risks = risks; }
}
