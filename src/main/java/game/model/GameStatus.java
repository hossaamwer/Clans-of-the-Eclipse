package game.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

import game.enums.Clan;
import game.enums.RoundPhase;
import game.units.Unit;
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
public class GameStatus implements Serializable{
    @Builder.Default
    Clan currentClan = null;

    int roundNumber;
    int battleNumber;
    RoundPhase roundPhase;

    @Builder.Default
    int currentPlayerIdx = -1;

    @Builder.Default
    int previousRoundStarterIdx = -1;

    @Builder.Default
    List<Player> players = new ArrayList<>();

    @Builder.Default
    int[] isAIPlayers = new int[GameConfig.getGamePlayers()];

    @Builder.Default
    List<List<Unit>> playerHands = new ArrayList<>();

    @Builder.Default
    List<Integer> playerProphecies = new ArrayList<>();

    @Builder.Default
    List<Integer> playerWins = new ArrayList<>();

    @Builder.Default
    List<Unit> playedUnits = new ArrayList<>();

    @Builder.Default
    List<BattleRecord> battleRecords = new ArrayList<>();
    ScoreSheet scoreSheet;

    public Player getCurrentPlayer() {
        return players.get(currentPlayerIdx);
    }


}
