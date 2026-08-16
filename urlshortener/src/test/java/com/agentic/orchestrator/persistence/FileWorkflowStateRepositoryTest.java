package com.agentic.orchestrator.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import com.agentic.orchestrator.agent.AgentType;
import com.agentic.orchestrator.governance.ApprovalRequest;
import com.agentic.orchestrator.governance.ApprovalStatus;
import com.agentic.orchestrator.governance.ApprovalType;
import com.agentic.orchestrator.state.TaskState;
import com.agentic.orchestrator.state.WorkflowState;
import com.agentic.orchestrator.workflow.TaskStatus;
import com.agentic.orchestrator.workflow.WorkflowStatus;
import java.nio.file.Path;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import com.urlshortener.UrlshortenerApplication;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(classes = UrlshortenerApplication.class)
class FileWorkflowStateRepositoryTest {

    @Autowired
    private ObjectMapper objectMapper;

    @TempDir
    private Path tempDir;

    @Test
    void savedWorkflowStateReloadsFromNewRepository() {
        FileWorkflowStateRepository repository = new FileWorkflowStateRepository(tempDir, objectMapper);
        WorkflowState state = workflowState();

        repository.save(state);

        FileWorkflowStateRepository reloadedRepository = new FileWorkflowStateRepository(tempDir, objectMapper);
        WorkflowState reloaded = reloadedRepository.findById("wf-123").orElseThrow();

        assertThat(reloaded.getWorkflowId()).isEqualTo("wf-123");
        assertThat(reloaded.getStatus()).isEqualTo(WorkflowStatus.WAITING_FOR_APPROVAL);
        assertThat(reloaded.getRevision()).isEqualTo(3);
        assertThat(reloaded.getApprovals()).hasSize(1);
        assertThat(reloaded.getApprovals().getFirst().getStatus()).isEqualTo(ApprovalStatus.PENDING);
        assertThat(reloaded.getTasks().get("requirement-analysis").getStatus()).isEqualTo(TaskStatus.WAITING_FOR_APPROVAL);
    }

    private WorkflowState workflowState() {
        WorkflowState state = new WorkflowState();
        state.setWorkflowId("wf-123");
        state.setWorkflowType("URL_SHORTENER_ENGINEERING");
        state.setRevision(3);
        state.setStatus(WorkflowStatus.WAITING_FOR_APPROVAL);
        state.setOriginalRequirement("Shortened URLs should expire automatically.");
        state.setCreatedAt(Instant.parse("2026-08-15T20:00:00Z"));
        state.setUpdatedAt(Instant.parse("2026-08-15T20:00:00Z"));

        TaskState task = new TaskState();
        task.setTaskId("requirement-analysis");
        task.setAssignedAgent(AgentType.REQUIREMENT);
        task.setStatus(TaskStatus.WAITING_FOR_APPROVAL);
        task.setApprovalStatus(ApprovalStatus.PENDING);
        state.getTasks().put(task.getTaskId(), task);

        ApprovalRequest approval = new ApprovalRequest();
        approval.setApprovalId("approval-123");
        approval.setWorkflowId("wf-123");
        approval.setTaskId("requirement-analysis");
        approval.setType(ApprovalType.REQUIREMENT_AMBIGUITY);
        approval.setStatus(ApprovalStatus.PENDING);
        approval.setReason("Blocking ambiguity");
        approval.setRequestedBy("REQUIREMENT");
        approval.setRequestedAt(Instant.parse("2026-08-15T20:00:00Z"));
        state.getApprovals().add(approval);
        return state;
    }
}
