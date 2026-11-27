package client;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.Random;

/** Shared drawing helpers for the arcade-style menu, campaign cards and mission arenas. */
public final class ArcadeUI {
    private static final Color NAVY = new Color(8, 13, 29);
    private ArcadeUI() { }

    public static Color missionAccent(int id) {
        switch (id) {
            case 1: return new Color(65, 226, 170);
            case 2: return new Color(255, 177, 75);
            case 3: return new Color(65, 190, 255);
            case 4: return new Color(85, 235, 205);
            case 5: return new Color(198, 115, 255);
            case 6: return new Color(255, 111, 95);
            case 7: return new Color(255, 83, 89);
            case 8: return new Color(206, 91, 255);
            case 9: return new Color(65, 205, 235);
            default: return new Color(255, 207, 90);
        }
    }

    public static class BackdropPanel extends JPanel {
        private final int variant;
        public BackdropPanel(LayoutManager layout, int variant) {
            super(layout);
            this.variant = variant;
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics graphics) {
            super.paintComponent(graphics);
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g.setPaint(new GradientPaint(0, 0, new Color(12, 19, 39), w, h, new Color(5, 9, 22)));
            g.fillRect(0, 0, w, h);
            g.setColor(new Color(20, 45, 76, 80));
            for (int x = 0; x < w; x += 38) g.drawLine(x, 0, x, h);
            for (int y = 0; y < h; y += 38) g.drawLine(0, y, w, y);
            Color glow = variant == 1 ? new Color(0, 220, 190) : new Color(54, 115, 255);
            g.setColor(new Color(glow.getRed(), glow.getGreen(), glow.getBlue(), 28));
            g.fillOval(w - 370, -210, 560, 560);
            g.setColor(new Color(165, 75, 255, 18));
            g.fillOval(-210, h - 320, 520, 520);
            Random random = new Random(29 + variant);
            for (int i = 0; i < 65; i++) {
                int x = random.nextInt(Math.max(1, w));
                int y = random.nextInt(Math.max(1, h));
                int a = 35 + random.nextInt(85);
                g.setColor(new Color(150, 205, 255, a));
                g.fillOval(x, y, 2 + random.nextInt(2), 2 + random.nextInt(2));
            }
            g.dispose();
        }
    }

    /** Large clickable arcade tile used by the main menu. */
    public static class MenuButton extends JButton {
        private final String title;
        private final String subtitle;
        private final String number;
        private final Color accent;

