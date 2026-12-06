package com.oopgeki.frontend.states;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;

/**
 * Top-level application state managed by {@link com.oopgeki.frontend.Main}.
 */
public interface GameState extends ScreenState {
    void update(float delta);

    void render(SpriteBatch batch, ShapeRenderer shapeRenderer, BitmapFont font);
}
