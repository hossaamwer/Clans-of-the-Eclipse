package game;

import game.cli.GameCLI;
import game.engine.GameController;
import game.gui.GameGUI;

public class Main {

    public static void main(String[] args) {

        // Create game controller
        GameController controller = new GameController();

        // Choose mode, for now default to CLI
        boolean useGUI = false;

        if (useGUI) {
            GameGUI.main(args);
        } else {
            GameCLI cli = new GameCLI(controller);
            cli.start();
        }
    }
}
