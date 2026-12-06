package com.oopgeki.frontend.states;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.oopgeki.frontend.commands.KeySource;
import com.oopgeki.frontend.screens.SongMenuActions;

/**
 * Arcade state for browsing the song catalog.
 */
public class SongSelectionState extends AbstractSongMenuState {

    public SongSelectionState(
        ArcadeContext context,
        ArcadeAudio audio,
        SongMenuActions songMenu
    ) {
        this(context, audio, songMenu, KeySource.GDX);
    }

    SongSelectionState(
        ArcadeContext context,
        ArcadeAudio audio,
        SongMenuActions songMenu,
        KeySource keys
    ) {
        super(context, audio, songMenu, keys);
        bindings()
            .bind(this::selectPreviousSong, Input.Keys.W, Input.Keys.UP)
            .bind(this::selectNextSong, Input.Keys.S, Input.Keys.DOWN)
            .bind(this::backToRegistration, Input.Keys.A, Input.Keys.LEFT)
            .bind(this::openDifficulty, Input.Keys.D, Input.Keys.RIGHT);
    }

    @Override
    public void enter() {
        audio.playMenuBgm(0.25f);
    }

    private void selectPreviousSong() {
        if (!songMenu.hasSongs()) return;
        audio.playMenuMove();
        songMenu.selectPreviousSong();
    }

    private void selectNextSong() {
        if (!songMenu.hasSongs()) return;
        audio.playMenuMove();
        songMenu.selectNextSong();
    }

    private void backToRegistration() {
        songMenu.stopPreview();
        audio.playMenuMove();
        context.showPlayerRegistration();
    }

    private void openDifficulty() {
        if (!songMenu.hasSongs()) return;
        audio.playLevelOpen();
        songMenu.resetDifficultySelection();
        context.showDifficultySelection();
    }

    @Override
    protected void renderContent(SpriteBatch batch) {
        songMenu.renderSongList(batch, false);
    }
}
