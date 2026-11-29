package com.oopgeki.frontend.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.Disposable;

public class StartScreen implements Disposable {

    // Resolusi game
    private static final int SCREEN_WIDTH = 480;
    private static final int SCREEN_HEIGHT = 800;

    // Texture layer arcade
    private Texture background;
    private Texture arcadeFrame;
    private Texture foregroundStatic;
    private Texture foregroundMoving;

    // Animasi layar arcade
    private Texture arcadeAnimationTexture;
    private Animation<TextureRegion> arcadeAnimation;
    private float animationTime = 0f;

    // Animasi foreground
    private float time = 0f;
    private float movingX = 0f;
    private float movingY = 0f;
    private float movingWidth = 480f;
    private float movingHeight = 800f;

    // Font dan pengaturan teks
    private BitmapFont pixelFont;
    private final GlyphLayout textLayout = new GlyphLayout();

    private float textAreaX = 65f;
    private float textAreaWidth = 350f;

    // Animasi teks berkedip
    private float blinkTimer = 0f;
    private boolean showText = true;

    // State menu arcade
    private ArcadeState arcadeState = ArcadeState.START_SCREEN;

    // Song selection
    private SongSelectionScreen songSelectionScreen;

    public StartScreen() {

        loadTextures();
        loadArcadeAnimation();
        loadFont();

        songSelectionScreen = new SongSelectionScreen();
    }

    private void loadTextures() {

        background = new Texture(
            Gdx.files.internal(
                "sprites/start_screen/background.png"
            )
        );

        arcadeFrame = new Texture(
            Gdx.files.internal(
                "sprites/start_screen/arcade_frame.png"
            )
        );

        foregroundStatic = new Texture(
            Gdx.files.internal(
                "sprites/start_screen/foreground_static.png"
            )
        );

        foregroundMoving = new Texture(
            Gdx.files.internal(
                "sprites/start_screen/foreground_moving.png"
            )
        );
    }

    private void loadArcadeAnimation() {

        arcadeAnimationTexture = new Texture(
            Gdx.files.internal(
                "sprites/start_screen/arcade_animation.png"
            )
        );

        // Memisahkan sprite sheet menjadi frame
        TextureRegion[][] regions = TextureRegion.split(
            arcadeAnimationTexture,
            SCREEN_WIDTH,
            SCREEN_HEIGHT
        );

        TextureRegion[] frames = new TextureRegion[91];

        int index = 0;

        // 13 kolom dan 7 baris
        for (int row = 0; row < 7; row++) {
            for (int col = 0; col < 13; col++) {
                frames[index++] = regions[row][col];
            }
        }

        // Animasi berdurasi 6,06 detik
        arcadeAnimation = new Animation<>(
            6.06f / 91f,
            frames
        );

        arcadeAnimation.setPlayMode(
            Animation.PlayMode.LOOP
        );
    }

    private void loadFont() {

        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(
                Gdx.files.internal(
                    "fonts/PressStart2P-Regular.ttf"
                )
            );

        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
            new FreeTypeFontGenerator.FreeTypeFontParameter();

        parameter.size = 8;
        parameter.color = Color.WHITE;
        parameter.magFilter = Texture.TextureFilter.Nearest;
        parameter.minFilter = Texture.TextureFilter.Nearest;

        pixelFont = generator.generateFont(parameter);

        generator.dispose();
    }

    private void handleInput() {

        if (arcadeState == ArcadeState.START_SCREEN) {

            if (Gdx.input.isKeyJustPressed(Input.Keys.ANY_KEY)) {

                // Reset sebelum masuk Song Selection
                songSelectionScreen.resetSelection();

                arcadeState = ArcadeState.SONG_SELECTION;
            }

        } else if (arcadeState == ArcadeState.SONG_SELECTION) {

            boolean left =
                Gdx.input.isKeyJustPressed(Input.Keys.A)
                    || Gdx.input.isKeyJustPressed(Input.Keys.LEFT);

            // Kembali ke Start Screen jika difficulty tertutup
            if (left && !songSelectionScreen.isDifficultyExpanded()) {

                // Reset seluruh pemilihan lagu
                songSelectionScreen.resetSelection();

                arcadeState = ArcadeState.START_SCREEN;

                // Reset animasi Start Screen
                animationTime = 0f;
                blinkTimer = 0f;
                showText = true;
            }
        }
    }

    private void update(float delta) {

        // Waktu animasi foreground
        time += delta;

        // Animasi Start Screen
        if (arcadeState == ArcadeState.START_SCREEN) {

            animationTime += delta;

            // Animasi teks berkedip
            blinkTimer += delta;

            if (blinkTimer >= 0.7f) {

                showText = !showText;
                blinkTimer -= 0.7f;
            }
        }
    }

    public void render(SpriteBatch batch, float delta) {

        handleInput();
        update(delta);

        // Gerakan foreground secara vertikal
        float offsetY = (float) Math.sin(time * 1.2f) * 10f;

        // Layer 1: Background
        batch.draw(
            background,
            0, 0,
            SCREEN_WIDTH,
            SCREEN_HEIGHT
        );

        // Layer 2: Konten layar arcade
        renderArcadeContent(batch, delta);

        // Layer 3: Arcade frame
        batch.draw(
            arcadeFrame,
            0, 0,
            SCREEN_WIDTH,
            SCREEN_HEIGHT
        );

        // Layer 4: Foreground statis
        batch.draw(
            foregroundStatic,
            0, 0,
            SCREEN_WIDTH,
            SCREEN_HEIGHT
        );

        // Layer 5: Foreground bergerak
        batch.draw(
            foregroundMoving,
            movingX,
            movingY + offsetY,
            movingWidth,
            movingHeight
        );
    }

    private void renderArcadeContent(
        SpriteBatch batch,
        float delta
    ) {

        if (arcadeState == ArcadeState.START_SCREEN) {

            // Ambil frame animasi Start Screen
            TextureRegion currentFrame =
                arcadeAnimation.getKeyFrame(animationTime);

            batch.draw(
                currentFrame,
                0, 0,
                SCREEN_WIDTH,
                SCREEN_HEIGHT
            );

            // Tampilkan tulisan berkedip
            renderStartPrompt(batch);

        } else {

            // Tampilkan animasi song selection
            songSelectionScreen.render(batch, delta);
        }
    }

    private void renderStartPrompt(SpriteBatch batch) {

        if (!showText) {
            return;
        }

        String prompt = "PRESS ANY KEY TO START";

        // Menghitung ukuran teks
        textLayout.setText(pixelFont, prompt);

        // Menempatkan teks di tengah layar arcade
        float promptX = textAreaX +
            (textAreaWidth - textLayout.width) / 2f;

        float promptY = 350f;

        pixelFont.setColor(Color.WHITE);

        pixelFont.draw(
            batch,
            prompt,
            promptX,
            promptY
        );
    }

    @Override
    public void dispose() {

        background.dispose();
        arcadeFrame.dispose();
        foregroundStatic.dispose();
        foregroundMoving.dispose();

        arcadeAnimationTexture.dispose();

        pixelFont.dispose();

        songSelectionScreen.dispose();
    }
}
