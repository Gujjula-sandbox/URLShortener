package com.agentic.orchestrator.reliability;

import com.agentic.orchestrator.agent.AgentType;
import com.agentic.orchestrator.requirement.RiskLevel;
import java.time.Instant;

public record ExecutionFailure(
        String failureType,
        String message,
        boolean retryable,
        RiskLevel severity,
        AgentType sourceAgent,
        int attempt,
        Instant timestamp
) {
}
