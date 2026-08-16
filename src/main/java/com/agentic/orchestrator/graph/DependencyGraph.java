package com.agentic.orchestrator.graph;

import com.agentic.orchestrator.exception.InvalidWorkflowGraphException;
import com.agentic.orchestrator.state.TaskState;
import com.agentic.orchestrator.state.WorkflowState;
import com.agentic.orchestrator.workflow.TaskStatus;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class DependencyGraph {
    private final Set<String> tasks = new LinkedHashSet<>();
    private final Map<String, Set<String>> dependencies = new LinkedHashMap<>();
    private final Map<String, Set<String>> dependents = new LinkedHashMap<>();

    public void addTask(String taskId) {
        tasks.add(taskId);
        dependencies.computeIfAbsent(taskId, ignored -> new LinkedHashSet<>());
        dependents.computeIfAbsent(taskId, ignored -> new LinkedHashSet<>());
    }

    public void addDependency(String taskId, String dependsOnTaskId) {
        addTask(taskId);
        dependencies.computeIfAbsent(taskId, ignored -> new LinkedHashSet<>()).add(dependsOnTaskId);
        dependents.computeIfAbsent(dependsOnTaskId, ignored -> new LinkedHashSet<>()).add(taskId);
    }

    public Set<String> getDependencies(String taskId) {
        return Set.copyOf(dependencies.getOrDefault(taskId, Set.of()));
    }

    public Set<String> getDependents(String taskId) {
        return Set.copyOf(dependents.getOrDefault(taskId, Set.of()));
    }

    public List<String> getReadyTasks(WorkflowState state) {
        List<String> ready = new ArrayList<>();
        for (String taskId : tasks) {
            TaskState task = state.getTasks().get(taskId);
            if (task == null || task.getStatus() != TaskStatus.PENDING) {
                continue;
            }
            boolean dependenciesComplete = getDependencies(taskId).stream()
                    .allMatch(dependency -> {
                        TaskState dependencyState = state.getTasks().get(dependency);
                        return dependencyState != null && dependencyState.getStatus() == TaskStatus.COMPLETED;
                    });
            if (dependenciesComplete) {
                ready.add(taskId);
            }
        }
        return ready;
    }

    public boolean hasCycle() {
        Map<String, VisitState> visitStates = new LinkedHashMap<>();
        for (String task : tasks) {
            if (detectCycle(task, visitStates)) {
                return true;
            }
        }
        return false;
    }

    public void validate() {
        for (Map.Entry<String, Set<String>> entry : dependencies.entrySet()) {
            for (String dependency : entry.getValue()) {
                if (!tasks.contains(dependency)) {
                    throw new InvalidWorkflowGraphException("Task " + entry.getKey()
                            + " depends on missing task " + dependency);
                }
            }
        }
        if (hasCycle()) {
            throw new InvalidWorkflowGraphException("Workflow dependency graph contains a cycle.");
        }
    }

    private boolean detectCycle(String task, Map<String, VisitState> visitStates) {
        VisitState current = visitStates.get(task);
        if (current == VisitState.VISITING) {
            return true;
        }
        if (current == VisitState.VISITED) {
            return false;
        }
        visitStates.put(task, VisitState.VISITING);
        for (String dependent : getDependents(task)) {
            if (detectCycle(dependent, visitStates)) {
                return true;
            }
        }
        visitStates.put(task, VisitState.VISITED);
        return false;
    }

    private enum VisitState {
        VISITING,
        VISITED
    }
}
