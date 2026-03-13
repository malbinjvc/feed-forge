package com.feedforge.services;

import com.feedforge.clients.ClaudeClient;
import com.feedforge.models.PreferencePair;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Analyze feedback patterns using the Claude client (mock or real).
 */
public class AnalysisService {
    private final ClaudeClient claudeClient;
    private final PreferenceService preferenceService;

    public AnalysisService(ClaudeClient claudeClient, PreferenceService preferenceService) {
        this.claudeClient = claudeClient;
        this.preferenceService = preferenceService;
    }

    /**
     * Analyze feedback patterns based on the given analysis type.
     *
     * @param analysisType The type of analysis (e.g., "agreement", "controversial", "quality", "bias", "summary")
     * @return Analysis result as a JSON string from the Claude client
     */
    public String analyze(String analysisType) {
        List<PreferencePair> pairs = preferenceService.listAll();

        Map<String, Object> context = new HashMap<>();
        context.put("pairCount", pairs.size());
        context.put("analysisType", analysisType);

        // Build a descriptive prompt based on analysis type
        String prompt = buildPrompt(analysisType, pairs.size());

        return claudeClient.analyze(prompt, context);
    }

    private String buildPrompt(String analysisType, int pairCount) {
        if (analysisType == null || analysisType.isBlank()) {
            return "Provide a general analysis of the feedback data with " + pairCount + " pairs.";
        }

        return switch (analysisType.toLowerCase()) {
            case "agreement" -> "Analyze the agreement rate among annotators for " + pairCount + " preference pairs.";
            case "controversial" -> "Identify controversial and disagreement pairs from " + pairCount + " preference pairs.";
            case "quality", "ranking" -> "Perform quality ranking analysis on " + pairCount + " preference pairs.";
            case "bias", "pattern" -> "Detect bias patterns in " + pairCount + " preference annotations.";
            case "summary", "overview" -> "Provide a summary overview of " + pairCount + " preference pairs.";
            default -> "Analyze feedback data: " + analysisType + " with " + pairCount + " pairs.";
        };
    }

    public boolean isClientAvailable() {
        return claudeClient.isAvailable();
    }
}
