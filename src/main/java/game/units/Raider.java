package game.units;

import game.enums.UnitType;

public class Raider extends SpecialUnit {
    public Raider() {
        super(UnitType.RAIDER);
    }

    public String toString() {
        return "RAIDER";
    }
}
