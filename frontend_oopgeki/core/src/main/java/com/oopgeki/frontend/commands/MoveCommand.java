package com.oopgeki.frontend.commands;

import com.oopgeki.frontend.objects.Player;

import java.util.function.Supplier;

/**
 * Moves the active player horizontally for the current frame delta.
 */
public class MoveCommand implements Command {
    private final Supplier<Player> playerSupplier;
    private float direction;
    private float delta;

    public MoveCommand(Player player, float direction) {
        this(() -> player, direction);
    }

    public MoveCommand(Supplier<Player> playerSupplier, float direction) {
        this.playerSupplier = playerSupplier;
        this.direction = direction;
    }

    public void setDirection(float direction) {
        this.direction = direction;
    }

    public void configure(float direction, float delta) {
        this.direction = direction;
        this.delta = delta;
    }

    public float getDirection() {
        return direction;
    }

    @Override
    public void execute() {
        Player player = playerSupplier.get();
        if (player != null) {
            player.move(direction, delta);
        }
    }
}
