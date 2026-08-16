package com.agentic.orchestrator.reliability;

import java.util.List;

public record RetryPolicy(
        int maxAttempts,
        List<String> retryableFailureTypes,
        String backoffStrategy,
        String fallbackAction
) {
    public static RetryPolicy defaults(int maxAttempts) {
        return new RetryPolicy(maxAttempts, List.of("TRANSIENT_AGENT_FAILURE", "TEMPORARY_FILE_ACCESS"),
                "none-for-prototype", "request human intervention");
    }
}
