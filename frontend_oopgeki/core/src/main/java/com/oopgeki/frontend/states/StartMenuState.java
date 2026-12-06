package com.oopgeki.frontend.states;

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
import com.oopgeki.frontend.commands.Command;
import com.oopgeki.frontend.commands.KeySource;

/**
 * Initial arcade attract/title state displaying the animated cabinet screen
 * and blinking "PRESS ANY KEY TO START" prompt.
 */
public class StartMenuState implements ArcadeState, Disposable {

    public interface Renderer extends Disposable {
        void render(SpriteBatch batch, float animationTime, boolean showPrompt);
    }

    private static final int SCREEN_WIDTH = 480;
    private static final int SCREEN_HEIGHT = 800;
    private static final float BLINK_INTERVAL = 0.7f;

    private final ArcadeContext context;
    private final ArcadeAudio audio;
    private final KeySource keys;
    private final Renderer renderer;
    private final Command startCommand;

    private float animationTime = 0f;
    private float blinkTimer = 0f;
    private boolean showText = true;

    public StartMenuState(ArcadeContext context, ArcadeAudio audio) {
        this(context, audio, KeySource.GDX, new LibGdxRenderer());
    }

    StartMenuState(
        ArcadeContext context,
        ArcadeAudio audio,
        KeySource keys,
        Renderer renderer
    ) {
        this.context = context;
        this.audio = audio;
        this.keys = keys == null ? KeySource.GDX : keys;
        this.renderer = renderer;
        this.startCommand = () -> {
            this.audio.playMenuMove();
            this.context.showPlayerRegistration();
        };
    }

    @Override
    public void enter() {
        animationTime = 0f;
        blinkTimer = 0f;
        showText = true;
        audio.playMenuBgm(0.5f);
    }

    @Override
    public void handleInput() {
        if (keys.isKeyJustPressed(Input.Keys.ANY_KEY)) {
            startCommand.execute();
        }
    }

    @Override
    public void update(float delta) {
        animationTime += delta;
        blinkTimer += delta;

        if (blinkTimer >= BLINK_INTERVAL) {
            showText = !showText;
            blinkTimer -= BLINK_INTERVAL;
        }
    }

    @Override
    public void renderScreen(SpriteBatch batch, float delta) {
        if (renderer != null) {
            renderer.render(batch, animationTime, showText);
        }
    }

    @Override
    public void dispose() {
        if (renderer != null) {
            renderer.dispose();
        }
    }

    private static final class LibGdxRenderer implements Renderer {
        private static final float TEXT_AREA_X = 65f;
        private static final float TEXT_AREA_WIDTH = 350f;
        private static final float PROMPT_Y = 350f;

        private final Texture arcadeAnimationTexture;
        private final Animation<TextureRegion> arcadeAnimation;
        private final BitmapFont pixelFont;
        private final GlyphLayout textLayout = new GlyphLayout();

        private LibGdxRenderer() {
            arcadeAnimationTexture = new Texture(
                Gdx.files.internal("sprites/start_screen/arcade_animation.png")
            );

            TextureRegion[][] regions = TextureRegion.split(
                arcadeAnimationTexture,
                SCREEN_WIDTH,
                SCREEN_HEIGHT
            );
            TextureRegion[] frames = new TextureRegion[91];
            int index = 0;
            for (int row = 0; row < 7; row++) {
                for (int col = 0; col < 13; col++) {
                    frames[index++] = regions[row][col];
                }
            }

            arcadeAnimation = new Animation<>(6.06f / 91f, frames);
            arcadeAnimation.setPlayMode(Animation.PlayMode.LOOP);

            FreeTypeFontGenerator generator = new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/PressStart2P-Regular.ttf")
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

        @Override
        public void render(SpriteBatch batch, float animationTime, boolean showPrompt) {
            TextureRegion currentFrame = arcadeAnimation.getKeyFrame(animationTime);
            batch.draw(currentFrame, 0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

            if (!showPrompt) {
                return;
            }

            String prompt = "PRESS ANY KEY TO START";
            textLayout.setText(pixelFont, prompt);
            float promptX = TEXT_AREA_X + (TEXT_AREA_WIDTH - textLayout.width) / 2f;
            pixelFont.setColor(Color.WHITE);
            pixelFont.draw(batch, prompt, promptX, PROMPT_Y);
        }

        @Override
        public void dispose() {
            arcadeAnimationTexture.dispose();
            pixelFont.dispose();
        }
    }
}
