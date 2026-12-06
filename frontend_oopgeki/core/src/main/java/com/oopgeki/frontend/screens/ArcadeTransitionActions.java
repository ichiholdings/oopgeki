package com.oopgeki.frontend.screens;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public interface ArcadeTransitionActions {
    void start();

    void reset();

    void update(float delta);

    boolean isFinished();

    void render(SpriteBatch batch);

    void renderScreenEffect(SpriteBatch batch);
}
