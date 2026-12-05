package com.oopgeki.frontend.commands;

import com.badlogic.gdx.Input;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InputHandlerTest {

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
    }

    @Test
    void laneKeysDispatchHitLaneCommandsForMatchingLanes() {
        FakeKeySource keys = new FakeKeySource();
        List<Integer> judgedLanes = new ArrayList<>();
        InputHandler handler = new InputHandler(
            keys,
            () -> null,
            judgedLanes::add,
            () -> {},
            () -> {},
            () -> {}
        );

        keys.justPressed.add(Input.Keys.D);
        keys.justPressed.add(Input.Keys.J);

        for (Command command : handler.pollLaneCommands()) {
            command.execute();
        }

        assertEquals(List.of(0, 2), judgedLanes);
    }

    @Test
    void movementKeysProduceLeftRightAndCancelOut() {
        FakeKeySource keys = new FakeKeySource();
        InputHandler handler = new InputHandler(
            keys,
            () -> null,
            lane -> {},
            () -> {},
            () -> {},
            () -> {}
        );

        keys.pressed.add(Input.Keys.S);
        List<Command> leftCommands = handler.pollMovementCommands(0.016f);
        assertEquals(1, leftCommands.size());
        assertEquals(-1f, ((MoveCommand) leftCommands.get(0)).getDirection());

        keys.pressed.clear();
        keys.pressed.add(Input.Keys.RIGHT);
        List<Command> rightCommands = handler.pollMovementCommands(0.016f);
        assertEquals(1, rightCommands.size());
        assertEquals(1f, ((MoveCommand) rightCommands.get(0)).getDirection());

        keys.pressed.add(Input.Keys.LEFT);
        assertTrue(handler.pollMovementCommands(0.016f).isEmpty());
    }

    @Test
    void controlCommandsRespectStateAndDeduplicateAliases() {
        FakeKeySource keys = new FakeKeySource();
        AtomicInteger starts = new AtomicInteger();
        AtomicInteger restarts = new AtomicInteger();
        AtomicInteger menuExits = new AtomicInteger();

        InputHandler handler = new InputHandler(
            keys,
            () -> null,
            lane -> {},
            starts::incrementAndGet,
            restarts::incrementAndGet,
            menuExits::incrementAndGet
        );

        keys.justPressed.add(Input.Keys.ENTER);
        keys.justPressed.add(Input.Keys.SPACE);
        keys.justPressed.add(Input.Keys.R);
        keys.justPressed.add(Input.Keys.ESCAPE);

        // Waiting state: start (once despite ENTER + SPACE) and ESCAPE fire; R does not.
        for (Command command : handler.pollControlCommands(true, false)) {
            command.execute();
        }
        assertEquals(1, starts.get());
        assertEquals(0, restarts.get());
        assertEquals(1, menuExits.get());

        // End screen state: restart and ESCAPE fire; start does not.
        for (Command command : handler.pollControlCommands(false, true)) {
            command.execute();
        }
        assertEquals(1, starts.get());
        assertEquals(1, restarts.get());
        assertEquals(2, menuExits.get());
    }

    @Test
    void commandBindingsPollFirstRespectsRegistrationOrder() {
        FakeKeySource keys = new FakeKeySource();
        List<String> log = new ArrayList<>();
        CommandBindings bindings = new CommandBindings()
            .bind(Input.Keys.A, () -> log.add("first"))
            .bind(Input.Keys.D, () -> log.add("second"));

        assertNull(bindings.pollFirst(keys));

        keys.justPressed.add(Input.Keys.D);
        keys.justPressed.add(Input.Keys.A);

        Command triggered = bindings.pollFirst(keys);
        assertNotNull(triggered);
        triggered.execute();
        assertEquals(List.of("first"), log);
    }
}
