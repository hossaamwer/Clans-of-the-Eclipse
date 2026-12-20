package game.gui.animations;

import game.units.Unit;
import game.units.Shapeshifter;
import javafx.animation.Interpolator;
import javafx.animation.PauseTransition;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.util.Duration;

public class UnitAnimator {
    private static final double SLIDE_DURATION = 1.5;
    private static final double ATTACK_DURATION = 1.6;
    private static final double DEATH_DURATION = 2;

    private final ImageView view;
    private Node node;
    private final HBox sourceBox;
    private final boolean mirrored;

    // Animations
    private final Image run;
    private final Image idle;
    private final Image attack;
    private final Image death;

    // idle or dead after battle
    private boolean dead = false;

    public UnitAnimator(ImageView view, HBox sourceBox, boolean mirrored,
            Image run, Image idle, Image attack, Image death, Unit unit) {
        this.view = view;
        this.sourceBox = sourceBox;
        this.mirrored = mirrored;
        this.run = run;
        this.idle = idle;
        this.attack = attack;
        this.death = death;

        node = view;
        applyLabel(displayLabel(unit));

        // responder mirroring
        if (mirrored)
            view.setScaleX(-1);
    }

    public void playAttack(Runnable onFinished) {
        // Get Starting Position
        double width = sourceBox.getWidth() * 0.9 / 2;
        double middle = mirrored ? -width : width;

        // Start run
        view.setImage(run);

        // Slide to middle
        TranslateTransition slide = new TranslateTransition(Duration.seconds(SLIDE_DURATION), node);
        slide.setToX(middle);
        slide.setInterpolator(Interpolator.EASE_BOTH);

        slide.setOnFinished(e -> {
            // Attack
            view.setImage(new Image(attack.getUrl()));
            PauseTransition pause = new PauseTransition(Duration.seconds(ATTACK_DURATION));
            pause.setOnFinished(ae -> {
                // Idle
                if (!dead)
                    view.setImage(idle);

                if (onFinished != null)
                    onFinished.run();
            });
            pause.play();
        });
        slide.play();
    }

    public void playDeath(Runnable onFinished) {
        dead = true;
        view.setImage(new Image(death.getUrl()));
        PauseTransition pause = new PauseTransition(Duration.seconds(DEATH_DURATION));
        pause.setOnFinished(e -> {
            if (onFinished != null)
                onFinished.run();
        });
        pause.play();
    }

    public Node getNode() {
        return node;
    }

    private void applyLabel(String label) {
        if (label.isEmpty() || node != view) {
            return;
        }

        char last = label.charAt(label.length() - 1);

        String rank;
        if (Character.isDigit(last)) {
            String[] names = label.split(" ");
            rank = names[0] + " " + names[names.length - 1];
        } else {
            rank = label;
        }

        Label rankLabel = new Label(rank);
        rankLabel.getStyleClass().add("rank-label");

        double height = view.getImage().getHeight();
        double labelOffset = height * 0.01;
        rankLabel.setTranslateY(-labelOffset);

        StackPane rankedUnit = new StackPane(view, rankLabel);
        rankedUnit.setAlignment(Pos.CENTER);
        node = rankedUnit;
    }

    private String displayLabel(Unit unit) {
        if (unit instanceof Shapeshifter) {
            String identity = ((Shapeshifter) unit).getDeclaredIdentity();
            if (identity != null && !identity.trim().isEmpty()) {
                return unit.toString() + " (" + identity + ")";
            }
        }

        return unit.toString();
    }
}
