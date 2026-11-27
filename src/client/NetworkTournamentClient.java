package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import javax.swing.SwingUtilities;

/** Network client for the dedicated four-player tournament server. */
public class NetworkTournamentClient {
    private final Socket socket;
    private final BufferedReader input;
    private final PrintWriter output;
    private final TournamentLobbyWindow lobby;
    private final NetworkTournamentPanel panel;
    private final Runnable showTournamentWindow;
    private volatile boolean tournamentWindowShown;

    public NetworkTournamentClient(String host, String playerName, TournamentLobbyWindow lobby,
                                   NetworkTournamentPanel panel, Runnable showTournamentWindow) throws IOException {
        this.lobby = lobby;
        this.panel = panel;
        this.showTournamentWindow = showTournamentWindow;
        socket = new Socket();
        socket.connect(new InetSocketAddress(host, 5001), 5000);
        socket.setTcpNoDelay(true);
        input = new BufferedReader(new InputStreamReader(socket.getInputStream(), StandardCharsets.UTF_8));
        output = new PrintWriter(socket.getOutputStream(), true);
        output.println("JOIN|" + sanitize(playerName));
        Thread receiver = new Thread(this::receiveMessages, "pong-online-tournament-reader");
        receiver.setDaemon(true);
        receiver.start();
    }

    private static String sanitize(String value) {
        return value == null ? "Player" : value.trim().replaceAll("[,|\\r\\n]", "_");
    }

    private void receiveMessages() {
        try {
            String message;
            while ((message = input.readLine()) != null) {
                String[] p = message.split("\\|", -1);
                switch (p[0]) {
                    case "WELCOME":
                        if (p.length >= 3) {
                            panel.setPlayerIdentity(p[1], p[2]);
                            lobby.setPlayerIdentity(p[1], p[2]);
                            lobby.setConnectionStatus("Connected to tournament server", true);
                        }
                        break;
                    case "LOBBY":
                        lobby.updateLobby(p.length > 1 ? p[1] : "0/4", p.length > 2 ? p[2] : "Waiting for players...");
                        break;
                    case "TOURNAMENT_START":
                        if (!tournamentWindowShown) {
                            tournamentWindowShown = true;
                            SwingUtilities.invokeLater(showTournamentWindow);
                        }
                        break;
                    case "BRACKET":
                        panel.setBracket(p.length > 1 ? p[1] : "Semifinal 1 pending",
                                p.length > 2 ? p[2] : "Semifinal 2 pending",
                                p.length > 3 ? p[3] : "Final pending");
                        break;
                    case "ROUND":
                        if (p.length >= 5) panel.startRound(p[1], p[2], p[3], p[4]);
                        break;
                    case "COUNTDOWN":
                        panel.setCountdown(p.length > 1 ? p[1] : "");
                        break;
                    case "START": panel.setStatus("Match started"); break;
                    case "MATCH_RESET": panel.resetMatch(); break;
                    case "STATE":
                        if (p.length >= 9) panel.updateState(Double.parseDouble(p[1]), Double.parseDouble(p[2]),
                                Double.parseDouble(p[3]), Double.parseDouble(p[4]), Integer.parseInt(p[5]),
                                Integer.parseInt(p[6]), Boolean.parseBoolean(p[7]), Long.parseLong(p[8]));
                        break;
                    case "RESULT":
                        if (p.length >= 5) panel.showResult(p[1], p[2], Integer.parseInt(p[3]), Integer.parseInt(p[4]));
                        break;
                    case "CHAMPION":
                        if (p.length > 1) panel.showChampion(p[1]);
                        break;
                    case "LEADERBOARD":
                        if (p.length > 1) {
                            String decoded = new String(Base64.getDecoder().decode(p[1]), StandardCharsets.UTF_8);
                            panel.showLeaderboard(decoded);
                        }
                        break;
                    case "INFO":
                    case "ERROR":
                        String info = p.length > 1 ? p[1] : "Server information";
                        panel.setStatus(info);
                        lobby.setLobbyStatus(info);
                        break;
                    default:
                        break;
                }
            }
            panel.setStatus("Disconnected from tournament server");
            lobby.setConnectionStatus("Disconnected from server", false);
        } catch (IOException | RuntimeException e) {
            panel.setStatus("Tournament connection lost: " + e.getMessage());
            lobby.setConnectionStatus("Connection lost", false);
        }
    }

    public void sendMovement(String movement) { send(movement); }
    public void sendReady() { send("READY"); }
    public void requestLeaderboard() { send("LEADERBOARD"); }

    private void send(String message) {
        if (!socket.isClosed()) output.println(message);
    }

    public void disconnect() {
        if (!socket.isClosed()) {
            output.println("STOP");
            output.println("QUIT");
            try { socket.close(); } catch (IOException ignored) { }
        }
    }

    /** Fetch the shared server-side leaderboard without joining a tournament. */
    public static String fetchLeaderboard(String host) throws IOException {
        try (Socket querySocket = new Socket()) {
            querySocket.connect(new InetSocketAddress(host, 5002), 5000);
            querySocket.setSoTimeout(5000);
            try (PrintWriter writer = new PrintWriter(querySocket.getOutputStream(), true);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(querySocket.getInputStream(), StandardCharsets.UTF_8))) {
                writer.println("GET_LEADERBOARD");
                String response = reader.readLine();
                if (response == null || !response.startsWith("LEADERBOARD|")) {
                    throw new IOException(response == null ? "No response from leaderboard service" : response);
                }
                return new String(Base64.getDecoder().decode(response.substring("LEADERBOARD|".length())), StandardCharsets.UTF_8);
            }
        }
    }
}
