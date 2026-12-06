package com.oopgeki.frontend.states;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.oopgeki.frontend.systems.StageFacade;

/**
 * Top-level {@link GameState} driving active chart gameplay through {@link StageFacade}.
 */
public class GameplayState implements GameState {

    private final StageFacade stageFacade;

    public GameplayState(StageFacade stageFacade) {
        this.stageFacade = stageFacade;
    }

    @Override
    public void enter() {
        stageFacade.beginCountdown();
    }

    @Override
    public void exit() {
        stageFacade.stop();
    }

    @Override
    public void update(float delta) {
        stageFacade.update(delta);
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer, BitmapFont font) {
        stageFacade.render(batch, shapeRenderer, font);
    }
}
