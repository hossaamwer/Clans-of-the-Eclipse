package game.pure_mcts;

import java.util.List;

import game.model.GameStatus;
import game.units.Unit;

public class MCTSEngineX {

    private static final int ITERATIONS = 1000;

    // phase 1: Selection
    private NodeX select(NodeX node) {
        // if no children
        if (node.getState().isLeaf())
            return node;

        // if already has all children
        if (!node.isFullyExpanded())
            return node;

        // pick the best child down the tree
        return select(UCTX.findBestNodeWithUCT(node));
    }

    // phase 2: Expansion
    private NodeX expand(NodeX node) {
        if (node.getState().isLeaf())
            return node;

        List<StateX> possibleStates = node.getState().getAllPossibleStates();
        int expandedCount = node.getChildren().size();

        // if fully expanded return node
        if (expandedCount >= possibleStates.size())
            return node;

        // add new state
        node.setPossibleStatesSize(possibleStates.size());
        NodeX child = NodeX.builder()
                .state(possibleStates.get(expandedCount))
                .parent(node)
                .build();

        node.getChildren().add(child);
        return child;
    }

    // phase 4: backpropagate (update tree values)
    private void backpropagate(NodeX node, int rootPlayer, GameStatus status, int winner) {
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

    private NodeX runMCTS(GameStatus status) {
        int rootPlayer = status.getCurrentPlayerIdx();
        StateX state = StateX.builder()
                .status(status)
                .playerIndex(rootPlayer)
                .visitCount(0)
                .winScore(0)
                .build();

        NodeX root = NodeX.builder()
                .state(state)
                .build();

        for (int i = 0; i < ITERATIONS; i++) {
            NodeX selected = select(root);
            NodeX expanded = expand(selected);
            GameStatus resultStatus = expanded.getState().playRandom();
            int winner = StateX.determineWinner(resultStatus);
            backpropagate(expanded, rootPlayer, resultStatus, winner);
        }
        return root.getChildWithMaxVisits();
    }
}
