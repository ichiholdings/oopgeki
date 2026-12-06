package com.oopgeki.frontend.states;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * State inside the arcade cabinet flow (start menu, player registration,
 * song selection, difficulty selection, ready confirmation, and transition).
 */
public interface ArcadeState extends ScreenState {
    default void handleInput() {}

    void update(float delta);

    void renderScreen(SpriteBatch batch, float delta);

    default void renderOverlay(SpriteBatch batch) {}
}
