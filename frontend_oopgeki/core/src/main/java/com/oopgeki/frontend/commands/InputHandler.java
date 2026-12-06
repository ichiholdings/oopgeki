package com.oopgeki.frontend.commands;

import com.badlogic.gdx.Input;
import com.oopgeki.frontend.objects.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Translates gameplay keyboard input into {@link Command} instances.
 */
public class InputHandler {
    public static final int[] LANE_KEYS = {
        Input.Keys.D,
        Input.Keys.F,
        Input.Keys.J,
        Input.Keys.K
    };

    private final KeySource keys;
    private final MoveCommand moveCommand;
    private final CommandBindings alwaysActiveBindings = new CommandBindings();
    private final CommandBindings waitingBindings = new CommandBindings();
    private final CommandBindings endScreenBindings = new CommandBindings();
    private final CommandBindings laneBindings = new CommandBindings();
    private final List<Command> activeCommands = new ArrayList<>();

    public InputHandler(
        Supplier<Player> playerSupplier,
        LaneJudge laneJudge,
        Command startCommand,
        Command restartCommand,
        Command menuCommand
    ) {
        this(KeySource.GDX, playerSupplier, laneJudge, startCommand, restartCommand, menuCommand);
    }

    public InputHandler(
        KeySource keys,
        Supplier<Player> playerSupplier,
        LaneJudge laneJudge,
        Command startCommand,
        Command restartCommand,
        Command menuCommand
    ) {
        this.keys = keys == null ? KeySource.GDX : keys;
        this.moveCommand = new MoveCommand(playerSupplier, 0f);

        alwaysActiveBindings.bind(Input.Keys.ESCAPE, menuCommand);
        waitingBindings.bind(startCommand, Input.Keys.ENTER, Input.Keys.SPACE);
        endScreenBindings.bind(Input.Keys.R, restartCommand);

        for (int lane = 0; lane < LANE_KEYS.length; lane++) {
            laneBindings.bind(LANE_KEYS[lane], new HitLaneCommand(laneJudge, lane));
        }
    }

    /**
     * Polls flow/state commands (menu exit, countdown start, level restart).
     */
    public List<Command> pollControlCommands(boolean canStart, boolean canRestart) {
        activeCommands.clear();
        alwaysActiveBindings.pollAll(keys, activeCommands);
        if (canStart) {
            waitingBindings.pollAll(keys, activeCommands);
        }
        if (canRestart) {
            endScreenBindings.pollAll(keys, activeCommands);
        }
        return activeCommands;
    }

    /**
     * Polls player movement commands during active play.
     */
    public List<Command> pollMovementCommands(float delta) {
        activeCommands.clear();

        float amount = 0f;
        if (keys.isKeyPressed(Input.Keys.S) || keys.isKeyPressed(Input.Keys.LEFT)) {
            amount--;
        }
        if (keys.isKeyPressed(Input.Keys.L) || keys.isKeyPressed(Input.Keys.RIGHT)) {
            amount++;
        }

        if (amount != 0f) {
            moveCommand.configure(amount, delta);
            activeCommands.add(moveCommand);
        }

        return activeCommands;
    }

    /**
     * Polls note-lane hit commands during active play.
     */
    public List<Command> pollLaneCommands() {
        activeCommands.clear();
        laneBindings.pollAll(keys, activeCommands);
        return activeCommands;
    }
}
