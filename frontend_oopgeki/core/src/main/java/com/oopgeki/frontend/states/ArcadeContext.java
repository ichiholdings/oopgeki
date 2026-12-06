package com.oopgeki.frontend.states;

import com.oopgeki.frontend.screens.StartScreen;

/**
 * Context interface exposed by the arcade cabinet host ({@link StartScreen})
 * so individual {@link ArcadeState} implementations can trigger state transitions
 * and report registration or level-entry events.
 */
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
