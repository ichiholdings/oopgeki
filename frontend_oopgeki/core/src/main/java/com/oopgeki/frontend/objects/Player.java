package com.oopgeki.frontend.objects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.oopgeki.frontend.systems.ScoreService;
import com.oopgeki.frontend.observers.GameObserver;
import com.oopgeki.frontend.systems.AssetManager;

import java.util.ArrayList;
import java.util.List;

/**
 * Playable character entity that emits HP change notifications to registered
 * {@link GameObserver}s and observes score updates from {@link ScoreService}.
 */
public class Player extends GameObject implements GameObserver {
    private final String name;
    private int hp;
    private final int maxHp;
    private long score;
    private static Texture whitePixel;
    private final List<GameObserver> observers = new ArrayList<>();

    private float x = 480f/2 - 50f/2;
    private float y = 30f;
    private final float width = 50f;
    private final float height = 50f;
    private float speed = 300f;

    public Player(String name) {
        this(name, 100, 0);
    }

    public Player(String name, int hp, long score) {
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.score = score;
        if (whitePixel == null && Gdx.gl != null) {
            Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pixmap.setColor(Color.WHITE);
            pixmap.fill();
            whitePixel = new Texture(pixmap);
            pixmap.dispose();
        }
    }

    public void addObserver(GameObserver observer) {
        if (observer != null && observer != this && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    public void removeObserver(GameObserver observer) {
        observers.remove(observer);
    }

    public void clearObservers() {
        observers.clear();
    }

    @Override
    public void render(SpriteBatch batch) {
        TextureRegion region = AssetManager.getInstance().getRegion("player");
        batch.setColor(Color.WHITE);
        batch.draw(region != null ? region : new TextureRegion(whitePixel), x, y, width, height);
    }

    public void move(float amount, float delta) {
        x += amount * speed * delta;
        float maxX = Math.max(0, com.badlogic.gdx.Gdx.graphics.getWidth() - width);
        x = Math.max(0, Math.min(x, maxX));
    }

    @Override
    public void update(float delta) { }

    public void takeDamage(int amount) {
        int clampedDamage = Math.max(0, amount);
        int updatedHp = Math.max(0, hp - clampedDamage);
        if (updatedHp != hp) {
            hp = updatedHp;
            notifyHpChanged();
        }
    }

    public void setHp(int hp) {
        int updatedHp = Math.max(0, Math.min(maxHp, hp));
        if (updatedHp != this.hp) {
            this.hp = updatedHp;
            notifyHpChanged();
        }
    }

    private void notifyHpChanged() {
        for (GameObserver observer : new ArrayList<>(observers)) {
            observer.onHpChanged(hp);
        }
    }

    @Override
    public void onScoreChanged(long newScore) {
        this.score = newScore;
    }

    @Override
    public void onHpChanged(int currentHp) {
        // Player is the source of its own HP state.
    }

    public boolean isDead() {
        return hp <= 0;
    }

    public Rectangle getHitbox() {
        return new Rectangle(x, y, width, height);
    }

    public long getScore() { return score; }
    public void setScore(long score) { this.score = score; }
    public int getHp() { return hp; }
    public int getMaxHp() { return maxHp; }
    public String getName() { return name; }
}
