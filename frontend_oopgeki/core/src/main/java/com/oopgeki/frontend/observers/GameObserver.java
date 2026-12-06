package com.oopgeki.frontend.observers;

import com.oopgeki.frontend.systems.ScoreService;

/**
 * Observer interface for gameplay state changes including score, HP,
 * note/obstacle judgments, and run lifecycle events.
 */
public interface GameObserver {
    void onScoreChanged(long newScore);
    void onHpChanged(int currentHp);
    default void onLivesChanged(int currentLives) {}
    default void onNoteJudged(ScoreService.HitJudgment judgment, int points, long newScore, int combo) {}
    default void onNoteMissed(int missCount) {}
    default void onObstacleHit(int penalty, int damage, long newScore) {}
    default void onGameStarted(String chartTitle, int maxHp) {}
    default void onGameFinished(boolean cleared, long finalScore) {}
}

