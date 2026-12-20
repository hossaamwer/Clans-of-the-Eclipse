package game.engine;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

import java.util.List;

import org.junit.Test;

import game.enums.Clan;
import game.enums.UnitType;
import game.exceptions.InvalidShapeshifterIdentityException;
import game.model.Battle;
import game.model.BattleRecord;
import game.model.PlayedUnit;
import game.model.Player;
import game.units.ClanUnit;
import game.units.KingUnit;
import game.units.Leviathan;
import game.units.Oracle;
import game.units.Overlord;
import game.units.Raider;
import game.units.Scout;
import game.units.Shapeshifter;

public class BattleResolverTest {
    Player playerOne = new Player("Player One");
    Player playerTwo = new Player("Player Two");
    Player playerThree = new Player("Player Three");
    Player playerFour = new Player("Player Four");

    BattleResolver battleResolver = new BattleResolver();

    private Battle battle(PlayedUnit... units) {
        return Battle.builder().playedUnits(List.of(units)).build();
    }

    @Test
    public void testLeviathanBattleDestroyed() {
        PlayedUnit first = new PlayedUnit(playerOne, new Overlord());
        PlayedUnit second = new PlayedUnit(playerTwo, new Leviathan());

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertNull(record.getWinner());
        assertTrue(record.isBattleDestroyed());
        assertNull(record.getCapturedEnemyKingClans());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testOverlordDefeatRaider() {
        PlayedUnit first = new PlayedUnit(playerOne, new Overlord());
        PlayedUnit second = new PlayedUnit(playerTwo, new Raider());

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertTrue(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testOracleBeatsOverlord() {
        PlayedUnit first = new PlayedUnit(playerOne, new Overlord());
        PlayedUnit second = new PlayedUnit(playerTwo, new Oracle());

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerTwo, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertTrue(record.isOracleDefeatOverlord());
    }

    @Test
    public void testOverlordDefeatsClanUnit() {
        PlayedUnit first = new PlayedUnit(playerOne, new Overlord());
        PlayedUnit second = new PlayedUnit(playerTwo, new ClanUnit(UnitType.SHADOW, Clan.SHADOW, 10));

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testOverlordDefeatsKingUnit() {
        PlayedUnit first = new PlayedUnit(playerOne, new Overlord());
        PlayedUnit second = new PlayedUnit(playerTwo, new KingUnit(UnitType.SHADOW, Clan.SHADOW));

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().contains(Clan.SHADOW));
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testOverlordDefeatsScout() {
        PlayedUnit first = new PlayedUnit(playerOne, new Overlord());
        PlayedUnit second = new PlayedUnit(playerTwo, new Scout());

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testFirstRaiderWins() {
        PlayedUnit first = new PlayedUnit(playerOne, new Raider());
        PlayedUnit second = new PlayedUnit(playerTwo, new Raider());

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testRaiderDefeatsOracle() {
        PlayedUnit first = new PlayedUnit(playerOne, new Raider());
        PlayedUnit second = new PlayedUnit(playerTwo, new Oracle());

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testRaiderDefeatsClanUnit() {
        PlayedUnit first = new PlayedUnit(playerOne, new Raider());
        PlayedUnit second = new PlayedUnit(playerTwo, new ClanUnit(UnitType.SHADOW, Clan.SHADOW, 10));

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testRaiderDefeatsKingUnit() {
        PlayedUnit first = new PlayedUnit(playerOne, new Raider());
        PlayedUnit second = new PlayedUnit(playerTwo, new KingUnit(UnitType.SHADOW, Clan.SHADOW));

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().contains(Clan.SHADOW));
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testRaiderDefeatsScout() {
        PlayedUnit first = new PlayedUnit(playerOne, new Raider());
        PlayedUnit second = new PlayedUnit(playerTwo, new Scout());

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testFirstOracleWins() {
        PlayedUnit first = new PlayedUnit(playerOne, new Oracle());
        PlayedUnit second = new PlayedUnit(playerTwo, new Oracle());

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testOracleDefeatsClanUnit() {
        PlayedUnit first = new PlayedUnit(playerOne, new Oracle());
        PlayedUnit second = new PlayedUnit(playerTwo, new ClanUnit(UnitType.SHADOW, Clan.SHADOW, 10));

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testOracleDefeatsKingUnit() {
        PlayedUnit first = new PlayedUnit(playerOne, new Oracle());
        PlayedUnit second = new PlayedUnit(playerTwo, new KingUnit(UnitType.SHADOW, Clan.SHADOW));

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().contains(Clan.SHADOW));
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testOracleDefeatsScout() {
        PlayedUnit first = new PlayedUnit(playerOne, new Oracle());
        PlayedUnit second = new PlayedUnit(playerTwo, new Scout());

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testShadowKingDefeatsFireKing() {
        PlayedUnit first = new PlayedUnit(playerOne, new KingUnit(UnitType.SHADOW, Clan.SHADOW));
        PlayedUnit second = new PlayedUnit(playerTwo, new KingUnit(UnitType.CLAN_KING, Clan.FIRE));

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().contains(Clan.FIRE));
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testShadowKingDefeatsClanUnit() {
        PlayedUnit first = new PlayedUnit(playerOne, new KingUnit(UnitType.SHADOW, Clan.SHADOW));
        PlayedUnit second = new PlayedUnit(playerTwo, new ClanUnit(UnitType.SHADOW, Clan.SHADOW, 10));

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testShadowKingDefeatsScout() {
        PlayedUnit first = new PlayedUnit(playerOne, new KingUnit(UnitType.SHADOW, Clan.SHADOW));
        PlayedUnit second = new PlayedUnit(playerTwo, new Scout());

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testFirstFireKingWinsOverWaterKing() {
        PlayedUnit first = new PlayedUnit(playerOne, new KingUnit(UnitType.CLAN_KING, Clan.FIRE));
        PlayedUnit second = new PlayedUnit(playerTwo, new KingUnit(UnitType.CLAN_KING, Clan.WATER));

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().contains(Clan.WATER));
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testFireKingDefeatsClanUnit() {
        PlayedUnit first = new PlayedUnit(playerOne, new KingUnit(UnitType.CLAN_KING, Clan.FIRE));
        PlayedUnit second = new PlayedUnit(playerTwo, new ClanUnit(UnitType.CLAN_UNIT, Clan.WATER, 10));

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testShadowClanUnitDefeatsFireKing() {
        PlayedUnit first = new PlayedUnit(playerOne, new ClanUnit(UnitType.SHADOW, Clan.SHADOW, 10));
        PlayedUnit second = new PlayedUnit(playerTwo, new KingUnit(UnitType.CLAN_KING, Clan.FIRE));

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().contains(Clan.FIRE));
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testShadowClanUnitDefeatsClanUnit() {
        PlayedUnit first = new PlayedUnit(playerOne, new ClanUnit(UnitType.SHADOW, Clan.SHADOW, 10));
        PlayedUnit second = new PlayedUnit(playerTwo, new ClanUnit(UnitType.CLAN_UNIT, Clan.WATER, 8));

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testShadowClanUnitDefeatsScout() {
        PlayedUnit first = new PlayedUnit(playerOne, new ClanUnit(UnitType.SHADOW, Clan.SHADOW, 10));
        PlayedUnit second = new PlayedUnit(playerTwo, new Scout());

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testFireUnitWinsOverWaterUnit() {
        PlayedUnit first = new PlayedUnit(playerOne, new ClanUnit(UnitType.CLAN_UNIT, Clan.FIRE, 10));
        PlayedUnit second = new PlayedUnit(playerTwo, new ClanUnit(UnitType.CLAN_UNIT, Clan.WATER, 12));

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testClanUnitDefeatsScout() {
        PlayedUnit first = new PlayedUnit(playerOne, new ClanUnit(UnitType.CLAN_UNIT, Clan.EARTH, 4));
        PlayedUnit second = new PlayedUnit(playerTwo, new Scout());

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testFirstScoutWins() {
        PlayedUnit first = new PlayedUnit(playerOne, new Scout());
        PlayedUnit second = new PlayedUnit(playerTwo, new Scout());

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testOverlordDefeatShapeshifterAsRaider() {
        Shapeshifter shapeshifter = new Shapeshifter();
        shapeshifter.setDeclaredIdentity("RAIDER");

        PlayedUnit first = new PlayedUnit(playerOne, new Overlord());
        PlayedUnit second = new PlayedUnit(playerTwo, shapeshifter);

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertTrue(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testShapeshifterAsRaiderVsRaider() {
        Shapeshifter shapeshifter = new Shapeshifter();
        shapeshifter.setDeclaredIdentity("RAIDER");

        PlayedUnit first = new PlayedUnit(playerOne, shapeshifter);
        PlayedUnit second = new PlayedUnit(playerTwo, new Raider());

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testShapeshifterAsScoutVsScout() {
        Shapeshifter shapeshifter = new Shapeshifter();
        shapeshifter.setDeclaredIdentity("SCOUT");

        PlayedUnit first = new PlayedUnit(playerOne, shapeshifter);
        PlayedUnit second = new PlayedUnit(playerTwo, new Scout());

        BattleRecord record = battleResolver.resolve(battle(first, second));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    // Multi-player scenarios

    @Test
    public void testOracleWinsOverlordRaiderThreeWay() {
        PlayedUnit first = new PlayedUnit(playerOne, new Overlord());
        PlayedUnit second = new PlayedUnit(playerTwo, new Oracle());
        PlayedUnit third = new PlayedUnit(playerThree, new Raider());

        BattleRecord record = battleResolver.resolve(battle(first, second, third));

        assertEquals(playerTwo, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertTrue(record.isOracleDefeatOverlord());
    }

    @Test
    public void testOracleWinsFourWayWithOverlord() {
        PlayedUnit first = new PlayedUnit(playerOne, new Overlord());
        PlayedUnit second = new PlayedUnit(playerTwo, new Oracle());
        PlayedUnit third = new PlayedUnit(playerThree, new Raider());
        PlayedUnit fourth = new PlayedUnit(playerFour, new Scout());

        BattleRecord record = battleResolver.resolve(battle(first, second, third, fourth));

        assertEquals(playerTwo, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertTrue(record.isOracleDefeatOverlord());
    }

    @Test
    public void testFirstOracleWinsTwoOraclesOneOverlord() {
        PlayedUnit first = new PlayedUnit(playerOne, new Oracle());
        PlayedUnit second = new PlayedUnit(playerTwo, new Overlord());
        PlayedUnit third = new PlayedUnit(playerThree, new Oracle());

        BattleRecord record = battleResolver.resolve(battle(first, second, third));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertTrue(record.isOracleDefeatOverlord());
    }

    @Test
    public void testFirstOverlordWinsTwoOverlordsOneRaider() {
        PlayedUnit first = new PlayedUnit(playerOne, new Overlord());
        PlayedUnit second = new PlayedUnit(playerTwo, new Overlord());
        PlayedUnit third = new PlayedUnit(playerThree, new Raider());

        BattleRecord record = battleResolver.resolve(battle(first, second, third));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertTrue(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testOverlordDefeatsTwoRaiders() {
        PlayedUnit first = new PlayedUnit(playerOne, new Overlord());
        PlayedUnit second = new PlayedUnit(playerTwo, new Raider());
        PlayedUnit third = new PlayedUnit(playerThree, new Raider());

        BattleRecord record = battleResolver.resolve(battle(first, second, third));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertTrue(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testShadowKingCapturesBothFireAndWaterKing() {
        PlayedUnit first = new PlayedUnit(playerOne, new KingUnit(UnitType.SHADOW, Clan.SHADOW));
        PlayedUnit second = new PlayedUnit(playerTwo, new KingUnit(UnitType.CLAN_KING, Clan.FIRE));
        PlayedUnit third = new PlayedUnit(playerThree, new KingUnit(UnitType.CLAN_KING, Clan.WATER));

        BattleRecord record = battleResolver.resolve(battle(first, second, third));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().contains(Clan.FIRE));
        assertTrue(record.getCapturedEnemyKingClans().contains(Clan.WATER));
        assertEquals(2, record.getCapturedEnemyKingClans().size());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testHighestPowerFireUnitWinsThreeWayClanTie() {
        PlayedUnit first = new PlayedUnit(playerOne, new ClanUnit(UnitType.CLAN_UNIT, Clan.FIRE, 8));
        PlayedUnit second = new PlayedUnit(playerTwo, new ClanUnit(UnitType.CLAN_UNIT, Clan.FIRE, 12));
        PlayedUnit third = new PlayedUnit(playerThree, new ClanUnit(UnitType.CLAN_UNIT, Clan.WATER, 10));

        BattleRecord record = battleResolver.resolve(battle(first, second, third));

        assertEquals(playerTwo, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testLeviathanDestroysFourWayBattle() {
        PlayedUnit first = new PlayedUnit(playerOne, new Overlord());
        PlayedUnit second = new PlayedUnit(playerTwo, new Oracle());
        PlayedUnit third = new PlayedUnit(playerThree, new Raider());
        PlayedUnit fourth = new PlayedUnit(playerFour, new Leviathan());

        BattleRecord record = battleResolver.resolve(battle(first, second, third, fourth));

        assertNull(record.getWinner());
        assertTrue(record.isBattleDestroyed());
        assertNull(record.getCapturedEnemyKingClans());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testShadowKingDefeatsFireKingAndCapturesIt() {
        PlayedUnit first = new PlayedUnit(playerOne, new KingUnit(UnitType.SHADOW, Clan.SHADOW));
        PlayedUnit second = new PlayedUnit(playerTwo, new KingUnit(UnitType.CLAN_KING, Clan.FIRE));
        PlayedUnit third = new PlayedUnit(playerThree, new Scout());

        BattleRecord record = battleResolver.resolve(battle(first, second, third));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().contains(Clan.FIRE));
        assertEquals(1, record.getCapturedEnemyKingClans().size());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testShapeshifterAsRaiderDefeatsOracleAndScout() {
        Shapeshifter shapeshifter = new Shapeshifter();
        shapeshifter.setDeclaredIdentity("RAIDER");

        PlayedUnit first = new PlayedUnit(playerOne, shapeshifter);
        PlayedUnit second = new PlayedUnit(playerTwo, new Oracle());
        PlayedUnit third = new PlayedUnit(playerThree, new Scout());

        BattleRecord record = battleResolver.resolve(battle(first, second, third));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testShapeshifterAsScoutLosesToRaider() {
        Shapeshifter shapeshifter = new Shapeshifter();
        shapeshifter.setDeclaredIdentity("SCOUT");

        PlayedUnit first = new PlayedUnit(playerOne, new Raider());
        PlayedUnit second = new PlayedUnit(playerTwo, shapeshifter);
        PlayedUnit third = new PlayedUnit(playerThree, new Scout());

        BattleRecord record = battleResolver.resolve(battle(first, second, third));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }

    @Test
    public void testInvalidShapeshifterDeclaredIdentity() {
        Shapeshifter shapeshifter = new Shapeshifter();
        assertThrows(InvalidShapeshifterIdentityException.class, () -> shapeshifter.setDeclaredIdentity("ORACL"));
    }

    @Test
    public void testThreeRaider() {
        PlayedUnit first = new PlayedUnit(playerOne, new Raider());
        PlayedUnit second = new PlayedUnit(playerTwo, new Raider());
        PlayedUnit third = new PlayedUnit(playerThree, new Raider());

        BattleRecord record = battleResolver.resolve(battle(first, second, third));

        assertEquals(playerOne, record.getWinner());
        assertFalse(record.isBattleDestroyed());
        assertTrue(record.getCapturedEnemyKingClans().isEmpty());
        assertFalse(record.isOverlordDefeatRaider());
        assertFalse(record.isOracleDefeatOverlord());
    }
}
