package com.oopgeki.frontend;

import com.badlogic.gdx.ApplicationAdapter;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;

import com.oopgeki.frontend.screens.StartScreen;
import com.oopgeki.frontend.audio.BackgroundMusicManager;
import com.oopgeki.frontend.audio.SoundEffectManager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class Main extends ApplicationAdapter {
    private SpriteBatch batch;
    private List<GameObject> entities;
    private StartScreen startScreen;
    private BackgroundMusicManager backgroundMusicManager;
    private SoundEffectManager soundEffectManager;

    @Override
    public void create() {
        batch = new SpriteBatch();

        // Inisialisasi audio manager
        backgroundMusicManager = new BackgroundMusicManager();
        soundEffectManager = new SoundEffectManager();

        // Mengirim kedua audio manager ke Start Screen
        startScreen = new StartScreen(
            backgroundMusicManager,
            soundEffectManager
        );

        entities = new ArrayList<>();

        entities.add(new Player("Reimu Hakurei"));
        entities.add(new Obstacle("Antek-Antek Asing", 100, 430, 30f, 50f));
        entities.add(new Obstacle("Antek-Antek Asing", 180, 400, 30f, 50f));
        entities.add(new Obstacle("Antek-Antek Asing", 270, 450, 30f, 50f));

        // Memainkan main BGM
        backgroundMusicManager.play();
    }

    @Override
    public void render() {
        ScreenUtils.clear(0, 0, 0, 1);

        batch.begin();

        startScreen.render(batch, Gdx.graphics.getDeltaTime());

        batch.end();
    }

    @Override
    public void dispose() {
        startScreen.dispose();
        batch.dispose();

        backgroundMusicManager.dispose();
        soundEffectManager.dispose();
    }
}
