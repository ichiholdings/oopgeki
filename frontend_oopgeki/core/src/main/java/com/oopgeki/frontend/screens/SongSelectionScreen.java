package com.oopgeki.frontend.screens;

import com.oopgeki.frontend.audio.SongPreviewManager;
import com.oopgeki.frontend.audio.BackgroundMusicManager;
import com.oopgeki.frontend.audio.SoundEffectManager;
import com.oopgeki.frontend.chart.Chart;
import com.oopgeki.frontend.chart.ChartLibrary;
import com.oopgeki.frontend.commands.Command;
import com.oopgeki.frontend.commands.CommandBindings;
import com.oopgeki.frontend.commands.KeySource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.GlyphLayout;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.utils.Disposable;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.Align;

public class SongSelectionScreen implements Disposable {

    // Resolusi dan pengaturan animasi
    private static final int FRAME_WIDTH = 480;
    private static final int FRAME_HEIGHT = 800;
    private static final int FRAME_COUNT = 30;
    private static final float FRAME_DURATION = 1f / 30f;

    private Texture selectionTexture;
    private Animation<TextureRegion> selectionAnimation;
    private float animationTime = 0f;

    // Font
    private BitmapFont pixelFont;
    private final GlyphLayout textLayout = new GlyphLayout();

    // Warna lagu terpilih
    private final Color activeColor =
        Color.valueOf("6C147C");

    // Warna lagu tidak terpilih
    private final Color inactiveColor =
        Color.valueOf("14224D");

    // Warna heading dan petunjuk
    private final Color textColor =
        Color.valueOf("14224D");

    // Warna RGB Glitch
    private final Color glitchPink =
        Color.valueOf("FF368C");

    private final Color glitchBlue =
        Color.valueOf("355FFF");

    // Intensitas dan kecepatan glitch
    private static final float GLITCH_STRENGTH = 1f;
    private static final float GLITCH_SPEED = 5f;

    public static class SongEntry {
        private final String title;
        private final List<Chart> charts;

        SongEntry(String title, List<Chart> charts) {
            this.title = title;
            this.charts = Collections.unmodifiableList(charts);
        }

        public String getTitle() {
            return title;
        }

        public List<Chart> getCharts() {
            return charts;
        }

        public String getDifficultyLabel(int index) {
            String difficulty = charts.get(index).difficulty;
            return (difficulty == null || difficulty.isBlank()) ? "NORMAL" : difficulty;
        }

        public String getPreviewPath() {
            return charts.get(0).audio;
        }
    }

    private static final int MAX_VISIBLE_SONGS = 3;

    // Daftar lagu yang dibangun dari ChartLibrary
    private final List<SongEntry> songEntries;

    // Pengaturan animasi marquee
    private float marqueeTime = 0f;

    private int lastMarqueeIndex = -1;

    private static final float MARQUEE_WIDTH = 205f;
    private static final float MARQUEE_SPEED = 45f;
    private static final float MARQUEE_DELAY = 0.8f;
    private static final float MARQUEE_END_DELAY = 0.8f;
    private static final float MARQUEE_RETURN_SPEED = 120f;

    // Lagu dan difficulty yang sedang dipilih
    private int selectedIndex = 0;

    // Audio preview manager
    private final SongPreviewManager previewManager =
        new SongPreviewManager();

    private final BackgroundMusicManager backgroundMusicManager;
    private final SoundEffectManager soundEffectManager;

    // Callback untuk memulai arcade transition
    private Runnable onYesConfirmed;
    private Runnable onBackToRegistration;

    // Index preview terakhir
    private int lastPreviewIndex = -1;
    private int selectedDifficulty = 0;

    // Status pemilihan difficulty
    private boolean difficultyExpanded = false;
    private boolean songConfirmed = false;

    // Status tampilan Ready Screen
    private boolean readyScreen = false;

    // Pilihan YES atau NO
    private boolean readyYesSelected = true;

    // Skala animasi popup pilihan
    private float yesScale = 1.25f;
    private float noScale = 1f;

    // Mencegah input Start Screen terbaca di Song Selection
    private boolean skipInput = false;
    private boolean backRequested = false;

