package com.oopgeki.frontend.objects;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public abstract class GameObject {
    protected float x, y;
    protected float width, height;

    public abstract void update(float delta);
    public abstract void render(SpriteBatch batch);

    public boolean isOutOfBounds() {
        return false;
    }
}
