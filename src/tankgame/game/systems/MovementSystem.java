package tankgame.game.systems;

import tankgame.game.config.GameConfig;
import tankgame.game.model.InputState;
import tankgame.game.model.Tank;
import tankgame.game.world.World;
import tankgame.game.world.WorldFactory;
import tankgame.util.MathUtil;

public final class MovementSystem {
    private static final int TANK_SIZE = GameConfig.TANK_SIZE;
    private static final int MAX_X = GameConfig.WORLD_W - TANK_SIZE;
    private static final int MAX_Y = GameConfig.WORLD_H - TANK_SIZE;

    public void update(World world, Tank t, InputState in) {
        if (in == null) return;

        int dx = 0, dy = 0;
        if (in.left)  dx -= GameConfig.TANK_SPEED;
        if (in.right) dx += GameConfig.TANK_SPEED;
        if (in.up)    dy -= GameConfig.TANK_SPEED;
        if (in.down)  dy += GameConfig.TANK_SPEED;

        if (dx != 0 || dy != 0) {
            t.dirX = Integer.compare(dx, 0);
            t.dirY = Integer.compare(dy, 0);
            if (t.dirX == 0 && t.dirY == 0) t.dirY = -1;
        }

        tryMoveTank(world, t, dx, dy);
    }

    private void tryMoveTank(World world, Tank t, int dx, int dy) {
        if (dx == 0 && dy == 0) return;

        int nx = MathUtil.clamp(t.x + dx, 0, MAX_X);
        int ny = MathUtil.clamp(t.y + dy, 0, MAX_Y);

        if (!WorldFactory.collidesWalls(nx, ny, TANK_SIZE, TANK_SIZE, world.walls)) {
            t.x = nx; t.y = ny;
            return;
        }

        nx = MathUtil.clamp(t.x + dx, 0, MAX_X);
        if (!WorldFactory.collidesWalls(nx, t.y, TANK_SIZE, TANK_SIZE, world.walls)) t.x = nx;

        ny = MathUtil.clamp(t.y + dy, 0, MAX_Y);
        if (!WorldFactory.collidesWalls(t.x, ny, TANK_SIZE, TANK_SIZE, world.walls)) t.y = ny;
    }
}
