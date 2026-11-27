package server;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.Base64;

/**
 * Four-player, single-elimination Pong tournament server.
 * Each match is server-authoritative; clients only send paddle movement.
 */
public class TournamentServer {
    public static final int PORT = 5001;
    public static final int LEADERBOARD_PORT = 5002;
    private static final int WIDTH = 800;
    private static final int HEIGHT = 500;
    private static final int WIN_SCORE = 5;
    // Default 90-second match cap; can be lowered for automated testing with -Dpong.tournament.matchLimitSeconds=N.
    private static final long MATCH_TIME_LIMIT_MS = Long.getLong("pong.tournament.matchLimitSeconds", 90L) * 1000L;
    private final CopyOnWriteArrayList<TournamentClientHandler> clients = new CopyOnWriteArrayList<>();

    private volatile boolean serverRunning = true;
    private volatile boolean tournamentStarted;
    private volatile boolean tournamentComplete;
    private volatile boolean gameOver;
    private volatile boolean leftUp, leftDown, rightUp, rightDown;
    private volatile TournamentClientHandler activeLeft, activeRight;
    private double ballX, ballY, ballDX, ballDY, leftY, rightY;
    private int scoreLeft, scoreRight;
    private int leftPaddleHits, rightPaddleHits;
    private TournamentClientHandler timeoutWinner;
    private long matchStartMillis;

    public static void main(String[] args) {
        new TournamentServer().startServer();
    }

    public void startServer() {
        startLeaderboardService();
        System.out.println("FOUR-PLAYER PONG TOURNAMENT SERVER");
        System.out.println("Game clients: TCP " + PORT + " | Shared leaderboard: TCP " + LEADERBOARD_PORT);
        System.out.println("Waiting for four players...");

        try (ServerSocket serverSocket = new ServerSocket(PORT)) {
            while (serverRunning && connectedCount() < 4) {
                Socket socket = serverSocket.accept();
                if (connectedCount() >= 4) {
                    socket.close();
                    continue;
                }
                String slot = nextPlayerId();
                TournamentClientHandler handler = new TournamentClientHandler(socket, slot, this);
                clients.add(handler);
                handler.start();
                System.out.println("Connection accepted for " + slot + " from " + socket.getInetAddress().getHostAddress());
            }

            if (!waitForAllNames()) {
                System.out.println("Tournament cancelled: all four players did not join.");
                return;
            }
            broadcastLobby();
            if (!waitForAllReady()) {
                System.out.println("Tournament cancelled before all players were ready.");
                return;
            }

            tournamentStarted = true;
            List<TournamentClientHandler> players = orderedPlayers();
            broadcast("TOURNAMENT_START");
            updateBracket("Semifinal 1: " + players.get(0).getDisplayName() + " vs " + players.get(1).getDisplayName() + " (pending)",
                    "Semifinal 2: " + players.get(2).getDisplayName() + " vs " + players.get(3).getDisplayName() + " (pending)",
                    "Final: pending");

            TournamentClientHandler finalist1 = runMatch("SEMIFINAL 1", players.get(0), players.get(1));
            if (finalist1 == null) return;
            updateBracket("Semifinal 1: " + finalist1.getDisplayName() + " advanced",
                    "Semifinal 2: " + players.get(2).getDisplayName() + " vs " + players.get(3).getDisplayName() + " (pending)",
                    "Final: pending");
            TournamentClientHandler finalist2 = runMatch("SEMIFINAL 2", players.get(2), players.get(3));
            if (finalist2 == null) return;
            updateBracket("Semifinal 1: " + finalist1.getDisplayName() + " advanced",
                    "Semifinal 2: " + finalist2.getDisplayName() + " advanced",
                    "Final: " + finalist1.getDisplayName() + " vs " + finalist2.getDisplayName() + " (pending)");
            TournamentClientHandler champion = runMatch("GRAND FINAL", finalist1, finalist2);
            if (champion == null) return;
            OnlineLeaderboardStore.recordTournamentChampion(champion.getDisplayName());
            updateBracket("Semifinal 1: " + finalist1.getDisplayName() + " advanced",
                    "Semifinal 2: " + finalist2.getDisplayName() + " advanced",
                    "Final: CHAMPION - " + champion.getDisplayName());
            broadcast("CHAMPION|" + cleanProtocol(champion.getDisplayName()));
            broadcastLeaderboard();
            tournamentComplete = true;
            System.out.println("Tournament champion: " + champion.getDisplayName());
            System.out.println("Server remains available for shared leaderboard requests. Press Ctrl+C to stop.");
            while (serverRunning) sleep(1000);
        } catch (IOException e) {
            System.out.println("Tournament server error: " + e.getMessage());
        } finally {
            serverRunning = false;
        }
    }

