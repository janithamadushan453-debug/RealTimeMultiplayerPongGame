package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler extends Thread {
    private final Socket socket;
    private final String playerName;
    private final GameServer server;
    private volatile PrintWriter output;

    public ClientHandler(Socket socket, String playerName, GameServer server) {
        this.socket = socket;
        this.playerName = playerName;
        this.server = server;
    }

    public String getPlayerName() { return playerName; }

    public void sendMessage(String message) {
        PrintWriter writer = output;
        if (writer != null) writer.println(message);
    }

    @Override
    public void run() {
        try (BufferedReader input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {
            output = writer;
            String first = input.readLine();
            if (first == null || !first.startsWith("ROOM|")) { sendMessage("ROOM_ERROR|Missing room details."); return; }
            String[] room = first.split("\\|", 3);
            if (room.length != 3 || !server.validateRoom(playerName, room[1], room[2], this)) return;
            sendMessage("WELCOME|" + playerName);
            String message;
            while ((message = input.readLine()) != null) {
                if ("QUIT".equals(message)) break;
                if ("UP".equals(message) || "DOWN".equals(message) || "STOP".equals(message)) {
                    server.setMovement(playerName, message);
                } else if (message.startsWith("CHAT|")) {
                    server.chat(playerName, message.substring(5));
                } else if (message.startsWith("PING|")) {
                    sendMessage("PONG|" + message.substring(5));
                } else if ("READY".equals(message) || "PAUSE".equals(message) || "RESUME".equals(message)
                        || "FINISH".equals(message) || "REMATCH".equals(message)) {
                    server.handleCommand(playerName, message);
                }
            }
        } catch (IOException e) {
            System.out.println(playerName + " connection closed: " + e.getMessage());
        } finally {
            server.removeClient(this);
            try { socket.close(); } catch (IOException ignored) { }
        }
    }
}
