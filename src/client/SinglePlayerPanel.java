package client;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.util.Random;
import java.util.function.Consumer;

/** Local single-player Pong. The computer controls the right paddle. */
public class SinglePlayerPanel extends JPanel {
    private static final int WIDTH = 800, HEIGHT = 500;
    private static final int PADDLE_H = 100, PADDLE_W = 12, BALL = 14;
    private static final int WIN_SCORE = 5;

    private double playerY = 200, computerY = 200;
    private int playerPaddleHeight = PADDLE_H;
    private double ballX = 393, ballY = 243, ballDX = 4, ballDY = 3;
    private int playerScore, computerScore;
    private boolean up, down, paused, gameOver, countdownActive = true;
    private int countdown = 3;
    private long startTime, elapsedSeconds;
    private final JLabel status = new JLabel("Get ready...", SwingConstants.CENTER);
    private final JLabel timerLabel = new JLabel("Time: 00:00");
    private final JButton pauseButton = new JButton("Pause");
    private final JButton finishButton = new JButton("Finish Game");
    private final JButton rematchButton = new JButton("Rematch");
    private final JButton mainMenuButton = new JButton("Main Menu");
    private final Timer gameTimer;
    private final Timer countdownTimer;
    private final Random random = new Random();
    private final String difficulty;
    private double aiSpeed = 4.2;
    private boolean powerUpVisible;
    private int powerUpX = 390, powerUpY = 170;
    private long powerUpExpires, nextPowerUpAt = System.currentTimeMillis() + 9000;
    private int animationFrame;
    private final Consumer<Boolean> tournamentResult;
    private final MissionDefinition mission;
    private final Consumer<Boolean> missionResult;
    private boolean resultSent;
    private boolean missionResultSent;
    private int powerUpsCollected;
    private boolean opponentScoredFirst;
    private boolean missionCompletedResult;
    private final double initialBallSpeed;

