package com.oopgeki.frontend.systems;

import com.oopgeki.frontend.Notes;
import com.oopgeki.frontend.Obstacle;
import com.oopgeki.frontend.Player;
import com.oopgeki.frontend.ScoreService;

/**
 * Mediator that centralizes collision resolution and note-hit judgment
 * between {@link Player}, {@link Pool} entities, and {@link ScoreService}.
 */
public class CollisionReferee {

    /**
     * Evaluates bullet-to-player collisions and missed notes for the current frame.
     */
    public void resolveCollisions(Player player, Pool pool, ScoreService scoreService, float songTime) {
        if (player == null || pool == null || scoreService == null) {
            return;
        }

        if (!player.isDead()) {
            for (Obstacle bullet : pool.getActiveBullets()) {
                if (bullet.hasHitPlayer()) {
                    continue;
                }
                if (!bullet.getHitbox().overlaps(player.getHitbox())) {
                    continue;
                }

                bullet.setHitPlayer(true);
                player.takeDamage(bullet.getDamage());
                scoreService.obstacleHit(bullet.getDamage());

                if (player.isDead()) {
                    break;
                }
            }
        }

        for (Notes note : pool.getActiveNotes()) {
            if (note.isMissed(songTime)) {
                scoreService.recordNoteMiss();
            }
        }
    }

    /**
     * Judges the closest unscored note in the given lane against {@link ScoreService#HIT_WINDOW}.
     *
     * @return the resulting {@link ScoreService.HitJudgment}, or {@code null} if no note was in range
     */
    public ScoreService.HitJudgment judgeLane(int lane, Pool pool, ScoreService scoreService, float songTime) {
        if (pool == null || scoreService == null) {
            return null;
        }

        Notes best = null;
        float bestDifference = Float.MAX_VALUE;

        for (Notes note : pool.getActiveNotes()) {
            if (note.hasScored()) {
                continue;
            }
            if (note.getLane() == null || note.getLane().column != lane) {
                continue;
            }

            float difference = Math.abs(songTime - note.getHitTimeSeconds());
            if (difference <= ScoreService.HIT_WINDOW && difference < bestDifference) {
                best = note;
                bestDifference = difference;
            }
        }

        if (best == null) {
            return null;
        }

        ScoreService.HitJudgment judgment = scoreService.recordNoteHit(bestDifference);
        if (judgment != null) {
            best.setScored(judgment.getPoints());
        }
        return judgment;
    }
}
