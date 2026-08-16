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
public class ArchitectureAgent implements EngineeringAgent {
    @Override
    public AgentType type() {
        return AgentType.ARCHITECTURE;
    }

    @Override
    public AgentResult execute(AgentContext context) {
        String aliasDetail = context.getOriginalRequirement().toLowerCase().contains("custom alias")
                ? "Impacted modules: CreateShortUrlRequest, UrlShorteningService, UrlRepository, RedirectController, OpenAPI."
                : "Impacted modules: URL creation, redirect resolution, analytics, documentation.";
        String content = "ArchitectureAssessment{currentFlow='Controller -> Service -> Repository', proposedFlow='"
                + aliasDetail + "', compatibilityImpact='Preserve existing generated-code behavior.'}";
        Artifact artifact = new Artifact("artifact-" + context.getWorkflowId() + "-architecture-v" + context.getWorkflowRevision(),
                ArtifactType.ARCHITECTURE_ASSESSMENT, AgentType.ARCHITECTURE, context.getWorkflowRevision(),
                Instant.now(), content, Map.of());
        return AgentResult.success(List.of(artifact), "Architecture assessment completed.");
    }
}
