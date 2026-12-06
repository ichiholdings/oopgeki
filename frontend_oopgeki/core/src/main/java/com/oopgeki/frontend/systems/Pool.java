package com.oopgeki.frontend.systems;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.oopgeki.frontend.objects.Notes;
import com.oopgeki.frontend.objects.Obstacle;
import com.oopgeki.frontend.chart.Lane;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;

public class Pool {
    private final Queue<Notes> notesPool;
    private final Queue<Obstacle> bulletPool;
    private final List<Notes> activeNotes;
    private final List<Obstacle> activeBullets;

    public Pool() {
        this.notesPool = new LinkedList<>();
        this.bulletPool = new LinkedList<>();
        this.activeNotes = new ArrayList<>();
        this.activeBullets = new ArrayList<>();
    }

    public Notes spawnNotes(int score, Lane lane, float hitTimeSeconds, float x, float y,
                            float width, float height, float speed) {
        Notes notes;
        if (!notesPool.isEmpty()) {
            notes = notesPool.poll();
            notes.init(score, lane, hitTimeSeconds, x, y, width, height, speed);
        } else {
            notes = new Notes(score, lane, hitTimeSeconds, x, y, width, height, speed);
        }
        activeNotes.add(notes);
        return notes;
    }

    public Obstacle spawnBullet(String name, float x, float y, float width, float height,
                                float speed, int damage) {
        Obstacle bullet;
        if (!bulletPool.isEmpty()) {
            bullet = bulletPool.poll();
            bullet.init(name, x, y, width, height, speed, damage);
        } else {
            bullet = new Obstacle(name, x, y, width, height, speed, damage);
        }
        activeBullets.add(bullet);
        return bullet;
    }

    public void update(float delta) {
        for (Notes notes : activeNotes) {
            notes.update(delta);
        }
        for (Obstacle bullet : activeBullets) {
            bullet.update(delta);
        }
    }

    public void cleanup(float songTime) {
        Iterator<Notes> it = activeNotes.iterator();
        while (it.hasNext()) {
            Notes notes = it.next();
            if (notes.isDestroyed() || notes.isFadeComplete() || notes.isMissed(songTime) || notes.isOutOfBounds()) {
                notes.destroy();
                it.remove();
                notesPool.offer(notes);
            }
        }

        Iterator<Obstacle> it2 = activeBullets.iterator();
        while (it2.hasNext()) {
            Obstacle bullet = it2.next();
            if (bullet.isDestroyed() || bullet.hasHitPlayer() || bullet.isOutOfBounds()) {
                bullet.destroy();
                it2.remove();
                bulletPool.offer(bullet);
            }
        }
    }

    public void update(float delta, float songTime) {
        update(delta);
        cleanup(songTime);
    }

    public void render(SpriteBatch batch) {
        for (Notes notes : activeNotes) {
            if (!notes.isDestroyed()) notes.render(batch);
        }
        for (Obstacle bullet : activeBullets) {
            if (!bullet.isDestroyed()) bullet.render(batch);
        }
    }

    public void clearNotes() {
        Iterator<Notes> it = activeNotes.iterator();
        while (it.hasNext()) {
            Notes notes = it.next();
            notes.destroy();
            it.remove();
            notesPool.offer(notes);
        }
    }

    public void clearBullets() {
        Iterator<Obstacle> it2 = activeBullets.iterator();
        while (it2.hasNext()) {
            Obstacle bullet = it2.next();
            bullet.destroy();
            it2.remove();
            bulletPool.offer(bullet);
        }
    }

    public void freeNotes(Notes notes) {
        if (activeNotes.remove(notes)) {
            notes.destroy();
            notesPool.offer(notes);
        }
    }

    public void freeBullet(Obstacle bullet){
        if (activeBullets.remove(bullet)) {
            bullet.destroy();
            bulletPool.offer(bullet);
        }
    }

    public List<Notes> getActiveNotes() { return activeNotes; }
    public List<Obstacle> getActiveBullets() { return activeBullets; }
    public Queue<Notes> getNotesPool() { return notesPool; }
    public Queue<Obstacle> getBulletPool() { return bulletPool; }
    public int getNotesPoolSize() { return notesPool.size(); }
    public int getBulletPoolSize() { return bulletPool.size(); }
}
