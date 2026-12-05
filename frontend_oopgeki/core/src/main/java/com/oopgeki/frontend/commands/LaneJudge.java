package com.oopgeki.frontend.commands;

/**
 * Receiver interface for judging note hits on a specific lane.
 */
@FunctionalInterface
public interface LaneJudge {
    void judgeLane(int laneIndex);
}
