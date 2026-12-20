package game.model;

import java.util.List;

import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class Battle {
    List<PlayedUnit> playedUnits;
}
