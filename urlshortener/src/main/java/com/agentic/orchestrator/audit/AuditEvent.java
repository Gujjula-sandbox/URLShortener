package com.agentic.orchestrator.audit;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

public class AuditEvent {
    private String eventId;
    private String workflowId;
    private int workflowRevision;
    private String taskId;
    private String actorType;
    private String actor;
    private String eventType;
    private Instant timestamp;
    private Map<String, Object> details = new LinkedHashMap<>();

    public AuditEvent() {
    }

    public AuditEvent(String eventId, String workflowId, int workflowRevision, String taskId, String actorType,
                      String actor, String eventType, Instant timestamp, Map<String, Object> details) {
        this.eventId = eventId;
        this.workflowId = workflowId;
        this.workflowRevision = workflowRevision;
        this.taskId = taskId;
        this.actorType = actorType;
        this.actor = actor;
        this.eventType = eventType;
        this.timestamp = timestamp;
        this.details = details == null ? new LinkedHashMap<>() : new LinkedHashMap<>(details);
    }

    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getWorkflowId() { return workflowId; }
    public void setWorkflowId(String workflowId) { this.workflowId = workflowId; }
    public int getWorkflowRevision() { return workflowRevision; }
    public void setWorkflowRevision(int workflowRevision) { this.workflowRevision = workflowRevision; }
    public String getTaskId() { return taskId; }
    public void setTaskId(String taskId) { this.taskId = taskId; }
    public String getActorType() { return actorType; }
    public void setActorType(String actorType) { this.actorType = actorType; }
    public String getActor() { return actor; }
    public void setActor(String actor) { this.actor = actor; }
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    public Instant getTimestamp() { return timestamp; }
    public void setTimestamp(Instant timestamp) { this.timestamp = timestamp; }
    public Map<String, Object> getDetails() { return details; }
    public void setDetails(Map<String, Object> details) { this.details = details; }
}
