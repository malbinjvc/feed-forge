package com.feedforge.models;

public class StatsData {
    private int totalPreferencePairs;
    private int totalDatasets;
    private int totalModelsRated;
    private int totalExports;
    private String topModel;
    private double topModelRating;

    public StatsData() {}

    public int getTotalPreferencePairs() { return totalPreferencePairs; }
    public void setTotalPreferencePairs(int totalPreferencePairs) { this.totalPreferencePairs = totalPreferencePairs; }

    public int getTotalDatasets() { return totalDatasets; }
    public void setTotalDatasets(int totalDatasets) { this.totalDatasets = totalDatasets; }

    public int getTotalModelsRated() { return totalModelsRated; }
    public void setTotalModelsRated(int totalModelsRated) { this.totalModelsRated = totalModelsRated; }

    public int getTotalExports() { return totalExports; }
    public void setTotalExports(int totalExports) { this.totalExports = totalExports; }

    public String getTopModel() { return topModel; }
    public void setTopModel(String topModel) { this.topModel = topModel; }

    public double getTopModelRating() { return topModelRating; }
    public void setTopModelRating(double topModelRating) { this.topModelRating = topModelRating; }
}
