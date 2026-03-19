package tankgame.server;

import tankgame.game.model.InputState;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.net.Socket;

public final class ClientSession implements Runnable {
    private final Socket socket;
    private final int id;
    private final GameServer server;

    public ClientSession(Socket socket, int id, GameServer server) {
        this.socket = socket;
        this.id = id;
        this.server = server;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.startsWith("IN:")) {
                    server.onClientInput(id, InputState.parse(line.substring(3)));
                }
            }
        } catch (IOException ignored) {
        } finally {
            server.onClientDisconnected(id);
            try { socket.close(); } catch (IOException ignored) {}
        }
    }
}