    // Skala animasi popup judul lagu
    private final float[] songScales;

    // Area layar arcade
    private static final float SCREEN_X = 100f;
    private static final float SCREEN_Y = 285f;
    private static final float SCREEN_WIDTH = 295.5f;
    private static final float SCREEN_HEIGHT = 221.5f;

    // Jarak teks dari tepi layar
    private static final float PADDING_LEFT = 30f;
    private static final float PADDING_TOP = 25f;

    private final CommandBindings readyBindings = new CommandBindings()
        .bind(this::selectReadyYes, Input.Keys.A, Input.Keys.LEFT)
        .bind(this::selectReadyNo, Input.Keys.D, Input.Keys.RIGHT)
        .bind(this::confirmReadySelection, Input.Keys.ENTER, Input.Keys.SPACE);

    private final CommandBindings difficultyBindings = new CommandBindings()
        .bind(this::closeDifficultyWithSfx, Input.Keys.A, Input.Keys.LEFT)
        .bind(this::selectPreviousDifficulty, Input.Keys.W, Input.Keys.UP)
        .bind(this::selectNextDifficulty, Input.Keys.S, Input.Keys.DOWN)
        .bind(this::confirmDifficulty, Input.Keys.D, Input.Keys.RIGHT);

    private final CommandBindings songListBindings = new CommandBindings()
        .bind(this::selectPreviousSong, Input.Keys.W, Input.Keys.UP)
        .bind(this::selectNextSong, Input.Keys.S, Input.Keys.DOWN)
        .bind(this::backToRegistration, Input.Keys.A, Input.Keys.LEFT)
        .bind(this::openDifficulty, Input.Keys.D, Input.Keys.RIGHT);

    public SongSelectionScreen(
        BackgroundMusicManager backgroundMusicManager,
        SoundEffectManager soundEffectManager,
        ChartLibrary chartLibrary
    ) {
        this.backgroundMusicManager = backgroundMusicManager;
        this.soundEffectManager = soundEffectManager;
        this.songEntries = buildSongEntries(chartLibrary);
        this.songScales = new float[this.songEntries.size()];
        if (this.songScales.length > 0) {
            this.songScales[0] = 1.25f;
            for (int i = 1; i < this.songScales.length; i++) {
                this.songScales[i] = 1f;
            }
        }

        loadAnimation();
        loadFont();
    }

    static List<SongEntry> buildSongEntries(ChartLibrary chartLibrary) {
        if (chartLibrary == null || chartLibrary.charts == null || chartLibrary.charts.size == 0) {
            return List.of();
        }
        Map<String, List<Chart>> grouped = new LinkedHashMap<>();
        Map<String, String> displayTitles = new LinkedHashMap<>();
        for (Chart chart : chartLibrary.charts) {
            if (chart == null) continue;
            String title = (chart.title == null || chart.title.isBlank()) ? "Untitled" : chart.title.trim();
            String key = title.toLowerCase(Locale.ROOT);
            displayTitles.putIfAbsent(key, title);
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(chart);
        }
        List<SongEntry> entries = new ArrayList<>(grouped.size());
        for (Map.Entry<String, List<Chart>> entry : grouped.entrySet()) {
            entries.add(new SongEntry(displayTitles.get(entry.getKey()), entry.getValue()));
        }
        return Collections.unmodifiableList(entries);
    }

    public void setOnYesConfirmed(Runnable callback) {
        this.onYesConfirmed = callback;
    }

    public void setOnBackToRegistration(Runnable callback) {
        this.onBackToRegistration = callback;
    }

    private void loadAnimation() {

        selectionTexture = new Texture(
            Gdx.files.internal(
                "sprites/song_selection/selection_animation.png"
            )
        );

        selectionTexture.setFilter(
            Texture.TextureFilter.Nearest,
            Texture.TextureFilter.Nearest
        );

        TextureRegion[][] regions = TextureRegion.split(
            selectionTexture,
            FRAME_WIDTH,
            FRAME_HEIGHT
        );

        TextureRegion[] frames =
            new TextureRegion[FRAME_COUNT];

        int index = 0;

        for (int row = 0; row < 5; row++) {
            for (int col = 0; col < 6; col++) {
                frames[index++] = regions[row][col];
            }
        }

        selectionAnimation = new Animation<>(
            FRAME_DURATION,
            frames
        );

        selectionAnimation.setPlayMode(
            Animation.PlayMode.LOOP
        );
    }