        public MenuButton(String number, String title, String subtitle, Color accent) {
            this.number = number;
            this.title = title;
            this.subtitle = subtitle;
            this.accent = accent;
            setFont(new Font("Segoe UI", Font.BOLD, 15));
            setForeground(Color.WHITE);
            setPreferredSize(new Dimension(420, 70));
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setToolTipText(title + " — " + subtitle);
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            boolean hover = getModel().isRollover() && isEnabled();
            Color dark = isEnabled() ? new Color(21, 31, 54) : new Color(28, 31, 42);
            g.setColor(new Color(0, 0, 0, hover ? 105 : 65));
            g.fillRoundRect(2, 5, w - 4, h - 5, 18, 18);
            g.setPaint(new GradientPaint(0, 0, hover ? new Color(37, 53, 82) : dark,
                    w, h, new Color(13, 21, 39)));
            g.fillRoundRect(0, 0, w - 4, h - 7, 18, 18);
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), hover ? 255 : 180));
            g.fillRoundRect(0, 0, 7, h - 7, 8, 8);
            g.setStroke(new BasicStroke(1.2f));
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), hover ? 210 : 85));
            g.drawRoundRect(0, 0, w - 5, h - 8, 18, 18);
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 40));
            g.fillOval(18, h / 2 - 18, 36, 36);
            g.setColor(accent);
            g.setFont(new Font("Segoe UI", Font.BOLD, 12));
            FontMetrics fm = g.getFontMetrics();
            g.drawString(number, 36 - fm.stringWidth(number) / 2, h / 2 + 4);
            g.setColor(isEnabled() ? Color.WHITE : new Color(155, 160, 175));
            g.setFont(new Font("Segoe UI", Font.BOLD, 14));
            g.drawString(title, 68, h / 2 - 1);
            g.setColor(new Color(180, 194, 217));
            g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g.drawString(subtitle, 68, h / 2 + 18);
            g.setColor(accent);
            g.setFont(new Font("Segoe UI", Font.BOLD, 23));
            g.drawString("›", w - 31, h / 2 + 7);
            if (hover) {
                g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 45));
                g.fillRoundRect(8, 5, w - 20, h - 18, 14, 14);
            }
            g.dispose();
        }
    }

    /** Each campaign level gets its own palette, pattern and completion treatment. */
    public static class MissionTile extends JButton {
        private final MissionDefinition mission;
        private final boolean completed;
        private final boolean unlocked;

        public MissionTile(MissionDefinition mission, boolean completed, boolean unlocked) {
            this.mission = mission;
            this.completed = completed;
            this.unlocked = unlocked;
            setPreferredSize(new Dimension(430, 108));
            setBorderPainted(false);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setEnabled(unlocked);
            setCursor(Cursor.getPredefinedCursor(unlocked ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
            setToolTipText(unlocked ? mission.description : "Complete the previous mission to unlock this level.");
        }

        @Override protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            Color accent = missionAccent(mission.id);
            boolean activeHover = getModel().isRollover() && unlocked;
            Color base = unlocked ? new Color(17, 27, 48) : new Color(25, 29, 41);
            g.setColor(new Color(0, 0, 0, 85));
            g.fillRoundRect(2, 5, w - 4, h - 7, 19, 19);
            g.setPaint(new GradientPaint(0, 0, activeHover ? new Color(39, 48, 72) : base,
                    w, h, new Color(9, 15, 29)));
            g.fillRoundRect(0, 0, w - 5, h - 10, 18, 18);
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), unlocked ? 55 : 18));
            for (int x = w - 150; x < w + 70; x += 22) g.drawLine(x, 0, x - 75, h);
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), unlocked ? 175 : 65));
            g.fillRoundRect(0, 0, 6, h - 10, 8, 8);
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 110));
            g.drawRoundRect(0, 0, w - 6, h - 11, 18, 18);
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), unlocked ? 45 : 15));
            g.fillOval(17, 17, 66, 66);
            g.setFont(new Font("Segoe UI", Font.BOLD, 24));
            g.setColor(unlocked ? accent : new Color(105, 112, 129));
            String num = String.format("%02d", mission.id);
            g.drawString(num, 33, 58);
            g.setColor(unlocked ? Color.WHITE : new Color(155, 160, 172));
            g.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g.drawString(mission.title, 100, 31);
            g.setFont(new Font("Segoe UI", Font.PLAIN, 11));
            g.setColor(new Color(190, 201, 220));
            drawClipped(g, mission.description, 100, 52, w - 145);
            g.setFont(new Font("Segoe UI", Font.BOLD, 10));
            g.setColor(accent);
            g.drawString("LEVEL " + mission.id + "  •  " + mission.difficulty.toUpperCase(), 100, 76);
            String state = completed ? "✓ COMPLETED" : unlocked ? "PLAY LEVEL" : "LOCKED";
            g.setFont(new Font("Segoe UI", Font.BOLD, 10));
            FontMetrics fm = g.getFontMetrics();
            int boxW = Math.max(88, fm.stringWidth(state) + 19);
            int bx = w - boxW - 17;
            g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), unlocked ? 45 : 20));
            g.fillRoundRect(bx, h - 37, boxW, 22, 12, 12);
            g.setColor(completed ? new Color(107, 245, 176) : unlocked ? accent : new Color(130, 137, 152));
            g.drawString(state, bx + 9, h - 22);
            if (activeHover) {
                g.setColor(new Color(accent.getRed(), accent.getGreen(), accent.getBlue(), 23));
                g.fillRoundRect(8, 6, w - 22, h - 22, 14, 14);
            }
            g.dispose();
        }

        private void drawClipped(Graphics2D g, String text, int x, int y, int maxWidth) {
            FontMetrics fm = g.getFontMetrics();
            String value = text;
            while (value.length() > 4 && fm.stringWidth(value) > maxWidth) value = value.substring(0, value.length() - 4) + "…";
            g.drawString(value, x, y);
        }
    }

    public static void paintMissionBackground(Graphics2D g, int width, int height, int missionId, int frame) {
        Color accent = missionAccent(missionId);
        Color deep = missionDeep(missionId);
        g.setPaint(new GradientPaint(0, 0, deep, width, height, blend(deep, Color.BLACK, .48f)));
        g.fillRect(0, 0, width, height);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setStroke(new BasicStroke(1f));
        switch (missionId) {
            case 1: // Training grid
                g.setColor(alpha(accent, 35));
                for (int x = 0; x < width; x += 36) g.drawLine(x, 0, x, height);
                for (int y = 0; y < height; y += 36) g.drawLine(0, y, width, y);
                g.setColor(alpha(accent, 24));
                for (int r = 70; r < 360; r += 38) g.drawOval(width / 2 - r, height / 2 - r, r * 2, r * 2);
                break;
            case 2: // Retro arcade checker pattern
                for (int y = 0; y < height; y += 34) for (int x = 0; x < width; x += 34) {
                    if (((x / 34) + (y / 34)) % 2 == 0) {
                        g.setColor(alpha(new Color(255, 177, 75), 17)); g.fillRect(x, y, 34, 34);
                    }
                }
                g.setColor(alpha(accent, 85));
                for (int y = 12; y < height; y += 55) g.drawLine(0, y, width, y);
                break;
            case 3: // Speed tunnel
                g.setStroke(new BasicStroke(2f));
                for (int i = 0; i < 28; i++) {
                    int y = (i * 31 + frame * (2 + i % 3)) % (height + 70) - 35;
                    int x = (i * 71) % width;
                    g.setColor(alpha(accent, 25 + (i % 4) * 12));
                    g.drawLine(x, y, x - 95, y + 26);
                }
                for (int r = 80; r < 600; r += 70) {
                    g.setColor(alpha(accent, 24));
                    g.drawRoundRect(width / 2 - r / 2, height / 2 - r / 3, r, r * 2 / 3, 20, 20);
                }
                break;
            case 4: // Defense shield
                g.setStroke(new BasicStroke(3f));
                for (int r = 55; r < 420; r += 48) {
                    g.setColor(alpha(accent, Math.max(12, 68 - r / 10)));
                    g.drawOval(width / 2 - r, height / 2 - r / 2, r * 2, r);
                }
                g.setColor(alpha(accent, 25));
                for (int x = 0; x < width; x += 72) g.drawLine(x, 0, x, height);
                break;
            case 5: // Power-up crystal field
                for (int i = 0; i < 22; i++) {
                    int x = (i * 79 + (frame / 2)) % width;
                    int y = (i * 53 + 25) % height;
                    int size = 7 + (i % 4) * 4;
                    Polygon diamond = new Polygon(new int[]{x, x + size, x, x - size}, new int[]{y - size, y, y + size, y}, 4);
                    g.setColor(alpha(accent, 45 + (i % 3) * 20)); g.fillPolygon(diamond);
                }
                g.setColor(alpha(new Color(255, 255, 255), 30));
                for (int r = 70; r < 360; r += 60) g.drawOval(width / 2 - r, height / 2 - r / 2, r * 2, r);
                break;
            case 6: // Time trial clock face
                int cx = width - 115, cy = 105;
                g.setStroke(new BasicStroke(3f));
                for (int r = 38; r <= 90; r += 26) { g.setColor(alpha(accent, 45)); g.drawOval(cx - r, cy - r, r * 2, r * 2); }
                g.setStroke(new BasicStroke(2f));
                for (int i = 0; i < 12; i++) {
                    double a = i * Math.PI / 6;
                    int x1 = cx + (int)(Math.cos(a) * 69), y1 = cy + (int)(Math.sin(a) * 69);
                    int x2 = cx + (int)(Math.cos(a) * 82), y2 = cy + (int)(Math.sin(a) * 82);
                    g.setColor(alpha(accent, 100)); g.drawLine(x1, y1, x2, y2);
                }
                g.setColor(alpha(accent, 55)); g.drawLine(cx, cy, cx + 40, cy - 34);
                break;
            case 7: // Hard rival angular arena
                Polygon[] shards = {
                    new Polygon(new int[]{0, 220, 125, 0}, new int[]{0, 0, 100, 185}, 4),
                    new Polygon(new int[]{width, width - 190, width - 115, width}, new int[]{0, 0, 155, 210}, 4),
                    new Polygon(new int[]{0, 180, 95, 0}, new int[]{height, height, height - 100, height - 25}, 4),
                    new Polygon(new int[]{width, width - 210, width - 90, width}, new int[]{height, height, height - 130, height - 30}, 4)
                };
                for (int i = 0; i < shards.length; i++) { g.setColor(alpha(accent, 19 + i * 5)); g.fillPolygon(shards[i]); }
                g.setColor(alpha(accent, 42)); g.setStroke(new BasicStroke(2f));
                for (int i = 0; i < 10; i++) g.drawLine(i * 100, 0, (i * 100 + 160) % width, height);
                break;
            case 8: // Comeback vortex
                for (int r = 30; r < 420; r += 26) {
                    g.setColor(alpha(accent, Math.max(10, 82 - r / 6)));
                    g.setStroke(new BasicStroke(r % 3 == 0 ? 2.5f : 1.2f));
                    g.drawArc(width / 2 - r, height / 2 - r / 2, r * 2, r, (frame + r) % 180, 245);
                }
                break;
            case 9: // Ocean bubbles and waves
                for (int i = 0; i < 30; i++) {
                    int x = (i * 67 + frame / 3) % width;
                    int y = (height - (i * 43 + frame / 2) % (height + 60));
                    int r = 5 + (i % 5) * 4;
                    g.setColor(alpha(accent, 32 + (i % 3) * 15)); g.drawOval(x, y, r, r);
                }
                g.setStroke(new BasicStroke(2f));
                for (int row = 0; row < 5; row++) {
                    Path2D wave = new Path2D.Double();
                    int baseY = height - 35 - row * 40;
                    wave.moveTo(0, baseY);
                    for (int x = 0; x <= width; x += 12) wave.lineTo(x, baseY + Math.sin((x + frame + row * 25) * .018) * 13);
                    g.setColor(alpha(accent, 28 + row * 5)); g.draw(wave);
                }
                break;
            default: // Champion starburst and crown silhouette
                for (int i = 0; i < 42; i++) {
                    double a = i * Math.PI / 21.0;
                    int x1 = width / 2 + (int)(Math.cos(a) * 25), y1 = height / 2 + (int)(Math.sin(a) * 25);
                    int x2 = width / 2 + (int)(Math.cos(a) * (width * .78)), y2 = height / 2 + (int)(Math.sin(a) * (height * .9));
                    g.setColor(alpha(accent, 17 + i % 4 * 5)); g.drawLine(x1, y1, x2, y2);
                }
                Polygon crown = new Polygon(new int[]{width/2-95,width/2-78,width/2-35,width/2,width/2+35,width/2+78,width/2+95},
                        new int[]{100,45,82,28,82,45,100}, 7);
                g.setColor(alpha(accent, 48)); g.fillPolygon(crown);
                g.setColor(alpha(Color.WHITE, 30));
                for (int i = 0; i < 60; i++) {
                    int x = (i * 47) % width, y = (i * 29) % height;
                    g.fillOval(x, y, 2, 2);
                }
                break;
        }
        // A subtle edge vignette keeps score and ball readable over the custom art.
        g.setPaint(new RadialGradientPaint(new Point(width / 2, height / 2), Math.max(width, height) * .72f,
                new float[]{0f, 1f}, new Color[]{new Color(0,0,0,0), new Color(0,0,0,120)}));
        g.fillRect(0, 0, width, height);
    }

    private static Color missionDeep(int id) {
        switch (id) {
            case 1: return new Color(5, 46, 43);
            case 2: return new Color(62, 31, 15);
            case 3: return new Color(5, 28, 62);
            case 4: return new Color(4, 50, 49);
            case 5: return new Color(37, 14, 65);
            case 6: return new Color(67, 26, 26);
            case 7: return new Color(62, 13, 22);
            case 8: return new Color(43, 13, 65);
            case 9: return new Color(3, 42, 66);
            default: return new Color(57, 42, 8);
        }
    }

    private static Color blend(Color a, Color b, float amount) {
        return new Color((int)(a.getRed() * (1-amount) + b.getRed() * amount),
                (int)(a.getGreen() * (1-amount) + b.getGreen() * amount),
                (int)(a.getBlue() * (1-amount) + b.getBlue() * amount));
    }
    private static Color alpha(Color c, int a) { return new Color(c.getRed(), c.getGreen(), c.getBlue(), Math.max(0, Math.min(255, a))); }
}
