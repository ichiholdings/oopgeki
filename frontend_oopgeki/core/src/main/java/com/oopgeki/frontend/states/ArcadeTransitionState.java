package com.oopgeki.frontend.states;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.oopgeki.frontend.screens.ArcadeTransitionActions;

/**
 * Arcade state driving the power-shortage warning animation and screen blackout
 * before transitioning into gameplay.
 */
public class ArcadeTransitionState implements ArcadeState {

    private final ArcadeContext context;
    private final ArcadeAudio audio;
    private final ArcadeTransitionActions transition;
    private boolean transitionNotified = false;

    public ArcadeTransitionState(
        ArcadeContext context,
        ArcadeAudio audio,
        ArcadeTransitionActions transition
    ) {
        this.context = context;
        this.audio = audio;
        this.transition = transition;
    }

    @Override
    public void enter() {
        transitionNotified = false;
        transition.start();
    }

    @Override
    public void exit() {
        transition.reset();
    }

    @Override
    public void update(float delta) {
        transition.update(delta);

        if (transition.isFinished() && !transitionNotified) {
            transitionNotified = true;
            audio.stopMenuBgm();
            context.enterGameplay();
        }
    }

    @Override
    public void renderScreen(SpriteBatch batch, float delta) {
        transition.render(batch);
    }

    @Override
    public void renderOverlay(SpriteBatch batch) {
        transition.renderScreenEffect(batch);
    }
}