    private void loadFont() {

        FreeTypeFontGenerator generator =
            new FreeTypeFontGenerator(
                Gdx.files.internal(
                    "fonts/PressStart2P-Regular.ttf"
                )
            );

        FreeTypeFontGenerator.FreeTypeFontParameter parameter =
            new FreeTypeFontGenerator.FreeTypeFontParameter();

        parameter.size = 12;
        parameter.color = Color.WHITE;
        parameter.minFilter = Texture.TextureFilter.Nearest;
        parameter.magFilter = Texture.TextureFilter.Nearest;

        pixelFont = generator.generateFont(parameter);

        generator.dispose();
    }

    private void selectReadyYes() {
        if (!readyYesSelected) {
            soundEffectManager.playReadyMove();
        }
        readyYesSelected = true;
    }

    private void selectReadyNo() {
        if (readyYesSelected) {
            soundEffectManager.playReadyMove();
        }
        readyYesSelected = false;
    }

    private void confirmReadySelection() {
        soundEffectManager.playMenuMove();

        if (readyYesSelected) {
            // Menghentikan song preview
            previewManager.stopPreview();

            // Memulai arcade transition
            if (onYesConfirmed != null) {
                onYesConfirmed.run();
            }
        } else {
            // Kembali ke difficulty sebelumnya
            readyScreen = false;
            songConfirmed = false;
            difficultyExpanded = true;
        }
    }

    private void closeDifficultyWithSfx() {
        soundEffectManager.playMenuMove();
        closeDifficulty();
    }

    private void selectPreviousDifficulty() {
        if (songEntries.isEmpty()) return;
        soundEffectManager.playMenuMove();
        int count = songEntries.get(selectedIndex).getCharts().size();
        selectedDifficulty = (selectedDifficulty - 1 + count) % count;
        songConfirmed = false;
    }

    private void selectNextDifficulty() {
        if (songEntries.isEmpty()) return;
        soundEffectManager.playMenuMove();
        int count = songEntries.get(selectedIndex).getCharts().size();
        selectedDifficulty = (selectedDifficulty + 1) % count;
        songConfirmed = false;
    }

    private void confirmDifficulty() {
        if (songEntries.isEmpty() || songConfirmed) {
            return;
        }
        soundEffectManager.playMenuConfirm();
        songConfirmed = true;

        // Membuka Ready Screen
        readyScreen = true;
        readyYesSelected = true;
        yesScale = 1.25f;
        noScale = 1f;
    }

    private void selectPreviousSong() {
        if (songEntries.isEmpty()) return;
        soundEffectManager.playMenuMove();
        selectedIndex = (selectedIndex - 1 + songEntries.size()) % songEntries.size();
    }

    private void selectNextSong() {
        if (songEntries.isEmpty()) return;
        soundEffectManager.playMenuMove();
        selectedIndex = (selectedIndex + 1) % songEntries.size();
    }

    private void openDifficulty() {
        if (songEntries.isEmpty()) return;
        soundEffectManager.playLevelOpen();
        difficultyExpanded = true;
        selectedDifficulty = 0;
        songConfirmed = false;
    }

    private void backToRegistration() {
        previewManager.stopPreview();
        lastPreviewIndex = -1;

        backRequested = true;

        if (onBackToRegistration != null) {
            onBackToRegistration.run();
        }
    }

    private void handleInput() {
        CommandBindings activeBindings;
        if (readyScreen) {
            activeBindings = readyBindings;
        } else if (difficultyExpanded) {
            activeBindings = difficultyBindings;
        } else {
            activeBindings = songListBindings;
        }

        Command command = activeBindings.pollFirst(KeySource.GDX);
        if (command != null) {
            command.execute();
        }
    }

