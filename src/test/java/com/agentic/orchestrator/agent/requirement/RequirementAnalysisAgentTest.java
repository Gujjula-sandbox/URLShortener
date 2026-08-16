package com.agentic.orchestrator.agent.requirement;

import static org.assertj.core.api.Assertions.assertThat;

import com.agentic.orchestrator.agent.AgentContext;
import com.agentic.orchestrator.agent.AgentExecutionStatus;
import com.agentic.orchestrator.decision.DecisionRecord;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;

class RequirementAnalysisAgentTest {

    private final RequirementAnalysisAgent agent = new RequirementAnalysisAgent();

    @Test
    void detectsBlockingExpirationAmbiguity() {
        AgentContext context = new AgentContext();
        context.setWorkflowId("wf-1");
        context.setWorkflowRevision(1);
        context.setOriginalRequirement("Shortened URLs should expire automatically.");

        var result = agent.execute(context);

        assertThat(result.getStatus()).isEqualTo(AgentExecutionStatus.NEEDS_HUMAN_INPUT);
        assertThat(result.getFindings())
                .contains("Default expiration duration is unspecified.")
                .contains("Behavior after expiration is unspecified.")
                .contains("Whether expiration is user-configurable is unspecified.")
                .contains("Whether expired short codes can be reused is unspecified.");
        assertThat(result.getArtifacts()).hasSize(1);
    }

    @Test
    void clarificationResolvesExpirationAmbiguity() {
        AgentContext context = new AgentContext();
        context.setWorkflowId("wf-1");
        context.setWorkflowRevision(2);
        context.setOriginalRequirement("Shortened URLs should expire automatically.");
        context.setPriorDecisions(List.of(new DecisionRecord(
                "decision-1",
                "wf-1",
                2,
                "REQUIREMENT_CLARIFICATION",
                "Default expiration is 30 days. Users may optionally provide an earlier expiration time. "
                        + "Expired URLs return HTTP 410. Expired short codes are never reused.",
                "human clarification",
                "human",
                Instant.parse("2026-08-15T20:00:00Z"),
                "requirement-analysis",
                List.of()
        )));

        var result = agent.execute(context);

        assertThat(result.getStatus()).isEqualTo(AgentExecutionStatus.SUCCESS);
        assertThat(result.getArtifacts().getFirst().getContent()).contains("HTTP 410");
    }
}
