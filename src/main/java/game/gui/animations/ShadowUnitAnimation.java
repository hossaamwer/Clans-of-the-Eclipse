package game.gui.animations;

import game.units.Unit;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

public class ShadowUnitAnimation implements AnimationFactory {
    private static final String BASE = "/images/shadow_unit/gifs/";

    public UnitAnimator create(HBox sourceBox, boolean mirrored, Unit unit) {
        Image idle = load(BASE + "idle.gif");
        Image run = load(BASE + "run.gif");
        Image attack = load(BASE + "attack.gif");
        Image death = load(BASE + "death.gif");

        ImageView view = new ImageView(idle);
        view.setPreserveRatio(true);
        view.setSmooth(false);

        return new UnitAnimator(view, sourceBox, mirrored, run, idle, attack, death, unit);
    }

    private Image load(String path) {
        return new Image(getClass().getResource(path).toExternalForm());
    }
}
