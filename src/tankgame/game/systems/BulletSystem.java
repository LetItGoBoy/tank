package tankgame.game.systems;

import tankgame.game.config.GameConfig;
import tankgame.game.model.Bullet;
import tankgame.game.model.Tank;
import tankgame.game.world.World;
import tankgame.game.world.WorldFactory;
import tankgame.util.Geom;

import java.util.ArrayList;
import java.util.List;

public final class BulletSystem {
    private static final int BULLET_D = GameConfig.BULLET_R * 2;

    public void update(World world) {
        List<Integer> toRemove = new ArrayList<>();

        for (Bullet b : world.bullets.values()) {
            int oldX = b.x, oldY = b.y;
            b.x += b.vx;
            b.y += b.vy;

            if (b.x < 0 || b.y < 0 || b.x > GameConfig.WORLD_W || b.y > GameConfig.WORLD_H) {
                toRemove.add(b.id);
                continue;
            }

            int bx = b.x - GameConfig.BULLET_R, by = b.y - GameConfig.BULLET_R;
            if (WorldFactory.collidesWalls(bx, by, BULLET_D, BULLET_D, world.walls)) {
                toRemove.add(b.id);
                continue;
            }

            for (Tank t : world.tanks.values()) {
                if (t.id == b.ownerId) continue;
                if (Geom.intersects(bx, by, BULLET_D, BULLET_D, t.x, t.y, GameConfig.TANK_SIZE, GameConfig.TANK_SIZE)) {
                    t.hp--;
                    toRemove.add(b.id);
                    break;
                }
            }

            b.prevX = oldX;
            b.prevY = oldY;
        }

        for (Integer id : toRemove) world.bullets.remove(id);
    }
}
