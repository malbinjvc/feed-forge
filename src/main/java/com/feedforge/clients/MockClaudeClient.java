package com.feedforge.clients;

import java.util.Map;

/**
 * Mock Claude client that returns deterministic analysis responses
 * based on input keywords. No real API calls are made.
 */
public class MockClaudeClient implements ClaudeClient {

    @Override
    public String analyze(String prompt, Map<String, Object> context) {
        if (prompt == null || prompt.isBlank()) {
            return "{\"analysis\": \"No input provided for analysis.\", \"confidence\": 0.0}";
        }

        String lower = prompt.toLowerCase();
        int pairCount = 0;
        if (context != null && context.containsKey("pairCount")) {
            Object val = context.get("pairCount");
            if (val instanceof Number) {
                pairCount = ((Number) val).intValue();
            }
        }

        if (lower.contains("controversial") || lower.contains("disagreement")) {
            return String.format(
                "{\"analysis\": \"Controversial pair detection complete.\", " +
                "\"controversialCount\": %d, " +
                "\"confidence\": 0.85, " +
                "\"insight\": \"Found pairs where model quality differences are minimal, leading to annotator disagreement.\"}",
                Math.max(1, pairCount / 5)
            );
        }

        if (lower.contains("agreement")) {
            double rate = pairCount > 10 ? 0.85 : 0.72;
            return String.format(
                "{\"analysis\": \"Agreement rate analysis complete.\", " +
                "\"agreementRate\": %.2f, " +
                "\"confidence\": 0.90, " +
                "\"totalPairsAnalyzed\": %d, " +
                "\"insight\": \"Annotators show %s agreement on preference selections.\"}",
                rate, pairCount, rate > 0.8 ? "high" : "moderate"
            );
        }

        if (lower.contains("quality") || lower.contains("ranking")) {
            return "{\"analysis\": \"Quality ranking analysis complete.\", " +
                   "\"confidence\": 0.88, " +
                   "\"insight\": \"Models show distinct quality tiers. Top-tier models consistently produce more helpful and accurate responses.\"}";
        }

        if (lower.contains("bias") || lower.contains("pattern")) {
            return "{\"analysis\": \"Bias pattern analysis complete.\", " +
                   "\"confidence\": 0.82, " +
                   "\"biasDetected\": false, " +
                   "\"insight\": \"No significant positional or length bias detected in preference annotations.\"}";
        }

        if (lower.contains("summary") || lower.contains("overview")) {
            return String.format(
                "{\"analysis\": \"Feedback summary generated.\", " +
                "\"confidence\": 0.92, " +
                "\"totalPairsAnalyzed\": %d, " +
                "\"insight\": \"Overall feedback quality is good. Preference pairs show consistent annotator behavior.\"}",
                pairCount
            );
        }

        return String.format(
            "{\"analysis\": \"General feedback analysis complete.\", " +
            "\"confidence\": 0.75, " +
            "\"totalPairsAnalyzed\": %d, " +
            "\"insight\": \"Analysis performed on available preference data. Consider adding more specific analysis keywords.\"}",
            pairCount
        );
    }

    @Override
    public boolean isAvailable() {
        return true;
    }
}
