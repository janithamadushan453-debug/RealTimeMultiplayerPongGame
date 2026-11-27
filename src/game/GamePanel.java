
package game;

import javax.swing.JPanel;
import javax.swing.Timer;
import javax.swing.KeyStroke;
import javax.swing.AbstractAction;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;

public class GamePanel extends JPanel {

    public static final int WIDTH = 800;
    public static final int HEIGHT = 500;

    private final int paddleWidth = 14;
    private final int paddleHeight = 90;
    private final int ballSize = 14;

    private final int player1X = 30;
    private final int player2X = WIDTH - 30 - paddleWidth;

    private int player1Y = 200;
    private int player2Y = 200;

    private double ballX = WIDTH / 2.0;
    private double ballY = HEIGHT / 2.0;

    private double ballSpeedX = 5;
    private double ballSpeedY = 3;

    private int player1Score = 0;
    private int player2Score = 0;

    private final int paddleSpeed = 7;
    private final int winningScore = 5;

    private boolean p1Up = false;
    private boolean p1Down = false;
    private boolean p2Up = false;
    private boolean p2Down = false;

    private boolean gameOver = false;
    private String winner = "";

    private Timer gameTimer;

    public GamePanel() {

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);

        setupKeyboardControls();

        gameTimer = new Timer(16, e -> updateGame());

