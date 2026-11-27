package client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;

/** Spectator-capable Pong view used by all four tournament participants. */
public class NetworkTournamentPanel extends JPanel {
    private NetworkTournamentClient client;
    private String playerId = "?", playerName = "Player", role = "SPECTATOR";
    private String stage = "Waiting for tournament...", leftName = "Player 1", rightName = "Player 2";
    private String status = "Waiting for tournament server...", countdown = "";
    private String bracket1 = "Semifinal 1: pending", bracket2 = "Semifinal 2: pending", bracketFinal = "Final: pending";
    private double ballX = 400, ballY = 250, leftY = 200, rightY = 200;
    private int scoreLeft, scoreRight, frame;
    private long elapsedSeconds;
    private boolean gameOver;
    private final JLabel statusLabel = new JLabel("Connecting...");
    private final JTextArea bracketArea = new JTextArea(3, 80);
    private final JLabel timerLabel = new JLabel("Time: 00:00");
    private final JButton leaderboardButton = new JButton("Shared Online Leaderboard");
    private final JButton mainMenuButton = new JButton("Main Menu");

    public NetworkTournamentPanel() {
        setPreferredSize(new Dimension(800, 650));
        setLayout(new BorderLayout(4, 4));
        setFocusable(true);

        bracketArea.setEditable(false);
        bracketArea.setFocusable(false);
        bracketArea.setBackground(new Color(18, 24, 38));
        bracketArea.setForeground(Color.WHITE);
        bracketArea.setFont(new Font("Monospaced", Font.BOLD, 12));
        bracketArea.setText("TOURNAMENT BRACKET\n" + bracket1 + "\n" + bracket2 + "\n" + bracketFinal);
        add(new JScrollPane(bracketArea), BorderLayout.NORTH);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 8));
        bottom.setBackground(new Color(24, 30, 42));
        statusLabel.setForeground(Color.WHITE);
        timerLabel.setForeground(Color.WHITE);
        bottom.add(statusLabel);
        bottom.add(timerLabel);
        bottom.add(leaderboardButton);
        bottom.add(mainMenuButton);
        add(bottom, BorderLayout.SOUTH);

        leaderboardButton.addActionListener(e -> {
            if (client != null) client.requestLeaderboard();
        });
        mainMenuButton.addActionListener(e -> returnToMainMenu());
        bindKey("W", KeyStroke.getKeyStroke("pressed W"), "UP");
        bindKey("S", KeyStroke.getKeyStroke("pressed S"), "DOWN");
        bindKey("UP", KeyStroke.getKeyStroke("pressed UP"), "UP");
        bindKey("DOWN", KeyStroke.getKeyStroke("pressed DOWN"), "DOWN");
        new Timer(16, e -> { frame++; repaint(); }).start();
    }

    public void setClient(NetworkTournamentClient client) { this.client = client; }
    public void setPlayerIdentity(String id, String name) {
        SwingUtilities.invokeLater(() -> { playerId = id; playerName = name; });
    }

    public void setBracket(String a, String b, String c) {
        SwingUtilities.invokeLater(() -> {
            bracket1 = a; bracket2 = b; bracketFinal = c;
            bracketArea.setText("TOURNAMENT BRACKET\n" + bracket1 + "\n" + bracket2 + "\n" + bracketFinal);
        });
    }

    public void startRound(String newStage, String left, String right, String newRole) {
        SwingUtilities.invokeLater(() -> {
            stage = newStage; leftName = left; rightName = right; role = newRole;
            resetMatchOnEdt();
            setStatus("SPECTATOR".equals(role)
                    ? "Watching " + stage + ": " + leftName + " vs " + rightName
                    : "Playing " + stage + " as " + role + " - " + playerName);
        });
    }

    public void setCountdown(String value) {
        SwingUtilities.invokeLater(() -> {
            countdown = value;
            if (!value.isEmpty()) setStatus("GO!".equals(value) ? "Match started" : "Starting in " + value);
            repaint();
        });
    }

    public void resetMatch() {
        SwingUtilities.invokeLater(this::resetMatchOnEdt);
    }

    private void resetMatchOnEdt() {
        ballX = 400; ballY = 250; leftY = rightY = 200;
        scoreLeft = scoreRight = 0; elapsedSeconds = 0; gameOver = false;
        countdown = ""; timerLabel.setText("Time: 00:00"); repaint();
    }

    public void updateState(double bx, double by, double ly, double ry, int sl, int sr, boolean over, long seconds) {
        SwingUtilities.invokeLater(() -> {
            ballX = bx; ballY = by; leftY = ly; rightY = ry;
            scoreLeft = sl; scoreRight = sr; gameOver = over; elapsedSeconds = seconds;
            timerLabel.setText(String.format("Time: %02d:%02d", seconds / 60, seconds % 60));
            repaint();
        });
    }

    public void showResult(String completedStage, String winner, int leftScore, int rightScore) {
        SwingUtilities.invokeLater(() -> {
            setStatus(completedStage + " finished. Winner: " + winner + " (" + leftScore + " - " + rightScore + ")");
            gameOver = true;
            countdown = "";
            repaint();
        });
    }

    public void showChampion(String champion) {
        SwingUtilities.invokeLater(() -> {
            setStatus("TOURNAMENT CHAMPION: " + champion);
            JOptionPane.showMessageDialog(this,
                    champion + " is the Four-Player Pong Tournament Champion!\nThe shared online leaderboard has been updated.",
                    "Tournament Complete", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    public void showLeaderboard(String text) {
        SwingUtilities.invokeLater(() -> {
            JTextArea area = new JTextArea(text, 18, 58);
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JOptionPane.showMessageDialog(this, new JScrollPane(area), "Shared Online Leaderboard", JOptionPane.INFORMATION_MESSAGE);
        });
    }

    public void setStatus(String value) {
        SwingUtilities.invokeLater(() -> { status = value; statusLabel.setText(value); });
    }

    private void bindKey(String name, KeyStroke key, String movement) {
        String action = "TOURNAMENT_MOVE_" + name;
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(key, action);
        getActionMap().put(action, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (client == null || gameOver) return;
                if ("LEFT".equals(role) && ("W".equals(name) || "S".equals(name))) client.sendMovement(movement);
                if ("RIGHT".equals(role) && ("UP".equals(name) || "DOWN".equals(name))) client.sendMovement(movement);
            }
        });
        KeyStroke release = KeyStroke.getKeyStroke(key.getKeyCode(), 0, true);
        String releaseAction = "TOURNAMENT_STOP_" + name;
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(release, releaseAction);
        getActionMap().put(releaseAction, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (client != null && ("LEFT".equals(role) || "RIGHT".equals(role))) client.sendMovement("STOP");
            }
        });
    }

    private void returnToMainMenu() {
        int answer = JOptionPane.showConfirmDialog(this,
                "Return to the main menu and leave this tournament session?",
                "Main Menu", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        if (client != null) client.disconnect();
        Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) window.dispose();
        new GameModeWindow().setVisible(true);
    }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        try {
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int width = getWidth();
            int top = 66;
            int height = getHeight() - 130;
            g.setColor(GameSettings.backgroundColor());
            g.fillRect(0, top, width, height);
            Color accent = GameSettings.playerColor();
            for (int i = 0; i < 20; i++) {
                int x = (i * 47 + frame / 2) % Math.max(1, width);
                g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 70));
                g.fillOval(x, top + (i * 31) % Math.max(1, height), 3, 3);
            }
            g.setColor(GameSettings.opponentColor());
            for (int y = top; y < top + height; y += 25) g.fillRect(width / 2 - 1, y, 2, 12);

            g.setColor(Color.WHITE);
            g.setFont(new Font("Arial", Font.BOLD, 28));
            g.drawString(String.valueOf(scoreLeft), width / 2 - 62, top + 42);
            g.drawString(String.valueOf(scoreRight), width / 2 + 32, top + 42);
            g.setFont(new Font("Arial", Font.BOLD, 14));
            g.drawString(stage + "  |  " + leftName + " vs " + rightName, 24, top + 22);
            g.setFont(new Font("Arial", Font.PLAIN, 12));
            g.drawString("LEFT: W / S", 30, top + height - 12);
            g.drawString("RIGHT: UP / DOWN", width - 150, top + height - 12);
            g.setColor(GameSettings.playerColor());
            g.fillRoundRect(30, top + (int) leftY, 12, 100, 8, 8);
            g.setColor(GameSettings.opponentColor());
            g.fillRoundRect(width - 42, top + (int) rightY, 12, 100, 8, 8);
            g.setColor(Color.WHITE);
            g.fillOval((int) ballX, top + (int) ballY, 14, 14);

            if (!"SPECTATOR".equals(role) && !role.isEmpty()) {
                g.setColor(Color.GREEN);
                g.drawString("YOU ARE PLAYING - " + role, 24, top + 44);
            } else {
                g.setColor(Color.YELLOW);
                g.drawString("SPECTATOR VIEW - WAIT FOR YOUR MATCH", 24, top + 44);
            }
            if (!countdown.isEmpty()) {
                g.setColor(Color.YELLOW);
                g.setFont(new Font("Arial", Font.BOLD, 62));
                g.drawString(countdown, width / 2 - countdown.length() * 18, top + height / 2);
            }
            if (gameOver) {
                g.setColor(Color.RED);
                g.setFont(new Font("Arial", Font.BOLD, 32));
                g.drawString("MATCH COMPLETE", width / 2 - 135, top + height / 2);
            }
        } finally {
            g.dispose();
        }
    }
}
