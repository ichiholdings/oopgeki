package com.oopgeki.frontend.states;

/**
 * Lifecycle contract for states managed by a {@link StateMachine}.
 */
public interface ScreenState {
    default void enter() {}

    default void exit() {}
}
