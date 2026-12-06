package com.oopgeki.frontend.screens;

import com.oopgeki.frontend.audio.SoundEffectManager;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.utils.Disposable;

public class CharacterGuideScreen implements Disposable, CharacterGuideActions {

    private Texture character;
    private Texture pixel;
    private BitmapFont font;

    private SoundEffectManager soundEffectManager;

    private float animationTime = 0f;
    private Runnable onContinue;

    private int currentPage = 0;

    private final String[][] guidePages = {
        {
            "PRO TIP!",
            "Welcome to OPUGEKI!",
            "Let's learn the basics."
        },
        {
            "WATCH THE NOTES",
            "Notes fall from the top.",
            "Follow their lane carefully."
        },
        {
            "HIT THE NOTES",
            "Press D, F, J, or K",
            "when notes reach the line."
        },
        {
            "STAY IN CONTROL",
            "Avoid incoming obstacles.",
            "Good luck and have fun!"
        }
    };

    public CharacterGuideScreen(SoundEffectManager soundEffectManager) {

        this.soundEffectManager = soundEffectManager;

        character = new Texture(
            Gdx.files.internal("characters/character.png")
        );

        Pixmap pixmap = new Pixmap(
            1, 1, Pixmap.Format.RGBA8888
        );

        pixmap.setColor(Color.WHITE);
        pixmap.fill();

        pixel = new Texture(pixmap);
        pixmap.dispose();

        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/PressStart2P-Regular.ttf")
            );

        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
            new FreeTypeFontGenerator.FreeTypeFontParameter();

        parameter.size = 8;
        parameter.color = Color.WHITE;
        parameter.magFilter = Texture.TextureFilter.Nearest;
        parameter.minFilter = Texture.TextureFilter.Nearest;

        font = generator.generateFont(parameter);
        generator.dispose();
    }

    public void setOnContinue(Runnable callback) {
        onContinue = callback;
    }

    @Override
    public void reset() {
        currentPage = 0;
        animationTime = 0f;
    }

    @Override
    public void update(float delta) {

        animationTime += delta;

        if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
            || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {

            // SFX setiap kali melanjutkan dialog
            if (soundEffectManager != null) {
                soundEffectManager.playMenuMove();
            }

            if (currentPage < guidePages.length - 1) {
                currentPage++;
            } else {
                if (onContinue != null) {
                    onContinue.run();
                }
            }
        }
    }

    @Override
    public void render(SpriteBatch batch) {

        float panelY = 28f;
        float panelHeight = 116f;

        float characterX = 18f;
        float characterWidth = 104f;

        float dialogX = 132f;
        float dialogWidth = 330f;

        // Animasi karakter
        float characterY =
            panelY + 18f + (float) Math.sin(animationTime * 5f) * 3f;

        // Frame karakter
        drawRect(
            batch,
            characterX,
            panelY,
            characterWidth,
            panelHeight,
            Color.BLACK
        );

        drawRect(
            batch,
            characterX + 3f,
            panelY + 3f,
            characterWidth - 6f,
            panelHeight - 6f,
            Color.WHITE
        );

        drawRect(
            batch,
            characterX + 6f,
            panelY + 6f,
            characterWidth - 12f,
            panelHeight - 12f,
            Color.valueOf("25213A")
        );

        // Karakter
        batch.draw(
            character,
            characterX + 16f,
            characterY,
            72f,
            72f
        );

        // Kotak dialog
        drawRect(
            batch,
            dialogX,
            panelY,
            dialogWidth,
            panelHeight,
            Color.BLACK
        );

        drawRect(
            batch,
            dialogX + 3f,
            panelY + 3f,
            dialogWidth - 6f,
            panelHeight - 6f,
            Color.WHITE
        );

        drawRect(
            batch,
            dialogX + 6f,
            panelY + 6f,
            dialogWidth - 12f,
            panelHeight - 12f,
            Color.valueOf("25213A")
        );

        // Judul dialog
        font.setColor(Color.YELLOW);

        font.draw(
            batch,
            guidePages[currentPage][0],
            dialogX + 17f,
            panelY + 91f
        );

        // Isi dialog
        font.setColor(Color.WHITE);

        font.draw(
            batch,
            guidePages[currentPage][1],
            dialogX + 17f,
            panelY + 66f
        );

        font.draw(
            batch,
            guidePages[currentPage][2],
            dialogX + 17f,
            panelY + 48f
        );

        // Petunjuk tombol
        font.setColor(Color.YELLOW);

        String prompt =
            currentPage == guidePages.length - 1
                ? "ENTER TO START"
                : "ENTER TO CONTINUE";

        font.draw(
            batch,
            prompt,
            dialogX + 17f,
            panelY + 23f
        );

        batch.setColor(Color.WHITE);
    }

    private void drawRect(
        SpriteBatch batch,
        float x,
        float y,
        float width,
        float height,
        Color color
    ) {
        batch.setColor(color);
        batch.draw(pixel, x, y, width, height);
        batch.setColor(Color.WHITE);
    }

    @Override
    public void dispose() {
        character.dispose();
        pixel.dispose();
        font.dispose();
    }
}
