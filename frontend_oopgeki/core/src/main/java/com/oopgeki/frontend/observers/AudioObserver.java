package com.oopgeki.frontend.observers;

import com.oopgeki.frontend.systems.ScoreService;
import com.oopgeki.frontend.audio.ChartMusicManager;
import com.oopgeki.frontend.audio.SoundEffectManager;

/**
 * Observer that plays sound effects and stops gameplay music in response to
 * gameplay events.
 */
public class AudioObserver implements GameObserver {

    /**
     * Abstraction over audio playback so {@link AudioObserver} stays testable headless.
     */
    public interface AudioActions {
        void playHitSfx();
        void playDamageSfx();
        void stopGameplayMusic();
    }

    private final AudioActions audio;

    public AudioObserver(SoundEffectManager soundEffectManager, ChartMusicManager chartMusicManager) {
        this(new AudioActions() {
            @Override
            public void playHitSfx() {
                if (soundEffectManager != null) {
                    soundEffectManager.playItemPickup();
                }
            }

            @Override
            public void playDamageSfx() {
                if (soundEffectManager != null) {
                    soundEffectManager.playItemPickup();
                }
            }

            @Override
            public void stopGameplayMusic() {
                if (chartMusicManager != null) {
                    chartMusicManager.stop();
                }
            }
        });
    }

    public AudioObserver(AudioActions audio) {
        this.audio = audio;
    }

    @Override
    public void onScoreChanged(long newScore) {
        // Handled specifically in onNoteJudged / onObstacleHit to avoid extra SFX on reset.
    }

    @Override
    public void onHpChanged(int currentHp) {
        // Damage SFX is triggered by onObstacleHit.
    }

    @Override
    public void onNoteJudged(ScoreService.HitJudgment judgment, int points, long newScore, int combo) {
        if (audio != null) {
            audio.playHitSfx();
        }
    }

    @Override
    public void onObstacleHit(int penalty, int damage, long newScore) {
        if (audio != null) {
            audio.playDamageSfx();
        }
    }

    @Override
    public void onGameFinished(boolean cleared, long finalScore) {
        if (audio != null) {
            audio.stopGameplayMusic();
        }
    }
}
