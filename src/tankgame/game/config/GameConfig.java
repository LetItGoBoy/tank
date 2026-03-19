package tankgame.game.config;

public final class GameConfig {
    private GameConfig(){}

    public static final int WORLD_W = 3000;
    public static final int WORLD_H = 2000;

    public static final int VIEW_W = 900;
    public static final int VIEW_H = 650;

    public static final int TANK_SIZE = 16;
    public static final int TANK_SPEED = 3;

    public static final int BULLET_SPEED = 12;
    public static final int BULLET_R = 5;
    public static final int MAX_HP = 3;
    public static final int WIN_KILLS = 5;
    public static final long SHOT_CD_MS = 220;

    public static final int TICK_MS = 33; // ~30 fps
}
