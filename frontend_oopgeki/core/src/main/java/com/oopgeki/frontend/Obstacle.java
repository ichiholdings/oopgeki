package com.oopgeki.frontend;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Rectangle;

public class Obstacle extends GameObject {
    private final String name;
    private float speed = 400f;
    private boolean hitPlayer;
    private static Texture whitePixel;

    public Obstacle(String name) {
        this(name, 160, 430, 30f, 100f);
    }

    public Obstacle(String name, float x, float y, float width, float height) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        if (whitePixel == null) {
            Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
            pixmap.setColor(Color.WHITE);
            pixmap.fill();
            whitePixel = new Texture(pixmap);
            pixmap.dispose();
        }
    }

    @Override
    public void update() {
        y -= speed * Gdx.graphics.getDeltaTime();
    }

    @Override
    public void render(SpriteBatch batch) {
        batch.setColor(Color.RED);
        batch.draw(whitePixel, x, y, width, height);
        batch.setColor(Color.WHITE);
    }

    @Override
    public boolean isOutOfBounds() {
        return y + height < 0;
    }

    public Rectangle getHitbox() {
        return new Rectangle(x, y, width, height);
    }

    public boolean hasHitPlayer() { return hitPlayer; }

    public void setHitPlayer(boolean hitPlayer) { this.hitPlayer = hitPlayer; }
}
