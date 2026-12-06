package com.oopgeki.frontend.screens;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.utils.ScreenUtils;
import com.oopgeki.frontend.audio.BackgroundMusicManager;
import com.oopgeki.frontend.audio.SoundEffectManager;
import com.oopgeki.frontend.chart.Chart;
import com.oopgeki.frontend.chart.ChartLibrary;
import com.oopgeki.frontend.states.ArcadeAudio;
import com.oopgeki.frontend.states.ArcadeContext;
import com.oopgeki.frontend.states.ArcadeState;
import com.oopgeki.frontend.states.ArcadeTransitionState;
import com.oopgeki.frontend.states.DifficultySelectionState;
import com.oopgeki.frontend.states.GameState;
import com.oopgeki.frontend.states.PlayerRegistrationState;
import com.oopgeki.frontend.states.ReadyScreenState;
import com.oopgeki.frontend.states.SongSelectionState;
import com.oopgeki.frontend.states.StartMenuState;
import com.oopgeki.frontend.states.StateMachine;

import java.util.function.Consumer;

/**
 * Arcade cabinet host acting as both a top-level {@link GameState} and the
 * {@link ArcadeContext} managing transitions between menu {@link ArcadeState}s.
 */
public class StartScreen implements GameState, ArcadeContext, Disposable {

    private static final int SCREEN_WIDTH = 480;
    private static final int SCREEN_HEIGHT = 800;

    // Texture layer arcade
    private Texture background;
    private Texture arcadeFrame;
    private Texture foregroundStatic;
    private Texture foregroundMoving;

    // Animasi foreground
    private float time = 0f;
    private float lastDelta = 0f;
    private final float movingX = 0f;
    private final float movingY = 0f;
    private final float movingWidth = 480f;
    private final float movingHeight = 800f;

    private final ArcadeAudio audio;
    private final StateMachine<ArcadeState> stateMachine = new StateMachine<>();

    private final SongSelectionScreen songSelectionScreen;
    private final PlayerRegistrationScreen playerRegistrationScreen;
    private final ArcadeTransition arcadeTransition;

    private final StartMenuState startMenuState;
    private final PlayerRegistrationState playerRegistrationState;
    private final SongSelectionState songSelectionState;
    private final DifficultySelectionState difficultySelectionState;
    private final ReadyScreenState readyScreenState;
    private final ArcadeTransitionState arcadeTransitionState;

    private Consumer<String> onPlayerRegistered;
    private Runnable onLevelEnter;

    public StartScreen(
        BackgroundMusicManager backgroundMusicManager,
        SoundEffectManager soundEffectManager
    ) {
        this(backgroundMusicManager, soundEffectManager, ChartLibrary.discover());
    }

    public StartScreen(
        BackgroundMusicManager backgroundMusicManager,
        SoundEffectManager soundEffectManager,
        ChartLibrary chartLibrary
    ) {
        this.audio = ArcadeAudio.fromManagers(backgroundMusicManager, soundEffectManager);

        loadTextures();

        arcadeTransition = new ArcadeTransition();
        playerRegistrationScreen = new PlayerRegistrationScreen(soundEffectManager);
        songSelectionScreen = new SongSelectionScreen(chartLibrary);

        startMenuState = new StartMenuState(this, audio);
        playerRegistrationState = new PlayerRegistrationState(
            this, audio, playerRegistrationScreen, songSelectionScreen
        );
        songSelectionState = new SongSelectionState(this, audio, songSelectionScreen);
        difficultySelectionState = new DifficultySelectionState(this, audio, songSelectionScreen);
        readyScreenState = new ReadyScreenState(this, audio, songSelectionScreen);
        arcadeTransitionState = new ArcadeTransitionState(this, audio, arcadeTransition);

        playerRegistrationScreen.setOnBackToStartScreen(() -> {
            audio.playMenuMove();
            songSelectionScreen.resetSelection();
            showStartMenu();
        });
    }

