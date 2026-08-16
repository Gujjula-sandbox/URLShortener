package com.agentic.orchestrator.agent;

public interface EngineeringAgent {
    AgentType type();

    AgentResult execute(AgentContext context);
}
