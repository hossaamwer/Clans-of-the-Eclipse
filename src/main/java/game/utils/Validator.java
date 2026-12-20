package game.utils;

import java.util.List;

import game.enums.Clan;
import game.exceptions.IllegalFollowRuleException;
import game.exceptions.InvalidProphecyException;
import game.exceptions.InvalidUnitSelectionException;
import game.units.ClanUnit;
import game.units.KingUnit;
import game.units.SpecialUnit;
import game.units.Unit;

public class Validator {

    public static void validateProphecy(int prophecy, List<Unit> hand) throws InvalidProphecyException {
        if (prophecy < 0 || prophecy > hand.size()) {
            throw new InvalidProphecyException("Please enter a number between 0 and " + hand.size());
        }
    }

    public static void validateUnitSelection(int selection, List<Unit> hand) throws InvalidUnitSelectionException {
        if (selection < 1 || selection > hand.size()) {
            throw new InvalidUnitSelectionException(
                    "please choose a number between 1 and " + hand.size() + ".");
        }
    }

    public static void validateFollowRule(Clan playedClan, Unit selectedUnit, List<Unit> hand)
            throws IllegalFollowRuleException {
        if (playedClan == null || selectedUnit instanceof SpecialUnit) {
            return;
        }

        boolean hasSameClanInHand = false;
        for (Unit unit : hand) {
            if (unit instanceof ClanUnit) {
                if (((ClanUnit) unit).getClan() == playedClan) {
                    hasSameClanInHand = true;
                    break;
                }
            } else if (unit instanceof KingUnit) {
                if (((KingUnit) unit).getClan() == playedClan) {
                    hasSameClanInHand = true;
                    break;
                }
            }
        }

        if (!hasSameClanInHand) {
            return;
        }

        boolean selectedMatchesBattleClan = false;
        if (selectedUnit instanceof ClanUnit) {
            selectedMatchesBattleClan = ((ClanUnit) selectedUnit).getClan() == playedClan;
        } else if (selectedUnit instanceof KingUnit) {
            selectedMatchesBattleClan = ((KingUnit) selectedUnit).getClan() == playedClan;
        }

        if (!selectedMatchesBattleClan) {
            throw new IllegalFollowRuleException(
                    "As the leader played a " + playedClan + " unit, you must also play a " + playedClan + " unit.");
        }
    }
}
