package com.oopgeki.frontend.observers;

import com.oopgeki.frontend.network.ScoreEntry;
import com.oopgeki.frontend.network.ScoreboardFacade;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Observer that automatically submits the run score and fetches the leaderboard
 * via {@link ScoreboardFacade} when a gameplay run finishes.
 */
public class ScoreboardObserver implements GameObserver {
    private static final int DEFAULT_LEADERBOARD_LIMIT = 5;

    private final ScoreboardFacade scoreboard;
    private final int leaderboardLimit;
    private final List<ScoreEntry> leaderboard = new ArrayList<>();
    private String playerName;
    private String levelName = "";
    private String leaderboardStatus = "";
    private int submittedRunId = 0;
    private boolean scoreSubmittedThisRun = false;

    public ScoreboardObserver(ScoreboardFacade scoreboard, String playerName) {
        this(scoreboard, playerName, DEFAULT_LEADERBOARD_LIMIT);
    }

    public ScoreboardObserver(ScoreboardFacade scoreboard, String playerName, int leaderboardLimit) {
        this.scoreboard = scoreboard;
        this.playerName = playerName;
        this.leaderboardLimit = leaderboardLimit;
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
    }

    public void resetForNewRun() {
        submittedRunId++;
        scoreSubmittedThisRun = false;
        leaderboard.clear();
        leaderboardStatus = "";
    }

    @Override
    public void onGameStarted(String chartTitle, int maxHp) {
        resetForNewRun();
        this.levelName = chartTitle;
    }

    @Override
    public void onScoreChanged(long newScore) {
        // Submitted at run completion via onGameFinished.
    }

    @Override
    public void onHpChanged(int currentHp) {
        // Not needed for leaderboard submission.
    }

    @Override
    public void onGameFinished(boolean cleared, long finalScore) {
        submitRunScore(finalScore);
    }

    private void submitRunScore(long finalScore) {
        if (scoreSubmittedThisRun || scoreboard == null) {
            return;
        }

        scoreSubmittedThisRun = true;
        final int runId = submittedRunId;
        leaderboardStatus = "Saving score...";

        scoreboard.submitScore(
            playerName,
            levelName,
            finalScore,
            saved -> {
                if (runId != submittedRunId) {
                    return;
                }
                leaderboardStatus = "Score saved! Loading leaderboard...";
                fetchLeaderboard(runId);
            },
            error -> {
                if (runId != submittedRunId) {
                    return;
                }
                leaderboardStatus = "Offline (score not saved): " + error;
            }
        );
    }

    private void fetchLeaderboard(int runId) {
        scoreboard.fetchLeaderboard(
            leaderboardLimit,
            entries -> {
                if (runId != submittedRunId) {
                    return;
                }
                leaderboard.clear();
                leaderboard.addAll(entries);
                leaderboardStatus = entries.isEmpty()
                    ? "Leaderboard: (empty)"
                    : "Top " + entries.size() + " Leaderboard:";
            },
            error -> {
                if (runId != submittedRunId) {
                    return;
                }
                leaderboardStatus = "Could not load leaderboard: " + error;
            }
        );
    }

    public List<ScoreEntry> getLeaderboard() {
        return Collections.unmodifiableList(leaderboard);
    }

    public String getLeaderboardStatus() {
        return leaderboardStatus;
    }
}
