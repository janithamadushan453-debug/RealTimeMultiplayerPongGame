package client;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Portrait, mobile-inspired neon launcher for Pong Arena.
 * All existing menu actions are preserved; this class only reorganizes the UI.
 */
public class GameModeWindow extends JFrame {
    private static final Color BG = new Color(6, 10, 23);
    private static final Color CYAN = new Color(38, 235, 218);
    private static final Color PINK = new Color(255, 67, 174);

    private JScrollPane scrollPane;

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameModeWindow().setVisible(true));
    }

    public GameModeWindow() {
        setTitle("PONG ARENA | Arcade Home");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        Dimension screen = Toolkit.getDefaultToolkit().getScreenSize();
        int windowWidth = Math.min(540, Math.max(455, screen.width - 60));
        int windowHeight = Math.min(920, Math.max(680, screen.height - 80));
        setSize(windowWidth, windowHeight);
        setMinimumSize(new Dimension(455, 650));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(BG);
        setContentPane(root);

        root.add(createTopBar(), BorderLayout.NORTH);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setBorder(new EmptyBorder(13, 17, 22, 17));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        content.add(createBrandHeader());
        content.add(Box.createVerticalStrut(13));
        content.add(createQuickPlayCard());
        content.add(Box.createVerticalStrut(19));
        content.add(sectionHeader("GAME MODES", "CHOOSE YOUR MATCH"));
        content.add(Box.createVerticalStrut(9));

        NeonCardButton local = card("01", "LOCAL MULTIPLAYER", "Play with another person over LAN", new Color(31, 205, 221));
        NeonCardButton tournament = card("02", "ARCADE TOURNAMENT", "Best of 3 against the computer", new Color(255, 183, 62));
        NeonCardButton onlineCup = card("4P", "4-PLAYER ONLINE CUP", "Join the knockout tournament", new Color(255, 75, 171));
        NeonCardButton campaign = card("10", "10-MISSION CAMPAIGN", "Complete missions and unlock arenas", new Color(38, 224, 174));
        addFullWidth(content, local);
        content.add(Box.createVerticalStrut(8));
        addFullWidth(content, tournament);
        content.add(Box.createVerticalStrut(8));
        addFullWidth(content, onlineCup);
        content.add(Box.createVerticalStrut(8));
        addFullWidth(content, campaign);

        content.add(Box.createVerticalStrut(19));
        content.add(sectionHeader("YOUR ARCADE", "PROFILE  /  STATS  /  EXTRAS"));
        content.add(Box.createVerticalStrut(9));

        JPanel tools = new JPanel(new GridLayout(3, 2, 9, 9));
        tools.setOpaque(false);
        tools.setAlignmentX(Component.LEFT_ALIGNMENT);
        tools.add(smallCard("⚙", "SETTINGS & THEMES", "Neon · Retro · Space · Ocean", new Color(156, 126, 255)));
        tools.add(smallCard("ID", "PLAYER PROFILE", "Your player information", new Color(73, 177, 255)));
        tools.add(smallCard("★", "LOCAL RANKINGS", "Personal best records", new Color(255, 200, 81)));
        tools.add(smallCard("◎", "ONLINE LEADERBOARD", "Shared tournament rankings", new Color(36, 205, 219)));
        tools.add(smallCard("≡", "MATCH HISTORY", "Review completed matches", new Color(105, 163, 224)));
        tools.add(smallCard("✦", "ACHIEVEMENTS", "Your unlocked rewards", new Color(220, 103, 255)));
        content.add(tools);

        content.add(Box.createVerticalStrut(12));
        NeonCardButton exit = card("×", "EXIT PONG ARENA", "Close the game", new Color(255, 96, 115));
        addFullWidth(content, exit);

        scrollPane = new JScrollPane(content,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scrollPane.setBorder(null);
        scrollPane.setOpaque(false);
        scrollPane.getViewport().setOpaque(false);
        scrollPane.getVerticalScrollBar().setUnitIncrement(18);
        scrollPane.getVerticalScrollBar().setPreferredSize(new Dimension(7, 0));
        scrollPane.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            @Override protected void configureScrollBarColors() {
                thumbColor = new Color(38, 205, 205);
                trackColor = new Color(8, 14, 28);
            }
            @Override protected JButton createDecreaseButton(int orientation) { return zeroButton(); }
            @Override protected JButton createIncreaseButton(int orientation) { return zeroButton(); }
            private JButton zeroButton() {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension(0, 0));
                b.setMinimumSize(new Dimension(0, 0));
                b.setMaximumSize(new Dimension(0, 0));
                return b;
            }
        });
        root.add(scrollPane, BorderLayout.CENTER);

        root.add(createBottomNavigation(), BorderLayout.SOUTH);

        // Existing game actions: same destinations and network clients as before.
        local.addActionListener(e -> openLocalMultiplayer());
        tournament.addActionListener(e -> openTournament());
        onlineCup.addActionListener(e -> openOnlineTournament());
        campaign.addActionListener(e -> {
            dispose();
            new MissionCampaignWindow().setVisible(true);
        });
        exit.addActionListener(e -> confirmExit());
    }

    private JPanel createTopBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setBackground(new Color(8, 14, 29));
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(34, 66, 87)),
                new EmptyBorder(9, 17, 9, 17)));
        JLabel brand = new JLabel("◈  PONG ARENA");
        brand.setForeground(CYAN);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JLabel status = new JLabel("●  GAME READY");
        status.setForeground(new Color(88, 231, 183));
        status.setFont(new Font("Segoe UI", Font.BOLD, 9));
        bar.add(brand, BorderLayout.WEST);
        bar.add(status, BorderLayout.EAST);
        return bar;
    }

    private JPanel createBrandHeader() {
        JPanel header = new JPanel();
        header.setOpaque(false);
        header.setLayout(new BoxLayout(header, BoxLayout.Y_AXIS));
        JLabel eyebrow = label("REAL-TIME MULTIPLAYER  •  ARCADE EDITION", new Color(106, 142, 171), 9, Font.BOLD);
        JLabel title = label("PONG ARENA", Color.WHITE, 31, Font.BOLD);
        title.setBorder(new EmptyBorder(1, 0, 0, 0));
        JLabel subtitle = label("ENTER THE ARENA. OWN THE GAME.", new Color(162, 185, 210), 10, Font.BOLD);
        JLabel accent = label("━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━", CYAN, 9, Font.PLAIN);
        header.add(eyebrow);
        header.add(Box.createVerticalStrut(3));
        header.add(title);
        header.add(Box.createVerticalStrut(1));
        header.add(subtitle);
        header.add(Box.createVerticalStrut(7));
        header.add(accent);
        return header;
    }

    private JButton createQuickPlayCard() {
        JButton play = new JButton() {
            private boolean hover;
            {
                setOpaque(false);
                setContentAreaFilled(false);
                setBorderPainted(false);
                setFocusPainted(false);
                setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
                setPreferredSize(new Dimension(470, 137));
                setMaximumSize(new Dimension(Integer.MAX_VALUE, 137));
                addChangeListener(e -> {
                    boolean next = getModel().isRollover();
                    if (hover != next) { hover = next; repaint(); }
                });
            }
            @Override protected void paintComponent(Graphics graphics) {
                Graphics2D g = (Graphics2D) graphics.create();
                g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g.setColor(new Color(0, 0, 0, 110));
                g.fillRoundRect(2, 6, w - 4, h - 8, 19, 19);
                g.setPaint(new GradientPaint(0, 0, new Color(15, 49, 61), w, h, new Color(11, 19, 39)));
                g.fillRoundRect(0, 0, w - 4, h - 10, 18, 18);
                g.setColor(new Color(38, 236, 218, hover ? 235 : 115));
                g.setStroke(new BasicStroke(1.2f));
                g.drawRoundRect(0, 0, w - 5, h - 11, 18, 18);
                g.setColor(new Color(255, 62, 174, 45));
                g.fillOval(w - 170, -48, 205, 170);

                g.setFont(new Font("Segoe UI", Font.BOLD, 9));
                g.setColor(CYAN);
                g.drawString("FEATURED MODE  /  START HERE", 17, 24);
                g.setFont(new Font("Segoe UI", Font.BOLD, 21));
                g.setColor(Color.WHITE);
                g.drawString("PLAY NOW", 17, 54);
                g.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g.setColor(new Color(180, 207, 222));
                g.drawString("Jump into a quick match against the computer", 17, 73);
                g.setFont(new Font("Segoe UI", Font.BOLD, 9));
                g.setColor(new Color(77, 240, 206));
                g.drawString("▶  SINGLE PLAYER", 17, 105);

                // Mini neon Pong court illustration.
                int cw = Math.min(122, Math.max(88, w / 4));
                int ch = 70, cx = w - cw - 19, cy = 33;
                g.setColor(new Color(2, 8, 20, 145));
                g.fillRoundRect(cx, cy, cw, ch, 11, 11);
                g.setColor(new Color(50, 144, 164, 130));
                g.drawRoundRect(cx, cy, cw, ch, 11, 11);
                g.setStroke(new BasicStroke(1.1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 1f, new float[]{3, 5}, 0));
                g.drawLine(cx + cw / 2, cy + 7, cx + cw / 2, cy + ch - 7);
                g.setStroke(new BasicStroke(4.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g.setColor(CYAN); g.drawLine(cx + 11, cy + 18, cx + 11, cy + 52);
                g.setColor(PINK); g.drawLine(cx + cw - 11, cy + 18, cx + cw - 11, cy + 52);
                g.setColor(Color.WHITE); g.fillOval(cx + cw / 2 + 8, cy + 31, 7, 7);
                g.dispose();
            }
        };
        play.addActionListener(e -> openSinglePlayer());
        return play;
    }

    private JPanel sectionHeader(String title, String caption) {
        JPanel row = new JPanel(new BorderLayout());
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);
        JLabel heading = label(title, Color.WHITE, 12, Font.BOLD);
        JLabel note = label(caption, new Color(79, 211, 204), 8, Font.BOLD);
        row.add(heading, BorderLayout.WEST);
        row.add(note, BorderLayout.EAST);
        row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 21));
        return row;
    }

    private NeonCardButton card(String code, String title, String subtitle, Color accent) {
        NeonCardButton button = new NeonCardButton(code, title, subtitle, accent, false);
        button.setAlignmentX(Component.LEFT_ALIGNMENT);
        button.setPreferredSize(new Dimension(470, 69));
        button.setMaximumSize(new Dimension(Integer.MAX_VALUE, 69));
        return button;
    }

    private NeonCardButton smallCard(String code, String title, String subtitle, Color accent) {
        NeonCardButton button = new NeonCardButton(code, title, subtitle, accent, true);
        button.addActionListener(e -> runUtilityAction(title));
        return button;
    }

    private void addFullWidth(JPanel panel, Component component) {
        if (component instanceof JComponent) {
            ((JComponent) component).setAlignmentX(Component.LEFT_ALIGNMENT);
        }
        panel.add(component);
    }

    private JPanel createBottomNavigation() {
        JPanel nav = new JPanel(new GridLayout(1, 5, 0, 0));
        nav.setBackground(new Color(7, 12, 26));
        nav.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(34, 64, 82)),
                new EmptyBorder(5, 3, 5, 3)));
        nav.add(navButton("⌂", "HOME", CYAN, () -> scrollPane.getVerticalScrollBar().setValue(0)));
        nav.add(navButton("▶", "PLAY", new Color(66, 222, 191), this::openSinglePlayer));
        nav.add(navButton("★", "RANK", new Color(255, 198, 78), () -> showLocalLeaderboard()));
        nav.add(navButton("ID", "PROFILE", new Color(85, 177, 255), () -> showProfile()));
        nav.add(navButton("⚙", "SETTINGS", new Color(183, 137, 255), () -> new SettingsWindow(this).setVisible(true)));
        return nav;
    }

    private JButton navButton(String icon, String text, Color color, Runnable action) {
        JButton button = new JButton("<html><center><span style='font-size:15px;color:#" + hex(color) + "'>" + icon
                + "</span><br><span style='font-size:8px;color:#B6C6D9'>" + text + "</span></center></html>");
        button.setBackground(new Color(7, 12, 26));
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        button.addActionListener(e -> action.run());
        return button;
    }

    private void runUtilityAction(String title) {
        if (title.startsWith("SETTINGS")) new SettingsWindow(this).setVisible(true);
        else if (title.startsWith("PLAYER")) showProfile();
        else if (title.startsWith("LOCAL")) showLocalLeaderboard();
        else if (title.startsWith("ONLINE")) showOnlineLeaderboard();
        else if (title.startsWith("MATCH")) showHistory();
        else if (title.startsWith("ACHIEVEMENTS")) showAchievements();
    }

    private void openSinglePlayer() {
        dispose();
        new SinglePlayerWindow().setVisible(true);
    }

    private void openLocalMultiplayer() {
        String[] modes = {"Create Room", "Join Room"};
        int mode = JOptionPane.showOptionDialog(this,
                "Create a new room or join an existing room?", "Multiplayer Room",
                JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE, null, modes, modes[0]);
        if (mode < 0) return;
        String code = JOptionPane.showInputDialog(this,
                mode == 0 ? "Enter a room code to create:" : "Enter the room code from the host:", "PONG123");
        if (code == null || code.trim().isEmpty()) return;
        String ip = JOptionPane.showInputDialog(this, "Enter the server computer IP address:", "localhost");
        if (ip != null && !ip.trim().isEmpty()) {
            dispose();
            NetworkMain.startMultiplayer(ip.trim(), code.trim().toUpperCase(), mode == 0);
        }
    }

    private void openTournament() {
        String[] levels = {"Easy", "Normal", "Hard"};
        String level = (String) JOptionPane.showInputDialog(this, "Choose tournament difficulty:",
                "Tournament", JOptionPane.QUESTION_MESSAGE, null, levels, "Normal");
        if (level != null) {
            dispose();
            new TournamentWindow(level).setVisible(true);
        }
    }

    private void openOnlineTournament() {
        String ip = JOptionPane.showInputDialog(this, "Enter the tournament server IP address:", "localhost");
        if (ip == null || ip.trim().isEmpty()) return;
        String name = JOptionPane.showInputDialog(this,
                "Choose a unique player name (up to 18 letters/numbers):",
                "Player" + (int) (Math.random() * 900 + 100));
        if (name == null || name.trim().isEmpty()) return;
        dispose();
        NetworkTournamentMain.startTournament(ip.trim(), name.trim());
    }

    private void showProfile() {
        String name = JOptionPane.showInputDialog(this, "Enter your player name:", "Player");
        if (name != null && !name.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, PlayerDataStore.profile(name), "Player Profile", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void showLocalLeaderboard() {
        JOptionPane.showMessageDialog(this, PlayerDataStore.leaderboard(), "Local Leaderboard", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showOnlineLeaderboard() {
        String ip = JOptionPane.showInputDialog(this, "Enter the tournament server IP address:", "localhost");
        if (ip == null || ip.trim().isEmpty()) return;
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                return NetworkTournamentClient.fetchLeaderboard(ip.trim());
            }
            @Override protected void done() {
                try {
                    JTextArea area = new JTextArea(get(), 18, 48);
                    area.setEditable(false);
                    area.setFont(new Font("Monospaced", Font.PLAIN, 12));
                    JOptionPane.showMessageDialog(GameModeWindow.this, new JScrollPane(area),
                            "Shared Online Leaderboard", JOptionPane.INFORMATION_MESSAGE);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(GameModeWindow.this,
                            "Could not retrieve the shared leaderboard.\n" + ex.getMessage()
                                    + "\nMake sure the tournament server is running on port 5002.",
                            "Leaderboard Connection Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }.execute();
    }

    private void showHistory() {
        JOptionPane.showMessageDialog(this, PlayerDataStore.history(), "Match History", JOptionPane.INFORMATION_MESSAGE);
    }

    private void showAchievements() {
        JOptionPane.showMessageDialog(this, PlayerDataStore.achievements(), "Achievements & Rewards", JOptionPane.INFORMATION_MESSAGE);
    }

    private void confirmExit() {
        int answer = JOptionPane.showConfirmDialog(this, "Exit Pong Arena?", "Exit Game", JOptionPane.YES_NO_OPTION);
        if (answer == JOptionPane.YES_OPTION) System.exit(0);
    }

    private JLabel label(String text, Color color, int size, int style) {
        JLabel label = new JLabel(text);
        label.setForeground(color);
        label.setFont(new Font("Segoe UI", style, size));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private String hex(Color color) {
        return String.format("%02X%02X%02X", color.getRed(), color.getGreen(), color.getBlue());
    }

    /** Compact neon-outline card used for the main game mode list and utility grid. */
    private static class NeonCardButton extends JButton {
        private final String code;
        private final String title;
        private final String subtitle;
        private final Color accent;
        private final boolean compact;

        NeonCardButton(String code, String title, String subtitle, Color accent, boolean compact) {
            this.code = code;
            this.title = title;
            this.subtitle = subtitle;
            this.accent = accent;
            this.compact = compact;
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(title + " - " + subtitle);
            if (compact) setPreferredSize(new Dimension(220, 86));
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            boolean hover = getModel().isRollover();
            g.setColor(new Color(0, 0, 0, 95));
            g.fillRoundRect(2, 5, w - 5, h - 8, 13, 13);
            g.setPaint(new GradientPaint(0, 0, hover ? new Color(23, 43, 62) : new Color(12, 21, 39),
                    w, h, new Color(8, 14, 29)));
            g.fillRoundRect(0, 0, w - 5, h - 10, 13, 13);
            g.setStroke(new BasicStroke(1f));
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), hover ? 225 : 95));
            g.drawRoundRect(0, 0, w - 6, h - 11, 13, 13);

            if (!compact) {
                g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 32));
                g.fillRoundRect(1, 1, 5, h - 13, 5, 5);
                int d = 39, ix = 14, iy = (h - 10 - d) / 2;
                g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 28));
                g.fillOval(ix, iy, d, d);
                g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 135));
                g.drawOval(ix, iy, d, d);
                g.setFont(new Font("Segoe UI", Font.BOLD, code.length() > 2 ? 9 : 12));
                FontMetrics fm = g.getFontMetrics();
                g.drawString(code, ix + (d - fm.stringWidth(code)) / 2, iy + d / 2 + 4);
                int tx = 65;
                g.setColor(Color.WHITE);
                g.setFont(new Font("Segoe UI", Font.BOLD, 11));
                g.drawString(title, tx, h / 2 - 2);
                g.setColor(new Color(158, 180, 202));
                g.setFont(new Font("Segoe UI", Font.PLAIN, 9));
                drawClipped(g, subtitle, tx, h / 2 + 14, w - tx - 36);
                g.setColor(accent);
                g.setFont(new Font("Segoe UI", Font.BOLD, 20));
                g.drawString("›", w - 25, h / 2 + 6);
            } else {
                g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 35));
                g.fillOval(w - 64, -24, 80, 80);
                g.setColor(accent);
                g.setFont(new Font("Segoe UI", Font.BOLD, 18));
                g.drawString(code, 12, 27);
                g.setColor(Color.WHITE);
                g.setFont(new Font("Segoe UI", Font.BOLD, 9));
                drawClipped(g, title, 12, 47, w - 24);
                g.setColor(new Color(151, 174, 198));
                g.setFont(new Font("Segoe UI", Font.PLAIN, 8));
                drawClipped(g, subtitle, 12, 62, w - 24);
            }
            if (hover) {
                g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 21));
                g.fillRoundRect(3, 3, w - 12, h - 17, 10, 10);
            }
            g.dispose();
        }

        private void drawClipped(Graphics2D g, String value, int x, int y, int maxWidth) {
            if (maxWidth < 10) return;
            FontMetrics fm = g.getFontMetrics();
            String text = value;
            while (text.length() > 3 && fm.stringWidth(text) > maxWidth) text = text.substring(0, text.length() - 4) + "…";
            g.drawString(text, x, y);
        }
    }
}
