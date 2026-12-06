package com.oopgeki.frontend.states;

import com.oopgeki.frontend.screens.StartScreen;

public interface ArcadeContext {
    void showStartMenu();

    void showPlayerRegistration();

    void showSongSelection();

    void showDifficultySelection();

    void showReadyScreen();

    void showArcadeTransition();

    void onPlayerRegistered(String username);

    void enterGameplay();
}
