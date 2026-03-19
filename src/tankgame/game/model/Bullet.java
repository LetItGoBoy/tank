package tankgame.game.model;

public final class Bullet {
    public final int id;
    public final int ownerId;
    public int x, y;
    public int vx, vy;
    public int prevX, prevY;

    public Bullet(int id, int ownerId, int x, int y, int vx, int vy) {
        this.id = id;
        this.ownerId = ownerId;
        this.x = x; this.y = y;
        this.vx = vx; this.vy = vy;
        this.prevX = x; this.prevY = y;
    }
}
