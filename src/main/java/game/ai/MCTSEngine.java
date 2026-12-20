package game.ai;

import java.util.List;

import game.model.GameStatus;
import game.units.Unit;

public class MCTSEngine {

    private static final int ITERATIONS = 1000;

    // phase 1: Selection
    private Node select(Node node) {
        // if no children
        if (node.getState().isLeaf())
            return node;

        // if already has all children
        if (!node.isFullyExpanded())
            return node;

        // pick the best child down the tree
        return select(UCT.findBestNodeWithUCT(node));
    }

    // phase 2: Expansion
    private Node expand(Node node) {
        if (node.getState().isLeaf())
            return node;

        List<State> possibleStates = node.getState().getAllPossibleStates();
        int expandedCount = node.getChildren().size();

        // if fully expanded return node
        if (expandedCount >= possibleStates.size())
            return node;

        // add new state
        node.setPossibleStatesSize(possibleStates.size());
        Node child = Node.builder()
                .state(possibleStates.get(expandedCount))
                .parent(node)
                .build();

        node.getChildren().add(child);
        return child;
    }

    // phase 4: backpropagate (update tree values)
    private void backpropagate(Node node, int rootPlayer, GameStatus status, int winner) {
        if (node == null)
            return;

        node.getState().incrementVisit();

        double maxPossible = 1000;
        double reward = status.getScoreSheet().getFinalScore(rootPlayer) / maxPossible;
        if (rootPlayer == winner)
            node.getState().addScore(reward);

        backpropagate(node.getParent(), rootPlayer, status, winner);
    }

    public Unit findBestMove(GameStatus status) {
        return runMCTS(status).getState().getUnitPlayed();
    }

    public String findBestIdentity(GameStatus status) {
        return runMCTS(status).getState().getDeclaredIdentity();
    }

    public int findBestProphecy(GameStatus status) {
        return runMCTS(status).getState().getProphecy();
    }

    private Node runMCTS(GameStatus status) {
        int rootPlayer = status.getCurrentPlayerIdx();
        State state = State.builder()
                .status(status)
                .playerIndex(rootPlayer)
                .rootPlayerIndex(rootPlayer)
                .possiblePlayerHands(State.initialPossiblePlayerHands(status, rootPlayer))
                .visitCount(0)
                .winScore(0)
                .build();

        Node root = Node.builder()
                .state(state)
                .build();

        for (int i = 0; i < ITERATIONS; i++) {
            Node selected = select(root);
            Node expanded = expand(selected);
            GameStatus resultStatus = expanded.getState().playRandom();
            int winner = State.determineWinner(resultStatus);
            backpropagate(expanded, rootPlayer, resultStatus, winner);
        }
        return root.getChildWithMaxVisits();
    }
}