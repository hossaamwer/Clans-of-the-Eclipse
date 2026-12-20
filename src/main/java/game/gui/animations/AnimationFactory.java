package game.gui.animations;

import game.units.Unit;
import javafx.scene.layout.HBox;

public interface AnimationFactory {
    UnitAnimator create(HBox sourceBox, boolean mirrored, Unit unit);
}
