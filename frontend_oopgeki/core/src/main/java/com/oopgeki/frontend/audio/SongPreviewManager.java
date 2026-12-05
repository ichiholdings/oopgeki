package com.oopgeki.frontend.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.utils.Disposable;

public class SongPreviewManager implements Disposable {

    // Audio preview yang sedang diputar
    private Music currentPreview;

    // Lokasi file audio yang sedang diputar
    private String currentPath;

    // Volume preview
    private float volume = 0.6f;

    public void playPreview(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            stopPreview();
            return;
        }

        // Jangan mengulang lagu yang sama
        if (currentPreview != null
            && filePath.equals(currentPath)) {
            return;
        }

        // Menghentikan preview sebelumnya
        stopPreview();

        // Memastikan file audio tersedia
        if (!Gdx.files.internal(filePath).exists()) {

            Gdx.app.log(
                "Song Preview",
                "File not found: " + filePath
            );

            return;
        }

        // Memuat audio baru
        currentPreview = Gdx.audio.newMusic(
            Gdx.files.internal(filePath)
        );

        currentPath = filePath;

        // Pengaturan audio
        currentPreview.setLooping(true);
        currentPreview.setVolume(volume);

        // Memutar preview
        currentPreview.play();
    }

    public void stopPreview() {

        if (currentPreview != null) {

            currentPreview.stop();
            currentPreview.dispose();

            currentPreview = null;
        }

        currentPath = null;
    }

    public void setVolume(float volume) {

        this.volume = Math.max(0f, Math.min(1f, volume));

        if (currentPreview != null) {
            currentPreview.setVolume(this.volume);
        }
    }

    @Override
    public void dispose() {
        stopPreview();
    }
}
