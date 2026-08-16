package com.agentic.orchestrator.agent.planning;

import com.agentic.orchestrator.agent.AgentContext;
import com.agentic.orchestrator.agent.AgentResult;
import com.agentic.orchestrator.agent.AgentType;
import com.agentic.orchestrator.agent.EngineeringAgent;
import com.agentic.orchestrator.artifact.Artifact;
import com.agentic.orchestrator.artifact.ArtifactType;
import com.agentic.orchestrator.planning.EngineeringPlan;
import com.agentic.orchestrator.planning.EngineeringTaskPlan;
import com.agentic.orchestrator.requirement.RiskLevel;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class PlanningAgent implements EngineeringAgent {
    @Override
    public AgentType type() {
        return AgentType.PLANNING;
    }

    @Override
    public AgentResult execute(AgentContext context) {
        EngineeringPlan plan = new EngineeringPlan();
        plan.setWorkflowId(context.getWorkflowId());
        plan.setPlanRevision(context.getPriorDecisions().stream()
                .anyMatch(decision -> decision.getDecisionType().contains("REPLAN")) ? 2 : 1);
        plan.setPlanId("plan-" + context.getWorkflowId() + "-v" + plan.getPlanRevision());
        plan.setRiskLevel(riskFor(context.getOriginalRequirement()));
        plan.getAffectedComponents().addAll(affectedComponents(context.getOriginalRequirement()));
        plan.getAssumptions().add("Agents produce reviewable artifacts; orchestrator owns scheduling and gates.");
        plan.getValidationRequirements().addAll(List.of("unit tests", "integration tests", "security checks", "release readiness"));
        plan.getExpectedArtifacts().addAll(List.of("architecture assessment", "security assessment", "test plan", "release readiness report"));
        plan.getRisks().addAll(risks(context.getOriginalRequirement()));
        plan.getTasks().addAll(taskPlans(context.getOriginalRequirement(), plan.getPlanRevision()));

        Artifact artifact = new Artifact("artifact-" + context.getWorkflowId() + "-plan-v" + plan.getPlanRevision(),
                ArtifactType.ENGINEERING_PLAN, AgentType.PLANNING, context.getWorkflowRevision(), Instant.now(),
                render(plan), Map.of("planRevision", plan.getPlanRevision()));
        return AgentResult.success(List.of(artifact), "Engineering plan created.");
    }

    private RiskLevel riskFor(String requirement) {
        String lower = requirement.toLowerCase();
        if (lower.contains("custom alias")) {
            return RiskLevel.HIGH;
        }
        if (lower.contains("expire")) {
            return RiskLevel.MEDIUM;
        }
        return RiskLevel.LOW;
    }

    private List<String> affectedComponents(String requirement) {
        String lower = requirement.toLowerCase();
        if (lower.contains("custom alias")) {
            return List.of("CreateShortUrlRequest", "UrlShorteningService", "UrlRepository", "RedirectController",
                    "UrlValidator", "GlobalExceptionHandler", "OpenAPI", "tests");
        }
        return List.of("controller", "service", "repository", "validation", "tests", "documentation");
    }

    private List<String> risks(String requirement) {
        if (requirement.toLowerCase().contains("custom alias")) {
            return List.of("Reserved route collisions with api, actuator, swagger-ui, v3.",
                    "Alias validation may create public API compatibility concerns.");
        }
        return List.of("Implementation must preserve existing URL shortener behavior.");
    }

    private List<EngineeringTaskPlan> taskPlans(String requirement, int planRevision) {
        boolean alias = requirement.toLowerCase().contains("custom alias");
        return List.of(
                new EngineeringTaskPlan("architecture", "Architecture assessment", "Identify impacted modules and control flow.",
                        AgentType.ARCHITECTURE, Set.of("planning"), RiskLevel.MEDIUM, false, true, 2,
                        List.of("ArchitectureAssessment")),
                new EngineeringTaskPlan("security", "Security assessment", "Evaluate validation, redirects, route collisions, and policy risk.",
                        AgentType.SECURITY, Set.of("planning"), alias ? RiskLevel.HIGH : RiskLevel.MEDIUM, false, true, 2,
                        List.of("SecurityAssessment")),
                new EngineeringTaskPlan("test-planning", "Test plan", "Derive unit, integration, regression, negative, concurrency, and security tests.",
                        AgentType.TEST_PLANNING, Set.of("planning"), RiskLevel.LOW, false, true, 2,
                        List.of("TestPlan")),
                new EngineeringTaskPlan(alias && planRevision > 1 ? "reserved-alias-policy" : "implementation",
                        alias && planRevision > 1 ? "Reserved alias policy" : "Implementation",
                        alias && planRevision > 1 ? "Add reserved alias validation before implementation."
                                : "Perform implementation after synchronized analysis.",
                        AgentType.IMPLEMENTATION, Set.of("architecture", "security", "test-planning"),
                        alias ? RiskLevel.HIGH : RiskLevel.MEDIUM, alias, false, 2, List.of("implementation notes")),
                new EngineeringTaskPlan("validation", "Validation", "Run quality and regression checks.",
                        AgentType.VALIDATION, Set.of(alias && planRevision > 1 ? "reserved-alias-policy" : "implementation"),
                        RiskLevel.MEDIUM, false, false, 2, List.of("validation report")),
                new EngineeringTaskPlan("documentation", "Documentation", "Update operational and API documentation.",
                        AgentType.DOCUMENTATION, Set.of("validation"), RiskLevel.LOW, false, false, 1, List.of("docs")),
                new EngineeringTaskPlan("release", "Release readiness", "Verify final release readiness and human approval readiness.",
                        AgentType.RELEASE, Set.of("documentation"), RiskLevel.MEDIUM, true, false, 1,
                        List.of("ReleaseReadinessReport"))
        );
    }

    private String render(EngineeringPlan plan) {
        return "EngineeringPlan{planId='%s', revision=%d, affectedComponents=%s, tasks=%s, risks=%s}"
                .formatted(plan.getPlanId(), plan.getPlanRevision(), plan.getAffectedComponents(),
                        plan.getTasks().stream().map(EngineeringTaskPlan::getTaskId).toList(), plan.getRisks());
    }
}
