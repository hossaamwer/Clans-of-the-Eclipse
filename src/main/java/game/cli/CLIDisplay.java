package game.cli;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import game.enums.RoundPhase;
import game.model.BattleRecord;
import game.model.GameStatus;
import game.model.Player;
import game.units.Shapeshifter;
import game.units.Unit;
import game.utils.ScoreFormatter;

// All System.out rendering — pure output without any logic.
public class CLIDisplay {

    private static ScoreFormatter scoreFormatter = new ScoreFormatter();

    // Prints the game title banner once at startup.
    public static void showWelcomeBanner() {
        System.out.println(CLIColor.HEADER + "============================================" + CLIColor.RESET);
        System.out.println(CLIColor.HEADER + "   " + CLIColor.HIGHLIGHT + "WELCOME TO CLANS OF THE ECLIPSE TITANS"
                + CLIColor.RESET);
        System.out.println(CLIColor.HEADER + "============================================" + CLIColor.RESET);
        System.out.println(
                CLIColor.INFO + "Gather your courage, summon your clan, and prepare for battle!" + CLIColor.RESET);
        System.out.println(CLIColor.DIM + "Press [?] at any time for help.\n" + CLIColor.RESET);

    }

    // Prints the header.
    public static void showHeader(int roundNumber, int battleNumber) {
        System.out.println(CLIColor.BAR + "====================================" + CLIColor.RESET);
        System.out.println(
                CLIColor.HEADER + "         ROUND " + roundNumber + ", BATTLE " + battleNumber + CLIColor.RESET);
        System.out.println(CLIColor.BAR + "====================================" + CLIColor.RESET);
    }

    // Prints the header for the current round.
    public static void showRoundHeader(int roundNumber) {
        System.out.println(CLIColor.BAR + "====================================" + CLIColor.RESET);
        System.out.println(CLIColor.SUBTITLE + "              ROUND " + roundNumber + CLIColor.RESET);
        System.out.println(CLIColor.BAR + "====================================" + CLIColor.RESET);
    }

    // Prints the sub-header for the current battle.
    public static void showBattleHeader(int battleNumber) {
        System.out.println(CLIColor.BAR + "====================================" + CLIColor.RESET);
        System.out.println(CLIColor.PROMPT + "   BATTLE " + battleNumber + CLIColor.RESET);
        System.out.println(CLIColor.BAR + "====================================" + CLIColor.RESET);
    }

    // Prints a horizontal divider line.
    public static void showDivider() {
        System.out.println(CLIColor.BAR + "====================================" + CLIColor.RESET);
    }

    // Clears the terminal so earlier outputs are hidden.
    public static void clearScreen() {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }

    // hide the terminal output for the current player
    public static void HideScreen() {
        System.out.print("\033[H\033[2J\033[3J");
        System.out.flush();
    }

    // Prints the player's hand as a numbered list in their assigned colour.
    public static void showHand(List<Unit> units, Player player) {
        String playerColor = CLIColor.forPlayer(player.getIdx());
        System.out.println(CLIColor.WARN + "Your hand:" + CLIColor.RESET);
        for (int i = 0; i < units.size(); i++) {
            System.out.println(playerColor + (i + 1) + ". " + units.get(i).toString() + CLIColor.RESET);
        }
    }

    // Prints an attention box telling the new player it's their turn.
    public static void lookAway(Player player) {
        System.out.println(
                CLIColor.WARN + "\nIt's " + player.getName() + "\'s turn. Everyone else look away.\n" + CLIColor.RESET);
        System.out.println(CLIColor.forPlayer(player.getIdx()) + player.getName() + ", press ENTER to see your hand." + CLIColor.RESET);
    }

    // wait for enter before next round
    public static void nextRound() {
        System.out.println(CLIColor.INFO + "Press ENTER to start your next round." + CLIColor.RESET);
    }

    // wait for enter before next battle
    public static void nextBattle() {
        System.out.println(CLIColor.INFO + "Press ENTER to start your next battle." + CLIColor.RESET);
    }

