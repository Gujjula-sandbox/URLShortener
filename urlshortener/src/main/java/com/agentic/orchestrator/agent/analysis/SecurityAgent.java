package com.agentic.orchestrator.agent.analysis;

import com.agentic.orchestrator.agent.AgentContext;
import com.agentic.orchestrator.agent.AgentResult;
import com.agentic.orchestrator.agent.AgentType;
import com.agentic.orchestrator.agent.EngineeringAgent;
import com.agentic.orchestrator.artifact.Artifact;
import com.agentic.orchestrator.artifact.ArtifactType;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class SecurityAgent implements EngineeringAgent {
    @Override
    public AgentType type() {
        return AgentType.SECURITY;
    }

    @Override
    public AgentResult execute(AgentContext context) {
        boolean customAlias = context.getOriginalRequirement().toLowerCase().contains("custom alias");
        boolean alreadyReplanned = context.getPriorDecisions().stream()
                .anyMatch(decision -> decision.getDecisionType().contains("REPLAN"));
        String content = customAlias
                ? "SecurityAssessment{severity='HIGH', findings=[reserved route collisions: api, actuator, swagger-ui, v3], mitigations=[ReservedAliasPolicy, conflict tests]}"
                : "SecurityAssessment{severity='LOW', findings=[validate http/https URLs, avoid unsafe redirects], mitigations=[existing validator]}";
        Artifact artifact = new Artifact("artifact-" + context.getWorkflowId() + "-security-v" + context.getWorkflowRevision(),
                ArtifactType.SECURITY_ASSESSMENT, AgentType.SECURITY, context.getWorkflowRevision(),
                Instant.now(), content, Map.of("severity", customAlias ? "HIGH" : "LOW"));
        if (customAlias && !alreadyReplanned) {
            return AgentResult.replanRequired(List.of(artifact), "Security assessment requires replanning.",
                    "Custom aliases can collide with reserved routes: api, actuator, swagger-ui, v3.",
                    List.of("implementation", "validation", "documentation"),
                    List.of("Add ReservedAliasPolicy before implementation."));
        }
        return AgentResult.success(List.of(artifact), "Security assessment completed.");
    }
}
