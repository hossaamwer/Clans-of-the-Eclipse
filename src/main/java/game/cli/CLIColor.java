package game.cli;

/** ANSI escape-code constants and per-player colour helpers. */
public final class CLIColor {

    private CLIColor() {}

    public static final String RESET = "\u001B[0m";

    public static final String BLACK   = "\u001B[30m";
    public static final String RED     = "\u001B[31m";
    public static final String GREEN   = "\u001B[32m";
    public static final String YELLOW  = "\u001B[33m";
    public static final String BLUE    = "\u001B[34m";
    public static final String MAGENTA = "\u001B[35m";
    public static final String CYAN    = "\u001B[36m";
    public static final String WHITE   = "\u001B[37m";
    public static final String BOLD    = "\u001B[1m";
    public static final String DIM     = "\u001B[2m";
    public static final String UNDERLINE = "\u001B[4m";

    public static final String BRIGHT_RED     = "\u001B[91m";
    public static final String BRIGHT_GREEN   = "\u001B[92m";
    public static final String BRIGHT_YELLOW  = "\u001B[93m";
    public static final String BRIGHT_BLUE    = "\u001B[94m";
    public static final String BRIGHT_MAGENTA = "\u001B[95m";
    public static final String BRIGHT_CYAN    = "\u001B[96m";
    public static final String BRIGHT_WHITE   = "\u001B[97m";

    // Player colours for up to 10 players.
    public static final String[] PLAYER_COLORS = {
        BOLD + BRIGHT_CYAN,
        BOLD + BRIGHT_MAGENTA,
        BOLD + BRIGHT_YELLOW,
        BOLD + BRIGHT_GREEN,
        BOLD + BRIGHT_BLUE,
        BOLD + BRIGHT_RED,
        BOLD + CYAN,
        BOLD + MAGENTA,
        BOLD + YELLOW,
        BOLD + GREEN
    };

    // Semantic aliases — use these in CLIDisplay instead of raw colour names.
    public static final String ERROR    = BOLD + BRIGHT_RED;
    public static final String SUCCESS  = BOLD + BRIGHT_GREEN;
    public static final String WARN     = BOLD + BRIGHT_YELLOW;
    public static final String INFO     = BOLD + BRIGHT_CYAN;
    public static final String HEADER   = BOLD + BRIGHT_MAGENTA;
    public static final String SUBTITLE = BOLD + BRIGHT_BLUE;
    public static final String PROMPT   = BOLD + YELLOW;
    public static final String HIGHLIGHT = BOLD + BRIGHT_WHITE;
    public static final String BAR      = BRIGHT_BLUE;
    public static final String NOTE     = BRIGHT_GREEN;

    /** Returns the colour assigned to the given player index, or WHITE as fallback. */
    public static String forPlayer(int playerIndex) {
        if (playerIndex < 0 || playerIndex >= PLAYER_COLORS.length) {
            return WHITE;
        }
        return PLAYER_COLORS[playerIndex];
    }


}

