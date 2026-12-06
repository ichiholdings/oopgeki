package com.oopgeki.frontend.states;

import com.badlogic.gdx.Input;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.glutils.ShapeRenderer;
import com.oopgeki.frontend.chart.Chart;
import com.oopgeki.frontend.chart.Lane;
import com.oopgeki.frontend.chart.NoteEvent;
import com.oopgeki.frontend.commands.KeySource;
import com.oopgeki.frontend.network.ScoreboardFacade;
import com.oopgeki.frontend.observers.AudioObserver;
import com.oopgeki.frontend.screens.ArcadeTransitionActions;
import com.oopgeki.frontend.screens.CharacterGuideActions;
import com.oopgeki.frontend.screens.PlayerRegistrationActions;
import com.oopgeki.frontend.screens.SongMenuActions;
import com.oopgeki.frontend.systems.StageFacade;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StatePatternTest {

    private static final class FakeKeySource implements KeySource {
        final Set<Integer> pressed = new HashSet<>();
        final Set<Integer> justPressed = new HashSet<>();

        @Override
        public boolean isKeyPressed(int keyCode) {
            return pressed.contains(keyCode);
        }

        @Override
        public boolean isKeyJustPressed(int keyCode) {
            return justPressed.contains(keyCode);
        }

        void tap(int keyCode) {
            justPressed.clear();
            justPressed.add(keyCode);
        }
    }

    private static final class RecordingAudio implements ArcadeAudio {
        final List<String> events = new ArrayList<>();

        @Override
        public void playMenuBgm(float volume) {
            events.add("bgm:" + volume);
        }

        @Override
        public void stopMenuBgm() {
            events.add("bgm:stop");
        }

        @Override
        public void playMenuMove() {
            events.add("sfx:move");
        }

        @Override
        public void playLevelOpen() {
            events.add("sfx:open");
        }

        @Override
        public void playMenuConfirm() {
            events.add("sfx:confirm");
        }

        @Override
        public void playReadyMove() {
            events.add("sfx:ready");
        }
    }

    private static final class FakeSongMenu implements SongMenuActions {
        boolean hasSongs = true;
        int songIndex = 0;
        int difficultyIndex = 0;
        boolean readyYes = true;
        int stopPreviewCalls = 0;
        int resetSelectionCalls = 0;
        int updateCommonCalls = 0;
        int updateReadyScalesCalls = 0;
        boolean lastRenderedShowDifficulties = false;
        int renderReadyCalls = 0;

        @Override
        public boolean hasSongs() {
            return hasSongs;
        }

        @Override
        public void selectPreviousSong() {
            songIndex--;
        }

        @Override
        public void selectNextSong() {
            songIndex++;
        }

        @Override
        public void resetDifficultySelection() {
            difficultyIndex = 0;
        }

        @Override
        public void selectPreviousDifficulty() {
            difficultyIndex--;
        }

        @Override
        public void selectNextDifficulty() {
            difficultyIndex++;
        }

        @Override
        public void resetReadySelection() {
            readyYes = true;
        }

        @Override
        public void selectReadyYes() {
            readyYes = true;
        }

        @Override
        public void selectReadyNo() {
            readyYes = false;
        }

        @Override
        public boolean isReadyYesSelected() {
            return readyYes;
        }

        @Override
        public void stopPreview() {
            stopPreviewCalls++;
        }

        @Override
        public void resetSelection() {
            resetSelectionCalls++;
        }

        @Override
        public void updateCommon(float delta) {
            updateCommonCalls++;
        }

        @Override
        public void updateReadyScales(float delta) {
            updateReadyScalesCalls++;
        }

        @Override
        public void advanceBackground(float delta) {}

        @Override
        public void renderBackground(SpriteBatch batch) {}

        @Override
        public void renderSongList(SpriteBatch batch, boolean showDifficulties) {
            lastRenderedShowDifficulties = showDifficulties;
        }

        @Override
        public void renderReadyScreen(SpriteBatch batch) {
            renderReadyCalls++;
        }
    }

    private static final class FakeTransition implements ArcadeTransitionActions {
        boolean started = false;
        boolean finished = false;
        int resetCalls = 0;

        @Override
        public void start() {
            started = true;
            finished = false;
        }

        @Override
        public void reset() {
            resetCalls++;
            started = false;
            finished = false;
        }

        @Override
        public void update(float delta) {}

        @Override
        public boolean isFinished() {
            return finished;
        }

        @Override
        public void render(SpriteBatch batch) {}

        @Override
        public void renderScreenEffect(SpriteBatch batch) {}
    }

    private static final class FakeArcadeHarness implements ArcadeContext {
        final StateMachine<ArcadeState> machine = new StateMachine<>();
        final RecordingAudio audio = new RecordingAudio();
        final FakeKeySource keys = new FakeKeySource();
        final FakeSongMenu songMenu = new FakeSongMenu();
        final FakeTransition transition = new FakeTransition();

        String pendingUsername = null;
        boolean clearErrorCalled = false;
        String registeredPlayer = null;
        int enterGameplayCalls = 0;

        final StartMenuState startMenu = new StartMenuState(
            this, audio, keys, new StartMenuState.Renderer() {
                @Override
                public void render(SpriteBatch batch, float animationTime, boolean showPrompt) {}

                @Override
                public void dispose() {}
            }
        );
        final PlayerRegistrationState registration = new PlayerRegistrationState(
            this,
            audio,
            new PlayerRegistrationActions() {
                @Override
                public String handleInput() {
                    String out = pendingUsername;
                    pendingUsername = null;
                    return out;
                }

                @Override
                public void clearError() {
                    clearErrorCalled = true;
                }

                @Override
                public void render(SpriteBatch batch) {}
            },
            songMenu
        );
        final SongSelectionState songSelection = new SongSelectionState(this, audio, songMenu, keys);
        final DifficultySelectionState difficultySelection = new DifficultySelectionState(this, audio, songMenu, keys);
        final ReadyScreenState readyScreen = new ReadyScreenState(this, audio, songMenu, keys);
        final ArcadeTransitionState transitionState = new ArcadeTransitionState(this, audio, transition);

        void step(float delta) {
            ArcadeState active = machine.getCurrentState();
            if (active != null) {
                active.handleInput();
            }
            active = machine.getCurrentState();
            if (active != null) {
                active.update(delta);
            }
        }

        @Override
        public void showStartMenu() {
            machine.transitionTo(startMenu);
        }

        @Override
        public void showPlayerRegistration() {
            machine.transitionTo(registration);
        }

        @Override
        public void showSongSelection() {
            machine.transitionTo(songSelection);
        }

        @Override
        public void showDifficultySelection() {
            machine.transitionTo(difficultySelection);
        }

        @Override
        public void showReadyScreen() {
            machine.transitionTo(readyScreen);
        }

        @Override
        public void showArcadeTransition() {
            machine.transitionTo(transitionState);
        }

        @Override
        public void onPlayerRegistered(String username) {
            registeredPlayer = username;
        }

        @Override
        public void enterGameplay() {
            enterGameplayCalls++;
        }
    }

    @Test
    void stateMachineTransitionsCallExitBeforeEnterAndIgnoreDuplicates() {
        List<String> log = new ArrayList<>();
        ScreenState first = new ScreenState() {
            @Override
            public void enter() {
                log.add("first:enter");
            }

            @Override
            public void exit() {
                log.add("first:exit");
            }
        };
        ScreenState second = new ScreenState() {
            @Override
            public void enter() {
                log.add("second:enter");
            }

            @Override
            public void exit() {
                log.add("second:exit");
            }
        };

        StateMachine<ScreenState> machine = new StateMachine<>();
        assertNull(machine.getCurrentState());

        machine.transitionTo(null);
        assertNull(machine.getCurrentState());

        machine.transitionTo(first);
        machine.transitionTo(first);
        machine.transitionTo(second);
        machine.resetTo(second);

        assertSame(second, machine.getCurrentState());
        assertEquals(
            List.of("first:enter", "first:exit", "second:enter", "second:exit", "second:enter"),
            log
        );
    }

    @Test
    void arcadeFlowTransitionsFromStartThroughSongDifficultyReadyAndBack() {
        FakeArcadeHarness harness = new FakeArcadeHarness();
        harness.machine.resetTo(harness.startMenu);

        assertSame(harness.startMenu, harness.machine.getCurrentState());
        assertEquals(List.of("bgm:0.5"), harness.audio.events);

        // Any key on StartMenu -> PlayerRegistration
        harness.keys.tap(Input.Keys.ANY_KEY);
        harness.step(0.016f);
        assertSame(harness.registration, harness.machine.getCurrentState());
        assertTrue(harness.clearErrorCalled);

        // Confirm player registration -> SongSelection
        harness.pendingUsername = "MARISA";
        harness.step(0.016f);
        assertSame(harness.songSelection, harness.machine.getCurrentState());
        assertEquals("MARISA", harness.registeredPlayer);
        assertEquals(1, harness.songMenu.resetSelectionCalls);
        assertTrue(harness.audio.events.contains("bgm:0.25"));

        // Browse songs and open difficulty
        harness.keys.tap(Input.Keys.S);
        harness.step(0.016f);
        assertEquals(1, harness.songMenu.songIndex);

        harness.keys.tap(Input.Keys.D);
        harness.step(0.016f);
        assertSame(harness.difficultySelection, harness.machine.getCurrentState());
        harness.difficultySelection.renderScreen(null, 0.016f);
        assertTrue(harness.songMenu.lastRenderedShowDifficulties);

        // Navigate difficulty then confirm -> ReadyScreen
        harness.keys.tap(Input.Keys.DOWN);
        harness.step(0.016f);
        assertEquals(1, harness.songMenu.difficultyIndex);

        harness.keys.tap(Input.Keys.RIGHT);
        harness.step(0.016f);
        assertSame(harness.readyScreen, harness.machine.getCurrentState());
        assertTrue(harness.songMenu.isReadyYesSelected());
        assertTrue(harness.audio.events.contains("bgm:stop"));

        // Choose NO -> returns to DifficultySelection and resumes menu BGM
        harness.keys.tap(Input.Keys.D);
        harness.step(0.016f);
        assertFalse(harness.songMenu.isReadyYesSelected());

        harness.keys.tap(Input.Keys.ENTER);
        harness.step(0.016f);
        assertSame(harness.difficultySelection, harness.machine.getCurrentState());

        // Close difficulty -> SongSelection -> Back to PlayerRegistration
        harness.keys.tap(Input.Keys.A);
        harness.step(0.016f);
        assertSame(harness.songSelection, harness.machine.getCurrentState());

        harness.keys.tap(Input.Keys.LEFT);
        harness.step(0.016f);
        assertSame(harness.registration, harness.machine.getCurrentState());
        assertEquals(1, harness.songMenu.stopPreviewCalls);
    }

    @Test
    void readyConfirmationYesStartsArcadeTransitionAndNotifiesGameplayOnce() {
        FakeArcadeHarness harness = new FakeArcadeHarness();
        harness.machine.resetTo(harness.readyScreen);
        harness.keys.tap(Input.Keys.ENTER);
        harness.step(0.016f);

        assertSame(harness.transitionState, harness.machine.getCurrentState());
        assertTrue(harness.transition.started);
        assertEquals(1, harness.songMenu.stopPreviewCalls);
        assertEquals(0, harness.enterGameplayCalls);

        // Finish transition and verify enterGameplay fires only once
        harness.transition.finished = true;
        harness.step(0.016f);
        harness.step(0.016f);
        assertEquals(1, harness.enterGameplayCalls);

        // Exiting transition resets it
        harness.machine.transitionTo(harness.startMenu);
        assertEquals(1, harness.transition.resetCalls);
    }

    @Test
    void characterGuideAndGameplayStatesDriveStageFacadeLifecycle() {
        Chart chart = new Chart();
        chart.title = "Guide Song";
        chart.bpm = 120f;
        chart.offset = 0f;
        chart.noteSpeed = 520f;
        chart.bulletSpeed = 220f;
        chart.bulletDamage = 10;
        NoteEvent note = new NoteEvent();
        note.beat = 1f;
        note.lane = Lane.LEFT;
        chart.notes.add(note);

        StageFacade stageFacade = new StageFacade(
            new ScoreboardFacade(),
            "Reimu",
            new AudioObserver(null),
            () -> {}
        );

        AtomicBoolean guideReset = new AtomicBoolean(false);
        AtomicInteger guideUpdates = new AtomicInteger(0);
        CharacterGuideState guideState = new CharacterGuideState(
            stageFacade,
            new CharacterGuideActions() {
                @Override
                public void reset() {
                    guideReset.set(true);
                }

                @Override
                public void update(float delta) {
                    guideUpdates.incrementAndGet();
                }

                @Override
                public void render(SpriteBatch batch) {}
            },
            () -> chart
        );
        GameplayState gameplayState = new GameplayState(stageFacade);

        StateMachine<GameState> gameMachine = new StateMachine<>();
        gameMachine.transitionTo(guideState);

        assertTrue(guideReset.get());
        assertTrue(stageFacade.isWaitingToStart());
        guideState.update(0.016f);
        assertEquals(1, guideUpdates.get());

        // Transitioning to GameplayState begins countdown and advances chart
        gameMachine.transitionTo(gameplayState);
        for (int i = 0; i < 8; i++) {
            gameplayState.update(0.5f);
        }
        assertFalse(stageFacade.isWaitingToStart());
        assertTrue(stageFacade.isChartFinished());

        // Returning to another GameState calls GameplayState.exit() -> stops stage
        AtomicBoolean menuEntered = new AtomicBoolean(false);
        gameMachine.transitionTo(new GameState() {
            @Override
            public void enter() {
                menuEntered.set(true);
            }

            @Override
            public void update(float delta) {}

            @Override
            public void render(SpriteBatch batch, ShapeRenderer shapeRenderer, BitmapFont font) {}
        });
        assertTrue(menuEntered.get());
    }
}
