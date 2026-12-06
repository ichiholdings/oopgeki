package com.oopgeki.frontend.screens;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * View/input contract for the player registration arcade screen.
 */
public interface PlayerRegistrationActions {
    String handleInput();

    void clearError();

    void render(SpriteBatch batch);
}
