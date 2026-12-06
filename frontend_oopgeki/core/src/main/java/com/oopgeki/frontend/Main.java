package com.oopgeki.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.oopgeki.frontend.audio.BackgroundMusicManager;
import com.oopgeki.frontend.audio.ChartMusicManager;
import com.oopgeki.frontend.audio.SoundEffectManager;
import com.oopgeki.frontend.chart.ChartException;
import com.oopgeki.frontend.chart.ChartLibrary;
import com.oopgeki.frontend.network.ScoreboardFacade;
import com.oopgeki.frontend.screens.CharacterGuideScreen;
import com.oopgeki.frontend.screens.StartScreen;
import com.oopgeki.frontend.states.CharacterGuideState;
import com.oopgeki.frontend.states.GameState;
import com.oopgeki.frontend.states.GameplayState;
import com.oopgeki.frontend.states.StateMachine;
import com.oopgeki.frontend.systems.AssetManager;
import com.oopgeki.frontend.systems.StageFacade;

public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;

    private ChartLibrary chartLibrary;
    private StageFacade stageFacade;
    private ScoreboardFacade scoreboard;

    private StartScreen startScreen;
    private CharacterGuideScreen characterGuideScreen;
    private CharacterGuideState characterGuideState;
    private GameplayState gameplayState;
    private final StateMachine<GameState> stateMachine = new StateMachine<>();

    private BackgroundMusicManager backgroundMusicManager;
    private SoundEffectManager soundEffectManager;
    private ChartMusicManager chartMusicManager;

    @Override
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font = new BitmapFont();

        String playerName = resolvePlayerName();
        scoreboard = new ScoreboardFacade();
        scoreboard.checkHealth(healthy -> {
            if (healthy) {
                System.out.println("[Oopgeki] Backend connected!");
            } else {
                System.out.println("[Oopgeki] Backend unavailable!");
            }
        });

        AssetManager.getInstance().init();

        backgroundMusicManager = new BackgroundMusicManager();
        soundEffectManager = new SoundEffectManager();
        chartMusicManager = new ChartMusicManager();

        stageFacade = new StageFacade(
            scoreboard,
            playerName,
            soundEffectManager,
            chartMusicManager,
            () -> stateMachine.transitionTo(startScreen)
        );
        loadChartLibrary();

        startScreen = new StartScreen(backgroundMusicManager, soundEffectManager, chartLibrary);
        characterGuideScreen = new CharacterGuideScreen(soundEffectManager);

        characterGuideState = new CharacterGuideState(
            stageFacade,
            characterGuideScreen,
            startScreen::getSelectedChart
        );
        gameplayState = new GameplayState(stageFacade);

        startScreen.setOnPlayerRegistered(stageFacade::setPlayerName);
        startScreen.setOnLevelEnter(() -> stateMachine.transitionTo(characterGuideState));
        characterGuideScreen.setOnContinue(() -> stateMachine.transitionTo(gameplayState));

        stateMachine.transitionTo(startScreen);
    }

    private void loadChartLibrary() {
        try {
            chartLibrary = ChartLibrary.discover();
            for (ChartException error : chartLibrary.errors) {
                Gdx.app.error("Charts", error.getMessage());
            }
            if (chartLibrary.charts.size == 0) {
                stageFacade.setStatusText("No playable charts found.");
                Gdx.app.error("Charts", "No playable charts found.");
            }
        } catch (RuntimeException error) {
            stageFacade.setStatusText("Chart library error: " + error.getMessage());
            Gdx.app.error("Charts", error.getMessage());
        }
    }

    private static String resolvePlayerName() {
        String prop = System.getProperty("oopgeki.playerName");
        if (prop != null && !prop.isBlank()) {
            return prop.trim();
        }
        String env = System.getenv("OOPGEKI_PLAYER_NAME");
        if (env != null && !env.isBlank()) {
            return env.trim();
        }
        return "Reimu Hakurei";
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        GameState current = stateMachine.getCurrentState();
        if (current != null) {
            current.update(delta);
        }

        GameState activeAfterUpdate = stateMachine.getCurrentState();
        if (activeAfterUpdate != null) {
            activeAfterUpdate.render(batch, shapeRenderer, font);
        }
    }

    @Override
    public void dispose() {
        if (startScreen != null) startScreen.dispose();
        if (backgroundMusicManager != null) backgroundMusicManager.dispose();
        if (soundEffectManager != null) soundEffectManager.dispose();
        if (chartMusicManager != null) chartMusicManager.dispose();
        if (characterGuideScreen != null) characterGuideScreen.dispose();
        if (batch != null) batch.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
        if (font != null) font.dispose();

        AssetManager.getInstance().dispose();
    }
}
