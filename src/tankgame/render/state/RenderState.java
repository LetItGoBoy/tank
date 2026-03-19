package tankgame.render.state;

import tankgame.util.Rect;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public final class RenderState {
    public volatile int worldW = 3000;
    public volatile int worldH = 2000;
    public volatile long lastTick = 0;
    public volatile Integer myId = null;
    public volatile Integer winnerId = null;

    public final ConcurrentHashMap<Integer, TankSnapshot> tanks = new ConcurrentHashMap<>();
    public final ConcurrentHashMap<Integer, BulletSnapshot> bullets = new ConcurrentHashMap<>();
    public final List<Rect> walls = Collections.synchronizedList(new ArrayList<>());

    public void reset() {
        tanks.clear();
        bullets.clear();
        walls.clear();
        winnerId = null;
        lastTick = 0;
        myId = null;
        worldW = 3000;
        worldH = 2000;
    }
}