    private void updatePreview() {
        if (songEntries.isEmpty()) {
            return;
        }

        // Memutar audio hanya ketika lagu berubah
        if (selectedIndex != lastPreviewIndex) {

            previewManager.playPreview(
                songEntries.get(selectedIndex).getPreviewPath()
            );

            lastPreviewIndex = selectedIndex;
        }
    }

    private void updateBackgroundMusic() {

        if (readyScreen) {

            // Mematikan BGM selama berada di YES/NO
            backgroundMusicManager.setVolume(0f);

            if (backgroundMusicManager.isPlaying()) {
                backgroundMusicManager.stop();
            }

        } else {

            // Volume BGM selama pemilihan lagu dan difficulty
            backgroundMusicManager.setVolume(0.25f);

            // Memastikan BGM tetap dimainkan
            backgroundMusicManager.play();
        }
    }

    private void updateMarquee(float delta) {

        // Reset animasi ketika lagu berubah
        if (selectedIndex != lastMarqueeIndex) {

            marqueeTime = 0f;
            lastMarqueeIndex = selectedIndex;
        }

        // Menjalankan waktu animasi
        marqueeTime += delta;
    }

    private void update(float delta) {

        animationTime += delta;

        // Mengatur BGM berdasarkan kondisi menu
        updateBackgroundMusic();

        // Memperbarui audio preview
        previewManager.update(delta);
        updatePreview();

        updateMarquee(delta);

        // Animasi popup pilihan Ready Screen
        if (readyScreen) {

            float yesTarget = readyYesSelected ? 1.25f : 1f;
            float noTarget = readyYesSelected ? 1f : 1.25f;

            yesScale = MathUtils.lerp(
                yesScale,
                yesTarget,
                Math.min(delta * 12f, 1f)
            );

            noScale = MathUtils.lerp(
                noScale,
                noTarget,
                Math.min(delta * 12f, 1f)
            );
        }

        // Animasi popup lagu terpilih
        for (int i = 0; i < songEntries.size(); i++) {

            float targetScale =
                (i == selectedIndex) ? 1.25f : 1f;

            songScales[i] = MathUtils.lerp(
                songScales[i],
                targetScale,
                Math.min(delta * 12f, 1f)
            );
        }
    }

    public void render(SpriteBatch batch, float delta) {

        // Mencegah input ganda dari Start Screen
        if (skipInput) {
            skipInput = false;
        } else {
            handleInput();
        }

        // Menghentikan proses render Song Selection
        // jika pengguna kembali ke Player Registration
        if (backRequested) {
            backRequested = false;
            return;
        }

        update(delta);

        renderBackground(batch);

        if (readyScreen) {
            renderReadyScreen(batch);
        } else {
            renderSongList(batch);
        }
    }

    private void renderBackground(SpriteBatch batch) {

        TextureRegion currentFrame =
            selectionAnimation.getKeyFrame(animationTime);

        // Menampilkan animasi dengan warna aslinya
        batch.draw(
            currentFrame,
            0, 0,
            FRAME_WIDTH,
            FRAME_HEIGHT
        );
    }

    public void renderRegistrationBackground(SpriteBatch batch, float delta) {
        animationTime += delta;
        renderBackground(batch);
    }

    private void renderReadyScreen(SpriteBatch batch) {

        float centerX = 235f;

        // Heading
        drawCenteredText(
            batch,
            "ARE YOU READY?",
            centerX,
            480f,
            1f,
            textColor
        );

        // Judul lagu dengan word wrapping
        SongEntry selectedEntry = songEntries.get(selectedIndex);
        drawWrappedTitle(
            batch,
            selectedEntry.getTitle(),
            centerX,
            445f
        );

        // Difficulty yang dipilih
        drawCenteredText(
            batch,
            selectedEntry.getDifficultyLabel(selectedDifficulty),
            centerX,
            385f,
            0.9f,
            textColor
        );

        // Pilihan YES
        drawCenteredText(
            batch,
            readyYesSelected ? "> YES" : "YES",
            175f,
            360f,
            yesScale,
            readyYesSelected ? activeColor : inactiveColor
        );

        // Pilihan NO
        drawCenteredText(
            batch,
            !readyYesSelected ? "> NO" : "NO",
            295f,
            360f,
            noScale,
            !readyYesSelected ? activeColor : inactiveColor
        );

        // Petunjuk navigasi
        drawRightText(
            batch,
            "A/D LEFT/RIGHT : SELECT",
            314f,
            0.5f,
            textColor
        );

        drawRightText(
            batch,
            "ENTER/SPACE : CONFIRM",
            303f,
            0.5f,
            textColor
        );
    }

