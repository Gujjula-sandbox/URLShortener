package com.agentic.orchestrator.persistence;

import com.agentic.orchestrator.exception.WorkflowPersistenceException;
import com.agentic.orchestrator.state.WorkflowState;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;
import tools.jackson.databind.ObjectMapper;

@Repository
public class FileWorkflowStateRepository implements WorkflowStateRepository {
    private final Path workflowDirectory;
    private final ObjectMapper objectMapper;

    @Autowired
    public FileWorkflowStateRepository(
            @Value("${orchestrator.workflow-store:.orchestrator/workflows}") String workflowDirectory,
            ObjectMapper objectMapper
    ) {
        this(Path.of(workflowDirectory), objectMapper);
    }

    public FileWorkflowStateRepository(Path workflowDirectory, ObjectMapper objectMapper) {
        this.workflowDirectory = workflowDirectory;
        this.objectMapper = objectMapper;
    }

    @Override
    public WorkflowState save(WorkflowState state) {
        try {
            Files.createDirectories(workflowDirectory);
            Path target = fileFor(state.getWorkflowId());
            Path temp = workflowDirectory.resolve(state.getWorkflowId() + ".json.tmp");
            objectMapper.writeValue(temp.toFile(), state);
            Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            return state;
        } catch (IOException ex) {
            throw new WorkflowPersistenceException("Could not persist workflow state.", ex);
        }
    }

    @Override
    public Optional<WorkflowState> findById(String workflowId) {
        Path file = fileFor(workflowId);
        if (!Files.exists(file)) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readValue(file.toFile(), WorkflowState.class));
        } catch (Exception ex) {
            throw new WorkflowPersistenceException("Could not load workflow state.", ex);
        }
    }

    @Override
    public List<WorkflowState> findAll() {
        if (!Files.exists(workflowDirectory)) {
            return List.of();
        }
        try (var stream = Files.list(workflowDirectory)) {
            List<WorkflowState> states = new ArrayList<>();
            for (Path file : stream.filter(path -> path.getFileName().toString().endsWith(".json")).toList()) {
                states.add(objectMapper.readValue(file.toFile(), WorkflowState.class));
            }
            return states;
        } catch (Exception ex) {
            throw new WorkflowPersistenceException("Could not list workflow states.", ex);
        }
    }

    @Override
    public boolean exists(String workflowId) {
        return Files.exists(fileFor(workflowId));
    }

    private Path fileFor(String workflowId) {
        return workflowDirectory.resolve(workflowId + ".json");
    }
}
