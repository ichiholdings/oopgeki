package com.oopgeki.frontend.states;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.oopgeki.frontend.chart.Chart;
import com.oopgeki.frontend.screens.CharacterGuideActions;
import com.oopgeki.frontend.systems.StageFacade;

import java.util.function.Supplier;

/**
 * Top-level {@link GameState} showing the pre-song character guide dialog
 * over the prepared stage before gameplay countdown begins.
 */
public class CharacterGuideState implements GameState {

    private final StageFacade stageFacade;
    private final CharacterGuideActions characterGuide;
    private final Supplier<Chart> chartSupplier;

    public CharacterGuideState(
        StageFacade stageFacade,
        CharacterGuideActions characterGuide,
        Supplier<Chart> chartSupplier
    ) {
        this.stageFacade = stageFacade;
        this.characterGuide = characterGuide;
        this.chartSupplier = chartSupplier;
    }

    @Override
    public void enter() {
        Chart selectedChart = chartSupplier == null ? null : chartSupplier.get();
        stageFacade.loadChart(selectedChart);
        characterGuide.reset();
    }

    @Override
    public void update(float delta) {
        characterGuide.update(delta);
    }

    @Override
    public void render(SpriteBatch batch, ShapeRenderer shapeRenderer, BitmapFont font) {
        stageFacade.render(batch, shapeRenderer, font);
        batch.begin();
        characterGuide.render(batch);
        batch.end();
    }
}
