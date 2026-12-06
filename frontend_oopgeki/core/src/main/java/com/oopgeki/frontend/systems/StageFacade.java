
package com.oopgeki.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.Array;
import com.badlogic.gdx.utils.ScreenUtils;
import com.oopgeki.frontend.objects.GameObject;
import com.oopgeki.frontend.objects.Player;
import com.oopgeki.frontend.audio.ChartMusicManager;
import com.oopgeki.frontend.audio.SoundEffectManager;
import com.oopgeki.frontend.chart.BulletEvent;
import com.oopgeki.frontend.chart.Chart;
import com.oopgeki.frontend.chart.ChartEvent;
import com.oopgeki.frontend.chart.ChartRuntime;
import com.oopgeki.frontend.chart.NoteEvent;
import com.oopgeki.frontend.commands.Command;
import com.oopgeki.frontend.commands.InputHandler;
import com.oopgeki.frontend.network.ScoreEntry;
import com.oopgeki.frontend.network.ScoreboardFacade;
import com.oopgeki.frontend.observers.AudioObserver;
import com.oopgeki.frontend.observers.GameObserver;
import com.oopgeki.frontend.observers.HudObserver;
import com.oopgeki.frontend.observers.ScoreboardObserver;

import java.util.ArrayList;
import java.util.List;

/**
 * Facade encapsulating gameplay subsystems: chart scheduling, entity pooling,
 * command-based input, collision mediation, scoring, and observer updates.
 */
public class StageFacade {
    private static final int LANE_COUNT = 4;
    private static final float HIT_LINE_Y = 50f;
    private static final float NOTE_HEIGHT = 80f;
    private static final float HIT_ZONE_MARGIN = 10f;
    private static final float HIT_ZONE_HEIGHT = NOTE_HEIGHT + HIT_ZONE_MARGIN * 2f;
    private static final float NOTE_MISS_WINDOW = 0.18f;
    private static final float PLAYER_Y = 50f;
    private static final float NOTE_LANE_MARGIN = 8f;
    private static final float NOTE_HEIGHT = 80f;
    private static final float BULLET_WIDTH = 18f;
    private static final float BULLET_HEIGHT = 48f;
    private static final float START_COUNTDOWN_SECONDS = 2f;
    private static final int LEADERBOARD_LIMIT = 5;

    private final List<GameObject> entities = new ArrayList<>();
    private final Pool poolManager = new Pool();
    private final CollisionReferee collisionReferee = new CollisionReferee();
    private final ScoreService scoreService = new ScoreService();
    private final HudObserver hudObserver = new HudObserver();
    private final ChartMusicManager chartMusicManager;
    private final AudioObserver audioObserver;
    private final ScoreboardObserver scoreboardObserver;
    private final InputHandler inputHandler;
    private final GameObserver gameOverObserver;

    private Player player;
    private String playerName;
    private Chart chart;
    private ChartRuntime chartRuntime;

    private boolean active;
    private boolean useMusicClock;
    private float fallbackSongTime;
    private float lastSongTime;
    private boolean waitingToStart = true;
    private float startCountdown;
    private boolean chartFinished;
    private boolean gameOver;
    private String statusText = "";

    public StageFacade(
        ScoreboardFacade scoreboard,
        String playerName,
        SoundEffectManager soundEffectManager,
        ChartMusicManager chartMusicManager,
        Runnable onReturnToMenu
    ) {
        this(
            scoreboard,
            playerName,
            chartMusicManager,
            new AudioObserver(soundEffectManager, chartMusicManager),
            onReturnToMenu
        );
    }

    public StageFacade(
        ScoreboardFacade scoreboard,
        String playerName,
        AudioObserver audioObserver,
        Runnable onReturnToMenu
    ) {
        this(scoreboard, playerName, new ChartMusicManager(), audioObserver, onReturnToMenu);
    }

