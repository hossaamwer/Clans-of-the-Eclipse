package game.units;

import game.enums.UnitType;

public class Overlord extends SpecialUnit {
    public Overlord() {
        super(UnitType.OVERLORD);
    }

    public String toString() {
        return "OVERLORD";
    }
}
