package com.oopgeki.frontend.network;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ScoreApiClientTest {

    @Test
    void trimsTrailingSlashesFromBaseUrl() {
        ScoreApiClient client = new ScoreApiClient("http://localhost:8080///");
        assertEquals("http://localhost:8080", client.getBaseUrl());
    }

    @Test
    void buildsAndEscapesCreateScoreJson() {
        assertEquals(
            "{\"playerName\":\"Reimu \\\"Hakurei\\\"\",\"point\":4200}",
            ScoreApiClient.buildCreateScoreJson("  Reimu \"Hakurei\"  ", 4200)
        );
        assertEquals(
            "{\"playerName\":\"Player\",\"point\":0}",
            ScoreApiClient.buildCreateScoreJson("   ", 0)
        );
    }

    @Test
    void parsesLeaderboardJsonArray() {
        String payload = """
            [
              {"scoreId":"11111111-1111-1111-1111-111111111111","playerName":"Marisa","point":9800,"createdAt":"2026-12-05T10:00:00"},
              {"scoreId":"22222222-2222-2222-2222-222222222222","playerName":"Reimu","point":8500,"createdAt":"2026-12-05T09:00:00"}
            ]
            """;

        List<ScoreApiClient.LeaderboardEntry> entries = ScoreApiClient.parseLeaderboardJson(payload);

        assertEquals(2, entries.size());
        assertEquals("Marisa", entries.get(0).playerName());
        assertEquals(9800, entries.get(0).point());
        assertEquals("Reimu", entries.get(1).playerName());
        assertEquals(8500, entries.get(1).point());
    }

    @Test
    void returnsEmptyListForBlankOrNonArrayLeaderboardJson() {
        assertTrue(ScoreApiClient.parseLeaderboardJson("").isEmpty());
        assertTrue(ScoreApiClient.parseLeaderboardJson("{}").isEmpty());
    }
}
