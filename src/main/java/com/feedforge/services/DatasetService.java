package com.feedforge.services;

import com.feedforge.models.Dataset;
import com.feedforge.models.PreferencePair;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public class DatasetService {
    private final Map<String, Dataset> datasets = new ConcurrentHashMap<>();
    private final AtomicInteger exportCount = new AtomicInteger(0);
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public Dataset create(Dataset dataset) {
        datasets.put(dataset.getId(), dataset);
        return dataset;
    }

    public List<Dataset> listAll() {
        return new ArrayList<>(datasets.values());
    }

    public Optional<Dataset> getById(String id) {
        return Optional.ofNullable(datasets.get(id));
    }

    public boolean addPairToDataset(String datasetId, PreferencePair pair) {
        Dataset dataset = datasets.get(datasetId);
        if (dataset == null) {
            return false;
        }
        dataset.addPair(pair);
        return true;
    }

    /**
     * Export dataset in JSONL format.
     * Each line is a JSON object with prompt, chosen, and rejected fields.
     */
    public String exportDataset(String datasetId) {
        Dataset dataset = datasets.get(datasetId);
        if (dataset == null) {
            return null;
        }

        exportCount.incrementAndGet();
        StringBuilder sb = new StringBuilder();
        Gson lineGson = new Gson();

        for (PreferencePair pair : dataset.getPairs()) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("prompt", pair.getPrompt());

            Map<String, String> chosen = new LinkedHashMap<>();
            chosen.put("model", pair.getChosen().getModelName());
            chosen.put("response", pair.getChosen().getResponseText());
            entry.put("chosen", chosen);

            Map<String, String> rejected = new LinkedHashMap<>();
            rejected.put("model", pair.getRejected().getModelName());
            rejected.put("response", pair.getRejected().getResponseText());
            entry.put("rejected", rejected);

            if (pair.getAnnotator() != null) {
                entry.put("annotator", pair.getAnnotator());
            }

            sb.append(lineGson.toJson(entry)).append("\n");
        }

        return sb.toString();
    }

    public int count() {
        return datasets.size();
    }

    public int getExportCount() {
        return exportCount.get();
    }

    public void clear() {
        datasets.clear();
        exportCount.set(0);
    }
}
