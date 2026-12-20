package game.gui.animations;

import game.units.Unit;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;

public class ShadowKingAnimation implements AnimationFactory {
    private static final String BASE = "/images/shadow_king/gifs/";

    public UnitAnimator create(HBox sourceBox, boolean mirrored, Unit unit) {
        Image idle = load(BASE + "idle.gif");
        Image run = load(BASE + "run.gif");
        Image attack = load(BASE + "attack.gif");
        Image death = load(BASE + "death.gif");

        ImageView view = new ImageView(idle);
        view.setPreserveRatio(true);
        view.setSmooth(false);
        view.setFitWidth(idle.getWidth() * 1.4);
        view.setTranslateY(90);
        return new UnitAnimator(view, sourceBox, mirrored, run, idle, attack, death, unit);
    }

    private Image load(String path) {
        return new Image(getClass().getResource(path).toExternalForm());
    }
}
