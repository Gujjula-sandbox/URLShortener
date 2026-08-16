package com.agentic.orchestrator.agent;

import com.agentic.orchestrator.exception.InvalidWorkflowTransitionException;
import java.util.Collection;
import java.util.EnumMap;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class AgentRegistry {
    private final Map<AgentType, EngineeringAgent> agents = new EnumMap<>(AgentType.class);

    public AgentRegistry(Collection<EngineeringAgent> registeredAgents) {
        for (EngineeringAgent agent : registeredAgents) {
            register(agent);
        }
    }

    public final void register(EngineeringAgent agent) {
        EngineeringAgent existing = agents.putIfAbsent(agent.type(), agent);
        if (existing != null) {
            throw new InvalidWorkflowTransitionException("Duplicate agent registration for " + agent.type());
        }
    }

    public EngineeringAgent get(AgentType type) {
        EngineeringAgent agent = agents.get(type);
        if (agent == null) {
            throw new InvalidWorkflowTransitionException("No engineering agent registered for " + type);
        }
        return agent;
    }
}
