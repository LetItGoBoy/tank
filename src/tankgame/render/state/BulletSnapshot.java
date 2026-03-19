package tankgame.render.state;

public final class BulletSnapshot {
    public final int id, ownerId, x, y, vx, vy, prevX, prevY;

    public BulletSnapshot(int id, int ownerId, int x, int y, int vx, int vy, int prevX, int prevY) {
        this.id = id; this.ownerId = ownerId; this.x = x; this.y = y; this.vx = vx; this.vy = vy; this.prevX = prevX; this.prevY = prevY;
    }
}
