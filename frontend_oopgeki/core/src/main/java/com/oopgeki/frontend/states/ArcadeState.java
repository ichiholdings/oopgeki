package com.oopgeki.frontend.states;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public interface ArcadeState extends ScreenState {
    default void handleInput() {}

    void update(float delta);

    void renderScreen(SpriteBatch batch, float delta);

    default void renderOverlay(SpriteBatch batch) {}
}
