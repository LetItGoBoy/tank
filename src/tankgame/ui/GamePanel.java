package tankgame.ui;

import tankgame.client.ClientState;
import tankgame.game.config.GameConfig;
import tankgame.render.camera.Camera;
import tankgame.render.state.BulletSnapshot;
import tankgame.render.state.RenderState;
import tankgame.render.state.TankSnapshot;
import tankgame.util.Rect;

import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;

public final class GamePanel extends JPanel {
    private static final Color GRID_COLOR = new Color(255, 255, 255, 10);
    private static final Color WALL_COLOR = new Color(90, 95, 120);
    private static final Color BULLET_TRAIL_COLOR = new Color(255, 255, 255, 150);
    private static final Color TANK_ME_COLOR = new Color(255, 80, 80);
    private static final Color TANK_OTHER_COLOR = new Color(80, 160, 255);
    private static final Color HP_TEXT_COLOR = new Color(255, 255, 255, 220);
    private static final Color WINNER_COLOR = new Color(255, 215, 0);
    private static final Font HP_FONT = new Font("Consolas", Font.BOLD, 12);
    private static final Font WINNER_FONT = new Font("Microsoft YaHei", Font.BOLD, 44);
    private static final BasicStroke STROKE_THICK = new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);
    private static final BasicStroke STROKE_THIN = new BasicStroke(1f);

    private static final int BULLET_R = GameConfig.BULLET_R;
    private static final int BULLET_R_PAD = BULLET_R + 1;
    private static final int TANK_HALF = GameConfig.TANK_SIZE / 2;

    private static final Font HUD_FONT = new Font("Consolas", Font.PLAIN, 12);
    private static final Color HUD_BG = new Color(0, 0, 0, 160);
    private static final Color HUD_FG = new Color(220, 220, 220);

    private final ClientState state;
    private final Camera camera = new Camera();

    private long lastFpsTime = 0;
    private int frameCount = 0;
    private int currentFps = 0;

    private long lastSeenServerTick = -1;
    private TankSnapshot prevMe = null;
    private TankSnapshot currMe = null;
    private long meLerpStartMs = 0;

    public GamePanel(ClientState state) {
        this.state = state;
        setFocusable(true);
        setBackground(new Color(20, 20, 26));

        addKeyListener(new KeyAdapter() {
            @Override public void keyPressed(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W, KeyEvent.VK_UP -> state.input.up = true;
                    case KeyEvent.VK_S, KeyEvent.VK_DOWN -> state.input.down = true;
                    case KeyEvent.VK_A, KeyEvent.VK_LEFT -> state.input.left = true;
                    case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> state.input.right = true;
                    case KeyEvent.VK_SPACE -> state.input.shoot = true;
                }
            }
            @Override public void keyReleased(KeyEvent e) {
                switch (e.getKeyCode()) {
                    case KeyEvent.VK_W, KeyEvent.VK_UP -> state.input.up = false;
                    case KeyEvent.VK_S, KeyEvent.VK_DOWN -> state.input.down = false;
                    case KeyEvent.VK_A, KeyEvent.VK_LEFT -> state.input.left = false;
                    case KeyEvent.VK_D, KeyEvent.VK_RIGHT -> state.input.right = false;
                    case KeyEvent.VK_SPACE -> state.input.shoot = false;
                }
            }
        });

        // repaint timer
        new Timer(16, e -> repaint()).start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        long now = System.currentTimeMillis();
        frameCount++;
        if (lastFpsTime == 0) lastFpsTime = now;
        if (now - lastFpsTime >= 1000) {
            currentFps = (int) Math.round(frameCount * 1000.0 / (now - lastFpsTime));
            frameCount = 0;
            lastFpsTime = now;
        }

        var rs = state.render;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int camX = 0, camY = 0;
        TankSnapshot rawMe = (rs.myId != null) ? rs.tanks.get(rs.myId) : null;

        long serverTick = rs.lastTick;
        if (serverTick != lastSeenServerTick) {
            lastSeenServerTick = serverTick;
            if (rawMe != null) {
                prevMe = (currMe != null) ? currMe : rawMe;
                currMe = rawMe;
                meLerpStartMs = now;
            }
        }

        int meX = (rawMe != null) ? rawMe.x : 0;
        int meY = (rawMe != null) ? rawMe.y : 0;
        if (prevMe != null && currMe != null && rawMe != null) {
            double alpha = (now - meLerpStartMs) / (double) GameConfig.TICK_MS;
            if (alpha < 0) alpha = 0;
            if (alpha > 1) alpha = 1;
            meX = (int) Math.round(prevMe.x + (currMe.x - prevMe.x) * alpha);
            meY = (int) Math.round(prevMe.y + (currMe.y - prevMe.y) * alpha);
        }

        if (rs.myId != null && rawMe != null) {
            camera.follow(meX, meY, getWidth(), getHeight(), rs.worldW, rs.worldH);
        }
        camX = camera.x();
        camY = camera.y();

        // grid
        g2.setColor(GRID_COLOR);
        for (int x = -camX % 80; x < getWidth(); x += 80) g2.drawLine(x, 0, x, getHeight());
        for (int y = -camY % 80; y < getHeight(); y += 80) g2.drawLine(0, y, getWidth(), y);

        // walls
        g2.setColor(WALL_COLOR);
        synchronized (rs.walls) {
            for (Rect r : rs.walls) {
                g2.fillRoundRect(r.x - camX, r.y - camY, r.w, r.h, 8, 8);
            }
        }

        // bullets with trail
        g2.setStroke(STROKE_THICK);
        g2.setColor(BULLET_TRAIL_COLOR);
        for (BulletSnapshot b : rs.bullets.values()) {
            int x = b.x - camX;
            int y = b.y - camY;
            int px = b.prevX - camX;
            int py = b.prevY - camY;
            g2.drawLine(px, py, x, y);
        }
        g2.setStroke(STROKE_THIN);
        for (BulletSnapshot b : rs.bullets.values()) {
            int x = b.x - camX;
            int y = b.y - camY;
            g2.setColor(Color.BLACK);
            g2.fillOval(x - BULLET_R_PAD, y - BULLET_R_PAD, BULLET_R_PAD * 2, BULLET_R_PAD * 2);
            g2.setColor(Color.WHITE);
            g2.fillOval(x - BULLET_R, y - BULLET_R, BULLET_R * 2, BULLET_R * 2);
        }

        // tanks
        g2.setFont(HP_FONT);
        g2.setStroke(STROKE_THICK);
        for (TankSnapshot t : rs.tanks.values()) {
            boolean isMe = (rs.myId != null && t.id == rs.myId);
            int tx = isMe ? meX : t.x;
            int ty = isMe ? meY : t.y;

            int sx = tx - camX;
            int sy = ty - camY;

            g2.setColor(isMe ? TANK_ME_COLOR : TANK_OTHER_COLOR);
            g2.fillRoundRect(sx, sy, GameConfig.TANK_SIZE, GameConfig.TANK_SIZE, 6, 6);

            g2.setColor(Color.BLACK);
            int cx = sx + TANK_HALF;
            int cy = sy + TANK_HALF;
            g2.drawLine(cx, cy, cx + t.dirX * 10, cy + t.dirY * 10);

            g2.setColor(HP_TEXT_COLOR);
            g2.drawString("HP:" + t.hp + " K:" + t.kills, sx - 4, sy - 6);
        }

        drawHud(g2, rs, rawMe, meX, meY);

        if (rs.winnerId != null) {
            g2.setFont(WINNER_FONT);
            g2.setColor(WINNER_COLOR);
            String msg = "玩家 " + rs.winnerId + " 获胜！";
            int tw = g2.getFontMetrics().stringWidth(msg);
            g2.drawString(msg, (getWidth() - tw) / 2, getHeight() / 2);
        }

        g2.dispose();
    }

    private void drawHud(Graphics2D g2, RenderState rs, TankSnapshot me, int meX, int meY) {
        g2.setFont(HUD_FONT);
        int kills = (me != null) ? me.kills : 0;
        int online = rs.tanks.size();
        String coord = (me != null) ? (meX + ", " + meY) : "-";

        String[] lines = {
            "frame: " + currentFps,
            "kill: " + kills,
            "online: " + online,
            "coord: " + coord
        };
        FontMetrics fm = g2.getFontMetrics();
        int lineH = fm.getHeight();
        int padding = 6;
        int w = 0;
        for (String s : lines) w = Math.max(w, fm.stringWidth(s));
        int boxW = w + padding * 2;
        int boxH = lineH * lines.length + padding * 2;

        g2.setColor(HUD_BG);
        g2.fillRoundRect(8, 8, boxW, boxH, 6, 6);
        g2.setColor(HUD_FG);
        int y = 8 + padding + fm.getAscent();
        for (String s : lines) {
            g2.drawString(s, 8 + padding, y);
            y += lineH;
        }
    }
}