    // wait for enter before showing round summary
    public static void beforeRoundEnd() {
        System.out.println(CLIColor.INFO
                + "This was your last battle of the round. Press Enter to see the round summary." + CLIColor.RESET);
    }

    // wait for enter before showing sheet at the end
    public static void beforeSheet() {
        System.out.println(
                CLIColor.INFO + "This was your last round. Press Enter to see the score sheet." + CLIColor.RESET);
    }

    // wait for enter before showing summary
    public static void beforeGameEnd() {
        System.out.println(
                CLIColor.INFO + "This was your last round. Press Enter to see the final ranking." + CLIColor.RESET);
    }

    // Prints the full in-game help screen for rules and hot-keys.
    public static void showHelp() {
        System.out.println(CLIColor.INFO + "Whenever you need help, type [?] to open the menu." + CLIColor.RESET);
        System.out.println(CLIColor.DIM + "Available commands: [?] Menu, [ENTER] Continue, [Q] Quit" + CLIColor.RESET);
    }

    // Prints the one-line hot-key strip appended to every prompt.
    public static void showHotKeyBar() {
        System.out.println(CLIColor.PROMPT + "[?] Menu   " + CLIColor.INFO + "[ENTER] Continue" + CLIColor.RESET);
    }

    // Prints the hotkey menu with options to toggle score or exit.
    public static void showHotKeyMenu() {
        System.out.println("\n" + CLIColor.WARN + "=== Menu ===" + CLIColor.RESET);
        System.out.println(CLIColor.INFO + "1. Return To Game" + CLIColor.RESET);
        System.out.println(CLIColor.INFO + "2. Show Score Summary" + CLIColor.RESET);
        System.out.println(CLIColor.INFO + "3. Show Instructions" + CLIColor.RESET);
        System.out.println(CLIColor.INFO + "4. Save Game" + CLIColor.RESET);
        System.out.println(CLIColor.INFO + "5. Exit Game" + CLIColor.RESET);
        System.out.println(CLIColor.PROMPT + "Enter your choice (1, 2, 3, 4, or 5):" + CLIColor.RESET);
    }

    // Prints a validation error in ERROR colour.
    public static void showError(String message) {
        System.out.println(CLIColor.ERROR + "ERROR: " + message + CLIColor.RESET);
    }

    // Prints the exit-confirmation question.
    public static void showExitConfirmPrompt() {
        System.out.println(CLIColor.WARN + "Are you sure you want to quit? Type Y to confirm." + CLIColor.RESET);
    }

    // Prints the farewell message just before exit.
    public static void showGoodbye() {
        System.out.println(CLIColor.SUCCESS + "Thanks for playing! Goodbye." + CLIColor.RESET);
    }

    public static void showinstructions() {
        System.out.println(
                CLIColor.HIGHLIGHT + "\n\nClans of the Eclipse is a prophecy-driven battle game." + CLIColor.RESET);
        System.out.println(CLIColor.INFO + "Each round you predict how many battles you will win." + CLIColor.RESET);
        System.out.println(CLIColor.INFO + "Then you play units in each battle and score points for accurate prophecy."
                + CLIColor.RESET);
        System.out.println(
                CLIColor.WARN + "The twist: accurate prediction matters more than simply winning the most battles.\n\n"
                        + CLIColor.RESET);
    }

