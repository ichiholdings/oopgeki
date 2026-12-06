
package com.oopgeki.frontend.systems;

import com.badlogic.gdx.math.Rectangle;
import com.oopgeki.frontend.observers.GameObserver;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * Centralized score manager and Observable subject.
 * Uses pixel-based collision overlap for note judgments.
 */
public class ScoreService {

    // Note dimensions
    public static final float NOTE_HEIGHT = 80f;

    // Pixel-based judgment thresholds
    public static final float PERFECT_THRESHOLD = 80f;
    public static final float GOOD_THRESHOLD = 40f;
    public static final float OK_THRESHOLD = 10f;

    public static final int OBSTACLE_PENALTY = 10;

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
     * Calculates the vertical pixel overlap between a note
     * and the player's hit zone.
     */
    public float calculateOverlap(Rectangle noteBounds, Rectangle hitZone) {
        if (noteBounds == null || hitZone == null) {
            return 0f;
        }

        // No horizontal collision means no hit.
        if (noteBounds.x + noteBounds.width <= hitZone.x ||
            hitZone.x + hitZone.width <= noteBounds.x) {
            return 0f;
        }

        float noteTop = noteBounds.y + noteBounds.height;
        float hitZoneTop = hitZone.y + hitZone.height;

        float overlap = Math.min(noteTop, hitZoneTop)
            - Math.max(noteBounds.y, hitZone.y);

        return Math.max(0f, overlap);
    }

    /**
     * Determines the judgment based on pixel overlap.
     */
    public HitJudgment judgePixelOverlap(float overlapPixels) {

        if (overlapPixels >= PERFECT_THRESHOLD) {
            return HitJudgment.PERFECT;
        }

        if (overlapPixels >= GOOD_THRESHOLD) {
            return HitJudgment.GOOD;
        }

        if (overlapPixels >= OK_THRESHOLD) {
            return HitJudgment.OK;
        }

        return null;
    }

    /**
     * Detects a note hit using rectangle collision.
     *
     * @return HitJudgment, or null if overlap is below 10 pixels.
     */
    public HitJudgment recordNoteHit(
        Rectangle noteBounds,
        Rectangle hitZone) {

        float overlap = calculateOverlap(noteBounds, hitZone);

        HitJudgment judgment = judgePixelOverlap(overlap);

        // Not enough overlap to register a hit.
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

        notifyObservers(observer ->
            observer.onNoteJudged(
                judgment,
                points,
                score,
                combo
            )
        );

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

        notifyObservers(observer ->
            observer.onObstacleHit(
                OBSTACLE_PENALTY,
                damage,
                score
            )
        );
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

        notifyObservers(observer ->
            observer.onScoreChanged(score));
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
