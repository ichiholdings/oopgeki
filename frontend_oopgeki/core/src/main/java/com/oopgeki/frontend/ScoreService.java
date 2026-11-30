package com.oopgeki.frontend;

import com.oopgeki.frontend.observers.GameObserver;
import java.util.ArrayList;
import java.util.List;

public class ScoreService {
    private long score;
    private final List<GameObserver> observers = new ArrayList<>();

    public ScoreService() {
        this(0);
    }

    public ScoreService(long initialScore) {
        this.score = initialScore;
    }

    public void addObserver(GameObserver observer) {
        if (observer != null && !observers.contains(observer)) observers.add(observer);
    }

    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    public void noteHit() {
        changeScore(1);
    }

    public void noteHit(long points) {
        changeScore(points);
    }

    public void obstacleHit() {
        changeScore(-1);
    }

    public void changeScore(long amount) {
        score += amount;
        for (GameObserver observer : new ArrayList<>(observers)) {
            observer.onScoreChanged(score);
        }
    }

    public long getScore() {
        return score;
    }
}
