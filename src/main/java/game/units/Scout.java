package game.units;

import game.enums.UnitType;

public class Scout extends SpecialUnit {
    public Scout() {
        super(UnitType.SCOUT);
    }

    public String toString() {
        return "SCOUT";
    }
}
