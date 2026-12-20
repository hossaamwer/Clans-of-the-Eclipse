package game.ai;

import java.util.ArrayList;
import java.util.List;

import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.ToString;

@Data
@Builder
public class Node {
    State state;

    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    Node parent;

    @Builder.Default
    List<Node> children = new ArrayList<>();

    @Builder.Default
    private int possibleStatesSize = -1;

    public Node getChildWithMaxVisits() {
        if (children.isEmpty())
            return null;

        int maxVisitCount = 0;
        for (Node child : children) {
            maxVisitCount = Math.max(maxVisitCount, child.getState().getVisitCount());
        }

        for (Node child : children) {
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