    public static void arenaUnits(List<Unit> playedUnits) {
        String borderTop = "|==================================================|";
        String borderBreak = "|==================================================|";
        String borderBottom = "|==================================================|";

        System.out.println(CLIColor.HIGHLIGHT + borderTop + CLIColor.RESET);
        System.out.println(CLIColor.HIGHLIGHT + "|                      " + CLIColor.BOLD + "ARENA" + CLIColor.RESET
                + CLIColor.HIGHLIGHT + "                       |" + CLIColor.RESET);
        System.out.println(CLIColor.HIGHLIGHT + borderBreak + CLIColor.RESET);

        if (playedUnits == null || playedUnits.isEmpty()) {
            System.out
                    .println(CLIColor.INFO + "|   No units have entered the arena yet.             |" + CLIColor.RESET);
        } else {
            for (int i = 0; i < playedUnits.size(); i++) {
                if (playedUnits.get(i) == null)
                    continue;
                Unit unit = playedUnits.get(i);
                String unitText = unit.toString();
                if (unit instanceof Shapeshifter) {
                    unitText += " -> " + ((Shapeshifter) unit).getDeclaredIdentity();
                }
                String line = String.format("| %2d. %-44s |", i + 1, unitText);
                System.out.println(CLIColor.INFO + line + CLIColor.RESET);
            }
        }

        System.out.println(CLIColor.HIGHLIGHT + borderBottom + CLIColor.RESET);
    }

    // Prints the list of saved games for loading, with numbered options.
    public static void showGames(List<String> games) {
        System.out.println(CLIColor.PROMPT + "Available games:" + CLIColor.RESET);
        for (int i = 0; i < games.size(); i++) {
            System.out.println(CLIColor.INFO + (i + 1) + ". " + games.get(i) + CLIColor.RESET);
        }
         System.out.print(CLIColor.PROMPT + "Enter the index of the game you want to load: " + CLIColor.RESET);
    }
    //if the user needs a new game
    public static void showNewGamePrompt() {
        System.out.println(CLIColor.PROMPT + " Do you want to start a new game or load an existing one?\n1. New Game\n2. Load Game" + CLIColor.RESET);
    }

    // mostafa to blame from here on

    private static void showBigDivider(int n) {
        System.out.print(CLIColor.BAR);
        for (int i = 0; i < n; i++) {
            System.out.print("=");
        }
        System.out.println(CLIColor.RESET);
    }

    private static int maximum(List<Integer> length) {
        int mxmm = -1;
        for (int i = 0; i < length.size(); i++) {
            if (length.get(i)>mxmm) mxmm = length.get(i);
        }
        return mxmm;
    }

    private static String scoresHeader(List<Player> players, int[] scores) {
            String scoreString = "";
            for (int i = 0; i < players.size(); i++) {
                String playerColor = CLIColor.forPlayer(i);
                scoreString = scoreString + playerColor + players.get(i).getName() + CLIColor.RESET + " "
                        + CLIColor.BOLD + scores[i] + CLIColor.RESET
                        + (i == players.size() - 1 ? "" : " " + CLIColor.DIM + "|" + CLIColor.RESET + " ");
            }
            return scoreString;
    }

    private static String propheciesHeader(List<Player> players, List<Integer> prophecy) {
        String pString = "";
            for (int i = 0; i < players.size(); i++) {
                String playerColor = CLIColor.forPlayer(i);
                pString = pString + playerColor + players.get(i).getName() + CLIColor.RESET + ": " + CLIColor.BOLD
                        + prophecy.get(i) + CLIColor.RESET
                        + (i == players.size() - 1 ? "" : " " + CLIColor.DIM + "|" + CLIColor.RESET + " ");
            }
        return pString;
    }

    private static String winsHeader(List<Player> players, List<Integer> wins) {
        String winString = "";
        for (int i = 0; i < players.size(); i++) {
            String playerColor = CLIColor.forPlayer(i);
            winString = winString + playerColor + players.get(i).getName() + CLIColor.RESET + ": " + CLIColor.BOLD
                    + wins.get(i) + CLIColor.RESET
                    + (i == players.size() - 1 ? "" : " " + CLIColor.DIM + "|" + CLIColor.RESET + " ");
        }
        return winString;
    }

