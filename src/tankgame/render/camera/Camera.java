package tankgame.render.camera;

import tankgame.util.MathUtil;

public final class Camera {
    private int x, y;

    public void follow(int targetX, int targetY, int viewW, int viewH, int worldW, int worldH) {
        int camX = targetX - viewW / 2;
        int camY = targetY - viewH / 2;
        camX = MathUtil.clamp(camX, 0, Math.max(0, worldW - viewW));
        camY = MathUtil.clamp(camY, 0, Math.max(0, worldH - viewH));
        this.x = camX;
        this.y = camY;
    }

    public int x(){ return x; }
    public int y(){ return y; }
}
