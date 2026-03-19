package tankgame.game.systems;

import tankgame.game.config.GameConfig;
import tankgame.game.model.Bullet;
import tankgame.game.model.InputState;
import tankgame.game.model.Tank;
import tankgame.game.world.World;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;

public final class ShootingSystem {
    private final AtomicInteger bulletCounter = new AtomicInteger(1);
    private final Map<Integer, Long> lastShotMs = new ConcurrentHashMap<>();

    public void update(World world, Tank t, InputState in, long nowMs) {
        if (in == null) return;
        if (!in.shoot) return;
        if (world.winnerId != null) return;

        long last = lastShotMs.getOrDefault(t.id, 0L);
        if (nowMs - last < GameConfig.SHOT_CD_MS) return;
        lastShotMs.put(t.id, nowMs);

        spawnBullet(world, t);
    }

    private void spawnBullet(World world, Tank t) {
        int id = bulletCounter.getAndIncrement();
        int cx = t.x + GameConfig.TANK_SIZE / 2;
        int cy = t.y + GameConfig.TANK_SIZE / 2;

        int dx = t.dirX, dy = t.dirY;
        if (dx == 0 && dy == 0) dy = -1;

        Bullet b = new Bullet(id, t.id, cx, cy, dx * GameConfig.BULLET_SPEED, dy * GameConfig.BULLET_SPEED);
        world.bullets.put(id, b);
    }
}
