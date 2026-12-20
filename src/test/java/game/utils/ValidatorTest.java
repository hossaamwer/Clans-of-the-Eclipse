package game.utils;

import static org.junit.Assert.assertThrows;

import java.util.List;

import org.junit.Test;

import game.enums.Clan;
import game.enums.UnitType;
import game.exceptions.IllegalFollowRuleException;
import game.units.ClanUnit;
import game.units.Raider;
import game.units.Unit;

public class ValidatorTest {

    @Test
    public void testSpecialUnitCanAlwaysBePlayedWhenBattleClanIsInHand() {
        List<Unit> hand = List.of(
                new ClanUnit(UnitType.CLAN_UNIT, Clan.FIRE, 7),
                new Raider());

        Validator.validateFollowRule(Clan.FIRE, new Raider(), hand);
    }

    @Test
    public void testOffClanUnitCannotBePlayedWhenBattleClanIsInHand() {
        List<Unit> hand = List.of(
                new ClanUnit(UnitType.CLAN_UNIT, Clan.FIRE, 7),
                new ClanUnit(UnitType.CLAN_UNIT, Clan.WATER, 8));

        assertThrows(IllegalFollowRuleException.class,
                () -> Validator.validateFollowRule(Clan.FIRE,
                        new ClanUnit(UnitType.CLAN_UNIT, Clan.WATER, 8),
                        hand));
    }
}