    public StageFacade(
        ScoreboardFacade scoreboard,
        String playerName,
        ChartMusicManager chartMusicManager,
        AudioObserver audioObserver,
        Runnable onReturnToMenu
    ) {
        this.playerName = playerName;
        this.chartMusicManager = chartMusicManager;
        this.audioObserver = audioObserver;
        this.scoreboardObserver = new ScoreboardObserver(scoreboard, playerName, LEADERBOARD_LIMIT);
        this.gameOverObserver = new GameObserver() {
            @Override
            public void onScoreChanged(long newScore) {}

            @Override
            public void onHpChanged(int currentHp) {
                if (currentHp <= 0 && !gameOver && !chartFinished) {
                    finishGame();
                }
            }
        };

        scoreService.addObserver(hudObserver);
        scoreService.addObserver(audioObserver);
        scoreService.addObserver(scoreboardObserver);

        this.inputHandler = new InputHandler(
            () -> player,
            this::judgeLane,
            this::beginCountdown,
            this::restart,
            () -> {
                stop();
                if (onReturnToMenu != null) {
                    onReturnToMenu.run();
                }
            }
        );
    }

    public void setPlayerName(String playerName) {
        this.playerName = playerName;
        scoreboardObserver.setPlayerName(playerName);
    }

    public void setStatusText(String statusText) {
        this.statusText = statusText == null ? "" : statusText;
    }

    public void loadChart(Chart chart) {
        this.chart = chart;
        this.active = true;

        entities.clear();
        poolManager.clearNotes();
        poolManager.clearBullets();

        if (player != null) {
            scoreService.removeObserver(player);
            player.clearObservers();
        }

        player = new Player(playerName);
        entities.add(player);

        scoreService.addObserver(player);
        player.addObserver(hudObserver);
        player.addObserver(audioObserver);
        player.addObserver(gameOverObserver);

        scoreService.reset();

        chartFinished = false;
        gameOver = false;
        waitingToStart = true;
        startCountdown = 0f;
        useMusicClock = false;
        if (chartMusicManager != null) {
            chartMusicManager.stop();
        }

        if (chart == null) {
            chartRuntime = null;
            return;
        }

        statusText = "";
        scoreService.notifyGameStarted(chart.title, player.getMaxHp());

        chartRuntime = new ChartRuntime(chart, noteSpawnY(), noteHitY(), bulletSpawnY(), PLAYER_Y);
        fallbackSongTime = 0f;
        lastSongTime = fallbackSongTime;
    }

    /**
     * Starts the silent pre-roll. The chart clock runs from two seconds before
     * the start of the audio so early notes fall into view before playback begins.
     */
    public void beginCountdown() {
        if (chart == null) return;
        startCountdown = START_COUNTDOWN_SECONDS;
        fallbackSongTime = -START_COUNTDOWN_SECONDS;
        lastSongTime = fallbackSongTime;
    }

    public void restart() {
        loadChart(chart);
        beginCountdown();
    }

    public void stop() {
        active = false;
        if (chartMusicManager != null) {
            chartMusicManager.stop();
        }
        entities.clear();
        poolManager.clearNotes();
        poolManager.clearBullets();
    }