    private void renderSongList(SpriteBatch batch) {

        // Heading
        drawGlitchText(
            batch,
            "PICK YOUR SONG",
            480f,
            1f,
            textColor
        );

        // Posisi awal daftar lagu
        float currentY = 440f;

        if (songEntries.isEmpty()) {
            drawCenteredText(
                batch,
                "NO CHARTS FOUND",
                235f,
                400f,
                0.85f,
                inactiveColor
            );
        } else {
            int start = 0;
            if (songEntries.size() > MAX_VISIBLE_SONGS) {
                start = Math.max(0, Math.min(selectedIndex - 1, songEntries.size() - MAX_VISIBLE_SONGS));
            }
            int end = Math.min(songEntries.size(), start + MAX_VISIBLE_SONGS);

            for (int i = start; i < end; i++) {
                SongEntry entry = songEntries.get(i);
                boolean isSelected = i == selectedIndex;

                // Lagu terpilih menggunakan RGB Glitch
                // Simbol pilihan tetap diam
                if (isSelected) {

                    drawGlitchText(
                        batch,
                        ">",
                        currentY,
                        songScales[i],
                        activeColor
                    );
                }

                // Menampilkan judul dengan animasi marquee
                renderMarqueeText(
                    batch,
                    entry.getTitle(),
                    currentY,
                    songScales[i],
                    isSelected ? activeColor : inactiveColor,
                    isSelected
                );

                // Jarak antarjudul lagu
                currentY -= difficultyExpanded ? 20f : 30f;

                // Menampilkan difficulty di bawah lagu terpilih
                if (isSelected && difficultyExpanded) {
                    int diffCount = entry.getCharts().size();
                    for (int j = 0; j < diffCount; j++) {

                        boolean levelSelected =
                            j == selectedDifficulty;

                        String diffLabel = entry.getDifficultyLabel(j);
                        String levelText = levelSelected
                            ? "    > " + diffLabel
                            : "      " + diffLabel;

                        // Difficulty terpilih
                        if (levelSelected) {

                            drawGlitchText(
                                batch,
                                levelText,
                                currentY,
                                0.85f,
                                activeColor
                            );

                        }

                        // Difficulty tidak terpilih
                        else {

                            drawLeftText(
                                batch,
                                levelText,
                                currentY,
                                0.7f,
                                inactiveColor
                            );
                        }

                        // Jarak antar-difficulty
                        currentY -= 14f;
                    }

                    // Jarak tambahan sebelum lagu berikutnya
                    currentY -= 3f;
                }
            }
        }

        drawRightText(
            batch,
            "W/S UP/DOWN : SELECT",
            325f,
            0.5f,
            textColor
        );

        drawRightText(
            batch,
            difficultyExpanded
                ? "A/LEFT : CLOSE"
                : "A/LEFT : BACK",
            314f,
            0.5f,
            textColor
        );

        drawRightText(
            batch,
            difficultyExpanded
                ? "D/RIGHT : CONFIRM"
                : "D/RIGHT : OPEN",
            303f,
            0.5f,
            textColor
        );
    }

