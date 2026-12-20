package game.cli;

import game.engine.GameController;
import game.enums.RoundPhase;

public class GameCLI {

    private GameController controller;
    private CLIPhaseHandler phaseHandler;

    public GameCLI(GameController controller) {
        this.controller = controller;
        this.phaseHandler = new CLIPhaseHandler(controller);
    }

    public void start() {

        phaseHandler.handleBeginning();

        while (controller.getState().getRoundPhase() != RoundPhase.GAME_OVER) {
            phaseHandler.handle();
        }

        if (controller.getState().getRoundPhase() == RoundPhase.GAME_OVER) {
            phaseHandler.handleGameOver();
        }

    }
}
