package tankgame.game.model;

public final class InputState {
    public boolean up, down, left, right, shoot;

    public String serialize() {
        return (up ? 1 : 0) + "," + (down ? 1 : 0) + "," + (left ? 1 : 0) + "," + (right ? 1 : 0) + "," + (shoot ? 1 : 0);
    }

    public static InputState parse(String s) {
        InputState st = new InputState();
        try {
            String[] p = s.split(",");
            st.up = "1".equals(p[0]);
            st.down = "1".equals(p[1]);
            st.left = "1".equals(p[2]);
            st.right = "1".equals(p[3]);
            st.shoot = "1".equals(p[4]);
        } catch (Exception ignored) {}
        return st;
    }
}
