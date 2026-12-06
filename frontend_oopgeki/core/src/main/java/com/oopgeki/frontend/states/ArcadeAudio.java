package com.oopgeki.frontend.states;

import com.oopgeki.frontend.audio.BackgroundMusicManager;
import com.oopgeki.frontend.audio.SoundEffectManager;

/**
 * Abstraction over menu music and UI sound effects so arcade states can run
 * and be tested independently of LibGDX audio backends.
 */
public interface ArcadeAudio {
    void playMenuBgm(float volume);

    void stopMenuBgm();

    void playMenuMove();

    void playLevelOpen();

    void playMenuConfirm();

    void playReadyMove();

    static ArcadeAudio fromManagers(
        BackgroundMusicManager backgroundMusicManager,
        SoundEffectManager soundEffectManager
    ) {
        return new ArcadeAudio() {
            @Override
            public void playMenuBgm(float volume) {
                if (backgroundMusicManager != null) {
                    backgroundMusicManager.setVolume(volume);
                    backgroundMusicManager.play();
                }
            }

            @Override
            public void stopMenuBgm() {
                if (backgroundMusicManager != null) {
                    backgroundMusicManager.setVolume(0f);
                    if (backgroundMusicManager.isPlaying()) {
                        backgroundMusicManager.stop();
                    }
                }
            }

            @Override
            public void playMenuMove() {
                if (soundEffectManager != null) {
                    soundEffectManager.playMenuMove();
                }
            }

            @Override
            public void playLevelOpen() {
                if (soundEffectManager != null) {
                    soundEffectManager.playLevelOpen();
                }
            }

            @Override
            public void playMenuConfirm() {
                if (soundEffectManager != null) {
                    soundEffectManager.playMenuConfirm();
                }
            }

            @Override
            public void playReadyMove() {
                if (soundEffectManager != null) {
                    soundEffectManager.playReadyMove();
                }
            }
        };
    }
}
