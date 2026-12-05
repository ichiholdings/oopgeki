package com.oopgeki.frontend.audio;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.utils.Disposable;

public class SoundEffectManager implements Disposable {

    private final Sound menuMove;
    private final Sound levelOpen;
    private final Sound menuConfirm;
    private final Sound readyMove;

    // Volume seluruh SFX
    private float volume = 0.9f;

    public SoundEffectManager() {

        menuMove = Gdx.audio.newSound(
            Gdx.files.internal("sfx/menu/menu_move.wav")
        );

        levelOpen = Gdx.audio.newSound(
            Gdx.files.internal("sfx/menu/level_open.wav")
        );

        menuConfirm = Gdx.audio.newSound(
            Gdx.files.internal("sfx/menu/menu_confirm.wav")
        );

        readyMove = Gdx.audio.newSound(
            Gdx.files.internal("sfx/menu/ready_move.wav")
        );
    }

    // SFX 1: Navigasi umum, start, dan back
    public void playMenuMove() {
        menuMove.play(volume);
    }

    // SFX 2: Membuka daftar difficulty
    public void playLevelOpen() {
        levelOpen.play(volume);
    }

    // SFX 3: Konfirmasi difficulty
    public void playMenuConfirm() {
        menuConfirm.play(volume);
    }

    // SFX 4: Navigasi YES/NO
    public void playReadyMove() {
        readyMove.play(volume);
    }

    // Mengatur volume SFX
    public void setVolume(float volume) {
        this.volume = Math.max(0f, Math.min(1f, volume));
    }

    public float getVolume() {
        return volume;
    }

    // Membebaskan resource audio
    @Override
    public void dispose() {
        menuMove.dispose();
        levelOpen.dispose();
        menuConfirm.dispose();
        readyMove.dispose();
    }
}
