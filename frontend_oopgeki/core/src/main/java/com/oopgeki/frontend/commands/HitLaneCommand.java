package com.oopgeki.frontend.commands;

/**
 * Triggers note hit judgment for a single lane.
 */
public class HitLaneCommand implements Command {
    private final LaneJudge judge;
    private final int laneIndex;

    public HitLaneCommand(LaneJudge judge, int laneIndex) {
        this.judge = judge;
        this.laneIndex = laneIndex;
    }

    public int getLaneIndex() {
        return laneIndex;
    }

    @Override
    public void execute() {
        if (judge != null) {
            judge.judgeLane(laneIndex);
        }
    }
}
