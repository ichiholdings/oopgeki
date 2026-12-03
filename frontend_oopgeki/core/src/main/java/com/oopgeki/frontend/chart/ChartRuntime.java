package com.oopgeki.frontend.chart;

import com.badlogic.gdx.utils.Array;

/**
 * Converts chart hit times into gameplay spawn times and releases each event once.
 *
 * <p>The chart stores when an event must reach the hit line. Gameplay has to spawn
 * it earlier by the time it takes to travel there. Events are sorted by spawn time
 * rather than beat because bullets may have different speeds.</p>
 */

public class ChartRuntime {

    public static final float END_TAIL_SECONDS = 0.75f;

    public static class ScheduledSpawn {
        public final float spawnTime;
        public final ChartEvent event;

        ScheduledSpawn(float spawnTime, ChartEvent event) {
            this.spawnTime = spawnTime;
            this.event = event;
        }
    }

    private final Chart chart;
    private final float noteSpawnY;
    private final float hitLineY;
    private final float bulletSpawnY;
    private final float playerY;

    private final Array<ScheduledSpawn> scheduledSpawns = new Array<>();
    private int nextSpawn = 0;

    public ChartRuntime(Chart chart, float noteSpawnY, float hitLineY,
                        float bulletSpawnY, float playerY) {
        this.chart = chart;
        this.noteSpawnY = noteSpawnY;
        this.hitLineY = hitLineY;
        this.bulletSpawnY = bulletSpawnY;
        this.playerY = playerY;
        schedule();
    }

    private void schedule() {
        if (chart.notes != null) {
            for (NoteEvent note : chart.notes) {
                if (note == null) continue;
                scheduledSpawns.add(new ScheduledSpawn(noteSpawnTime(note), note));
            }
        }
        if (chart.bullets != null) {
            for (BulletEvent bullet : chart.bullets) {
                if (bullet == null) continue;
                scheduledSpawns.add(new ScheduledSpawn(bulletSpawnTime(bullet), bullet));
            }
        }
        scheduledSpawns.sort((first, second) -> Float.compare(first.spawnTime, second.spawnTime));
    }

    public float noteSpawnTime(NoteEvent note) {
        float travelTime = Math.max(0f, (noteSpawnY - hitLineY) / chart.noteSpeed);
        return chart.secondsOf(note.beat) - travelTime;
    }

    public float bulletSpawnTime(BulletEvent bullet) {
        float speed = bullet.speed == null ? chart.bulletSpeed : bullet.speed;
        float travelTime = Math.max(0f, (bulletSpawnY - playerY) / speed);
        return chart.secondsOf(bullet.beat) - travelTime;
    }

    public float spawnTimeOf(ChartEvent event) {
        if (event instanceof NoteEvent note) {
            return noteSpawnTime(note);
        }
        if (event instanceof BulletEvent bullet) {
            return bulletSpawnTime(bullet);
        }
        return chart.secondsOf(event.beat);
    }

    /**
     * Returns every event whose spawn time has been reached since the previous call.
     */
    public Array<ChartEvent> advance(float songTimeSeconds) {
        Array<ChartEvent> due = new Array<>();
        while (nextSpawn < scheduledSpawns.size
                && scheduledSpawns.get(nextSpawn).spawnTime <= songTimeSeconds) {
            due.add(scheduledSpawns.get(nextSpawn).event);
            nextSpawn++;
        }
        return due;
    }

    public boolean isFinished(float songTimeSeconds) {
        return songTimeSeconds >= chart.durationSeconds() + END_TAIL_SECONDS;
    }

    public Chart getChart() {
        return chart;
    }

    public int getScheduledSpawnCount() {
        return scheduledSpawns.size;
    }

    public int getRemainingSpawnCount() {
        return scheduledSpawns.size - nextSpawn;
    }
}
