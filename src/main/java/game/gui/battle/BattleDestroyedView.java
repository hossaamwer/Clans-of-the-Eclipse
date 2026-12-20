package game.gui.battle;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

public class BattleDestroyedView {

    private final StackPane root;
    private final ImageView destroyedBackground;
    private final Label text1;
    private final Label text2;
    private final Label message;

    public BattleDestroyedView() {
        Image destroyedArena = new Image(
                getClass().getResource("/images/leviathan/gifs/destroyed_2.png").toExternalForm(),
                0, 0, false, false, true);

        destroyedBackground = new ImageView(destroyedArena);
        destroyedBackground.setPreserveRatio(false);
        destroyedBackground.setSmooth(false);
        destroyedBackground.setMouseTransparent(true);
        destroyedBackground.setOpacity(0);

        text1 = new Label("A Leviathan Shows No Mercy");
        text2 = new Label("You Have Chosen Your Own Doom");
        message = new Label("BATTLE DESTROYED");

        text1.getStyleClass().add("battle-destroyed-subtext");
        text2.getStyleClass().add("battle-destroyed-subtext");
        message.getStyleClass().add("battle-destroyed");

        text1.setOpacity(0);
        text2.setOpacity(0);
        message.setOpacity(0);

        VBox textBox = new VBox(20, text1, text2, message);
        textBox.setAlignment(Pos.CENTER);

        root = new StackPane(destroyedBackground, textBox);
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: black;");
        root.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);
        destroyedBackground.fitWidthProperty().bind(root.widthProperty());
        destroyedBackground.fitHeightProperty().bind(root.heightProperty());

        hide(root);
    }

    private void show() {
        show(root);
        root.setOpacity(1);

        text1.setOpacity(0);
        text2.setOpacity(0);
        message.setOpacity(0);
        destroyedBackground.setOpacity(0);
    }

    public void play(Runnable onFinished) {
        show();

        FadeTransition fadeText1 = new FadeTransition(Duration.seconds(2), text1);
        fadeText1.setFromValue(0);
        fadeText1.setToValue(1);

        FadeTransition fadeText2 = new FadeTransition(Duration.seconds(2), text2);
        fadeText2.setFromValue(0);
        fadeText2.setToValue(1);

        FadeTransition imageFade = new FadeTransition(Duration.seconds(2), destroyedBackground);
        imageFade.setFromValue(0);
        imageFade.setToValue(1);

        FadeTransition messageFade = new FadeTransition(Duration.seconds(2), message);
        messageFade.setFromValue(0);
        messageFade.setToValue(1);

        ParallelTransition revealBoth = new ParallelTransition(imageFade, messageFade);
        PauseTransition hold = new PauseTransition(Duration.seconds(2));

        SequentialTransition sequence = new SequentialTransition(fadeText1, fadeText2, revealBoth, hold);
        sequence.setOnFinished(event -> {
            if (onFinished != null) {
                onFinished.run();
            }
        });
        sequence.play();
    }

    public StackPane getRoot() {
        return root;
    }

    private void show(Node node) {
        node.setVisible(true);
        node.setManaged(true);
    }

    private void hide(Node node) {
        node.setVisible(false);
        node.setManaged(false);
    }
}
