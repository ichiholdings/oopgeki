package com.oopgeki.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.utils.ScreenUtils;
import com.oopgeki.frontend.commands.Command;
import com.oopgeki.frontend.commands.InputHandler;
import com.oopgeki.frontend.systems.SoundManager;

import com.oopgeki.frontend.screens.StartScreen;
import com.oopgeki.frontend.audio.BackgroundMusicManager;
import com.oopgeki.frontend.audio.SoundEffectManager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class Main extends ApplicationAdapter {
    private static final int LANE_COUNT = 4;
    private static final float HIT_LINE_Y = 50f;
    private static final float HIT_ZONE_HEIGHT = 100f;

    private SpriteBatch batch;
    private ShapeRenderer shapeRenderer;
    private BitmapFont font;
    private List<GameObject> entities;
    private StartScreen startScreen;
    private BackgroundMusicManager backgroundMusicManager;
    private SoundEffectManager soundEffectManager;
    private InputHandler inputHandler;
    private Player player;
    private ScoreService scoreService;
    private final Random random = new Random();

    private float spawnTimer;
    private float spawnInterval = 0.5f;
    private final float obstacleHeight = 100f;

    private void spawnObstacleAndNote() {
        float laneWidth = Gdx.graphics.getWidth() / (float) LANE_COUNT;
        int lane = random.nextInt(LANE_COUNT);
        float x = lane * laneWidth;

        // Both objects fill the lane exactly, matching the vertical guide lines.
        entities.add(new Obstacle("Obstacle", x, Gdx.graphics.getHeight(),
            laneWidth, obstacleHeight));
        entities.add(new Notes(1, x, Gdx.graphics.getHeight() + 180f,
            laneWidth, 80f, 400f));
    }

    @Override
    public void create() {
        batch = new SpriteBatch();

        // Inisialisasi audio manager
        backgroundMusicManager = new BackgroundMusicManager();
        soundEffectManager = new SoundEffectManager();

        // Mengirim kedua audio manager ke Start Screen
        startScreen = new StartScreen(
            backgroundMusicManager,
            soundEffectManager
        );

        shapeRenderer = new ShapeRenderer();
        font = new BitmapFont();
        inputHandler = new InputHandler();
        entities = new ArrayList<>();
        scoreService = new ScoreService(0);

        entities.add(new Player("Reimu Hakurei"));
        entities.add(new Obstacle("Antek-Antek Asing", 100, 430, 30f, 50f));
        entities.add(new Obstacle("Antek-Antek Asing", 180, 400, 30f, 50f));
        entities.add(new Obstacle("Antek-Antek Asing", 270, 450, 30f, 50f));

        // Memainkan main BGM
        backgroundMusicManager.play();
    }

    @Override
    public void render() {
        ScreenUtils.clear(0, 0, 0, 1);

        batch.begin();

        startScreen.render(batch, Gdx.graphics.getDeltaTime());
        player = new Player("Reimu Hakurei");
        entities.add(player);

        SoundManager.getInstance().init();
        SoundManager.getInstance().playBGM();
    }

    private void processNoteInput() {
        if (!Gdx.input.isKeyJustPressed(Input.Keys.Q)) return;

        Rectangle hitZone = new Rectangle(
            0,
            HIT_LINE_Y - HIT_ZONE_HEIGHT / 2f,
            Gdx.graphics.getWidth(),
            HIT_ZONE_HEIGHT
        );

        for (GameObject entity : entities) {
            if (entity instanceof Notes note && !note.hasScored()) {

                Rectangle noteBox = note.getHitbox();

                if (noteBox.overlaps(hitZone)) {

                    float overlapHeight = Math.min(noteBox.y + noteBox.height, hitZone.y + hitZone.height) - Math.max(noteBox.y, hitZone.y);

                    long points;

                    if (overlapHeight >= noteBox.height) {
                        points = 3;
                    } else if (overlapHeight >= 40f) {
                        points = 2;
                    } else {
                        points = 1;
                    }

                    scoreService.noteHit(points);

                    note.setScored((int) points);

                    SoundManager.getInstance().playItemPickup();

                    break;
                }
            }
        }
    }


    private void updateEntities(float delta) {
        for (GameObject entity : entities) entity.update();

        // Keep collided obstacles visible, but deduct only once per obstacle.
        Iterator<GameObject> iterator = entities.iterator();
        while (iterator.hasNext()) {
            GameObject entity = iterator.next();

            entity.update();

            if (entity instanceof Notes note) {
                if (note.isFadeComplete()) {
                    iterator.remove();
                }
            } else if (entity.isOutOfBounds()) {
                iterator.remove();
            }
        }
    }

    private void renderLaneGuides() {
        float screenWidth = Gdx.graphics.getWidth();
        float screenHeight = Gdx.graphics.getHeight();
        float laneWidth = screenWidth / LANE_COUNT;

        shapeRenderer.begin(ShapeRenderer.ShapeType.Line);
        shapeRenderer.setColor(0.35f, 0.35f, 0.42f, 1f);

        // Vertical separators show the eight note lanes.
        for (int i = 1; i < LANE_COUNT; i++) {
            float x = i * laneWidth;
            shapeRenderer.line(x, 0, x, screenHeight);
        }

        // Horizontal target line and a small hit window show when to press Q.
        shapeRenderer.setColor(Color.YELLOW);
        shapeRenderer.line(0, HIT_LINE_Y, screenWidth, HIT_LINE_Y);
        shapeRenderer.line(0, HIT_LINE_Y - HIT_ZONE_HEIGHT / 2f, screenWidth, HIT_LINE_Y - HIT_ZONE_HEIGHT / 2f);
        shapeRenderer.line(0, HIT_LINE_Y + HIT_ZONE_HEIGHT / 2f, screenWidth, HIT_LINE_Y + HIT_ZONE_HEIGHT / 2f);
        shapeRenderer.end();
    }

    @Override
    public void render() {
        float delta = Gdx.graphics.getDeltaTime();

        List<Command> commands = inputHandler.handleInput(delta);
        for (Command command : commands) command.execute(player, delta);

        spawnTimer += delta;
        if (spawnTimer >= spawnInterval) {
            spawnObstacleAndNote();
            spawnTimer -= spawnInterval;
        }

        updateEntities(delta);
        processNoteInput();

        ScreenUtils.clear(0.08f, 0.08f, 0.12f, 1f);
        renderLaneGuides();

        batch.begin();
        for (GameObject entity : entities) entity.render(batch);

        font.setColor(Color.WHITE);
        font.draw(batch, "Score: " + scoreService.getScore(), 15f, Gdx.graphics.getHeight() - 15f);
        batch.end();
    }

    @Override
    public void dispose() {
        startScreen.dispose();
        batch.dispose();

        backgroundMusicManager.dispose();
        soundEffectManager.dispose();
        if (batch != null) batch.dispose();
        if (shapeRenderer != null) shapeRenderer.dispose();
        if (font != null) font.dispose();
        SoundManager.getInstance().dispose();
    }
}
