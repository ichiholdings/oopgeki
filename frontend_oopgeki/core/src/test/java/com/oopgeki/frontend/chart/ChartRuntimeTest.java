package com.oopgeki.frontend.chart;

import com.badlogic.gdx.utils.Array;
import org.junit.jupiter.api.Test;

import static com.oopgeki.frontend.chart.Lane.LEFT;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ChartRuntimeTest {

    private static final float NOTE_SPAWN_Y = 930f;
    private static final float HIT_LINE_Y = 50f;
    private static final float BULLET_SPAWN_Y = 820f;
    private static final float PLAYER_Y = 50f;

    @Test
    void convertsHitTimesToSpawnTimes() {
        Chart chart = chart(120f, 0.5f);
        NoteEvent note = note(4f, LEFT);
        BulletEvent bullet = bullet(8f, 240f, 220f);
        chart.notes.add(note);
        chart.bullets.add(bullet);

        ChartRuntime runtime = runtime(chart);

        float noteLead = (NOTE_SPAWN_Y - HIT_LINE_Y) / chart.noteSpeed;
        float bulletLead = (BULLET_SPAWN_Y - PLAYER_Y) / bullet.speed;

        assertEquals(chart.secondsOf(4f) - noteLead, runtime.noteSpawnTime(note), 0.0001f);
        assertEquals(chart.secondsOf(8f) - bulletLead, runtime.bulletSpawnTime(bullet), 0.0001f);
    }

    @Test
    void emitsEventsOnlyWhenTheirSpawnTimeIsReached() {
        Chart chart = chart(120f, 0f);
        NoteEvent note = note(4f, LEFT);
        chart.notes.add(note);

        ChartRuntime runtime = runtime(chart);

        assertEquals(0, runtime.advance(0.2f).size);
        Array<ChartEvent> due = runtime.advance(0.4f);
        assertEquals(1, due.size);
        assertSame(note, due.first());
        assertEquals(0, runtime.advance(2.0f).size);
    }

    @Test
    void ordersSpawnsBySpawnTimeNotByBeat() {
        Chart chart = chart(120f, 0f);
        BulletEvent slowEarlySpawn = bullet(10f, 100f, 100f);
        BulletEvent fastLateSpawn = bullet(6f, 200f, 1000f);
        chart.bullets.add(fastLateSpawn);
        chart.bullets.add(slowEarlySpawn);

        ChartRuntime runtime = runtime(chart);

        Array<ChartEvent> atStart = runtime.advance(0f);
        assertEquals(1, atStart.size);
        assertSame(slowEarlySpawn, atStart.first());

        Array<ChartEvent> later = runtime.advance(2.5f);
        assertEquals(1, later.size);
        assertSame(fastLateSpawn, later.first());
    }

    @Test
    void emitsEachSpawnAtMostOnce() {
        Chart chart = chart(120f, 0f);
        chart.notes.add(note(1f, LEFT));
        chart.notes.add(note(2f, LEFT));

        ChartRuntime runtime = runtime(chart);

        assertEquals(2, runtime.advance(10f).size);
        assertEquals(0, runtime.advance(10f).size);
        assertEquals(0, runtime.getRemainingSpawnCount());
    }

    @Test
    void finishesAfterLastHitPlusTail() {
        Chart chart = chart(120f, 0.5f);
        chart.notes.add(note(4f, LEFT));

        ChartRuntime runtime = runtime(chart);
        float lastHit = chart.durationSeconds();

        assertFalse(runtime.isFinished(lastHit + 0.5f));
        assertTrue(runtime.isFinished(lastHit + ChartRuntime.END_TAIL_SECONDS + 0.01f));
    }

    private static ChartRuntime runtime(Chart chart) {
        return new ChartRuntime(chart, NOTE_SPAWN_Y, HIT_LINE_Y, BULLET_SPAWN_Y, PLAYER_Y);
    }

    private static Chart chart(float bpm, float offset) {
        Chart chart = new Chart();
        chart.bpm = bpm;
        chart.offset = offset;
        return chart;
    }

    private static NoteEvent note(float beat, Lane lane) {
        NoteEvent note = new NoteEvent();
        note.beat = beat;
        note.lane = lane;
        return note;
    }

    private static BulletEvent bullet(float beat, float x, float speed) {
        BulletEvent bullet = new BulletEvent();
        bullet.beat = beat;
        bullet.x = x;
        bullet.speed = speed;
        return bullet;
    }
}
