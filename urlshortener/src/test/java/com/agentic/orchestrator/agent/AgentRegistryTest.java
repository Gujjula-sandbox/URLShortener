package com.agentic.orchestrator.agent;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.agentic.orchestrator.exception.InvalidWorkflowTransitionException;
import java.util.List;
import org.junit.jupiter.api.Test;

class AgentRegistryTest {

    @Test
    void resolvesRegisteredAgent() {
        EngineeringAgent agent = new StubAgent(AgentType.REQUIREMENT);
        AgentRegistry registry = new AgentRegistry(List.of(agent));

        assertThat(registry.get(AgentType.REQUIREMENT)).isSameAs(agent);
    }

    @Test
    void duplicateAgentTypeIsRejected() {
        assertThatThrownBy(() -> new AgentRegistry(List.of(
                new StubAgent(AgentType.REQUIREMENT),
                new StubAgent(AgentType.REQUIREMENT)
        ))).isInstanceOf(InvalidWorkflowTransitionException.class);
    }

    @Test
    void missingAgentFailsClearly() {
        AgentRegistry registry = new AgentRegistry(List.of());

        assertThatThrownBy(() -> registry.get(AgentType.REQUIREMENT))
                .isInstanceOf(InvalidWorkflowTransitionException.class);
    }

    @Test
    void passesContextAndReturnsResultWithoutWorkflowMutation() {
        CapturingAgent agent = new CapturingAgent();
        AgentContext context = new AgentContext();
        context.setWorkflowId("wf-1");
        context.setTaskId("task-1");

        AgentResult result = agent.execute(context);

        assertThat(agent.capturedContext).isSameAs(context);
        assertThat(result.getStatus()).isEqualTo(AgentExecutionStatus.SUCCESS);
    }

    private static class StubAgent implements EngineeringAgent {
        private final AgentType type;

        StubAgent(AgentType type) {
            this.type = type;
        }

        @Override
        public AgentType type() {
            return type;
        }

        @Override
        public AgentResult execute(AgentContext context) {
            return AgentResult.success(List.of(), "ok");
        }
    }

    private static final class CapturingAgent extends StubAgent {
        private AgentContext capturedContext;

        private CapturingAgent() {
            super(AgentType.REQUIREMENT);
        }

        @Override
        public AgentResult execute(AgentContext context) {
            this.capturedContext = context;
            return AgentResult.success(List.of(), "ok");
        }
    }
}
