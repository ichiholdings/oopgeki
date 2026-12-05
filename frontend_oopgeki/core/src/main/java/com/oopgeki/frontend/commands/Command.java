package com.oopgeki.frontend.commands;

/**
 * Encapsulates a user-triggered action whose receiver is bound to the command.
 */
@FunctionalInterface
public interface Command {
    void execute();
}
