package com.feedforge.models;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

public class ModelResponse {
    private String id;
    private String modelName;
    private String responseText;
    private String prompt;
    private Map<String, String> metadata;
    private String createdAt;

    public ModelResponse() {
        this.id = UUID.randomUUID().toString();
        this.createdAt = Instant.now().toString();
    }

    public ModelResponse(String modelName, String responseText, String prompt) {
        this();
        this.modelName = modelName;
        this.responseText = responseText;
        this.prompt = prompt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public String getResponseText() { return responseText; }
    public void setResponseText(String responseText) { this.responseText = responseText; }

    public String getPrompt() { return prompt; }
    public void setPrompt(String prompt) { this.prompt = prompt; }

    public Map<String, String> getMetadata() { return metadata; }
    public void setMetadata(Map<String, String> metadata) { this.metadata = metadata; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
