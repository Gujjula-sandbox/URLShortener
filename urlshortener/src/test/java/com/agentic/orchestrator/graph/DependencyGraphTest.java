package com.agentic.orchestrator.graph;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.agentic.orchestrator.exception.InvalidWorkflowGraphException;
import com.agentic.orchestrator.state.TaskState;
import com.agentic.orchestrator.state.WorkflowState;
import com.agentic.orchestrator.workflow.TaskStatus;
import org.junit.jupiter.api.Test;

class DependencyGraphTest {

    @Test
    void noDependenciesAreAllReady() {
        DependencyGraph graph = new DependencyGraph();
        WorkflowState state = state("A", "B", "C");
        graph.addTask("A");
        graph.addTask("B");
        graph.addTask("C");

        assertThat(graph.getReadyTasks(state)).containsExactly("A", "B", "C");
    }

    @Test
    void sequentialDependenciesBecomeReadyInOrder() {
        DependencyGraph graph = new DependencyGraph();
        graph.addTask("A");
        graph.addDependency("B", "A");
        graph.addDependency("C", "B");
        graph.validate();
        WorkflowState state = state("A", "B", "C");

        assertThat(graph.getReadyTasks(state)).containsExactly("A");

        state.getTasks().get("A").setStatus(TaskStatus.COMPLETED);
        assertThat(graph.getReadyTasks(state)).containsExactly("B");

        state.getTasks().get("B").setStatus(TaskStatus.COMPLETED);
        assertThat(graph.getReadyTasks(state)).containsExactly("C");
    }

    @Test
    void branchingDependenciesBecomeReadyTogether() {
        DependencyGraph graph = new DependencyGraph();
        graph.addTask("A");
        graph.addDependency("B", "A");
        graph.addDependency("C", "A");
        WorkflowState state = state("A", "B", "C");

        state.getTasks().get("A").setStatus(TaskStatus.COMPLETED);

        assertThat(graph.getReadyTasks(state)).containsExactly("B", "C");
    }

    @Test
    void synchronizationWaitsForAllDependencies() {
        DependencyGraph graph = new DependencyGraph();
        graph.addTask("B");
        graph.addTask("C");
        graph.addDependency("D", "B");
        graph.addDependency("D", "C");
        WorkflowState state = state("B", "C", "D");

        state.getTasks().get("B").setStatus(TaskStatus.COMPLETED);
        assertThat(graph.getReadyTasks(state)).containsExactly("C");

        state.getTasks().get("C").setStatus(TaskStatus.COMPLETED);
        assertThat(graph.getReadyTasks(state)).containsExactly("D");
    }

    @Test
    void cycleIsRejected() {
        DependencyGraph graph = new DependencyGraph();
        graph.addDependency("A", "C");
        graph.addDependency("B", "A");
        graph.addDependency("C", "B");

        assertThatThrownBy(graph::validate)
                .isInstanceOf(InvalidWorkflowGraphException.class);
    }

    @Test
    void missingDependencyIsRejected() {
        DependencyGraph graph = new DependencyGraph();
        graph.addTask("A");
        graph.addDependency("B", "X");

        assertThatThrownBy(graph::validate)
                .isInstanceOf(InvalidWorkflowGraphException.class);
    }

    private WorkflowState state(String... taskIds) {
        WorkflowState state = new WorkflowState();
        for (String taskId : taskIds) {
            TaskState taskState = new TaskState();
            taskState.setTaskId(taskId);
            taskState.setStatus(TaskStatus.PENDING);
            state.getTasks().put(taskId, taskState);
        }
        return state;
    }
}
