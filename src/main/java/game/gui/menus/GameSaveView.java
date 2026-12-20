package game.gui.menus;

import java.util.List;

import game.engine.SaveManager;
import game.exceptions.existentSaveNameException;
import game.exceptions.invalidFileNameOSException;
import game.exceptions.invalidSaveLengthException;
import game.gui.SceneManager;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

public class GameSaveView extends MenuView{
    private BorderPane top;
    private MenuView parent;
    private Button closeMenu;
    private Button overwrite; //"Existing Save"
    private Button newSave; //"New Save"
    private ComboBox<String> saveBox;
    private String saveChoice = "";
    private Button comboConfirm;
    private TextField nameInput;
    private Button nameConfirm;
    private Label overwriteError;
    private Label invalidName;
    private List<String> saves;
    private HBox hOverwrite;
    private HBox hNew;


    public GameSaveView(SceneManager sceneManager, MenuView parent) {
        this.sceneManager = sceneManager;
        this.parent = parent;
        initialize();
    }

    public GameSaveView(SceneManager sceneManager) {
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

        mainLabel = new Label("Save Game");
        mainLabel.getStyleClass().add("main-label");
        mainLabel.setMaxWidth(Double.MAX_VALUE);

        closeMenu = new Button("x");
        closeMenu.setOnAction(e -> hide());
        
        overwrite = new Button("Existing Save");
        overwrite.setMaxWidth(Double.MAX_VALUE);
        overwrite.setOnAction(e -> {
            hide(hNew);
            hide(invalidName);
            updateComboBox();
            show(hOverwrite);
            comboConfirm.requestFocus();
        });

        newSave = new Button("New Save");
        newSave.setMaxWidth(Double.MAX_VALUE);
        newSave.setOnAction(e -> {
            hide(hOverwrite);
            hide(overwriteError);
            show(hNew);
            nameInput.requestFocus();
        });

        overwriteError = new Label();
        overwriteError.setMaxWidth(Double.MAX_VALUE);
        hide(overwriteError);

        invalidName = new Label();
        invalidName.setMaxWidth(Double.MAX_VALUE);
        hide(invalidName);

        saveBox = new ComboBox<>();
        saveBox.setPromptText("Select a save");
        saveBox.setVisibleRowCount(3);
        saveBox.setOnAction(e -> {
            saveChoice = (String)saveBox.getValue();
            saveBox.requestFocus();
        });

        comboConfirm = new Button("Confirm");
        comboConfirm.setOnAction(e -> {
            if (saveChoice == "" || saveChoice == null) {
                overwriteError.setText("Choose a save.");
                show(overwriteError);
                saveBox.requestFocus();
            }
            else if (!SaveManager.saveGame(sceneManager.getController().getState(), saveChoice)) {
                overwriteError.setText("There was an error.");
                show(overwriteError);
                saveBox.requestFocus();
            } else {
                overwriteError.setText("Saved Successfully!");
                show(overwriteError);
                closeMenu.requestFocus();
            }
        });


        hOverwrite = new HBox(5, saveBox, comboConfirm);
        hOverwrite.setMaxWidth(Double.MAX_VALUE);
        hOverwrite.setAlignment(Pos.CENTER);
        saveBox.prefWidthProperty().bind(hOverwrite.widthProperty().multiply(2.0 / 3.0));
        comboConfirm.prefWidthProperty().bind(hOverwrite.widthProperty().multiply(1.0 / 3.0));

        nameInput = new TextField();
        nameInput.setPromptText("Name");
        nameInput.setOnAction(e -> {
            confirmNewName();
        });

        nameConfirm = new Button("Confirm");
        nameConfirm.setOnAction(e -> {
            confirmNewName();
        });


        hNew = new HBox(5, nameInput, nameConfirm);
        hNew.setMaxWidth(Double.MAX_VALUE);
        hNew.setAlignment(Pos.CENTER);
        nameInput.prefWidthProperty().bind(hNew.widthProperty().multiply(2.0 / 3.0));
        nameConfirm.prefWidthProperty().bind(hNew.widthProperty().multiply(1.0 / 3.0));

        top = new BorderPane();
        top.setCenter(mainLabel);
        top.setRight(closeMenu);
        BorderPane.setAlignment(mainLabel, Pos.CENTER_LEFT);
        BorderPane.setAlignment(closeMenu, Pos.CENTER_RIGHT);
        top.setMaxWidth(Double.MAX_VALUE);

        root.getChildren().addAll(top,
                        overwrite, hOverwrite, overwriteError,
                        newSave, hNew, invalidName);
        root.getStyleClass().add("settings-panel");
        root.setPrefSize(400, 300);
        root.setMaxSize(400, 300);
        root.setAlignment(Pos.CENTER);
        
        glassPane.setVisible(false);
        root.setVisible(false);
    }

    private void confirmNewName() {
        String saveName = nameInput.getText().trim();
        try {
            SaveManager.validateSaveName(saveName);
            
            if (!SaveManager.saveGame(sceneManager.getController().getState(), saveName)) {
                invalidName.setText("There was an error.");
                show(invalidName);
                nameConfirm.requestFocus();
            } else {
                invalidName.setText("Saved Successfully!");
                show(invalidName);
                closeMenu.requestFocus();
            }

        } catch (invalidFileNameOSException e) {
            invalidName.setText("Invalid file name");
            show(invalidName);
            nameInput.requestFocus();
        } catch (invalidSaveLengthException e) {
            invalidName.setText("Keep it 1-25 characters.");
            show(invalidName);
            nameInput.requestFocus();
        } catch (existentSaveNameException e) {
            invalidName.setText("A save with this name already exists.");
            show(invalidName);
            nameInput.requestFocus();
        }
    }

    public void show() {
        updateComboBox();
        hide(hOverwrite);
        hide(hNew);
        hide(overwriteError);
        hide(invalidName);
        nameInput.clear();
        root.setVisible(true);
        glassPane.setVisible(true);
        glassPane.toFront();
        root.toFront();
        overwrite.requestFocus();
    }

    public void hide() {
        saveChoice="";
        root.setVisible(false);
        glassPane.setVisible(false);
        if (parent != null) parent.show();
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
        saveBox.getItems().clear();
        saves = SaveManager.getSaveList();
        for (String s : saves) {
            saveBox.getItems().add(s);
        }
        return;
    }
    

}
