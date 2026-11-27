package client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.Toolkit;

public class NetworkGamePanel extends JPanel {
    private NetworkClient networkClient;
    private double ballX = 400, ballY = 250, player1Y = 200, player2Y = 200;
    private int score1, score2;
    private boolean gameOver, gamePaused, connected;
    private String playerName = "Connecting...", status = "Connecting to server...";
    private String countdownText = "";
    private long elapsedSeconds;
    private final JLabel statusLabel = new JLabel("Connecting...");
    private final JLabel timerLabel = new JLabel("Time: 00:00");
    private final JButton pauseButton = new JButton("Pause");
    private final JButton finishButton = new JButton("Finish Game");
    private final JButton rematchButton = new JButton("Rematch");
    private final JButton mainMenuButton = new JButton("Main Menu");
    private final JLabel pingLabel = new JLabel("Ping: -- ms");
    private final JLabel roomLabel = new JLabel("Room: --");
    private final JTextArea chatArea = new JTextArea(3, 42);
    private final JTextField chatInput = new JTextField(30);
    private int animationFrame = 0;
    private boolean resultRecorded;

    public NetworkGamePanel() {
        setPreferredSize(new Dimension(800, 560));
        setBackground(Color.BLACK);
        setLayout(new BorderLayout());
        setFocusable(true);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        bottom.setBackground(new Color(35, 35, 35));
        statusLabel.setForeground(Color.WHITE);
        timerLabel.setForeground(Color.WHITE);
        pauseButton.addActionListener(e -> {
            if (networkClient != null && !gameOver && connected)
                networkClient.sendCommand(gamePaused ? "RESUME" : "PAUSE");
        });
        finishButton.addActionListener(e -> {
            if (networkClient == null || gameOver || !connected) return;
            int choice = JOptionPane.showConfirmDialog(this, "Finish this match for both players?",
                    "Finish Game", JOptionPane.YES_NO_OPTION);
            if (choice == JOptionPane.YES_OPTION) networkClient.sendCommand("FINISH");
        });
        rematchButton.setEnabled(false);
        mainMenuButton.addActionListener(e -> returnToMainMenu());
        rematchButton.addActionListener(e -> {
            if (networkClient != null && connected) {
                networkClient.sendCommand("REMATCH");
                rematchButton.setEnabled(false);
                status = "Rematch requested. Waiting for opponent...";
                statusLabel.setText(status);
            }
        });
        bottom.add(statusLabel);
        bottom.add(timerLabel);
        bottom.add(pauseButton);
        bottom.add(finishButton);
        bottom.add(rematchButton);
        bottom.add(mainMenuButton);
        bottom.add(pingLabel);
        bottom.add(roomLabel);
        JPanel chatPanel = new JPanel(new BorderLayout(5, 3));
        chatPanel.setBackground(new Color(22, 28, 40));
        chatArea.setEditable(false); chatArea.setLineWrap(true); chatArea.setWrapStyleWord(true);
        chatArea.setBackground(new Color(12, 18, 28)); chatArea.setForeground(Color.WHITE);
        JScrollPane chatScroll = new JScrollPane(chatArea);
        JPanel chatEntry = new JPanel(new BorderLayout(5, 0));
        JButton sendChat = new JButton("Send");
        Runnable send = () -> { String msg = chatInput.getText().trim(); if (!msg.isEmpty() && networkClient != null) { networkClient.sendChat(msg); chatInput.setText(""); } };
        sendChat.addActionListener(e -> send.run()); chatInput.addActionListener(e -> send.run());
        chatEntry.add(chatInput, BorderLayout.CENTER); chatEntry.add(sendChat, BorderLayout.EAST);
        chatPanel.add(chatScroll, BorderLayout.CENTER); chatPanel.add(chatEntry, BorderLayout.SOUTH);
        JPanel south = new JPanel(new BorderLayout()); south.add(bottom, BorderLayout.NORTH); south.add(chatPanel, BorderLayout.SOUTH);
        add(south, BorderLayout.SOUTH);
        setupControls();
        new Timer(16, e -> { animationFrame++; repaint(); }).start();
        new Timer(3000, e -> { if (networkClient != null && connected) networkClient.ping(); }).start();
    }

