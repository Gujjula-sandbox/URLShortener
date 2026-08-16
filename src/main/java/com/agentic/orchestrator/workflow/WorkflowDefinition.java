package com.agentic.orchestrator.workflow;

import java.util.ArrayList;
import java.util.List;

public class WorkflowDefinition {
    private String workflowType;
    private String version;
    private List<WorkflowTaskDefinition> tasks = new ArrayList<>();

    public WorkflowDefinition() {
    }

    public WorkflowDefinition(String workflowType, String version, List<WorkflowTaskDefinition> tasks) {
        this.workflowType = workflowType;
        this.version = version;
        this.tasks = tasks == null ? new ArrayList<>() : new ArrayList<>(tasks);
    }

    public String getWorkflowType() { return workflowType; }
    public void setWorkflowType(String workflowType) { this.workflowType = workflowType; }
    public String getVersion() { return version; }
    public void setVersion(String version) { this.version = version; }
    public List<WorkflowTaskDefinition> getTasks() { return tasks; }
    public void setTasks(List<WorkflowTaskDefinition> tasks) { this.tasks = tasks; }
}