        gameTimer.start();
    }

    // Keyboard controls
    private void setupKeyboardControls() {

        bindKey(KeyEvent.VK_W, "p1UpPressed",
                () -> p1Up = true);

        bindKey(KeyEvent.VK_S, "p1DownPressed",
                () -> p1Down = true);

        bindKey(KeyEvent.VK_UP, "p2UpPressed",
                () -> p2Up = true);

        bindKey(KeyEvent.VK_DOWN, "p2DownPressed",
                () -> p2Down = true);

        bindKey(KeyEvent.VK_W, "p1UpReleased",
                () -> p1Up = false, true);

        bindKey(KeyEvent.VK_S, "p1DownReleased",
                () -> p1Down = false, true);

        bindKey(KeyEvent.VK_UP, "p2UpReleased",
                () -> p2Up = false, true);

        bindKey(KeyEvent.VK_DOWN, "p2DownReleased",
                () -> p2Down = false, true);

        bindKey(KeyEvent.VK_R, "restartGame",
                this::restartGame);
    }

    private void bindKey(int key, String name, Runnable action) {
        bindKey(key, name, action, false);
    }

    private void bindKey(int key, String name,
                         Runnable action, boolean released) {

        String keyName = name;

        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(
            KeyStroke.getKeyStroke(
                key,
                0,
                released
            ),
            keyName
        );

        getActionMap().put(keyName, new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                action.run();
            }
        });
    }

    // Update the game continuously
    private void updateGame() {

        if (gameOver) {
            repaint();
            return;
        }

        // Move paddles
        if (p1Up) player1Y -= paddleSpeed;
        if (p1Down) player1Y += paddleSpeed;

        if (p2Up) player2Y -= paddleSpeed;
        if (p2Down) player2Y += paddleSpeed;

        // Keep paddles inside the game window
        player1Y = Math.max(
            0, Math.min(HEIGHT - paddleHeight, player1Y)
        );

        player2Y = Math.max(
            0, Math.min(HEIGHT - paddleHeight, player2Y)
        );

        // Move ball
        ballX += ballSpeedX;
        ballY += ballSpeedY;

        // Top and bottom wall collision
        if (ballY <= 0 ||
            ballY + ballSize >= HEIGHT) {

            ballSpeedY = -ballSpeedY;
        }

        // Player 1 paddle collision
        if (ballSpeedX < 0 &&
            ballX <= player1X + paddleWidth &&
            ballX + ballSize >= player1X &&
            ballY + ballSize >= player1Y &&
            ballY <= player1Y + paddleHeight) {

            ballX = player1X + paddleWidth;
            ballSpeedX = Math.min(9, -ballSpeedX + 0.3);

            ballSpeedY += (ballY + ballSize / 2.0
                    - (player1Y + paddleHeight / 2.0)) * 0.08;

        }

        // Player 2 paddle collision
        if (ballSpeedX > 0 &&
            ballX + ballSize >= player2X &&
            ballX <= player2X + paddleWidth &&
            ballY + ballSize >= player2Y &&
            ballY <= player2Y + paddleHeight) {

            ballX = player2X - ballSize;
            ballSpeedX = Math.max(-9, -ballSpeedX - 0.3);

            ballSpeedY += (ballY + ballSize / 2.0
                    - (player2Y + paddleHeight / 2.0)) * 0.08;

        }

        // Keep vertical ball speed reasonable
        ballSpeedY = Math.max(-8, Math.min(8, ballSpeedY));

        // Player 2 scores if ball passes left side
        if (ballX + ballSize < 0) {

            player2Score++;
            checkWinner();
            resetBall();
        }

        // Player 1 scores if ball passes right side
        if (ballX > WIDTH) {

            player1Score++;
            checkWinner();
            resetBall();
        }

        repaint();
    }

    // Reset ball after a point
    private void resetBall() {

        ballX = WIDTH / 2.0;
        ballY = HEIGHT / 2.0;

        ballSpeedX = ballSpeedX > 0 ? -5 : 5;
        ballSpeedY = Math.random() > 0.5 ? 3 : -3;
    }

    // Check winning condition
    private void checkWinner() {

        if (player1Score >= winningScore) {

            winner = "PLAYER 1 WINS!";
            gameOver = true;

        } else if (player2Score >= winningScore) {

            winner = "PLAYER 2 WINS!";
            gameOver = true;

        }
    }

    // Restart the game
    private void restartGame() {

        player1Score = 0;
        player2Score = 0;

        player1Y = 200;
        player2Y = 200;

        p1Up = false;
        p1Down = false;
        p2Up = false;
        p2Down = false;

        gameOver = false;
        winner = "";

        resetBall();

        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {

        super.paintComponent(g);

        Graphics2D g2d = (Graphics2D) g;

        g2d.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g2d.setColor(Color.WHITE);

        // Center line
        for (int y = 0; y < HEIGHT; y += 20) {
            g2d.fillRect(WIDTH / 2 - 1, y, 2, 10);
        }

        // Paddles
        g2d.fillRect(
            player1X, player1Y,
            paddleWidth, paddleHeight
        );

        g2d.fillRect(
            player2X, player2Y,
            paddleWidth, paddleHeight
        );

        // Ball
        g2d.fillOval(
            (int) ballX,
            (int) ballY,
            ballSize,
            ballSize
        );

        // Player names
        g2d.setFont(new Font("Arial", Font.BOLD, 16));

        g2d.drawString("PLAYER 1", 25, 30);
        g2d.drawString("PLAYER 2", WIDTH - 110, 30);

        // Scoreboard
        g2d.setFont(new Font("Arial", Font.BOLD, 36));

        g2d.drawString(
            String.valueOf(player1Score),
            WIDTH / 2 - 70,
            55
        );

        g2d.drawString(
            String.valueOf(player2Score),
            WIDTH / 2 + 45,
            55
        );

        // Keyboard instructions
        g2d.setFont(new Font("Arial", Font.PLAIN, 13));

        g2d.drawString("W / S", 30, HEIGHT - 15);

        g2d.drawString(
            "UP / DOWN",
            WIDTH - 110,
            HEIGHT - 15
        );

        // Game over screen
        if (gameOver) {

            g2d.setFont(new Font("Arial", Font.BOLD, 38));

            int textWidth = g2d.getFontMetrics()
                               .stringWidth(winner);

            g2d.drawString(
                winner,
                (WIDTH - textWidth) / 2,
                HEIGHT / 2
            );

            g2d.setFont(new Font("Arial", Font.BOLD, 18));

            String restart = "Press R to Restart";

            int restartWidth = g2d.getFontMetrics()
                                  .stringWidth(restart);

            g2d.drawString(
                restart,
                (WIDTH - restartWidth) / 2,
                HEIGHT / 2 + 40
            );
        }
    }
}
