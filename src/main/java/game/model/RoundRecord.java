package game.model;

import java.util.List;

public class RoundRecord {
    int roundNumber;
    int playerOneProphecy;
    int playerTwoProphecy;
    int playerOneWins;
    int playerTwoWins;
    List<BattleRecord> battleRecords;

    // --- Getters ---

    public int getRoundNumber() {
        return roundNumber;
    }

    public int getPlayerOneProphecy() {
        return playerOneProphecy;
    }

    public int getPlayerTwoProphecy() {
        return playerTwoProphecy;
    }

    public int getPlayerOneWins() {
        return playerOneWins;
    }

    public int getPlayerTwoWins() {
        return playerTwoWins;
    }

    public List<BattleRecord> getBattleRecords() {
        return battleRecords;
    }

    // --- Setters ---

    public void setRoundNumber(int roundNumber) {
        this.roundNumber = roundNumber;
    }

    public void setPlayerOneProphecy(int playerOneProphecy) {
        this.playerOneProphecy = playerOneProphecy;
    }

    public void setPlayerTwoProphecy(int playerTwoProphecy) {
        this.playerTwoProphecy = playerTwoProphecy;
    }

    public void setPlayerOneWins(int playerOneWins) {
        this.playerOneWins = playerOneWins;
    }

    public void setPlayerTwoWins(int playerTwoWins) {
        this.playerTwoWins = playerTwoWins;
    }

    public void setBattleRecords(List<BattleRecord> battleRecords) {
        this.battleRecords = battleRecords;
    }
}