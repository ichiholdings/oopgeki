package com.oopgeki.frontend.systems;

import com.oopgeki.frontend.Notes;
import com.oopgeki.frontend.Obstacle;
import com.oopgeki.frontend.Player;
import com.oopgeki.frontend.ScoreService;
import com.oopgeki.frontend.chart.Lane;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CollisionRefereeTest {

    @Test
    void resolvesBulletCollisionsAndMissedNotes() {
        CollisionReferee referee = new CollisionReferee();
        Pool pool = new Pool();
        Player player = new Player("Reimu", 100, 0);
        ScoreService scoreService = new ScoreService(10);

        Obstacle hitBullet = pool.spawnBullet("Bullet", 30f, 50f, 18f, 48f, 200f, 25);
        pool.spawnNotes(1, Lane.LEFT, 1.0f, 10f, 50f, 50f, 80f, 300f);

        referee.resolveCollisions(player, pool, scoreService, 2.0f);

        assertTrue(hitBullet.hasHitPlayer());
        assertEquals(75, player.getHp());
        assertEquals(9L, scoreService.getScore());
        assertEquals(1, scoreService.getMissCount());
    }

    @Test
    void judgesClosestNoteInLaneAndPreventsDoubleScoring() {
        CollisionReferee referee = new CollisionReferee();
        Pool pool = new Pool();
        ScoreService scoreService = new ScoreService();

        Notes closer = pool.spawnNotes(1, Lane.MID_LEFT, 2.00f, 10f, 50f, 50f, 80f, 300f);
        Notes farther = pool.spawnNotes(1, Lane.MID_LEFT, 2.15f, 10f, 120f, 50f, 80f, 300f);

        ScoreService.HitJudgment first = referee.judgeLane(Lane.MID_LEFT.column, pool, scoreService, 2.02f);
        assertEquals(ScoreService.HitJudgment.PERFECT, first);
        assertTrue(closer.hasScored());
        assertEquals(3L, scoreService.getScore());

        ScoreService.HitJudgment second = referee.judgeLane(Lane.MID_LEFT.column, pool, scoreService, 2.02f);
        assertEquals(ScoreService.HitJudgment.OK, second);
        assertTrue(farther.hasScored());
        assertEquals(4L, scoreService.getScore());

        assertNull(referee.judgeLane(Lane.MID_LEFT.column, pool, scoreService, 2.02f));
    }
}
