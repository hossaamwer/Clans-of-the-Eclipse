package game.cli;

import java.util.ArrayList;
import java.util.List;

import game.engine.GameController;
import game.engine.SaveManager;
import game.enums.Clan;
import game.enums.RoundPhase;
import game.model.BattleRecord;
import game.model.GameStatus;
import game.model.Player;
import game.model.ScoreSheet;
import game.units.Shapeshifter;
import game.units.Unit;
import game.utils.GameConfig;

public class CLIPhaseHandler {
    private final GameController controller;
    private final CLIInputHandler inputHandler;
    private final AIPhaseHandler aiPhaseHandler;

    public CLIPhaseHandler(GameController controller) {
        this.controller = controller;
        this.inputHandler = new CLIInputHandler();
        this.aiPhaseHandler = new AIPhaseHandler(controller);
        inputHandler.setGameStatus(controller.getState());
    }

    public void handleBeginning() {

        CLIDisplay.clearScreen();
        CLIDisplay.showWelcomeBanner();

        if (inputHandler.isNewGame()) {

            controller.startGame();
            GameStatus status = controller.getState();

            List<Player> players = status.getPlayers();
            inputHandler.setGameStatus(status);
            // choose AI players before reading names
            controller.setIsAIPlayers(inputHandler.chooseAIPlayers());
            status = controller.getState();
            inputHandler.readPlayerNames(players, status.getIsAIPlayers());

        } else {
            List<String> games = SaveManager.getSaveList();
            String gameName = inputHandler.getGameName(games);
            controller.loadGame(gameName);
        }

    }

    public void handle() {
        GameStatus status = controller.getState();

        switch (status.getRoundPhase()) {
            case PROPHECY: {
                handleProphecy();
                break;
            }
            case PLAY_UNIT: {
                handlePlayUnit();
                break;
            }
            case DECLARE_SHAPESHIFTER_IDENTITY: {
                handleShapeshifter();
                break;
            }
            case BATTLE: {
                handleBattle();
                break;
            }
            case GAME_OVER: {
                handleGameOver();
                break;
            }
            case ROUND_SUMMARY:
                handleRoundSummary();
                break;
        }
    }

    public void handleProphecy() {
        GameStatus status = controller.getState();
        Player player = status.getCurrentPlayer();

        int idx = status.getPlayers().indexOf(player);
        if (status.getIsAIPlayers() != null && status.getIsAIPlayers().length > idx
                && status.getIsAIPlayers()[idx] != 0) {
            aiPhaseHandler.handleProphecy();
            return;
        }

        CLIDisplay.clearScreen();
        CLIDisplay.showRoundHeader(status.getRoundNumber());

        ScoreSheet sheet = status.getScoreSheet();
        CLIDisplay.showPhase(RoundPhase.PROPHECY, status.getPlayers(), sheet.getFinalScore(), status.getPlayerWins(),
                status.getPlayerProphecies(), status.getRoundNumber(), status.getPlayedUnits());

        CLIDisplay.lookAway(player);
        inputHandler.setGameStatus(controller.getState());
        inputHandler.waitForEnter();

        // to be improved by current player hand in status
        idx = status.getPlayers().indexOf(player);
        List<Unit> hand = status.getPlayerHands().get(idx);

        inputHandler.setGameStatus(controller.getState());
        int prophecy = inputHandler.getProphecy(status.getRoundNumber(), player, hand);
        controller.enterProphecy(prophecy);

    }

    public void handlePlayUnit() {

        GameStatus status = controller.getState();
        Player player = status.getCurrentPlayer();
        int idx = status.getPlayers().indexOf(player);
        if (status.getIsAIPlayers() != null && status.getIsAIPlayers().length > idx
                && status.getIsAIPlayers()[idx] != 0) {
            aiPhaseHandler.handlePlayUnit();
            return;
        }

        CLIDisplay.clearScreen();
        CLIDisplay.showHeader(status.getRoundNumber(), status.getBattleNumber());
        ScoreSheet sheet = status.getScoreSheet();
        CLIDisplay.showPhase(RoundPhase.PLAY_UNIT, status.getPlayers(), sheet.getFinalScore(), status.getPlayerWins(),
                status.getPlayerProphecies(), status.getRoundNumber(), status.getPlayedUnits());

        CLIDisplay.lookAway(player);
        inputHandler.setGameStatus(controller.getState());
        inputHandler.waitForEnter();

        // to be improved by current player hand in status
        idx = status.getPlayers().indexOf(player);
        List<Unit> hand = status.getPlayerHands().get(idx);

        CLIDisplay.clearScreen();
        CLIDisplay.showHeader(status.getRoundNumber(), status.getBattleNumber());
        CLIDisplay.showPhase(RoundPhase.PLAY_UNIT, status.getPlayers(), sheet.getFinalScore(), status.getPlayerWins(),
                status.getPlayerProphecies(), status.getRoundNumber(), status.getPlayedUnits());

        Clan playedClan = status.getCurrentClan();
        inputHandler.setGameStatus(controller.getState());
        Unit unit = inputHandler.getUnitSelection(hand, player, playedClan);
        controller.playUnit(unit);

    }