    private void renderMarqueeText(
        SpriteBatch batch,
        String text,
        float y,
        float scale,
        Color color,
        boolean selected
    ) {

        float x = SCREEN_X + PADDING_LEFT + 25f;

        pixelFont.getData().setScale(scale);
        pixelFont.setColor(color);

        // Menghitung lebar judul
        textLayout.setText(pixelFont, text);

        float textWidth = textLayout.width;

        float overflow = Math.max(
            0f,
            textWidth - MARQUEE_WIDTH
        );

        float offset = 0f;

        // Animasi hanya untuk lagu terpilih
        if (selected && overflow > 0f) {

            float moveDuration =
                overflow / MARQUEE_SPEED;

            float returnDuration =
                overflow / MARQUEE_RETURN_SPEED;

            float t = marqueeTime - MARQUEE_DELAY;

            if (t > 0f && t < moveDuration) {

                offset = t * MARQUEE_SPEED;

            } else if (
                t >= moveDuration
                    && t < moveDuration + MARQUEE_END_DELAY
            ) {

                offset = overflow;

            } else if (
                t >= moveDuration + MARQUEE_END_DELAY
                    && t < moveDuration
                    + MARQUEE_END_DELAY
                    + returnDuration
            ) {

                float returnTime =
                    t - moveDuration - MARQUEE_END_DELAY;

                offset = Math.max(
                    0f,
                    overflow
                        - returnTime * MARQUEE_RETURN_SPEED
                );
            }
        }

        // Menghitung batas area teks
        Vector3 bottomLeft = new Vector3(
            x,
            y - 25f,
            0f
        ).prj(batch.getProjectionMatrix());

        Vector3 topRight = new Vector3(
            x + MARQUEE_WIDTH,
            y + 5f,
            0f
        ).prj(batch.getProjectionMatrix());

        int width = Gdx.graphics.getBackBufferWidth();
        int height = Gdx.graphics.getBackBufferHeight();

        int clipX = (int) (
            (bottomLeft.x + 1f) * width / 2f
        );

        int clipY = (int) (
            (bottomLeft.y + 1f) * height / 2f
        );

        int clipWidth = (int) (
            (topRight.x - bottomLeft.x) * width / 2f
        );

        int clipHeight = (int) (
            (topRight.y - bottomLeft.y) * height / 2f
        );

        // Mengaktifkan batas render transparan
        batch.flush();

        Gdx.gl.glEnable(GL20.GL_SCISSOR_TEST);

        Gdx.gl.glScissor(
            clipX,
            clipY,
            clipWidth,
            clipHeight
        );

        // RGB Glitch untuk lagu terpilih
        if (selected) {

            float glitchOffset = (float) Math.sin(
                animationTime * GLITCH_SPEED
            ) * GLITCH_STRENGTH;

            pixelFont.setColor(glitchPink);

            pixelFont.draw(
                batch, text,
                x - offset + glitchOffset, y
            );

            pixelFont.setColor(glitchBlue);

            pixelFont.draw(
                batch, text,
                x - offset - glitchOffset, y
            );
        }

        // Render teks utama
        pixelFont.setColor(color);

        pixelFont.draw(
            batch,
            text,
            x - offset,
            y
        );

        batch.flush();

        // Menonaktifkan batas render
        Gdx.gl.glDisable(GL20.GL_SCISSOR_TEST);

        // Reset font
        pixelFont.getData().setScale(1f);
        pixelFont.setColor(Color.WHITE);
    }

    // Menampilkan judul lagu dengan batas lebar teks
    private void drawWrappedTitle(SpriteBatch batch, String text,
                                  float centerX, float y) {

        float maxWidth = 235f;
        float scale = 0.9f;

        pixelFont.getData().setScale(scale);
        pixelFont.setColor(activeColor);

        // Membagi teks menjadi beberapa baris secara otomatis
        textLayout.setText(
            pixelFont,
            text,
            activeColor,
            maxWidth,
            Align.center,
            true
        );

        // Menampilkan teks di tengah layar arcade
        pixelFont.draw(
            batch,
            textLayout,
            centerX - maxWidth / 2f,
            y
        );

        // Mengembalikan pengaturan font
        pixelFont.getData().setScale(1f);
        pixelFont.setColor(Color.WHITE);
    }

    private void drawCenteredText(
        SpriteBatch batch,
        String text,
        float centerX,
        float y,
        float scale,
        Color color
    ) {

        pixelFont.getData().setScale(scale);
        pixelFont.setColor(color);

        // Menghitung lebar teks
        textLayout.setText(pixelFont, text);

        // Menghitung posisi tengah
        float x = centerX - textLayout.width / 2f;

        pixelFont.draw(batch, text, x, y);

        // Reset font
        pixelFont.getData().setScale(1f);
        pixelFont.setColor(Color.WHITE);
    }