    private TournamentClientHandler runMatch(String stage, TournamentClientHandler left, TournamentClientHandler right) {
        if (!allConnected()) {
            broadcast("INFO|A player disconnected. The tournament has been stopped.");
            serverRunning = false;
            return null;
        }
        activeLeft = left;
        activeRight = right;
        resetMatch();
        for (TournamentClientHandler client : clients) {
            String role = client == left ? "LEFT" : client == right ? "RIGHT" : "SPECTATOR";
            client.sendMessage("ROUND|" + stage + "|" + cleanProtocol(left.getDisplayName()) + "|"
                    + cleanProtocol(right.getDisplayName()) + "|" + role);
        }
        countdown();
        if (!serverRunning || !allConnected()) return null;

        runGameLoop();
        if (!serverRunning || !allConnected()) return null;
        TournamentClientHandler winner = timeoutWinner != null ? timeoutWinner : (scoreLeft > scoreRight ? left : right);
        TournamentClientHandler loser = winner == left ? right : left;
        OnlineLeaderboardStore.recordMatch(left.getDisplayName(), right.getDisplayName(), winner.getDisplayName());
        broadcast("RESULT|" + stage + "|" + cleanProtocol(winner.getDisplayName()) + "|" + scoreLeft + "|" + scoreRight);
        broadcastLeaderboard();
        sleep(2200);
        return winner;
    }

    private void resetMatch() {
        leftUp = leftDown = rightUp = rightDown = false;
        gameOver = false;
        scoreLeft = scoreRight = 0;
        leftPaddleHits = rightPaddleHits = 0;
        timeoutWinner = null;
        ballX = WIDTH / 2.0;
        ballY = HEIGHT / 2.0;
        ballDX = 4;
        ballDY = 3;
        leftY = rightY = 200;
        matchStartMillis = 0;
        broadcast("MATCH_RESET");
    }

    private void countdown() {
        for (int n = 3; n >= 1 && allConnected(); n--) {
            broadcast("COUNTDOWN|" + n);
            sleep(1000);
        }
        if (allConnected()) {
            matchStartMillis = System.currentTimeMillis();
            broadcast("COUNTDOWN|GO!");
            sleep(650);
            broadcast("START");
        }
    }

