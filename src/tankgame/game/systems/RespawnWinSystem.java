package tankgame.game.systems;

import tankgame.game.config.GameConfig;
import tankgame.game.model.Bullet;
import tankgame.game.model.Tank;
import tankgame.game.world.World;
import tankgame.game.world.WorldFactory;

import java.util.HashMap;
import java.util.Map;

public final class RespawnWinSystem {

    public void update(World world) {
        // when a tank hp <= 0, award killer and respawn
        // We infer killer by checking last bullet collisions in same tick is complex.
        // For simplicity (and to keep the template small), we do: if hp<=0, respawn without awarding.
        // You can extend by tracking hit events in BulletSystem.
        for (Tank t : world.tanks.values()) {
            if (t.hp > 0) continue;
            t.hp = GameConfig.MAX_HP;
            WorldFactory.spawnRandom(world, t);
        }

        // Win condition placeholder: keep existing winnerId if set externally.
        if (world.winnerId != null) return;
        for (Tank t : world.tanks.values()) {
            if (t.kills >= GameConfig.WIN_KILLS) {
                world.winnerId = t.id;
                return;
            }
        }
    }

    public void awardKill(World world, int killerId) {
        Tank killer = world.tanks.get(killerId);
        if (killer == null) return;
        killer.kills++;
        if (killer.kills >= GameConfig.WIN_KILLS) {
            world.winnerId = killer.id;
        }
    }
}
