package com.oopgeki.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.utils.ScreenUtils;
import com.oopgeki.frontend.audio.BackgroundMusicManager;
import com.oopgeki.frontend.audio.ChartMusicManager;
import com.oopgeki.frontend.audio.SoundEffectManager;
import com.oopgeki.frontend.chart.ChartException;
import com.oopgeki.frontend.chart.ChartLibrary;
import com.oopgeki.frontend.network.ScoreboardFacade;
import com.oopgeki.frontend.screens.ArcadeState;
import com.oopgeki.frontend.screens.CharacterGuideScreen;
import com.oopgeki.frontend.screens.StartScreen;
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
    private boolean showingCharacterGuide = false;
    private BackgroundMusicManager backgroundMusicManager;
    private SoundEffectManager soundEffectManager;
    private ChartMusicManager chartMusicManager;
    private ArcadeState currentScreen = ArcadeState.START_SCREEN;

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
            this::returnToStartScreen
        );
        loadChartLibrary();

        startScreen = new StartScreen(backgroundMusicManager, soundEffectManager, chartLibrary);

        characterGuideScreen = new CharacterGuideScreen(soundEffectManager);
        characterGuideScreen.setOnContinue(() -> {
            showingCharacterGuide = false;
            stageFacade.beginCountdown();
        });

        startScreen.setOnPlayerRegistered(stageFacade::setPlayerName);
        startScreen.setOnLevelEnter(this::enterSelectedLevel);

        backgroundMusicManager.play();
        currentScreen = ArcadeState.START_SCREEN;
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

    private void enterSelectedLevel() {
        currentScreen = ArcadeState.GAMEPLAY;
        stageFacade.loadChart(startScreen.getSelectedChart());
        characterGuideScreen.reset();
        showingCharacterGuide = true;
    }

    private void returnToStartScreen() {
        showingCharacterGuide = false;
        startScreen.reset();
        currentScreen = ArcadeState.START_SCREEN;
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

        if (currentScreen == ArcadeState.START_SCREEN) {
            ScreenUtils.clear(0, 0, 0, 1);
            batch.begin();
            startScreen.render(batch, delta);
            batch.end();
            return;
        }

        if (!showingCharacterGuide) {
            stageFacade.update(delta);
            if (currentScreen != ArcadeState.GAMEPLAY) {
                return;
            }
        }

        stageFacade.render(batch, shapeRenderer, font);

        if (showingCharacterGuide) {
            characterGuideScreen.update(delta);
            batch.begin();
            characterGuideScreen.render(batch);
            batch.end();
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
