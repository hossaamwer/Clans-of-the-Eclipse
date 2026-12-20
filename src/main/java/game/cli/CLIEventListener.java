package game.cli;

import java.util.Scanner;

import game.model.GameStatus;

/** In-game hot-key listener for '?' menu commands. */
public class CLIEventListener {

    /** Types of global interrupts that can be triggered. */
    public enum Event {
        NONE,
        SAVE_REQUESTED,
        EXIT_REQUESTED,
        SCORE_TOGGLE_REQUESTED,
        INSTRUCTIONS_REQUESTED
    }

    private final Scanner scanner;

    public CLIEventListener(Scanner scanner) {
        this.scanner = scanner;
    }

    /** Processes a raw token and returns the event that was triggered. */
    public Event processHotKey(String token, GameStatus status) {
        if (!"?".equals(token)) {
            return Event.NONE;
        }

        CLIDisplay.showHotKeyMenu();
        String choice = scanner.nextLine().trim();

        switch (choice) {
            case "1":
                return Event.NONE;
            case "2":
                CLIDisplay.showScore(status);
                return Event.SCORE_TOGGLE_REQUESTED;
            case "3":
                CLIDisplay.showinstructions();
                return Event.INSTRUCTIONS_REQUESTED;
            case "4":
                return Event.SAVE_REQUESTED;
            case "5":
                return Event.EXIT_REQUESTED;
            default:
                CLIDisplay.showError("Invalid choice. Returning to game...");
                return Event.NONE;
        }
    }
}
