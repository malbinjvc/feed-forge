package com.feedforge;

import com.feedforge.clients.MockClaudeClient;
import com.feedforge.models.*;
import com.feedforge.services.*;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.reflect.TypeToken;
import io.javalin.Javalin;
import io.javalin.http.Context;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class App {

    private final Javalin app;
    private final PreferenceService preferenceService;
    private final RatingService ratingService;
    private final DatasetService datasetService;
    private final AnalysisService analysisService;
    private final Gson gson;

    public App() {
        this.preferenceService = new PreferenceService();
        this.ratingService = new RatingService();
        this.datasetService = new DatasetService();
        this.analysisService = new AnalysisService(new MockClaudeClient(), preferenceService);
        this.gson = new GsonBuilder().setPrettyPrinting().create();

        this.app = Javalin.create(config -> {
            config.http.defaultContentType = "application/json";
        });

        registerRoutes();
    }

    // Constructor for testing with injected services
    public App(PreferenceService preferenceService, RatingService ratingService,
               DatasetService datasetService, AnalysisService analysisService) {
        this.preferenceService = preferenceService;
        this.ratingService = ratingService;
        this.datasetService = datasetService;
        this.analysisService = analysisService;
        this.gson = new GsonBuilder().setPrettyPrinting().create();

        this.app = Javalin.create(config -> {
            config.http.defaultContentType = "application/json";
        });

        registerRoutes();
    }

    private void registerRoutes() {
        // Health check
        app.get("/health", this::healthCheck);

        // Preference pairs
        app.post("/api/preferences", this::createPreference);
        app.get("/api/preferences", this::listPreferences);
        app.get("/api/preferences/{id}", this::getPreference);
        app.delete("/api/preferences/{id}", this::deletePreference);

        // Ratings
        app.get("/api/ratings", this::getLeaderboard);
        app.get("/api/ratings/{model}", this::getModelRating);

        // Datasets
        app.post("/api/datasets", this::createDataset);
        app.get("/api/datasets", this::listDatasets);
        app.get("/api/datasets/{id}", this::getDataset);
        app.post("/api/datasets/{id}/export", this::exportDataset);

        // Analysis
        app.post("/api/analyze", this::analyzePatterns);

        // Stats
        app.get("/api/stats", this::getStats);
    }

    // --- Health ---

    private void healthCheck(Context ctx) {
        JsonObject response = new JsonObject();
        response.addProperty("status", "healthy");
        response.addProperty("service", "feed-forge");
        response.addProperty("version", "1.0.0");
        ctx.result(gson.toJson(response));
    }

    // --- Preferences ---

    private void createPreference(Context ctx) {
        try {
            PreferencePair pair = gson.fromJson(ctx.body(), PreferencePair.class);
            if (pair.getPrompt() == null || pair.getChosen() == null || pair.getRejected() == null) {
                ctx.status(400);
                ctx.result(errorJson("Missing required fields: prompt, chosen, rejected"));
                return;
            }
            PreferencePair created = preferenceService.create(pair);
            // Update Elo ratings
            ratingService.recordResult(created);
            ctx.status(201);
            ctx.result(gson.toJson(created));
        } catch (Exception e) {
            ctx.status(400);
            ctx.result(errorJson("Invalid request body: " + e.getMessage()));
        }
    }

    private void listPreferences(Context ctx) {
        List<PreferencePair> pairs = preferenceService.listAll();
        ctx.result(gson.toJson(pairs));
    }

    private void getPreference(Context ctx) {
        String id = ctx.pathParam("id");
        Optional<PreferencePair> pair = preferenceService.getById(id);
        if (pair.isPresent()) {
            ctx.result(gson.toJson(pair.get()));
        } else {
            ctx.status(404);
            ctx.result(errorJson("Preference pair not found: " + id));
        }
    }

    private void deletePreference(Context ctx) {
        String id = ctx.pathParam("id");
        if (preferenceService.delete(id)) {
            ctx.status(204);
        } else {
            ctx.status(404);
            ctx.result(errorJson("Preference pair not found: " + id));
        }
    }

    // --- Ratings ---

    private void getLeaderboard(Context ctx) {
        List<EloRating> leaderboard = ratingService.getLeaderboard();
        ctx.result(gson.toJson(leaderboard));
    }

    private void getModelRating(Context ctx) {
        String model = ctx.pathParam("model");
        Optional<EloRating> rating = ratingService.getRating(model);
        if (rating.isPresent()) {
            ctx.result(gson.toJson(rating.get()));
        } else {
            ctx.status(404);
            ctx.result(errorJson("Rating not found for model: " + model));
        }
    }

    // --- Datasets ---

    private void createDataset(Context ctx) {
        try {
            Dataset dataset = gson.fromJson(ctx.body(), Dataset.class);
            if (dataset.getName() == null || dataset.getName().isBlank()) {
                ctx.status(400);
                ctx.result(errorJson("Missing required field: name"));
                return;
            }
            Dataset created = datasetService.create(dataset);
            ctx.status(201);
            ctx.result(gson.toJson(created));
        } catch (Exception e) {
            ctx.status(400);
            ctx.result(errorJson("Invalid request body: " + e.getMessage()));
        }
    }

    private void listDatasets(Context ctx) {
        List<Dataset> datasets = datasetService.listAll();
        ctx.result(gson.toJson(datasets));
    }

    private void getDataset(Context ctx) {
        String id = ctx.pathParam("id");
        Optional<Dataset> dataset = datasetService.getById(id);
        if (dataset.isPresent()) {
            ctx.result(gson.toJson(dataset.get()));
        } else {
            ctx.status(404);
            ctx.result(errorJson("Dataset not found: " + id));
        }
    }

    private void exportDataset(Context ctx) {
        String id = ctx.pathParam("id");
        String exported = datasetService.exportDataset(id);
        if (exported != null) {
            ctx.contentType("application/jsonl");
            ctx.result(exported);
        } else {
            ctx.status(404);
            ctx.result(errorJson("Dataset not found: " + id));
        }
    }

    // --- Analysis ---

    private void analyzePatterns(Context ctx) {
        try {
            JsonObject body = JsonParser.parseString(ctx.body()).getAsJsonObject();
            String analysisType = body.has("type") ? body.get("type").getAsString() : "summary";

            if (!analysisService.isClientAvailable()) {
                ctx.status(503);
                ctx.result(errorJson("Analysis service unavailable"));
                return;
            }

            String result = analysisService.analyze(analysisType);
            ctx.result(result);
        } catch (Exception e) {
            ctx.status(400);
            ctx.result(errorJson("Invalid request body: " + e.getMessage()));
        }
    }

    // --- Stats ---

    private void getStats(Context ctx) {
        StatsData stats = new StatsData();
        stats.setTotalPreferencePairs(preferenceService.count());
        stats.setTotalDatasets(datasetService.count());
        stats.setTotalModelsRated(ratingService.modelCount());
        stats.setTotalExports(datasetService.getExportCount());

        EloRating top = ratingService.getTopModel();
        if (top != null) {
            stats.setTopModel(top.getModelName());
            stats.setTopModelRating(top.getRating());
        }

        ctx.result(gson.toJson(stats));
    }

    // --- Helpers ---

    private String errorJson(String message) {
        JsonObject error = new JsonObject();
        error.addProperty("error", message);
        return gson.toJson(error);
    }

    public Javalin getApp() {
        return app;
    }

    public void start(int port) {
        app.start(port);
    }

    public void stop() {
        app.stop();
    }

    public static void main(String[] args) {
        App application = new App();
        int port = 8080;
        String envPort = System.getenv("PORT");
        if (envPort != null) {
            try {
                port = Integer.parseInt(envPort);
            } catch (NumberFormatException ignored) {
            }
        }
        application.start(port);
        System.out.println("FeedForge started on port " + port);
    }
}
