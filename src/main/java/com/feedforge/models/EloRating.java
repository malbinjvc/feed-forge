package com.feedforge.models;

public class EloRating {
    private String modelName;
    private double rating;
    private int matchCount;
    private int wins;
    private int losses;

    public EloRating() {
        this.rating = 1500.0;
        this.matchCount = 0;
        this.wins = 0;
        this.losses = 0;
    }

    public EloRating(String modelName) {
        this();
        this.modelName = modelName;
    }

    public String getModelName() { return modelName; }
    public void setModelName(String modelName) { this.modelName = modelName; }

    public double getRating() { return rating; }
    public void setRating(double rating) { this.rating = rating; }

    public int getMatchCount() { return matchCount; }
    public void setMatchCount(int matchCount) { this.matchCount = matchCount; }

    public int getWins() { return wins; }
    public void setWins(int wins) { this.wins = wins; }

    public int getLosses() { return losses; }
    public void setLosses(int losses) { this.losses = losses; }

    public void incrementWins() { this.wins++; this.matchCount++; }
    public void incrementLosses() { this.losses++; this.matchCount++; }
}
