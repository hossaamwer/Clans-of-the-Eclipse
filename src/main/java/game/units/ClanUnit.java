package game.units;

import game.enums.Clan;
import game.enums.UnitType;

public class ClanUnit extends Unit {
    private Clan clan;
    private int power;

    public ClanUnit(UnitType unitType, Clan clan, int power) {
        super(unitType);
        this.clan = clan;
        this.power = power;
    }

    public Clan getClan() {
        return clan;
    }

    public int getPower() {
        return power;
    }

    public String toString() {
        return clan + " UNIT | POWER: " + power;
    }
}
