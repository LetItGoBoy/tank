package tankgame.util;

public final class Geom {
    private Geom() {}

    public static boolean intersects(Rect a, Rect b) {
        return intersects(a.x, a.y, a.w, a.h, b.x, b.y, b.w, b.h);
    }

    /** 避免在热路径中创建 Rect，直接使用坐标与尺寸。 */
    public static boolean intersects(int ax, int ay, int aw, int ah, int bx, int by, int bw, int bh) {
        return ax < bx + bw && ax + aw > bx && ay < by + bh && ay + ah > by;
    }
}
