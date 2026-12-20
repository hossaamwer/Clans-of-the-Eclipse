package game.cli;

import game.ai.MCTSEngine;
import game.engine.GameController;
import game.model.GameStatus;
import game.model.Player;
import game.model.ScoreSheet;
import game.units.Shapeshifter;
import game.units.Unit;
import game.utils.GameConfig;

public class AIPhaseHandler {

    private final GameController controller;
    private final MCTSEngine mctsAi = new MCTSEngine();
    private final game.ai.RandomAIEngine randomAi = new game.ai.RandomAIEngine();
    private int[] aiTypes;

    public AIPhaseHandler(GameController controller) {
        this.controller = controller;
    }

    public void setAiTypes(int[] aiTypes) {
        this.aiTypes = aiTypes;
    }

    private int getCurrentAiType() {
        if (aiTypes == null) return 1; // default to MCTS
        int idx = controller.getState().getPlayers().indexOf(controller.getState().getCurrentPlayer());
        if (idx >= 0 && idx < aiTypes.length) return aiTypes[idx];
        return 1;
    }

    public void handle() {
        GameStatus status = controller.getState();

        switch (status.getRoundPhase()) {
            case PROPHECY:
                handleProphecy();
                break;
            case PLAY_UNIT:
                handlePlayUnit();
                break;
            case DECLARE_SHAPESHIFTER_IDENTITY:
                handleShapeshifter();
                break;
            case BATTLE:
                handleBattle();
                break;
            case ROUND_SUMMARY:
                handleRoundSummary();
                break;
            case GAME_OVER:
                handleGameOver();
                break;
        }
    }

    public void handleProphecy() {
        GameStatus status = controller.getState();
        Player player = status.getCurrentPlayer();
        int aiType = getCurrentAiType();
        int prophecy = (aiType == 2) ? randomAi.findBestProphecy(status) : mctsAi.findBestProphecy(status);
        System.out.println(CLIColor.forPlayer(player.getIdx()) + player.getName()
                + " enters prophecy: " + prophecy + CLIColor.RESET);
        controller.enterProphecy(prophecy);
    }

    public void handlePlayUnit() {
        GameStatus status = controller.getState();
        Player player = status.getCurrentPlayer();
        int aiType = getCurrentAiType();
        Unit unit = (aiType == 2) ? randomAi.findBestMove(status) : mctsAi.findBestMove(status);
        System.out.println(CLIColor.forPlayer(player.getIdx()) + player.getName()
                + " plays " + unit + CLIColor.RESET);
        controller.playUnit(unit);
    }

    public void handleShapeshifter() {
        GameStatus status = controller.getState();
        Player player = status.getCurrentPlayer();
        int idx = status.getPlayers().indexOf(player);
        Unit playedUnit = status.getPlayedUnits().get(idx);
        Shapeshifter shapeshifter = (Shapeshifter) playedUnit;
        int aiType = getCurrentAiType();
        String identity = (aiType == 2) ? randomAi.findBestIdentity(status) : mctsAi.findBestIdentity(status);
        System.out.println(CLIColor.forPlayer(player.getIdx()) + player.getName()
                + " declares Shapeshifter as " + identity + CLIColor.RESET);
        controller.declareShapeshifterIdentity(shapeshifter, identity);
    }

    public void handleBattle() {
        GameStatus status = controller.getState();
        int battleNumber = status.getBattleNumber();
        int roundNumber = status.getRoundNumber();

        controller.battle();
        status = controller.getState();

        int battlesThisRound = GameConfig.getStartingDrawCount()
                + GameConfig.getDrawIncrementPerRound() * (roundNumber - 1);
        if (battleNumber == battlesThisRound) {
            handleRoundSummary();
        }
    }

    public void handleRoundSummary() {
        GameStatus status = controller.getState();
        System.out.println("ROUND OVER");

        if (status.getRoundNumber() != GameConfig.getGameRounds()) {
            controller.startRound();
        }
    }

    public void handleGameOver() {
        GameStatus status = controller.getState();
        ScoreSheet sheet = status.getScoreSheet();

        System.out.println();
        System.out.println("============================================");
        System.out.println("            GAME OVER");
        System.out.println("============================================");
        int[] scores = sheet.getFinalScore();
        for (int i = 0; i < scores.length; i++) {
            System.out.println("  " + status.getPlayers().get(i).getName() + ": " + scores[i] + " points");
        }
        System.out.println("  Winner: " + sheet.getWinner());
    }
}
