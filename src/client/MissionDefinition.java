package client;

/** Immutable rules and objective for one campaign mission. */
public final class MissionDefinition {
    public final int id;
    public final String title;
    public final String description;
    public final String difficulty;
    public final int winScore;
    public final int maxOpponentScore;
    public final int requiredPowerUps;
    public final int timeLimitSeconds;
    public final boolean requireComeback;
    public final double ballSpeed;

    public MissionDefinition(int id, String title, String description, String difficulty,
                             int winScore, int maxOpponentScore, int requiredPowerUps,
                             int timeLimitSeconds, boolean requireComeback, double ballSpeed) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.difficulty = difficulty;
        this.winScore = winScore;
        this.maxOpponentScore = maxOpponentScore;
        this.requiredPowerUps = requiredPowerUps;
        this.timeLimitSeconds = timeLimitSeconds;
        this.requireComeback = requireComeback;
        this.ballSpeed = ballSpeed;
    }

    public boolean isCompleted(int playerScore, int opponentScore, int powerUpsCollected,
                               long elapsedSeconds, boolean opponentScoredFirst) {
        if (playerScore < winScore || playerScore <= opponentScore) return false;
        if (maxOpponentScore >= 0 && opponentScore > maxOpponentScore) return false;
        if (powerUpsCollected < requiredPowerUps) return false;
        if (timeLimitSeconds > 0 && elapsedSeconds > timeLimitSeconds) return false;
        return !requireComeback || opponentScoredFirst;
    }

    public static MissionDefinition[] all() {
        return new MissionDefinition[] {
            new MissionDefinition(1, "First Rally", "Learn the controls and score 3 points against an easy computer.", "Easy", 3, -1, 0, 0, false, 4.0),
            new MissionDefinition(2, "First Victory", "Win a normal 5-point match. Keep the ball in play.", "Easy", 5, -1, 0, 0, false, 4.2),
            new MissionDefinition(3, "Speed Trial", "Handle a faster ball and reach 5 points.", "Normal", 5, -1, 0, 0, false, 5.5),
            new MissionDefinition(4, "Perfect Defense", "Win 5-2 or better. Do not allow the computer more than 2 points.", "Normal", 5, 2, 0, 0, false, 4.5),
            new MissionDefinition(5, "Power-Up Hunter", "Collect at least 2 paddle power-ups and win the match.", "Easy", 5, -1, 2, 0, false, 4.2),
            new MissionDefinition(6, "Against the Clock", "Score 5 points before the 90-second time limit.", "Normal", 5, -1, 0, 90, false, 4.8),
            new MissionDefinition(7, "Hard Rival", "Defeat the hard computer opponent in a 5-point match.", "Hard", 5, -1, 0, 0, false, 4.8),
            new MissionDefinition(8, "The Comeback", "After the computer scores first, make a comeback and win.", "Hard", 5, -1, 0, 0, true, 4.8),
            new MissionDefinition(9, "Endurance Match", "Reach 7 points against a hard opponent while allowing no more than 4 points.", "Hard", 7, 4, 0, 0, false, 5.2),
            new MissionDefinition(10, "Pong Legend", "Beat the hard opponent, score 7 points, and collect 2 power-ups within 150 seconds.", "Hard", 7, 3, 2, 150, false, 5.4)
        };
    }
}
