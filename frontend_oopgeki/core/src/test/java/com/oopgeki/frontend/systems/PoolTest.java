package com.oopgeki.frontend.systems;

import com.oopgeki.frontend.objects.Notes;
import com.oopgeki.frontend.objects.Obstacle;
import com.oopgeki.frontend.chart.Lane;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;

class PoolTest {

    @Test
    void reusesNotesAndResetsScoredState() {
        Pool pool = new Pool();

        Notes first = pool.spawnNotes(1, Lane.LEFT, 1.0f, 10f, 200f, 50f, 80f, 300f);
        first.setScored(3);
        assertEquals(1, pool.getActiveNotes().size());
        assertEquals(0, pool.getNotesPoolSize());

        pool.freeNotes(first);
        assertEquals(0, pool.getActiveNotes().size());
        assertEquals(1, pool.getNotesPoolSize());

        Notes reused = pool.spawnNotes(2, Lane.RIGHT, 4.5f, 30f, 400f, 60f, 80f, 350f);
        assertSame(first, reused);
        assertEquals(1, pool.getActiveNotes().size());
        assertEquals(0, pool.getNotesPoolSize());
        assertFalse(reused.hasScored());
        assertFalse(reused.isDestroyed());
        assertEquals(Lane.RIGHT, reused.getLane());
        assertEquals(4.5f, reused.getHitTimeSeconds());
    }

    @Test
    void reusesBulletsAndResetsHitState() {
        Pool pool = new Pool();

        Obstacle first = pool.spawnBullet("Bullet", 20f, 300f, 18f, 48f, 400f, 15);
        first.setHitPlayer(true);

        pool.cleanup(1.0f);
        assertEquals(0, pool.getActiveBullets().size());
        assertEquals(1, pool.getBulletPoolSize());

        Obstacle reused = pool.spawnBullet("Bullet2", 40f, 500f, 18f, 48f, 450f, 25);
        assertSame(first, reused);
        assertFalse(reused.hasHitPlayer());
        assertFalse(reused.isDestroyed());
        assertEquals(25, reused.getDamage());
        assertEquals(450f, reused.getSpeed());
    }

    @Test
    void cleanupMovesMissedAndOutOfBoundsEntitiesToPools() {
        Pool pool = new Pool();

        pool.spawnNotes(1, Lane.LEFT, 1.0f, 10f, 100f, 50f, 80f, 100f);
        pool.spawnBullet("Bullet", 20f, -60f, 18f, 48f, 400f, 10);

        pool.cleanup(2.0f);
        assertEquals(0, pool.getActiveNotes().size());
        assertEquals(0, pool.getActiveBullets().size());
        assertEquals(1, pool.getNotesPoolSize());
        assertEquals(1, pool.getBulletPoolSize());
    }

    @Test
    void clearAllReturnsAllActiveObjectsToPools() {
        Pool pool = new Pool();

        pool.spawnNotes(1, Lane.LEFT, 1.0f, 10f, 100f, 50f, 80f, 100f);
        pool.spawnNotes(1, Lane.RIGHT, 2.0f, 60f, 200f, 50f, 80f, 100f);
        pool.spawnBullet("Bullet", 20f, 300f, 18f, 48f, 400f, 10);

        pool.clearNotes();
        pool.clearBullets();
        assertEquals(0, pool.getActiveNotes().size());
        assertEquals(0, pool.getActiveBullets().size());
        assertEquals(2, pool.getNotesPoolSize());
        assertEquals(1, pool.getBulletPoolSize());
    }
}
