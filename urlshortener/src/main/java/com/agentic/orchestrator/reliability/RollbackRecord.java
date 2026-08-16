package com.agentic.orchestrator.reliability;

import java.time.Instant;
import java.util.List;

public record RollbackRecord(
        String rollbackId,
        String workflowId,
        String taskId,
        String reason,
        String checkpoint,
        Instant performedAt,
        String status,
        List<String> affectedArtifacts
) {
}
