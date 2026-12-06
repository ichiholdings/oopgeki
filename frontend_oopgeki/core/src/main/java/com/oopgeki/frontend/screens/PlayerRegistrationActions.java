package com.oopgeki.frontend.screens;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public interface PlayerRegistrationActions {
    String handleInput();

    void clearError();

    void render(SpriteBatch batch);
}
