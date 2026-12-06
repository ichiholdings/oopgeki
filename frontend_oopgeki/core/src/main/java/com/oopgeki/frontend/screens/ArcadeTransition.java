package com.oopgeki.frontend.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Color;

public class ArcadeTransition implements Disposable, ArcadeTransitionActions {

    // Resolusi layar game
    private static final int SCREEN_WIDTH = 480;
    private static final int SCREEN_HEIGHT = 800;

    // Area layar arcade yang tetap terlihat
    private static final float DISPLAY_X = 100f;
    private static final float DISPLAY_Y = 290f;
    private static final float DISPLAY_WIDTH = 270f;
    private static final float DISPLAY_HEIGHT = 220f;

    // Konfigurasi spritesheet
    private static final int FRAME_WIDTH = 480;
    private static final int FRAME_HEIGHT = 800;
    private static final int COLUMNS = 5;
    private static final int ROWS = 3;
    private static final int TOTAL_FRAMES = 15;

    // Durasi setiap fase transisi
    private static final float FLICKER_START = 3.3f;
    private static final float SFX_DURATION = 7.5f;
    private static final float FLICKER_END = 9.5f;
    private static final float TRANSITION_DURATION = 10.5f;

    // Animasi warning
    private Texture warningTexture;
    private Animation<TextureRegion> warningAnimation;

    // Sound effect
    private Sound powerShortage;

    // Texture untuk layar hitam setelah transisi
    private Texture blackTexture;

    // Timer transisi
    private float animationTime = 0f;
    private float transitionTimer = 0f;

    // Status transisi
    private boolean active = false;
    private boolean finished = false;

    public ArcadeTransition() {

        loadWarningAnimation();
        loadSound();

        // Membuat texture hitam 1x1 pixel
        Pixmap pixmap = new Pixmap(
            1,
            1,
            Pixmap.Format.RGBA8888
        );

        pixmap.setColor(Color.BLACK);
        pixmap.fill();

        blackTexture = new Texture(pixmap);

        pixmap.dispose();
    }

    private void loadWarningAnimation() {

        warningTexture = new Texture(
            Gdx.files.internal(
                "sprites/arcade_transition/warning_transition.png"
            )
        );

        // Memisahkan spritesheet menjadi frame
        TextureRegion[][] regions = TextureRegion.split(
            warningTexture,
            FRAME_WIDTH,
            FRAME_HEIGHT
        );

        // Menyusun seluruh frame
        TextureRegion[] frames =
            new TextureRegion[TOTAL_FRAMES];

        int index = 0;

        for (int row = 0; row < ROWS; row++) {

            for (int col = 0; col < COLUMNS; col++) {

                frames[index++] = regions[row][col];
            }
        }

        // Animasi 0,5 detik
        warningAnimation = new Animation<>(
            0.5f / TOTAL_FRAMES,
            frames
        );

        // Animasi berjalan terus-menerus
        warningAnimation.setPlayMode(
            Animation.PlayMode.LOOP
        );
    }

    private void loadSound() {

        powerShortage = Gdx.audio.newSound(
            Gdx.files.internal(
                "sfx/transition/power_shortage.wav"
            )
        );
    }

    // Memulai transisi
    public void start() {

        if (active) {
            return;
        }

        animationTime = 0f;
        transitionTimer = 0f;

        active = true;
        finished = false;

        // Memainkan SFX satu kali
        powerShortage.play(0.7f);
    }

    public void update(float delta) {

        if (!active || finished) {
            return;
        }

        animationTime += delta;
        transitionTimer += delta;

        // Mengakhiri transisi setelah 10,5 detik
        if (transitionTimer >= TRANSITION_DURATION) {

            finished = true;
            active = false;
        }
    }

    // Menampilkan animasi warning
    public void render(SpriteBatch batch) {

        // Selama transisi berlangsung
        if (active) {

            TextureRegion currentFrame =
                warningAnimation.getKeyFrame(animationTime);

            batch.draw(
                currentFrame,
                0,
                0,
                SCREEN_WIDTH,
                SCREEN_HEIGHT
            );

        }

        // Setelah transisi selesai
        else if (finished) {

            batch.draw(
                blackTexture,
                0,
                0,
                SCREEN_WIDTH,
                SCREEN_HEIGHT
            );
        }
    }

    // Efek blackout di luar layar arcade
    public void renderScreenEffect(SpriteBatch batch) {

        float blackoutAlpha = 0f;

        if (active && transitionTimer >= FLICKER_START) {

            // Waktu sejak flickering dimulai
            float flickerTime =
                transitionTimer - FLICKER_START;

            // Gelombang kedipan lambat
            float wave = (
                (float) Math.sin(flickerTime * 2.4f) + 1f
            ) / 2f;

            // Intensitas blackout meningkat bertahap
            float progress = Math.min(
                1f,
                flickerTime / (FLICKER_END - FLICKER_START)
            );

            float intensity = 0.08f + (0.45f * wave);

            blackoutAlpha = intensity * (0.25f + 0.75f * progress);

            // Final fade menjadi hitam
            if (transitionTimer >= FLICKER_END) {

                float fadeProgress = Math.min(
                    1f,
                    (transitionTimer - FLICKER_END)
                        / (TRANSITION_DURATION - FLICKER_END)
                );

                blackoutAlpha = Math.max(
                    blackoutAlpha,
                    fadeProgress
                );
            }
        }

        // Setelah transisi selesai, layar hitam permanen
        if (finished) {
            blackoutAlpha = 1f;
        }

        // Menggambar overlay ke seluruh game window
        if (blackoutAlpha > 0f) {

            batch.setColor(
                1f,
                1f,
                1f,
                blackoutAlpha
            );

            batch.draw(
                blackTexture,
                0,
                0,
                SCREEN_WIDTH,
                SCREEN_HEIGHT
            );

            // Mengembalikan warna SpriteBatch
            batch.setColor(Color.WHITE);
        }
    }

    public boolean isActive() {
        return active;
    }

    public boolean isFinished() {
        return finished;
    }

    public void reset() {
        animationTime = 0f;
        transitionTimer = 0f;
        active = false;
        finished = false;
        powerShortage.stop();
    }

    // Membebaskan resource
    @Override
    public void dispose() {

        warningTexture.dispose();
        powerShortage.dispose();
        blackTexture.dispose();
    }
}
