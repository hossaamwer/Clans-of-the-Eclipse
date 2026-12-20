package game.gui.menus;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import game.engine.SaveManager;
import game.gui.SceneManager;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class GameLoaderView extends MenuView{
    private BorderPane top;
    private SceneManager sceneManager;
    private MainMenuView parent;
    private Button closeMenu;
    private Button load;
    private ComboBox<String> saveBox;
    private String saveChoice = "";
    private Label error;
    private List<String> saves;
    private Map<Node,Boolean> disabledNodes;

    public GameLoaderView(SceneManager sceneManager, MainMenuView parent) {
        this.sceneManager = sceneManager;
        this.parent = parent;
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

        mainLabel = new Label("Load Game");
        mainLabel.getStyleClass().add("main-label");
        mainLabel.setMaxWidth(Double.MAX_VALUE);

        closeMenu = new Button("x");
        closeMenu.setOnAction(e -> hide());

        saveBox = new ComboBox<>();
        saveBox.setMaxWidth(Double.MAX_VALUE);
        saveBox.setVisibleRowCount(3);
        saveBox.setPromptText("Select a save");
        saveBox.setOnAction(e -> {
            saveChoice = (String)saveBox.getValue();
            saveBox.requestFocus();
        });

        load = new Button("Load");
        load.setOnAction(e -> {
            if (saveChoice == "" || saveChoice == null) {
                error.setText("Choose a save.");
                show(error);
                saveBox.requestFocus();
            }
            else if (!SaveManager.checkValidSave(saveChoice)) {
                error.setText("Save is invalid.");
                show(error);
                saveBox.requestFocus();
            } else if (sceneManager.getController().loadGame(saveChoice) == null) {
                error.setText("Save is unreadable.");
                show(error);
            } else {
                hide();
                parent.toGame();
            }
        });

        error = new Label();
        hide(error);

        top = new BorderPane();
        top.setCenter(mainLabel);
        top.setRight(closeMenu);
        BorderPane.setAlignment(mainLabel, Pos.CENTER_LEFT);
        BorderPane.setAlignment(closeMenu, Pos.CENTER_RIGHT);
        top.setMaxWidth(Double.MAX_VALUE);

        root.getChildren().addAll(top, saveBox, load, error);
        root.getStyleClass().add("settings-panel");
        root.setPrefSize(400, 300);
        root.setMaxSize(400, 300);
        root.setAlignment(Pos.CENTER);
        
        glassPane.setVisible(false);
        root.setVisible(false);

    }

    public void show() {

        if (disabledNodes==null) {
            disabledNodes = new HashMap<>();
            for (Node n : sceneManager.getRoot().getChildren()) {
                if (n == glassPane || n == root) continue;
                disabledNodes.put(n, n.isDisable());
                n.setDisable(true);
            }
        }
        updateComboBox();
        hide(error);
        root.setVisible(true);
        glassPane.setVisible(true);
        glassPane.toFront();
        root.toFront();
        saveBox.requestFocus();

    }

    public void hide() {
        if (disabledNodes!=null) {
            for (Node n : disabledNodes.keySet()) {
                n.setDisable(disabledNodes.get(n));
            }
        }
        saveChoice="";
        root.setVisible(false);
        glassPane.setVisible(false);
    }

    public boolean isVisible() {
        return root.isVisible();
    }

    private void hide(Node node) {
        node.setVisible(false);
        node.setManaged(false);
    }

    private void show(Node node) {
        node.setVisible(true);
        node.setManaged(true);
    }

    private void updateComboBox() {
        saveChoice="";
        saveBox.getItems().clear();
        saves = SaveManager.getSaveList();
        for (String s : saves) {
            saveBox.getItems().add(s);
        }
        return;
    }
    

}
