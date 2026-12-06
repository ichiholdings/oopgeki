package com.oopgeki.frontend.states;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.oopgeki.frontend.commands.KeySource;
import com.oopgeki.frontend.screens.SongMenuActions;

/**
 * Arcade state for choosing a difficulty under the currently selected song.
 */
public class DifficultySelectionState extends AbstractSongMenuState {

    public DifficultySelectionState(
        ArcadeContext context,
        ArcadeAudio audio,
        SongMenuActions songMenu
    ) {
        this(context, audio, songMenu, KeySource.GDX);
    }

    DifficultySelectionState(
        ArcadeContext context,
        ArcadeAudio audio,
        SongMenuActions songMenu,
        KeySource keys
    ) {
        super(context, audio, songMenu, keys);
        bindings()
            .bind(this::closeDifficulty, Input.Keys.A, Input.Keys.LEFT)
            .bind(this::selectPreviousDifficulty, Input.Keys.W, Input.Keys.UP)
            .bind(this::selectNextDifficulty, Input.Keys.S, Input.Keys.DOWN)
            .bind(this::confirmDifficulty, Input.Keys.D, Input.Keys.RIGHT);
    }

    @Override
    public void enter() {
        audio.playMenuBgm(0.25f);
    }

    private void closeDifficulty() {
        audio.playMenuMove();
        songMenu.resetDifficultySelection();
        context.showSongSelection();
    }

    private void selectPreviousDifficulty() {
        if (!songMenu.hasSongs()) return;
        audio.playMenuMove();
        songMenu.selectPreviousDifficulty();
    }

    private void selectNextDifficulty() {
        if (!songMenu.hasSongs()) return;
        audio.playMenuMove();
        songMenu.selectNextDifficulty();
    }

    private void confirmDifficulty() {
        if (!songMenu.hasSongs()) return;
        audio.playMenuConfirm();
        context.showReadyScreen();
    }

    @Override
    protected void renderContent(SpriteBatch batch) {
        songMenu.renderSongList(batch, true);
    }
}
