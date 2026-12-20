package game.engine;

import java.util.ArrayList;
import java.util.List;

import game.enums.Clan;
import game.enums.UnitType;
import game.exceptions.BattleResolutionException;
import game.model.Battle;
import game.model.BattleRecord;
import game.model.PlayedUnit;
import game.model.Player;
import game.units.ClanUnit;
import game.units.KingUnit;
import game.units.Shapeshifter;
import game.units.Unit;
import game.utils.GameConfig;

public class BattleResolver {
    public BattleRecord resolve(Battle battle) {
        if (hasLeviathan(battle)) {
            return resolveLeviathan(battle);
        }

        List<PlayedUnit> units = battle.getPlayedUnits();

        if (isOracleVsOverlord(units)) {
            Player winner = getPlayerByType(units, UnitType.ORACLE);
            return BattleRecord.builder()
                    .winner(winner)
                    .oracleDefeatOverlord(true)
                    .capturedEnemyKingClans(getCapturedKingClans(units, winner))
                    .build();
        }

        if (isOverlordVsRaider(units)) {
            Player winner = getPlayerByType(units, UnitType.OVERLORD);
            return BattleRecord.builder()
                    .winner(winner)
                    .overlordDefeatRaider(true)
                    .capturedEnemyKingClans(getCapturedKingClans(units, winner))
                    .build();
        }

        List<PlayedUnit> lowestHierarchyUnits = findLowestHierarchy(units);

        if (lowestHierarchyUnits.size() == 1) {
            Player winner = lowestHierarchyUnits.get(0).getPlayer();
            return BattleRecord.builder()
                    .winner(winner)
                    .capturedEnemyKingClans(getCapturedKingClans(units, winner))
                    .build();
        }

        Player winner = resolveTie(lowestHierarchyUnits, units);

        return BattleRecord.builder()
                .winner(winner)
                .capturedEnemyKingClans(getCapturedKingClans(units, winner))
                .build();
    }

    private boolean hasLeviathan(Battle battle) {
        for (PlayedUnit unit : battle.getPlayedUnits()) {
            if (unit.getUnit().getUnitType() == UnitType.LEVIATHAN)
                return true;
        }
        return false;
    }

    // Leviathan destroyes battle
    private BattleRecord resolveLeviathan(Battle battle) {
        return BattleRecord.builder()
                .battleDestroyed(true)
                .build();
    }

    private List<PlayedUnit> findLowestHierarchy(List<PlayedUnit> units) {
        int minHierarchy = Integer.MAX_VALUE;
        for (PlayedUnit unit : units) {
            int hierarchy = getHierarchy(unit.getUnit());

            if (hierarchy == -1)
                throw new BattleResolutionException("Unit type does not exist");

            minHierarchy = Math.min(minHierarchy, hierarchy);
        }

        List<PlayedUnit> equalHierarchy = new ArrayList<>();

        for (PlayedUnit unit : units) {
            int hierarchy = getHierarchy(unit.getUnit());

            if (hierarchy == minHierarchy)
                equalHierarchy.add(unit);

        }

        return equalHierarchy;
    }

    private Player resolveTie(List<PlayedUnit> lowestHierarchyUnits, List<PlayedUnit> allUnits) {
        for (PlayedUnit unit : lowestHierarchyUnits) {
            if (unit.getUnit().getUnitType() == UnitType.SHADOW)
                return resolveShadow(lowestHierarchyUnits);
        }

        for (PlayedUnit unit : lowestHierarchyUnits) {
            if (unit.getUnit().getUnitType() == UnitType.CLAN_UNIT)
                return resolveClanUnits(lowestHierarchyUnits, allUnits);
        }

        // Oracle, Raider, Scout, King, first wins
        return lowestHierarchyUnits.get(0).getPlayer();
    }

    private Player resolveShadow(List<PlayedUnit> shadowUnits) {
        // King beats clan unit (there can be multiple kings if changed)
        List<PlayedUnit> shadowKings = new ArrayList<>();

        for (PlayedUnit unit : shadowUnits) {
            if (unit.getUnit() instanceof KingUnit)
                shadowKings.add(unit);
        }

        // if multiple shadow kings first one always wins
        if (!shadowKings.isEmpty()) {
            return shadowKings.get(0).getPlayer();
        }

        // All shadow clan units, get highest power
        int highestPower = 0;
        for (PlayedUnit unit : shadowUnits) {
            highestPower = Math.max(highestPower, ((ClanUnit) unit.getUnit()).getPower());
        }

        for (PlayedUnit unit : shadowUnits) {
            if (((ClanUnit) unit.getUnit()).getPower() == highestPower)
                return unit.getPlayer();
        }

        return null;
    }

