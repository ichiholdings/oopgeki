package com.oopgeki.frontend;

import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.oopgeki.frontend.systems.AssetManager;

public class Obstacle extends GameObject {
    private final String name;
    private float speed;
    private final int damage;
    private boolean hitPlayer;
    private static Texture whitePixel;

    public Obstacle(String name) {
        this(name, 160, 430, 30f, 100f, 400f, 10);
    }

    public Obstacle(String name, float x, float y, float width, float height) {
        this(name, x, y, width, height, 400f, 10);
    }

    public Obstacle(String name, float x, float y, float width, float height, float speed, int damage) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.damage = damage;
        if (whitePixel == null) {
            Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pixmap.setColor(Color.WHITE);
            pixmap.fill();
            whitePixel = new Texture(pixmap);
            pixmap.dispose();
        }
    }

    @Override
    public void update(float delta) {
        y -= speed * delta;
    }

    @Override
    public void render(SpriteBatch batch) {
        TextureRegion region = AssetManager.getInstance().getRegion("bullet");
        if (region != null) {
            batch.setColor(Color.WHITE);
            batch.draw(region, x, y, width, height);
        } else {
            batch.setColor(Color.WHITE);
            batch.draw(whitePixel, x, y, width, height);
        }
    }

    @Override
    public boolean isOutOfBounds() {
        return y + height < 0;
    }

    public Rectangle getHitbox() {
        return new Rectangle(x, y, width, height);
    }

    public String getName() { return name; }
    public float getSpeed() { return speed; }
    public int getDamage() { return damage; }
    public boolean hasHitPlayer() { return hitPlayer; }

    public void setSpeed(float speed) { this.speed = speed; }
    public void setHitPlayer(boolean hitPlayer) { this.hitPlayer = hitPlayer; }
}
