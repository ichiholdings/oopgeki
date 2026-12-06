package com.oopgeki.frontend.observers;

import com.oopgeki.frontend.objects.Player;
import com.oopgeki.frontend.systems.ScoreService;
import com.oopgeki.frontend.network.ScoreboardFacade;
import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ObserverIntegrationTest {

    @Test
    void playerSyncsScoreFromScoreServiceAndEmitsHpChanges() {
        ScoreService scoreService = new ScoreService();
        Player player = new Player("Reimu", 50, 0);
        HudObserver hud = new HudObserver();
        AtomicBoolean gameOverTriggered = new AtomicBoolean(false);

        scoreService.addObserver(player);
        scoreService.addObserver(hud);
        player.addObserver(hud);
        player.addObserver(new GameObserver() {
            @Override
            public void onScoreChanged(long newScore) {}

            @Override
            public void onHpChanged(int currentHp) {
                if (currentHp <= 0) {
                    gameOverTriggered.set(true);
                }
            }
        });

        scoreService.notifyGameStarted("Test Chart", player.getMaxHp());
        scoreService.recordNoteHit(0.03f);
        assertEquals(3L, player.getScore());
        assertEquals(3L, hud.getScore());
        assertEquals(1, hud.getCombo());
        assertEquals("PERFECT +3", hud.getLastFeedback());

        player.takeDamage(20);
        scoreService.obstacleHit(20);
        assertEquals(30, hud.getHp());
        assertEquals(2L, player.getScore());
        assertEquals(0, hud.getCombo());
        assertFalse(gameOverTriggered.get());

        player.takeDamage(35);
        assertEquals(0, hud.getHp());
        assertTrue(gameOverTriggered.get());
    }

    @Test
    void audioAndHudObserversReactToLifecycleAndTimers() {
        ScoreService scoreService = new ScoreService();
        HudObserver hud = new HudObserver();
        AtomicInteger hitSfxCount = new AtomicInteger();
        AtomicInteger damageSfxCount = new AtomicInteger();
        AtomicInteger musicStopCount = new AtomicInteger();

        AudioObserver audio = new AudioObserver(new AudioObserver.AudioActions() {
            @Override
            public void playHitSfx() {
                hitSfxCount.incrementAndGet();
            }

            @Override
            public void playDamageSfx() {
                damageSfxCount.incrementAndGet();
            }

            @Override
            public void stopGameplayMusic() {
                musicStopCount.incrementAndGet();
            }
        });

        scoreService.addObserver(hud);
        scoreService.addObserver(audio);

        scoreService.notifyGameStarted("Test", 100);
        scoreService.recordNoteHit(0.09f);
        assertEquals(1, hitSfxCount.get());
        assertTrue(hud.hasActiveFeedback());

        hud.update(1.0f);
        assertFalse(hud.hasActiveFeedback());

        scoreService.obstacleHit(10);
        assertEquals(1, damageSfxCount.get());

        scoreService.notifyGameFinished(true);
        assertEquals(1, musicStopCount.get());
        assertTrue(hud.isChartFinished());
        assertFalse(hud.isGameOver());
    }

    @Test
    void scoreboardObserverHandlesOfflineFacadeOnGameFinish() {
        ScoreService scoreService = new ScoreService();
        ScoreboardFacade facade = new ScoreboardFacade();
        ScoreboardObserver scoreboardObserver = new ScoreboardObserver(facade, "Marisa");

        scoreService.addObserver(scoreboardObserver);
        scoreService.notifyGameStarted("Test", 100);
        scoreService.recordNoteHit(0.01f);
        scoreService.notifyGameFinished(true);

        assertEquals("Offline (score not saved): Scoreboard offline", scoreboardObserver.getLeaderboardStatus());
        assertTrue(scoreboardObserver.getLeaderboard().isEmpty());
    }
}
