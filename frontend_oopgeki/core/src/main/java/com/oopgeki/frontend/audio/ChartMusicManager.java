package com.oopgeki.frontend.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.utils.Disposable;

import java.util.HashMap;
import java.util.Map;

/**
 * Manages gameplay chart music playback and exposes the hardware audio
 * position used to synchronize note/bullet timing.
 */
public class ChartMusicManager implements Disposable {
    private final Map<String, Music> musicCache = new HashMap<>();
    private Music currentMusic;

    /**
     * Loads (if not already cached) and plays the chart audio file from the start.
     *
     * @return {@code true} if audio playback started, {@code false} if the file is missing or unavailable
     */
    public boolean play(String audioPath, float volume, boolean looping) {
        stop();

        if (audioPath == null || audioPath.isBlank() || Gdx.files == null || Gdx.audio == null) {
            return false;
        }

        Music music = musicCache.get(audioPath);
        if (music == null) {
            if (!Gdx.files.internal(audioPath).exists()) {
                return false;
            }
            music = Gdx.audio.newMusic(Gdx.files.internal(audioPath));
            musicCache.put(audioPath, music);
        }

        music.setLooping(looping);
        music.setVolume(Math.max(0f, Math.min(1f, volume)));
        music.setPosition(0f);
        music.play();
        currentMusic = music;
        return true;
    }

    public void stop() {
        if (currentMusic != null) {
            currentMusic.stop();
            currentMusic = null;
        }
    }

    public boolean isPlaying() {
        return currentMusic != null && currentMusic.isPlaying();
    }

    public float getPosition() {
        return currentMusic == null ? 0f : currentMusic.getPosition();
    }

    @Override
    public void dispose() {
        stop();
        for (Music music : musicCache.values()) {
            if (music != null) {
                music.dispose();
            }
        }
        musicCache.clear();
    }
}
