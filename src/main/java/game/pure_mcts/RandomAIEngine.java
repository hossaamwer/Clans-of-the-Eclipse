package game.pure_mcts;

import java.util.List;
import java.util.Random;

import game.model.GameStatus;
import game.units.Unit;

public class RandomAIEngine {

    private final Random random = new Random();

    public Unit findBestMove(GameStatus status) {
        StateX randomState = getRandomState(status);
        return randomState != null ? randomState.getUnitPlayed() : null;
    }

    public String findBestIdentity(GameStatus status) {
        StateX randomState = getRandomState(status);
        return randomState != null ? randomState.getDeclaredIdentity() : null;
    }

    public int findBestProphecy(GameStatus status) {
        StateX randomState = getRandomState(status);
        return randomState != null ? randomState.getProphecy() : 0;
    }

    private StateX getRandomState(GameStatus status) {
        int rootPlayer = status.getCurrentPlayerIdx();
        StateX state = StateX.builder()
                .status(status)
                .playerIndex(rootPlayer)
                .build();

        List<StateX> possibleStates = state.getAllPossibleStates();
        if (possibleStates == null || possibleStates.isEmpty()) {
            return null;
        }
        return possibleStates.get(random.nextInt(possibleStates.size()));
    }
}
