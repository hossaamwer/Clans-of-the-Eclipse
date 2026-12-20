package game.ai;

import java.util.List;
import java.util.Random;

import game.model.GameStatus;
import game.units.Unit;

public class RandomAIEngine {

    private final Random random = new Random();

    public Unit findBestMove(GameStatus status) {
        State randomState = getRandomState(status);
        return randomState != null ? randomState.getUnitPlayed() : null;
    }

    public String findBestIdentity(GameStatus status) {
        State randomState = getRandomState(status);
        return randomState != null ? randomState.getDeclaredIdentity() : null;
    }

    public int findBestProphecy(GameStatus status) {
        State randomState = getRandomState(status);
        return randomState != null ? randomState.getProphecy() : 0;
    }

    private State getRandomState(GameStatus status) {
        int rootPlayer = status.getCurrentPlayerIdx();
        State state = State.builder()
                .status(status)
                .playerIndex(rootPlayer)
                .rootPlayerIndex(rootPlayer)
                .possiblePlayerHands(State.initialPossiblePlayerHands(status, rootPlayer))
                .build();
        
        List<State> possibleStates = state.getAllPossibleStates();
        if (possibleStates == null || possibleStates.isEmpty()) {
            return null;
        }
        return possibleStates.get(random.nextInt(possibleStates.size()));
    }
}
