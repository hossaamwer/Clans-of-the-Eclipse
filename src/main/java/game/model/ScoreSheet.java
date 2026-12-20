package game.model;

import java.io.Serializable;

import game.utils.GameConfig;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
public class ScoreSheet implements Serializable {
    private static final int NUM_ROUNDS = GameConfig.getGameRounds();



        // Arrays to store per-round data (10 rounds)
        @Builder.Default
        private int[][] prophecy = new int[GameConfig.getGamePlayers()][NUM_ROUNDS];

        @Builder.Default
        private int[][] wins = new int[GameConfig.getGamePlayers()][NUM_ROUNDS];

        @Builder.Default
        private boolean[][] correct = new boolean[GameConfig.getGamePlayers()][NUM_ROUNDS];

        @Builder.Default
        private int[][] BaseScore = new int[GameConfig.getGamePlayers()][NUM_ROUNDS];

        @Builder.Default
        private int[][] BonusScore = new int[GameConfig.getGamePlayers()][NUM_ROUNDS];

        @Builder.Default
        private int[] FinalScore = new int[GameConfig.getGamePlayers()];

        @Builder.Default
        private String winner = "";

        // Round Data Getters/Setters
        public int getProphecy(int round , int playerIndex) {
            validateRound(round);
            return prophecy[playerIndex][round - 1];
        }

        public void setProphecy(int round, int playerIndex, int prophecyValue) {
            validateRound(round);
            prophecy[playerIndex][round - 1] = prophecyValue;
        }

        public int getWins(int round, int playerIndex) {
            validateRound(round);
            return wins[playerIndex][round - 1];
        }

        public void setWins(int round, int playerIndex, int winsValue) {
            validateRound(round);
            wins[playerIndex][round - 1] = winsValue;
        }

        public boolean isCorrect(int round, int playerIndex) {
            validateRound(round);
            return correct[playerIndex][round - 1];
        }

        public void setCorrect(int round, int playerIndex, boolean correctValue) {
            validateRound(round);
            correct[playerIndex][round - 1] = correctValue;
        }

        public int getBaseScore(int round, int playerIndex) {
            validateRound(round);
            return BaseScore[playerIndex][round - 1];
        }

        public void setBaseScore(int round, int playerIndex,  int baseValue) {
            validateRound(round);
            BaseScore[playerIndex][round - 1] = baseValue;
        }

        public int getBonusScore(int round, int playerIndex) {
            validateRound(round);
            return BonusScore[playerIndex][round - 1];
        }

        public void setBonusScore(int round, int playerIndex, int bonusValue) {
            validateRound(round);
            BonusScore[playerIndex][round - 1] = bonusValue;
        }
        public int getFinalScore(int playerIndex) {
            return FinalScore[playerIndex];
        }
        public void setFinalScore(int playerIndex, int totalValue) {
            FinalScore[playerIndex] = totalValue;
        }
        public String getWinner() {
            return winner;
        }
        public void setWinner(String winner) {
            this.winner = winner;
        }
       
     private void validateRound(int round) {
            if (round < 1 || round > NUM_ROUNDS) {
                throw new IllegalArgumentException("Round must be between 1 and " + NUM_ROUNDS);
            }
        } 
    }