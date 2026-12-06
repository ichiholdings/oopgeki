package com.oopgeki.frontend.objects;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Rectangle;
import com.oopgeki.frontend.chart.Lane;
import com.oopgeki.frontend.systems.AssetManager;

public class Notes extends GameObject {

    private int score;
    private float speed;
    private Lane lane;
    private float hitTimeSeconds;
    private float missWindowSeconds = 0.18f;

    private static Texture whitePixel;

    // Scoring and animation
    private boolean scored = false;
    private int scoredPoints = 0;

    private float alpha = 1f;
    private float fadeTimer = 0f;
    private final float fadeDuration = 0.35f;

    private Color noteColor = Color.WHITE;
    private boolean destroyed = false;

    public Notes() {
        ensureWhitePixel();
    }

    public Notes(int score, Lane lane, float hitTimeSeconds, float x, float y,
                 float width, float height, float speed) {
        ensureWhitePixel();
        init(score, lane, hitTimeSeconds, x, y, width, height, speed);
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

    public void init(int score, Lane lane, float hitTimeSeconds, float x, float y,
                     float width, float height, float speed) {
        this.score = score;
        this.lane = lane;
        this.hitTimeSeconds = hitTimeSeconds;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.speed = speed;
        this.scored = false;
        this.scoredPoints = 0;
        this.alpha = 1f;
        this.fadeTimer = 0f;
        this.noteColor = Color.WHITE;
        this.destroyed = false;
    }

    public void destroy() {
        this.destroyed = true;
        this.lane = null;
        this.scored = false;
        this.scoredPoints = 0;
        this.alpha = 1f;
        this.fadeTimer = 0f;
        this.noteColor = Color.WHITE;
    }

    public boolean isDestroyed() {
        return destroyed;
    }

    @Override
    public void update(float delta) {

        if (!scored) {
            // Normal falling movement
            y -= speed * delta;
        } else {
            // Fade animation after scoring
            fadeTimer += delta;

            alpha = Math.max(
                0f,
                1f - (fadeTimer / fadeDuration)
            );
        }
    }

    @Override
    public void render(SpriteBatch batch) {
        TextureRegion region = AssetManager.getInstance().getRegion("notes");
        batch.setColor(noteColor.r, noteColor.g, noteColor.b, alpha);

        if (region != null) {
            batch.draw(region, x, y, width, height);
        } else {
            batch.draw(whitePixel, x, y, width, height);
        }

        batch.setColor(Color.WHITE);
    }

    // Called when the note is successfully hit
    public void setScored(int points) {

        if (scored) return;

        scored = true;
        scoredPoints = points;

        // Select color based on score
        switch (points) {
            case 3:
                noteColor = Color.YELLOW;
                break;

            case 2:
                noteColor = Color.GREEN;
                break;

            case 1:
            default:
                noteColor = Color.CYAN;
                break;
        }

        // Start fade animation
        fadeTimer = 0f;
        alpha = 1f;
    }

    public boolean hasScored() {
        return scored;
    }

    public boolean isFadeComplete() {
        return scored && alpha <= 0f;
    }

    public boolean isMissed(float songTimeSeconds) {
        return !scored && songTimeSeconds > hitTimeSeconds + missWindowSeconds;
    }

    public int getScoredPoints() {
        return scoredPoints;
    }

    public Rectangle getHitbox() {
        return new Rectangle(x, y, width, height);
    }

    @Override
    public boolean isOutOfBounds() {
        return y + height < 0;
    }

    public int getScore() { return score; }
    public Lane getLane() { return lane; }
    public float getHitTimeSeconds() { return hitTimeSeconds; }
    public float getX() { return x; }
    public float getY() { return y; }
    public float getWidth() { return width; }
    public float getHeight() { return height; }
    public float getSpeed() { return speed; }

    public void setScore(int score) { this.score = score; }
    public void setX(float x) { this.x = x; }
    public void setY(float y) { this.y = y; }
    public void setWidth(float width) { this.width = width; }
    public void setHeight(float height) { this.height = height; }
    public void setSpeed(float speed) { this.speed = speed; }
}
