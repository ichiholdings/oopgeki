package com.oopgeki.frontend;

import com.oopgeki.frontend.observers.GameObserver;
import com.oopgeki.frontend.systems.ScoreService;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ScoreServiceTest {

    @Test
    void judgesTimingWindowsAndTracksCountsAndCombo() {
        ScoreService service = new ScoreService();

        assertEquals(ScoreService.HitJudgment.PERFECT, service.recordNoteHit(0.02f));
        assertEquals(ScoreService.HitJudgment.GOOD, service.recordNoteHit(-0.10f));
        assertEquals(ScoreService.HitJudgment.OK, service.recordNoteHit(0.18f));
        assertNull(service.recordNoteHit(0.25f));

        assertEquals(6L, service.getScore());
        assertEquals(3, service.getCombo());
        assertEquals(3, service.getMaxCombo());
        assertEquals(1, service.getPerfectCount());
        assertEquals(1, service.getGoodCount());
        assertEquals(1, service.getOkCount());

        service.recordNoteMiss();
        assertEquals(0, service.getCombo());
        assertEquals(3, service.getMaxCombo());
        assertEquals(1, service.getMissCount());
        assertEquals(6L, service.getScore());

        service.obstacleHit(10);
        assertEquals(5L, service.getScore());
        assertEquals(0, service.getCombo());
        assertEquals(1, service.getObstacleHitCount());
    }

    @Test
    void notifiesObserversOnScoreJudgmentMissObstacleAndLifecycleEvents() {
        ScoreService service = new ScoreService();
        List<String> events = new ArrayList<>();

        GameObserver observer = new GameObserver() {
            @Override
            public void onScoreChanged(long newScore) {
                events.add("score:" + newScore);
            }

            @Override
            public void onHpChanged(int currentHp) {
                events.add("hp:" + currentHp);
            }

            @Override
            public void onNoteJudged(ScoreService.HitJudgment judgment, int points, long newScore, int combo) {
                events.add("judged:" + judgment.name() + ":" + points + ":" + newScore + ":" + combo);
            }

            @Override
            public void onNoteMissed(int missCount) {
                events.add("miss:" + missCount);
            }

            @Override
            public void onObstacleHit(int penalty, int damage, long newScore) {
                events.add("obstacle:" + penalty + ":" + damage + ":" + newScore);
            }

            @Override
            public void onGameStarted(String chartTitle, int maxHp) {
                events.add("start:" + chartTitle + ":" + maxHp);
            }

            @Override
            public void onGameFinished(boolean cleared, long finalScore) {
                events.add("finish:" + cleared + ":" + finalScore);
            }
        };

        service.addObserver(observer);
        service.notifyGameStarted("Tutorial", 100);
        service.recordNoteHit(0.01f);
        service.recordNoteMiss();
        service.obstacleHit(15);
        service.notifyGameFinished(true);
        service.reset();

        assertEquals(List.of(
            "start:Tutorial:100",
            "score:3",
            "judged:PERFECT:3:3:1",
            "miss:1",
            "score:2",
            "obstacle:1:15:2",
            "finish:true:2",
            "score:0"
        ), events);

        service.removeObserver(observer);
        service.noteHit(5);
        assertEquals(8, events.size());
    }
}
