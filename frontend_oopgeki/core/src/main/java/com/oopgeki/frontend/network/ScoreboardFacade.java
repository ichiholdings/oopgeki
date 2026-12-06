
package com.oopgeki.frontend.network;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Net;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ScoreboardFacade {

    private static final String BASE_URL = resolveBaseUrl();
    private static final int TIMEOUT_MS = 5000;

    private final Json json;

    public ScoreboardFacade() {
        json = new Json();
        json.setOutputType(JsonWriter.OutputType.json);
        json.setUsePrototypes(false);
        json.setIgnoreUnknownFields(true);
    }

    // ====================================================
    // Configuration
    // ====================================================

    private static String resolveBaseUrl() {
        String prop = System.getProperty("oopgeki.apiUrl");

        if (prop != null && !prop.isBlank()) {
            return trimTrailingSlash(prop.trim());
        }

        String env = System.getenv("OOPGEKI_API_URL");

        if (env != null && !env.isBlank()) {
            return trimTrailingSlash(env.trim());
        }

        return "http://localhost:8080";
    }

    private static String trimTrailingSlash(String url) {
        while (url.endsWith("/")) {
            url = url.substring(0, url.length() - 1);
        }
        return url;
    }

    // ====================================================
    // Request DTO
    // ====================================================

    private static class ScoreSubmission {

        private String playerName;
        private String levelName;
        private int point;

        private ScoreSubmission() {}

        private ScoreSubmission(String playerName, String levelName, int point) {
            this.playerName = playerName;
            this.levelName = levelName;
            this.point = point;
        }
    }

    // ====================================================
    // Public Facade Methods
    // ====================================================

    /**
     * GET /api/health
     */
    public void checkHealth(Consumer<Boolean> onResult) {

        if (onResult == null) return;

        send(
            get("/api/health"),

            (status, body) -> {
                onResult.accept(status == 200);
            },

            error -> onResult.accept(false)
        );
    }

    /**
     * POST /api/scores
     */
    public void submitScore(
        String playerName,
        long points,
        Consumer<ScoreEntry> onSaved,
        Consumer<String> onError
    ) {
        submitScore(playerName, null, points, onSaved, onError);
    }

    /**
     * POST /api/scores
     */
    public void submitScore(
        String playerName,
        String levelName,
        long points,
        Consumer<ScoreEntry> onSaved,
        Consumer<String> onError
    ) {

        // Clamp score to Integer range
        int point = (int) Math.max(
            0L,
            Math.min((long) Integer.MAX_VALUE, points)
        );

        String safeName =
            (playerName == null || playerName.isBlank())
                ? "Player"
                : playerName.trim();

        String safeLevelName =
            (levelName == null || levelName.isBlank())
                ? "Unknown"
                : levelName.trim();

        ScoreSubmission submission =
            new ScoreSubmission(safeName, safeLevelName, point);

        Net.HttpRequest request = new com.badlogic.gdx.net.HttpRequestBuilder()
            .newRequest()
            .method(Net.HttpMethods.POST)
            .url(BASE_URL + "/api/scores")
            .header("Content-Type", "application/json")
            .content(json.toJson(submission))
            .timeout(TIMEOUT_MS)
            .build();

        send(
            request,

            (status, body) -> {
                if (status == 201) {
                    if (onSaved != null) {
                        ScoreEntry saved =
                            json.fromJson(ScoreEntry.class, body);

                        onSaved.accept(saved);
                    }
                } else {
                    if (onError != null) {
                        onError.accept(
                            "Submit failed (HTTP " + status + ")"
                        );
                    }
                }
            },

            onError
        );
    }

    /**
     * GET /api/scores/leaderboard?limit=10
     */
    public void fetchLeaderboard(
        int limit,
        Consumer<List<ScoreEntry>> onLoaded,
        Consumer<String> onError
    ) {

        if (limit < 1 || limit > 100) {
            if (onError != null) {
                onRenderThread(() ->
                    onError.accept("Invalid leaderboard limit")
                );
            }
            return;
        }

        send(
            get("/api/scores/leaderboard?limit=" + limit),

            (status, body) -> {

                if (status == 200) {

                    Array<ScoreEntry> entries =
                        json.fromJson(
                            Array.class,
                            ScoreEntry.class,
                            body
                        );

                    List<ScoreEntry> result = new ArrayList<>();

                    if (entries != null) {
                        for (ScoreEntry entry : entries) {
                            result.add(entry);
                        }
                    }

                    if (onLoaded != null) {
                        onLoaded.accept(result);
                    }

                } else {
                    if (onError != null) {
                        onError.accept(
                            "Leaderboard failed (HTTP " + status + ")"
                        );
                    }
                }
            },

            onError
        );
    }

    // ====================================================
    // HTTP & Thread Helpers
    // ====================================================

    private interface ResponseHandler {
        void handle(int status, String body);
    }

    private Net.HttpRequest get(String path) {
        return new com.badlogic.gdx.net.HttpRequestBuilder()
            .newRequest()
            .method(Net.HttpMethods.GET)
            .url(BASE_URL + path)
            .timeout(TIMEOUT_MS)
            .build();
    }

    private void send(
        Net.HttpRequest request,
        ResponseHandler onResponse,
        Consumer<String> onError
    ) {

        if (Gdx.net == null) {
            if (onError != null) {
                onRenderThread(() ->
                    onError.accept("Scoreboard offline")
                );
            }
            return;
        }

        Gdx.net.sendHttpRequest(
            request,
            new Net.HttpResponseListener() {

                @Override
                public void handleHttpResponse(Net.HttpResponse response) {

                    int status =
                        response.getStatus().getStatusCode();

                    String body = response.getResultAsString();

                    onRenderThread(() -> {
                        try {
                            onResponse.handle(status, body);
                        } catch (RuntimeException e) {
                            if (onError != null) {
                                onError.accept(
                                    "Unreadable reply from backend: "
                                        + e.getMessage()
                                );
                            }
                        }
                    });
                }

                @Override
                public void failed(Throwable t) {
                    System.err.println(
                        "[ScoreboardFacade] Backend unreachable: "
                            + (t == null ? "Unknown error" : t.getMessage())
                    );

                    if (onError != null) {
                        onRenderThread(() ->
                            onError.accept("Scoreboard offline")
                        );
                    }
                }

                @Override
                public void cancelled() {
                    if (onError != null) {
                        onRenderThread(() ->
                            onError.accept("Request cancelled")
                        );
                    }
                }
            }
        );
    }

    private void onRenderThread(Runnable task) {
        if (Gdx.app != null) {
            Gdx.app.postRunnable(task);
        } else {
            task.run();
        }
    }
}
