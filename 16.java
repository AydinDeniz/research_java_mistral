import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

class GameServer {
    private int port;
    private ServerSocket serverSocket;
    private Map<String, Player> players;
    private ExecutorService executorService;
    private volatile boolean running;

    public GameServer(int port) throws IOException {
        this.port = port;
        this.serverSocket = new ServerSocket(port);
        this.players = new ConcurrentHashMap<>();
        this.executorService = Executors.newFixedThreadPool(20);
        this.running = true;
    }

    public void start() {
        executorService.submit(() -> {
            while (running) {
                try {
                    Socket clientSocket = serverSocket.accept();
                    executorService.submit(() -> handleClient(clientSocket));
                } catch (IOException e) {
                    if (running) {
                        e.printStackTrace();
                    }
                }
            }
        });
        System.out.println("Game Server started on port " + port);
    }

    private void handleClient(Socket socket) {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            String clientId = UUID.randomUUID().toString().substring(0, 8);
            Player player = new Player(clientId, socket);
            players.put(clientId, player);

            out.println("WELCOME|" + clientId);
            System.out.println("Player " + clientId + " connected");

            String request;
            while ((request = in.readLine()) != null) {
                String[] parts = request.split("\\|");
                String command = parts[0];

                switch (command) {
                    case "MOVE":
                        handleMove(parts, player);
                        break;
                    case "CHAT":
                        handleChat(parts, player);
                        break;
                    case "DISCONNECT":
                        handleDisconnect(player);
                        return;
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            players.remove(player.getId());
            System.out.println("Player " + player.getId() + " disconnected");
        }
    }

    private void handleMove(String[] parts, Player player) {
        if (parts.length < 3) return;

        int x = Integer.parseInt(parts[1]);
        int y = Integer.parseInt(parts[2]);

        player.setPosition(x, y);
        broadcast("MOVE|" + player.getId() + "|" + x + "|" + y);
    }

    private void handleChat(String[] parts, Player player) {
        if (parts.length < 2) return;

        String message = parts[1];
        broadcast("CHAT|" + player.getId() + "|" + message);
    }

    private void handleDisconnect(Player player) {
        players.remove(player.getId());
        broadcast("DISCONNECT|" + player.getId());
        System.out.println("Player " + player.getId() + " disconnected");
    }

    private void broadcast(String message) {
        for (Player player : players.values()) {
            try {
                PrintWriter out = new PrintWriter(player.getSocket().getOutputStream(), true);
                out.println(message);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
    }

    public void stop() {
        running = false;
        executorService.shutdown();
        try {
            serverSocket.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        System.out.println("Game Server stopped");
    }

    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Usage: java GameServer <port>");
            return;
        }

        int port = Integer.parseInt(args[0]);

        try {
            GameServer server = new GameServer(port);
            server.start();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}

class Player {
    private String id;
    private Socket socket;
    private int x;
    private int y;

    public Player(String id, Socket socket) {
        this.id = id;
        this.socket = socket;
        this.x = 0;
        this.y = 0;
    }

    public String getId() {
        return id;
    }

    public Socket getSocket() {
        return socket;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }
}