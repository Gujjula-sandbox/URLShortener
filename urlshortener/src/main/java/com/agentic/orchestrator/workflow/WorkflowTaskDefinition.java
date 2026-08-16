package com.agentic.orchestrator.workflow;

import com.agentic.orchestrator.agent.AgentType;
import java.util.LinkedHashSet;
import java.util.Set;

public class WorkflowTaskDefinition {
    private String taskId;
    private String name;
    private AgentType agentType;
    private Set<String> dependencies = new LinkedHashSet<>();
    private boolean approvalRequired;
    private int maxAttempts = 1;

    public WorkflowTaskDefinition() {
    }

    public WorkflowTaskDefinition(String taskId, String name, AgentType agentType, Set<String> dependencies,
                                  boolean approvalRequired, int maxAttempts) {
        this.taskId = taskId;
        this.name = name;
        this.agentType = agentType;
        this.dependencies = dependencies == null ? new LinkedHashSet<>() : new LinkedHashSet<>(dependencies);
        this.approvalRequired = approvalRequired;
        this.maxAttempts = maxAttempts;
    }

    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public AgentType getAgentType() { return agentType; }
    public void setAgentType(AgentType agentType) { this.agentType = agentType; }
    public Set<String> getDependencies() { return dependencies; }
    public void setDependencies(Set<String> dependencies) { this.dependencies = dependencies; }
    public boolean isApprovalRequired() { return approvalRequired; }
    public void setApprovalRequired(boolean approvalRequired) { this.approvalRequired = approvalRequired; }
    public int getMaxAttempts() { return maxAttempts; }
    public void setMaxAttempts(int maxAttempts) { this.maxAttempts = maxAttempts; }
}
