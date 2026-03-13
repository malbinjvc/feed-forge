package com.feedforge.models;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Dataset {
    private String id;
    private String name;
    private String description;
    private List<PreferencePair> pairs;
    private String exportFormat;
    private String createdAt;
    private String updatedAt;

    public Dataset() {
        this.id = UUID.randomUUID().toString();
        this.pairs = new ArrayList<>();
        this.exportFormat = "jsonl";
        this.createdAt = Instant.now().toString();
        this.updatedAt = this.createdAt;
    }

    public Dataset(String name, String description) {
        this();
        this.name = name;
        this.description = description;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public List<PreferencePair> getPairs() { return pairs; }
    public void setPairs(List<PreferencePair> pairs) { this.pairs = pairs; }

    public String getExportFormat() { return exportFormat; }
    public void setExportFormat(String exportFormat) { this.exportFormat = exportFormat; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }

    public String getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(String updatedAt) { this.updatedAt = updatedAt; }

    public void addPair(PreferencePair pair) {
        this.pairs.add(pair);
        this.updatedAt = Instant.now().toString();
    }

    public int size() {
        return this.pairs.size();
    }
}
