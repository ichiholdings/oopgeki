
package com.oopgeki.frontend.systems;

import com.badlogic.gdx.math.Rectangle;
import com.oopgeki.frontend.objects.Notes;
import com.oopgeki.frontend.objects.Obstacle;
import com.oopgeki.frontend.objects.Player;

public class CollisionReferee {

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

    public ScoreService.HitJudgment judgeLane(int lane, Rectangle hitZone, Pool pool, ScoreService scoreService) {

        if (hitZone == null || pool == null || scoreService == null) {
            return null;
        }

        Notes best = null;
        float bestOverlap = 0f;

        for (Notes note : pool.getActiveNotes()) {

            if (note.hasScored()) {
                continue;
            }

            if (note.getLane() == null ||
                note.getLane().column != lane) {
                continue;
            }

            float overlap = scoreService.calculateOverlap(note.getHitbox(), hitZone);

            if (overlap >= ScoreService.OK_THRESHOLD && overlap > bestOverlap) {
                best = note;
                bestOverlap = overlap;
            }
        }

        if (best == null) {
            return null;
        }

        ScoreService.HitJudgment judgment = scoreService.recordNoteHit(best.getHitbox(), hitZone);

        if (judgment != null) {
            best.setScored(judgment.getPoints());
        }
        return judgment;
    }
}
