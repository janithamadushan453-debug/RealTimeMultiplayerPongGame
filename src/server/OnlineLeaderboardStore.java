package server;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Server-side persistent leaderboard shared by every tournament client. */
public final class OnlineLeaderboardStore {
    private static final Path DATA_DIR = Paths.get("data");
    private static final Path FILE = DATA_DIR.resolve("online-leaderboard.csv");

    private static final class Stats {
        int matches;
        int wins;
        int losses;
        int tournaments;
    }

    private OnlineLeaderboardStore() { }

    public static synchronized void recordMatch(String playerA, String playerB, String winner) {
        Map<String, Stats> data = read();
        Stats a = data.computeIfAbsent(clean(playerA), key -> new Stats());
        Stats b = data.computeIfAbsent(clean(playerB), key -> new Stats());
        a.matches++;
        b.matches++;
        if (clean(playerA).equalsIgnoreCase(winner)) {
            a.wins++;
            b.losses++;
        } else {
            b.wins++;
            a.losses++;
        }
        write(data);
    }

    public static synchronized void recordTournamentChampion(String champion) {
        Map<String, Stats> data = read();
        Stats s = data.computeIfAbsent(clean(champion), key -> new Stats());
        s.tournaments++;
        write(data);
    }

    public static synchronized String leaderboardText() {
        Map<String, Stats> data = read();
        List<Map.Entry<String, Stats>> rows = new ArrayList<>(data.entrySet());
        rows.sort(Comparator
                .<Map.Entry<String, Stats>>comparingInt(e -> e.getValue().tournaments).reversed()
                .thenComparing(Comparator.comparingInt((Map.Entry<String, Stats> e) -> e.getValue().wins).reversed())
                .thenComparingInt(e -> e.getValue().losses));

        StringBuilder out = new StringBuilder("SHARED ONLINE PONG LEADERBOARD\n");
        out.append("Rank | Player | Tournament titles | Wins | Losses | Matches\n");
        out.append("---------------------------------------------------------\n");
        int rank = 1;
        for (Map.Entry<String, Stats> row : rows) {
            Stats s = row.getValue();
            out.append(rank++).append(" | ").append(row.getKey()).append(" | ")
                    .append(s.tournaments).append(" | ").append(s.wins).append(" | ")
                    .append(s.losses).append(" | ").append(s.matches).append('\n');
            if (rank > 21) break;
        }
        if (rows.isEmpty()) out.append("No online tournament results yet.\n");
        out.append("\nStored on the tournament server: ").append(FILE.toAbsolutePath());
        return out.toString();
    }

    private static Map<String, Stats> read() {
        Map<String, Stats> data = new LinkedHashMap<>();
        if (!Files.exists(FILE)) return data;
        try {
            for (String line : Files.readAllLines(FILE, StandardCharsets.UTF_8)) {
                String[] p = line.split(",", -1);
                if (p.length != 5 || "name".equalsIgnoreCase(p[0])) continue;
                Stats s = new Stats();
                s.matches = Integer.parseInt(p[1]);
                s.wins = Integer.parseInt(p[2]);
                s.losses = Integer.parseInt(p[3]);
                s.tournaments = Integer.parseInt(p[4]);
                data.put(p[0], s);
            }
        } catch (Exception e) {
            System.err.println("Could not read shared leaderboard: " + e.getMessage());
        }
        return data;
    }

    private static void write(Map<String, Stats> data) {
        try {
            Files.createDirectories(DATA_DIR);
            List<String> lines = new ArrayList<>();
            lines.add("name,matches,wins,losses,tournaments");
            for (Map.Entry<String, Stats> e : data.entrySet()) {
                Stats s = e.getValue();
                lines.add(clean(e.getKey()) + "," + s.matches + "," + s.wins + "," + s.losses + "," + s.tournaments);
            }
            Files.write(FILE, lines, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING, StandardOpenOption.WRITE);
        } catch (IOException e) {
            System.err.println("Could not save shared leaderboard: " + e.getMessage());
        }
    }

    private static String clean(String value) {
        if (value == null) return "Player";
        String cleaned = value.trim().replaceAll("[,|\\r\\n]", "_");
        if (cleaned.length() > 18) cleaned = cleaned.substring(0, 18);
        return cleaned.isEmpty() ? "Player" : cleaned;
    }
}
