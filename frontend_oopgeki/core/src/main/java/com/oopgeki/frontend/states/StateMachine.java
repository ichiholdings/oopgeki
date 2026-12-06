package com.oopgeki.frontend.states;

/**
 * Generic State Pattern context managing transitions and {@code enter}/{@code exit}
 * lifecycle callbacks for {@link ScreenState} implementations.
 */
public class StateMachine<S extends ScreenState> {
    private S currentState;

    /**
     * Transitions to {@code nextState} unless it is null or already active.
     */
    public void transitionTo(S nextState) {
        if (nextState == null || nextState == currentState) {
            return;
        }
        switchTo(nextState);
    }

    /**
     * Exits the current state (if any) and enters {@code initialState} even if it
     * is the same instance as the current state.
     */
    public void resetTo(S initialState) {
        if (initialState == null) {
            return;
        }
        switchTo(initialState);
    }

    private void switchTo(S nextState) {
        if (currentState != null) {
            currentState.exit();
        }
        currentState = nextState;
        currentState.enter();
    }

    public S getCurrentState() {
        return currentState;
    }
}