    private void runGameLoop() {
        final int paddleHeight = 100;
        final int ballSize = 14;
        while (!gameOver && serverRunning && allConnected()) {
            if (leftUp) leftY -= 6;
            if (leftDown) leftY += 6;
            if (rightUp) rightY -= 6;
            if (rightDown) rightY += 6;
            leftY = Math.max(0, Math.min(HEIGHT - paddleHeight, leftY));
            rightY = Math.max(0, Math.min(HEIGHT - paddleHeight, rightY));

            ballX += ballDX;
            ballY += ballDY;
            if (ballY <= 0 || ballY >= HEIGHT - ballSize) ballDY = -ballDY;
            if (ballDX < 0 && ballX <= 42 && ballX + ballSize >= 30
                    && ballY + ballSize >= leftY && ballY <= leftY + paddleHeight) {
                ballX = 42;
                leftPaddleHits++;
                ballDX = Math.abs(ballDX) * 1.04;
                ballDY += (ballY - (leftY + paddleHeight / 2.0)) * 0.035;
            }
            if (ballDX > 0 && ballX + ballSize >= WIDTH - 42 && ballX <= WIDTH - 30
                    && ballY + ballSize >= rightY && ballY <= rightY + paddleHeight) {
                ballX = WIDTH - 56;
                rightPaddleHits++;
                ballDX = -Math.abs(ballDX) * 1.04;
                ballDY += (ballY - (rightY + paddleHeight / 2.0)) * 0.035;
            }
            double speed = Math.hypot(ballDX, ballDY);
            if (speed > 10) { ballDX *= 10 / speed; ballDY *= 10 / speed; }

            if (ballX < 0) {
                scoreRight++;
                resetBall();
            } else if (ballX > WIDTH) {
                scoreLeft++;
                resetBall();
            }
            if (scoreLeft >= WIN_SCORE || scoreRight >= WIN_SCORE) gameOver = true;
            if (!gameOver && matchStartMillis > 0
                    && System.currentTimeMillis() - matchStartMillis >= MATCH_TIME_LIMIT_MS) {
                if (scoreLeft > scoreRight) timeoutWinner = activeLeft;
                else if (scoreRight > scoreLeft) timeoutWinner = activeRight;
                else if (leftPaddleHits > rightPaddleHits) timeoutWinner = activeLeft;
                else if (rightPaddleHits > leftPaddleHits) timeoutWinner = activeRight;
                else timeoutWinner = (System.nanoTime() & 1L) == 0L ? activeLeft : activeRight;
                broadcast("INFO|Match time limit reached. The server applied the score and return-count tiebreak.");
                gameOver = true;
            }
            broadcastState();
            sleep(16);
        }
        if (!allConnected()) {
            broadcast("INFO|A player disconnected. The tournament has been stopped.");
            serverRunning = false;
        }
    }

    private void resetBall() {
        ballX = WIDTH / 2.0;
        ballY = HEIGHT / 2.0;
        double direction = ballDX >= 0 ? -1 : 1;
        double speed = Math.min(4.0 + (scoreLeft + scoreRight) * 0.35, 8.0);
        ballDX = direction * speed;
        ballDY = (ballDY >= 0 ? 1 : -1) * Math.min(3.0 + (scoreLeft + scoreRight) * 0.2, 6.0);
    }

    private void broadcastState() {
        long elapsed = matchStartMillis == 0 ? 0 : (System.currentTimeMillis() - matchStartMillis) / 1000;
        broadcast("STATE|" + ballX + "|" + ballY + "|" + leftY + "|" + rightY + "|"
                + scoreLeft + "|" + scoreRight + "|" + gameOver + "|" + elapsed);
    }

    private boolean waitForAllNames() {
        long deadline = System.currentTimeMillis() + 120000;
        while (serverRunning && System.currentTimeMillis() < deadline) {
            if (clients.size() == 4 && clients.stream().allMatch(TournamentClientHandler::isJoined)) return true;
            if (clients.size() < 4) return false;
            sleep(100);
        }
        return false;
    }

    private boolean waitForAllReady() {
        broadcastLobby();
        while (serverRunning && allConnected() && clients.stream().anyMatch(c -> !c.isReady())) sleep(150);
        return serverRunning && allConnected() && clients.stream().allMatch(TournamentClientHandler::isReady);
    }

    boolean registerPlayerName(TournamentClientHandler handler, String requested) {
        String name = requested == null ? "" : requested.trim().replaceAll("[,|\\r\\n]", "_");
        if (name.isEmpty() || name.length() > 18 || !name.matches("[A-Za-z0-9 _-]+")) return false;
        for (TournamentClientHandler other : clients) {
            if (other != handler && other.isJoined() && other.getDisplayName().equalsIgnoreCase(name)) return false;
        }
        // The handler's name is set through this package-level setter.
        handler.setDisplayName(name);
        return true;
    }

    public void broadcastLobby() {
        int ready = 0;
        StringBuilder names = new StringBuilder();
        List<TournamentClientHandler> sorted = orderedPlayers();
        for (TournamentClientHandler c : sorted) {
            if (c.isReady()) ready++;
            if (names.length() > 0) names.append(";  ");
            names.append(c.getPlayerId()).append(": ").append(c.getDisplayName())
                    .append(c.isReady() ? " (READY)" : " (WAITING)");
        }
        broadcast("LOBBY|" + ready + "/4|" + names);
    }

