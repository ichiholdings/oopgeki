
package com.oopgeki.frontend.network;

public class ScoreEntry {

    private String scoreId;
    private String playerName;
    private String levelName;
    private int point;
    private String createdAt;

    // Required for JSON deserialization
    public ScoreEntry() {}

    public String getScoreId() {
        return scoreId;
    }

    public String getPlayerName() {
        return playerName;
    }

    public String getLevelName() {
        return levelName;
    }

    public int getPoint() {
        return point;
    }

    public String getCreatedAt() {
        return createdAt;
    }
}