    public SinglePlayerPanel() { this("Normal", null); }
    public SinglePlayerPanel(String difficulty) { this(difficulty, null); }
    public SinglePlayerPanel(String difficulty, Consumer<Boolean> tournamentResult) {
        this(difficulty, tournamentResult, null, null);
    }
    public SinglePlayerPanel(MissionDefinition mission, Consumer<Boolean> missionResult) {
        this(mission.difficulty, null, mission, missionResult);
    }
    private SinglePlayerPanel(String difficulty, Consumer<Boolean> tournamentResult,
                              MissionDefinition mission, Consumer<Boolean> missionResult) {
        this.difficulty = difficulty;
        this.tournamentResult = tournamentResult;
        this.mission = mission;
        this.missionResult = missionResult;
        this.initialBallSpeed = mission == null ? 4.0 : mission.ballSpeed;
        if (mission != null && mission.requiredPowerUps > 0) nextPowerUpAt = System.currentTimeMillis() + 2500;
        this.ballDX = initialBallSpeed;
        this.ballDY = Math.max(2.5, initialBallSpeed * 0.72);
        if ("Easy".equalsIgnoreCase(difficulty)) aiSpeed = 2.7;
        else if ("Hard".equalsIgnoreCase(difficulty)) aiSpeed = 5.8;
        setPreferredSize(new Dimension(WIDTH, HEIGHT + 55));
        setBackground(Color.BLACK);
        setLayout(new BorderLayout());
        setFocusable(true);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 8));
        controls.setBackground(new Color(35, 35, 35));
        status.setForeground(Color.WHITE);
        timerLabel.setForeground(Color.WHITE);
        pauseButton.addActionListener(e -> togglePause());
        finishButton.addActionListener(e -> finishMatch());
        rematchButton.setEnabled(false);
        rematchButton.addActionListener(e -> restartMatch());
        mainMenuButton.addActionListener(e -> returnToMainMenu());
        controls.add(status);
        controls.add(timerLabel);
        controls.add(pauseButton);
        controls.add(finishButton);
        controls.add(rematchButton);
        controls.add(mainMenuButton);
        add(controls, BorderLayout.SOUTH);

        bindKeys();
        gameTimer = new Timer(16, e -> updateGame());
        countdownTimer = new Timer(1000, e -> {
            if (countdown > 0) {
                countdown--;
            } else {
                countdownTimerStop();
                countdownActive = false;
                startTime = System.currentTimeMillis();
                status.setText("Playing against Computer - W / S to move");
                playBeep();
            }
            repaint();
        });
        countdownTimer.start();
        gameTimer.start();
    }

    private void countdownTimerStop() { countdownTimer.stop(); }

    private void bindKeys() {
        bind(KeyEvent.VK_W, "UP_PRESS", () -> { if (!paused && !gameOver) up = true; }, false);
        bind(KeyEvent.VK_S, "DOWN_PRESS", () -> { if (!paused && !gameOver) down = true; }, false);
        bind(KeyEvent.VK_W, "UP_RELEASE", () -> up = false, true);
        bind(KeyEvent.VK_S, "DOWN_RELEASE", () -> down = false, true);
    }

    private void bind(int key, String name, Runnable action, boolean released) {
        KeyStroke stroke = KeyStroke.getKeyStroke(key, 0, released);
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(stroke, name);
        getActionMap().put(name, new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { action.run(); }
        });
    }

    private void updateGame() {
        if (countdownActive || paused || gameOver) { repaint(); return; }

        if (up) playerY -= 6;
        if (down) playerY += 6;
        playerY = clamp(playerY);

        // Computer paddle: follows the ball with a small reaction delay and error.
        double computerCenter = computerY + PADDLE_H / 2.0;
        double target = ballY + BALL / 2.0;
        if (computerCenter < target - 12) computerY += aiSpeed;
        else if (computerCenter > target + 12) computerY -= aiSpeed;
        computerY = clamp(computerY);

        ballX += ballDX;
        ballY += ballDY;
        if (ballY <= 0 || ballY >= HEIGHT - BALL) {
            ballDY = -ballDY;
            playBeep();
        }

        if (ballDX < 0 && ballX <= 42 && ballX + BALL >= 30
                && ballY + BALL >= playerY && ballY <= playerY + playerPaddleHeight) {
            ballX = 42;
            ballDX = Math.abs(ballDX) * 1.04;
            ballDY += (ballY - (playerY + playerPaddleHeight / 2.0)) * 0.035;
            playBeep();
        }
        if (ballDX > 0 && ballX + BALL >= WIDTH - 42 && ballX <= WIDTH - 30
                && ballY + BALL >= computerY && ballY <= computerY + PADDLE_H) {
            ballX = WIDTH - 56;
            ballDX = -Math.abs(ballDX) * 1.04;
            ballDY += (ballY - (computerY + PADDLE_H / 2.0)) * 0.035;
            playBeep();
        }

        double speed = Math.hypot(ballDX, ballDY);
        if (speed > 10) { ballDX *= 10 / speed; ballDY *= 10 / speed; }

        long now = System.currentTimeMillis();
        if (!powerUpVisible && now >= nextPowerUpAt) { powerUpVisible = true; powerUpX = 300 + random.nextInt(200); powerUpY = 70 + random.nextInt(330); }
        if (powerUpVisible && ballX < powerUpX + 18 && ballX + BALL > powerUpX && ballY < powerUpY + 18 && ballY + BALL > powerUpY) {
            powerUpVisible = false; playerPaddleHeight = 140; playerY = Math.max(0, playerY - 20); powerUpExpires = now + 6000; nextPowerUpAt = now + (mission != null && mission.requiredPowerUps > 0 ? 5000 : 14000); powerUpsCollected++; GameSettings.beep();
        }
        if (ballX < 0) {
            computerScore++;
            if (playerScore == 0 && computerScore == 1) opponentScoredFirst = true;
            playBeep();
            resetBall();
        } else if (ballX > WIDTH) {
            playerScore++;
            playBeep();
            resetBall();
        }

        if (powerUpExpires > 0 && now > powerUpExpires) { powerUpExpires = 0; playerPaddleHeight = PADDLE_H; }
        elapsedSeconds = (System.currentTimeMillis() - startTime) / 1000;
        timerLabel.setText(String.format("Time: %02d:%02d", elapsedSeconds / 60, elapsedSeconds % 60));
        if (mission != null && mission.timeLimitSeconds > 0 && elapsedSeconds >= mission.timeLimitSeconds
                && playerScore < mission.winScore && computerScore < mission.winScore) {
            endGame("TIME LIMIT REACHED");
        } else if (playerScore >= targetScore() || computerScore >= targetScore()) finishByScore();
        repaint();
    }

    private int targetScore() { return mission == null ? WIN_SCORE : mission.winScore; }

    private double clamp(double y) { return Math.max(0, Math.min(HEIGHT - playerPaddleHeight, y)); }

    private void resetBall() {
        ballX = WIDTH / 2.0 - BALL / 2.0;
        ballY = HEIGHT / 2.0 - BALL / 2.0;
        double direction = ballDX >= 0 ? -1 : 1;
        double speed = Math.min(initialBallSpeed + (playerScore + computerScore) * 0.35, 10.0);
        ballDX = direction * speed;
        ballDY = (random.nextBoolean() ? 1 : -1) * Math.min(3.0 + (playerScore + computerScore) * 0.2, 6.0);
    }

    private void togglePause() {
        if (gameOver || countdownActive) return;
        paused = !paused;
        pauseButton.setText(paused ? "Resume" : "Pause");
        status.setText(paused ? "Game Paused" : "Playing against Computer - W / S to move");
        up = down = false;
        repaint();
    }

    private void finishMatch() {
        if (gameOver) return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to finish this match?",
                "Finish Game", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) endGame("Match finished by player.");
    }

    private void finishByScore() {
        String winner = playerScore > computerScore ? "YOU WIN!" : "COMPUTER WINS!";
        endGame(winner);
    }

    private void endGame(String message) {
        if (gameOver) return;
        gameOver = true;
        paused = false;
        up = down = false;
        pauseButton.setEnabled(false);
        finishButton.setEnabled(false);
        rematchButton.setEnabled(tournamentResult == null && mission == null);
        boolean ordinaryWin = playerScore > computerScore;
        boolean missionWon = mission == null || mission.isCompleted(playerScore, computerScore,
                powerUpsCollected, elapsedSeconds, opponentScoredFirst);
        boolean finalWin = mission == null ? ordinaryWin : missionWon;
        missionCompletedResult = missionWon;
        String finalMessage = message;
        if (mission != null) finalMessage = missionWon ? "MISSION COMPLETE!" : "MISSION FAILED!";
        status.setText(finalMessage + "  Final score: " + playerScore + " - " + computerScore);
        PlayerDataStore.record("Local Player", finalWin);
        if (tournamentResult != null && !resultSent) { resultSent = true; tournamentResult.accept(ordinaryWin); }
        if (missionResult != null && !missionResultSent) { missionResultSent = true; missionResult.accept(missionWon); }
        GameSettings.beep();
        repaint();
    }

    private void restartMatch() {
        playerScore = computerScore = 0;
        playerY = computerY = 200; playerPaddleHeight = PADDLE_H; powerUpVisible = false; powerUpExpires = 0; nextPowerUpAt = System.currentTimeMillis() + (mission != null && mission.requiredPowerUps > 0 ? 2500 : 9000);
        ballX = WIDTH / 2.0 - BALL / 2.0;
        ballY = HEIGHT / 2.0 - BALL / 2.0;
        ballDX = initialBallSpeed;
        ballDY = Math.max(2.5, initialBallSpeed * 0.72);
        up = down = paused = gameOver = false;
        countdownActive = true;
        countdown = 3;
        elapsedSeconds = 0;
        powerUpsCollected = 0;
        opponentScoredFirst = false;
        timerLabel.setText("Time: 00:00");
        status.setText("Get ready...");
        pauseButton.setText("Pause");
        pauseButton.setEnabled(true);
        finishButton.setEnabled(true);
        rematchButton.setEnabled(false);
        countdownTimer.start();
        repaint();
    }

    private void returnToMainMenu() {
        if (!gameOver) {
            int answer = JOptionPane.showConfirmDialog(
                    this,
                    "Return to the main menu? Your current match will end.",
                    "Main Menu",
                    JOptionPane.YES_NO_OPTION
            );
            if (answer != JOptionPane.YES_OPTION) return;
        }

        gameTimer.stop();
        countdownTimer.stop();

        java.awt.Window window = SwingUtilities.getWindowAncestor(this);
        if (window != null) window.dispose();

        new GameModeWindow().setVisible(true);
    }

    private void playBeep() { GameSettings.beep(); }

    @Override protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        Graphics2D g = (Graphics2D) graphics.create();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int h = HEIGHT;
        animationFrame++;
        if (mission != null) {
            // Campaign levels use their own visual arena art instead of the shared theme background.
            ArcadeUI.paintMissionBackground(g, WIDTH, HEIGHT, mission.id, animationFrame);
        } else {
            g.setColor(GameSettings.backgroundColor()); g.fillRect(0, 0, WIDTH, HEIGHT);
            for (int i = 0; i < 22; i++) { int x = (i * 43 + animationFrame / 2) % WIDTH; int y = (i * 31) % HEIGHT;
                Color dot = GameSettings.playerColor(); g.setColor(new Color(dot.getRed(), dot.getGreen(), dot.getBlue(), 100)); g.fillOval(x, y, 3, 3); }
        }
        g.setColor(GameSettings.opponentColor());
        for (int y = 0; y < h; y += 25) g.fillRect(WIDTH / 2 - 1, y, 2, 12);
        g.setColor(Color.WHITE);
        g.setFont(new Font("Arial", Font.BOLD, 35));
        g.drawString(String.valueOf(playerScore), WIDTH / 2 - 70, 50);
        g.drawString(String.valueOf(computerScore), WIDTH / 2 + 40, 50);
        g.setFont(new Font("Arial", Font.BOLD, 14));
        g.drawString("YOU (W / S)", 30, 25);
        g.drawString("COMPUTER (AUTO)", WIDTH - 175, 25);
        g.setColor(GameSettings.playerColor());
        g.fillRoundRect(30, (int) playerY, PADDLE_W, playerPaddleHeight, 8, 8);
        g.setColor(GameSettings.opponentColor());
        g.fillRoundRect(WIDTH - 42, (int) computerY, PADDLE_W, PADDLE_H, 8, 8);
        g.setColor(GameSettings.theme().equals("Retro") ? new Color(255, 230, 170) : Color.WHITE);
        g.fillOval((int) ballX, (int) ballY, BALL, BALL);
        if (powerUpVisible) { g.setColor(Color.MAGENTA); g.fillOval(powerUpX, powerUpY, 18, 18); g.setColor(Color.WHITE); g.drawString("+", powerUpX + 5, powerUpY + 14); }
        if (powerUpExpires > System.currentTimeMillis()) { g.setColor(Color.MAGENTA); g.drawString("POWER-UP ACTIVE", 325, HEIGHT - 15); }
        g.setColor(Color.LIGHT_GRAY); g.drawString("Difficulty: " + difficulty, 340, 25);
        if (mission != null) {
            g.setColor(ArcadeUI.missionAccent(mission.id));
            g.setFont(new Font("Segoe UI", Font.BOLD, 12));
            String missionTag = "LEVEL " + String.format("%02d", mission.id) + "  /  " + mission.title.toUpperCase();
            FontMetrics metrics = g.getFontMetrics();
            g.drawString(missionTag, Math.max(12, (WIDTH - metrics.stringWidth(missionTag)) / 2), HEIGHT - 12);
        }

        if (countdownActive) {
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 70));
            String text = countdown > 0 ? String.valueOf(countdown) : "GO!";
            g.drawString(text, WIDTH / 2 - (text.length() * 20), HEIGHT / 2);
        } else if (paused && !gameOver) {
            g.setColor(Color.YELLOW);
            g.setFont(new Font("Arial", Font.BOLD, 42));
            g.drawString("GAME PAUSED", WIDTH / 2 - 155, HEIGHT / 2);
        } else if (gameOver) {
            g.setColor(Color.ORANGE);
            g.setFont(new Font("Arial", Font.BOLD, 36));
            String winner = mission != null ? (missionCompletedResult ? "MISSION COMPLETE!" : "MISSION FAILED!") : (playerScore > computerScore ? "YOU WIN!" : playerScore < computerScore ? "COMPUTER WINS!" : "MATCH FINISHED");
            g.drawString(winner, WIDTH / 2 - 150, HEIGHT / 2);
        }
        g.dispose();
    }
}
