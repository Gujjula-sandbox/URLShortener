package com.agentic.orchestrator.governance;

import com.agentic.orchestrator.agent.AgentType;
import com.agentic.orchestrator.requirement.RiskLevel;
import com.agentic.orchestrator.state.TaskState;
import com.agentic.orchestrator.state.WorkflowState;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class PolicyEngine {
    private final List<Policy> policies = List.of(
            new Policy("destructive_change", "Destructive file deletion", "Destructive changes require human approval.",
                    RiskLevel.CRITICAL, List.of("delete", "destructive"), PolicyDecision.REQUIRE_APPROVAL),
            new Policy("outside_workspace_write", "Outside workspace write", "Writes outside the workspace are denied.",
                    RiskLevel.CRITICAL, List.of("outside-workspace"), PolicyDecision.DENY),
            new Policy("public_api_breaking_change", "Public API breaking change", "Public API changes require approval.",
                    RiskLevel.HIGH, List.of("public-api", "breaking"), PolicyDecision.REQUIRE_APPROVAL),
            new Policy("dependency_addition", "Dependency addition or upgrade", "Dependency changes require approval.",
                    RiskLevel.HIGH, List.of("dependency"), PolicyDecision.REQUIRE_APPROVAL),
            new Policy("security_critical_change", "Security critical change", "Critical security changes require approval.",
                    RiskLevel.CRITICAL, List.of("security-critical"), PolicyDecision.REQUIRE_APPROVAL),
            new Policy("production_deployment", "Production deployment", "Production deployment is denied in prototype mode.",
                    RiskLevel.CRITICAL, List.of("deploy", "production"), PolicyDecision.DENY),
            new Policy("secret_access", "Secret access", "Secret access is denied.",
                    RiskLevel.CRITICAL, List.of("secret"), PolicyDecision.DENY),
            new Policy("retry_limit_modification", "Retry limit modification", "Retry policy changes require approval.",
                    RiskLevel.HIGH, List.of("retry-limit"), PolicyDecision.REQUIRE_APPROVAL),
            new Policy("release_approval", "Release approval", "Release readiness requires final human approval.",
                    RiskLevel.HIGH, List.of("release"), PolicyDecision.REQUIRE_APPROVAL)
    );

    public PolicyEvaluation evaluate(AgentType agentType, TaskState task, String plannedAction, WorkflowState state) {
        String action = plannedAction == null ? "" : plannedAction.toLowerCase();
        List<Policy> matched = new ArrayList<>();
        for (Policy policy : policies) {
            if (policy.applicableActions().stream().anyMatch(action::contains)) {
                matched.add(policy);
            }
        }
        if (agentType == AgentType.RELEASE) {
            matched.add(policies.stream().filter(policy -> policy.policyId().equals("release_approval")).findFirst().orElseThrow());
        }
        if (matched.stream().anyMatch(policy -> policy.decision() == PolicyDecision.DENY)) {
            return new PolicyEvaluation(PolicyDecision.DENY, matched, "At least one matching policy denies this action.");
        }
        if (matched.stream().anyMatch(policy -> policy.decision() == PolicyDecision.REQUIRE_APPROVAL)
                || task.getRiskLevel() == RiskLevel.CRITICAL) {
            return new PolicyEvaluation(PolicyDecision.REQUIRE_APPROVAL, matched, "Human approval required by policy or risk.");
        }
        if (!matched.isEmpty()) {
            return new PolicyEvaluation(PolicyDecision.WARN, matched, "Policy warning only.");
        }
        return new PolicyEvaluation(PolicyDecision.ALLOW, List.of(), "No blocking policy matched.");
    }
}
