package game.engine;
import java.util.List;
import game.model.BattleRecord;
import game.model.Player;
import game.model.GameStatus;
import game.enums.Clan;
import game.model.ScoreSheet;
import game.utils.GameConfig;



public class ScoreManager {
    /*** Calculates the total score for a round and updates the score sheet */
    public static void calculate(GameStatus status) {
        calculateScore(status);
    }

    private static void calculateScore(GameStatus status) {
        ScoreSheet scoreSheet = status.getScoreSheet();
        List<Player> players = status.getPlayers();
        int roundNumber = status.getRoundNumber();
        
        for (int i = 0; i < players.size(); i++) {
            Player player = players.get(i);
            int prophecy = status.getPlayerProphecies().get(i);
            int wins = status.getPlayerWins().get(i);
            
            // Set prophecy and wins in score sheet
            scoreSheet.setProphecy(roundNumber, i, prophecy);
            scoreSheet.setWins(roundNumber, i, wins);
            
            // Check if prophecy matches wins
            boolean isCorrect = (prophecy == wins);
            scoreSheet.setCorrect(roundNumber, i, isCorrect);
            
            // Calculate and set base score
            int baseScore = calculateBaseScore(status, prophecy, wins);
            scoreSheet.setBaseScore(roundNumber, i, baseScore);
            
            // Calculate and set bonus score
            int bonusScore = calculateBonusScore(status, player, prophecy, wins);
            scoreSheet.setBonusScore(roundNumber, i, bonusScore);
            
            // Update final score
            int finalScore = scoreSheet.getFinalScore(i) + baseScore + bonusScore;
            scoreSheet.setFinalScore(i, finalScore);
        }

        scoreSheet.setWinner(getWinnerName(scoreSheet, players));
    }
    


   
    /** helpers */
   private static int calculateBaseScore(GameStatus status, int prophecy, int wins) {
    int currentRound = status.getRoundNumber();

    // SCENARIO 1: Player predicted exactly 0 wins
    if (prophecy == 0) {
        return (prophecy == wins) 
            ? GameConfig.getZeroProphecyCorrectMultiplier() * currentRound
            : GameConfig.getZeroProphecyIncorrectMultiplier() * currentRound;
    }

    // SCENARIO 2: Player predicted 1 or more wins
    return (prophecy == wins) 
        ? GameConfig.getCorrectProphecyMultiplier() * prophecy
        : GameConfig.getIncorrectProphecyPenaltyMultiplier() * Math.abs(prophecy - wins);
}

private static int calculateBonusScore(GameStatus state, Player player, int prophecy, int wins) {
    // Stop early if bonus points are configuration-locked behind a correct prophecy
    if (GameConfig.isBonusRequiresCorrectProphecy() && prophecy != wins) {
        return 0;
    }

    int totalBonus = 0;

    for (BattleRecord battle : state.getBattleRecords()) {
        // Skip destroyed battles or matches won by other players
        if (battle.isBattleDestroyed() || !battle.getWinner().equals(player)) {
            continue;
        }

        // 1. King Captured Bonus 
        List<Clan> capturedEnemyKingClans = battle.getCapturedEnemyKingClans();
        for (Clan clan : capturedEnemyKingClans)
                totalBonus += clan == Clan.SHADOW ? 20 : 10;

        // 2.  Overlord Defeats Raider Bonus 
        if (battle.isOverlordDefeatRaider()) {
            totalBonus += GameConfig.getOverlordDefeatsRaiderBonus();
        }

        // 3. Oracle Defeats Overlord Bonus 
        if (battle.isOracleDefeatOverlord()) {
            totalBonus += GameConfig.getOracleDefeatsOverlordBonus();
        }
    }

    return totalBonus; 
}

private static String getWinnerName(ScoreSheet scoreSheet, List<Player> players) {
    int highestScore = Integer.MIN_VALUE;

    for (int i = 0; i < players.size(); i++) {
        highestScore = Math.max(highestScore, scoreSheet.getFinalScore(i));
    }

    String winnerName = "";
    for (int i = 0; i < players.size(); i++) {
        if (scoreSheet.getFinalScore(i) == highestScore) {
            if (!winnerName.isEmpty()) {
                winnerName += " and ";
            }
            winnerName += players.get(i).getName();
        }
    }

    return winnerName;
}
}
