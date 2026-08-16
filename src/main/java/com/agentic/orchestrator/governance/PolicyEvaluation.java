package com.agentic.orchestrator.governance;

import java.util.List;

public record PolicyEvaluation(
        PolicyDecision decision,
        List<Policy> matchedPolicies,
        String reason
) {
}
