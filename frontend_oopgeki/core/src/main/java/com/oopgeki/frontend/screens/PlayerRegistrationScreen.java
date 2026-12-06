package com.oopgeki.frontend.screens;

import com.oopgeki.frontend.audio.SoundEffectManager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.Disposable;

public class PlayerRegistrationScreen implements Disposable, PlayerRegistrationActions {

    private static final int MAX_USERNAME_LENGTH = 12;

    private final Preferences preferences;
    private final GlyphLayout layout = new GlyphLayout();
    private BitmapFont pixelFont;
    private final SoundEffectManager soundEffectManager;

    private String username = "";
    private boolean showError = false;

    private Runnable onBackToStartScreen;

    public void setOnBackToStartScreen(Runnable callback) {
        this.onBackToStartScreen = callback;
    }

    public PlayerRegistrationScreen(SoundEffectManager soundEffectManager) {
        this.soundEffectManager = soundEffectManager;
        preferences = Gdx.app.getPreferences("oopgeki-player");

        // Mengambil username yang pernah disimpan
        username = preferences.getString("username", "");

        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/PressStart2P-Regular.ttf")
            );

        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
            new FreeTypeFontGenerator.FreeTypeFontParameter();

        parameter.size = 12;
        parameter.color = Color.WHITE;
        parameter.minFilter = Texture.TextureFilter.Nearest;
        parameter.magFilter = Texture.TextureFilter.Nearest;

        pixelFont = generator.generateFont(parameter);

        generator.dispose();
    }

    public String handleInput() {

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            if (onBackToStartScreen != null) {
                onBackToStartScreen.run();
            }
            return null;
        }

        // Menghapus karakter terakhir
        if (Gdx.input.isKeyJustPressed(Input.Keys.BACKSPACE)) {
            if (!username.isEmpty()) {
                username = username.substring(0, username.length() - 1);
                soundEffectManager.playLevelOpen();
            }
            showError = false;
        }

        // Input huruf A-Z
        for (int key = Input.Keys.A; key <= Input.Keys.Z; key++) {
            if (Gdx.input.isKeyJustPressed(key)
                && username.length() < MAX_USERNAME_LENGTH) {

                username += Input.Keys.toString(key);
                soundEffectManager.playMenuMove();
                showError = false;
            }
        }

        // Input angka 0-9
        int[] numberKeys = {
            Input.Keys.NUM_0, Input.Keys.NUM_1,
            Input.Keys.NUM_2, Input.Keys.NUM_3,
            Input.Keys.NUM_4, Input.Keys.NUM_5,
            Input.Keys.NUM_6, Input.Keys.NUM_7,
            Input.Keys.NUM_8, Input.Keys.NUM_9
        };

        for (int key : numberKeys) {
            if (Gdx.input.isKeyJustPressed(key)
                && username.length() < MAX_USERNAME_LENGTH) {

                username += Input.Keys.toString(key);
                soundEffectManager.playMenuMove();
                showError = false;
            }
        }

        // Konfirmasi username
        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)) {

            username = username.trim();

            if (username.isEmpty()) {
                showError = true;
                return null;
            }

            // Menyimpan username
            preferences.putString("username", username);
            preferences.flush();

            return username;
        }

        return null;
    }

    public void render(SpriteBatch batch) {

        // Heading
        pixelFont.setColor(Color.valueOf("14224D"));
        drawCentered(batch, "PLAYER REGISTRATION", 235f, 470f, 1f);

        // Instruksi
        drawCentered(batch, "ENTER YOUR USERNAME", 235f, 420f, 0.8f);

        // Username
        pixelFont.setColor(Color.valueOf("6C147C"));
        String displayedName = username.isEmpty() ? "_" : username + "_";
        drawCentered(batch, displayedName, 235f, 375f, 1.25f);

        // Batas karakter dan format username
        pixelFont.setColor(Color.valueOf("14224D"));
        drawCentered(batch, "MAX 12 CHARACTERS", 235f, 330f, 0.5f);
        drawCentered(batch, "A-Z / 0-9", 235f, 300f, 0.6f);

        // Pesan error
        if (showError) {
            pixelFont.setColor(Color.RED);
            drawCentered(batch, "USERNAME REQUIRED", 235f, 265f, 0.5f);
        }

        // Petunjuk kontrol
        pixelFont.setColor(Color.valueOf("14224D"));
        drawCentered(batch, "ENTER : CONFIRM", 235f, 220f, 0.6f);
        drawCentered(batch, "BACKSPACE : DELETE", 235f, 195f, 0.5f);
        drawCentered(batch, "ESC : BACK", 235f, 170f, 0.5f);

        pixelFont.setColor(Color.WHITE);
    }

    private void drawCentered(
        SpriteBatch batch,
        String text,
        float centerX,
        float y,
        float scale
    ) {
        pixelFont.getData().setScale(scale);
        layout.setText(pixelFont, text);

        pixelFont.draw(
            batch,
            text,
            centerX - layout.width / 2f,
            y
        );

        pixelFont.getData().setScale(1f);
    }

    @Override
    public void clearError() {
        showError = false;
    }

    @Override
    public void dispose() {
        pixelFont.dispose();
    }
}
