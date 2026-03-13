package com.feedforge.services;

import com.feedforge.models.EloRating;
import com.feedforge.models.PreferencePair;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class RatingService {
    private static final double K_FACTOR = 32.0;
    private final Map<String, EloRating> ratings = new ConcurrentHashMap<>();

    /**
     * Record a preference pair result and update Elo ratings.
     * The chosen model wins, the rejected model loses.
     */
    public void recordResult(PreferencePair pair) {
        String winnerModel = pair.getChosen().getModelName();
        String loserModel = pair.getRejected().getModelName();

        EloRating winner = ratings.computeIfAbsent(winnerModel, EloRating::new);
        EloRating loser = ratings.computeIfAbsent(loserModel, EloRating::new);

        double expectedWinner = expectedScore(winner.getRating(), loser.getRating());
        double expectedLoser = expectedScore(loser.getRating(), winner.getRating());

        winner.setRating(winner.getRating() + K_FACTOR * (1.0 - expectedWinner));
        loser.setRating(loser.getRating() + K_FACTOR * (0.0 - expectedLoser));

        winner.incrementWins();
        loser.incrementLosses();
    }

    /**
     * Calculate expected score using Elo formula.
     */
    private double expectedScore(double ratingA, double ratingB) {
        return 1.0 / (1.0 + Math.pow(10.0, (ratingB - ratingA) / 400.0));
    }

    /**
     * Get the leaderboard sorted by rating descending.
     */
    public List<EloRating> getLeaderboard() {
        return ratings.values().stream()
                .sorted(Comparator.comparingDouble(EloRating::getRating).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Get rating for a specific model.
     */
    public Optional<EloRating> getRating(String modelName) {
        return Optional.ofNullable(ratings.get(modelName));
    }

    /**
     * Get head-to-head stats between two models.
     */
    public Map<String, Object> getHeadToHead(String model1, String model2) {
        Map<String, Object> result = new HashMap<>();
        EloRating r1 = ratings.get(model1);
        EloRating r2 = ratings.get(model2);

        result.put("model1", model1);
        result.put("model2", model2);
        result.put("model1Rating", r1 != null ? r1.getRating() : 1500.0);
        result.put("model2Rating", r2 != null ? r2.getRating() : 1500.0);

        double rating1 = r1 != null ? r1.getRating() : 1500.0;
        double rating2 = r2 != null ? r2.getRating() : 1500.0;
        result.put("model1ExpectedWinRate", expectedScore(rating1, rating2));
        result.put("model2ExpectedWinRate", expectedScore(rating2, rating1));

        return result;
    }

    public int modelCount() {
        return ratings.size();
    }

    /**
     * Get the top-rated model, or null if none.
     */
    public EloRating getTopModel() {
        return ratings.values().stream()
                .max(Comparator.comparingDouble(EloRating::getRating))
                .orElse(null);
    }

    public void clear() {
        ratings.clear();
    }
}
