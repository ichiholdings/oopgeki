package com.oopgeki.frontend.commands;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;

import java.util.ArrayList;
import java.util.List;

public class InputHandler {
    public static final int[] LANE_KEYS = {
        Input.Keys.D,
        Input.Keys.F,
        Input.Keys.J,
        Input.Keys.K
    };

    private final MoveCommand moveCommand = new MoveCommand(0);

    private final List<Command> activeCommands = new ArrayList<>();

    public InputHandler() {}

    public List<Command> handleInput(float delta) {
        activeCommands.clear();

        if (Gdx.input == null) {
            return activeCommands;
        }

        float amount = 0;

        // Move left with S or the left arrow.
        if (Gdx.input.isKeyPressed(Input.Keys.S) || Gdx.input.isKeyPressed(Input.Keys.LEFT)) {
            amount--;
        }

        // Move right with L or the right arrow.
        if (Gdx.input.isKeyPressed(Input.Keys.L) || Gdx.input.isKeyPressed(Input.Keys.RIGHT)) {
            amount++;
        }

        if (amount != 0) {
            moveCommand.setDirection(amount);
            activeCommands.add(moveCommand);
        }

        return activeCommands;
    }

    public boolean isLaneKeyJustPressed(int laneIndex) {
        return Gdx.input != null
            && laneIndex >= 0
            && laneIndex < LANE_KEYS.length
            && Gdx.input.isKeyJustPressed(LANE_KEYS[laneIndex]);
    }
}
