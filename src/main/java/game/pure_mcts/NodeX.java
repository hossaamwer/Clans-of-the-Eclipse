package game.pure_mcts;

import java.util.ArrayList;
import java.util.List;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@Builder
public class NodeX {
    StateX state;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    NodeX parent;

    @Builder.Default
    List<NodeX> children = new ArrayList<>();

    @Builder.Default
    private int possibleStatesSize = -1;

    public NodeX getChildWithMaxVisits() {
        if (children.isEmpty())
            return null;

        int maxVisitCount = 0;
        for (NodeX child : children) {
            maxVisitCount = Math.max(maxVisitCount, child.getState().getVisitCount());
        }

        for (NodeX child : children) {
            if (maxVisitCount == child.getState().getVisitCount())
                return child;
        }
        return null;
    }

    public boolean isFullyExpanded() {
        if (possibleStatesSize == -1)
            possibleStatesSize = state.getAllPossibleStates().size();
        return children.size() == possibleStatesSize;
    }
}