    private void loadTextures() {
        background = new Texture(
            Gdx.files.internal("sprites/start_screen/background.png")
        );
        arcadeFrame = new Texture(
            Gdx.files.internal("sprites/start_screen/arcade_frame.png")
        );
        foregroundStatic = new Texture(
            Gdx.files.internal("sprites/start_screen/foreground_static.png")
        );
        foregroundMoving = new Texture(
            Gdx.files.internal("sprites/start_screen/foreground_moving.png")
        );
    }

    @Override
    public void enter() {
        reset();
    }

    @Override
    public void exit() {
        songSelectionScreen.stopPreview();
        ArcadeState current = stateMachine.getCurrentState();
        if (current != null) {
            current.exit();
        }
    }

    @Override
    public void update(float delta) {
        lastDelta = delta;
        time += delta;

        ArcadeState active = stateMachine.getCurrentState();
        if (active != null) {
            active.handleInput();
        }
        active = stateMachine.getCurrentState();
        if (active != null) {
            active.update(delta);
        }
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer, BitmapFont font) {
        ScreenUtils.clear(0, 0, 0, 1);
        batch.begin();
        renderCabinet(batch, lastDelta);
        batch.end();
    }

    private void renderCabinet(SpriteBatch batch, float delta) {
        // Gerakan foreground secara vertikal
        float offsetY = (float) Math.sin(time * 1.2f) * 10f;

        ArcadeState current = stateMachine.getCurrentState();

        // Layer 1: Background
        batch.draw(background, 0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        // Layer 2: Konten layar arcade
        if (current != null) {
            current.renderScreen(batch, delta);
        }

        // Layer 3: Arcade frame
        batch.draw(arcadeFrame, 0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        // Layer 4: Foreground statis
        batch.draw(foregroundStatic, 0, 0, SCREEN_WIDTH, SCREEN_HEIGHT);

        // Layer 5: Foreground bergerak
        batch.draw(
            foregroundMoving,
            movingX,
            movingY + offsetY,
            movingWidth,
            movingHeight
        );

        // Layer 6: Arcade Focus Blackout
        if (current != null) {
            current.renderOverlay(batch);
        }
    }

    @Override
    public void showStartMenu() {
        stateMachine.transitionTo(startMenuState);
    }

    @Override
    public void showPlayerRegistration() {
        stateMachine.transitionTo(playerRegistrationState);
    }

    @Override
    public void showSongSelection() {
        stateMachine.transitionTo(songSelectionState);
    }

    @Override
    public void showDifficultySelection() {
        stateMachine.transitionTo(difficultySelectionState);
    }

    @Override
    public void showReadyScreen() {
        stateMachine.transitionTo(readyScreenState);
    }

    @Override
    public void showArcadeTransition() {
        stateMachine.transitionTo(arcadeTransitionState);
    }

    @Override
    public void onPlayerRegistered(String username) {
        if (onPlayerRegistered != null) {
            onPlayerRegistered.accept(username);
        }
    }

    @Override
    public void enterGameplay() {
        if (onLevelEnter != null) {
            onLevelEnter.run();
        }
    }

    public void setOnPlayerRegistered(Consumer<String> callback) {
        this.onPlayerRegistered = callback;
    }

    public void setOnLevelEnter(Runnable onLevelEnter) {
        this.onLevelEnter = onLevelEnter;
    }

    public Chart getSelectedChart() {
        return songSelectionScreen.getSelectedChart();
    }

    public String getSelectedSongTitle() {
        return songSelectionScreen.getSelectedSongTitle();
    }

    public String getSelectedDifficulty() {
        return songSelectionScreen.getSelectedDifficulty();
    }

    public ArcadeState getCurrentArcadeState() {
        return stateMachine.getCurrentState();
    }

    public void reset() {
        arcadeTransition.reset();
        songSelectionScreen.resetSelection();
        stateMachine.resetTo(startMenuState);
    }

    @Override
    public void dispose() {
        background.dispose();
        arcadeFrame.dispose();
        foregroundStatic.dispose();
        foregroundMoving.dispose();

        startMenuState.dispose();
        songSelectionScreen.dispose();
        playerRegistrationScreen.dispose();
        arcadeTransition.dispose();
    }
}