    public void update(float delta) {
        if (!active) {
            return;
        }

        if (waitingToStart && chart != null && startCountdown > 0f) {
            startCountdown -= delta;
            if (startCountdown <= 0f) {
                startCountdown = 0f;
                startPlayback();
            }
        }

        boolean canStartManually = waitingToStart && startCountdown <= 0f && chart != null;
        boolean canRestart = !waitingToStart && (gameOver || chartFinished);
        executeCommands(inputHandler.pollControlCommands(canStartManually, canRestart));
        if (!active) {
            return;
        }

        if (!waitingToStart || startCountdown > 0f) {
            if (!gameOver && !chartFinished) {
                hudObserver.update(delta);
                executeCommands(inputHandler.pollMovementCommands(delta));

                float songTime = currentSongTime(delta);
                spawnChartEvents(songTime);
                updateEntities(delta);
                executeCommands(inputHandler.pollLaneCommands());
                collisionReferee.resolveCollisions(player, poolManager, scoreService, songTime);
                cleanupEntities(songTime);

                if (!gameOver && chartRuntime != null && chartRuntime.isFinished(songTime)) {
                    finishChart();
                }
            }
        }
    }

    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer, BitmapFont font) {
        ScreenUtils.clear(0.08f, 0.08f, 0.12f, 1f);
        renderLaneGuides(shapeRenderer);

        batch.begin();
        for (GameObject entity : entities) {
            entity.render(batch);
        }
        poolManager.render(batch);
        renderHud(batch, font);
        batch.end();
    }

    private void renderLaneGuides(ShapeRenderer shapeRenderer) {
        float width = screenWidth();
        float height = screenHeight();
        float laneWidth = width / LANE_COUNT;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0.35f, 0.35f, 0.42f, 1f);

        for (int i = 1; i < LANE_COUNT; i++) {
            float x = i * laneWidth;
            shapeRenderer.line(x, 0, x, height);
        }
        shapeRenderer.end();

        shapeRenderer.begin(ShapeRenderer.ShapeType.Filled);
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.rect(0, 20, 480f, HIT_ZONE_HEIGHT);
        shapeRenderer.end();
    }

    private void renderHud(SpriteBatch batch, BitmapFont font) {
        float height = screenHeight();
        font.setColor(Color.WHITE);
        if (chart != null) {
            font.draw(batch, chart.title + "  [" + chart.difficulty + "]  " + (int) chart.bpm + " BPM",
                15f, height - 15f);
        }
        font.draw(batch, "Score: " + hudObserver.getScore()
                + "   HP: " + hudObserver.getHp() + "/" + hudObserver.getMaxHp()
                + "   Combo: " + hudObserver.getCombo(),
            15f, height - 40f);
        font.draw(batch, "Hit: D F J K    Move: S/L or arrows", 15f, height - 65f);

        if (hudObserver.hasActiveFeedback()) {
            font.setColor(Color.CYAN);
            font.draw(batch, hudObserver.getLastFeedback(), 15f, height - 90f);
        }

        if (waitingToStart && chart != null) {
            font.setColor(Color.YELLOW);
            String startMessage = startCountdown > 0f
                ? "Starting in " + (int) Math.ceil(startCountdown) + "..."
                : "Press ENTER to start";
            font.draw(batch, startMessage, 15f, height / 2f + 20f);
        }

        String displayStatus = !hudObserver.getStatusText().isEmpty()
            ? hudObserver.getStatusText()
            : statusText;
        if (!displayStatus.isEmpty()) {
            font.setColor(Color.YELLOW);
            font.draw(batch, displayStatus, 15f, 150f);
        }

        String leaderboardStatus = scoreboardObserver.getLeaderboardStatus();
        if ((chartFinished || gameOver) && !leaderboardStatus.isEmpty()) {
            float y = height - 115f;
            font.setColor(Color.CYAN);
            font.draw(batch, leaderboardStatus, 15f, y);
            y -= 24f;
            font.setColor(Color.WHITE);
            List<ScoreEntry> leaderboard = scoreboardObserver.getLeaderboard();
            for (int i = 0; i < leaderboard.size(); i++) {
                ScoreEntry entry = leaderboard.get(i);
                font.draw(
                    batch,
                    "#" + (i + 1)
                        + "  " + entry.getPlayerName()
                        + "  -  " + entry.getPoint(),
                    15f,
                    y
                );
                y -= 22f;
            }
        }
    }

    private void startPlayback() {
        if (chart == null) {
            waitingToStart = false;
            return;
        }

        waitingToStart = false;
        useMusicClock = chartMusicManager != null && chartMusicManager.play(chart.audio, 0.8f, false);

        if (!useMusicClock) {
            statusText = "Audio missing, using silent clock: " + chart.audio;
            if (Gdx.app != null) {
                Gdx.app.error("Charts", statusText);
            }
        }
    }

    private float screenWidth() {
        return Gdx.graphics != null ? Gdx.graphics.getWidth() : 480f;
    }

    private float screenHeight() {
        return Gdx.graphics != null ? Gdx.graphics.getHeight() : 800f;
    }

    private float noteSpawnY() {
        return screenHeight() + 120f;
    }

    private float noteHitY() {
        return HIT_LINE_Y - NOTE_HEIGHT / 2f;
    }

    private float bulletSpawnY() {
        return screenHeight() + 20f;
    }

    private float currentSongTime(float delta) {
        if (chart == null) {
            return 0f;
        }

        float time;
        if (useMusicClock && chartMusicManager != null) {
            if (chartMusicManager.isPlaying()) {
                time = chartMusicManager.getPosition();
            } else {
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
        if (hitTime < songTime - NOTE_MISS_WINDOW) {
            return;
        }

        float laneWidth = screenWidth() / LANE_COUNT;
        float noteWidth = Math.max(1f, laneWidth - NOTE_LANE_MARGIN * 2f);
        float x = event.lane.column * laneWidth + NOTE_LANE_MARGIN;

        float y = noteHitY() + (hitTime - songTime) * chart.noteSpeed;
        y = Math.min(y, noteSpawnY());

        poolManager.spawnNotes(1, event.lane, hitTime, x, y, noteWidth, NOTE_HEIGHT, chart.noteSpeed);
    }

    private void spawnBullet(BulletEvent event, float songTime) {
        float speed = event.speed == null ? chart.bulletSpeed : event.speed;
        int damage = event.damage == null ? chart.bulletDamage : event.damage;
        float hitTime = chart.secondsOf(event.beat);
        if (hitTime < songTime - 0.25f) {
            return;
        }

        float x = event.x - BULLET_WIDTH / 2f;
        x = Math.max(0f, Math.min(x, screenWidth() - BULLET_WIDTH));

        float y = PLAYER_Y + (hitTime - songTime) * speed;
        y = Math.min(y, bulletSpawnY());

        poolManager.spawnBullet("Bullet", x, y, BULLET_WIDTH, BULLET_HEIGHT, speed, damage);
    }

    /**
     * Creates the hit-zone rectangle using exactly the same position and
     * dimensions as the rectangle rendered in renderLaneGuides().
     */
    private Rectangle getHitZone() {
        return new Rectangle(0f, 20f, 480f, HIT_ZONE_HEIGHT);
    }

    private void judgeLane(int lane) {
        collisionReferee.judgeLane(lane, getHitZone(), poolManager, scoreService);
    }

    private void executeCommands(List<Command> commands) {
        for (Command command : commands) {
            command.execute();
        }
    }

    private void updateEntities(float delta) {
        for (GameObject entity : entities) {
            entity.update(delta);
        }
        poolManager.update(delta);
    }

    private void cleanupEntities(float songTime) {
        poolManager.cleanup(songTime);
        entities.removeIf(GameObject::isOutOfBounds);
    }

    private void finishChart() {
        if (chartFinished || gameOver) return;
        chartFinished = true;
        scoreService.notifyGameFinished(true);
    }

    private void finishGame() {
        if (gameOver || chartFinished) return;
        gameOver = true;
        scoreService.notifyGameFinished(false);
    }

    public boolean isGameOver() {
        return gameOver;
    }

    public boolean isChartFinished() {
        return chartFinished;
    }

    public boolean isWaitingToStart() {
        return waitingToStart;
    }

    public long getScore() {
        return scoreService.getScore();
    }

    public Player getPlayer() {
        return player;
    }

    public ScoreService getScoreService() {
        return scoreService;
    }

    public HudObserver getHudObserver() {
        return hudObserver;
    }

    public ScoreboardObserver getScoreboardObserver() {
        return scoreboardObserver;
    }
}
