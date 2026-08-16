package com.agentic.orchestrator.workflow;

import com.agentic.orchestrator.agent.AgentContext;
import com.agentic.orchestrator.agent.AgentExecutionStatus;
import com.agentic.orchestrator.agent.AgentType;
import com.agentic.orchestrator.agent.AgentRegistry;
import com.agentic.orchestrator.agent.AgentResult;
import com.agentic.orchestrator.artifact.Artifact;
import com.agentic.orchestrator.audit.AuditEvent;
import com.agentic.orchestrator.decision.DecisionRecord;
import com.agentic.orchestrator.governance.ApprovalRequest;
import com.agentic.orchestrator.governance.ApprovalStatus;
import com.agentic.orchestrator.governance.ApprovalType;
import com.agentic.orchestrator.graph.DependencyGraph;
import com.agentic.orchestrator.persistence.WorkflowStateRepository;
import com.agentic.orchestrator.requirement.RiskLevel;
import com.agentic.orchestrator.state.TaskState;
import com.agentic.orchestrator.state.WorkflowState;
import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class WorkflowOrchestrator {
    public static final String REQUIREMENT_TASK_ID = "requirement-analysis";
    public static final String PLANNING_TASK_ID = "planning";
    public static final String ARCHITECTURE_TASK_ID = "architecture";
    public static final String SECURITY_TASK_ID = "security";
    public static final String TEST_PLANNING_TASK_ID = "test-planning";
    public static final String IMPLEMENTATION_TASK_ID = "implementation";
    public static final String VALIDATION_TASK_ID = "validation";
    public static final String DOCUMENTATION_TASK_ID = "documentation";
    public static final String RELEASE_TASK_ID = "release";

    private final WorkflowStateRepository repository;
    private final AgentRegistry agentRegistry;
    private final Clock clock;

    public WorkflowOrchestrator(WorkflowStateRepository repository, AgentRegistry agentRegistry, Clock clock) {
        this.repository = repository;
        this.agentRegistry = agentRegistry;
        this.clock = clock;
    }

    public WorkflowState createWorkflow(String originalRequirement) {
        Instant now = Instant.now(clock);
        WorkflowState state = new WorkflowState();
        state.setWorkflowId("wf-" + UUID.randomUUID());
        state.setWorkflowType("URL_SHORTENER_ENGINEERING");
        state.setRevision(1);
        state.setStatus(WorkflowStatus.CREATED);
        state.setOriginalRequirement(originalRequirement);
        state.setCreatedAt(now);
        state.setUpdatedAt(now);
        addTask(state, REQUIREMENT_TASK_ID, AgentType.REQUIREMENT, RiskLevel.LOW, 1, false);
        addTask(state, PLANNING_TASK_ID, AgentType.PLANNING, RiskLevel.MEDIUM, 2, false, REQUIREMENT_TASK_ID);
        addTask(state, ARCHITECTURE_TASK_ID, AgentType.ARCHITECTURE, RiskLevel.MEDIUM, 2, true, PLANNING_TASK_ID);
        addTask(state, SECURITY_TASK_ID, AgentType.SECURITY, RiskLevel.HIGH, 2, true, PLANNING_TASK_ID);
        addTask(state, TEST_PLANNING_TASK_ID, AgentType.TEST_PLANNING, RiskLevel.LOW, 2, true, PLANNING_TASK_ID);
        addTask(state, IMPLEMENTATION_TASK_ID, AgentType.IMPLEMENTATION, RiskLevel.HIGH, 2, false,
                ARCHITECTURE_TASK_ID, SECURITY_TASK_ID, TEST_PLANNING_TASK_ID);
        addTask(state, VALIDATION_TASK_ID, AgentType.VALIDATION, RiskLevel.MEDIUM, 2, false, IMPLEMENTATION_TASK_ID);
        addTask(state, DOCUMENTATION_TASK_ID, AgentType.DOCUMENTATION, RiskLevel.LOW, 1, false, VALIDATION_TASK_ID);
        addTask(state, RELEASE_TASK_ID, AgentType.RELEASE, RiskLevel.MEDIUM, 1, false, DOCUMENTATION_TASK_ID);
        addAudit(state, "system", "orchestrator", "WORKFLOW_CREATED", null, Map.of("requirement", originalRequirement));
        return repository.save(state);
    }

    public WorkflowState start(String workflowId) {
        WorkflowState state = getWorkflow(workflowId);
        state.setStatus(WorkflowStatus.RUNNING);
        state.incrementRevision(Instant.now(clock));
        addAudit(state, "system", "orchestrator", "WORKFLOW_STARTED", null, Map.of());
        return runReadyTasks(state);
    }

    public WorkflowState runReadyTasks(WorkflowState state) {
        DependencyGraph graph = graphFromState(state);
        graph.validate();
        boolean progressed = true;
        while (progressed && state.getStatus() == WorkflowStatus.RUNNING) {
            progressed = false;
            List<String> readyTasks = graph.getReadyTasks(state);
            for (String readyTask : readyTasks) {
                addAudit(state, "system", "orchestrator", "TASK_READY", readyTask,
                        Map.of("parallelizable", state.getTasks().get(readyTask).isParallelizable()));
            }
            for (String taskId : readyTasks) {
                executeTask(state, taskId);
                progressed = true;
                if (state.getStatus() == WorkflowStatus.WAITING_FOR_APPROVAL
                        || state.getStatus() == WorkflowStatus.SAFE_STOPPED) {
                    break;
                }
            }
        }
        return repository.save(state);
    }

    public WorkflowState getWorkflow(String workflowId) {
        return repository.findById(workflowId)
                .orElseThrow(() -> new com.agentic.orchestrator.exception.InvalidWorkflowTransitionException("Workflow not found: " + workflowId));
    }

    public List<String> determineExecutableTasks(String workflowId) {
        WorkflowState state = getWorkflow(workflowId);
        return graphFromState(state).getReadyTasks(state);
    }

    public WorkflowState rerunRequirementAnalysis(WorkflowState state) {
        TaskState task = state.getTasks().get(REQUIREMENT_TASK_ID);
        task.setStatus(TaskStatus.PENDING);
        task.setApprovalStatus(ApprovalStatus.NOT_REQUIRED);
        return runReadyTasks(state);
    }

    private void executeTask(WorkflowState state, String taskId) {
        TaskState task = state.getTasks().get(taskId);
        Instant now = Instant.now(clock);
        task.setStatus(TaskStatus.RUNNING);
        task.setStartedAt(now);
        task.setAttemptCount(task.getAttemptCount() + 1);
        state.incrementRevision(now);
        addAudit(state, "system", "orchestrator", "TASK_STARTED", taskId, Map.of());

        AgentContext context = new AgentContext();
        context.setWorkflowId(state.getWorkflowId());
        context.setTaskId(taskId);
        context.setWorkflowRevision(state.getRevision());
        context.setOriginalRequirement(state.getOriginalRequirement());
        context.setPriorDecisions(state.getDecisions());
        context.setAvailableArtifacts(state.getArtifacts());
        context.setAttemptNumber(task.getAttemptCount());

        AgentResult result = agentRegistry.get(task.getAssignedAgent()).execute(context);
        for (Artifact artifact : result.getArtifacts()) {
            state.getArtifacts().add(artifact);
            task.getOutputArtifactIds().add(artifact.getArtifactId());
            addAudit(state, "agent", task.getAssignedAgent().name(), "ARTIFACT_CREATED", taskId,
                    Map.of("artifactId", artifact.getArtifactId()));
        }

        if (result.getStatus() == AgentExecutionStatus.NEEDS_HUMAN_INPUT) {
            requestApproval(state, task, taskId, ApprovalType.REQUIREMENT_AMBIGUITY, result.getSummary(),
                    result.getFindings(), result.getRisks());
            return;
        }

        if (result.getStatus() == AgentExecutionStatus.REPLAN_REQUIRED) {
            state.getDecisions().add(new DecisionRecord("decision-" + UUID.randomUUID(), state.getWorkflowId(),
                    state.getRevision(), "REPLAN_REQUIRED", result.getReplanReason(),
                    "Triggered by agent finding.", task.getAssignedAgent().name(), Instant.now(clock), taskId,
                    new ArrayList<>(task.getOutputArtifactIds())));
            state.incrementRevision(Instant.now(clock));
            addAudit(state, "agent", task.getAssignedAgent().name(), "REPLAN_REQUESTED", taskId,
                    Map.of("reason", result.getReplanReason()));
            for (String affectedTask : result.getAffectedTasks()) {
                TaskState affected = state.getTasks().get(affectedTask);
                if (affected != null && affected.getStatus() != TaskStatus.COMPLETED) {
                    affected.setStatus(TaskStatus.STALE);
                    addAudit(state, "system", "orchestrator", "ARTIFACT_INVALIDATED", affectedTask, Map.of());
                    affected.setStatus(TaskStatus.PENDING);
                }
            }
            TaskState planning = state.getTasks().get(PLANNING_TASK_ID);
            planning.setStatus(TaskStatus.PENDING);
            task.setStatus(TaskStatus.COMPLETED);
            task.setCompletedAt(Instant.now(clock));
            addAudit(state, "system", "orchestrator", "REPLAN_COMPLETED", PLANNING_TASK_ID,
                    Map.of("planRevision", 2));
            return;
        }

        task.setStatus(TaskStatus.COMPLETED);
        task.setCompletedAt(Instant.now(clock));
        if (allTasksComplete(state)) {
            state.setStatus(WorkflowStatus.COMPLETED);
            addAudit(state, "system", "orchestrator", "WORKFLOW_COMPLETED", null, Map.of());
        }
        state.incrementRevision(Instant.now(clock));
        addAudit(state, "agent", task.getAssignedAgent().name(), "TASK_COMPLETED", taskId, Map.of());
    }

    private void requestApproval(WorkflowState state, TaskState task, String taskId, ApprovalType type,
                                 String reason, List<String> questions, List<String> assumptions) {
        ApprovalRequest approval = new ApprovalRequest();
        approval.setApprovalId("approval-" + UUID.randomUUID());
        approval.setWorkflowId(state.getWorkflowId());
        approval.setTaskId(taskId);
        approval.setType(type);
        approval.setStatus(ApprovalStatus.PENDING);
        approval.setReason(reason);
        approval.setQuestions(questions);
        approval.setProposedAssumptions(assumptions);
        approval.setRequestedBy(task.getAssignedAgent().name());
        approval.setRequestedAt(Instant.now(clock));
        state.getApprovals().add(approval);
        task.setStatus(TaskStatus.WAITING_FOR_APPROVAL);
        task.setApprovalStatus(ApprovalStatus.PENDING);
        state.setStatus(WorkflowStatus.WAITING_FOR_APPROVAL);
        state.incrementRevision(Instant.now(clock));
        addAudit(state, "system", "orchestrator", "APPROVAL_REQUESTED", taskId,
                Map.of("approvalId", approval.getApprovalId()));
    }

    private void addTask(WorkflowState state, String taskId, AgentType agentType, RiskLevel riskLevel,
                         int maxAttempts, boolean parallelizable, String... dependencies) {
        TaskState task = new TaskState();
        task.setTaskId(taskId);
        task.setAssignedAgent(agentType);
        task.setStatus(TaskStatus.PENDING);
        task.setRiskLevel(riskLevel);
        task.setMaxAttempts(maxAttempts);
        task.setParallelizable(parallelizable);
        task.setDependencies(List.of(dependencies));
        state.getTasks().put(taskId, task);
    }

    private DependencyGraph graphFromState(WorkflowState state) {
        DependencyGraph graph = new DependencyGraph();
        for (TaskState task : state.getTasks().values()) {
            graph.addTask(task.getTaskId());
            for (String dependency : task.getDependencies()) {
                graph.addDependency(task.getTaskId(), dependency);
            }
        }
        return graph;
    }

    private boolean allTasksComplete(WorkflowState state) {
        return state.getTasks().values().stream().allMatch(task -> task.getStatus() == TaskStatus.COMPLETED);
    }

    private void addAudit(WorkflowState state, String actorType, String actor, String eventType,
                          String taskId, Map<String, Object> details) {
        state.getAuditEvents().add(new AuditEvent("evt-" + UUID.randomUUID(), state.getWorkflowId(),
                state.getRevision(), taskId, actorType, actor, eventType, Instant.now(clock), details));
    }
}