    private Player resolveClanUnits(List<PlayedUnit> lowestHierarchyUnits, List<PlayedUnit> allUnits) {
        Clan battleClan = null;
        for (PlayedUnit unit : allUnits) {
            if (unit.getUnit().getUnitType() == UnitType.CLAN_UNIT) {
                battleClan = ((ClanUnit) unit.getUnit()).getClan();
                break;
            }
        }

        List<PlayedUnit> matchingBattleClan = new ArrayList<>();

        for (PlayedUnit unit : lowestHierarchyUnits) {
            if (isBattleClanUnit(unit.getUnit(), battleClan))
                matchingBattleClan.add(unit);
        }

        // Only one mathces battle clan
        if (matchingBattleClan.size() == 1)
            return matchingBattleClan.get(0).getPlayer();

        // Zero match the battle clan
        if (matchingBattleClan.isEmpty())
            return lowestHierarchyUnits.get(0).getPlayer();

        // More than two match so get highest power
        int highestPower = 0;
        for (PlayedUnit unit : matchingBattleClan) {
            highestPower = Math.max(highestPower, ((ClanUnit) unit.getUnit()).getPower());
        }

        for (PlayedUnit unit : matchingBattleClan) {
            if (((ClanUnit) unit.getUnit()).getPower() == highestPower)
                return unit.getPlayer();
        }

        return null;
    }

    private boolean isOracleVsOverlord(List<PlayedUnit> units) {
        boolean oracleExists = false;
        boolean overlordExists = false;

        for (PlayedUnit unit : units) {
            if (unit.getUnit().getUnitType() == UnitType.ORACLE)
                oracleExists = true;
            if (unit.getUnit().getUnitType() == UnitType.OVERLORD)
                overlordExists = true;
        }

        return overlordExists && oracleExists;
    }

    private boolean isOverlordVsRaider(List<PlayedUnit> units) {
        boolean overlordExists = false;
        boolean raiderExists = false;

        for (PlayedUnit unit : units) {
            if (unit.getUnit().getUnitType() == UnitType.OVERLORD)
                overlordExists = true;
            if (isRaider(unit.getUnit()))
                raiderExists = true;
        }

        return overlordExists && raiderExists;
    }

    // HELPERS

    // gets the hierarchy of unit from game config based on UnitType
    private int getHierarchy(Unit unit) {
        if (unit.getUnitType() == UnitType.SHAPESHIFTER) {
            Shapeshifter shapeshifter = (Shapeshifter) unit;
            if (shapeshifter.getDeclaredIdentity() != null)
                return GameConfig.getBattleHierarchyRank(shapeshifter.getDeclaredIdentity());
        }
        return GameConfig.getBattleHierarchyRank(unit.getUnitType().name());
    }

    // Checks if the opponent of the winner played a King.
    // Used to determine if capturedEnemyKingClan bonus should be awarded.
    private List<Clan> getCapturedKingClans(List<PlayedUnit> units, Player winner) {
        List<Clan> capturedClans = new ArrayList<>();

        for (PlayedUnit unit : units) {
            if (!unit.getPlayer().equals(winner) && unit.getUnit() instanceof KingUnit) {
                capturedClans.add(((KingUnit) unit.getUnit()).getClan());
            }
        }

        return capturedClans;
    }

    // Checks if a unit a unit is a raider,
    // Checks shapeshifter identity for being a raider
    private boolean isRaider(Unit unit) {
        if (unit.getUnitType() == UnitType.RAIDER)
            return true;
        if (unit.getUnitType() == UnitType.SHAPESHIFTER)
            return ((Shapeshifter) unit).getDeclaredIdentity().equals("RAIDER");
        return false;
    }

    // Checks if a unit belongs to the given battle clan.
    // Handles both ClanUnit and KingUnit.
    private static boolean isBattleClanUnit(Unit unit, Clan battleClan) {
        if (unit instanceof ClanUnit)
            return ((ClanUnit) unit).getClan() == battleClan;
        if (unit instanceof KingUnit)
            return ((KingUnit) unit).getClan() == battleClan;
        return false;
    }

    // gets a player that has this specific unit type
    private Player getPlayerByType(List<PlayedUnit> units, UnitType type) {
        for (PlayedUnit unit : units) {
            if (unit.getUnit().getUnitType() == type)
                return unit.getPlayer();
        }
        throw new BattleResolutionException("Unit type not found: " + type);
    }
}
