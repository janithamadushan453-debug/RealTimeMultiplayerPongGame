package client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Runs one campaign mission with a level-specific title banner and arena background. */
public class MissionGameWindow extends JFrame {
    private final MissionDefinition mission;
    private boolean resultHandled;

    public MissionGameWindow(MissionDefinition mission) {
        this.mission = mission;
        setTitle("Pong Arena  |  Level " + mission.id + " - " + mission.title);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 680);
        setMinimumSize(new Dimension(850, 640));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(new Color(7, 12, 25));

        JPanel header = new JPanel(new BorderLayout(12, 4));
        header.setBackground(new Color(13, 21, 40));
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, ArcadeUI.missionAccent(mission.id)),
                new EmptyBorder(10, 18, 10, 18)));
        JLabel level = new JLabel("LEVEL " + String.format("%02d", mission.id));
        level.setForeground(ArcadeUI.missionAccent(mission.id));
        level.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel name = new JLabel(mission.title.toUpperCase());
        name.setForeground(Color.WHITE);
        name.setFont(new Font("Segoe UI", Font.BOLD, 18));
        JLabel objective = new JLabel(mission.description);
        objective.setForeground(new Color(183, 199, 224));
        objective.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(level);
        text.add(Box.createVerticalStrut(2));
        text.add(name);
        text.add(Box.createVerticalStrut(2));
        text.add(objective);
        header.add(text, BorderLayout.CENTER);
        JLabel difficulty = new JLabel(mission.difficulty.toUpperCase());
        difficulty.setForeground(ArcadeUI.missionAccent(mission.id));
        difficulty.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.add(difficulty, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        SinglePlayerPanel panel = new SinglePlayerPanel(mission, this::missionFinished);
        add(panel, BorderLayout.CENTER);
        panel.requestFocusInWindow();
    }

    private void missionFinished(boolean success) {
        if (resultHandled) return;
        resultHandled = true;
        if (success) {
            MissionProgressStore.markCompleted(mission.id);
            PlayerDataStore.award("Local Player", "MISSION " + mission.id + " COMPLETE", mission.title);
        }
        SwingUtilities.invokeLater(() -> {
            String message = success
                    ? "MISSION COMPLETE!\nThe next mission is now unlocked."
                    : "MISSION FAILED.\nReview the objective and try again.";
            JOptionPane.showMessageDialog(this, message, "Mission Result",
                    success ? JOptionPane.INFORMATION_MESSAGE : JOptionPane.WARNING_MESSAGE);
            dispose();
            new MissionCampaignWindow().setVisible(true);
        });
    }
}
