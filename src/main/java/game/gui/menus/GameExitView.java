package game.gui.menus;

import game.gui.SceneManager;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class GameExitView extends MenuView{
    
    private MenuView parent;
    private Label confirmation;
    private Button back;
    private Button exit;

    public GameExitView(SceneManager sceneManager, MenuView parent) {
        this.sceneManager = sceneManager;
        this.parent = parent;
        initialize();
    }

    public GameExitView(SceneManager sceneManager) {
        this.sceneManager = sceneManager;
        initialize();
    }

    private void initialize() {
        root = new VBox(20);
        root.setFocusTraversable(true);

        glassPane = new Pane();
        glassPane.getStyleClass().add("glass-pane");
        glassPane.setVisible(false);
        glassPane.setPickOnBounds(true);
        glassPane.prefWidthProperty().bind(sceneManager.getRoot().widthProperty());
        glassPane.prefHeightProperty().bind(sceneManager.getRoot().heightProperty());

        glassPane.addEventHandler(javafx.scene.input.MouseEvent.ANY, e -> e.consume());
        sceneManager.getRoot().getChildren().add(glassPane);

        mainLabel = new Label("Exit Game");
        mainLabel.getStyleClass().add("main-label");
        
        confirmation = new Label("Any unsaved progress will be lost");
        
        
        back = new Button("Take Me Back");
        back.setMaxWidth(Double.MAX_VALUE);
        back.setOnAction(e -> {
            hide();
        });


        exit = new Button("Exit");
        exit.setMaxWidth(Double.MAX_VALUE);
        exit.setOnAction(e -> Platform.exit());


        root.getChildren().addAll(mainLabel, confirmation, back, exit);
        root.setAlignment(Pos.CENTER);
        root.setMaxSize(400, 300);
        root.getStyleClass().add("settings-panel");

        glassPane.setVisible(false);
        root.setVisible(false);
    }

    public void show() {
        root.setVisible(true);
        glassPane.setVisible(true);
        glassPane.toFront();
        root.toFront();
        back.requestFocus();
    }

    public void hide() {
        root.setVisible(false);
        glassPane.setVisible(false);
        if (parent != null) parent.show();
    }

    public boolean isVisible() {
        return root.isVisible();
    }

}

