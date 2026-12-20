package game.utils;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import game.enums.Clan;
import game.enums.UnitType;
import game.units.ClanUnit;
import game.units.KingUnit;
import game.units.Leviathan;
import game.units.Oracle;
import game.units.Overlord;
import game.units.Raider;
import game.units.Scout;
import game.units.Shapeshifter;
import game.units.Unit;

public class UnitFactory {

    private static void addSpecial(List<Unit> units) {

        for (int i = 0; i < GameConfig.getUnitCount("overlord"); i++)
            units.add(new Overlord());

        for (int i = 0; i < GameConfig.getUnitCount("oracle"); i++)
            units.add(new Oracle());

        for (int i = 0; i < GameConfig.getUnitCount("raider"); i++)
            units.add(new Raider());

        for (int i = 0; i < GameConfig.getUnitCount("scout"); i++)
            units.add(new Scout());

        for (int i = 0; i < GameConfig.getUnitCount("shapeshifter"); i++)
            units.add(new Shapeshifter());

        for (int i = 0; i < GameConfig.getUnitCount("leviathan"); i++)
            units.add(new Leviathan());

    }

    private static void addKings(List<Unit> units, String clanName, Clan clan) {
        UnitType kingType = clan == Clan.SHADOW ? UnitType.SHADOW : UnitType.CLAN_KING;
        for (int i = 0; i < GameConfig.getUnitCount(clanName, "king"); i++)
            units.add(new KingUnit(kingType, clan));

    }

    private static void addUnits(List<Unit> units, String clanName, Clan clan) {
        UnitType unitType = clan == Clan.SHADOW ? UnitType.SHADOW : UnitType.CLAN_UNIT;
        Map<Integer, Integer> clanUnits = GameConfig.getUnits(clanName);
        for (Integer power : clanUnits.keySet())
            for (int i = 0; i < clanUnits.get(power); i++)
                units.add(new ClanUnit(unitType, clan, power));
    }

    public static List<Unit> initializeUnits() {
        List<Unit> units = new ArrayList<>();

        addSpecial(units);

        for (Clan clan : Clan.values()) {
            String clanName = clan.name().toLowerCase();
            addKings(units, clanName, clan);
            addUnits(units, clanName, clan);
        }

        return units;
    }
}
