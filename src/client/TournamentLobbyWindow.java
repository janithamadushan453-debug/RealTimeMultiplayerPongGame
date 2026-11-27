package client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Four-player lobby; all connected players must press Ready. */
public class TournamentLobbyWindow extends JFrame {
    private final JLabel playerLabel = new JLabel("Player: Connecting...");
    private final JLabel connectionLabel = new JLabel("Connecting to tournament server...");
    private final JLabel countLabel = new JLabel("Players ready: 0/4");
    private final JTextArea playersArea = new JTextArea(5, 34);
    private final JLabel statusLabel = new JLabel("Waiting for four players...");
    private final JButton readyButton = new JButton("READY FOR TOURNAMENT");
    private Runnable readyAction;
    private boolean alreadyReady;

    public TournamentLobbyWindow() {
        setTitle("Four-Player Online Pong Tournament");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(540, 430);
        setResizable(false);
        setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBackground(new Color(18, 24, 38));
        root.setBorder(new EmptyBorder(22, 26, 22, 26));
        setContentPane(root);

        JLabel title = new JLabel("4-PLAYER TOURNAMENT LOBBY", SwingConstants.CENTER);
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 23));
        root.add(title, BorderLayout.NORTH);

        JPanel center = new JPanel();
        center.setOpaque(false);
        center.setLayout(new BoxLayout(center, BoxLayout.Y_AXIS));
        playerLabel.setForeground(Color.WHITE);
        connectionLabel.setForeground(new Color(255, 190, 80));
        countLabel.setForeground(Color.CYAN);
        statusLabel.setForeground(Color.WHITE);
        playersArea.setEditable(false);
        playersArea.setBackground(new Color(10, 16, 28));
        playersArea.setForeground(Color.WHITE);
        playersArea.setFont(new Font("Monospaced", Font.PLAIN, 13));
        center.add(playerLabel);
        center.add(Box.createVerticalStrut(6));
        center.add(connectionLabel);
        center.add(Box.createVerticalStrut(14));
        center.add(countLabel);
        center.add(Box.createVerticalStrut(6));
        center.add(new JScrollPane(playersArea));
        center.add(Box.createVerticalStrut(12));
        center.add(statusLabel);
        center.add(Box.createVerticalStrut(12));
        readyButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        readyButton.setEnabled(false);
        readyButton.addActionListener(e -> {
            if (!alreadyReady && readyAction != null) {
                alreadyReady = true;
                readyButton.setEnabled(false);
                readyButton.setText("READY - WAITING FOR OTHERS");
                readyAction.run();
            }
        });
        center.add(readyButton);
        root.add(center, BorderLayout.CENTER);
        JLabel help = new JLabel("Four unique player names are required. Matches are played one at a time.");
        help.setForeground(new Color(175, 185, 200));
        help.setFont(new Font("Arial", Font.ITALIC, 11));
        root.add(help, BorderLayout.SOUTH);
    }

    public void setReadyAction(Runnable action) { readyAction = action; }
    public void setPlayerIdentity(String id, String name) {
        SwingUtilities.invokeLater(() -> playerLabel.setText("You are " + id + " - " + name));
    }
    public void setConnectionStatus(String text, boolean connected) {
        SwingUtilities.invokeLater(() -> {
            connectionLabel.setText("● " + text);
            connectionLabel.setForeground(connected ? new Color(80, 220, 110) : Color.ORANGE);
            readyButton.setEnabled(connected && !alreadyReady);
        });
    }
    public void setLobbyStatus(String text) { SwingUtilities.invokeLater(() -> statusLabel.setText(text)); }
    public void updateLobby(String count, String players) {
        SwingUtilities.invokeLater(() -> {
            countLabel.setText("Players ready: " + count);
            playersArea.setText(players.replace(";  ", "\n"));
            statusLabel.setText("Waiting until all four players are connected and ready...");
        });
    }
}
