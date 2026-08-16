package com.agentic.orchestrator.planning;

import com.agentic.orchestrator.agent.AgentType;
import com.agentic.orchestrator.requirement.RiskLevel;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class EngineeringTaskPlan {
    private String taskId;
    private String name;
    private String description;
    private AgentType agentType;
    private Set<String> dependencies = new LinkedHashSet<>();
    private RiskLevel riskLevel = RiskLevel.LOW;
    private boolean approvalRequired;
    private boolean parallelizable;
    private int maxAttempts = 1;
    private List<String> expectedOutputs = new ArrayList<>();

    public EngineeringTaskPlan() {
    }

    public EngineeringTaskPlan(String taskId, String name, String description, AgentType agentType,
                               Set<String> dependencies, RiskLevel riskLevel, boolean approvalRequired,
                               boolean parallelizable, int maxAttempts, List<String> expectedOutputs) {
        this.taskId = taskId;
        this.name = name;
        this.description = description;
        this.agentType = agentType;
        this.dependencies = dependencies == null ? new LinkedHashSet<>() : new LinkedHashSet<>(dependencies);
        this.riskLevel = riskLevel;
        this.approvalRequired = approvalRequired;
        this.parallelizable = parallelizable;
        this.maxAttempts = maxAttempts;
        this.expectedOutputs = expectedOutputs == null ? new ArrayList<>() : new ArrayList<>(expectedOutputs);
    }

    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public AgentType getAgentType() { return agentType; }
    public void setAgentType(AgentType agentType) { this.agentType = agentType; }
    public Set<String> getDependencies() { return dependencies; }
    public void setDependencies(Set<String> dependencies) { this.dependencies = dependencies; }
    public RiskLevel getRiskLevel() { return riskLevel; }
    public void setRiskLevel(RiskLevel riskLevel) { this.riskLevel = riskLevel; }
    public boolean isApprovalRequired() { return approvalRequired; }
    public void setApprovalRequired(boolean approvalRequired) { this.approvalRequired = approvalRequired; }
    public boolean isParallelizable() { return parallelizable; }
    public void setParallelizable(boolean parallelizable) { this.parallelizable = parallelizable; }
    public int getMaxAttempts() { return maxAttempts; }
    public void setMaxAttempts(int maxAttempts) { this.maxAttempts = maxAttempts; }
    public List<String> getExpectedOutputs() { return expectedOutputs; }
    public void setExpectedOutputs(List<String> expectedOutputs) { this.expectedOutputs = expectedOutputs; }
}
