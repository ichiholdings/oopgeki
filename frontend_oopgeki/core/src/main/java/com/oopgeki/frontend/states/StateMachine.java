package com.oopgeki.frontend.states;

public class StateMachine<S extends ScreenState> {
    private S currentState;

    public void transitionTo(S nextState) {
        if (nextState == null || nextState == currentState) {
            return;
        }
        switchTo(nextState);
    }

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
