package tankgame.net.protocol;

import tankgame.game.model.InputState;
import tankgame.util.Rect;

public final class Codec {
    private Codec(){}

    public static String encodeId(int id) { return "ID:" + id; }
    public static String encodeMap(int w, int h) { return "MAP:" + w + "," + h; }
    public static String encodeWall(Rect r) { return "R:" + r.x + "," + r.y + "," + r.w + "," + r.h; }
    public static String encodeTick(long now) { return "TICK:" + now; }
    public static String encodeWin(int winnerId) { return "WIN:" + winnerId; }

    public static String encodePlayer(int id, int x, int y, int hp, int kills, int dirX, int dirY) {
        return "P:" + id + "," + x + "," + y + "," + hp + "," + kills + "," + dirX + "," + dirY;
    }

    public static String encodeBullet(int id, int ownerId, int x, int y, int vx, int vy, int prevX, int prevY) {
        return "B:" + id + "," + ownerId + "," + x + "," + y + "," + vx + "," + vy + "," + prevX + "," + prevY;
    }

    public static String encodeEnd() { return "END"; }

    public static String encodeInput(InputState in) { return "IN:" + in.serialize(); }
}
