package game.engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.util.ArrayList;
import java.util.List;

import org.junit.Test;

import game.enums.RoundPhase;
import game.model.GameStatus;
import game.model.Player;
import game.model.ScoreSheet;
import game.units.Scout;
import game.units.Shapeshifter;
import game.units.Unit;

public class RoundManagerTest {

    @Test
    public void testPredeclaredShapeshifterSkipsDeclarationPhase() {
        RoundManager roundManager = new RoundManager();
        Player playerOne = new Player("Player One", 0);
        Player playerTwo = new Player("Player Two", 1);
        Shapeshifter shapeshifter = new Shapeshifter();
        shapeshifter.setDeclaredIdentity("RAIDER");
        Scout scout = new Scout();

        GameStatus state = GameStatus.builder()
                .roundNumber(1)
                .battleNumber(1)
                .roundPhase(RoundPhase.PLAY_UNIT)
                .currentPlayerIdx(0)
                .previousRoundStarterIdx(0)
                .players(List.of(playerOne, playerTwo))
                .playerHands(List.of(new ArrayList<>(List.of(shapeshifter)), new ArrayList<>(List.of(scout))))
                .playerWins(new ArrayList<>(List.of(0, 0)))
                .playedUnits(emptyPlayedUnits())
                .scoreSheet(new ScoreSheet())
                .build();

        GameStatus nextState = roundManager.playUnit(state, shapeshifter);

        assertEquals(RoundPhase.PLAY_UNIT, nextState.getRoundPhase());
        assertEquals(1, nextState.getCurrentPlayerIdx());
        assertSame(shapeshifter, nextState.getPlayedUnits().get(0));
    }

    @Test
    public void testUndeclaredShapeshifterStillRequiresDeclarationPhase() {
        RoundManager roundManager = new RoundManager();
        Player playerOne = new Player("Player One", 0);
        Player playerTwo = new Player("Player Two", 1);
        Shapeshifter shapeshifter = new Shapeshifter();
        Scout scout = new Scout();

        GameStatus state = GameStatus.builder()
                .roundNumber(1)
                .battleNumber(1)
                .roundPhase(RoundPhase.PLAY_UNIT)
                .currentPlayerIdx(0)
                .previousRoundStarterIdx(0)
                .players(List.of(playerOne, playerTwo))
                .playerHands(List.of(new ArrayList<>(List.of(shapeshifter)), new ArrayList<>(List.of(scout))))
                .playerWins(new ArrayList<>(List.of(0, 0)))
                .playedUnits(emptyPlayedUnits())
                .scoreSheet(new ScoreSheet())
                .build();

        GameStatus nextState = roundManager.playUnit(state, shapeshifter);

        assertEquals(RoundPhase.DECLARE_SHAPESHIFTER_IDENTITY, nextState.getRoundPhase());
        assertEquals(0, nextState.getCurrentPlayerIdx());
        assertSame(shapeshifter, nextState.getPlayedUnits().get(0));
    }

    @Test
    public void testShapeshifterIdentityResetsAfterBattle() {
        RoundManager roundManager = new RoundManager();
        Player playerOne = new Player("Player One", 0);
        Player playerTwo = new Player("Player Two", 1);
        Shapeshifter shapeshifter = new Shapeshifter();
        shapeshifter.setDeclaredIdentity("RAIDER");
        Scout scout = new Scout();

        List<Unit> playerOneHand = new ArrayList<>(List.of(shapeshifter));
        List<Unit> playerTwoHand = new ArrayList<>(List.of(scout));

        GameStatus state = GameStatus.builder()
                .roundNumber(2)
                .battleNumber(1)
                .roundPhase(RoundPhase.BATTLE)
                .currentPlayerIdx(0)
                .previousRoundStarterIdx(0)
                .players(List.of(playerOne, playerTwo))
                .playerHands(List.of(playerOneHand, playerTwoHand))
                .playerWins(new ArrayList<>(List.of(0, 0)))
                .playedUnits(new ArrayList<>(List.of(shapeshifter, scout)))
                .scoreSheet(new ScoreSheet())
                .build();

        roundManager.battle(state);

        assertNull(shapeshifter.getDeclaredIdentity());
    }

    private List<Unit> emptyPlayedUnits() {
        List<Unit> playedUnits = new ArrayList<>();
        playedUnits.add(null);
        playedUnits.add(null);
        return playedUnits;
    }
}
