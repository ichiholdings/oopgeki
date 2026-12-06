package com.oopgeki.frontend.observers;

import com.oopgeki.frontend.systems.ScoreService;

/**
 * Observer that maintains HUD state (score, HP, combo, judgment feedback, and
 * end-of-run status) reactively from gameplay events.
 */
public class HudObserver implements GameObserver {
    private static final float FEEDBACK_DURATION_SECONDS = 0.8f;

    private long score;
    private int hp;
    private int maxHp;
    private int combo;
    private String lastFeedback = "";
    private float feedbackTimer;
    private String statusText = "";
    private boolean chartFinished;
    private boolean gameOver;

    public void update(float delta) {
        if (feedbackTimer > 0f) {
            feedbackTimer = Math.max(0f, feedbackTimer - delta);
            if (feedbackTimer == 0f) {
                lastFeedback = "";
            }
        }
    }

    @Override
    public void onGameStarted(String chartTitle, int maxHp) {
        this.score = 0;
        this.maxHp = maxHp;
        this.hp = maxHp;
        this.combo = 0;
        this.lastFeedback = "";
        this.feedbackTimer = 0f;
        this.statusText = "";
        this.chartFinished = false;
        this.gameOver = false;
    }

    @Override
    public void onScoreChanged(long newScore) {
        this.score = newScore;
    }

    @Override
    public void onHpChanged(int currentHp) {
        this.hp = currentHp;
    }

    @Override
    public void onNoteJudged(ScoreService.HitJudgment judgment, int points, long newScore, int combo) {
        this.score = newScore;
        this.combo = combo;
        this.lastFeedback = judgment.getLabel() + " +" + points;
        this.feedbackTimer = FEEDBACK_DURATION_SECONDS;
    }

    @Override
    public void onNoteMissed(int missCount) {
        this.combo = 0;
        this.lastFeedback = "MISS";
        this.feedbackTimer = FEEDBACK_DURATION_SECONDS;
    }

    @Override
    public void onObstacleHit(int penalty, int damage, long newScore) {
        this.score = newScore;
        this.combo = 0;
        this.lastFeedback = "HIT -" + penalty + " SCORE";
        this.feedbackTimer = FEEDBACK_DURATION_SECONDS;
    }

    @Override
    public void onGameFinished(boolean cleared, long finalScore) {
        this.score = finalScore;
        this.chartFinished = cleared;
        this.gameOver = !cleared;
        this.statusText = cleared
            ? "CLEAR!  Press R to restart or ESC for menu."
            : "GAME OVER  Press R to restart or ESC for menu.";
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText == null ? "" : statusText;
    }

    public long getScore() {
        return score;
    }

    public int getHp() {
        return hp;
    }

    public int getMaxHp() {
        return maxHp;
    }

    public int getCombo() {
        return combo;
    }

    public String getLastFeedback() {
        return lastFeedback;
    }

    public boolean hasActiveFeedback() {
        return feedbackTimer > 0f && !lastFeedback.isEmpty();
    }

    public String getStatusText() {
        return statusText;
    }

    public boolean isChartFinished() {
        return chartFinished;
    }

    public boolean isGameOver() {
        return gameOver;
    }
}
