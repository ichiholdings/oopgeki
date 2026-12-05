package com.oopgeki.frontend.commands;

import com.badlogic.gdx.Gdx;

/**
 * Abstracts keyboard state polling so input bindings can run headlessly in tests.
 */
public interface KeySource {
    KeySource GDX = new KeySource() {
        @Override
        public boolean isKeyPressed(int keyCode) {
            return Gdx.input != null && Gdx.input.isKeyPressed(keyCode);
        }

        @Override
        public boolean isKeyJustPressed(int keyCode) {
            return Gdx.input != null && Gdx.input.isKeyJustPressed(keyCode);
        }
    };

    boolean isKeyPressed(int keyCode);

    boolean isKeyJustPressed(int keyCode);
}
