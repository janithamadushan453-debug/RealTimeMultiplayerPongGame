package client;

import java.io.*;
import java.nio.file.*;
import java.util.*;

/** Local player profile and leaderboard storage (one record per player name). */
public final class PlayerDataStore {
    private static final Path DIR = Paths.get(System.getProperty("user.home"), ".realtime-pong");
    private static final Path FILE = DIR.resolve("players.csv");
    private static final Path HISTORY = DIR.resolve("match-history.csv");
    private PlayerDataStore() { }
    public static synchronized void record(String name, boolean won) {
        try {
            Files.createDirectories(DIR);
            Map<String, int[]> data = read();
            int[] s = data.computeIfAbsent(clean(name), k -> new int[3]);
            s[0]++; if (won) s[1]++; else s[2]++;
            try (BufferedWriter w = Files.newBufferedWriter(FILE)) {
                for (Map.Entry<String,int[]> e : data.entrySet())
                    w.write(e.getKey().replace(",", "_") + "," + e.getValue()[0] + "," + e.getValue()[1] + "," + e.getValue()[2] + "\n");
            }
            Files.write(HISTORY, java.util.Collections.singletonList(java.time.LocalDateTime.now().toString().replace(',', '-') + "," + clean(name) + "," + (won ? "WIN" : "LOSS")),
                    java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
            if (s[0] == 1) award(name, "FIRST MATCH", "Play your first match");
            if (s[1] >= 1) award(name, "FIRST WIN", "Win your first match");
            if (s[1] >= 5) award(name, "WINNER x5", "Win five matches");
            if (s[1] >= 10) award(name, "PONG MASTER", "Win ten matches");
        } catch (IOException e) { System.err.println("Could not save player statistics: " + e.getMessage()); }
    }
    public static synchronized String profile(String name) {
        int[] s = read().getOrDefault(clean(name), new int[3]);
        return "Player: " + clean(name) + "\nMatches: " + s[0] + "\nWins: " + s[1] + "\nLosses: " + s[2];
    }
    public static synchronized String leaderboard() {
        Map<String,int[]> d = read();
        List<Map.Entry<String,int[]>> rows = new ArrayList<>(d.entrySet());
        rows.sort((a,b) -> Integer.compare(b.getValue()[1], a.getValue()[1]));
        StringBuilder out = new StringBuilder("PLAYER LEADERBOARD\n\n");
        int rank=1; for (Map.Entry<String,int[]> e : rows) {
            out.append(rank++).append(". ").append(e.getKey()).append("  | Wins: ").append(e.getValue()[1]).append("  | Matches: ").append(e.getValue()[0]).append('\n');
            if (rank>11) break;
        }
        if (rows.isEmpty()) out.append("No completed matches yet.");
        return out.toString();
    }
    public static synchronized String history() {
        if (!Files.exists(HISTORY)) return "MATCH HISTORY\n\nNo completed matches yet.";
        StringBuilder out = new StringBuilder("MATCH HISTORY (latest 20)\n\n");
        try {
            java.util.List<String> lines = Files.readAllLines(HISTORY);
            for (int i = lines.size() - 1, shown = 0; i >= 0 && shown < 20; i--, shown++) {
                String[] p = lines.get(i).split(",", 3);
                if (p.length == 3) out.append(p[0]).append(" | ").append(p[1]).append(" | ").append(p[2]).append('\n');
            }
        } catch (IOException e) { return "Could not read match history: " + e.getMessage(); }
        return out.toString();
    }
    public static synchronized String achievements() {
        Path file = DIR.resolve("achievements.txt");
        if (!Files.exists(file)) return "ACHIEVEMENTS\n\nNo achievements unlocked yet.\n\nPlay matches to unlock awards.";
        try { return "ACHIEVEMENTS\n\n" + Files.readString(file); }
        catch (IOException e) { return "Could not read achievements: " + e.getMessage(); }
    }
    public static synchronized void award(String name, String title, String description) {
        try {
            Files.createDirectories(DIR);
            Path file = DIR.resolve("achievements.txt");
            String line = clean(name) + " - " + title + ": " + description;
            java.util.List<String> lines = Files.exists(file) ? Files.readAllLines(file) : new ArrayList<>();
            if (!lines.contains(line)) Files.write(file, java.util.Collections.singletonList(line), java.nio.file.StandardOpenOption.CREATE, java.nio.file.StandardOpenOption.APPEND);
        } catch (IOException e) { System.err.println("Could not save achievement: " + e.getMessage()); }
    }
    private static Map<String,int[]> read() {
        Map<String,int[]> d = new LinkedHashMap<>();
        if (!Files.exists(FILE)) return d;
        try (BufferedReader r = Files.newBufferedReader(FILE)) {
            String line; while ((line=r.readLine())!=null) { String[] p=line.split(","); if(p.length==4) d.put(p[0],new int[]{Integer.parseInt(p[1]),Integer.parseInt(p[2]),Integer.parseInt(p[3])}); }
        } catch(Exception e) { System.err.println("Could not read player statistics: "+e.getMessage()); }
        return d;
    }
    private static String clean(String n) { String s=n==null?"Player":n.trim().replaceAll("[\\r\\n,|]", "_"); return s.isEmpty()?"Player":s; }
}
