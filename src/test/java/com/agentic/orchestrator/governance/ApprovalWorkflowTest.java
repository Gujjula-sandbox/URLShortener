package com.agentic.orchestrator.governance;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.agentic.orchestrator.agent.AgentRegistry;
import com.agentic.orchestrator.agent.analysis.ArchitectureAgent;
import com.agentic.orchestrator.agent.analysis.SecurityAgent;
import com.agentic.orchestrator.agent.analysis.TestPlanningAgent;
import com.agentic.orchestrator.agent.execution.DocumentationAgent;
import com.agentic.orchestrator.agent.execution.ImplementationAgent;
import com.agentic.orchestrator.agent.execution.ValidationAgent;
import com.agentic.orchestrator.agent.planning.PlanningAgent;
import com.agentic.orchestrator.agent.release.ReleaseReadinessAgent;
import com.agentic.orchestrator.agent.requirement.RequirementAnalysisAgent;
import com.agentic.orchestrator.artifact.ArtifactType;
import com.agentic.orchestrator.exception.InvalidWorkflowTransitionException;
import com.agentic.orchestrator.persistence.WorkflowStateRepository;
import com.agentic.orchestrator.state.WorkflowState;
import com.agentic.orchestrator.workflow.TaskStatus;
import com.agentic.orchestrator.workflow.WorkflowOrchestrator;
import com.agentic.orchestrator.workflow.WorkflowStatus;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ApprovalWorkflowTest {

    private InMemoryWorkflowStateRepository repository;
    private WorkflowOrchestrator orchestrator;
    private ApprovalService approvalService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(Instant.parse("2026-08-15T20:00:00Z"), ZoneOffset.UTC);
        repository = new InMemoryWorkflowStateRepository();
        orchestrator = new WorkflowOrchestrator(
                repository,
                new AgentRegistry(List.of(
                        new RequirementAnalysisAgent(),
                        new PlanningAgent(),
                        new ArchitectureAgent(),
                        new SecurityAgent(),
                        new TestPlanningAgent(),
                        new ImplementationAgent(),
                        new ValidationAgent(),
                        new DocumentationAgent(),
                        new ReleaseReadinessAgent()
                )),
                clock
        );
        approvalService = new ApprovalService(repository, orchestrator, clock);
    }

    @Test
    void blockingAmbiguityCreatesPendingApproval() {
        WorkflowState created = orchestrator.createWorkflow("Shortened URLs should expire automatically.");

        WorkflowState state = orchestrator.start(created.getWorkflowId());

        assertThat(state.getStatus()).isEqualTo(WorkflowStatus.WAITING_FOR_APPROVAL);
        assertThat(state.getTasks().get(WorkflowOrchestrator.REQUIREMENT_TASK_ID).getStatus())
                .isEqualTo(TaskStatus.WAITING_FOR_APPROVAL);
        assertThat(state.getApprovals()).hasSize(1);
        assertThat(state.getApprovals().getFirst().getStatus()).isEqualTo(ApprovalStatus.PENDING);
        assertThat(state.getArtifacts()).hasSize(1);
        assertThat(state.getAuditEvents()).extracting("eventType").contains("APPROVAL_REQUESTED");
    }

    @Test
    void approvalResumesWorkflowAndRecordsDecision() {
        WorkflowState waiting = waitingWorkflow();
        String approvalId = waiting.getApprovals().getFirst().getApprovalId();
        int waitingRevision = waiting.getRevision();

        WorkflowState approved = approvalService.approve(waiting.getWorkflowId(), approvalId, "human", "Proceed with documented assumptions.");

        assertThat(approved.getApprovals().getFirst().getStatus()).isEqualTo(ApprovalStatus.APPROVED);
        assertThat(approved.getStatus()).isEqualTo(WorkflowStatus.RUNNING);
        assertThat(approved.getRevision()).isGreaterThan(waitingRevision);
        assertThat(approved.getDecisions()).hasSize(1);
        assertThat(approved.getAuditEvents()).extracting("eventType").contains("APPROVAL_GRANTED");
    }

    @Test
    void clarificationRerunsRequirementAnalysisAndPreservesLineage() {
        WorkflowState waiting = waitingWorkflow();
        String approvalId = waiting.getApprovals().getFirst().getApprovalId();

        WorkflowState resumed = approvalService.submitClarification(
                waiting.getWorkflowId(),
                approvalId,
                "human",
                "Default expiration is 30 days. Users may optionally provide an earlier expiration time. "
                        + "Expired URLs return HTTP 410. Expired short codes are never reused."
        );

        assertThat(resumed.getStatus()).isEqualTo(WorkflowStatus.COMPLETED);
        assertThat(resumed.getApprovals().getFirst().getStatus()).isEqualTo(ApprovalStatus.CHANGES_REQUESTED);
        assertThat(resumed.getDecisions()).hasSize(1);
        assertThat(resumed.getArtifacts()).hasSizeGreaterThanOrEqualTo(2);
        assertThat(resumed.getArtifacts().stream()
                .filter(artifact -> artifact.getArtifactType() == ArtifactType.NORMALIZED_REQUIREMENT)
                .toList()).hasSize(2);
        assertThat(resumed.getArtifacts().get(0).getArtifactId()).isNotEqualTo(resumed.getArtifacts().get(1).getArtifactId());
        assertThat(resumed.getArtifacts()).anySatisfy(artifact ->
                assertThat(artifact.getContent()).contains("Expired short codes are not reused"));
        assertThat(resumed.getArtifacts()).anySatisfy(artifact ->
                assertThat(artifact.getArtifactType()).isEqualTo(ArtifactType.ENGINEERING_PLAN));
        assertThat(resumed.getAuditEvents()).extracting("eventType")
                .contains("CLARIFICATION_SUBMITTED", "TASK_COMPLETED");
    }

    @Test
    void rejectionSafeStopsWorkflow() {
        WorkflowState waiting = waitingWorkflow();
        String approvalId = waiting.getApprovals().getFirst().getApprovalId();

        WorkflowState rejected = approvalService.reject(waiting.getWorkflowId(), approvalId, "human", "Too ambiguous.");

        assertThat(rejected.getApprovals().getFirst().getStatus()).isEqualTo(ApprovalStatus.REJECTED);
        assertThat(rejected.getStatus()).isEqualTo(WorkflowStatus.SAFE_STOPPED);
        assertThat(rejected.getAuditEvents()).extracting("eventType").contains("WORKFLOW_SAFE_STOPPED");
    }

    @Test
    void invalidDoubleApprovalFails() {
        WorkflowState waiting = waitingWorkflow();
        String approvalId = waiting.getApprovals().getFirst().getApprovalId();

        approvalService.approve(waiting.getWorkflowId(), approvalId, "human", "approved");

        assertThatThrownBy(() -> approvalService.approve(waiting.getWorkflowId(), approvalId, "human", "approved again"))
                .isInstanceOf(InvalidWorkflowTransitionException.class);
    }

    @Test
    void pendingApprovalCanBeReloadedFromRepository() {
        WorkflowState waiting = waitingWorkflow();

        WorkflowState loaded = repository.findById(waiting.getWorkflowId()).orElseThrow();

        assertThat(loaded.getStatus()).isEqualTo(WorkflowStatus.WAITING_FOR_APPROVAL);
        assertThat(loaded.getApprovals().getFirst().getStatus()).isEqualTo(ApprovalStatus.PENDING);
    }

    private WorkflowState waitingWorkflow() {
        WorkflowState created = orchestrator.createWorkflow("Shortened URLs should expire automatically.");
        return orchestrator.start(created.getWorkflowId());
    }

    private static final class InMemoryWorkflowStateRepository implements WorkflowStateRepository {
        private final Map<String, WorkflowState> states = new LinkedHashMap<>();

        @Override
        public WorkflowState save(WorkflowState state) {
            states.put(state.getWorkflowId(), state);
            return state;
        }

        @Override
        public Optional<WorkflowState> findById(String workflowId) {
            return Optional.ofNullable(states.get(workflowId));
        }

        @Override
        public List<WorkflowState> findAll() {
            return new ArrayList<>(states.values());
        }

        @Override
        public boolean exists(String workflowId) {
            return states.containsKey(workflowId);
        }
    }
}
