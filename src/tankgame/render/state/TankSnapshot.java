package tankgame.render.state;

public final class TankSnapshot {
    public final int id, x, y, hp, kills, dirX, dirY;

    public TankSnapshot(int id, int x, int y, int hp, int kills, int dirX, int dirY) {
        this.id = id; this.x = x; this.y = y; this.hp = hp; this.kills = kills; this.dirX = dirX; this.dirY = dirY;
    }
}
