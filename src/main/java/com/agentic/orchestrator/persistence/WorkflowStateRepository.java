package com.agentic.orchestrator.persistence;

import com.agentic.orchestrator.state.WorkflowState;
import java.util.List;
import java.util.Optional;

public interface WorkflowStateRepository {
    WorkflowState save(WorkflowState state);

    Optional<WorkflowState> findById(String workflowId);

    List<WorkflowState> findAll();

    boolean exists(String workflowId);
}