    public static void showPhase(RoundPhase phase, List<Player> players, int[] scores, List<Integer> wins,
            List<Integer> prophecy, int roundNumber, List<Unit> units) {
        // PROPHECY, PLAY_UNIT, DECLARE_SHAPESHIFTER_IDENTITY, BATTLE, ROUND_SUMMARY,
        // GAME_OVER;
        System.out.println(phase.equals(RoundPhase.PROPHECY)
                ? CLIColor.SUBTITLE + "             PROPHECY" + CLIColor.RESET
                : phase.equals(RoundPhase.PLAY_UNIT) ? CLIColor.SUBTITLE + "             UNIT PLAY" + CLIColor.RESET
                        : phase.equals(RoundPhase.DECLARE_SHAPESHIFTER_IDENTITY)
                                ? CLIColor.SUBTITLE + "      SHAPESHIFTER DECLARATION" + CLIColor.RESET
                                : "");
        showDivider();

        List<Integer> length = new ArrayList<>();
        length.add(36);
        int colorLength = players.size()
                * (CLIColor.forPlayer(0) + CLIColor.BOLD + CLIColor.DIM + CLIColor.RESET + CLIColor.RESET).length();

        if (phase.equals(RoundPhase.PROPHECY)) {
            System.out.println(CLIColor.HIGHLIGHT + "Current Scores:" + CLIColor.RESET);
            String scoreString = scoresHeader(players,scores);
            System.out.println("   " + scoreString);
            length.add(scoreString.length() + 3 - colorLength);
            showBigDivider(maximum(length));
        } else {
            // print prophecies
            String pString = propheciesHeader(players, prophecy);
            length.add(pString.length() + 3 - colorLength);

            // print wins
            String winString = winsHeader(players, wins);
            length.add(winString.length() + 3 - colorLength);

            // // print played units
            // String unitString = "";
            // Boolean smthPrinted = false;
            // for (int i = 0; i < players.size(); i++) {
            // if (units.get(i) == null) continue;
            // String playerColor = CLIColor.forPlayer(i);
            // unitString = unitString + (smthPrinted ? " | " : "")
            // + playerColor + players.get(i).getName() + CLIColor.RESET + ": "
            // + CLIColor.BOLD + units.get(i)
            // + (units.get(i) instanceof Shapeshifter
            // ? " turned " + ((Shapeshifter) units.get(i)).getDeclaredIdentity()
            // : "") + CLIColor.RESET;
            // smthPrinted = true;
            // }
            // length.add(unitString.length() + 3 - colorLength);

            System.out.println(CLIColor.HIGHLIGHT + "Round Prophecies:" + CLIColor.RESET);
            System.out.println("   " + pString);
            showBigDivider(maximum(length));
            System.out.println(CLIColor.HIGHLIGHT + "Round Wins:" + CLIColor.RESET);
            System.out.println("   " + winString);
            showBigDivider(maximum(length));
            // System.out.println(CLIColor.HIGHLIGHT + "Played Units:" + CLIColor.RESET);
            // System.out.println(" " + unitString);
            arenaUnits(units);
            showBigDivider(maximum(length));
        }

    }

    // Prints the result of a single battle (destroyed or winner).
    public static void showBattleResult(BattleRecord record, int round, int battle, List<Player> players,
            List<Unit> units) {
        showDivider();
        System.out.println("    Result of Round " + round + ", Battle " + battle);
        showDivider();

        List<Integer> length = new ArrayList<>();
        length.add(36);
        for (int i = 0; i < players.size(); i++) {
            String playerColor = CLIColor.forPlayer(i);
            char c0 = Character.toLowerCase(("" + units.get(i)).charAt(0));
            String s = (players.get(i).getName() + " played " + (c0 == 'o' || c0 == 'e' ? "an " : "a ") + units.get(i)
                    + (units.get(i) instanceof Shapeshifter
                            ? " turned " + ((Shapeshifter) units.get(i)).getDeclaredIdentity()
                            : ""));
            System.out.println(playerColor + CLIColor.BOLD + s + CLIColor.RESET);
            length.add(s.length());
        }
        showBigDivider(maximum(length));

        if (record.isBattleDestroyed()) {
            System.out.println(CLIColor.ERROR + "A wild Leviathan has destroyed your battle!" + CLIColor.RESET);
        } else {
            Player winner = record.getWinner();
            String playerColor = CLIColor.forPlayer(winner.getIdx());
            System.out.println(playerColor + CLIColor.BOLD + winner.getName() + " wins this battle" + CLIColor.RESET);
        }

    }

