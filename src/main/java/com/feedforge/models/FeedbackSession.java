package com.feedforge.models;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class FeedbackSession {
    private String id;
    private String annotator;
    private List<PreferencePair> pairs;
    private String status;
    private String createdAt;
    private String completedAt;

    public FeedbackSession() {
        this.id = UUID.randomUUID().toString();
        this.pairs = new ArrayList<>();
        this.status = "active";
        this.createdAt = Instant.now().toString();
    }

    public FeedbackSession(String annotator) {
        this();
        this.annotator = annotator;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getAnnotator() { return annotator; }
    public void setAnnotator(String annotator) { this.annotator = annotator; }

    public List<PreferencePair> getPairs() { return pairs; }
    public void setPairs(List<PreferencePair> pairs) { this.pairs = pairs; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getCompletedAt() { return completedAt; }
    public void setCompletedAt(String completedAt) { this.completedAt = completedAt; }

    public void addPair(PreferencePair pair) {
        this.pairs.add(pair);
    }

    public void complete() {
        this.status = "completed";
        this.completedAt = Instant.now().toString();
    }
}
