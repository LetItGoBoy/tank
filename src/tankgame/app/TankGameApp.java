package tankgame.app;

import tankgame.ui.LobbyFrame;

import javax.swing.*;

public final class TankGameApp {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(LobbyFrame::new);
    }
}
