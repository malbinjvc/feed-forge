package com.feedforge.clients;

import java.util.Map;

public interface ClaudeClient {

    /**
     * Analyze feedback patterns given a collection of preference data.
     *
     * @param prompt The analysis prompt
     * @param context Additional context for the analysis
     * @return Analysis result as a string
     */
    String analyze(String prompt, Map<String, Object> context);

    /**
     * Check if the client is available.
     */
    boolean isAvailable();
}
