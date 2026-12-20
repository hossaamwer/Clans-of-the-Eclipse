package game.cli;

import java.util.List;
import java.util.Scanner;

import game.enums.Clan;
import game.exceptions.IllegalFollowRuleException;
import game.exceptions.InvalidProphecyException;
import game.exceptions.InvalidShapeshifterIdentityException;
import game.exceptions.InvalidUnitSelectionException;
import game.model.GameStatus;
import game.model.Player;
import game.units.Unit;
import game.utils.GameConfig;
import game.utils.Validator;

//Owns the Scanner; handles all blocking reads, validation loops, and hot-key dispatch.

public class CLIInputHandler {

    private final Scanner scanner = new Scanner(System.in);
    private final CLIEventListener eventListener = new CLIEventListener(scanner);
    private GameStatus gameStatus;

    // ── State injection ───────────────────────────────────────────────────

    // Injects live game status so the score hot-key can rerender current points.
    public void setGameStatus(GameStatus status) {
        this.gameStatus = status;
    }

    // ── Barrier read ──────────────────────────────────────────────────────

    // Blocks until the user presses ENTER — used as a screen guard between turns.
    public void waitForEnter() {
        String token = readLineOrHotKey();
        if (token == null) {
            return;
        }
    }

    // ── Validated reads ───────────────────────────────────────────────────

