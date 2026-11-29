package com.oopgeki.frontend.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;

public class BackgroundMusicManager {

    private final Music bgm;
    private float volume = 0.5f;

    public BackgroundMusicManager() {
        bgm = Gdx.audio.newMusic(
            Gdx.files.internal("music/bgm/main_bgm.ogg")
        );

        bgm.setLooping(true);
        bgm.setVolume(volume);
    }

    // Memainkan BGM
    public void play() {
        if (!bgm.isPlaying()) {
            bgm.play();
        }
    }

    // Menghentikan BGM
    public void stop() {
        bgm.stop();
    }

    // Menjeda BGM
    public void pause() {
        bgm.pause();
    }

    // Mengatur volume BGM
    public void setVolume(float volume) {
        this.volume = Math.max(0f, Math.min(1f, volume));
        bgm.setVolume(this.volume);
    }

    // Mendapatkan volume BGM
    public float getVolume() {
        return volume;
    }

    // Mengecek apakah BGM sedang dimainkan
    public boolean isPlaying() {
        return bgm.isPlaying();
    }

    // Membebaskan resource audio
    public void dispose() {
        bgm.dispose();
    }
}
