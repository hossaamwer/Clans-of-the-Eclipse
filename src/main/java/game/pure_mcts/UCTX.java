package game.pure_mcts;

import java.util.Collections;
import java.util.Comparator;

public class UCTX {
    public static double uctValue(int totalVisit, double nodeWinScore, int nodeVisit) {
        if (nodeVisit == 0) {
            return Integer.MAX_VALUE;
        }
        return (nodeWinScore / (double) nodeVisit)
                + Math.sqrt(0.7) * Math.sqrt(Math.log(totalVisit) / (double) nodeVisit);
    }

    static NodeX findBestNodeWithUCT(NodeX node) {
        int parentVisit = node.getState().getVisitCount();
        // gets the node with the highest UCT value
        return Collections.max(
                node.getChildren(),
                Comparator.comparing(
                        c -> uctValue(parentVisit, c.getState().getWinScore(), c.getState().getVisitCount())));
    }
}