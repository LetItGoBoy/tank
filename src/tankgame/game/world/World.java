package tankgame.game.world;

import tankgame.game.config.GameConfig;
import tankgame.game.model.Bullet;
import tankgame.game.model.InputState;
import tankgame.game.model.Tank;
import tankgame.util.Rect;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class World {
    public final int worldW = GameConfig.WORLD_W;
    public final int worldH = GameConfig.WORLD_H;

    public final Map<Integer, Tank> tanks = new ConcurrentHashMap<>();
    public final Map<Integer, InputState> inputs = new ConcurrentHashMap<>();
    public final Map<Integer, Bullet> bullets = new ConcurrentHashMap<>();
    public final List<Rect> walls = new CopyOnWriteArrayList<>();

    public volatile Integer winnerId = null;

    public World() {}
}
