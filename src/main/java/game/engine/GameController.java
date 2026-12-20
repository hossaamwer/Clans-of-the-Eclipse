package game.engine;

import java.util.ArrayList;
import java.util.List;

import game.engine.SaveManager;
import game.model.GameStatus;
import game.model.Player;
import game.model.ScoreSheet;
import game.units.Shapeshifter;
import game.units.Unit;
import game.utils.GameConfig;

public class GameController {
    private RoundManager roundManager = new RoundManager();
    private GameStatus state;
    private List<Player> players;

    public GameStatus startGame(String... playerNames) {
        players = new ArrayList<>();
        for (int i = 0; i < GameConfig.getGamePlayers(); i++) {
            String playerName = playerNameAt(playerNames, i);
            players.add(playerName == null ? new Player(i) : new Player(playerName, i));
        }
        GameStatus initialState = GameStatus.builder()
                .players(players)
                .scoreSheet(new ScoreSheet())
                .build();
        SaveManager.deleteScoresheet();
        state = roundManager.startRound(initialState);

        return state;
    }

    public void setIsAIPlayers(int[] AIPlayers) {
        state.setIsAIPlayers(AIPlayers);
    }

    private String playerNameAt(String[] playerNames, int index) {
        if (playerNames == null || index >= playerNames.length || playerNames[index] == null) {
            return null;
        }

        String playerName = playerNames[index].trim();
        return playerName.isEmpty() ? null : playerName;
    }

    public GameStatus loadGame(String name) {
        state = SaveManager.loadGame(name);
        if (state == null) {
            return null;
        }

        players = state.getPlayers();
        return state;
    }

    public GameStatus enterProphecy(int Prophecy) {
        state = roundManager.enterProphecy(state, Prophecy);
        return state;
    }

    public GameStatus playUnit(Unit unit) {
        state = roundManager.playUnit(state, unit);
        return state;
    }

    public GameStatus declareShapeshifterIdentity(Shapeshifter shapeshifter, String identity) {
        state = roundManager.declareShapeshifterIdentity(state, shapeshifter, identity);
        return state;
    }

    public GameStatus battle() {
        state = roundManager.battle(state);
        return state;
    }

    public GameStatus startRound() {
        state = roundManager.startRound(state);
        return state;
    }

    public GameStatus getState() {
        return state;
    }
}
