package com.feedforge.models;

import java.time.Instant;
import java.util.UUID;

public class PreferencePair {
    private String id;
    private String prompt;
    private ModelResponse chosen;
    private ModelResponse rejected;
    private String annotator;
    private String notes;
    private String createdAt;

    public PreferencePair() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = Instant.now().toString();
    }

    public PreferencePair(String prompt, ModelResponse chosen, ModelResponse rejected) {
        this();
        this.prompt = prompt;
        this.chosen = chosen;
        this.rejected = rejected;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }

    public ModelResponse getChosen() { return chosen; }
    public void setChosen(ModelResponse chosen) { this.chosen = chosen; }

    public ModelResponse getRejected() { return rejected; }
    public void setRejected(ModelResponse rejected) { this.rejected = rejected; }

    public String getAnnotator() { return annotator; }
    public void setAnnotator(String annotator) { this.annotator = annotator; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
