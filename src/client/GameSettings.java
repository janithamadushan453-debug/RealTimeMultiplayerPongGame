package client;

import java.util.prefs.Preferences;
import java.awt.Color;
import javax.sound.sampled.*;

/** Persistent local sound settings with a software-generated tone (no audio assets required). */
public final class GameSettings {
    private static final Preferences PREF = Preferences.userNodeForPackage(GameSettings.class);
    public static String theme() { return PREF.get("theme", "Neon"); }
    public static void setTheme(String theme) { PREF.put("theme", theme == null ? "Neon" : theme); }
    public static Color backgroundColor() {
        switch (theme()) {
            case "Retro": return new Color(22, 18, 12);
            case "Space": return new Color(9, 8, 35);
            case "Ocean": return new Color(3, 45, 62);
            default: return new Color(5, 15, 32);
        }
    }
    public static Color playerColor() {
        switch (theme()) {
            case "Retro": return new Color(255, 190, 70);
            case "Space": return new Color(180, 110, 255);
            case "Ocean": return new Color(50, 230, 210);
            default: return new Color(0, 245, 255);
        }
    }
    public static Color opponentColor() {
        switch (theme()) {
            case "Retro": return new Color(255, 90, 60);
            case "Space": return new Color(255, 100, 190);
            case "Ocean": return new Color(90, 170, 255);
            default: return new Color(255, 50, 170);
        }
    }
    private GameSettings() { }
    public static boolean soundEnabled() { return PREF.getBoolean("sound", true); }
    public static int volume() { return PREF.getInt("volume", 70); }
    public static void save(boolean sound, int volume) { PREF.putBoolean("sound", sound); PREF.putInt("volume", volume); }
    public static void beep() {
        if (!soundEnabled() || volume() <= 0) return;
        Thread t = new Thread(() -> {
            AudioFormat format = new AudioFormat(22050, 8, 1, true, false);
            try (SourceDataLine line = AudioSystem.getSourceDataLine(format)) {
                line.open(format, 2048); line.start();
                byte[] data = new byte[2205]; double amplitude = 90.0 * volume() / 100.0;
                for (int i = 0; i < data.length; i++) data[i] = (byte)(Math.sin(2 * Math.PI * 660 * i / 22050.0) * amplitude);
                line.write(data, 0, data.length); line.drain(); line.stop();
            } catch (Exception ex) { java.awt.Toolkit.getDefaultToolkit().beep(); }
        }, "pong-sound");
        t.setDaemon(true); t.start();
    }
}
