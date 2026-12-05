package com.oopgeki.frontend;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.oopgeki.frontend.systems.AssetManager;

public class Player extends GameObject {
    private final String name;
    private int hp;
    private final int maxHp;
    private long score;
    private static Texture whitePixel;

    private float x = 30f;
    private float y = 50f;
    private final float width = 20f;
    private final float height = 20f;
    private float speed = 300f;

    public Player(String name) {
        this(name, 100, 0);
    }

    public Player(String name, int hp, long score) {
        this.name = name;
        this.hp = hp;
        this.maxHp = hp;
        this.score = score;
        if (whitePixel == null) {
            Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pixmap.setColor(Color.WHITE);
            pixmap.fill();
            whitePixel = new Texture(pixmap);
            pixmap.dispose();
        }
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
        hp = Math.max(0, hp - Math.max(0, amount));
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
