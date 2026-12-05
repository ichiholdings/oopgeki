package com.oopgeki.frontend.commands;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Ordered key-to-command mapping for discrete (just-pressed) keyboard actions.
 */
public class CommandBindings {
    private final Map<Integer, Command> bindings = new LinkedHashMap<>();

    public CommandBindings bind(int keyCode, Command command) {
        if (command != null) {
            bindings.put(keyCode, command);
        }
        return this;
    }

    public CommandBindings bind(Command command, int... keyCodes) {
        if (command == null || keyCodes == null) {
            return this;
        }
        for (int keyCode : keyCodes) {
            bindings.put(keyCode, command);
        }
        return this;
    }

    /**
     * Appends all commands whose bound keys were just pressed, without duplicating
     * the same command instance if multiple aliased keys are pressed together.
     */
    public void pollAll(KeySource keys, List<Command> out) {
        if (keys == null || out == null) {
            return;
        }
        for (Map.Entry<Integer, Command> entry : bindings.entrySet()) {
            if (keys.isKeyJustPressed(entry.getKey())) {
                Command command = entry.getValue();
                if (!out.contains(command)) {
                    out.add(command);
                }
            }
        }
    }

    /**
     * Returns the first command in registration order whose bound key was just pressed.
     */
    public Command pollFirst(KeySource keys) {
        if (keys == null) {
            return null;
        }
        for (Map.Entry<Integer, Command> entry : bindings.entrySet()) {
            if (keys.isKeyJustPressed(entry.getKey())) {
                return entry.getValue();
            }
        }
        return null;
    }
}
