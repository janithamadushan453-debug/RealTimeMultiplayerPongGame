package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

/** One participant connection in the four-player knockout tournament. */
public class TournamentClientHandler extends Thread {
    private final Socket socket;
    private final String playerId;
    private final TournamentServer server;
    private volatile PrintWriter output;
    private volatile String displayName;
    private volatile boolean ready;

    public TournamentClientHandler(Socket socket, String playerId, TournamentServer server) {
        super("pong-tournament-" + playerId);
        this.socket = socket;
        this.playerId = playerId;
        this.server = server;
        setDaemon(true);
    }

    public String getPlayerId() { return playerId; }
    public String getDisplayName() { return displayName == null ? playerId : displayName; }
    public boolean isReady() { return ready; }
    public boolean isJoined() { return displayName != null; }
    void setDisplayName(String name) { this.displayName = name; }

    public void sendMessage(String message) {
        PrintWriter writer = output;
        if (writer != null) {
            synchronized (writer) {
                writer.println(message);
            }
        }
    }

    @Override
    public void run() {
        try (BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {
            output = writer;
            socket.setTcpNoDelay(true);
            String first = input.readLine();
            if (first == null || !first.startsWith("JOIN|")) {
                sendMessage("ERROR|Send JOIN followed by your player name.");
                return;
            }
            String requestedName = first.substring(5).trim();
            if (!server.registerPlayerName(this, requestedName)) {
                sendMessage("ERROR|That player name is already in use, or is invalid. Reconnect with another name.");
                return;
            }
            sendMessage("WELCOME|" + playerId + "|" + getDisplayName());
            server.broadcastLobby();

            String message;
            while ((message = input.readLine()) != null) {
                if ("QUIT".equals(message)) break;
                if ("READY".equals(message)) {
                    ready = true;
                    server.broadcastLobby();
                } else if ("UP".equals(message) || "DOWN".equals(message) || "STOP".equals(message)) {
                    server.setMovement(this, message);
                } else if ("LEADERBOARD".equals(message)) {
                    server.sendLeaderboard(this);
                }
            }
        } catch (IOException e) {
            System.out.println(playerId + " connection closed: " + e.getMessage());
        } finally {
            server.removeClient(this);
            try { socket.close(); } catch (IOException ignored) { }
        }
    }
}
