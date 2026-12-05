package com.oopgeki.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.oopgeki.frontend.audio.BackgroundMusicManager;
import com.oopgeki.frontend.audio.SoundEffectManager;
import com.oopgeki.frontend.chart.BulletEvent;
import com.oopgeki.frontend.chart.Chart;
import com.oopgeki.frontend.chart.ChartEvent;
import com.oopgeki.frontend.chart.ChartException;
import com.oopgeki.frontend.chart.ChartLibrary;
import com.oopgeki.frontend.chart.ChartRuntime;
import com.oopgeki.frontend.chart.NoteEvent;
import com.oopgeki.frontend.commands.Command;
import com.oopgeki.frontend.commands.InputHandler;
import com.oopgeki.frontend.screens.ArcadeState;
import com.oopgeki.frontend.screens.StartScreen;
import com.oopgeki.frontend.systems.SoundManager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Main extends ApplicationAdapter {
    private static final int LANE_COUNT = 4;
    private static final float HIT_LINE_Y = 50f;
    private static final float HIT_ZONE_HEIGHT = 100f;
    private static final float PLAYER_Y = 50f;
    private static final float NOTE_LANE_MARGIN = 8f;
    private static final float BULLET_WIDTH = 18f;
    private static final float BULLET_HEIGHT = 48f;

    private static final float PERFECT_WINDOW = 0.06f;
    private static final float GOOD_WINDOW = 0.12f;
    private static final float HIT_WINDOW = 0.18f;
    private static final float START_COUNTDOWN_SECONDS = 2f;

    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;
    private List<GameObject> entities;
    private InputHandler inputHandler;
    private Player player;
    private ScoreService scoreService;

    private ChartLibrary chartLibrary;
    private Chart chart;
    private ChartRuntime chartRuntime;

    private StartScreen startScreen;
    private BackgroundMusicManager backgroundMusicManager;
    private SoundEffectManager soundEffectManager;
    private ArcadeState currentScreen = ArcadeState.START_SCREEN;

    private boolean useMusicClock;
    private float fallbackSongTime;
    private float lastSongTime;
    private boolean waitingToStart = true;
    private float startCountdown;
    private boolean chartFinished;
    private boolean gameOver;
    private String statusText = "";

    private void loadChartLibrary() {
        try {
            chartLibrary = ChartLibrary.discover();
            for (ChartException error : chartLibrary.errors) {
                Gdx.app.error("Charts", error.getMessage());
            }
            if (chartLibrary.charts.size == 0) {
                statusText = "No playable charts found.";
                Gdx.app.error("Charts", "No playable charts found.");
            } else {
                chart = chartLibrary.charts.first();
            }
        } catch (RuntimeException error) {
            statusText = "Chart library error: " + error.getMessage();
            Gdx.app.error("Charts", error.getMessage());
        }
    }

    private void prepareChart() {
        entities.clear();
        scoreService = new ScoreService(0);

        player = new Player("Reimu Hakurei");
        entities.add(player);

        chartFinished = false;
        gameOver = false;
        waitingToStart = true;
        startCountdown = 0f;
        useMusicClock = false;
        SoundManager.getInstance().stopMusic();

        if (chart == null) {
            chartRuntime = null;
            return;
        }

        statusText = "";

        float noteSpawnY = Gdx.graphics.getHeight() + 120f;
        float bulletSpawnY = Gdx.graphics.getHeight() + 20f;
        chartRuntime = new ChartRuntime(chart, noteSpawnY, HIT_LINE_Y, bulletSpawnY, PLAYER_Y);

        fallbackSongTime = -chart.offset;
        lastSongTime = fallbackSongTime;
    }

    /**
     * Starts the silent pre-roll. The chart clock runs from two seconds before
     * the first beat so early notes can fall into view, then the song starts
     * exactly when the chart clock reaches its start.
     */
    private void beginCountdown() {
        if (chart == null) return;
        startCountdown = START_COUNTDOWN_SECONDS;
        fallbackSongTime = -chart.offset - START_COUNTDOWN_SECONDS;
        lastSongTime = fallbackSongTime;
    }

    private void startPlayback() {
        if (chart == null) {
            waitingToStart = false;
            return;
        }

        waitingToStart = false;

        SoundManager sound = SoundManager.getInstance();
        sound.loadMusic("chart", chart.audio);
        useMusicClock = sound.playMusic("chart", 0.8f, false);

        if (!useMusicClock) {
            statusText = "Audio missing, using silent clock: " + chart.audio;
            Gdx.app.error("Charts", statusText);
        }
    }

    private Chart selectChart(String songTitle, String difficulty) {
        if (chartLibrary == null || chartLibrary.charts.size == 0) {
            return null;
        }
        for (Chart candidate : chartLibrary.charts) {
            if (candidate.title != null && candidate.title.equalsIgnoreCase(songTitle)
                    && candidate.difficulty != null && candidate.difficulty.equalsIgnoreCase(difficulty)) {
                return candidate;
            }
        }
        for (Chart candidate : chartLibrary.charts) {
            if (candidate.title != null && candidate.title.equalsIgnoreCase(songTitle)) {
                return candidate;
            }
        }
        for (Chart candidate : chartLibrary.charts) {
            if (candidate.difficulty != null && candidate.difficulty.equalsIgnoreCase(difficulty)) {
                return candidate;
            }
        }
        return chartLibrary.charts.first();
    }

    private void enterSelectedLevel() {
        chart = selectChart(startScreen.getSelectedSongTitle(), startScreen.getSelectedDifficulty());
        currentScreen = ArcadeState.GAMEPLAY;
        prepareChart();
        beginCountdown();
    }

    private void returnToStartScreen() {
        SoundManager.getInstance().stopMusic();
        entities.clear();
        startScreen.reset();
        currentScreen = ArcadeState.START_SCREEN;
    }

    @Override
    public void create() {
        batch = new SpriteBatch();
        shapeRenderer = new ShapeRenderer();
        font = new BitmapFont();
        inputHandler = new InputHandler();
        entities = new ArrayList<>();

        SoundManager.getInstance().init();
        loadChartLibrary();

        backgroundMusicManager = new BackgroundMusicManager();
        soundEffectManager = new SoundEffectManager();
        startScreen = new StartScreen(backgroundMusicManager, soundEffectManager);
        startScreen.setOnLevelEnter(this::enterSelectedLevel);
        backgroundMusicManager.play();
        currentScreen = ArcadeState.START_SCREEN;
    }

    private float noteSpawnY() {
        return Gdx.graphics.getHeight() + 120f;
    }

    private float bulletSpawnY() {
        return Gdx.graphics.getHeight() + 20f;
    }

    private float currentSongTime(float delta) {
        if (chart == null) {
            return 0f;
        }

        float time;
        if (useMusicClock) {
            SoundManager sound = SoundManager.getInstance();
            if (sound.isMusicPlaying()) {
                time = sound.getMusicPosition() - chart.offset;
            } else {
                // Keep progressing if the audio device stalls or the song ends early.
                time = lastSongTime + delta;
            }
        } else {
            fallbackSongTime += delta;
            time = fallbackSongTime;
        }

        lastSongTime = time;
        return time;
    }

    private void spawnChartEvents(float songTime) {
        if (chartRuntime == null) return;

        Array<ChartEvent> due = chartRuntime.advance(songTime);
        for (ChartEvent event : due) {
            if (event instanceof NoteEvent note) {
                spawnNote(note, songTime);
            } else if (event instanceof BulletEvent bullet) {
                spawnBullet(bullet, songTime);
            }
        }
    }

    private void spawnNote(NoteEvent event, float songTime) {
        float hitTime = chart.secondsOf(event.beat);
        if (hitTime < songTime - HIT_WINDOW) {
            return;
        }

        float laneWidth = Gdx.graphics.getWidth() / (float) LANE_COUNT;
        float noteWidth = Math.max(1f, laneWidth - NOTE_LANE_MARGIN * 2f);
        float x = event.lane.column * laneWidth + NOTE_LANE_MARGIN;

        float y = HIT_LINE_Y + (hitTime - songTime) * chart.noteSpeed;
        y = Math.min(y, noteSpawnY());

        entities.add(new Notes(1, event.lane, hitTime, x, y,
            noteWidth, 80f, chart.noteSpeed));
    }

    private void spawnBullet(BulletEvent event, float songTime) {
        float speed = event.speed == null ? chart.bulletSpeed : event.speed;
        int damage = event.damage == null ? chart.bulletDamage : event.damage;
        float hitTime = chart.secondsOf(event.beat);
        if (hitTime < songTime - 0.25f) {
            return;
        }

        float x = event.x - BULLET_WIDTH / 2f;
        x = Math.max(0f, Math.min(x, Gdx.graphics.getWidth() - BULLET_WIDTH));

        float y = PLAYER_Y + (hitTime - songTime) * speed;
        y = Math.min(y, bulletSpawnY());

        entities.add(new Obstacle("Bullet", x, y, BULLET_WIDTH, BULLET_HEIGHT, speed, damage));
    }

    private void processNoteInput(float songTime) {
        for (int lane = 0; lane < LANE_COUNT; lane++) {
            if (!inputHandler.isLaneKeyJustPressed(lane)) continue;

            Notes best = null;
            float bestDifference = Float.MAX_VALUE;

            for (GameObject entity : entities) {
                if (!(entity instanceof Notes note) || note.hasScored()) continue;
                if (note.getLane().column != lane) continue;

                float difference = Math.abs(songTime - note.getHitTimeSeconds());
                if (difference <= HIT_WINDOW && difference < bestDifference) {
                    best = note;
                    bestDifference = difference;
                }
            }

            if (best == null) continue;

            int points;
            if (bestDifference <= PERFECT_WINDOW) {
                points = 3;
            } else if (bestDifference <= GOOD_WINDOW) {
                points = 2;
            } else {
                points = 1;
            }

            scoreService.noteHit(points);
            best.setScored(points);
            SoundManager.getInstance().playItemPickup();
        }
    }

    private void processBulletCollisions() {
        if (player.isDead()) return;

        for (GameObject entity : entities) {
            if (!(entity instanceof Obstacle bullet) || bullet.hasHitPlayer()) continue;
            if (!bullet.getHitbox().overlaps(player.getHitbox())) continue;

            bullet.setHitPlayer(true);
            player.takeDamage(bullet.getDamage());
            scoreService.obstacleHit();
            SoundManager.getInstance().playItemPickup();

            if (player.isDead()) break;
        }
    }

    private void updateEntities(float delta) {
        for (GameObject entity : entities) {
            entity.update(delta);
        }
    }

    private void cleanupEntities(float songTime) {
        Iterator<GameObject> iterator = entities.iterator();
        while (iterator.hasNext()) {
            GameObject entity = iterator.next();

            if (entity instanceof Notes note) {
                if (note.isFadeComplete() || note.isMissed(songTime) || note.isOutOfBounds()) {
                    iterator.remove();
                }
            } else if (entity instanceof Obstacle obstacle && obstacle.hasHitPlayer()) {
                iterator.remove();
            } else if (entity.isOutOfBounds()) {
                iterator.remove();
            }
        }
    }

    private void finishChart() {
        chartFinished = true;
        statusText = "CLEAR!  Press R to restart or ESC for menu.";
        SoundManager.getInstance().stopMusic();
    }

    private void finishGame() {
        gameOver = true;
        statusText = "GAME OVER  Press R to restart or ESC for menu.";
        SoundManager.getInstance().stopMusic();
    }

    private void renderLaneGuides() {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        float laneWidth = screenWidth / LANE_COUNT;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0.35f, 0.35f, 0.42f, 1f);

        for (int i = 1; i < LANE_COUNT; i++) {
            float x = i * laneWidth;
            shapeRenderer.line(x, 0, x, screenHeight);
        }

        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.line(0, HIT_LINE_Y, screenWidth, HIT_LINE_Y);
        shapeRenderer.line(0, HIT_LINE_Y - HIT_ZONE_HEIGHT / 2f, screenWidth, HIT_LINE_Y - HIT_ZONE_HEIGHT / 2f);
        shapeRenderer.line(0, HIT_LINE_Y + HIT_ZONE_HEIGHT / 2f, screenWidth, HIT_LINE_Y + HIT_ZONE_HEIGHT / 2f);
        shapeRenderer.end();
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

        if (Gdx.input.isKeyJustPressed(Input.Keys.ESCAPE)) {
            returnToStartScreen();
            return;
        }

        if (waitingToStart) {
            if (chart != null) {
                if (startCountdown > 0f) {
                    startCountdown -= delta;
                    if (startCountdown <= 0f) {
                        startCountdown = 0f;
                        startPlayback();
                    }
                } else if (Gdx.input.isKeyJustPressed(Input.Keys.ENTER)
                    || Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
                    beginCountdown();
                }
            }
        } else if (Gdx.input.isKeyJustPressed(Input.Keys.R) && (gameOver || chartFinished)) {
            prepareChart();
            beginCountdown();
        }

        // Gameplay runs during the pre-roll too, so notes are already falling
        // when the song begins.
        if (!waitingToStart || startCountdown > 0f) {
            List<Command> commands = inputHandler.handleInput(delta);
            for (Command command : commands) command.execute(player, delta);

            float songTime = currentSongTime(delta);

            if (!gameOver && !chartFinished) {
                spawnChartEvents(songTime);
                updateEntities(delta);
                processNoteInput(songTime);
                processBulletCollisions();
                cleanupEntities(songTime);

                if (player.isDead()) {
                    finishGame();
                } else if (chartRuntime != null && chartRuntime.isFinished(songTime)) {
                    finishChart();
                }
            }
        }

        ScreenUtils.clear(0.08f, 0.08f, 0.12f, 1f);
        renderLaneGuides();

        batch.begin();
        for (GameObject entity : entities) entity.render(batch);

        font.setColor(Color.WHITE);
        if (chart != null) {
            font.draw(batch, chart.title + "  [" + chart.difficulty + "]  " + (int) chart.bpm + " BPM",
                15f, Gdx.graphics.getHeight() - 15f);
        }
        font.draw(batch, "Score: " + scoreService.getScore()
                + "   HP: " + player.getHp() + "/" + player.getMaxHp(),
            15f, Gdx.graphics.getHeight() - 40f);
        font.draw(batch, "Hit: D F J K    Move: S/L or arrows", 15f, Gdx.graphics.getHeight() - 65f);

        if (waitingToStart && chart != null) {
            font.setColor(Color.YELLOW);
            String startMessage = startCountdown > 0f
                ? "Starting in " + (int) Math.ceil(startCountdown) + "..."
                : "Press ENTER to start";
            font.draw(batch, startMessage, 15f, Gdx.graphics.getHeight() / 2f + 20f);
        }

        if (!statusText.isEmpty()) {
            font.setColor(Color.YELLOW);
            font.draw(batch, statusText, 15f, 150f);
        }
        batch.end();
    }

    @Override
    public void dispose() {
        if (startScreen != null) startScreen.dispose();
        if (backgroundMusicManager != null) backgroundMusicManager.dispose();
        if (soundEffectManager != null) soundEffectManager.dispose();
        if (batch != null) batch.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
        if (font != null) font.dispose();
        SoundManager.getInstance().dispose();
    }
}
