package tankgame.net.client;

import tankgame.render.state.BulletSnapshot;
import tankgame.render.state.RenderState;
import tankgame.render.state.TankSnapshot;
import tankgame.util.Rect;

import javax.swing.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;

public final class ClientConnection {
    private final RenderState render;
    private Socket socket;
    private PrintWriter out;

    public ClientConnection(RenderState render) {
        this.render = render;
    }

    public void connectAsync(String host, int port, Runnable onConnected, java.util.function.Consumer<String> onError) {
        new Thread(() -> {
            try {
                Socket s = new Socket();
                s.connect(new InetSocketAddress(host, port), 1500);
                PrintWriter pw = new PrintWriter(s.getOutputStream(), true);

                SwingUtilities.invokeLater(() -> {
                    socket = s;
                    out = pw;
                    startListenerThread();
                    if (onConnected != null) onConnected.run();
                });
            } catch (Exception e) {
                SwingUtilities.invokeLater(() -> {
                    if (onError != null) onError.accept(e.getMessage());
                });
            }
        }, "client-connect").start();
    }

    private void startListenerThread() {
        new Thread(() -> {
            render.reset();
            Map<Integer, TankSnapshot> tickTanks = new HashMap<>();
            Map<Integer, BulletSnapshot> tickBullets = new HashMap<>();
            long pendingTick = 0;
            try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
                String line;
                while ((line = in.readLine()) != null) {
                    if (line.startsWith("ID:")) {
                        render.myId = Integer.parseInt(line.substring(3).trim());
                    } else if (line.startsWith("MAP:")) {
                        String[] p = line.substring(4).split(",");
                        render.worldW = Integer.parseInt(p[0]);
                        render.worldH = Integer.parseInt(p[1]);
                    } else if (line.startsWith("R:")) {
                        String[] p = line.substring(2).split(",");
                        render.walls.add(new Rect(Integer.parseInt(p[0]), Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3])));
                    } else if (line.startsWith("WIN:")) {
                        render.winnerId = Integer.parseInt(line.substring(4).trim());
                    } else if (line.startsWith("TICK:")) {
                        pendingTick = Long.parseLong(line.substring(5).trim());
                        tickTanks.clear();
                        tickBullets.clear();
                    } else if (line.startsWith("P:")) {
                        String[] p = line.substring(2).split(",");
                        int id = Integer.parseInt(p[0]);
                        tickTanks.put(id, new TankSnapshot(
                                id,
                                Integer.parseInt(p[1]),
                                Integer.parseInt(p[2]),
                                Integer.parseInt(p[3]),
                                Integer.parseInt(p[4]),
                                Integer.parseInt(p[5]),
                                Integer.parseInt(p[6])
                        ));
                    } else if (line.startsWith("B:")) {
                        String[] p = line.substring(2).split(",");
                        int id = Integer.parseInt(p[0]);
                        tickBullets.put(id, new BulletSnapshot(
                                id,
                                Integer.parseInt(p[1]),
                                Integer.parseInt(p[2]),
                                Integer.parseInt(p[3]),
                                Integer.parseInt(p[4]),
                                Integer.parseInt(p[5]),
                                Integer.parseInt(p[6]),
                                Integer.parseInt(p[7])
                        ));
                    } else if ("END".equals(line)) {
                        for (Integer id : new HashSet<>(render.tanks.keySet())) {
                            if (!tickTanks.containsKey(id)) render.tanks.remove(id);
                        }
                        render.tanks.putAll(tickTanks);
                        for (Integer id : new HashSet<>(render.bullets.keySet())) {
                            if (!tickBullets.containsKey(id)) render.bullets.remove(id);
                        }
                        render.bullets.putAll(tickBullets);
                        render.lastTick = pendingTick;
                    }
                }
            } catch (IOException ignored) {}
        }, "client-listener").start();
    }

    public void sendLine(String s) {
        PrintWriter pw = out;
        if (pw != null) pw.println(s);
    }

    public void close() {
        try { if (socket != null) socket.close(); } catch (IOException ignored) {}
        socket = null;
        out = null;
    }
}
