package com.oopgeki.frontend.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.utils.Disposable;

import java.util.HashMap;
import java.util.Map;

public class ChartMusicManager implements Disposable {
    private final Map<String, Music> musicCache = new HashMap<>();
    private Music currentMusic;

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