    public void setMovement(TournamentClientHandler player, String movement) {
        if (gameOver || !tournamentStarted) return;
        if (player == activeLeft) {
            if ("UP".equals(movement)) { leftUp = true; leftDown = false; }
            else if ("DOWN".equals(movement)) { leftDown = true; leftUp = false; }
            else { leftUp = leftDown = false; }
        } else if (player == activeRight) {
            if ("UP".equals(movement)) { rightUp = true; rightDown = false; }
            else if ("DOWN".equals(movement)) { rightDown = true; rightUp = false; }
            else { rightUp = rightDown = false; }
        }
    }

    public void sendLeaderboard(TournamentClientHandler client) {
        String encoded = Base64.getEncoder().encodeToString(OnlineLeaderboardStore.leaderboardText().getBytes(StandardCharsets.UTF_8));
        client.sendMessage("LEADERBOARD|" + encoded);
    }

    private void broadcastLeaderboard() {
        String encoded = Base64.getEncoder().encodeToString(OnlineLeaderboardStore.leaderboardText().getBytes(StandardCharsets.UTF_8));
        broadcast("LEADERBOARD|" + encoded);
    }

    private void updateBracket(String sf1, String sf2, String finalText) {
        broadcast("BRACKET|" + cleanProtocol(sf1) + "|" + cleanProtocol(sf2) + "|" + cleanProtocol(finalText));
    }

    private void startLeaderboardService() {
        Thread service = new Thread(() -> {
            try (ServerSocket listener = new ServerSocket(LEADERBOARD_PORT)) {
                while (serverRunning) {
                    try (Socket socket = listener.accept();
                         BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                         PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {
                        String request = reader.readLine();
                        if ("GET_LEADERBOARD".equals(request)) {
                            String encoded = Base64.getEncoder().encodeToString(
                                    OnlineLeaderboardStore.leaderboardText().getBytes(StandardCharsets.UTF_8));
                            writer.println("LEADERBOARD|" + encoded);
                        } else {
                            writer.println("ERROR|Unsupported leaderboard request");
                        }
                    } catch (IOException e) {
                        if (serverRunning) System.out.println("Leaderboard request error: " + e.getMessage());
                    }
                }
            } catch (IOException e) {
                System.out.println("Could not start leaderboard service on port " + LEADERBOARD_PORT + ": " + e.getMessage());
            }
        }, "pong-online-leaderboard-service");
        service.setDaemon(true);
        service.start();
    }

    public void removeClient(TournamentClientHandler client) {
        clients.remove(client);
        System.out.println(client.getPlayerId() + " disconnected.");
        if (tournamentStarted && !tournamentComplete) {
            serverRunning = false;
            broadcast("INFO|A tournament participant disconnected. Please restart the tournament server.");
        } else {
            broadcastLobby();
        }
    }

    private List<TournamentClientHandler> orderedPlayers() {
        List<TournamentClientHandler> sorted = new ArrayList<>(clients);
        sorted.sort(Comparator.comparing(TournamentClientHandler::getPlayerId));
        return sorted;
    }

    private String nextPlayerId() {
        for (int i = 1; i <= 4; i++) {
            final String candidate = "P" + i;
            boolean used = clients.stream().anyMatch(c -> c.getPlayerId().equals(candidate));
            if (!used) return candidate;
        }
        return "P4";
    }

    private int connectedCount() { return clients.size(); }
    private boolean allConnected() { return clients.size() == 4; }
    private void broadcast(String message) { for (TournamentClientHandler c : clients) c.sendMessage(message); }
    private static String cleanProtocol(String value) { return value == null ? "" : value.replace("|", " ").replace("\n", " ").replace("\r", " "); }
    private void sleep(long millis) {
        try { Thread.sleep(millis); }
        catch (InterruptedException e) { Thread.currentThread().interrupt(); serverRunning = false; }
    }
}
