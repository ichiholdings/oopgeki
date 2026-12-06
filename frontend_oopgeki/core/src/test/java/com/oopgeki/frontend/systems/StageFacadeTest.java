package com.oopgeki.frontend.systems;

import com.oopgeki.frontend.chart.Chart;
import com.oopgeki.frontend.chart.Lane;
import com.oopgeki.frontend.chart.NoteEvent;
import com.oopgeki.frontend.network.ScoreboardFacade;
import com.oopgeki.frontend.observers.AudioObserver;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StageFacadeTest {

    private static Chart sampleChart() {
        Chart chart = new Chart();
        chart.title = "Test Song";
        chart.bpm = 120f;
        chart.offset = 0f;
        chart.noteSpeed = 520f;
        chart.bulletSpeed = 220f;
        chart.bulletDamage = 10;

        NoteEvent note = new NoteEvent();
        note.beat = 1f;
        note.lane = Lane.LEFT;
        chart.notes.add(note);
        return chart;
    }

    @Test
    void runsPreRollAndClearsChartViaFacadeAndObservers() {
        AtomicInteger stoppedMusic = new AtomicInteger();
        AudioObserver audioObserver = new AudioObserver(new AudioObserver.AudioActions() {
            @Override
            public void playHitSfx() {}

            @Override
            public void playDamageSfx() {}

            @Override
            public void stopGameplayMusic() {
                stoppedMusic.incrementAndGet();
            }
        });

        StageFacade stage = new StageFacade(new ScoreboardFacade(), "Reimu", audioObserver, () -> {});
        stage.loadChart(sampleChart());
        assertTrue(stage.isWaitingToStart());
        assertFalse(stage.isGameOver());
        assertFalse(stage.isChartFinished());

        stage.beginCountdown();
        for (int i = 0; i < 8; i++) {
            stage.update(0.5f);
        }

        assertFalse(stage.isWaitingToStart());
        assertTrue(stage.isChartFinished());
        assertTrue(stage.getHudObserver().isChartFinished());
        assertEquals(1, stoppedMusic.get());

        stage.restart();
        assertTrue(stage.isWaitingToStart());
        assertFalse(stage.isChartFinished());
        assertEquals(0L, stage.getScore());
    }

    @Test
    void triggersGameOverWhenPlayerHpReachesZero() {
        StageFacade stage = new StageFacade(
            new ScoreboardFacade(),
            "Reimu",
            new AudioObserver(null),
            () -> {}
        );
        stage.loadChart(sampleChart());
        stage.getPlayer().takeDamage(100);

        assertTrue(stage.isGameOver());
        assertTrue(stage.getHudObserver().isGameOver());
        assertEquals("GAME OVER  Press R to restart or ESC for menu.", stage.getHudObserver().getStatusText());
    }
}
