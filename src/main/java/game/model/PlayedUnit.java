package game.model;

import game.units.Unit;
import lombok.Value;

@Value
public class PlayedUnit {
    Unit unit;
    Player player;

    public PlayedUnit(Player player, Unit unit) {
        this.player = player;
        this.unit = unit;
    }
}
