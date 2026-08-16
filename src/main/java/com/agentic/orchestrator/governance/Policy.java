package com.agentic.orchestrator.governance;

import com.agentic.orchestrator.requirement.RiskLevel;
import java.util.List;

public record Policy(
        String policyId,
        String name,
        String description,
        RiskLevel severity,
        List<String> applicableActions,
        PolicyDecision decision
) {
}
