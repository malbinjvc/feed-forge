package com.feedforge;

import com.feedforge.clients.MockClaudeClient;
import com.feedforge.models.*;
import com.feedforge.services.*;
import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import io.javalin.Javalin;
import io.javalin.testtools.JavalinTest;
import okhttp3.*;
import org.junit.jupiter.api.*;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class AppTest {

    private static final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    // --- Helper Methods ---

    private String preferencePairJson(String prompt, String chosenModel, String chosenText,
                                       String rejectedModel, String rejectedText) {
        JsonObject pair = new JsonObject();
        pair.addProperty("prompt", prompt);

        JsonObject chosen = new JsonObject();
        chosen.addProperty("modelName", chosenModel);
        chosen.addProperty("responseText", chosenText);
        pair.add("chosen", chosen);

        JsonObject rejected = new JsonObject();
        rejected.addProperty("modelName", rejectedModel);
        rejected.addProperty("responseText", rejectedText);
        pair.add("rejected", rejected);

        return gson.toJson(pair);
    }

    private String datasetJson(String name, String description) {
        JsonObject ds = new JsonObject();
        ds.addProperty("name", name);
        ds.addProperty("description", description);
        return gson.toJson(ds);
    }

    private App createApp() {
        return new App();
    }

    // --- Tests ---

    @Test
    void testHealthCheck() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            Response response = client.get("/health");
            assertEquals(200, response.code());
            String body = response.body().string();
            JsonObject json = JsonParser.parseString(body).getAsJsonObject();
            assertEquals("healthy", json.get("status").getAsString());
            assertEquals("feed-forge", json.get("service").getAsString());
        });
    }

    @Test
    void testCreatePreferencePair() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            String json = preferencePairJson("What is AI?",
                    "model-a", "AI is artificial intelligence.",
                    "model-b", "AI means robots.");

            Response response = client.post("/api/preferences", json);
            assertEquals(201, response.code());

            JsonObject result = JsonParser.parseString(response.body().string()).getAsJsonObject();
            assertNotNull(result.get("id").getAsString());
            assertEquals("What is AI?", result.get("prompt").getAsString());
        });
    }

    @Test
    void testCreatePreferencePairMissingFields() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            String json = "{\"prompt\": \"hello\"}";
            Response response = client.post("/api/preferences", json);
            assertEquals(400, response.code());
        });
    }

    @Test
    void testListPreferencePairs() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            // Create two pairs
            client.post("/api/preferences", preferencePairJson("Q1",
                    "model-a", "A1", "model-b", "B1"));
            client.post("/api/preferences", preferencePairJson("Q2",
                    "model-c", "A2", "model-d", "B2"));

            Response response = client.get("/api/preferences");
            assertEquals(200, response.code());

            Type listType = new TypeToken<List<JsonObject>>(){}.getType();
            List<JsonObject> pairs = gson.fromJson(response.body().string(), listType);
            assertEquals(2, pairs.size());
        });
    }

    @Test
    void testGetPreferencePairById() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            Response createResp = client.post("/api/preferences",
                    preferencePairJson("Test prompt", "model-a", "Response A",
                            "model-b", "Response B"));
            JsonObject created = JsonParser.parseString(createResp.body().string()).getAsJsonObject();
            String id = created.get("id").getAsString();

            Response getResp = client.get("/api/preferences/" + id);
            assertEquals(200, getResp.code());
            JsonObject fetched = JsonParser.parseString(getResp.body().string()).getAsJsonObject();
            assertEquals(id, fetched.get("id").getAsString());
        });
    }

    @Test
    void testGetPreferencePairNotFound() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            Response response = client.get("/api/preferences/nonexistent-id");
            assertEquals(404, response.code());
        });
    }

    @Test
    void testDeletePreferencePair() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            Response createResp = client.post("/api/preferences",
                    preferencePairJson("Delete me", "model-a", "A",
                            "model-b", "B"));
            JsonObject created = JsonParser.parseString(createResp.body().string()).getAsJsonObject();
            String id = created.get("id").getAsString();

            Response deleteResp = client.delete("/api/preferences/" + id);
            assertEquals(204, deleteResp.code());

            // Verify it's gone
            Response getResp = client.get("/api/preferences/" + id);
            assertEquals(404, getResp.code());
        });
    }

    @Test
    void testDeletePreferencePairNotFound() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            Response response = client.delete("/api/preferences/nonexistent-id");
            assertEquals(404, response.code());
        });
    }

    @Test
    void testEloRatingsLeaderboard() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            // Submit preferences to generate ratings
            client.post("/api/preferences", preferencePairJson("Q1",
                    "model-a", "Good answer", "model-b", "Bad answer"));
            client.post("/api/preferences", preferencePairJson("Q2",
                    "model-a", "Another good one", "model-c", "Mediocre"));

            Response response = client.get("/api/ratings");
            assertEquals(200, response.code());

            Type listType = new TypeToken<List<JsonObject>>(){}.getType();
            List<JsonObject> leaderboard = gson.fromJson(response.body().string(), listType);
            assertFalse(leaderboard.isEmpty());
            // model-a should be first (highest rating)
            assertEquals("model-a", leaderboard.get(0).get("modelName").getAsString());
        });
    }

    @Test
    void testGetModelRating() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            client.post("/api/preferences", preferencePairJson("Q",
                    "test-model", "Answer", "other-model", "Other"));

            Response response = client.get("/api/ratings/test-model");
            assertEquals(200, response.code());

            JsonObject rating = JsonParser.parseString(response.body().string()).getAsJsonObject();
            assertEquals("test-model", rating.get("modelName").getAsString());
            assertTrue(rating.get("rating").getAsDouble() > 1500.0);
        });
    }

    @Test
    void testGetModelRatingNotFound() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            Response response = client.get("/api/ratings/unknown-model");
            assertEquals(404, response.code());
        });
    }

    @Test
    void testCreateDataset() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            String json = datasetJson("RLHF Training Set", "Preference pairs for fine-tuning");
            Response response = client.post("/api/datasets", json);
            assertEquals(201, response.code());

            JsonObject result = JsonParser.parseString(response.body().string()).getAsJsonObject();
            assertNotNull(result.get("id").getAsString());
            assertEquals("RLHF Training Set", result.get("name").getAsString());
        });
    }

    @Test
    void testCreateDatasetMissingName() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            String json = "{\"description\": \"no name\"}";
            Response response = client.post("/api/datasets", json);
            assertEquals(400, response.code());
        });
    }

    @Test
    void testListDatasets() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            client.post("/api/datasets", datasetJson("DS1", "First"));
            client.post("/api/datasets", datasetJson("DS2", "Second"));

            Response response = client.get("/api/datasets");
            assertEquals(200, response.code());

            Type listType = new TypeToken<List<JsonObject>>(){}.getType();
            List<JsonObject> datasets = gson.fromJson(response.body().string(), listType);
            assertEquals(2, datasets.size());
        });
    }

    @Test
    void testGetDatasetNotFound() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            Response response = client.get("/api/datasets/nonexistent");
            assertEquals(404, response.code());
        });
    }

    @Test
    void testExportDataset() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            // Create a dataset
            Response dsResp = client.post("/api/datasets", datasetJson("Export Test", "For export"));
            JsonObject dsResult = JsonParser.parseString(dsResp.body().string()).getAsJsonObject();
            String dsId = dsResult.get("id").getAsString();

            // Create a preference pair
            Response pairResp = client.post("/api/preferences", preferencePairJson("Export Q",
                    "model-x", "Good answer", "model-y", "Bad answer"));
            assertEquals(201, pairResp.code());

            // Export (even if dataset has no pairs added via API, it returns empty JSONL)
            Response exportResp = client.post("/api/datasets/" + dsId + "/export");
            assertEquals(200, exportResp.code());
        });
    }

    @Test
    void testExportDatasetNotFound() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            Response response = client.post("/api/datasets/nonexistent/export");
            assertEquals(404, response.code());
        });
    }

    @Test
    void testAnalyzePatterns() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            // Add some preferences first
            client.post("/api/preferences", preferencePairJson("Q1",
                    "model-a", "A1", "model-b", "B1"));

            String analysisRequest = "{\"type\": \"agreement\"}";
            Response response = client.post("/api/analyze", analysisRequest);
            assertEquals(200, response.code());

            String body = response.body().string();
            JsonObject result = JsonParser.parseString(body).getAsJsonObject();
            assertNotNull(result.get("analysis").getAsString());
            assertTrue(result.has("agreementRate"));
        });
    }

    @Test
    void testAnalyzePatternsControversial() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            String analysisRequest = "{\"type\": \"controversial\"}";
            Response response = client.post("/api/analyze", analysisRequest);
            assertEquals(200, response.code());

            String body = response.body().string();
            JsonObject result = JsonParser.parseString(body).getAsJsonObject();
            assertTrue(result.get("analysis").getAsString().contains("Controversial"));
        });
    }

    @Test
    void testGlobalStats() {
        JavalinTest.test(createApp().getApp(), (server, client) -> {
            // Create some data
            client.post("/api/preferences", preferencePairJson("Q1",
                    "model-a", "A", "model-b", "B"));
            client.post("/api/datasets", datasetJson("Stats DS", "Test"));

            Response response = client.get("/api/stats");
            assertEquals(200, response.code());

            JsonObject stats = JsonParser.parseString(response.body().string()).getAsJsonObject();
            assertEquals(1, stats.get("totalPreferencePairs").getAsInt());
            assertEquals(1, stats.get("totalDatasets").getAsInt());
            assertEquals(2, stats.get("totalModelsRated").getAsInt());
        });
    }

    @Test
    void testEloRatingCalculation() {
        // Direct unit test for RatingService
        RatingService ratingService = new RatingService();
        PreferenceService prefService = new PreferenceService();

        ModelResponse winner = new ModelResponse("alpha", "Great response", "Question");
        ModelResponse loser = new ModelResponse("beta", "Poor response", "Question");
        PreferencePair pair = new PreferencePair("Question", winner, loser);

        ratingService.recordResult(pair);

        EloRating alphaRating = ratingService.getRating("alpha").orElseThrow();
        EloRating betaRating = ratingService.getRating("beta").orElseThrow();

        // Winner should gain rating, loser should lose
        assertTrue(alphaRating.getRating() > 1500.0, "Winner should have rating above 1500");
        assertTrue(betaRating.getRating() < 1500.0, "Loser should have rating below 1500");
        assertEquals(1, alphaRating.getWins());
        assertEquals(0, alphaRating.getLosses());
        assertEquals(0, betaRating.getWins());
        assertEquals(1, betaRating.getLosses());

        // With K=32 and equal starting ratings, gain/loss should be 16
        assertEquals(1516.0, alphaRating.getRating(), 0.1);
        assertEquals(1484.0, betaRating.getRating(), 0.1);
    }

    @Test
    void testMockClaudeClientDeterministic() {
        MockClaudeClient client = new MockClaudeClient();
        assertTrue(client.isAvailable());

        // Test agreement analysis
        Map<String, Object> context = Map.of("pairCount", 5);
        String result = client.analyze("Check agreement rate", context);
        assertTrue(result.contains("agreementRate"));
        assertTrue(result.contains("0.72")); // < 10 pairs -> 0.72

        // Test with more pairs
        Map<String, Object> bigContext = Map.of("pairCount", 15);
        String bigResult = client.analyze("Check agreement rate", bigContext);
        assertTrue(bigResult.contains("0.85")); // > 10 pairs -> 0.85

        // Test bias analysis
        String biasResult = client.analyze("Detect bias patterns", context);
        assertTrue(biasResult.contains("biasDetected"));

        // Test empty prompt
        String emptyResult = client.analyze("", context);
        assertTrue(emptyResult.contains("No input provided"));
    }

    @Test
    void testPreferenceServiceBatchImport() {
        PreferenceService service = new PreferenceService();

        ModelResponse r1 = new ModelResponse("m1", "R1", "P1");
        ModelResponse r2 = new ModelResponse("m2", "R2", "P1");
        ModelResponse r3 = new ModelResponse("m3", "R3", "P2");
        ModelResponse r4 = new ModelResponse("m4", "R4", "P2");

        List<PreferencePair> batch = List.of(
                new PreferencePair("P1", r1, r2),
                new PreferencePair("P2", r3, r4)
        );

        int imported = service.batchImport(batch);
        assertEquals(2, imported);
        assertEquals(2, service.count());
    }

    @Test
    void testDatasetServiceExportJsonl() {
        DatasetService service = new DatasetService();
        Dataset ds = new Dataset("Test", "Test dataset");
        service.create(ds);

        ModelResponse chosen = new ModelResponse("good-model", "Great answer", "Q1");
        ModelResponse rejected = new ModelResponse("bad-model", "Poor answer", "Q1");
        PreferencePair pair = new PreferencePair("Q1", chosen, rejected);
        pair.setAnnotator("tester");

        service.addPairToDataset(ds.getId(), pair);

        String exported = service.exportDataset(ds.getId());
        assertNotNull(exported);
        assertFalse(exported.isEmpty());

        // JSONL: each line is valid JSON
        String[] lines = exported.strip().split("\n");
        assertEquals(1, lines.length);

        JsonObject line = JsonParser.parseString(lines[0]).getAsJsonObject();
        assertEquals("Q1", line.get("prompt").getAsString());
        assertEquals("good-model", line.getAsJsonObject("chosen").get("model").getAsString());
        assertEquals("bad-model", line.getAsJsonObject("rejected").get("model").getAsString());
        assertEquals("tester", line.get("annotator").getAsString());

        assertEquals(1, service.getExportCount());
    }
}