    public void handleShapeshifter() {
        GameStatus status = controller.getState();
        Player player = status.getCurrentPlayer();
        int idx = status.getPlayers().indexOf(player);
        if (status.getIsAIPlayers() != null && status.getIsAIPlayers().length > idx
                && status.getIsAIPlayers()[idx] != 0) {
            aiPhaseHandler.handleShapeshifter();
            return;
        }

        CLIDisplay.showDivider();

        // RoundPhase phase, List<Player> players, int[] scores, int[][] wins, int[][]
        // prophecy, int roundNumber
        CLIDisplay.clearScreen();
        CLIDisplay.showHeader(status.getRoundNumber(), status.getBattleNumber());
        ScoreSheet sheet = status.getScoreSheet();
        CLIDisplay.showPhase(RoundPhase.DECLARE_SHAPESHIFTER_IDENTITY, status.getPlayers(), sheet.getFinalScore(),
                status.getPlayerWins(),
                status.getPlayerProphecies(), status.getRoundNumber(), status.getPlayedUnits());

        // to be improved by current player hand in status
        idx = status.getPlayers().indexOf(player);
        Unit playedUnit = status.getPlayedUnits().get(idx);

        Shapeshifter shapeshifter = (Shapeshifter) playedUnit;
        // input method needs to be midified
        inputHandler.setGameStatus(controller.getState());
        String identity = inputHandler.getShapeshifterIdentity(shapeshifter, player);
        controller.declareShapeshifterIdentity(shapeshifter, identity);

    }

    public void handleBattle() {
        GameStatus status = controller.getState();

        Player player = status.getCurrentPlayer();
        int idx = status.getPlayers().indexOf(player);
        if (status.getIsAIPlayers() != null && status.getIsAIPlayers().length > idx
                && status.getIsAIPlayers()[idx] != 0) {
            aiPhaseHandler.handleBattle();
            return;
        }

        int battleNumber = status.getBattleNumber();
        int roundNumber = status.getRoundNumber();
        List<Unit> units = status.getPlayedUnits();

        controller.battle();
        status = controller.getState();
        List<BattleRecord> records = status.getBattleRecords();

        CLIDisplay.clearScreen();
        CLIDisplay.showBattleResult(records.get(records.size() - 1), roundNumber, battleNumber, status.getPlayers(),
                units);

        int battlesThisRound = GameConfig.getStartingDrawCount()
                + GameConfig.getDrawIncrementPerRound() * (roundNumber - 1);
        if (battleNumber != battlesThisRound) {
            CLIDisplay.nextBattle();
            inputHandler.setGameStatus(controller.getState());
            inputHandler.waitForEnter();
        } else {
            CLIDisplay.beforeRoundEnd();
            inputHandler.setGameStatus(controller.getState());
            inputHandler.waitForEnter();
            handleRoundSummary();
        }

    }

    public void handleRoundSummary() {
        GameStatus status = controller.getState();

        // previously coded for lists, converting array to list for
        List<Integer> scores = new ArrayList<>();
        int[] scoresArray = status.getScoreSheet().getFinalScore();
        for (int i = 0; i < scoresArray.length; i++) {
            scores.add(scoresArray[i]);
        }

        CLIDisplay.showRoundSummary(scores, status.getRoundNumber(), status.getPlayers(), status.getPlayerHands(),
                status.getPlayerProphecies(), status.getPlayerWins());

        if (status.getRoundNumber() != GameConfig.getGameRounds()) {
            CLIDisplay.nextRound();
            controller.startRound();
        } else
            CLIDisplay.beforeSheet();

        inputHandler.setGameStatus(controller.getState());
        inputHandler.waitForEnter();

    }

    public void handleGameOver() {
        GameStatus status = controller.getState();

        // show score sheet
        CLIDisplay.clearScreen();
        CLIDisplay.showScore(status);
        CLIDisplay.beforeGameEnd();
        inputHandler.setGameStatus(controller.getState());
        inputHandler.waitForEnter();

        // showing fina;l summary
        // previously coded for lists, converting array to list for
        List<Integer> scores = new ArrayList<>();
        int[] scoresArray = status.getScoreSheet().getFinalScore();
        for (int i = 0; i < scoresArray.length; i++) {
            scores.add(scoresArray[i]);
        }

        CLIDisplay.clearScreen();
        CLIDisplay.showFinalScore(scores, status.getPlayers());
        System.out.println();
        CLIDisplay.showGoodbye();
    }

}
