package server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.CopyOnWriteArrayList;

public class GameServer {
    public static final int PORT = 5000;
    public static final int WIDTH = 800;
    public static final int HEIGHT = 500;
    private static final int WIN_SCORE = 5;

    private final CopyOnWriteArrayList<ClientHandler> clients = new CopyOnWriteArrayList<>();
    private volatile String activeRoomCode;
    private volatile boolean p1Up, p1Down, p2Up, p2Down;
    private volatile boolean paused, gameOver, serverRunning = true;
    private volatile boolean p1Rematch, p2Rematch;
    private volatile boolean p1Ready, p2Ready;
    private double ballX, ballY, ballDX, ballDY, p1Y, p2Y;
    private int score1, score2;
    private long matchStartMillis;
    private long pausedAtMillis;
    private long totalPausedMillis;

    public void startServer() {
        System.out.println("PONG MULTIPLAYER SERVER - TCP port " + PORT);
        try (ServerSocket ss = new ServerSocket(PORT)) {
            while (serverRunning && clients.size() < 2) {
                Socket socket = ss.accept();
                String name = clients.isEmpty() ? "PLAYER_1" : "PLAYER_2";
                ClientHandler handler = new ClientHandler(socket, name, this);
                clients.add(handler);
                handler.start();
                System.out.println(name + " connected from " + socket.getInetAddress().getHostAddress());
            }
            if (clients.size() != 2) return;
            broadcast("LOBBY");
            broadcastReadyStatus();
            waitForBothPlayersReady();
            while (serverRunning && clients.size() == 2) {
                resetMatch();
                countdown();
                if (clients.size() != 2) break;
                runGameLoop();
                if (clients.size() != 2) break;
                waitForRematch();
            }
        } catch (IOException e) {
            System.out.println("Server error: " + e.getMessage());
        }
    }

    private void resetMatch() {
        p1Up = p1Down = p2Up = p2Down = false;
        paused = false;
        gameOver = false;
        score1 = score2 = 0;
        ballX = WIDTH / 2.0;
        ballY = HEIGHT / 2.0;
        ballDX = 4;
        ballDY = 3;
        p1Y = p2Y = 200;
        pausedAtMillis = 0;
        totalPausedMillis = 0;
        matchStartMillis = 0;
        broadcast("MATCH_RESET");
    }

    private void countdown() {
        for (int n = 3; n >= 1 && clients.size() == 2; n--) {
            broadcast("COUNTDOWN|" + n);
            sleep(1000);
        }
        if (clients.size() == 2) {
            matchStartMillis = System.currentTimeMillis();
            broadcast("COUNTDOWN|GO!");
            sleep(700);
            broadcast("START");
        }
    }

    private void runGameLoop() {
        final int paddleHeight = 100, paddleWidth = 12, ballSize = 14;
        while (!gameOver && clients.size() == 2) {
            if (!paused) {
                if (p1Up) p1Y -= 6;
                if (p1Down) p1Y += 6;
                if (p2Up) p2Y -= 6;
                if (p2Down) p2Y += 6;
                p1Y = Math.max(0, Math.min(HEIGHT - paddleHeight, p1Y));
                p2Y = Math.max(0, Math.min(HEIGHT - paddleHeight, p2Y));

                ballX += ballDX;
                ballY += ballDY;
                if (ballY <= 0 || ballY >= HEIGHT - ballSize) {
                    ballDY = -ballDY;
                    broadcast("SOUND|WALL");
                }
                if (ballDX < 0 && ballX <= 42 && ballX + ballSize >= 30
                        && ballY + ballSize >= p1Y && ballY <= p1Y + paddleHeight) {
                    ballX = 42;
                    ballDX = Math.abs(ballDX) * 1.04;
                    ballDY += (ballY - (p1Y + paddleHeight / 2.0)) * 0.035;
                    broadcast("SOUND|PADDLE");
                }
                if (ballDX > 0 && ballX + ballSize >= WIDTH - 42 && ballX <= WIDTH - 30
                        && ballY + ballSize >= p2Y && ballY <= p2Y + paddleHeight) {
                    ballX = WIDTH - 56;
                    ballDX = -Math.abs(ballDX) * 1.04;
                    ballDY += (ballY - (p2Y + paddleHeight / 2.0)) * 0.035;
                    broadcast("SOUND|PADDLE");
                }
                // Cap speed to keep the game playable.
                double speed = Math.hypot(ballDX, ballDY);
                if (speed > 10) { ballDX *= 10 / speed; ballDY *= 10 / speed; }

                if (ballX < 0) {
                    score2++;
                    broadcast("SOUND|SCORE");
                    resetBall();
                } else if (ballX > WIDTH) {
                    score1++;
                    broadcast("SOUND|SCORE");
                    resetBall();
                }
                if (score1 >= WIN_SCORE || score2 >= WIN_SCORE) {
                    gameOver = true;
                }
            }
            broadcastState();
            sleep(16);
        }
        if (clients.size() == 2 && gameOver) {
            String winner = score1 > score2 ? "PLAYER_1" : score2 > score1 ? "PLAYER_2" : "MATCH_ENDED";
            broadcast("GAME_OVER|" + score1 + "|" + score2 + "|" + winner);
            System.out.println("Game finished: " + score1 + " - " + score2 + ". Winner: " + winner);
        } else if (clients.size() < 2) {
            broadcast("INFO|A player disconnected. Match stopped.");
        }
    }