    public void setNetworkClient(NetworkClient client) { networkClient = client; }
    public void setPlayerName(String name) { playerName = name; setStatus("Connected as " + name); }
    public void setStatus(String value) {
        SwingUtilities.invokeLater(() -> { status = value; statusLabel.setText(value); repaint(); });
    }
    public void setConnectionStatus(String value, boolean isConnected) {
        SwingUtilities.invokeLater(() -> { connected = isConnected; status = value; statusLabel.setText("● " + value);
            statusLabel.setForeground(isConnected ? new Color(80, 220, 100) : Color.ORANGE);
            updateButtons(); repaint(); });
    }
    public void showCountdown(String value) {
        SwingUtilities.invokeLater(() -> { countdownText = value; status = value.equals("GO!") ? "Game started" : "Get ready..."; statusLabel.setText(status); repaint(); });
    }
    public void updateGameState(double bx, double by, double p1, double p2, int s1, int s2, boolean over, long seconds) {
        SwingUtilities.invokeLater(() -> { ballX = bx; ballY = by; player1Y = p1; player2Y = p2;
            score1 = s1; score2 = s2; gameOver = over; elapsedSeconds = seconds;
            timerLabel.setText(String.format("Time: %02d:%02d", seconds / 60, seconds % 60));
            updateButtons(); repaint(); });
    }
    public void setPaused(boolean value) {
        SwingUtilities.invokeLater(() -> { gamePaused = value; status = value ? "Game paused" : "Game running";
            statusLabel.setText(status); pauseButton.setText(value ? "Resume" : "Pause"); repaint(); });
    }
    public void showWinner(int s1, int s2, String winner) {
        SwingUtilities.invokeLater(() -> { score1 = s1; score2 = s2; gameOver = true; gamePaused = false;
            if (!resultRecorded) {
                boolean won = winner.equalsIgnoreCase(playerName) || winner.equalsIgnoreCase("PLAYER_1") && playerName.equalsIgnoreCase("PLAYER_1")
                        || winner.equalsIgnoreCase("PLAYER_2") && playerName.equalsIgnoreCase("PLAYER_2");
                if (!"MATCH_ENDED".equals(winner)) PlayerDataStore.record(playerName, won);
                resultRecorded = true;
            }
            countdownText = ""; status = ("MATCH_ENDED".equals(winner) ? "Match finished" : winner + " wins!")
                    + " Final score: " + s1 + " - " + s2;
            statusLabel.setText(status); pauseButton.setEnabled(false); finishButton.setEnabled(false);
            rematchButton.setEnabled(true); playSound("WIN"); repaint(); });
    }
    public void setRematchAvailable() {
        SwingUtilities.invokeLater(() -> { rematchButton.setEnabled(true); status = "Match finished. Both players can select Rematch."; statusLabel.setText(status); });
    }
    public void setRematchWaiting(boolean p1, boolean p2) {
        setStatus("Rematch votes - Player 1: " + (p1 ? "Ready" : "Waiting") + " | Player 2: " + (p2 ? "Ready" : "Waiting"));
    }
    public void resetForNewMatch() {
        SwingUtilities.invokeLater(() -> { score1 = score2 = 0; elapsedSeconds = 0; gameOver = false; gamePaused = false;
            resultRecorded = false;
            countdownText = ""; rematchButton.setEnabled(false); pauseButton.setText("Pause");
            pauseButton.setEnabled(true); finishButton.setEnabled(true); timerLabel.setText("Time: 00:00"); repaint(); });
    }
    public void playSound(String type) {
        SwingUtilities.invokeLater(() -> {
            if (GameSettings.soundEnabled() && GameSettings.volume() > 0) {
                Toolkit.getDefaultToolkit().beep();
                if ("WIN".equals(type)) Toolkit.getDefaultToolkit().beep();
            }
        });
    }
    public void addChatMessage(String sender, String message) {
        SwingUtilities.invokeLater(() -> { chatArea.append(sender + ": " + message + "\n"); chatArea.setCaretPosition(chatArea.getDocument().getLength()); });
    }
    public void updatePing(long ms) { SwingUtilities.invokeLater(() -> pingLabel.setText("Ping: " + ms + " ms")); }
    public void setRoomCode(String code) { SwingUtilities.invokeLater(() -> roomLabel.setText("Room: " + code)); }
    private void returnToMainMenu() {
        int answer = JOptionPane.showConfirmDialog(
                this,
                "Return to the main menu? You will leave the current multiplayer match.",
                "Main Menu",
                JOptionPane.YES_NO_OPTION
        );
        if (answer != JOptionPane.YES_OPTION) return;

        if (networkClient != null) networkClient.disconnect();

        java.awt.Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) window.dispose();

