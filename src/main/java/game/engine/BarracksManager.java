package game.engine;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import game.exceptions.EmptyBarracksException;
import game.exceptions.InvalidUnitSelectionException;
import game.units.Unit;  

public class BarracksManager {
    private List<Unit> units;

    public BarracksManager(List<Unit> units) {
        this.units = units;
    }

    /**
     * Shuffles all units in the barracks at the start of each round
     */
    public void shuffleUnits() {
        if (units == null || units.isEmpty()) {
            throw new EmptyBarracksException(
                "Barracks is empty - this indicates a game state bug"
            );
        }
        Collections.shuffle(units);
    }

    /**
     * Draws n units from the top of the Barracks 
     */
    public List<Unit> drawUnits(int size) {
        if (size > units.size())
            throw new InvalidUnitSelectionException(
                "Can't draw " + size + " units from barracks with only " + units.size()
            );
        
        List<Unit> drawnUnits = new ArrayList<>(units.subList(0, size));
        units.removeAll(drawnUnits);
        return drawnUnits;
    }

    /**
     * After each battle in a round, return used unit back to barracks by calling this method 
     * This should be called at the END of each battle
     */
    public void returnUnit(Unit unit, List<Unit> hand) {
        if (unit == null) {
            throw new IllegalArgumentException("unit cannot be null");
        }

        units.add(unit);

        if (hand != null && !hand.isEmpty()) {
            hand.remove(unit);
        }
    }
}
