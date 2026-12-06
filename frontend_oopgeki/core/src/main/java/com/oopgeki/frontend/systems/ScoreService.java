package com.oopgeki.frontend.systems;

import com.oopgeki.frontend.observers.GameObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Centralized score manager and Observable subject for scoring, timing
 * judgments, combo tracking, and run lifecycle notifications.
 */
public class ScoreService {
    public static final float PERFECT_WINDOW = 0.06f;
    public static final float GOOD_WINDOW = 0.12f;
    public static final float HIT_WINDOW = 0.18f;
    public static final int OBSTACLE_PENALTY = 1;

    /**
     * Timing judgment tiers for note hits.
     */
    public enum HitJudgment {
        PERFECT(3, "PERFECT"),
        GOOD(2, "GOOD"),
        OK(1, "OK");

        private final int points;
        private final String label;

        HitJudgment(int points, String label) {
            this.points = points;
            this.label = label;
        }

        public int getPoints() {
            return points;
        }

        public String getLabel() {
            return label;
        }
    }

    private long score;
    private int combo;
    private int maxCombo;
    private int perfectCount;
    private int goodCount;
    private int okCount;
    private int missCount;
    private int obstacleHitCount;
    private final List<GameObserver> observers = new ArrayList<>();

    public ScoreService() {
        this(0);
    }

    public ScoreService(long initialScore) {
        this.score = initialScore;
    }

    public void addObserver(GameObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    public void clearObservers() {
        observers.clear();
    }

    /**
     * Evaluates a timing offset against the configured hit windows.
     *
     * @return matching {@link HitJudgment}, or {@code null} if outside {@link #HIT_WINDOW}
     */
    public HitJudgment judgeTiming(float timeDifferenceSeconds) {
        float absDiff = Math.abs(timeDifferenceSeconds);
        if (absDiff <= PERFECT_WINDOW) {
            return HitJudgment.PERFECT;
        }
        if (absDiff <= GOOD_WINDOW) {
            return HitJudgment.GOOD;
        }
        if (absDiff <= HIT_WINDOW) {
            return HitJudgment.OK;
        }
        return null;
    }

    /**
     * Judges a note hit by timing difference, updates score/combo/counters,
     * and notifies all registered observers.
     */
    public HitJudgment recordNoteHit(float timeDifferenceSeconds) {
        HitJudgment judgment = judgeTiming(timeDifferenceSeconds);
        if (judgment == null) {
            return null;
        }

        switch (judgment) {
            case PERFECT -> perfectCount++;
            case GOOD -> goodCount++;
            case OK -> okCount++;
        }

        combo++;
        if (combo > maxCombo) {
            maxCombo = combo;
        }

        int points = judgment.getPoints();
        score += points;
        notifyObservers(observer -> observer.onScoreChanged(score));
        notifyObservers(observer -> observer.onNoteJudged(judgment, points, score, combo));
        return judgment;
    }

    public void noteHit() {
        noteHit(1);
    }

    public void noteHit(long points) {
        if (points > 0) {
            combo++;
            if (combo > maxCombo) {
                maxCombo = combo;
            }
        }
        changeScore(points);
    }

    public void recordNoteMiss() {
        combo = 0;
        missCount++;
        notifyObservers(observer -> observer.onNoteMissed(missCount));
    }

    public void obstacleHit() {
        obstacleHit(0);
    }

    public void obstacleHit(int damage) {
        combo = 0;
        obstacleHitCount++;
        score -= OBSTACLE_PENALTY;
        notifyObservers(observer -> observer.onScoreChanged(score));
        notifyObservers(observer -> observer.onObstacleHit(OBSTACLE_PENALTY, damage, score));
    }

    public void changeScore(long amount) {
        score += amount;
        notifyObservers(observer -> observer.onScoreChanged(score));
    }

    public void notifyGameStarted(String chartTitle, int maxHp) {
        notifyObservers(observer -> observer.onGameStarted(chartTitle, maxHp));
    }

    public void notifyGameFinished(boolean cleared) {
        notifyObservers(observer -> observer.onGameFinished(cleared, score));
    }

    public void reset() {
        score = 0;
        combo = 0;
        maxCombo = 0;
        perfectCount = 0;
        goodCount = 0;
        okCount = 0;
        missCount = 0;
        obstacleHitCount = 0;
        notifyObservers(observer -> observer.onScoreChanged(score));
    }

    private void notifyObservers(Consumer<GameObserver> event) {
        for (GameObserver observer : new ArrayList<>(observers)) {
            event.accept(observer);
        }
    }

    public long getScore() {
        return score;
    }

    public int getCombo() {
        return combo;
    }

    public int getMaxCombo() {
        return maxCombo;
    }

    public int getPerfectCount() {
        return perfectCount;
    }

    public int getGoodCount() {
        return goodCount;
    }

    public int getOkCount() {
        return okCount;
    }

    public int getMissCount() {
        return missCount;
    }

    public int getObstacleHitCount() {
        return obstacleHitCount;
    }
}