        new GameModeWindow().setVisible(true);
    }

    private void updateButtons() {
        pauseButton.setEnabled(connected && !gameOver);
        finishButton.setEnabled(connected && !gameOver);
    }
    private void setupControls() {
        bindKey("W", KeyStroke.getKeyStroke("pressed W"), "UP");
        bindKey("S", KeyStroke.getKeyStroke("pressed S"), "DOWN");
        bindKey("UP", KeyStroke.getKeyStroke("pressed UP"), "UP");
        bindKey("DOWN", KeyStroke.getKeyStroke("pressed DOWN"), "DOWN");
    }
    private void bindKey(String name, KeyStroke key, String movement) {
        String action = "MOVE_" + name;
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(key, action);
        getActionMap().put(action, new AbstractAction() { public void actionPerformed(ActionEvent e) {
            if (networkClient != null && connected && !gameOver && !gamePaused) networkClient.sendMovement(movement);
        }});
        KeyStroke release = KeyStroke.getKeyStroke(key.getKeyCode(), 0, true);
        String releaseAction = "STOP_" + name;
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(release, releaseAction);
        getActionMap().put(releaseAction, new AbstractAction() { public void actionPerformed(ActionEvent e) {
            if (networkClient != null) networkClient.sendMovement("STOP");
        }});
    }
    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics;
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int width = getWidth(), height = getHeight() - 55;
        // Subtle animated background lines.
        g.setColor(GameSettings.backgroundColor()); g.fillRect(0, 0, width, height);
        for (int i = 0; i < 18; i++) {
            int x = (i * 53 + animationFrame / 2) % Math.max(1, width);
            Color dot = GameSettings.playerColor(); g.setColor(new Color(dot.getRed(), dot.getGreen(), dot.getBlue(), 90)); g.fillOval(x, (i * 37) % Math.max(1, height), 3, 3);
        }
        g.setColor(GameSettings.opponentColor());
        for (int y = 0; y < height; y += 25) g.fillRect(width / 2 - 1, y, 2, 12);
        g.setColor(Color.WHITE); g.setFont(new Font("Arial", Font.BOLD, 35));
        g.drawString(String.valueOf(score1), width / 2 - 70, 50); g.drawString(String.valueOf(score2), width / 2 + 40, 50);
        g.setColor(GameSettings.playerColor()); g.fillRoundRect(30, (int) player1Y, 12, 100, 8, 8);
        g.setColor(GameSettings.opponentColor()); g.fillRoundRect(width - 42, (int) player2Y, 12, 100, 8, 8);
        g.setColor(Color.WHITE); g.fillOval((int) ballX, (int) ballY, 14, 14);
        g.setFont(new Font("Arial", Font.BOLD, 14)); g.drawString("Player 1 (W / S)", 30, 25); g.drawString("Player 2 (UP / DOWN)", width - 190, 25);
        if (!countdownText.isEmpty()) {
            g.setColor(Color.YELLOW); g.setFont(new Font("Arial", Font.BOLD, 64));
            g.drawString(countdownText, width / 2 - (countdownText.length() * 18), height / 2);
        }
        if (gamePaused && !gameOver) { g.setColor(Color.YELLOW); g.setFont(new Font("Arial", Font.BOLD, 42)); g.drawString("GAME PAUSED", width / 2 - 155, height / 2); }
        if (gameOver) { g.setColor(Color.RED); g.setFont(new Font("Arial", Font.BOLD, 34)); g.drawString("GAME OVER", width / 2 - 115, height / 2 - 15); }
    }
}
