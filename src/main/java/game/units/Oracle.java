package game.units;

import game.enums.UnitType;

public class Oracle extends SpecialUnit {
    public Oracle() {
        super(UnitType.ORACLE);
    }

    public String toString() {
        return "ORACLE";
    }
}
