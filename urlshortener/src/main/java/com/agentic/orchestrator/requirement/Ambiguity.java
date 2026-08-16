package com.agentic.orchestrator.requirement;

import java.util.ArrayList;
import java.util.List;

public class Ambiguity {
    private String id;
    private String description;
    private String whyItMatters;
    private List<String> possibleInterpretations = new ArrayList<>();
    private boolean blocking;

    public Ambiguity() {
    }

    public Ambiguity(String id, String description, String whyItMatters, List<String> possibleInterpretations,
                     boolean blocking) {
        this.id = id;
        this.description = description;
        this.whyItMatters = whyItMatters;
        this.possibleInterpretations = possibleInterpretations == null ? new ArrayList<>() : new ArrayList<>(possibleInterpretations);
        this.blocking = blocking;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getWhyItMatters() { return whyItMatters; }
    public void setWhyItMatters(String whyItMatters) { this.whyItMatters = whyItMatters; }
    public List<String> getPossibleInterpretations() { return possibleInterpretations; }
    public void setPossibleInterpretations(List<String> possibleInterpretations) { this.possibleInterpretations = possibleInterpretations; }
    public boolean isBlocking() { return blocking; }
    public void setBlocking(boolean blocking) { this.blocking = blocking; }
}
