package com.oopgeki.frontend.objects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.oopgeki.frontend.systems.AssetManager;

public class Obstacle extends GameObject {
    private String name;
    private float speed;
    private int damage;
    private boolean hitPlayer;
    private boolean destroyed;
    private static Texture whitePixel;

    public Obstacle() {
        ensureWhitePixel();
    }

    public Obstacle(String name) {
        this(name, 160, 430, 30f, 100f, 400f, 10);
    }

    public Obstacle(String name, float x, float y, float width, float height) {
        this(name, x, y, width, height, 400f, 10);
    }

    public Obstacle(String name, float x, float y, float width, float height, float speed, int damage) {
        ensureWhitePixel();
        init(name, x, y, width, height, speed, damage);
    }

    private static void ensureWhitePixel() {
        if (whitePixel == null && Gdx.gl != null) {
            Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pixmap.setColor(Color.WHITE);
            pixmap.fill();
            whitePixel = new Texture(pixmap);
            pixmap.dispose();
        }
    }

    public void init(String name, float x, float y, float width, float height, float speed, int damage) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.damage = damage;
        this.hitPlayer = false;
        this.destroyed = false;
    }

    public void destroy() {
        this.destroyed = true;
        this.hitPlayer = false;
        this.name = null;
    }

    public boolean isDestroyed() {
        return destroyed;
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
