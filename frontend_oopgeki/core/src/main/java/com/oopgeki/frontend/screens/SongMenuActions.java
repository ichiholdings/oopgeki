package com.oopgeki.frontend.screens;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public interface SongMenuActions {
    boolean hasSongs();

    void selectPreviousSong();

    void selectNextSong();

    void resetDifficultySelection();

    void selectPreviousDifficulty();

    void selectNextDifficulty();

    void resetReadySelection();

    void selectReadyYes();

    void selectReadyNo();

    boolean isReadyYesSelected();

    void stopPreview();

    void resetSelection();

    void updateCommon(float delta);

    void updateReadyScales(float delta);

    void advanceBackground(float delta);

    void renderBackground(SpriteBatch batch);

    void renderSongList(SpriteBatch batch, boolean showDifficulties);

    void renderReadyScreen(SpriteBatch batch);
}