    private void waitForBothPlayersReady() {
        System.out.println("Both players connected. Waiting for both players to press Ready / Start Game...");
        while (serverRunning && clients.size() == 2 && !(p1Ready && p2Ready)) {
            sleep(100);
        }
        if (clients.size() == 2 && p1Ready && p2Ready) {
            broadcast("GAME_STARTING");
            System.out.println("Both players are ready. Starting match...");
        }
    }

    private void broadcastReadyStatus() {
        broadcast("READY_STATUS|" + (p1Ready ? "1" : "0") + "|" + (p2Ready ? "1" : "0"));
    }

    private void waitForRematch() {
        p1Rematch = false;
        p2Rematch = false;
        broadcast("REMATCH_AVAILABLE");
        while (clients.size() == 2 && !(p1Rematch && p2Rematch)) {
            sleep(100);
        }
        if (clients.size() == 2) broadcast("REMATCH_START");
    }

    private void resetBall() {
        ballX = WIDTH / 2.0;
        ballY = HEIGHT / 2.0;
        double direction = ballDX >= 0 ? -1 : 1;
        double speed = Math.min(4.0 + (score1 + score2) * 0.35, 8.0);
        ballDX = direction * speed;
        ballDY = (ballDY >= 0 ? 1 : -1) * Math.min(3.0 + (score1 + score2) * 0.2, 6.0);
    }

    private void broadcastState() {
        long now = paused && pausedAtMillis > 0 ? pausedAtMillis : System.currentTimeMillis();
        long elapsed = matchStartMillis == 0 ? 0 : (now - matchStartMillis - totalPausedMillis) / 1000;
        broadcast("STATE|" + ballX + "|" + ballY + "|" + p1Y + "|" + p2Y + "|" + score1 + "|" + score2 + "|" + gameOver + "|" + elapsed);
    }

    public synchronized boolean validateRoom(String player, String action, String code, ClientHandler client) {
        if (code == null || !code.matches("[A-Z0-9_-]{3,12}")) {
            client.sendMessage("ROOM_ERROR|Room code must be 3-12 letters or numbers."); return false;
        }
        if ("PLAYER_1".equals(player) && "CREATE".equals(action) && activeRoomCode == null) {
            activeRoomCode = code; notifyAll(); client.sendMessage("ROOM_OK|" + code); return true;
        }
        if ("PLAYER_2".equals(player) && "JOIN".equals(action)) {
            long deadline = System.currentTimeMillis() + 5000;
            while (activeRoomCode == null && System.currentTimeMillis() < deadline) {
                try { wait(100); } catch (InterruptedException e) { Thread.currentThread().interrupt(); break; }
            }
            if (code.equals(activeRoomCode)) { client.sendMessage("ROOM_OK|" + code); return true; }
        }
        client.sendMessage("ROOM_ERROR|Room code does not match, or the room is unavailable.");
        return false;
    }

    public void chat(String player, String message) {
        String safe = message == null ? "" : message.replace("|", "/").replace("\n", " ");
        if (safe.length() > 180) safe = safe.substring(0, 180);
        broadcast("CHAT|" + player + "|" + safe);
    }

    public void setMovement(String player, String movement) {
        if (paused || gameOver) return;
        if ("PLAYER_1".equals(player)) {
            if ("UP".equals(movement)) { p1Up = true; p1Down = false; }
            else if ("DOWN".equals(movement)) { p1Down = true; p1Up = false; }
            else if ("STOP".equals(movement)) { p1Up = p1Down = false; }
        } else {
            if ("UP".equals(movement)) { p2Up = true; p2Down = false; }
            else if ("DOWN".equals(movement)) { p2Down = true; p2Up = false; }
            else if ("STOP".equals(movement)) { p2Up = p2Down = false; }
        }
    }

    public synchronized void handleCommand(String player, String command) {
        if ("READY".equals(command) && !gameOver) {
            if ("PLAYER_1".equals(player)) p1Ready = true;
            if ("PLAYER_2".equals(player)) p2Ready = true;
            broadcastReadyStatus();
            if (p1Ready && p2Ready) broadcast("GAME_STARTING");
        } else if ("PAUSE".equals(command) && !gameOver && !paused) {
            paused = true; pausedAtMillis = System.currentTimeMillis();
            p1Up = p1Down = p2Up = p2Down = false; broadcast("PAUSED");
        } else if ("RESUME".equals(command) && !gameOver && paused) {
            paused = false;
            if (pausedAtMillis > 0) totalPausedMillis += System.currentTimeMillis() - pausedAtMillis;
            pausedAtMillis = 0; broadcast("RESUMED");
        } else if ("FINISH".equals(command) && !gameOver) {
            gameOver = true;
        } else if ("REMATCH".equals(command) && gameOver) {
            if ("PLAYER_1".equals(player)) p1Rematch = true;
            if ("PLAYER_2".equals(player)) p2Rematch = true;
            broadcast("REMATCH_WAIT|" + (p1Rematch ? "1" : "0") + "|" + (p2Rematch ? "1" : "0"));
        }
    }

    public void broadcast(String message) {
        for (ClientHandler c : clients) c.sendMessage(message);
    }

    public void removeClient(ClientHandler client) {
        clients.remove(client);
        System.out.println(client.getPlayerName() + " disconnected.");
        if (clients.size() < 2) {
            gameOver = true;
            serverRunning = false;
            broadcast("INFO|Opponent disconnected. Please restart the server to host a new match.");
        }
    }

    private void sleep(long millis) {
        try { Thread.sleep(millis); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); serverRunning = false; }
    }

    public static void main(String[] args) { new GameServer().startServer(); }
}
