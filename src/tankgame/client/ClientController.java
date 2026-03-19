package tankgame.client;

import tankgame.game.config.GameConfig;
import tankgame.net.client.ClientConnection;
import tankgame.net.client.ClientInputSender;

import javax.swing.*;

public final class ClientController {
    private final ClientState state;
    private final ClientConnection connection;
    private ClientInputSender inputSender;

    public ClientController(ClientState state) {
        this.state = state;
        this.connection = new ClientConnection(state.render);
    }

    public void connectAsync(String host, int port, Runnable onConnected, java.util.function.Consumer<String> onError) {
        connection.connectAsync(host, port, () -> {
            inputSender = new ClientInputSender(connection, state.input, GameConfig.TICK_MS);
            inputSender.start();
            if (onConnected != null) onConnected.run();
        }, onError);
    }

    public void disconnect() {
        if (inputSender != null) inputSender.stop();
        connection.close();
    }

    public ClientState state() { return state; }
}
