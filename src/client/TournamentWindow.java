package client;

import javax.swing.*;
import java.awt.*;

/** A local three-match tournament against the computer; two wins take the cup. */
public class TournamentWindow extends JFrame {
    private final String difficulty;
    private int match = 1, playerWins, computerWins;
    private final JLabel score = new JLabel();

    public TournamentWindow(String difficulty) {
        this.difficulty = difficulty;
        setTitle("Pong Tournament - Best of 3");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(850, 620);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        score.setHorizontalAlignment(SwingConstants.CENTER);
        score.setFont(new Font("Arial", Font.BOLD, 18));
        score.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        add(score, BorderLayout.NORTH);
        startMatch();
    }

    private void startMatch() {
        score.setText("TOURNAMENT  |  Match " + match + " of 3  |  You: " + playerWins + "  Computer: " + computerWins);
        SinglePlayerPanel panel = new SinglePlayerPanel(difficulty, this::matchFinished);
        getContentPane().removeAll();
        add(score, BorderLayout.NORTH);
        add(panel, BorderLayout.CENTER);
        revalidate();
        repaint();
        panel.requestFocusInWindow();
    }

    private void matchFinished(boolean playerWon) {
        if (playerWon) playerWins++; else computerWins++;
        SwingUtilities.invokeLater(() -> {
            if (playerWins == 2 || computerWins == 2 || match == 3) {
                boolean champion = playerWins > computerWins;
                String result = champion ? "YOU ARE THE TOURNAMENT CHAMPION!" : "COMPUTER WINS THE TOURNAMENT!";
                if (champion) PlayerDataStore.award("Local Player", "TOURNAMENT CHAMPION", "Win a best-of-three tournament");
                JOptionPane.showMessageDialog(this, result + "\nFinal tournament score: " + playerWins + " - " + computerWins,
                        "Tournament Finished", JOptionPane.INFORMATION_MESSAGE);
                dispose();
                new GameModeWindow().setVisible(true);
            } else {
                match++;
                JOptionPane.showMessageDialog(this, "Match " + (match - 1) + " completed.\nTournament score: " + playerWins + " - " + computerWins
                        + "\nNext match starts now.", "Tournament", JOptionPane.INFORMATION_MESSAGE);
                startMatch();
            }
        });
    }
}
