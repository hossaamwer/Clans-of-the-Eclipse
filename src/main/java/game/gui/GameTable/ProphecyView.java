package game.gui.GameTable;

import game.engine.GameController;
import game.exceptions.InvalidProphecyException;
import game.gui.SceneManager;
import game.utils.Validator;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

public class ProphecyView {

    private VBox root;
    private TextField prophecyField;
    private Label prophecyLabel;
    private Label errorLabel;
    private Button confirm;

    private GameController controller;
    private Runnable onConfirmed;

    public ProphecyView(SceneManager sceneManager) {
        this(sceneManager.getController());
    }

    public ProphecyView(GameController controller) {
        this.controller = controller;
        initialize();
    }

    private void initialize() {
        prophecyLabel = new Label();
        prophecyLabel.getStyleClass().add("label-title");

        prophecyField = new TextField();
        prophecyField.setMaxWidth(300);
        prophecyField.setPromptText("Enter Prophecy");

        errorLabel = new Label();
        errorLabel.getStyleClass().add("label-error");
        hide(errorLabel);

        confirm = new Button("Confirm");
        confirm.setOnAction(e -> confirm());
        confirm.setDefaultButton(true);

        root = new VBox(20, prophecyLabel, prophecyField, confirm, errorLabel);
        root.getStyleClass().add("dungeon-overlay");
        root.setPrefSize(450, 300);
        root.setMaxSize(450, 300);
        root.setAlignment(Pos.CENTER);
        hide(root);
    }

    public void show(String prompt, Runnable onConfirmed) {
        this.onConfirmed = onConfirmed;
        prophecyLabel.setText(prompt);
        prophecyField.clear();
        prophecyField.requestFocus();
        hide(errorLabel);
        show(root);
    }

    private void confirm() {
        try {
            int prophecy = Integer.parseInt(prophecyField.getText().trim());
            Validator.validateProphecy(prophecy,
                    controller.getState().getPlayerHands().get(controller.getState().getCurrentPlayerIdx()));
            controller.enterProphecy(prophecy);
            root.setVisible(false);
            root.setManaged(false);

            if (onConfirmed != null)
                onConfirmed.run();

        } catch (NumberFormatException e) {
            show(errorLabel);
            errorLabel.setText("Please enter a valid number.");
        } catch (InvalidProphecyException e) {
            show(errorLabel);
            errorLabel.setText(e.getMessage());
        }
    }

    public VBox getRoot() {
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
