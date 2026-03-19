package tankgame.game.loop;

import tankgame.game.model.InputState;
import tankgame.game.model.Tank;
import tankgame.game.systems.BulletSystem;
import tankgame.game.systems.MovementSystem;
import tankgame.game.systems.RespawnWinSystem;
import tankgame.game.systems.ShootingSystem;
import tankgame.game.world.World;

public final class GameLoop {
    private final World world;
    private final MovementSystem movementSystem = new MovementSystem();
    private final ShootingSystem shootingSystem = new ShootingSystem();
    private final BulletSystem bulletSystem = new BulletSystem();
    private final RespawnWinSystem respawnWinSystem = new RespawnWinSystem();

    public GameLoop(World world) {
        this.world = world;
    }

    public void tick(long nowMs) {
        for (Tank t : world.tanks.values()) {
            InputState in = world.inputs.get(t.id);
            movementSystem.update(world, t, in);
            shootingSystem.update(world, t, in, nowMs);
        }

        bulletSystem.update(world);
        respawnWinSystem.update(world);
    }

    public World world() { return world; }
    public RespawnWinSystem respawnWinSystem() { return respawnWinSystem; }
}
