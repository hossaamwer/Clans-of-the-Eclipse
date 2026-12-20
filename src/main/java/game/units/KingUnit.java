package game.units;

import game.enums.Clan;
import game.enums.UnitType;

public class KingUnit extends Unit {
    private Clan clan;

    public KingUnit(UnitType unitType, Clan clan) {
        super(unitType);
        this.clan = clan;
    }

    public Clan getClan() {
        return clan;
    }

    public String toString() {
        return clan + " KING";
    }
}
