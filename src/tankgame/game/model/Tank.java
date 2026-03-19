package tankgame.game.model;

import tankgame.game.config.GameConfig;

public final class Tank {
    public final int id;
    public int x, y;
    public int hp = GameConfig.MAX_HP;
    public int kills = 0;
    public int dirX = 0, dirY = -1;

    public Tank(int id) { this.id = id; }
}
