package game.units;

import java.io.Serializable;

import game.enums.UnitType;

public abstract class Unit implements Serializable {
    private UnitType unitType;

    public Unit(UnitType unitType) {
        this.unitType = unitType;
    }

    public UnitType getUnitType() {
        return unitType;
    }
}
