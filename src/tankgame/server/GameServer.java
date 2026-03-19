package tankgame.server;

import tankgame.game.config.GameConfig;
import tankgame.game.loop.GameLoop;
import tankgame.game.model.InputState;
import tankgame.game.model.Tank;
import tankgame.game.world.World;
import tankgame.game.world.WorldFactory;
import tankgame.net.protocol.Codec;
import tankgame.util.Rect;

import java.io.IOException;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class GameServer implements AutoCloseable {
    private final AtomicInteger idCounter = new AtomicInteger(1);
    private final Map<Integer, PrintWriter> clients = new ConcurrentHashMap<>();
    private final ScheduledExecutorService exec = Executors.newSingleThreadScheduledExecutor();
    private final World world = new World();
    private final GameLoop loop = new GameLoop(world);

    private volatile boolean running = false;
    private ServerSocket serverSocket;

    public void start(int port) throws IOException {
        if (running) return;
        running = true;

        WorldFactory.initMap(world);

        serverSocket = new ServerSocket(port);

        exec.scheduleAtFixedRate(() -> {
            if (!running) return;
            long now = System.currentTimeMillis();
            loop.tick(now);
            broadcast(now);
        }, 0, GameConfig.TICK_MS, TimeUnit.MILLISECONDS);

        new Thread(() -> acceptLoop(), "server-accept").start();
    }

    private void acceptLoop() {
        try {
            while (running && !serverSocket.isClosed()) {
                Socket sock = serverSocket.accept();
                int id = idCounter.getAndIncrement();
                PrintWriter out = new PrintWriter(sock.getOutputStream(), true);

                // initial sync
                out.println(Codec.encodeId(id));
                out.println(Codec.encodeMap(GameConfig.WORLD_W, GameConfig.WORLD_H));
                for (Rect r : world.walls) out.println(Codec.encodeWall(r));

                // register
                clients.put(id, out);
                world.inputs.put(id, new InputState());
                Tank t = new Tank(id);
                WorldFactory.spawnRandom(world, t);
                world.tanks.put(id, t);

                new Thread(() -> new ClientSession(sock, id, this).run(), "client-" + id).start();
            }
        } catch (IOException e) {
            if (running) e.printStackTrace();
        }
    }

    void onClientInput(int id, InputState in) {
        world.inputs.put(id, in);
    }

    void onClientDisconnected(int id) {
        clients.remove(id);
        world.inputs.remove(id);
        world.tanks.remove(id);
    }

    private void broadcast(long now) {
        Integer winner = world.winnerId;
        if (winner != null) {
            for (PrintWriter pw : clients.values()) pw.println(Codec.encodeWin(winner));
        }

        for (PrintWriter pw : clients.values()) {
            pw.println(Codec.encodeTick(now));

            for (Tank t : world.tanks.values()) {
                pw.println(Codec.encodePlayer(t.id, t.x, t.y, t.hp, t.kills, t.dirX, t.dirY));
            }

            world.bullets.values().forEach(b ->
                    pw.println(Codec.encodeBullet(b.id, b.ownerId, b.x, b.y, b.vx, b.vy, b.prevX, b.prevY))
            );

            pw.println(Codec.encodeEnd());
        }
    }

    @Override
    public void close() {
        running = false;
        exec.shutdownNow();
        try { if (serverSocket != null) serverSocket.close(); } catch (IOException ignored) {}
        clients.clear();
        world.tanks.clear();
        world.bullets.clear();
        world.inputs.clear();
    }
}
