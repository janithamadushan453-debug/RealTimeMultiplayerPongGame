package client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/** Arcade-style selection screen for the ten-stage single-player campaign. */
public class MissionCampaignWindow extends JFrame {
    private final JLabel progressLabel = new JLabel();
    private final JProgressBar progressBar = new JProgressBar(0, 10);

    public MissionCampaignWindow() {
        setTitle("Pong Arena  |  Campaign Select");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1050, 850);
        setMinimumSize(new Dimension(920, 750));
        setLocationRelativeTo(null);

        ArcadeUI.BackdropPanel root = new ArcadeUI.BackdropPanel(new BorderLayout(16, 14), 1);
        root.setBorder(new EmptyBorder(20, 25, 16, 25));
        setContentPane(root);

        root.add(createHeader(), BorderLayout.NORTH);

        JPanel missions = new JPanel(new GridLayout(5, 2, 13, 12));
        missions.setOpaque(false);
        missions.setBorder(new EmptyBorder(2, 2, 2, 2));
        MissionDefinition[] all = MissionDefinition.all();
        int unlocked = MissionProgressStore.highestUnlocked();
        for (MissionDefinition mission : all) {
            boolean completed = MissionProgressStore.isCompleted(mission.id);
            boolean available = mission.id <= unlocked;
            ArcadeUI.MissionTile tile = new ArcadeUI.MissionTile(mission, completed, available);
            tile.addActionListener(e -> {
                dispose();
                new MissionGameWindow(mission).setVisible(true);
            });
            missions.add(tile);
        }
        root.add(missions, BorderLayout.CENTER);
        root.add(createFooter(), BorderLayout.SOUTH);
        refreshProgress();
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout(14, 8)) {
            @Override protected void paintComponent(Graphics graphics) {
                super.paintComponent(graphics);
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g.setPaint(new GradientPaint(0, 0, new Color(29, 37, 75), w, h, new Color(10, 17, 37)));
                g.fillRoundRect(0, 0, w, h, 23, 23);
                g.setColor(new Color(46, 226, 195, 28));
                g.fillOval(w - 250, -105, 300, 210);
                g.setColor(new Color(102, 151, 255, 65));
                g.drawRoundRect(0, 0, w - 1, h - 1, 23, 23);
                g.dispose();
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(16, 23, 15, 23));
        header.setPreferredSize(new Dimension(1000, 145));

        JPanel titleBlock = new JPanel();
        titleBlock.setOpaque(false);
        titleBlock.setLayout(new BoxLayout(titleBlock, BoxLayout.Y_AXIS));
        JLabel eyebrow = new JLabel("PONG ARENA     /     STORY CHALLENGE");
        eyebrow.setForeground(new Color(104, 235, 213));
        eyebrow.setFont(new Font("Segoe UI", Font.BOLD, 10));
        JLabel title = new JLabel("10-MISSION CAMPAIGN");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Segoe UI", Font.BOLD, 30));
        JLabel subtitle = new JLabel("Choose a level, master its objective and unlock the next arena.");
        subtitle.setForeground(new Color(190, 205, 230));
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        titleBlock.add(eyebrow);
        titleBlock.add(Box.createVerticalStrut(5));
        titleBlock.add(title);
        titleBlock.add(Box.createVerticalStrut(3));
        titleBlock.add(subtitle);
        header.add(titleBlock, BorderLayout.CENTER);

        JPanel progressPanel = new JPanel();
        progressPanel.setOpaque(false);
        progressPanel.setPreferredSize(new Dimension(280, 90));
        progressPanel.setLayout(new BoxLayout(progressPanel, BoxLayout.Y_AXIS));
        progressLabel.setForeground(Color.WHITE);
        progressLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        progressLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        progressBar.setStringPainted(false);
        progressBar.setValue(0);
        progressBar.setForeground(new Color(46, 225, 180));
        progressBar.setBackground(new Color(38, 52, 78));
        progressBar.setBorderPainted(false);
        progressBar.setPreferredSize(new Dimension(260, 12));
        progressBar.setMaximumSize(new Dimension(260, 12));
        progressBar.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel saveHint = new JLabel("PROGRESS SAVES AUTOMATICALLY");
        saveHint.setForeground(new Color(130, 159, 196));
        saveHint.setFont(new Font("Segoe UI", Font.BOLD, 9));
        saveHint.setAlignmentX(Component.LEFT_ALIGNMENT);
        progressPanel.add(progressLabel);
        progressPanel.add(Box.createVerticalStrut(12));
        progressPanel.add(progressBar);
        progressPanel.add(Box.createVerticalStrut(9));
        progressPanel.add(saveHint);
        header.add(progressPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel createFooter() {
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        JLabel note = new JLabel("10 UNIQUE ARENAS     •     COMPLETE A LEVEL TO UNLOCK THE NEXT");
        note.setForeground(new Color(135, 158, 192));
        note.setFont(new Font("Segoe UI", Font.BOLD, 10));
        footer.add(note, BorderLayout.WEST);

        JButton back = new JButton("‹   MAIN MENU");
        back.setFont(new Font("Segoe UI", Font.BOLD, 12));
        back.setForeground(Color.WHITE);
        back.setBackground(new Color(42, 62, 94));
        back.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(91, 128, 177)),
                BorderFactory.createEmptyBorder(9, 18, 9, 18)));
        back.setFocusPainted(false);
        back.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        back.addActionListener(e -> { dispose(); new GameModeWindow().setVisible(true); });
        footer.add(back, BorderLayout.EAST);
        return footer;
    }

    private void refreshProgress() {
        int done = MissionProgressStore.completedCount();
        progressLabel.setText("CAMPAIGN PROGRESS     " + done + " / 10");
        progressBar.setValue(done);
        if (MissionProgressStore.allCompleted()) {
            PlayerDataStore.award("Local Player", "CAMPAIGN LEGEND", "Complete all ten campaign missions");
        }
    }
}
