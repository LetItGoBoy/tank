package tankgame.net.client;

import tankgame.game.model.InputState;
import tankgame.net.protocol.Codec;

import javax.swing.*;

public final class ClientInputSender {
    private final ClientConnection conn;
    private final InputState input;
    private final int periodMs;
    private Timer timer;

    public ClientInputSender(ClientConnection conn, InputState input, int periodMs) {
        this.conn = conn;
        this.input = input;
        this.periodMs = periodMs;
    }

    public void start() {
        stop();
        timer = new Timer(periodMs, e -> conn.sendLine(Codec.encodeInput(input)));
        timer.start();
    }

    public void stop() {
        if (timer != null) timer.stop();
        timer = null;
    }
}
