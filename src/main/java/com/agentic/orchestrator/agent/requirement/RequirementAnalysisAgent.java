package com.agentic.orchestrator.agent.requirement;

import com.agentic.orchestrator.agent.AgentContext;
import com.agentic.orchestrator.agent.AgentResult;
import com.agentic.orchestrator.agent.AgentType;
import com.agentic.orchestrator.agent.EngineeringAgent;
import com.agentic.orchestrator.artifact.Artifact;
import com.agentic.orchestrator.artifact.ArtifactType;
import com.agentic.orchestrator.decision.DecisionRecord;
import com.agentic.orchestrator.requirement.Ambiguity;
import com.agentic.orchestrator.requirement.NormalizedRequirement;
import com.agentic.orchestrator.requirement.RiskLevel;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class RequirementAnalysisAgent implements EngineeringAgent {

    @Override
    public AgentType type() {
        return AgentType.REQUIREMENT;
    }

    @Override
    public AgentResult execute(AgentContext context) {
        NormalizedRequirement requirement = normalize(context);
        Artifact artifact = new Artifact(
                "artifact-" + context.getWorkflowId() + "-requirement-v" + (context.getAvailableArtifacts().size() + 1),
                ArtifactType.NORMALIZED_REQUIREMENT,
                AgentType.REQUIREMENT,
                context.getWorkflowRevision(),
                Instant.now(),
                render(requirement),
                Map.of("blockingAmbiguities", requirement.getAmbiguities().stream().filter(Ambiguity::isBlocking).count())
        );

        List<Ambiguity> blocking = requirement.getAmbiguities().stream().filter(Ambiguity::isBlocking).toList();
        if (!blocking.isEmpty()) {
            return AgentResult.needsHumanInput(List.of(artifact),
                    blocking.stream().map(Ambiguity::getDescription).toList(),
                    List.of("High-impact requirement ambiguity requires human approval."),
                    "Requirement analysis found blocking ambiguity.");
        }
        return AgentResult.success(List.of(artifact), "Requirement analysis completed.");
    }

    private NormalizedRequirement normalize(AgentContext context) {
        String raw = context.getOriginalRequirement();
        String combined = (raw + " " + context.getPriorDecisions().stream()
                .map(DecisionRecord::getDecision)
                .reduce("", (left, right) -> left + " " + right)).toLowerCase(Locale.ROOT);

        NormalizedRequirement normalized = new NormalizedRequirement();
        normalized.setOriginalRequirement(raw);
        normalized.setNormalizedProblemStatement(raw == null || raw.isBlank()
                ? "No requirement provided."
                : raw.trim().replaceAll("\\s+", " "));
        normalized.getFunctionalRequirements().add("Analyze stakeholder intent and produce testable engineering requirements.");
        normalized.getNonFunctionalRequirements().add("Preserve decisions, assumptions, and ambiguity as auditable workflow state.");
        normalized.getConstraints().add("Do not make high-impact assumptions without human approval.");
        normalized.setRiskLevel(RiskLevel.LOW);

        if (combined.contains("expire")) {
            normalized.setNormalizedProblemStatement("Define expiration behavior for shortened URLs.");
            normalized.getFunctionalRequirements().add("Determine whether a shortened URL is expired before redirecting.");
            normalized.getFunctionalRequirements().add("Return a defined response for expired shortened URLs.");
            normalized.setRiskLevel(RiskLevel.HIGH);
            addExpirationAmbiguitiesIfMissing(normalized, combined);
            if (normalized.getAmbiguities().isEmpty()) {
                normalized.getAcceptanceCriteria().add("When an expired short URL is requested, the API returns HTTP 410.");
                normalized.getAcceptanceCriteria().add("When a caller provides an earlier expiration time, the service honors that value.");
                normalized.getAcceptanceCriteria().add("Expired short codes are not reused.");
            }
        } else {
            normalized.getAcceptanceCriteria().add("The normalized requirement states the requested behavior in testable language.");
        }
        return normalized;
    }

    private void addExpirationAmbiguitiesIfMissing(NormalizedRequirement normalized, String combined) {
        List<Ambiguity> ambiguities = new ArrayList<>();
        if (!combined.contains("30 days") && !combined.contains("default expiration")) {
            ambiguities.add(ambiguity("amb-default-expiration", "Default expiration duration is unspecified.",
                    List.of("24 hours", "7 days", "30 days", "configurable by caller")));
        }
        if (!combined.contains("410")) {
            ambiguities.add(ambiguity("amb-expired-response", "Behavior after expiration is unspecified.",
                    List.of("HTTP 404", "HTTP 410", "redirect to an error page")));
        }
        if (!combined.contains("optional") && !combined.contains("user-configurable") && !combined.contains("earlier expiration")) {
            ambiguities.add(ambiguity("amb-user-configurable", "Whether expiration is user-configurable is unspecified.",
                    List.of("system default only", "caller may provide expiration", "admin-configured policies")));
        }
        if (!combined.contains("never reused") && !combined.contains("cannot be reused")) {
            ambiguities.add(ambiguity("amb-code-reuse", "Whether expired short codes can be reused is unspecified.",
                    List.of("never reuse", "reuse after expiration", "reuse after retention period")));
        }
        normalized.setAmbiguities(ambiguities);
    }

    private Ambiguity ambiguity(String id, String description, List<String> interpretations) {
        return new Ambiguity(id, description, "The choice changes API behavior and lifecycle semantics.", interpretations, true);
    }

    private String render(NormalizedRequirement requirement) {
        Map<String, Object> content = new LinkedHashMap<>();
        content.put("normalizedProblemStatement", requirement.getNormalizedProblemStatement());
        content.put("functionalRequirements", requirement.getFunctionalRequirements());
        content.put("ambiguities", requirement.getAmbiguities().stream().map(Ambiguity::getDescription).toList());
        content.put("acceptanceCriteria", requirement.getAcceptanceCriteria());
        content.put("riskLevel", requirement.getRiskLevel().name());
        return content.toString();
    }
}
