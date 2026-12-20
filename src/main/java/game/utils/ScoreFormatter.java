package game.utils;

import game.model.ScoreSheet;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.nio.file.Path;
import game.model.Player;
import game.model.GameStatus;

public class ScoreFormatter {

    private static final int NUM_ROUNDS = GameConfig.getGameRounds();
    // Write runtime score sheets to the build output area to avoid locking source
    // files.
    private static final Path SCORE_SHEET_PATH = Path.of("target", "scoresheet.txt");

    // -------------------------------------------------------------
    // PUBLIC ENTRYPOINT: Format data from model and write to file
    // -------------------------------------------------------------
    public String generateScoreSheet(GameStatus status) {
        ScoreSheet scoreSheet = status.getScoreSheet();
        int currentRound = status.getRoundNumber();
        List<Player> players = status.getPlayers();
        String text = buildScoreSheetString(scoreSheet, currentRound, players);
        saveToResources(text);
        return text;
    }

    // -------------------------------------------------------------
    // INTERNAL: Construct the pixel-aligned plain text layout
    // -------------------------------------------------------------
    private String buildScoreSheetString(ScoreSheet scoreSheet, int currentRound, List<Player> players) {
        int playersNum = GameConfig.getGamePlayers();
        StringBuilder sb = new StringBuilder();

        sb.append(
                "=========================================================================================================\n");
        sb.append("                                         CLANS OF THE ECLIPSE\n");
        sb.append("                                             SCORE SHEET\n");
        sb.append(
                "=========================================================================================================\n\n");

        // --- PLAYER NAMES ---
        for (int p = 0; p < playersNum; p++) {
            String name = (players != null && p < players.size() && players.get(p) != null)
                    ? players.get(p).getName()
                    : ("Player " + (p + 1));
            sb.append("Team / Player ").append(p + 1).append(": ").append(name).append("\n");
        }

        sb.append(
                "\n---------------------------------------------------------------------------------------------------------\n");

        // Header row
        sb.append("| Round ");
        for (int p = 0; p < playersNum; p++) {
            sb.append(String.format("| P%d Prophecy | P%d Wins | P%d Correct | P%d Base | P%d Bonus | P%d Total ",
                    p + 1, p + 1, p + 1, p + 1, p + 1, p + 1));
        }
        sb.append("|\n");
        sb.append(
                "---------------------------------------------------------------------------------------------------------\n");

        // Data rows - ONE ROW PER ROUND
        for (int round = 1; round <= GameConfig.getGameRounds(); round++) {
            sb.append(String.format("|  %2d   ", round));

            for (int p = 0; p < playersNum; p++) {
                if (round <= currentRound) {
                    int prophecyVal = scoreSheet.getProphecy(round, p);
                    int winsVal = scoreSheet.getWins(round, p);
                    boolean correctVal = scoreSheet.isCorrect(round, p);
                    int baseVal = scoreSheet.getBaseScore(round, p);
                    int bonusVal = scoreSheet.getBonusScore(round, p);
                    int total = baseVal + bonusVal;

                    sb.append(String.format("| %11d | %7d | %10s | %7d | %8d | %8d ",
                            prophecyVal,
                            winsVal,
                            correctVal ? "Yes" : "No",
                            baseVal,
                            bonusVal,
                            total));
                } else {
                    sb.append("|             |         |            |         |          |           ");
                }
            }

            sb.append("|\n"); // ← IMPORTANT: End row here!
        }

        sb.append(
                "---------------------------------------------------------------------------------------------------------\n\n");

        // --- FINAL SCORES ---
        for (int p = 0; p < playersNum; p++) {
            String name = (players != null && p < players.size() && players.get(p) != null)
                    ? players.get(p).getName()
                    : ("Player " + (p + 1));
            sb.append(name).append(" Final Score: ").append(scoreSheet.getFinalScore(p)).append("\n");
        }

        sb.append("\nWinner / Oracle of the Eclipse: ").append(scoreSheet.getWinner()).append("\n\n");

        return sb.toString();
    }

    private void saveToResources(String text) {
        try {
            Path path = getScoreSheetPath();

            Files.createDirectories(path.getParent());

            Files.writeString(
                    path,
                    text,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.TRUNCATE_EXISTING);

        } catch (IOException e) {
            // Log a warning and continue — do not fail simulations when the resource is
            // locked.
            System.err.println("Warning: could not write score sheet to resources: " + e.getMessage());
        }
    }

    private Path getScoreSheetPath() {
        try {
            Path classPath = Path.of(ScoreFormatter.class.getProtectionDomain()
                    .getCodeSource()
                    .getLocation()
                    .toURI());
            Path projectRoot = classPath.getParent().getParent();
            return projectRoot.resolve(SCORE_SHEET_PATH);
        } catch (Exception e) {
            throw new RuntimeException("Failed to find score sheet path: " + e.getMessage(), e);
        }
    }

}
