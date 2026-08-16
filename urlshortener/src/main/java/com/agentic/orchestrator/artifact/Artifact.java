package com.agentic.orchestrator.artifact;

import com.agentic.orchestrator.agent.AgentType;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public class Artifact {
    private String artifactId;
    private ArtifactType artifactType;
    private AgentType createdByAgent;
    private int workflowRevision;
    private Instant createdAt;
    private String content;
    private Map<String, Object> metadata = new LinkedHashMap<>();

    public Artifact() {
    }

    public Artifact(String artifactId, ArtifactType artifactType, AgentType createdByAgent, int workflowRevision,
                    Instant createdAt, String content, Map<String, Object> metadata) {
        this.artifactId = artifactId;
        this.artifactType = artifactType;
        this.createdByAgent = createdByAgent;
        this.workflowRevision = workflowRevision;
        this.createdAt = createdAt;
        this.content = content;
        this.metadata = metadata == null ? new LinkedHashMap<>() : new LinkedHashMap<>(metadata);
    }

    public String getArtifactId() { return artifactId; }
    public void setArtifactId(String artifactId) { this.artifactId = artifactId; }
    public ArtifactType getArtifactType() { return artifactType; }
    public void setArtifactType(ArtifactType artifactType) { this.artifactType = artifactType; }
    public AgentType getCreatedByAgent() { return createdByAgent; }
    public void setCreatedByAgent(AgentType createdByAgent) { this.createdByAgent = createdByAgent; }
    public int getWorkflowRevision() { return workflowRevision; }
    public void setWorkflowRevision(int workflowRevision) { this.workflowRevision = workflowRevision; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public Map<String, Object> getMetadata() { return metadata; }
    public void setMetadata(Map<String, Object> metadata) { this.metadata = metadata; }
}
