package com.agentic.orchestrator.workflow;

import static org.assertj.core.api.Assertions.assertThat;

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
import com.agentic.orchestrator.governance.PolicyDecision;
import com.agentic.orchestrator.governance.PolicyEngine;
import com.agentic.orchestrator.metrics.WorkflowMetricsService;
import com.agentic.orchestrator.persistence.WorkflowStateRepository;
import com.agentic.orchestrator.requirement.RiskLevel;
import com.agentic.orchestrator.state.TaskState;
import com.agentic.orchestrator.state.WorkflowState;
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

class CompletedOrchestrationTest {

    private InMemoryWorkflowStateRepository repository;
    private WorkflowOrchestrator orchestrator;

    @BeforeEach
    void setUp() {
        repository = new InMemoryWorkflowStateRepository();
        orchestrator = new WorkflowOrchestrator(repository, registry(),
                Clock.fixed(Instant.parse("2026-08-15T20:00:00Z"), ZoneOffset.UTC));
    }

    @Test
    void greenfieldWorkflowProducesPlanParallelAnalysisAndReleaseReadiness() {
        WorkflowState created = orchestrator.createWorkflow("Build a URL shortener service that accepts HTTP/HTTPS URLs, generates 7-character Base62 short codes, redirects users, and tracks click analytics.");

        WorkflowState completed = orchestrator.start(created.getWorkflowId());

        assertThat(completed.getStatus()).isEqualTo(WorkflowStatus.COMPLETED);
        assertThat(completed.getArtifacts()).extracting("artifactType")
                .contains(ArtifactType.ENGINEERING_PLAN, ArtifactType.ARCHITECTURE_ASSESSMENT,
                        ArtifactType.SECURITY_ASSESSMENT, ArtifactType.TEST_PLAN, ArtifactType.RELEASE_READINESS_REPORT);
        assertThat(completed.getAuditEvents()).extracting("eventType")
                .contains("TASK_READY", "TASK_COMPLETED", "WORKFLOW_COMPLETED");
        assertThat(completed.getAuditEvents().stream()
                .filter(event -> "TASK_READY".equals(event.getEventType()))
                .map(event -> event.getTaskId())
                .toList()).contains(WorkflowOrchestrator.ARCHITECTURE_TASK_ID,
                        WorkflowOrchestrator.SECURITY_TASK_ID, WorkflowOrchestrator.TEST_PLANNING_TASK_ID);
    }

    @Test
    void customAliasSecurityFindingTriggersReplanningAndPlanV2() {
        WorkflowState created = orchestrator.createWorkflow("Add support for user-defined custom aliases.");

        WorkflowState completed = orchestrator.start(created.getWorkflowId());

        assertThat(completed.getStatus()).isEqualTo(WorkflowStatus.COMPLETED);
        assertThat(completed.getDecisions()).extracting("decisionType").contains("REPLAN_REQUIRED");
        assertThat(completed.getAuditEvents()).extracting("eventType").contains("REPLAN_REQUESTED", "REPLAN_COMPLETED");
        assertThat(completed.getArtifacts()).anySatisfy(artifact ->
                assertThat(artifact.getContent()).contains("planId='plan-" + completed.getWorkflowId() + "-v2"));
        assertThat(completed.getArtifacts()).anySatisfy(artifact ->
                assertThat(artifact.getContent()).contains("ReservedAliasPolicy"));
    }

    @Test
    void policyEngineDeniesProductionDeploymentAndRequiresBreakingChangeApproval() {
        PolicyEngine engine = new PolicyEngine();
        WorkflowState state = new WorkflowState();
        TaskState task = new TaskState();
        task.setRiskLevel(RiskLevel.HIGH);

        assertThat(engine.evaluate(com.agentic.orchestrator.agent.AgentType.RELEASE, task, "production deploy", state).decision())
                .isEqualTo(PolicyDecision.DENY);
        assertThat(engine.evaluate(com.agentic.orchestrator.agent.AgentType.IMPLEMENTATION, task, "public-api breaking change", state).decision())
                .isEqualTo(PolicyDecision.REQUIRE_APPROVAL);
    }

    @Test
    void metricsAreDerivedFromCompletedWorkflowAuditAndState() {
        WorkflowState created = orchestrator.createWorkflow("Build a URL shortener service.");
        WorkflowState completed = orchestrator.start(created.getWorkflowId());

        var metrics = new WorkflowMetricsService(repository).metricsFor(completed.getWorkflowId());

        assertThat(metrics.success()).isTrue();
        assertThat(metrics.totalTasks()).isEqualTo(completed.getTasks().size());
        assertThat(metrics.completedTasks()).isEqualTo(completed.getTasks().size());
        assertThat(metrics.replanCount()).isZero();
    }

    private AgentRegistry registry() {
        return new AgentRegistry(List.of(
                new RequirementAnalysisAgent(),
                new PlanningAgent(),
                new ArchitectureAgent(),
                new SecurityAgent(),
                new TestPlanningAgent(),
                new ImplementationAgent(),
                new ValidationAgent(),
                new DocumentationAgent(),
                new ReleaseReadinessAgent()
        ));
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
