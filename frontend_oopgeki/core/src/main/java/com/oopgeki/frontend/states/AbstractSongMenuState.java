package com.oopgeki.frontend.states;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.oopgeki.frontend.commands.Command;
import com.oopgeki.frontend.commands.CommandBindings;
import com.oopgeki.frontend.commands.KeySource;
import com.oopgeki.frontend.screens.SongMenuActions;

/**
 * Shared base for states rendered on top of the song-selection monitor
 * (song list, difficulty list, and ready confirmation).
 */
abstract class AbstractSongMenuState implements ArcadeState {

    protected final ArcadeContext context;
    protected final ArcadeAudio audio;
    protected final SongMenuActions songMenu;
    private final KeySource keys;
    private final CommandBindings bindings = new CommandBindings();

    protected AbstractSongMenuState(
        ArcadeContext context,
        ArcadeAudio audio,
        SongMenuActions songMenu,
        KeySource keys
    ) {
        this.context = context;
        this.audio = audio;
        this.songMenu = songMenu;
        this.keys = keys == null ? KeySource.GDX : keys;
    }

    protected CommandBindings bindings() {
        return bindings;
    }

    @Override
    public void handleInput() {
        Command command = bindings.pollFirst(keys);
        if (command != null) {
            command.execute();
        }
    }

    @Override
    public void update(float delta) {
        songMenu.updateCommon(delta);
    }

    @Override
    public void renderScreen(SpriteBatch batch, float delta) {
        songMenu.renderBackground(batch);
        renderContent(batch);
    }

    protected abstract void renderContent(SpriteBatch batch);
}