    private void drawLeftText(
        SpriteBatch batch,
        String text,
        float y,
        float scale,
        Color color
    ) {

        pixelFont.getData().setScale(scale);
        pixelFont.setColor(color);

        float x = SCREEN_X + PADDING_LEFT;

        pixelFont.draw(batch, text, x, y);

        // Reset font
        pixelFont.getData().setScale(1f);
        pixelFont.setColor(Color.WHITE);
    }

    private void drawRightText(
        SpriteBatch batch,
        String text,
        float y,
        float scale,
        Color color
    ) {

        pixelFont.getData().setScale(scale);
        pixelFont.setColor(color);

        // Menghitung lebar teks
        textLayout.setText(pixelFont, text);

        // Batas kanan petunjuk
        float rightEdge = 355f;

        // Posisi teks rata kanan
        float x = rightEdge - textLayout.width;

        pixelFont.draw(batch, text, x, y);

        // Reset font
        pixelFont.getData().setScale(1f);
        pixelFont.setColor(Color.WHITE);
    }

    private void drawGlitchText(
        SpriteBatch batch,
        String text,
        float y,
        float scale,
        Color color
    ) {

        float x = SCREEN_X + PADDING_LEFT;

        pixelFont.getData().setScale(scale);

        // Pergeseran warna secara dinamis
        float offset = (float) Math.sin(
            animationTime * GLITCH_SPEED
        ) * GLITCH_STRENGTH;

        // Layer merah muda
        pixelFont.setColor(glitchPink);
        pixelFont.draw(batch, text, x + offset, y);

        // Layer biru
        pixelFont.setColor(glitchBlue);
        pixelFont.draw(batch, text, x - offset, y);

        // Layer teks utama
        pixelFont.setColor(color);
        pixelFont.draw(batch, text, x, y);

        // Reset font
        pixelFont.getData().setScale(1f);
        pixelFont.setColor(Color.WHITE);
    }

    // Mengecek apakah difficulty sedang terbuka
    public boolean isDifficultyExpanded() {
        return difficultyExpanded;
    }

    public Chart getSelectedChart() {
        if (songEntries.isEmpty()) {
            return null;
        }
        List<Chart> charts = songEntries.get(selectedIndex).getCharts();
        if (selectedDifficulty < 0 || selectedDifficulty >= charts.size()) {
            return charts.get(0);
        }
        return charts.get(selectedDifficulty);
    }

    public String getSelectedSongTitle() {
        return songEntries.isEmpty() ? null : songEntries.get(selectedIndex).getTitle();
    }

    public String getSelectedDifficulty() {
        return songEntries.isEmpty() ? null : songEntries.get(selectedIndex).getDifficultyLabel(selectedDifficulty);
    }

    // Menutup difficulty tanpa mengganti lagu
    public void closeDifficulty() {

        difficultyExpanded = false;
        selectedDifficulty = 0;
        songConfirmed = false;
    }

    // Reset seluruh status pemilihan lagu
    public void resetSelection() {

        // Menghentikan audio dan mereset index preview
        previewManager.stopPreview();
        lastPreviewIndex = -1;

        // Kembali ke lagu pertama
        selectedIndex = 0;

        // Kembali ke difficulty pertama
        selectedDifficulty = 0;

        // Menyembunyikan daftar difficulty
        difficultyExpanded = false;

        // Reset status konfirmasi
        songConfirmed = false;

        // Reset animasi background dan glitch
        animationTime = 0f;

        // Reset animasi popup setiap lagu
        for (int i = 0; i < songScales.length; i++) {
            songScales[i] = (i == 0) ? 1.25f : 1f;
        }

        skipInput = true;

        // Reset Ready Screen
        readyScreen = false;
        readyYesSelected = true;

        // Reset animasi pilihan
        yesScale = 1.25f;
        noScale = 1f;

        marqueeTime = 0f;
        lastMarqueeIndex = -1;
    }

    @Override
    public void dispose() {

        selectionTexture.dispose();
        pixelFont.dispose();

        // Membersihkan resource audio
        previewManager.dispose();
    }
}
