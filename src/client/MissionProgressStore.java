package client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

/** Saves campaign completion locally for the current Windows user. */
public final class MissionProgressStore {
    private static final Path DIR = Paths.get(System.getProperty("user.home"), ".realtime-pong");
    private static final Path FILE = DIR.resolve("mission-progress.properties");
    private MissionProgressStore() { }

    private static Properties load() {
        Properties p = new Properties();
        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) { p.load(in); }
            catch (IOException e) { System.err.println("Could not read mission progress: " + e.getMessage()); }
        }
        return p;
    }

    private static void save(Properties p) {
        try {
            Files.createDirectories(DIR);
            try (OutputStream out = Files.newOutputStream(FILE)) {
                p.store(out, "Real-Time Pong 10-Mission Campaign Progress");
            }
        } catch (IOException e) { System.err.println("Could not save mission progress: " + e.getMessage()); }
    }

    public static synchronized boolean isCompleted(int missionId) {
        return Boolean.parseBoolean(load().getProperty("mission." + missionId, "false"));
    }

    /** Highest mission the player may currently start (completed missions remain replayable). */
    public static synchronized int highestUnlocked() {
        Properties p = load();
        int unlocked = 1;
        for (int i = 1; i < 10; i++) {
            if (Boolean.parseBoolean(p.getProperty("mission." + i, "false"))) unlocked = i + 1;
            else break;
        }
        return unlocked;
    }

    public static synchronized void markCompleted(int missionId) {
        Properties p = load();
        p.setProperty("mission." + missionId, "true");
        save(p);
    }

    public static synchronized int completedCount() {
        int count = 0;
        for (int i = 1; i <= 10; i++) if (isCompleted(i)) count++;
        return count;
    }

    public static synchronized boolean allCompleted() { return completedCount() == 10; }
}
