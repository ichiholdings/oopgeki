package com.oopgeki.frontend.states;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.oopgeki.frontend.commands.KeySource;
import com.oopgeki.frontend.screens.SongMenuActions;

/**
 * Arcade state for the final "ARE YOU READY?" YES/NO confirmation prompt.
 */
public class ReadyScreenState extends AbstractSongMenuState {

    public ReadyScreenState(
        ArcadeContext context,
        ArcadeAudio audio,
        SongMenuActions songMenu
    ) {
        this(context, audio, songMenu, KeySource.GDX);
    }

    ReadyScreenState(
        ArcadeContext context,
        ArcadeAudio audio,
        SongMenuActions songMenu,
        KeySource keys
    ) {
        super(context, audio, songMenu, keys);
        bindings()
            .bind(this::selectYes, Input.Keys.A, Input.Keys.LEFT)
            .bind(this::selectNo, Input.Keys.D, Input.Keys.RIGHT)
            .bind(this::confirmSelection, Input.Keys.ENTER, Input.Keys.SPACE);
    }

    @Override
    public void enter() {
        audio.stopMenuBgm();
        songMenu.resetReadySelection();
    }

    @Override
    public void update(float delta) {
        super.update(delta);
        songMenu.updateReadyScales(delta);
    }

    private void selectYes() {
        if (!songMenu.isReadyYesSelected()) {
            audio.playReadyMove();
        }
        songMenu.selectReadyYes();
    }

    private void selectNo() {
        if (songMenu.isReadyYesSelected()) {
            audio.playReadyMove();
        }
        songMenu.selectReadyNo();
    }

    private void confirmSelection() {
        audio.playMenuMove();
        if (songMenu.isReadyYesSelected()) {
            songMenu.stopPreview();
            context.showArcadeTransition();
        } else {
            context.showDifficultySelection();
        }
    }

    @Override
    protected void renderContent(SpriteBatch batch) {
        songMenu.renderReadyScreen(batch);
    }
}
