package com.oopgeki.frontend.systems;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

import java.util.HashMap;
import java.util.Map;

public class AssetManager {
    private static AssetManager instance;

    private Map<String, TextureRegion> textureRegionMap;
    private Map<String, Texture> textureMap;

    private AssetManager() {
        textureRegionMap = new HashMap<>();
        textureMap = new HashMap<>();
    }

    public static AssetManager getInstance() {
        if (instance == null) instance = new AssetManager();
        return instance;
    }

    public Texture loadTexture(String filename) {
        if (textureMap.containsKey(filename)) return textureMap.get(filename);
        if (Gdx.files == null || !Gdx.files.internal(filename).exists()) return null;
        Texture texture = new Texture(Gdx.files.internal(filename));
        textureMap.put(filename, texture);
        return texture;
    }

    public void registerRegion(String key, TextureRegion region) {
        textureRegionMap.put(key, region);
    }

    public void registerTextureRegion(String key, String filename, int srcX, int srcY, int srcWidth, int srcHeight) {
        Texture tex = loadTexture(filename);
        if (tex != null) {
            textureRegionMap.put(key, new TextureRegion(tex, srcX, srcY, srcWidth, srcHeight));
        }
    }

    public TextureRegion getTextureRegion(String key) {
        return textureRegionMap.get(key);
    }

    public TextureRegion getRegion(String key) {
        return getTextureRegion(key);
    }

    public void init() {
        registerTextureRegion("bullet", "bullet.png", 408, 276, 208, 472);
        registerTextureRegion("notes", "notes.png", 178, 207, 844, 482);
        registerTextureRegion("player", "Bear5.png", 17, 30, 463, 435);
    }

    public void dispose() {
        for (Texture texture : textureMap.values()){
            if (texture != null) texture.dispose();
        }
        textureMap.clear();
        textureRegionMap.clear();
    }
}
