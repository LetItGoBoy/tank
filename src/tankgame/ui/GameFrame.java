package tankgame.ui;

import tankgame.client.ClientController;
import tankgame.client.ClientState;
import tankgame.game.config.GameConfig;

import javax.swing.*;
import java.awt.*;

public final class GameFrame extends JFrame {
    private final GamePanel panel;

    public GameFrame(ClientState state) {
        super("坦克大战 - Tank Battle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(GameConfig.VIEW_W, GameConfig.VIEW_H);
        setLocationRelativeTo(null);

        panel = new GamePanel(state);
        setLayout(new BorderLayout());
        add(panel, BorderLayout.CENTER);
    }

    public GamePanel panel() { return panel; }
}
