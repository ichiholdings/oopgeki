package com.oopgeki.frontend.screens;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

/**
 * View/input contract for the pre-gameplay character guide overlay.
 */
public interface CharacterGuideActions {
    void reset();

    void update(float delta);

    void render(SpriteBatch batch);
}
