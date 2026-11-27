package client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class GameLobbyWindow extends JFrame {

    private final JLabel playerLabel = new JLabel("Player: Connecting...");
    private final JLabel connectionLabel = new JLabel("● Connecting to server...");
    private final JLabel lobbyStatusLabel = new JLabel("Waiting for both players...");
    private final JLabel player1ReadyLabel = new JLabel("Player 1: Waiting");
    private final JLabel player2ReadyLabel = new JLabel("Player 2: Waiting");
    private final JButton readyButton = new JButton("READY / START GAME");
    private Runnable readyAction;
    private boolean alreadyReady;

    public GameLobbyWindow() {
        setTitle("Multiplayer Pong - Game Lobby");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(520, 390);
        setResizable(false);
        setLocationRelativeTo(null);

        JPanel background = new JPanel(new BorderLayout(12, 12));
        background.setBackground(new Color(18, 24, 38));
        background.setBorder(new EmptyBorder(24, 28, 24, 28));
        setContentPane(background);

        JLabel title = new JLabel("MULTIPLAYER PONG", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 27));
        background.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));

        playerLabel.setForeground(Color.WHITE);
        playerLabel.setFont(new Font("Arial", Font.BOLD, 17));
        connectionLabel.setForeground(new Color(255, 190, 80));
        lobbyStatusLabel.setForeground(Color.WHITE);
        lobbyStatusLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        player1ReadyLabel.setForeground(Color.LIGHT_GRAY);
        player2ReadyLabel.setForeground(Color.LIGHT_GRAY);

        center.add(playerLabel);
        center.add(Box.createVerticalStrut(8));
        center.add(connectionLabel);
        center.add(Box.createVerticalStrut(22));
        center.add(player1ReadyLabel);
        center.add(Box.createVerticalStrut(8));
        center.add(player2ReadyLabel);
        center.add(Box.createVerticalStrut(20));
        center.add(lobbyStatusLabel);
        center.add(Box.createVerticalStrut(22));

        readyButton.setFont(new Font("Arial", Font.BOLD, 16));
        readyButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        readyButton.setFocusPainted(false);
        readyButton.setEnabled(false);
        readyButton.addActionListener(e -> {
            if (readyAction != null && !alreadyReady) {
                alreadyReady = true;
                readyButton.setEnabled(false);
                readyButton.setText("WAITING FOR OPPONENT...");
                lobbyStatusLabel.setText("You are ready. Waiting for the other player...");
                readyAction.run();
            }
        });
        center.add(readyButton);

        background.add(center, BorderLayout.CENTER);

        JLabel help = new JLabel("Both players must be ready before the match begins.");
        help.setForeground(new Color(175, 185, 200));
        help.setFont(new Font("Arial", Font.ITALIC, 12));
        background.add(help, BorderLayout.SOUTH);
    }

    public void setReadyAction(Runnable action) {
        this.readyAction = action;
    }

    public void setPlayerName(String name) {
        SwingUtilities.invokeLater(() -> playerLabel.setText("Player: " + name));
    }

    public void setConnectionStatus(String text, boolean connected) {
        SwingUtilities.invokeLater(() -> {
            connectionLabel.setText("● " + text);
            connectionLabel.setForeground(connected ? new Color(80, 220, 110) : Color.ORANGE);
            readyButton.setEnabled(connected && !alreadyReady);
        });
    }

    public void setLobbyStatus(String text) {
        SwingUtilities.invokeLater(() -> lobbyStatusLabel.setText(text));
    }

    public void updateReadyStatus(boolean player1Ready, boolean player2Ready) {
        SwingUtilities.invokeLater(() -> {
            player1ReadyLabel.setText("Player 1: " + (player1Ready ? "READY" : "Waiting"));
            player2ReadyLabel.setText("Player 2: " + (player2Ready ? "READY" : "Waiting"));
            player1ReadyLabel.setForeground(player1Ready ? new Color(80, 220, 110) : Color.LIGHT_GRAY);
            player2ReadyLabel.setForeground(player2Ready ? new Color(80, 220, 110) : Color.LIGHT_GRAY);
            if (player1Ready && player2Ready) {
                lobbyStatusLabel.setText("Both players ready! Launching the game...");
            }
        });
    }
}
