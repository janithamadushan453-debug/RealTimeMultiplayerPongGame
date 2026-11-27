package client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import javax.swing.SwingUtilities;

public class NetworkClient {
    private final Socket socket;
    private final BufferedReader input;
    private final PrintWriter output;
    private final NetworkGamePanel gamePanel;
    private final GameLobbyWindow lobbyWindow;
    private final Runnable showGameWindow;
    private String playerName = "WAITING";
    private boolean gameWindowShown;
    private long lastPingSent;

    public NetworkClient(String serverAddress, String roomCode, boolean createRoom, NetworkGamePanel gamePanel,
                         GameLobbyWindow lobbyWindow, Runnable showGameWindow) throws IOException {
        this.gamePanel = gamePanel;
        this.lobbyWindow = lobbyWindow;
        this.showGameWindow = showGameWindow;
        socket = new Socket(serverAddress, 5000);
        input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        output = new PrintWriter(socket.getOutputStream(), true);
        output.println("ROOM|" + (createRoom ? "CREATE" : "JOIN") + "|" + roomCode);
        Thread receiver = new Thread(this::receiveMessages, "pong-network-reader");
        receiver.setDaemon(true);
        receiver.start();
    }

    public void sendMovement(String movement) { send(movement); }
    public void sendCommand(String command) { send(command); }
    private void send(String message) {
        if (!socket.isClosed()) output.println(message);
    }

    private void receiveMessages() {
        try {
            String message;
            while ((message = input.readLine()) != null) {
                String[] p = message.split("\\|");
                switch (p[0]) {
                    case "WELCOME":
                        playerName = p[1];
                        gamePanel.setPlayerName(playerName);
                        gamePanel.setConnectionStatus("Connected - " + playerName, true);
                        lobbyWindow.setPlayerName(playerName);
                        lobbyWindow.setConnectionStatus("Connected to server", true);
                        break;
                    case "LOBBY":
                        lobbyWindow.setLobbyStatus("Both players connected. Press Ready / Start Game when prepared.");
                        break;
                    case "READY_STATUS":
                        lobbyWindow.updateReadyStatus(p[1].equals("1"), p[2].equals("1"));
                        break;
                    case "GAME_STARTING":
                        if (!gameWindowShown) {
                            gameWindowShown = true;
                            SwingUtilities.invokeLater(showGameWindow);
                        }
                        lobbyWindow.setLobbyStatus("Both players are ready. Starting game...");
                        break;
                    case "START": gamePanel.showCountdown(""); gamePanel.setStatus("Match started"); break;
                    case "COUNTDOWN":
                        if (!gameWindowShown) {
                            gameWindowShown = true;
                            SwingUtilities.invokeLater(showGameWindow);
                        }
                        gamePanel.showCountdown(p[1]);
                        break;
                    case "MATCH_RESET": gamePanel.resetForNewMatch(); break;
                    case "STATE":
                        gamePanel.updateGameState(Double.parseDouble(p[1]), Double.parseDouble(p[2]),
                                Double.parseDouble(p[3]), Double.parseDouble(p[4]),
                                Integer.parseInt(p[5]), Integer.parseInt(p[6]),
                                Boolean.parseBoolean(p[7]), Long.parseLong(p[8]));
                        break;
                    case "PAUSED": gamePanel.setPaused(true); break;
                    case "RESUMED": gamePanel.setPaused(false); break;
                    case "GAME_OVER":
                        boolean won = playerName.equals(p[3]);
                        PlayerDataStore.record(playerName, won);
                        gamePanel.showWinner(Integer.parseInt(p[1]), Integer.parseInt(p[2]), p[3]); break;
                    case "REMATCH_AVAILABLE": gamePanel.setRematchAvailable(); break;
                    case "REMATCH_WAIT": gamePanel.setRematchWaiting(p[1].equals("1"), p[2].equals("1")); break;
                    case "REMATCH_START": gamePanel.setStatus("Both players accepted. New match starting..."); break;
                    case "SOUND": gamePanel.playSound(p[1]); break;
                    case "CHAT": gamePanel.addChatMessage(p[1], p.length > 2 ? p[2] : ""); break;
                    case "PONG": gamePanel.updatePing(System.currentTimeMillis() - Long.parseLong(p[1])); break;
                    case "ROOM_OK": gamePanel.setRoomCode(p[1]); break;
                    case "ROOM_ERROR": gamePanel.setConnectionStatus(p.length > 1 ? p[1] : "Room error", false); break;
                    case "INFO": gamePanel.setConnectionStatus(p.length > 1 ? p[1] : "Connection information", false); break;
                }
            }
            gamePanel.setConnectionStatus("Disconnected from server", false);
            lobbyWindow.setConnectionStatus("Disconnected from server", false);
            lobbyWindow.setLobbyStatus("The server connection has closed.");
        } catch (IOException | RuntimeException e) {
            gamePanel.setConnectionStatus("Connection lost", false);
            lobbyWindow.setConnectionStatus("Connection lost", false);
            lobbyWindow.setLobbyStatus("Could not maintain the server connection.");
        }
    }

    public String getPlayerName() { return playerName; }
    public void sendChat(String message) { send("CHAT|" + message.replace("|", "/").replace("\n", " ")); }
    public void ping() { lastPingSent = System.currentTimeMillis(); send("PING|" + lastPingSent); }

    public void disconnect() {
        if (!socket.isClosed()) {
            output.println("STOP");
            output.println("QUIT");
            try { socket.close(); } catch (IOException ignored) { }
        }
    }
}
