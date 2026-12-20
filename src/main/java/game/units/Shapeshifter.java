package game.units;

import java.util.Arrays;

import game.enums.UnitType;
import game.exceptions.InvalidShapeshifterIdentityException;
import game.utils.GameConfig;

public class Shapeshifter extends SpecialUnit {
    private String declaredIdentity;

    public Shapeshifter() {
        super(UnitType.SHAPESHIFTER);
    }

    public String getDeclaredIdentity() {
        return declaredIdentity;
    }

    public void setDeclaredIdentity(String declaredIdentity) {
        String[] allowedIdentities = GameConfig.getDeclaredIdentitites();

        if (!Arrays.asList(allowedIdentities).contains(declaredIdentity)) {
            throw new InvalidShapeshifterIdentityException("Cannot shapeshift into: " + declaredIdentity);
        }

        this.declaredIdentity = declaredIdentity;
    }

    public void clearDeclaredIdentity() {
        this.declaredIdentity = null;
    }

    public String toString() {
        return "SHAPESHIFTER";
    }
}
