package tankgame.game.world;

import tankgame.game.config.GameConfig;
import tankgame.game.model.Tank;
import tankgame.util.Geom;
import tankgame.util.MathUtil;
import tankgame.util.Rect;

import java.util.List;
import java.util.Random;

public final class WorldFactory {
    private WorldFactory(){}

    public static void initMap(World world) {
        world.walls.clear();

        int W = GameConfig.WORLD_W, H = GameConfig.WORLD_H;
        // border
        world.walls.add(new Rect(0, 0, W, 20));
        world.walls.add(new Rect(0, H - 20, W, 20));
        world.walls.add(new Rect(0, 0, 20, H));
        world.walls.add(new Rect(W - 20, 0, 20, H));

        Random r = new Random();
        for (int i = 0; i < 80; i++) {
            int w = 60 + r.nextInt(120);
            int h = 40 + r.nextInt(100);
            int x = 40 + r.nextInt(W - w - 80);
            int y = 40 + r.nextInt(H - h - 80);
            world.walls.add(new Rect(x, y, w, h));
        }
    }

    public static void spawnRandom(World world, Tank t) {
        Random rnd = new Random();
        int size = GameConfig.TANK_SIZE;
        for (int i = 0; i < 2000; i++) {
            int x = rnd.nextInt(GameConfig.WORLD_W - size);
            int y = rnd.nextInt(GameConfig.WORLD_H - size);
            if (!collidesWalls(x, y, size, size, world.walls)) {
                t.x = x; t.y = y;
                t.dirX = 0; t.dirY = -1;
                return;
            }
        }
        t.x = 20; t.y = 20;
        t.dirX = 0; t.dirY = -1;
    }

    public static boolean collidesWalls(Rect r, List<Rect> walls) {
        return collidesWalls(r.x, r.y, r.w, r.h, walls);
    }

    /** 按坐标与尺寸检测与墙体碰撞，避免在热路径中创建 Rect。 */
    public static boolean collidesWalls(int x, int y, int w, int h, List<Rect> walls) {
        for (Rect wl : walls) if (Geom.intersects(x, y, w, h, wl.x, wl.y, wl.w, wl.h)) return true;
        return false;
    }

    public static Rect clampTankRect(int x, int y) {
        int nx = MathUtil.clamp(x, 0, GameConfig.WORLD_W - GameConfig.TANK_SIZE);
        int ny = MathUtil.clamp(y, 0, GameConfig.WORLD_H - GameConfig.TANK_SIZE);
        return new Rect(nx, ny, GameConfig.TANK_SIZE, GameConfig.TANK_SIZE);
    }
}
