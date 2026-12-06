package com.oopgeki.frontend.states;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.oopgeki.frontend.screens.PlayerRegistrationActions;
import com.oopgeki.frontend.screens.SongMenuActions;

/**
 * Player username registration state rendered on the arcade cabinet screen.
 */
public class PlayerRegistrationState implements ArcadeState {

    private final ArcadeContext context;
    private final ArcadeAudio audio;
    private final PlayerRegistrationActions registration;
    private final SongMenuActions songMenu;

    public PlayerRegistrationState(
        ArcadeContext context,
        ArcadeAudio audio,
        PlayerRegistrationActions registration,
        SongMenuActions songMenu
    ) {
        this.context = context;
        this.audio = audio;
        this.registration = registration;
        this.songMenu = songMenu;
    }

    @Override
    public void enter() {
        registration.clearError();
    }

    @Override
    public void handleInput() {
        String username = registration.handleInput();
        if (username != null) {
            context.onPlayerRegistered(username);
            songMenu.resetSelection();
            audio.playMenuMove();
            context.showSongSelection();
        }
    }

    @Override
    public void update(float delta) {
        songMenu.advanceBackground(delta);
    }

    @Override
    public void renderScreen(SpriteBatch batch, float delta) {
        songMenu.renderBackground(batch);
        registration.render(batch);
    }
}