    // Prints the end-of-round score summary, masking values if asked.
    // List<Integer> scores expected from updated scoresheet
    public static void showRoundSummary(List<Integer> scores, int round, List<Player> players, List<List<Unit>> hands,
            List<Integer> prophecies, List<Integer> wins) {
        showDivider();
        System.out.println("         Summary of Round " + round);
        showDivider();

        for (int i = 0; i < players.size(); i++) {
            System.out.print(CLIColor.forPlayer(i));
            System.out.println(players.get(i).getName() + ":");
            System.out.println("  Prophecy   : " + prophecies.get(i));
            System.out.println("  Wins       : " + wins.get(i));
            System.out.print("  Prediction : ");
            if (prophecies.get(i).equals(wins.get(i))) {
                System.out.println("Prophecy Correct!");
            } else {
                int diff = Math.abs(prophecies.get(i) - wins.get(i));
                System.out.println(diff + (diff == 1 ? " guess away." : " guesses away."));
            }
            // to be updated
            System.out.println("  Score      : " + scores.get(i) + CLIColor.RESET);
            showDivider();
        }

    }

    // Prints the final score and overall winner with real values.
    public static void showFinalScore(List<Integer> scores, List<Player> players) {
        // header

        showDivider();
        System.out.println("Thy game is over! Behold the results");
        showDivider();
        System.out.println();

        // sorting logic
        Map<Integer, List<Player>> map = new HashMap<>();
        for (int i = 0; i < players.size(); i++) {
            if (map.get(scores.get(i)) == null)
                map.put(scores.get(i), new ArrayList<>());
            map.get(scores.get(i)).add(players.get(i));
        }
        Collections.sort(scores);
        Collections.reverse(scores);

        // printing ranking

        if (map.get(scores.get(0)).size() > 1) {
            int size = map.get(scores.get(0)).size();

            if (size == 2) {
                System.out.print(map.get(scores.get(0)).get(0).getName() + " ");
            } else {
                for (int i = 0; i < size - 1; i++)
                    System.out.print(map.get(scores.get(0)).get(i).getName() + ", ");
            }

            System.out.print("and " + map.get(scores.get(0)).get(size - 1).getName());

            System.out.println(" tied for first place, each with a score of " + scores.get(0) + "!");

        } else {
            System.out.println(map.get(scores.get(0)).get(0).getName() + " won with a score of " + scores.get(0) + "!");
        }

        for (int i = 1; i < scores.size(); i++) {
            if (scores.get(i).equals(scores.get(i - 1)))
                continue;

            if (map.get(scores.get(i)).size() == 1)
                System.out.println((i + 1) + (i + 1 == 2 ? "nd" : i + 1 == 3 ? "rd" : "th") + " place: "
                        + map.get(scores.get(i)).get(0).getName() + ", Score: " + scores.get(i));
            else {
                int size = map.get(scores.get(i)).size();
                System.out.print((i + 1) + (i + 1 == 2 ? "nd" : i + 1 == 3 ? "rd" : "th") + " place: ");

                if (size == 2) {
                    System.out.print(map.get(scores.get(i)).get(0).getName() + " ");
                } else {
                    for (int j = 0; j < size - 1; j++)
                        System.out.print(map.get(scores.get(i)).get(j).getName() + ", ");
                }

                System.out.print("and " + map.get(scores.get(i)).get(size - 1).getName());
                System.out.println(" tie, each with a score of " + scores.get(i));

            }
        }

    }

    // prints score when requested.
    public static void showScore(GameStatus status) {
        List<Player> players = status.getPlayers();
        if (status == null || status.getScoreSheet() == null || players.get(players.size() - 1).getName() == null) {
            System.out.println("No score data available.");
            return;
        }

        System.out.println(scoreFormatter.generateScoreSheet(status));
    }

}
