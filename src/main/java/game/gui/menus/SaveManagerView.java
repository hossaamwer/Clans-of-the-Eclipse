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

public class SaveManagerView extends MenuView{
    private BorderPane top;
    private MenuView parent;
    private Button closeMenu;
    private Button delete;
    private Button rename;
    private Button deletionConfirm;
    private Button nameConfirm;
    private ComboBox<String> saveBox;
    private String saveChoice = "";
    private TextField nameInput;
    private Label sure;
    private Label deletionError;
    private Label invalidName;
    private List<String> saves;
    private HBox hDelete;
    private HBox hRename;

    public SaveManagerView(SceneManager sceneManager, MenuView parent) {
        this.sceneManager = sceneManager;
        this.parent = parent;
        initialize();
    }

    public SaveManagerView(SceneManager sceneManager) {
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

        mainLabel = new Label("Save Manager");
        mainLabel.getStyleClass().add("main-label");
        mainLabel.setMaxWidth(Double.MAX_VALUE);

        closeMenu = new Button("x");
        closeMenu.setOnAction(e -> hide());

        delete = new Button("Delete");
        delete.setMaxWidth(Double.MAX_VALUE);
        delete.setOnAction(e -> {
            hide(hRename);
            hide(invalidName);
            if (saveChoice == "" || saveChoice == null) {
                deletionError.setText("Choose a save.");
                show(deletionError);
                saveBox.requestFocus();
            } else {
                show(hDelete);
                sure.requestFocus();
            }
        });

        rename = new Button("Rename");
        rename.setMaxWidth(Double.MAX_VALUE);
        rename.setOnAction(e -> {
            hide(hDelete);
            hide(deletionError);
            show(hRename);
            nameInput.requestFocus();
        });

        deletionError = new Label();
        deletionError.setMaxWidth(Double.MAX_VALUE);
        hide(deletionError);

        invalidName = new Label();
        invalidName.setMaxWidth(Double.MAX_VALUE);
        hide(invalidName);

        saveBox = new ComboBox<>();
        saveBox.setMaxWidth(Double.MAX_VALUE);
        saveBox.setVisibleRowCount(3);
        saveBox.setPromptText("Select a save");
        saveBox.setOnAction(e -> {
            saveChoice = (String)saveBox.getValue();
            saveBox.requestFocus();
        });

        sure = new Label("Sure?");

        deletionConfirm = new Button("Confirm");
        deletionConfirm.setOnAction(e -> {
            if (saveChoice == "" || saveChoice == null) {
                deletionError.setText("Choose a save.");
                show(deletionError);
                saveBox.requestFocus();
            }
            else if (!SaveManager.deleteSave(saveChoice)) {
                deletionError.setText("There was an error.");
                show(deletionError);
                saveBox.requestFocus();
            } else {
                deletionError.setText("Deleted Successfully!");
                show(deletionError);
                updateComboBox();
                saveBox.requestFocus();
            }
        });

        hDelete = new HBox(5, sure, deletionConfirm);
        hDelete.setMaxWidth(Double.MAX_VALUE);
        hDelete.setAlignment(Pos.CENTER);
        sure.prefWidthProperty().bind(hDelete.widthProperty().multiply(2.0 / 3.0));
        deletionConfirm.prefWidthProperty().bind(hDelete.widthProperty().multiply(1.0 / 3.0));

        nameInput = new TextField();
        nameInput.setPromptText("New Name");
        nameInput.setOnAction(e -> {
            confirmNewName();
        });

        nameConfirm = new Button("Confirm");
        nameConfirm.setOnAction(e -> {
            confirmNewName();
        });

        hRename = new HBox(5, nameInput, nameConfirm);
        hRename.setMaxWidth(Double.MAX_VALUE);
        hRename.setAlignment(Pos.CENTER);
        nameInput.prefWidthProperty().bind(hRename.widthProperty().multiply(2.0 / 3.0));
        nameConfirm.prefWidthProperty().bind(hRename.widthProperty().multiply(1.0 / 3.0));

        top = new BorderPane();
        top.setCenter(mainLabel);
        top.setRight(closeMenu);
        BorderPane.setAlignment(mainLabel, Pos.CENTER_LEFT);
        BorderPane.setAlignment(closeMenu, Pos.CENTER_RIGHT);
        top.setMaxWidth(Double.MAX_VALUE);

        root.getChildren().addAll(top, saveBox,
                delete, hDelete, deletionError,
                rename, hRename, invalidName);
        root.getStyleClass().add("settings-panel");
        root.setPrefSize(400, 300);
        root.setMaxSize(400, 300);
        root.setAlignment(Pos.CENTER);

        glassPane.setVisible(false);
        root.setVisible(false);
    }

    private void confirmNewName() {
        String saveName = nameInput.getText().trim();

        if (saveChoice == "" || saveChoice == null) {
            invalidName.setText("Choose a save.");
            show(invalidName);
            saveBox.requestFocus();
        } else {

            try {
                SaveManager.validateSaveName(saveName);
                
                if (!SaveManager.renameSave(saveChoice, saveName)) {
                    invalidName.setText("There was an error.");
                    show(invalidName);
                    nameConfirm.requestFocus();
                } else {
                    invalidName.setText("Renamed Successfully!");
                    nameInput.clear();
                    updateComboBox();
                    show(invalidName);
                    saveBox.requestFocus();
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
    }


    public void show() {
        updateComboBox();
        hide(hDelete);
        hide(hRename);
        hide(deletionError);
        hide(invalidName);
        nameInput.clear();
        root.setVisible(true);
        glassPane.setVisible(true);
        glassPane.toFront();
        root.toFront();
        saveBox.requestFocus();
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
        saveChoice="";
        saveBox.getItems().clear();
        saves = SaveManager.getSaveList();
        for (String s : saves) {
            saveBox.getItems().add(s);
        }
        return;
    }


    

}