    // Loops until the user enters a valid prophecy integer in [0, round].
    public int getProphecy(int round, Player player, List<Unit> hand) {
        while (true) {
            try {
                CLIDisplay.showHand(hand, player);

                System.out
                        .print(player.getName() + ", enter your prophecy for round " + round + " (0-" + hand.size()
                                + "):   ");
                String token = readLineOrHotKey();
                if (token == null) {
                    continue;
                }
                int prophecy = Integer.parseInt(token);
                Validator.validateProphecy(prophecy, hand);
                return prophecy;
            } catch (InvalidProphecyException e) {
                System.out.println(e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input: please enter an integer.");
            }
        }
    }

    // Loops until the Responder picks a unit that satisfies the follow-rule.
    public Unit getUnitSelection(List<Unit> hand, Player player, Clan playedclan) {
        while (true) {
            try {
                CLIDisplay.showHand(hand, player);
                System.out.print(
                        player.getName() + " , select a unit to play (1-" + hand.size() + "):   ");
                String token = readLineOrHotKey();
                if (token == null) {
                    continue;
                }
                int selection = Integer.parseInt(token);
                Validator.validateUnitSelection(selection, hand);
                // check follow rule
                Unit selectedUnit = hand.get(selection - 1);
                Validator.validateFollowRule(playedclan, selectedUnit, hand);
                return selectedUnit;
            } catch (IllegalFollowRuleException e) {
                System.out.println(e.getMessage());
            } catch (InvalidUnitSelectionException e) {
                System.out.println(e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input: please enter an integer.");
            }
        }
    }

    // Presents a numbered menu of DeclaredIdentity options and loops until a valid
    // choice.

    public String getShapeshifterIdentity(Unit shapeshifterUnit, Player player) {
        while (true) {
            try {
                System.out.println(CLIColor.forPlayer(player.getIdx())
                        + "Select the Shapeshifter's declared identity:  " + CLIColor.RESET);

                String[] identities = GameConfig.getDeclaredIdentitites();
                for (int i = 0; i < identities.length; i++) {
                    System.out.println((i + 1) + ". " + identities[i]);
                }
                String token = readLineOrHotKey();
                if (token == null) {
                    continue;
                }
                int selection = Integer.parseInt(token);
                if (selection < 1 || selection > identities.length) {
                    throw new InvalidShapeshifterIdentityException(
                            "Invalid selection: please choose a number between 1 and " + identities.length + ".");
                }
                return identities[selection - 1];
            } catch (InvalidShapeshifterIdentityException e) {
                System.out.println(e.getMessage());
            } catch (Exception e) {
                System.out.println("Invalid input: please enter an integer.");
            }
        }

    }

    // Shows the exit prompt and calls exitGame() only if the user confirms with Y.

    private String readLineOrHotKey() {
        String token = scanner.nextLine().trim();
        if ("?".equals(token)) {
            CLIEventListener.Event event = eventListener.processHotKey(token, gameStatus);
            if (event == CLIEventListener.Event.EXIT_REQUESTED) {
                confirmExit();
            } else if (event == CLIEventListener.Event.SAVE_REQUESTED) {
                promptAndSaveGame();
            }
            return null;
        }
        return token;
    }

    public void confirmExit() {
        CLIDisplay.showExitConfirmPrompt();
        String response = scanner.nextLine();
        if (response.equalsIgnoreCase("Y")) {
            exitGame();
        } else {
            System.out.println("Exit cancelled. Returning to game.");
        }
    }

    public void promptAndSaveGame() {
        if (gameStatus == null)
            return;
        while (true) {
            System.out.println(CLIColor.PROMPT + "Enter save name (or ENTER to cancel):" + CLIColor.RESET);
            String saveName = scanner.nextLine().trim();
            if (saveName.isEmpty())
                return;

            try {
                game.engine.SaveManager.validateSaveName(saveName);
            } catch (game.exceptions.existentSaveNameException e) {
                System.out.println(CLIColor.WARN + "Name exists. Overwrite? (Y/N):" + CLIColor.RESET);
                if (!scanner.nextLine().trim().equalsIgnoreCase("Y"))
                    continue;
            } catch (Exception e) {
                System.out.println(CLIColor.ERROR + "Invalid name: " + e.getMessage() + CLIColor.RESET);
                continue;
            }

            if (game.engine.SaveManager.saveGame(gameStatus, saveName)) {
                System.out.println(CLIColor.SUCCESS + "Saved as '" + saveName + "'!" + CLIColor.RESET);
                return;
            }
            System.out.println(CLIColor.ERROR + "Save failed. Try again." + CLIColor.RESET);
        }
    }

    // ── Player-name setup ─────────────────────────────────────────────────

    // Loops until Player enters a non-blank name of at most 20 characters.

    private void singleName(int i, List<Player> players) {
        Player player = players.get(i);

        while (true) {
            System.out.println(
                    CLIColor.forPlayer(i) + "Enter name for Player " + (i + 1) + " (1-20 chars):" + CLIColor.RESET);
            String token = readLineOrHotKey();
            if (token == null)
                continue;
            String name = token;
            if (name.isEmpty() || name.length() > 20) {
                System.out.println("Invalid name: please enter a non-blank name of at most 20 characters.");
            } else {
                boolean isDuplicate = false;
                for (int j = 0; j < i; j++) {
                    if (players.get(j).getName().equals(name)) {
                        System.out.println("No two players can share the same name.");
                        isDuplicate = true;
                        break;
                    }
                }
                if (!isDuplicate) {
                    player.setName(name);
                    break;
                }
            }
        }
    }

    public void readPlayerNames(List<Player> players, int[] aiTypes) {
        for (int i = 0; i < players.size(); i++) {
            if (aiTypes != null && aiTypes.length > i && aiTypes[i] > 0) {
                String typeStr = aiTypes[i] == 2 ? "Random" : "MCTS";
                players.get(i).setName(typeStr + " AI " + (i + 1));
            } else {
                singleName(i, players);
            }
        }
    }

    public int[] chooseAIPlayers() {
        int playersCount = GameConfig.getGamePlayers();
        int[] aiTypes = new int[playersCount];

        System.out.println("Choose opponent type:");
        System.out.println("1) Two Humans");
        System.out.println("2) Play against AI (MCTS)");
        System.out.println("3) Play against AI (Random)");
        System.out.println("4) Two AIs (MCTS vs MCTS)");
        System.out.println("5) MCTS AI vs Random AI");

        while (true) {
            System.out.print("Enter choice (1-5): ");
            String token = readLineOrHotKey();
            if (token == null)
                continue;
            try {
                int choice = Integer.parseInt(token);
                if (choice == 1) {
                    // all 0
                } else if (choice == 2) {
                    if (playersCount > 1) aiTypes[1] = 1;
                } else if (choice == 3) {
                    if (playersCount > 1) aiTypes[1] = 2;
                } else if (choice == 4) {
                    for (int i = 0; i < playersCount; i++) aiTypes[i] = 1;
                } else if (choice == 5) {
                    if (playersCount > 1) {
                        aiTypes[0] = 1;
                        aiTypes[1] = 2;
                    }
                } else {
                    System.out.println("Please enter 1, 2, 3, 4, or 5.");
                    continue;
                }
                break;
            } catch (NumberFormatException e) {
                System.out.println("Please enter 1, 2, 3, 4, or 5.");
            }
        }

        return aiTypes;
    }

    // ── Internal helpers ──────────────────────────────────────────────────

    // Processes the ? command and returns menu choice (1=toggle score, 2=exit, 0=no
    // action).
    public int handleHotKey(String token) {
        if (!token.equals("?")) {
            return 0;
        }

        CLIEventListener.Event event = eventListener.processHotKey(token, gameStatus);
        if (event == CLIEventListener.Event.EXIT_REQUESTED) {
            confirmExit();
            return 2;
        }
        if (event == CLIEventListener.Event.SCORE_TOGGLE_REQUESTED) {
            return 1;
        }
        if (event == CLIEventListener.Event.SAVE_REQUESTED) {
            promptAndSaveGame();
            return 4;
        }
        return 0;
    }

    // Prints goodbye and calls System.exit(0).
    private void exitGame() {
        CLIDisplay.showGoodbye();
        System.exit(0);
    }

    public boolean isNewGame() {
        // ask whether new or load game
        while (true) {
            try {
                CLIDisplay.showNewGamePrompt();
                String token = scanner.nextLine().trim();
                int choice = Integer.parseInt(token);
                if (choice != 1 && choice != 2) {
                    System.out.println("Enter a valid choice (1 or 2)");
                    continue;
                }
                return choice == 1;

            } catch (Exception e) {
                System.out.println("Enter a valid choice (1 or 2)");
            }
        }

    }

    public String getGameName(List<String> games) {
        CLIDisplay.showGames(games);
        while (true) {
            String token = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(token);
                if (choice >= 1 && choice <= games.size()) {
                    return games.get(choice - 1);
                }
            } catch (NumberFormatException e) {
                // Ignore and continue
            }
            System.out.println("Invalid choice. Please try again.");
        }
    }
}
